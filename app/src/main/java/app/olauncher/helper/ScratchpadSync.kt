package app.olauncher.helper

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract.*
import androidx.core.net.toUri
import app.olauncher.data.Prefs

/** Syncs every note page with scratchpad.md in a user-picked SAF folder (e.g. an Obsidian vault). */
object ScratchpadSync {
    private const val NAME = "scratchpad.md"
    private const val OLD_NAME = "scratchpad.txt"

    private var lastSync: List<Any>? = null

    /**
     * Merges outside edits into the note pages and the pages into the file. Any failure changes nothing more.
     * [ifChanged] is for polling: skip reading the file if neither it nor the pages moved since the last sync.
     */
    fun sync(context: Context, prefs: Prefs, ifChanged: Boolean = false) {
        runCatching {
            if (prefs.syncFolderUri.isEmpty()) return
            val tree = prefs.syncFolderUri.toUri()
            val resolver = context.contentResolver
            val parent = getTreeDocumentId(tree)
            val files = mutableMapOf<String, Uri>()
            var modified = 0L
            var size = 0L
            fun state() = listOf(
                prefs.syncFolderUri, modified, size, prefs.scratchpadPages,
                List(PageSync.MAX_PAGES, prefs::getScratchpadPage)
            )
            // A failed listing must abort: it would otherwise look like a missing file.
            resolver.query(
                buildChildDocumentsUriUsingTree(tree, parent),
                arrayOf(
                    Document.COLUMN_DOCUMENT_ID, Document.COLUMN_DISPLAY_NAME,
                    Document.COLUMN_LAST_MODIFIED, Document.COLUMN_SIZE
                ), null, null, null
            )!!.use {
                while (it.moveToNext()) {
                    val name = it.getString(1).lowercase()
                    files[name] = buildDocumentUriUsingTree(tree, it.getString(0))
                    if (name == NAME) {
                        modified = it.getLong(2)
                        size = it.getLong(3)
                    }
                }
            }
            // ponytail: a same-size edit within the storage's time step waits for the next resume or pause
            if (ifChanged && modified > 0 && state() == lastSync) return
            fun read(uri: Uri) = resolver.openInputStream(uri)!!.use { it.readBytes() }

            // Lower-case keys: storage ignores case, so a re-cased "Scratchpad.md" is still the note.
            var uri = files[NAME] ?: files[OLD_NAME]?.let { renameDocument(resolver, it, NAME) }
            val base = prefs.syncBase
            val legacy = if (base != null) emptyMap() else (1 until PageSync.MAX_PAGES)
                .filter(prefs::hasLegacySync).associateWith { files["scratchpad-${it + 1}.md"] }
            val old = legacy.mapNotNull { (page, file) -> file?.let { page to read(it).decodeToString() } }.toMap()

            val phone = List(PageSync.MAX_PAGES, prefs::getScratchpadPage)
            val result = PageSync.resolve(base, uri?.let(::read), prefs.syncWriting, phone, prefs.scratchpadPages, old, prefs.syncPages)
                ?: return
            if (result.pages != phone || result.write != prefs.syncWriting)
                prefs.commitPages(result.pages, result.write)
            // A heading typed outside must not leave its text on a hidden page.
            prefs.scratchpadPages = PageSync.shownPages(phone, result.pages, prefs.scratchpadPages)
            result.write?.let { text ->
                // octet-stream: any text/* type makes the provider append its own extension (scratchpad.md.txt)
                val target = uri
                    ?: createDocument(resolver, buildDocumentUriUsingTree(tree, parent), "application/octet-stream", NAME)!!
                resolver.openOutputStream(target, "wt")!!.use { it.write(text.toByteArray()) }
                if (!read(target).contentEquals(text.toByteArray())) return
                uri = target
            }
            prefs.syncBase = result.base
            prefs.syncWriting = null
            prefs.syncPages = prefs.scratchpadPages
            legacy.forEach { (page, file) ->
                file?.let { deleteDocument(resolver, it) }
                prefs.clearLegacySync(page)
            }
            lastSync = state()
        }
    }
}

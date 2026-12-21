package app.olauncher.helper

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract.*
import androidx.core.net.toUri
import app.olauncher.data.Prefs

/** Mirrors each note page to scratchpad.md, scratchpad-2.md, … in a user-picked SAF folder (e.g. an Obsidian vault). */
object ScratchpadSync {
    private const val OLD_NAME = "scratchpad.txt"

    internal fun fileName(page: Int) = if (page == 0) "scratchpad.md" else "scratchpad-${page + 1}.md"

    private fun fileUri(context: Context, prefs: Prefs, page: Int, create: Boolean): Uri? {
        val name = fileName(page)
        if (prefs.syncFolderUri.isEmpty()) return null
        val tree = prefs.syncFolderUri.toUri()
        val resolver = context.contentResolver
        val parentId = getTreeDocumentId(tree)
        resolver.query(
            buildChildDocumentsUriUsingTree(tree, parentId),
            arrayOf(Document.COLUMN_DOCUMENT_ID, Document.COLUMN_DISPLAY_NAME), null, null, null
        )?.use { c ->
            var old: Uri? = null
            while (c.moveToNext()) when (c.getString(1)) {
                name -> return buildDocumentUriUsingTree(tree, c.getString(0))
                OLD_NAME -> if (page == 0) old = buildDocumentUriUsingTree(tree, c.getString(0))
            }
            old?.let { return renameDocument(resolver, it, name) }
        }
        // octet-stream: any text/* type makes the provider append its own extension (scratchpad.md.txt)
        return if (create) createDocument(resolver, buildDocumentUriUsingTree(tree, parentId), "application/octet-stream", name) else null
    }

    private fun lastModified(context: Context, uri: Uri): Long =
        context.contentResolver.query(uri, arrayOf(Document.COLUMN_LAST_MODIFIED), null, null, null)
            ?.use { if (it.moveToFirst()) it.getLong(0) else 0L } ?: 0L

    private fun read(context: Context, uri: Uri): String =
        context.contentResolver.openInputStream(uri)?.use { it.reader().readText() }.orEmpty()

    /**
     * Never lets a blank note replace a non-blank file: an empty note is far more often a stale or fresh
     * view than a deliberate wipe. ponytail: clearing the whole note doesn't sync until something is typed.
     */
    internal fun shouldWrite(file: String, note: String) = file != note && (note.isNotBlank() || file.isBlank())

    /** Writes the note if it differs from the file. ponytail: local wins on pause; no merge, add one if conflicts bite. */
    fun write(context: Context, prefs: Prefs, page: Int, text: String) = runCatching {
        val uri = fileUri(context, prefs, page, create = true) ?: return@runCatching
        if (shouldWrite(read(context, uri), text))
            context.contentResolver.openOutputStream(uri, "wt")?.use { it.write(text.toByteArray()) }
        prefs.setSyncLastModified(page, lastModified(context, uri))
    }

    /** Returns the file's text if it was changed externally since we last synced and differs from the note. */
    fun readIfChanged(context: Context, prefs: Prefs, page: Int): String? = runCatching {
        val uri = fileUri(context, prefs, page, create = false) ?: return null
        val modified = lastModified(context, uri)
        if (modified <= prefs.getSyncLastModified(page)) return null
        prefs.setSyncLastModified(page, modified)
        read(context, uri).takeIf { it != prefs.getScratchpadPage(page) }
    }.getOrNull()

    /** Pulls an externally edited page into prefs and returns it, or null if unchanged. */
    fun pull(context: Context, prefs: Prefs, page: Int): String? =
        readIfChanged(context, prefs, page)?.also { prefs.setScratchpadPage(page, it) }
}

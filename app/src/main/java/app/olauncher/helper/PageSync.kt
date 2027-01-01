package app.olauncher.helper

/** Format and merge of the single synced file: page 1, then `# Page N` before each further page. Pure. */
object PageSync {
    const val MAX_PAGES = 9

    // Forgiving about case and trailing blanks: a slip while editing must not fold two pages into one.
    private fun headingRegex(prefix: String) = Regex("$prefix# Page ([2-$MAX_PAGES])[ \\t]*", RegexOption.IGNORE_CASE)
    private val marker = headingRegex("")
    private val markerLike = headingRegex("""\\*""")
    private val escaped = headingRegex("""\\+""")

    /** [write] is null when the file needs no change; [base] is the file's content once synced. */
    class Resolved(val pages: List<String>, val write: String?, val base: String)

    /** Every configured page gets a heading; a page beyond [configured] only if it has text. */
    fun join(pages: List<String>, configured: Int): String = buildString {
        pages.forEachIndexed { i, page ->
            if (i > 0) {
                if (i >= configured && page.isEmpty()) return@forEachIndexed
                append("\n# Page ${i + 1}\n")
            }
            // A page's own line that looks like a heading gets one backslash, so it stays text.
            append(page.split("\n").joinToString("\n") { if (markerLike.matches(it)) "\\$it" else it })
        }
    }

    fun parse(file: String): List<String> {
        val lines = List(MAX_PAGES) { mutableListOf<String>() }
        var page = 0
        for (line in file.split("\n")) {
            val heading = marker.matchEntire(line)
            if (heading != null) page = heading.groupValues[1].toInt() - 1
            else lines[page].add(if (escaped.matches(line)) line.drop(1) else line)
        }
        return lines.map { it.joinToString("\n") }
    }

    /** Three-way merge of one page. Both changed: the phone's text stays, the file's new lines are appended. */
    fun merge(base: String, file: String, phone: String): String {
        if (file == phone || file == base) return phone
        if (phone == base) return file
        // Counted, not a set: a second "- gym" added outside is new even though one is already there.
        fun counts(text: String) = text.split("\n").groupingBy { it }.eachCount()
        val known = counts(base).toMutableMap()
        counts(phone).forEach { (line, n) -> known[line] = maxOf(n, known[line] ?: 0) }
        val added = file.split("\n").filter { line ->
            val left = known[line] ?: 0
            if (left > 0) known[line] = left - 1
            left == 0 && line.isNotBlank()
        }.joinToString("\n")
        return when {
            added.isEmpty() -> phone
            phone.isEmpty() || phone.endsWith("\n") -> phone + added
            else -> "$phone\n$added"
        }
    }

    /** Drops [page] and closes the gap. Pages from [configured] on are hidden and keep their place. */
    fun remove(pages: List<String>, page: Int, configured: Int): List<String> =
        pages.toMutableList().apply {
            removeAt(page)
            add(configured - 1, "")
        }

    fun shownPages(before: List<String>, after: List<String>, configured: Int): Int {
        val arrived = (configured until MAX_PAGES).lastOrNull { after[it] != before[it] && after[it].isNotBlank() }
        return arrived?.plus(1) ?: configured
    }

    /**
     * Null = unreadable file, change nothing. [file] null means missing. [writing] is a write that was
     * never confirmed. [old] maps page index to the text of a leftover per-page file. [seen] is the page count
     * at the last sync: only headings beyond it are new, a missing one below it was deleted on purpose.
     */
    fun resolve(
        base: String?, file: ByteArray?, writing: String?, phone: List<String>,
        configured: Int, old: Map<Int, String> = emptyMap(), seen: Int = 1,
    ): Resolved? {
        // A strict prefix of what we were writing is our own cut-off write, not an edit.
        val torn = writing != null && file != null && writing.encodeToByteArray().let { full ->
            file.size < full.size && file.indices.all { file[it] == full[it] }
        }
        // A write that landed but was never confirmed is what the file last held: it's the base.
        val landed = writing != null && file != null && writing.encodeToByteArray().contentEquals(file)
        val known = if (landed) writing else base
        val text = when {
            torn -> known.orEmpty()
            file == null -> null
            else -> file.decodeToString().takeIf { it.encodeToByteArray().contentEquals(file) } ?: return null
        }
        val inFile = text?.let {
            // First sync and the file is just page 1: a heading-like line was typed there, don't split it.
            if (known == null && it == phone[0]) List(MAX_PAGES) { i -> if (i == 0) it else "" } else parse(it)
        }
        val inBase = parse(known.orEmpty())
        val pages = List(MAX_PAGES) { i ->
            val merged = if (inFile == null) phone[i] else merge(inBase[i], inFile[i], phone[i])
            old[i]?.takeIf { writing == null }?.let { merge("", it, merged) } ?: merged
        }
        // Add headings for newly added pages, but don't restore one deleted outside while it's being edited.
        fun lacks(content: String, page: Int) =
            content.split("\n").none { marker.matchEntire(it)?.groupValues?.get(1) == "$page" }
        val write = if (torn || text == null || pages != parse(text) ||
            (seen + 1..configured).any { lacks(text, it) }
        ) join(pages, configured) else null
        return Resolved(pages, write, write ?: text!!)
    }
}

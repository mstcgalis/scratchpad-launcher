package app.olauncher.helper

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PageSyncTest {
    private fun p(vararg s: String) = List(PageSync.MAX_PAGES) { s.getOrElse(it) { "" } }
    private fun resolve(base: String?, file: String?, phone: List<String>, n: Int = 2, writing: String? = null, seen: Int = 1) =
        PageSync.resolve(base, file?.toByteArray(), writing, phone, n, seen = seen)!!

    @Test fun onePageIsUnchanged() = assertEquals("a\n\n", PageSync.join(p("a\n\n"), 1))

    @Test fun roundTrip() {
        for (pages in listOf(p("a\n", "", "c\n\n"), p("", "b"), p("# Page 2\n\\# Page 3", "# Page 5")))
            assertEquals(pages, PageSync.parse(PageSync.join(pages, 3)))
    }

    @Test fun markers() {
        assertEquals("a\n# Page 2\n", PageSync.join(p("a"), 2))
        assertEquals("a\n# Page 3\nc", PageSync.join(p("a", "", "c"), 1)) // hidden page with text
        assertEquals(p("a", "b\nd", "c"), PageSync.parse("a\n# Page 2\nb\n# Page 3\nc\n# Page 2\nd"))
        assertEquals(p("a\n# Page 10"), PageSync.parse("a\n# Page 10"))
        assertEquals(p("a\r\n# Page 2\r\nb"), PageSync.parse("a\r\n# Page 2\r\nb"))
        assertEquals(p("\uFEFF# Page 2\nb"), PageSync.parse("\uFEFF# Page 2\nb"))
    }

    @Test fun sloppyHeadingsStillSplit() {
        for (heading in listOf("# Page 2 ", "# page 2", "# PAGE 2\t"))
            assertEquals(p("a", "b"), PageSync.parse("a\n$heading\nb"))
        assertNull(resolve("a\n# page 2\nb", "a\n# page 2\nb", p("a", "b")).write)
    }

    @Test fun mergesPerPage() {
        assertEquals("phone", PageSync.merge("b", "b", "phone"))
        assertEquals("mac", PageSync.merge("b", "mac", "b"))
        assertEquals("", PageSync.merge("b", "b", ""))
        assertEquals("", PageSync.merge("b", "", "b"))
        assertEquals("x\nphone\nmac", PageSync.merge("x", "x\nmac\n", "x\nphone"))
        assertEquals("phone\nmac", PageSync.merge("", "mac", "phone"))
    }

    @Test fun editsOnDifferentPagesBothSurvive() {
        val r = resolve("a\n# Page 2\nb", "a\n# Page 2\nmac", p("phone", "b"))
        assertEquals(p("phone", "mac"), r.pages)
        assertEquals("phone\n# Page 2\nmac", r.write)
        assertNull(resolve(r.base, r.write, r.pages).write) // second sync is a no-op
    }

    @Test fun rewritesOnlyWhenNeeded() {
        assertNull(resolve("a\n# Page 2\n", "a\n# Page 2\n", p("a")).write)
        assertEquals("a\n# Page 2\n", resolve("a", "a", p("a")).write)      // count raised
        assertNull(resolve("a\n# Page 2\n", "a", p("a"), seen = 2).write)   // Mac removed the heading: leave it
    }

    @Test fun deletedHeadingStaysDeleted() {
        val first = resolve("a\n# Page 2\nb", "a\nb", p("a", "b"), seen = 2)
        assertNull(first.write)
        assertNull(resolve(first.base, "a\nb", first.pages, seen = 2).write)
    }

    @Test fun repeatedLineAddedOutsideSurvives() = assertEquals(
        "Mon\n- gym!\nTue\n- gym",
        PageSync.merge("Mon\n- gym\nTue", "Mon\n- gym\nTue\n- gym", "Mon\n- gym!\nTue"),
    )

    @Test fun removingAPageClosesTheGapAndLeavesHiddenPagesAlone() {
        assertEquals(p("a", "c", "", "hidden"), PageSync.remove(p("a", "b", "c", "hidden"), 1, 3))
        assertEquals(p("a", "b"), PageSync.remove(p("a", "b", "c"), 2, 3))
        assertEquals(PageSync.MAX_PAGES, PageSync.remove(List(PageSync.MAX_PAGES) { "$it" }, 0, PageSync.MAX_PAGES).size)
    }

    @Test fun reorderedAndRemovedPagesRenumberTheFile() {
        val file = "a\n# Page 2\nb\n# Page 3\nc"
        assertEquals("b\n# Page 2\na\n# Page 3\nc", resolve(file, file, p("b", "a", "c"), n = 3, seen = 3).write)
        assertEquals("a\n# Page 2\nc", resolve(file, file, p("a", "c"), n = 2, seen = 3).write)
    }

    @Test fun textArrivingOnAHiddenPageRevealsIt() {
        assertEquals(3, PageSync.shownPages(p("a"), p("a", "", "new"), 1))
        assertEquals(1, PageSync.shownPages(p("a", "kept"), p("a", "kept"), 1)) // lowered by hand: stays hidden
    }

    @Test fun missingFileIsRecreatedNotObeyed() {
        val r = resolve("a", null, p("a"), 1)
        assertEquals(p("a"), r.pages)
        assertEquals("a", r.write)
    }

    @Test fun emptiedOnMac() = assertEquals(p("", "new"), resolve("a\n# Page 2\nb", "", p("a", "new")).pages)

    @Test fun tornWriteIsRedone() {
        val writing = "a é\n# Page 2\nb"
        for (cut in listOf(0, 3, 6)) { // 3 is inside é
            val r = PageSync.resolve("a", writing.toByteArray().copyOf(cut), writing, p("a é", "b"), 2)!!
            assertEquals(p("a é", "b"), r.pages)
            assertEquals(writing, r.write)
        }
        assertNull(resolve("a", writing, p("a é", "b"), writing = writing).write) // complete write
        assertNull(PageSync.resolve("a", byteArrayOf(-1, -2), writing, p("a"), 1))
    }

    @Test fun migratesOldPageFiles() {
        val r = PageSync.resolve(null, "one".toByteArray(), null, p("one", "two"), 2, mapOf(1 to "from file"))!!
        assertEquals(p("one", "two\nfrom file"), r.pages)
    }

    // Killed after the file was written but before the sync was confirmed, then edited again.
    @Test fun unconfirmedWriteIsTheBase() {
        val r = resolve("old", "new", p("newer"), 1, writing = "new")
        assertEquals(p("newer"), r.pages)
        assertEquals("newer", r.write)
    }

    @Test fun retriedMigrationDoesNotBringOldLinesBack() {
        val r = PageSync.resolve(null, "one".toByteArray(), "one\n# Page 2\nx", p("one", "edited"), 2, mapOf(1 to "orig"))!!
        assertEquals(p("one", "edited"), r.pages)
    }

    @Test fun markerAlreadyInNoteIsNotSplitOnFirstSync() {
        val note = "a\n# Page 2\nb"
        val r = resolve(null, note, p(note), 1)
        assertEquals(p(note), r.pages)
        assertEquals("a\n\\# Page 2\nb", r.write)
    }

    @Test fun nothingTypedIsLost() {
        val lines = listOf("", "a", "b", "# Page 2", "\\# Page 3", "# Page 6", "# Page 2 ", "# x", "```", "%%", "é\r")
        val rnd = java.util.Random(1)
        fun page() = List(rnd.nextInt(4)) { lines[rnd.nextInt(lines.size)] }.joinToString("\n")
        fun pages() = List(PageSync.MAX_PAGES) { page() }
        repeat(5_000) {
            val phone = pages()
            val mac = pages()
            val old = pages()
            assertEquals(phone, PageSync.parse(PageSync.join(phone, 1 + rnd.nextInt(5))))
            val r = resolve(PageSync.join(old, 5), PageSync.join(mac, 5), phone, 5)
            for (i in phone.indices)
                if (phone[i] == old[i]) assertEquals(mac[i], r.pages[i]) else assertTrue(r.pages[i].startsWith(phone[i]))
            assertNull(resolve(r.base, r.base, r.pages, 5).write)
        }
    }

    /** Files and notes from versions with 5 pages, where "# Page 6" was ordinary text on page 5. */
    @Test fun raisedLimitKeepsOldText() {
        val phone = p("a", "b", "c", "d", "e\n# Page 6\nstill five")
        val file = "a\n# Page 2\nb\n# Page 3\nc\n# Page 4\nd\n# Page 5\ne\n# Page 6\nstill five"
        val r = resolve(file, file, phone, 5, seen = 5)
        assertEquals(phone, r.pages)
        assertEquals(phone, PageSync.parse(r.write!!))
        assertEquals(5, PageSync.shownPages(phone, r.pages, 5))
    }

    @Test fun lastPageRoundTrips() {
        val pages = List(PageSync.MAX_PAGES) { "page ${it + 1}" }
        assertEquals(pages, PageSync.parse(PageSync.join(pages, PageSync.MAX_PAGES)))
    }
}

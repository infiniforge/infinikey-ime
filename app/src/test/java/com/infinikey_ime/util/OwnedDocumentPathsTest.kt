package com.infinikey_ime.util

import java.io.File
import java.io.FileNotFoundException
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class OwnedDocumentPathsTest {
    @get:Rule val temp = TemporaryFolder()
    @Test fun directoryGrantIncludesItsRealChildrenButNotSiblingDirectories() {
        val root = temp.newFolder("app")
        val paths = OwnedDocumentPaths(root, "root")
        assertTrue(paths.isChild("root", "layouts/user.json"))
        assertTrue(paths.isChild("layouts", "layouts/user.json"))
        assertFalse(paths.isChild("layouts", "themes/user.json"))
        assertFalse(paths.isChild("layouts", "layouts-other/user.json"))
        assertEquals("layouts/user.json", paths.id(File(root, "layouts/user.json")))
    }
    @Test fun documentIdsCannotEscapeThePublishedAppTree() {
        val paths = OwnedDocumentPaths(temp.newFolder("app"), "root")
        assertThrows(FileNotFoundException::class.java) { paths.resolve("../outside.json") }
        assertThrows(FileNotFoundException::class.java) { paths.resolve("layouts/../../outside.json") }
    }
    @Test fun createNamesCannotEscapeTheSelectedDirectory() {
        val paths = OwnedDocumentPaths(temp.newFolder("app"), "root")
        for (name in listOf("../file", "folder/file", "folder\\file", ".", "..", ""))
            assertThrows(IllegalArgumentException::class.java) { paths.requireLeaf(name) }
        paths.requireLeaf("My layout.json")
    }
}

package com.infinikey_ime.util

import java.io.File
import java.io.FileNotFoundException

/** Server-side document IDs are confined to the keyboard's own published tree. */
internal class OwnedDocumentPaths(root: File, private val rootId: String) {
    private val base = root.canonicalFile
    fun resolve(id: String): File {
        val target = if (id.isEmpty() || id == rootId) base else File(base, id).canonicalFile
        if (target != base && !target.path.startsWith(base.path + File.separator))
            throw FileNotFoundException("Document is outside the published app directory")
        return target
    }
    fun id(file: File): String {
        val target = file.canonicalFile
        if (target == base) return rootId
        if (!target.path.startsWith(base.path + File.separator)) throw FileNotFoundException("Document is outside the published app directory")
        return target.path.removePrefix(base.path + File.separator)
    }
    fun isChild(parent: String, child: String): Boolean {
        val directory = resolve(parent)
        val target = resolve(child)
        return target != directory && target.path.startsWith(directory.path + File.separator)
    }
    fun requireLeaf(name: String) {
        require(name.isNotBlank() && name !in setOf(".", "..") && name.none { it == '/' || it == '\\' || it == '\u0000' }) {
            "A document name must be a single filename"
        }
    }
}

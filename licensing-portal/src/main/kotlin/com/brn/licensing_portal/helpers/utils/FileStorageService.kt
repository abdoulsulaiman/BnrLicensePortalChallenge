package com.brn.licensing_portal.helpers.utils

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.util.*


@Service
class FileStorageService {

    @Value("\${file.upload.dir}")
    private val uploadDir: String = ""

    fun store(file: MultipartFile): String {
        try {
            val filename: String = "${UUID.randomUUID()} _  ${file.originalFilename}"
            val path: Path = Paths.get(uploadDir, filename)

            Files.createDirectories(path.getParent())
            Files.copy(file.inputStream, path)

            return path.toString()
        } catch (e: IOException) {
            throw RuntimeException("File upload failed", e)
        }
    }

    fun delete(path: String?) {
        try {
            Files.deleteIfExists(Paths.get(path))
        } catch (ignored: IOException) {
        }
    }
}
package com.aistudio.condorai.data

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.aistudio.condorai.model.Project
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object ZipExporter {

    fun exportAndShareProject(context: Context, project: Project) {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = project.name.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-').ifEmpty { "sito-condorai" }
        val zipFile = File(exportDir, "$safeName.zip")

        ZipOutputStream(FileOutputStream(zipFile)).use { zos ->
            zos.putNextEntry(ZipEntry("index.html"))
            zos.write(project.code.toByteArray(Charsets.UTF_8))
            zos.closeEntry()

            val readme = """
                Sito generato con CondorAI - Android Edition
                Programma Professionale 2026 creato da CONDORPROF © Copyright
                Progetto: ${project.name}
                Descrizione: ${project.description}
                Template: ${project.template}
            """.trimIndent()
            zos.putNextEntry(ZipEntry("README.txt"))
            zos.write(readme.toByteArray(Charsets.UTF_8))
            zos.closeEntry()
        }

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            zipFile
        )

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/zip"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "CondorAI Export - ${project.name}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(Intent.createChooser(shareIntent, "Condividi pacchetto .ZIP"))
    }
}

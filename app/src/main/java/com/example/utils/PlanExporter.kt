package com.example.utils

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.content.FileProvider
import com.example.data.curriculum.MaharashtraCurriculum
import com.example.data.model.GeneratedMonthlyPlan
import java.io.File

object PlanExporter {

    private fun sanitizeFileName(text: String): String {
        return text.replace(Regex("[^\\p{L}\\p{N}_-]+"), "_").trim('_')
    }

    private fun escapeCsvCell(value: String): String {
        val normalized = value.replace("\r\n", "\n")
        return if (normalized.contains('"') || normalized.contains(',') || normalized.contains('\n')) {
            "\"${normalized.replace("\"", "\"\"")}\""
        } else {
            normalized
        }
    }

    private fun escapeHtml(text: String): String {
        return text
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("\n", "<br/>")
    }

    fun copyPlanToClipboard(context: Context, plan: GeneratedMonthlyPlan): Boolean {
        val header = plan.header
        val headerBlock = listOf(
            "अध्ययन निष्पत्तीवर आधारित मासिक नियोजन",
            "शाळेचे नाव: ${header.schoolName} | केंद्र: ${header.kendraName}",
            "तालुका: ${header.taluka} | जिल्हा: ${header.district}",
            "शैक्षणिक वर्ष: ${header.academicYear} | इयत्ता: ${header.grade} | विषय: ${header.subject} | महिना: ${header.month}",
            ""
        ).joinToString("\n")

        val unitBlocks = plan.units.mapIndexed { idx, unit ->
            val cols = MaharashtraCurriculum.TEN_COLUMNS.joinToString("\n\n") { col ->
                val value = unit.getColumnValue(col.key).ifBlank { "-" }
                "${col.marathiIndex}. ${col.title}:\n$value"
            }
            "=== घटक ${idx + 1}: ${unit.lessonUnit} ===\n\n$cols"
        }.joinToString("\n\n----------------------------------------\n\n")

        val footerNote = "\n\nनोंद : ${MaharashtraCurriculum.CURRICULUM_UNIT_NOTE}"
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            ?: return false
        clipboard.setPrimaryClip(ClipData.newPlainText("MonthlyPlan", headerBlock + unitBlocks + footerNote))
        return true
    }

    fun exportPlanToCsv(context: Context, plan: GeneratedMonthlyPlan) {
        val header = plan.header
        val lines = mutableListOf<String>()
        lines.add(escapeCsvCell("अध्ययन निष्पत्तीवर आधारित मासिक नियोजन"))
        lines.add("")
        lines.add("${escapeCsvCell("शाळेचे नाव")},${escapeCsvCell(header.schoolName)},${escapeCsvCell("केंद्र")},${escapeCsvCell(header.kendraName)}")
        lines.add("${escapeCsvCell("तालुका")},${escapeCsvCell(header.taluka)},${escapeCsvCell("जिल्हा")},${escapeCsvCell(header.district)}")
        lines.add("${escapeCsvCell("शैक्षणिक वर्ष")},${escapeCsvCell(header.academicYear)},${escapeCsvCell("इयत्ता")},${escapeCsvCell(header.grade)}")
        lines.add("${escapeCsvCell("विषय")},${escapeCsvCell(header.subject)},${escapeCsvCell("महिना")},${escapeCsvCell(header.month)}")
        if (header.workingDaysInfo.isNotBlank()) {
            lines.add("${escapeCsvCell("शालेय दिवस / नोंद")},${escapeCsvCell(header.workingDaysInfo)}")
        }
        lines.add("")

        lines.add(
            MaharashtraCurriculum.TEN_COLUMNS.joinToString(",") { col ->
                escapeCsvCell("${col.marathiIndex}. ${col.title}")
            }
        )

        for (unit in plan.units) {
            lines.add(
                MaharashtraCurriculum.TEN_COLUMNS.joinToString(",") { col ->
                    escapeCsvCell(unit.getColumnValue(col.key))
                }
            )
        }

        lines.add("")
        lines.add("${escapeCsvCell("नोंद")},${escapeCsvCell(MaharashtraCurriculum.CURRICULUM_UNIT_NOTE)}")

        val csvContent = "\uFEFF" + lines.joinToString("\r\n")
        val baseName = sanitizeFileName("मासिक_नियोजन_${header.grade}_${header.subject}_${header.month}_${header.academicYear}")
        shareExportedFile(context, "$baseName.csv", "text/csv", csvContent)
    }

    fun exportPlanToWordDoc(context: Context, plan: GeneratedMonthlyPlan) {
        val html = buildOfficialHtmlDocument(plan)
        val header = plan.header
        val baseName = sanitizeFileName("मासिक_नियोजन_${header.grade}_${header.subject}_${header.month}_${header.academicYear}")
        shareExportedFile(context, "$baseName.doc", "application/msword", "\uFEFF$html")
    }

    fun printPlanAsPdf(context: Context, plan: GeneratedMonthlyPlan) {
        val webView = WebView(context)
        val jobName = "मासिक नियोजन - ${plan.header.grade} - ${plan.header.month}"
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                    ?: return
                val adapter = webView.createPrintDocumentAdapter(jobName)
                val attributes = PrintAttributes.Builder()
                    .setMediaSize(PrintAttributes.MediaSize.ISO_A4.asLandscape())
                    .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                    .build()
                printManager.print(jobName, adapter, attributes)
            }
        }
        webView.loadDataWithBaseURL(null, buildOfficialHtmlDocument(plan), "text/html", "UTF-8", null)
    }

    private fun shareExportedFile(
        context: Context,
        fileName: String,
        mimeType: String,
        content: String
    ) {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportDir, fileName)
        file.writeText(content, Charsets.UTF_8)

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, fileName)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(
            Intent.createChooser(intent, "नियोजन फाईल जतन / शेअर करा")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    private fun buildOfficialHtmlDocument(plan: GeneratedMonthlyPlan): String {
        val header = plan.header
        val tableHeaders = MaharashtraCurriculum.TEN_COLUMNS.joinToString("") { col ->
            "<th>${escapeHtml(col.marathiIndex)}. ${escapeHtml(col.title)}</th>"
        }
        val tableRows = plan.units.joinToString("") { unit ->
            val cells = MaharashtraCurriculum.TEN_COLUMNS.joinToString("") { col ->
                "<td>${escapeHtml(unit.getColumnValue(col.key))}</td>"
            }
            "<tr>$cells</tr>"
        }

        return """
            <!DOCTYPE html>
            <html xmlns:o="urn:schemas-microsoft-com:office:office" xmlns:w="urn:schemas-microsoft-com:office:word" lang="mr">
            <head>
              <meta charset="utf-8" />
              <title>अध्ययन निष्पत्तीवर आधारित मासिक नियोजन</title>
              <style>
                @page { size: A4 landscape; margin: 1.0cm; }
                body { font-family: 'Noto Sans Devanagari', sans-serif; font-size: 9.5pt; color: #0f172a; margin: 0; padding: 12px; }
                h1 { text-align: center; font-size: 14pt; margin: 0 0 10px 0; color: #0f172a; }
                .meta-table { width: 100%; border-collapse: collapse; margin-bottom: 12px; }
                .meta-table td { border: 1px solid #cbd5e1; padding: 4px 7px; font-size: 9pt; }
                .meta-label { font-weight: bold; background-color: #f8fafc; width: 14%; }
                .plan-table { width: 100%; border-collapse: collapse; table-layout: fixed; }
                .plan-table th, .plan-table td { border: 1px solid #334155; padding: 5px; vertical-align: top; font-size: 8pt; word-wrap: break-word; }
                .plan-table th { background-color: #f1f5f9; font-weight: bold; text-align: left; }
                .plan-table tr { break-inside: avoid; page-break-inside: avoid; }
                .note { margin-top: 10px; font-size: 8pt; color: #334155; border: 1px solid #cbd5e1; padding: 7px; background: #f8fafc; }
              </style>
            </head>
            <body>
              <h1>अध्ययन निष्पत्तीवर आधारित मासिक नियोजन</h1>
              <table class="meta-table">
                <tr>
                  <td class="meta-label">शाळेचे नाव</td><td>${escapeHtml(header.schoolName)}</td>
                  <td class="meta-label">केंद्र</td><td>${escapeHtml(header.kendraName)}</td>
                </tr>
                <tr>
                  <td class="meta-label">तालुका</td><td>${escapeHtml(header.taluka)}</td>
                  <td class="meta-label">जिल्हा</td><td>${escapeHtml(header.district)}</td>
                </tr>
                <tr>
                  <td class="meta-label">शैक्षणिक वर्ष</td><td>${escapeHtml(header.academicYear)}</td>
                  <td class="meta-label">इयत्ता</td><td>${escapeHtml(header.grade)}</td>
                </tr>
                <tr>
                  <td class="meta-label">विषय</td><td>${escapeHtml(header.subject)}</td>
                  <td class="meta-label">महिना</td><td>${escapeHtml(header.month)}</td>
                </tr>
              </table>
              <table class="plan-table">
                <thead><tr>$tableHeaders</tr></thead>
                <tbody>$tableRows</tbody>
              </table>
              <div class="note">
                <strong>नोंद :</strong> ${escapeHtml(MaharashtraCurriculum.CURRICULUM_UNIT_NOTE)}<br/><br/>
                <strong>वार्षिक नियोजन व संदर्भ नोंद:</strong> ${escapeHtml(plan.qualityReport.annualPlanStatus)}<br/>
                <strong>शालेय दिवस नोंद:</strong> ${escapeHtml(header.workingDaysInfo)}
              </div>
            </body>
            </html>
        """.trimIndent()
    }
}

package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.model.Aviary
import com.example.data.model.Bird
import com.example.data.model.BreedingPair
import com.example.data.model.Clutch
import com.example.data.model.Egg
import com.example.data.model.Sale
import com.example.domain.BreedingAnalytics
import java.io.File
import java.io.FileOutputStream

object ReportExporter {
    private fun poppinsTypeface(context: Context, bold: Boolean = false): Typeface {
        val base = runCatching { ResourcesCompat.getFont(context, R.font.poppins) }.getOrNull()
        return when {
            base != null && bold -> Typeface.create(base, Typeface.BOLD)
            base != null -> base
            bold -> Typeface.DEFAULT_BOLD
            else -> Typeface.DEFAULT
        }
    }

    private fun exportsDir(context: Context): File =
        File(context.cacheDir, "exports").apply { mkdirs() }

    private fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }

    fun shareTextMessage(context: Context, text: String, chooserTitle: String = "Share Summary") {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }

    fun exportBirdIdCardPdf(context: Context, aviary: Aviary, bird: Bird) {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 380, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val bgPaint = Paint().apply { color = Color.rgb(248, 250, 247) }
        canvas.drawRect(0f, 0f, 595f, 380f, bgPaint)

        val headerPaint = Paint().apply { color = Color.rgb(27, 67, 50) }
        canvas.drawRect(0f, 0f, 595f, 68f, headerPaint)

        val tfRegular = poppinsTypeface(context, bold = false)
        val tfBold = poppinsTypeface(context, bold = true)
        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 20f
            typeface = tfBold
            isAntiAlias = true
        }
        val subHeaderPaint = Paint().apply {
            color = Color.rgb(216, 243, 220)
            textSize = 12f
            typeface = tfRegular
            isAntiAlias = true
        }
        canvas.drawText(aviary.name.ifBlank { "AVIBREED" }, 24f, 32f, titlePaint)
        canvas.drawText("OFFICIAL BIRD IDENTIFICATION CARD", 24f, 52f, subHeaderPaint)

        val labelPaint = Paint().apply {
            color = Color.rgb(74, 93, 82)
            textSize = 11f
            typeface = tfBold
            isAntiAlias = true
        }
        val valPaint = Paint().apply {
            color = Color.rgb(17, 28, 22)
            textSize = 14f
            typeface = tfRegular
            isAntiAlias = true
        }

        val qrPayload = "AVIBREED|${bird.birdCode}|${bird.ringNumber}|${bird.speciesName}|${bird.id}"
        val qrBmp = QrCodeGenerator.encodeToBitmap(qrPayload, 160)
        canvas.drawBitmap(qrBmp, 415f, 92f, null)

        val photoFile = bird.photoPaths.firstOrNull()?.let { PhotoStorageHelper.resolvePhotoFile(it) }
        if (photoFile != null) {
            runCatching {
                val bmp = BitmapFactory.decodeFile(photoFile.absolutePath)
                if (bmp != null) {
                    canvas.drawBitmap(bmp, null, RectF(24f, 92f, 154f, 222f), null)
                    bmp.recycle()
                }
            }
        } else {
            val boxPaint = Paint().apply { color = Color.rgb(216, 243, 220) }
            canvas.drawRoundRect(RectF(24f, 92f, 154f, 222f), 12f, 12f, boxPaint)
            canvas.drawText(bird.speciesName.take(10), 42f, 162f, labelPaint)
        }

        var y = 104f
        val x = 176f
        val rows = listOf(
            "BIRD ID / CODE" to bird.birdCode,
            "RING NUMBER" to bird.ringNumber.ifBlank { "Unringed" },
            "NAME" to bird.name.ifBlank { "—" },
            "SPECIES / MUTATION" to listOf(bird.speciesName, bird.mutation, bird.variety).filter { it.isNotBlank() }.joinToString(" • "),
            "GENDER & DOB" to "${bird.gender} • ${bird.birthDate.ifBlank { "${bird.estimatedAgeMonths}m est." }}",
            "CAGE & STATUS" to "${bird.cageLabel.ifBlank { "Unassigned" }} (${bird.availabilityStatus})"
        )
        rows.forEach { (k, v) ->
            canvas.drawText(k, x, y, labelPaint)
            canvas.drawText(v.take(36), x, y + 16f, valPaint)
            y += 42f
        }
        doc.finishPage(page)

        val file = File(exportsDir(context), "BirdCard_${bird.birdCode.replace("[^a-zA-Z0-9_-]".toRegex(), "_")}.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        shareFile(context, file, "application/pdf", "Print or Share Bird ID Card")
    }

    fun exportCageLabelPdf(
        context: Context,
        aviary: Aviary,
        cage: com.example.data.model.Cage,
        occupants: List<Bird>,
        assignedPairs: List<BreedingPair> = emptyList(),
    ) {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 380, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val bgPaint = Paint().apply { color = Color.rgb(248, 250, 247) }
        canvas.drawRect(0f, 0f, 595f, 380f, bgPaint)

        val headerPaint = Paint().apply { color = Color.rgb(27, 67, 50) }
        canvas.drawRect(0f, 0f, 595f, 68f, headerPaint)

        val tfRegular = poppinsTypeface(context, bold = false)
        val tfBold = poppinsTypeface(context, bold = true)
        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 20f
            typeface = tfBold
            isAntiAlias = true
        }
        val subHeaderPaint = Paint().apply {
            color = Color.rgb(216, 243, 220)
            textSize = 12f
            typeface = tfRegular
            isAntiAlias = true
        }
        canvas.drawText(aviary.name.ifBlank { "AVIBREED" }, 24f, 32f, titlePaint)
        canvas.drawText("AVIARY CAGE QR IDENTIFICATION LABEL", 24f, 52f, subHeaderPaint)

        val labelPaint = Paint().apply {
            color = Color.rgb(74, 93, 82)
            textSize = 11f
            typeface = tfBold
            isAntiAlias = true
        }
        val valPaint = Paint().apply {
            color = Color.rgb(17, 28, 22)
            textSize = 14f
            typeface = tfRegular
            isAntiAlias = true
        }

        val qrPayload = QrPayloadCodec.encodeCagePayload(cage)
        val qrBmp = QrCodeGenerator.encodeToBitmap(qrPayload, 180)
        canvas.drawBitmap(qrBmp, 390f, 94f, null)

        val captionPaint = Paint().apply {
            color = Color.rgb(74, 93, 82)
            textSize = 10f
            typeface = tfRegular
            isAntiAlias = true
        }
        canvas.drawText("Scan in AVIBREED QR Scanner", 400f, 290f, captionPaint)

        var y = 108f
        val x = 24f
        val pairMemberIds = assignedPairs.flatMap { listOf(it.maleBirdId, it.femaleBirdId) }.toSet()
        val singleOccupants = occupants.filter { it.id !in pairMemberIds }
        val occupantParts = buildList {
            assignedPairs.forEach { p ->
                add("Pair ${p.pairCode}: ${p.maleLabel} x ${p.femaleLabel}")
            }
            singleOccupants.take(3).forEach { b ->
                val ring = b.ringNumber.takeIf { it.isNotBlank() }?.let { " ($it)" }.orEmpty()
                add("${b.displayTitle()}$ring")
            }
            if (singleOccupants.size > 3) add("+${singleOccupants.size - 3} more")
        }
        val occupantSummary = if (occupantParts.isEmpty()) {
            "Empty enclosure"
        } else {
            occupantParts.joinToString("; ")
        }
        val rows = listOf(
            "CAGE NUMBER" to "${cage.cageNumber} • ${cage.sectionName}",
            "TYPE & DIMENSIONS" to "${cage.cageType} • ${cage.dimensionsCm.ifBlank { "Standard" }}",
            "CAPACITY & NEST BOXES" to "${occupants.size}/${cage.capacity} Birds • ${cage.nestBoxCount} Nest Boxes",
            "QUARANTINE ZONE" to if (cage.quarantineZone) "YES — ISOLATION PROTOCOL" else "No (Standard Aviary)",
            "CURRENT OCCUPANTS" to occupantSummary
        )
        rows.forEach { (k, v) ->
            canvas.drawText(k, x, y, labelPaint)
            canvas.drawText(v.take(44), x, y + 17f, valPaint)
            y += 48f
        }
        doc.finishPage(page)

        val safeNum = cage.cageNumber.replace("[^a-zA-Z0-9_-]".toRegex(), "_").ifBlank { "cage" }
        val file = File(exportsDir(context), "CageLabel_$safeNum.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        shareFile(context, file, "application/pdf", "Print or Share Cage QR Label")
    }

    fun exportSaleInvoicePdf(context: Context, aviary: Aviary, sale: Sale, currency: String) {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        val headerPaint = Paint().apply { color = Color.rgb(27, 67, 50) }
        canvas.drawRect(0f, 0f, 595f, 96f, headerPaint)
        val tfRegular = poppinsTypeface(context, bold = false)
        val tfBold = poppinsTypeface(context, bold = true)
        val h1 = Paint().apply { color = Color.WHITE; textSize = 24f; typeface = tfBold; isAntiAlias = true }
        val hSub = Paint().apply { color = Color.rgb(216, 243, 220); textSize = 12f; typeface = tfRegular; isAntiAlias = true }
        canvas.drawText(aviary.name.ifBlank { "AVIBREED Aviary" }, 32f, 42f, h1)
        canvas.drawText(
            listOf(aviary.address, aviary.contactPhone, aviary.contactEmail).filter { it.isNotBlank() }.joinToString(" | "),
            32f, 68f, hSub
        )

        val titlePaint = Paint().apply { color = Color.rgb(17, 28, 22); textSize = 18f; typeface = tfBold; isAntiAlias = true }
        val bodyPaint = Paint().apply { color = Color.rgb(17, 28, 22); textSize = 13f; typeface = tfRegular; isAntiAlias = true }
        val mutedPaint = Paint().apply { color = Color.rgb(74, 93, 82); textSize = 12f; typeface = tfRegular; isAntiAlias = true }

        canvas.drawText("SALES INVOICE: ${sale.invoiceNumber}", 32f, 136f, titlePaint)
        canvas.drawText("Date: ${sale.saleDate}", 32f, 158f, mutedPaint)
        canvas.drawText("Customer: ${sale.customerName}", 32f, 186f, bodyPaint)
        canvas.drawText("Payment Status: ${sale.paymentStatus} (${sale.paymentMethod})", 32f, 208f, bodyPaint)

        val photoFile = PhotoStorageHelper.resolvePhotoFile(sale.photoPath)
        if (photoFile != null) {
            runCatching {
                val bmp = BitmapFactory.decodeFile(photoFile.absolutePath)
                if (bmp != null) {
                    canvas.drawBitmap(bmp, null, RectF(420f, 124f, 555f, 259f), null)
                    bmp.recycle()
                }
            }
        }

        val linePaint = Paint().apply { color = Color.rgb(208, 221, 210); strokeWidth = 2f }
        canvas.drawLine(32f, 280f, 563f, 280f, linePaint)
        canvas.drawText("Item Sold", 32f, 304f, titlePaint)
        canvas.drawText("Ring / ID", 280f, 304f, titlePaint)
        canvas.drawText("Amount", 460f, 304f, titlePaint)
        canvas.drawLine(32f, 316f, 563f, 316f, linePaint)

        canvas.drawText("${sale.speciesName} (${sale.subjectType})", 32f, 344f, bodyPaint)
        canvas.drawText(sale.ringNumber.ifBlank { sale.subjectId.take(10) }, 280f, 344f, bodyPaint)
        canvas.drawText(BreedingAnalytics.formatCurrency(sale.sellingPrice, currency), 460f, 344f, bodyPaint)

        canvas.drawLine(32f, 372f, 563f, 372f, linePaint)
        canvas.drawText("Total Price: ${BreedingAnalytics.formatCurrency(sale.sellingPrice, currency)}", 340f, 404f, bodyPaint)
        canvas.drawText("Amount Paid: ${BreedingAnalytics.formatCurrency(sale.amountPaid, currency)}", 340f, 428f, bodyPaint)
        canvas.drawText("Balance Due: ${BreedingAnalytics.formatCurrency(sale.balanceDue, currency)}", 340f, 456f, titlePaint)

        if (sale.notes.isNotBlank()) {
            canvas.drawText("Notes: ${sale.notes}", 32f, 504f, mutedPaint)
        }
        doc.finishPage(page)

        val file = File(exportsDir(context), "Invoice_${sale.invoiceNumber.replace("[^a-zA-Z0-9_-]".toRegex(), "_")}.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        shareFile(context, file, "application/pdf", "Share Sales Invoice")
    }

    fun exportBreedingRecordPdf(
        context: Context,
        aviary: Aviary,
        pair: BreedingPair,
        clutches: List<Clutch>,
        eggs: List<Egg>,
        ownerName: String = "",
    ) {
        val rows = clutches.map { c ->
            val cEggs = eggs.filter { it.clutchId == c.id }
            val fert = cEggs.count { it.status == "Fertile" || it.candlingResult == "Fertile" || it.status == "Hatched" }
            val hat = cEggs.count { it.status == "Hatched" }
            listOf(c.clutchCode, c.layingStartDate, c.incubationMode, cEggs.size.toString(), fert.toString(), hat.toString(), c.status)
        }
        exportTablePdf(
            context = context,
            fileName = "BreedingRecord_${pair.pairCode}.pdf",
            title = "Breeding Record: ${pair.pairCode}",
            subtitle = "${pair.speciesName} | Male: ${pair.maleLabel} | Female: ${pair.femaleLabel} | Status: ${pair.status}",
            headers = listOf("Clutch", "Laid Date", "Mode", "Eggs", "Fertile", "Hatched", "Status"),
            rows = rows,
            aviaryName = aviary.name,
            ownerName = ownerName,
            contactPhone = aviary.contactPhone,
            contactEmail = aviary.contactEmail,
            aviaryAddress = aviary.address,
            aviaryLogoPath = aviary.logoPath
        )
    }

    fun exportTablePdf(
        context: Context,
        fileName: String,
        title: String,
        subtitle: String,
        headers: List<String>,
        rows: List<List<String>>,
        aviaryName: String = "",
        ownerName: String = "",
        contactPhone: String = "",
        contactEmail: String = "",
        aviaryAddress: String = "",
        aviaryLogoPath: String = "",
    ) {
        val doc = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val headerPaint = Paint().apply { color = Color.rgb(27, 67, 50) }
        val stripPaint = Paint().apply { color = Color.rgb(236, 245, 239) }
        val tfRegular = poppinsTypeface(context, bold = false)
        val tfBold = poppinsTypeface(context, bold = true)
        val brandPaint = Paint().apply { color = Color.WHITE; textSize = 18f; typeface = tfBold; isAntiAlias = true }
        val letterMetaPaint = Paint().apply { color = Color.rgb(216, 243, 220); textSize = 9.5f; typeface = tfRegular; isAntiAlias = true }
        val h1 = Paint().apply { color = Color.rgb(27, 67, 50); textSize = 13.5f; typeface = tfBold; isAntiAlias = true }
        val subP = Paint().apply { color = Color.rgb(74, 93, 82); textSize = 9.5f; typeface = tfRegular; isAntiAlias = true }
        val colPaint = Paint().apply { color = Color.rgb(27, 67, 50); textSize = 9.5f; typeface = tfBold; isAntiAlias = true }
        val cellPaint = Paint().apply { color = Color.rgb(17, 28, 22); textSize = 9.2f; typeface = tfRegular; isAntiAlias = true }
        val divider = Paint().apply { color = Color.rgb(208, 221, 210); strokeWidth = 1f }

        val hasLetterhead = aviaryName.isNotBlank() || ownerName.isNotBlank() || contactPhone.isNotBlank() || contactEmail.isNotBlank() || aviaryAddress.isNotBlank()
        val bannerHeight = if (hasLetterhead) 82f else 54f
        val rowsPerPage = if (hasLetterhead) 29 else 32
        val chunks = if (rows.isEmpty()) listOf(emptyList()) else rows.chunked(rowsPerPage)

        val contactLine = listOfNotNull(
            ownerName.takeIf { it.isNotBlank() }?.let { "Owner: $it" },
            contactPhone.takeIf { it.isNotBlank() }?.let { "Tel: $it" },
            contactEmail.takeIf { it.isNotBlank() }
        ).joinToString("  |  ")

        chunks.forEachIndexed { pageIdx, chunk ->
            val page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageIdx + 1).create())
            val c = page.canvas

            c.drawRect(0f, 0f, pageWidth.toFloat(), bannerHeight, headerPaint)
            if (hasLetterhead) {
                val displayBrand = aviaryName.ifBlank { "AVIBREED Aviary" }
                c.drawText(displayBrand.take(44), 24f, 30f, brandPaint)
                if (contactLine.isNotBlank()) {
                    c.drawText(contactLine.take(78), 24f, 49f, letterMetaPaint)
                }
                if (aviaryAddress.isNotBlank()) {
                    c.drawText(aviaryAddress.take(78), 24f, 65f, letterMetaPaint)
                }
                val logoFile = aviaryLogoPath.takeIf { it.isNotBlank() }?.let { PhotoStorageHelper.resolvePhotoFile(it) }
                if (logoFile != null) {
                    runCatching {
                        val bmp = BitmapFactory.decodeFile(logoFile.absolutePath)
                        if (bmp != null) {
                            c.drawBitmap(bmp, null, RectF(pageWidth - 78f, 13f, pageWidth - 22f, 69f), null)
                            bmp.recycle()
                        }
                    }
                }
            } else {
                c.drawText(title.take(58), 24f, 34f, brandPaint)
            }

            // Report sub-header bar
            val stripTop = bannerHeight
            val stripBottom = stripTop + 40f
            c.drawRect(0f, stripTop, pageWidth.toFloat(), stripBottom, stripPaint)
            c.drawText(title.take(66), 24f, stripTop + 17f, h1)
            c.drawText("${subtitle.take(78)}  •  Page ${pageIdx + 1}/${chunks.size}", 24f, stripTop + 32f, subP)

            val colCount = headers.size.coerceAtLeast(1)
            val colW = (pageWidth - 48f) / colCount
            var y = stripBottom + 24f
            headers.forEachIndexed { i, h ->
                c.drawText(h.take(16), 24f + i * colW, y, colPaint)
            }
            c.drawLine(24f, y + 6f, pageWidth - 24f, y + 6f, divider)
            y += 22f
            chunk.forEach { row ->
                row.forEachIndexed { i, v ->
                    c.drawText(v.take(18), 24f + i * colW, y, cellPaint)
                }
                c.drawLine(24f, y + 5f, pageWidth - 24f, y + 5f, divider)
                y += 20f
            }
            doc.finishPage(page)
        }

        val cleanName = fileName.replace("[^a-zA-Z0-9._-]".toRegex(), "_")
        val file = File(exportsDir(context), if (cleanName.endsWith(".pdf")) cleanName else "$cleanName.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        shareFile(context, file, "application/pdf", "Export PDF Report")
    }

    fun exportCsv(context: Context, fileName: String, headers: List<String>, rows: List<List<String>>) {
        val sb = StringBuilder()
        fun esc(v: String) = "\"${v.replace("\"", "\"\"")}\""
        sb.appendLine(headers.joinToString(",") { esc(it) })
        rows.forEach { r -> sb.appendLine(r.joinToString(",") { esc(it) }) }
        val cleanName = fileName.replace("[^a-zA-Z0-9._-]".toRegex(), "_")
        val file = File(exportsDir(context), if (cleanName.endsWith(".csv")) cleanName else "$cleanName.csv")
        file.writeText(sb.toString(), Charsets.UTF_8)
        shareFile(context, file, "text/csv", "Export CSV")
    }

    fun exportExcelXml(
        context: Context,
        fileName: String,
        sheetTitle: String,
        headers: List<String>,
        rows: List<List<String>>,
        aviaryName: String = "",
        ownerName: String = "",
        contactPhone: String = "",
        contactEmail: String = "",
        aviaryAddress: String = "",
    ) {
        fun xmlEsc(v: String) = v.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
        val sb = StringBuilder()
        sb.appendLine("""<?xml version="1.0"?>""")
        sb.appendLine("""<?mso-application progid="Excel.Sheet"?>""")
        sb.appendLine("""<Workbook xmlns="urn:schemas-microsoft-com:office:spreadsheet" xmlns:ss="urn:schemas-microsoft-com:office:spreadsheet">""")
        sb.appendLine("""  <Worksheet ss:Name="${xmlEsc(sheetTitle.take(30))}">""")
        sb.appendLine("""    <Table>""")
        if (aviaryName.isNotBlank()) {
            sb.appendLine("      <Row><Cell><Data ss:Type=\"String\">${xmlEsc(aviaryName)}</Data></Cell></Row>")
        }
        val contactRow = listOfNotNull(
            ownerName.takeIf { it.isNotBlank() }?.let { "Owner: $it" },
            contactPhone.takeIf { it.isNotBlank() }?.let { "Tel: $it" },
            contactEmail.takeIf { it.isNotBlank() },
            aviaryAddress.takeIf { it.isNotBlank() }
        ).joinToString(" | ")
        if (contactRow.isNotBlank()) {
            sb.appendLine("      <Row><Cell><Data ss:Type=\"String\">${xmlEsc(contactRow)}</Data></Cell></Row>")
        }
        if (aviaryName.isNotBlank() || contactRow.isNotBlank()) {
            sb.appendLine("      <Row><Cell><Data ss:Type=\"String\">${xmlEsc(sheetTitle)}</Data></Cell></Row>")
            sb.appendLine("      <Row/>")
        }
        sb.appendLine("      <Row>${headers.joinToString("") { "<Cell><Data ss:Type=\"String\">${xmlEsc(it)}</Data></Cell>" }}</Row>")
        rows.forEach { row ->
            sb.appendLine("      <Row>${row.joinToString("") { "<Cell><Data ss:Type=\"String\">${xmlEsc(it)}</Data></Cell>" }}</Row>")
        }
        sb.appendLine("""    </Table>""")
        sb.appendLine("""  </Worksheet>""")
        sb.appendLine("""</Workbook>""")
        val cleanName = fileName.replace("[^a-zA-Z0-9._-]".toRegex(), "_")
        val file = File(exportsDir(context), if (cleanName.endsWith(".xls")) cleanName else "$cleanName.xls")
        file.writeText(sb.toString(), Charsets.UTF_8)
        shareFile(context, file, "application/vnd.ms-excel", "Export Excel (.xls)")
    }
}

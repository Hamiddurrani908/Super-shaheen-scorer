package com.example.export

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.model.InningsScorecard
import com.example.data.repository.MatchBundle
import com.example.data.repository.ScorecardCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PdfScorecardExporter(private val context: Context) {

    suspend fun exportToCacheAndShare(bundle: MatchBundle): Intent? = withContext(Dispatchers.IO) {
        try {
            val exportDir = File(context.filesDir, "exports").apply { if (!exists()) mkdirs() }
            val safeName = "SuperShaheen_Scorecard_${bundle.match.id}.pdf"
            val pdfFile = File(exportDir, safeName)
            FileOutputStream(pdfFile).use { out ->
                generatePdf(bundle, out)
            }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )
            Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "${bundle.team1?.name ?: "Team 1"} vs ${bundle.team2?.name ?: "Team 2"} - Scorecard")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun exportToUri(bundle: MatchBundle, uri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            context.contentResolver.openOutputStream(uri)?.use { out ->
                generatePdf(bundle, out)
                true
            } ?: false
        } catch (_: Exception) {
            false
        }
    }

    private fun generatePdf(bundle: MatchBundle, outputStream: OutputStream) {
        val pageWidth = 595
        val pageHeight = 842
        val margin = 32f
        val contentWidth = pageWidth - margin * 2

        val document = PdfDocument()
        var pageNumber = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        var canvas: Canvas = page.canvas
        var y = margin

        val darkBgPaint = Paint().apply { color = Color.parseColor("#252A2E") }
        val greenPaint = Paint().apply { color = Color.parseColor("#087A50") }
        val goldPaint = Paint().apply { color = Color.parseColor("#D4AF37") }
        val rowAltPaint = Paint().apply { color = Color.parseColor("#F3F6F5") }
        val dividerPaint = Paint().apply {
            color = Color.parseColor("#D0D7DD")
            strokeWidth = 0.8f
        }

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E6C86E")
            textSize = 10.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val headerMetaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D5DCE2")
            textSize = 9.5f
        }
        val sectionTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#087A50")
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val tableHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val cellBoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1D2226")
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#2D343A")
            textSize = 9f
        }
        val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#5B656E")
            textSize = 8.5f
        }

        fun ensureSpace(neededHeight: Float) {
            if (y + neededHeight > pageHeight - margin) {
                document.finishPage(page)
                pageNumber += 1
                page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                canvas = page.canvas
                y = margin
            }
        }

        // Top official header banner with Super Shaheen logo
        val bannerHeight = 86f
        canvas.drawRoundRect(RectF(margin, y, margin + contentWidth, y + bannerHeight), 8f, 8f, darkBgPaint)
        val logoBitmap = BitmapFactory.decodeResource(context.resources, R.drawable.logo_super_shaheen)
        if (logoBitmap != null) {
            val logoBoxSize = 68f
            val aspect = logoBitmap.width.toFloat() / logoBitmap.height.toFloat().coerceAtLeast(1f)
            val drawW = if (aspect >= 1f) logoBoxSize else logoBoxSize * aspect
            val drawH = if (aspect >= 1f) logoBoxSize / aspect else logoBoxSize
            val left = margin + 12f + (logoBoxSize - drawW) / 2f
            val top = y + (bannerHeight - drawH) / 2f
            canvas.drawBitmap(
                logoBitmap,
                Rect(0, 0, logoBitmap.width, logoBitmap.height),
                RectF(left, top, left + drawW, top + drawH),
                null
            )
            logoBitmap.recycle()
        }

        val textLeft = margin + 94f
        val team1Name = bundle.team1?.name ?: "Team 1"
        val team2Name = bundle.team2?.name ?: "Team 2"
        val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(bundle.match.createdAt))
        canvas.drawText("TEAM SCORER – SUPER SHAHEEN", textLeft, y + 22f, subtitlePaint)
        canvas.drawText("$team1Name vs $team2Name", textLeft, y + 43f, titlePaint)
        canvas.drawText(
            "${bundle.match.tournamentName} • ${bundle.match.matchStage} • ${bundle.match.totalOvers} Overs",
            textLeft,
            y + 59f,
            headerMetaPaint
        )
        canvas.drawText("${bundle.match.venue} • $dateStr", textLeft, y + 73f, headerMetaPaint)
        y += bannerHeight + 10f

        // Result bar
        if (bundle.match.resultSummary.isNotBlank()) {
            canvas.drawRoundRect(RectF(margin, y, margin + contentWidth, y + 24f), 5f, 5f, greenPaint)
            canvas.drawText("RESULT: ${bundle.match.resultSummary.uppercase()}", margin + 12f, y + 15.5f, tableHeaderPaint)
            y += 34f
        }

        // Build scorecards for each innings
        val teamsMap = listOfNotNull(bundle.team1, bundle.team2).associateBy { it.id }
        val scorecards: List<InningsScorecard> = bundle.innings.map { inn ->
            val events = bundle.ballEvents.filter { it.inningsId == inn.id }
            val xi = bundle.playingXi.filter { it.teamId == inn.battingTeamId }
            ScorecardCalculator.buildInningsScorecard(
                match = bundle.match,
                innings = inn,
                battingTeam = teamsMap[inn.battingTeamId],
                bowlingTeam = teamsMap[inn.bowlingTeamId],
                allPlayersMap = bundle.playersMap,
                playingXiForBattingTeam = xi,
                events = events
            )
        }

        scorecards.forEach { sc ->
            ensureSpace(70f)
            // Innings Header
            canvas.drawRoundRect(RectF(margin, y, margin + contentWidth, y + 26f), 4f, 4f, darkBgPaint)
            canvas.drawRect(RectF(margin, y, margin + 4f, y + 26f), goldPaint)
            val targetTxt = sc.targetRuns?.let { "  |  Target: $it" } ?: ""
            canvas.drawText(
                "INNINGS ${sc.inningsNumber}: ${sc.battingTeamName}  —  ${sc.totalRuns}/${sc.wickets} (${sc.oversFormatted}/${sc.maxOvers} ov)$targetTxt",
                margin + 12f,
                y + 17f,
                tableHeaderPaint
            )
            y += 32f

            // Batting Table Header
            ensureSpace(24f)
            canvas.drawRect(RectF(margin, y, margin + contentWidth, y + 20f), greenPaint)
            val cBatter = margin + 8f
            val cDismissal = margin + 150f
            val cR = margin + 350f
            val cB = margin + 390f
            val c4 = margin + 430f
            val c6 = margin + 465f
            val cSR = margin + 500f

            canvas.drawText("BATTER", cBatter, y + 13.5f, tableHeaderPaint)
            canvas.drawText("DISMISSAL", cDismissal, y + 13.5f, tableHeaderPaint)
            canvas.drawText("R", cR, y + 13.5f, tableHeaderPaint)
            canvas.drawText("B", cB, y + 13.5f, tableHeaderPaint)
            canvas.drawText("4s", c4, y + 13.5f, tableHeaderPaint)
            canvas.drawText("6s", c6, y + 13.5f, tableHeaderPaint)
            canvas.drawText("SR", cSR, y + 13.5f, tableHeaderPaint)
            y += 20f

            sc.battingRows.forEachIndexed { idx, row ->
                ensureSpace(19f)
                if (idx % 2 == 1) {
                    canvas.drawRect(RectF(margin, y, margin + contentWidth, y + 18f), rowAltPaint)
                }
                val suffix = if (row.isStriker || row.isNonStriker || !row.isOut) "*" else ""
                canvas.drawText("${row.playerName}$suffix".take(24), cBatter, y + 12.5f, cellBoldPaint)
                canvas.drawText(row.dismissalText.take(34), cDismissal, y + 12.5f, mutedPaint)
                canvas.drawText(row.runs.toString(), cR, y + 12.5f, cellBoldPaint)
                canvas.drawText(row.balls.toString(), cB, y + 12.5f, cellPaint)
                canvas.drawText(row.fours.toString(), c4, y + 12.5f, cellPaint)
                canvas.drawText(row.sixes.toString(), c6, y + 12.5f, cellPaint)
                canvas.drawText(row.strikeRateFormatted, cSR, y + 12.5f, cellPaint)
                y += 18f
                canvas.drawLine(margin, y, margin + contentWidth, y, dividerPaint)
            }

            // Extras & Total
            ensureSpace(34f)
            y += 12f
            canvas.drawText(
                "Extras: ${sc.totalExtras} (Wd ${sc.extrasWide}, NB ${sc.extrasNoBall}, B ${sc.extrasBye}, LB ${sc.extrasLegBye})   |   CRR: ${sc.crrFormatted}",
                margin + 8f,
                y,
                cellBoldPaint
            )
            y += 14f
            if (sc.didNotBatNames.isNotEmpty()) {
                canvas.drawText(
                    "Did not bat: ${sc.didNotBatNames.joinToString(", ").take(95)}",
                    margin + 8f,
                    y,
                    mutedPaint
                )
                y += 14f
            }

            // Bowling Table
            if (sc.bowlingRows.isNotEmpty()) {
                ensureSpace(40f)
                y += 4f
                canvas.drawRect(RectF(margin, y, margin + contentWidth, y + 20f), darkBgPaint)
                val bName = margin + 8f
                val bO = margin + 270f
                val bM = margin + 325f
                val bR = margin + 375f
                val bW = margin + 430f
                val bEcon = margin + 485f
                canvas.drawText("BOWLER", bName, y + 13.5f, tableHeaderPaint)
                canvas.drawText("O", bO, y + 13.5f, tableHeaderPaint)
                canvas.drawText("M", bM, y + 13.5f, tableHeaderPaint)
                canvas.drawText("R", bR, y + 13.5f, tableHeaderPaint)
                canvas.drawText("W", bW, y + 13.5f, tableHeaderPaint)
                canvas.drawText("ECON", bEcon, y + 13.5f, tableHeaderPaint)
                y += 20f

                sc.bowlingRows.forEachIndexed { idx, bRow ->
                    ensureSpace(19f)
                    if (idx % 2 == 1) {
                        canvas.drawRect(RectF(margin, y, margin + contentWidth, y + 18f), rowAltPaint)
                    }
                    canvas.drawText(bRow.playerName.take(36), bName, y + 12.5f, cellBoldPaint)
                    canvas.drawText(bRow.oversFormatted, bO, y + 12.5f, cellPaint)
                    canvas.drawText(bRow.maidens.toString(), bM, y + 12.5f, cellPaint)
                    canvas.drawText(bRow.runsConceded.toString(), bR, y + 12.5f, cellPaint)
                    canvas.drawText(bRow.wickets.toString(), bW, y + 12.5f, cellBoldPaint)
                    canvas.drawText(bRow.economyFormatted, bEcon, y + 12.5f, cellPaint)
                    y += 18f
                    canvas.drawLine(margin, y, margin + contentWidth, y, dividerPaint)
                }
            }

            // Fall of Wickets
            if (sc.fallOfWickets.isNotEmpty()) {
                ensureSpace(32f)
                y += 14f
                canvas.drawText("Fall of Wickets:", margin + 8f, y, sectionTitlePaint)
                y += 13f
                val fowText = sc.fallOfWickets.joinToString("  •  ") {
                    "${it.wicketNumber}-${it.scoreAtFall} (${it.batsmanName}, ${it.oversFormatted} ov)"
                }
                fowText.chunked(92).forEach { line ->
                    ensureSpace(13f)
                    canvas.drawText(line, margin + 8f, y, mutedPaint)
                    y += 12f
                }
            }

            // Partnerships
            if (sc.partnerships.isNotEmpty()) {
                ensureSpace(32f)
                y += 8f
                canvas.drawText("Partnerships:", margin + 8f, y, sectionTitlePaint)
                y += 13f
                sc.partnerships.forEach { p ->
                    ensureSpace(13f)
                    canvas.drawText(
                        "${p.wicketNumber}th Wkt: ${p.runs} runs (${p.balls} balls) — ${p.batsman1Name} & ${p.batsman2Name}",
                        margin + 8f,
                        y,
                        cellPaint
                    )
                    y += 12f
                }
            }

            y += 14f
        }

        // Footer
        ensureSpace(20f)
        canvas.drawText(
            "Generated offline by Team Scorer – Super Shaheen",
            margin,
            pageHeight - 18f,
            mutedPaint
        )

        document.finishPage(page)
        document.writeTo(outputStream)
        document.close()
    }
}

package com.example.data.export

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.domain.model.MentalProfileSummary
import java.io.ByteArrayOutputStream
import java.io.OutputStream

/**
 * خروجی PDF یک‌صفحه‌ای و کاملاً محلی «شناسنامه ذهنی من»
 * نکته فنی جهت تست روی گوشی واقعی:
 * از StaticLayout با فونت تعبیه‌شده Vazirmatn و TextDirectionHeuristics.RTL استفاده شده است.
 * در دستگاه‌های قدیمی‌تر یا رام‌های خاص، شکل‌دهی حروف فارسی و چینش RTL در PdfDocument
 * حتماً باید روی گوشی واقعی آزمایش شود؛ در صورت مشاهده مشکل شکل‌دهی، می‌توان خروجی تصویر/چاپ WebView محلی را جایگزین کرد.
 */
data class PdfReportSections(
  val headerTitle: String,
  val studentSubtitle: String,
  val performanceLine: String,
  val misconceptionsLines: List<String>,
  val strengthsText: String,
  val needsPracticeText: String,
  val calibrationNotes: List<String>,
  val footerText: String,
)

class MentalProfilePdfExporter(private val context: Context) {

  fun buildReportSections(summary: MentalProfileSummary): PdfReportSections {
    val misconceptionsLines =
      if (summary.topMisconceptions.isEmpty()) {
        listOf("• هنوز شواهد خطای تکرارشونده‌ی تأییدشده‌ای ثبت نشده است.")
      } else {
        summary.topMisconceptions.take(3).mapIndexed { idx, sig ->
          "${idx + 1}. ${sig.title} — ${sig.statusLabel}"
        }
      }

    val strengthsText =
      if (summary.strengthTopics.isEmpty()) "• هنوز مبحثی به تسلط چندجلسه‌ای نرسیده است."
      else summary.strengthTopics.joinToString("\n") { "✓ $it" }

    val weakText =
      if (summary.needsPracticeTopics.isEmpty()) "• مورد نیازمند تمرین فوری ثبت نشده است."
      else summary.needsPracticeTopics.joinToString("\n") { "• $it" }

    return PdfReportSections(
      headerTitle = "کارآگاه یادگیری — شناسنامه ذهنی من (ریاضی پایه نهم)",
      studentSubtitle = "دانش‌آموز: ${summary.studentName}",
      performanceLine =
        "خلاصه عملکرد واقعی: تعداد کل بررسی‌ها: ${summary.totalAttempts} | دقت کل: ${summary.overallAccuracyPercent}٪ | پرونده‌های حل‌شده: ${summary.solvedCasesCount} | چالش‌های قانع‌کردن کارآگاه: ${summary.convincedCasesCount} | مرورهای سررسید SM-2: ${summary.dueSm2Count}",
      misconceptionsLines = misconceptionsLines,
      strengthsText = strengthsText,
      needsPracticeText = weakText,
      calibrationNotes = summary.confidenceCalibrationNotes.take(3),
      footerText = "تولیدشده به‌صورت کاملاً محلی و آفلاین توسط اپلیکیشن کارآگاه یادگیری — ویژه جشنواره نوجوان خوارزمی",
    )
  }

  fun generatePdfBytes(summary: MentalProfileSummary): ByteArray {
    val sections = buildReportSections(summary)
    val pdf = PdfDocument()
    try {
      val pageWidth = 595 // A4 width in pt (72 dpi)
      val pageHeight = 842
      val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
      val page = pdf.startPage(pageInfo)
      val canvas = page.canvas

      val typeface =
        runCatching { ResourcesCompat.getFont(context, R.font.vazirmatn) }.getOrNull()
          ?: Typeface.DEFAULT

      // پس‌زمینه سفید و نوار سبز زیتونی بالا
      val bgPaint = Paint().apply { color = Color.parseColor("#FAFBF7") }
      canvas.drawRect(0f, 0f, pageWidth.toFloat(), pageHeight.toFloat(), bgPaint)

      val headerPaint = Paint().apply { color = Color.parseColor("#4B5E2A") }
      canvas.drawRect(0f, 0f, pageWidth.toFloat(), 96f, headerPaint)

      val margin = 36
      val contentWidth = pageWidth - margin * 2

      fun drawRtlText(
        text: String,
        x: Int,
        y: Float,
        sizeSp: Float,
        colorHex: Int,
        bold: Boolean = false,
        width: Int = contentWidth,
      ): Float {
        val tp =
          TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.textSize = sizeSp
            this.color = colorHex
            this.typeface =
              if (bold) Typeface.create(typeface, Typeface.BOLD) else typeface
          }
        val layout =
          StaticLayout.Builder.obtain(text, 0, text.length, tp, width)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setTextDirection(TextDirectionHeuristics.RTL)
            .setLineSpacing(4f, 1.15f)
            .build()
        canvas.save()
        canvas.translate(x.toFloat(), y)
        layout.draw(canvas)
        canvas.restore()
        return y + layout.height
      }

      drawRtlText(
        text = sections.headerTitle,
        x = margin,
        y = 24f,
        sizeSp = 17f,
        colorHex = Color.WHITE,
        bold = true,
      )
      drawRtlText(
        text = sections.studentSubtitle,
        x = margin,
        y = 56f,
        sizeSp = 12f,
        colorHex = Color.parseColor("#DCE7C8"),
      )

      var cursorY = 118f

      cursorY =
        drawRtlText(
          text = sections.performanceLine,
          x = margin,
          y = cursorY,
          sizeSp = 11.5f,
          colorHex = Color.parseColor("#1A2014"),
          bold = true,
        ) + 16f

      cursorY =
        drawRtlText(
          text = "سه سوءبرداشت پرتکرار (تشخیص احتمالی):",
          x = margin,
          y = cursorY,
          sizeSp = 13f,
          colorHex = Color.parseColor("#4B5E2A"),
          bold = true,
        ) + 6f

      sections.misconceptionsLines.forEach { line ->
        cursorY =
          drawRtlText(
            text = line,
            x = margin,
            y = cursorY,
            sizeSp = 11f,
            colorHex = Color.parseColor("#1A2014"),
          ) + 6f
      }
      cursorY += 8f

      cursorY =
        drawRtlText(
          text = "نقاط قوت (مباحث دارای تسلط چندجلسه‌ای):",
          x = margin,
          y = cursorY,
          sizeSp = 13f,
          colorHex = Color.parseColor("#2E7D32"),
          bold = true,
        ) + 6f

      cursorY =
        drawRtlText(
          text = sections.strengthsText,
          x = margin,
          y = cursorY,
          sizeSp = 11f,
          colorHex = Color.parseColor("#1A2014"),
        ) + 12f

      cursorY =
        drawRtlText(
          text = "مباحث نیازمند تمرین یا مرور:",
          x = margin,
          y = cursorY,
          sizeSp = 13f,
          colorHex = Color.parseColor("#C57B14"),
          bold = true,
        ) + 6f

      cursorY =
        drawRtlText(
          text = sections.needsPracticeText,
          x = margin,
          y = cursorY,
          sizeSp = 11f,
          colorHex = Color.parseColor("#1A2014"),
        ) + 12f

      if (sections.calibrationNotes.isNotEmpty()) {
        cursorY =
          drawRtlText(
            text = "تحلیل ماتریس اطمینان (۳×۲):",
            x = margin,
            y = cursorY,
            sizeSp = 13f,
            colorHex = Color.parseColor("#4B5E2A"),
            bold = true,
          ) + 6f
        sections.calibrationNotes.forEach { note ->
          cursorY =
            drawRtlText(
              text = "• $note",
              x = margin,
              y = cursorY,
              sizeSp = 10.5f,
              colorHex = Color.parseColor("#56614B"),
            ) + 4f
        }
      }

      drawRtlText(
        text = sections.footerText,
        x = margin,
        y = (pageHeight - 48).toFloat(),
        sizeSp = 9.5f,
        colorHex = Color.parseColor("#56614B"),
      )

      pdf.finishPage(page)
      val out = ByteArrayOutputStream()
      pdf.writeTo(out)
      return out.toByteArray()
    } finally {
      pdf.close()
    }
  }

  fun writePdfToStream(summary: MentalProfileSummary, outputStream: OutputStream) {
    val bytes = generatePdfBytes(summary)
    outputStream.use { it.write(bytes) }
  }
}

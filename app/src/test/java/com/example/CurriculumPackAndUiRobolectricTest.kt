package com.example

import android.content.Context
import android.graphics.Paint
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.test.core.app.ApplicationProvider
import com.example.data.content.ContentPackLoader
import com.example.data.export.MentalProfilePdfExporter
import com.example.domain.model.MentalProfileSummary
import com.example.domain.model.ProbabilisticMisconceptionSignal
import com.example.domain.model.TeacherReviewStatus
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CurriculumPackAndUiRobolectricTest {

  @Test
  fun `offline curriculum packs pass sha256 verification and contain 45 crime scenes and 12 teach cases`() =
    runTest {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val loader = ContentPackLoader(context)
      val curriculum = loader.loadCurriculum()

      assertEquals("math_9", curriculum.subject.id)
      assertEquals(3, curriculum.chapters.size)
      assertEquals(listOf(4, 5, 6), curriculum.chapters.map { it.officialNumber })
      assertEquals(45, curriculum.crimeSceneCases.size)
      assertEquals(12, curriculum.teachDetectiveCases.size)
      assertEquals(15, curriculum.misconceptionCatalog.size)
      assertTrue(
        curriculum.misconceptionCatalog.any { it.reviewStatus == TeacherReviewStatus.TEACHER_APPROVED }
      )
      assertTrue(
        curriculum.misconceptionCatalog.any { it.reviewStatus == TeacherReviewStatus.DRAFT }
      )
      assertTrue(curriculum.prerequisiteGraph.nodes.any { it.isQuickReminderOnly })
    }

  @Test
  fun `offline pdf exporter builds complete RTL Persian summary sections and StaticLayout`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val exporter = MentalProfilePdfExporter(context)
    val summary =
      MentalProfileSummary(
        studentName = "سارا احمدی",
        totalAttempts = 12,
        overallAccuracyPercent = 83,
        solvedCasesCount = 9,
        convincedCasesCount = 4,
        topMisconceptions =
          listOf(
            ProbabilisticMisconceptionSignal(
              misconceptionId = "mis_alg_binomial_middle",
              title = "حذف جمله وسط در مربع مجموع",
              probability = 0.6f,
              statusLabel = "احتمال بالای سوءبرداشت",
              evidenceCount = 3,
              isDefinitive = true,
              isTeacherApproved = true,
              prerequisiteTopicId = "math9_ch5_t1",
            )
          ),
        strengthTopics = listOf("قوانین توان و نماد علمی"),
        needsPracticeTopics = listOf("معادله خط و شیب"),
        confidenceCalibrationNotes = listOf("هم‌خوانی اطمینان و پاسخ درست مطلوب است."),
        dueSm2Count = 1,
      )

    val sections = exporter.buildReportSections(summary)
    assertTrue(sections.studentSubtitle.contains("سارا احمدی"))
    assertTrue(sections.performanceLine.contains("83٪"))
    assertTrue(sections.misconceptionsLines.first().contains("حذف جمله وسط در مربع مجموع"))
    assertTrue(sections.strengthsText.contains("قوانین توان و نماد علمی"))
    assertTrue(sections.needsPracticeText.contains("معادله خط و شیب"))

    // بررسی ساخت StaticLayout راست‌به‌چپ روی متن فارسی بدون خطا
    val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 12f }
    val layout =
      StaticLayout.Builder.obtain(sections.performanceLine, 0, sections.performanceLine.length, tp, 520)
        .setAlignment(Layout.Alignment.ALIGN_NORMAL)
        .setTextDirection(TextDirectionHeuristics.RTL)
        .build()
    assertTrue(layout.lineCount >= 1)
    assertTrue(layout.height > 0)
  }
}

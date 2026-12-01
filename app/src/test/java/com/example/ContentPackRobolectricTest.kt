package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import com.example.data.content.ContentPackLoader
import com.example.domain.model.TopicContentStatus
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ContentPackRobolectricTest {

  @get:Rule val composeRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun `all six official grade 9 content packs load cleanly and maintain honest integrity`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val loader = ContentPackLoader(context)
    val manifestText = context.assets.open("curriculum/manifest.json").bufferedReader().readText()
    val manifest = loader.json.decodeFromString<com.example.data.content.ContentPackManifest>(manifestText)
    manifest.subjects.forEach { entry ->
      val text = context.assets.open("curriculum/${entry.fileName}").bufferedReader().readText()
      loader.json.decodeFromString<com.example.data.content.SubjectPack>(text)
    }
    val curriculum = loader.loadCurriculum()

    assertEquals(6, curriculum.subjects.size)
    assertEquals(
      setOf("math", "science", "persian", "arabic", "english", "social"),
      curriculum.subjects.map { it.id }.toSet(),
    )

    // بررسی بانک ۵۰ سؤالی یکتا برای مبحث اول ریاضی
    val mathSetsTopic = curriculum.findTopic("math_ch1_t1")
    assertNotNull(mathSetsTopic)
    assertEquals(TopicContentStatus.COMPLETE, mathSetsTopic!!.contentStatus)
    val mathQuestions = mathSetsTopic.lesson!!.allQuestions
    assertEquals(50, mathQuestions.size)
    assertEquals(50, mathQuestions.map { it.id }.toSet().size)
    assertEquals(50, mathQuestions.map { it.prompt.trim() }.toSet().size)

    // بررسی سرفصل ثبت‌شده بدون محتوای ساختگی
    val syllabusOnlyTopic = curriculum.findTopic("math_ch7_t1")
    assertNotNull(syllabusOnlyTopic)
    assertEquals(TopicContentStatus.SYLLABUS_ONLY, syllabusOnlyTopic!!.contentStatus)
    assertEquals(0, syllabusOnlyTopic.actualQuestionCount)

    // بررسی صحت ساختار تک‌تک سؤال‌ها در هر شش درس
    curriculum.allTopics.forEach { topic ->
      val lesson = topic.lesson
      if (lesson != null) {
        assertTrue("Lesson in ${topic.id} must have objectives", lesson.objectives.isNotEmpty())
        lesson.allQuestions.forEach { q ->
          assertTrue("Question ${q.id} must have >= 3 options", q.options.size >= 3)
          assertTrue(
            "Question ${q.id} correctOptionId ${q.correctOptionId} missing from options",
            q.options.any { it.id == q.correctOptionId },
          )
          assertTrue("Question ${q.id} must have solution steps", q.stepByStepSolution.steps.isNotEmpty())
        }
      }
    }
  }

  @Test
  fun `main activity launches in rtl with primary navigation controls`() {
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("nav_home").assertIsDisplayed()
    composeRule.onNodeWithTag("nav_subjects").assertIsDisplayed()
    composeRule.onNodeWithTag("nav_detective").assertIsDisplayed()
    composeRule.onNodeWithTag("nav_reports").assertIsDisplayed()
    composeRule.onNodeWithTag("nav_profile").assertIsDisplayed()
  }
}

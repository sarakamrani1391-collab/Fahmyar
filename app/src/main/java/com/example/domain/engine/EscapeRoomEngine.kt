package com.example.domain.engine

import com.example.domain.model.EscapeClue
import com.example.domain.model.EscapeInteractiveObject
import com.example.domain.model.EscapePuzzle
import com.example.domain.model.EscapePuzzleInputType
import com.example.domain.model.EscapePuzzleSubmissionOutcome
import com.example.domain.model.EscapeRoomDefinition
import com.example.domain.model.EscapeRoomProgress
import com.example.domain.model.EscapeZone

/**
 * موتور منطقی اتاق‌های فرار ریاضی پایه نهم
 * مسئول اعتبارسنجی معماها، تحلیل علت خطا، مدیریت راهنما، بازشدن مسیرها و محاسبه امتیاز نهایی.
 */
class EscapeRoomEngine {

  fun initialProgress(room: EscapeRoomDefinition, nowMs: Long = System.currentTimeMillis()): EscapeRoomProgress {
    val firstZoneId = room.zones.minByOrNull { it.orderIndex }?.id ?: "zone_hall"
    return EscapeRoomProgress(
      roomId = room.id,
      currentZoneId = firstZoneId,
      startedAtMs = nowMs,
    )
  }

  fun isZoneUnlocked(zone: EscapeZone, progress: EscapeRoomProgress): Boolean {
    val req = zone.requiredSolvedPuzzleId ?: return true
    return req in progress.solvedPuzzleIds
  }

  fun isObjectUnlocked(obj: EscapeInteractiveObject, progress: EscapeRoomProgress): Boolean {
    return obj.requiredSolvedPuzzleIds.all { it in progress.solvedPuzzleIds }
  }

  fun computeLiveScore(room: EscapeRoomDefinition, progress: EscapeRoomProgress): Int {
    if (progress.solvedPuzzleIds.isEmpty() && !progress.isCompleted) {
      return 0
    }
    val solvedPoints =
      room.puzzles
        .filter { it.id in progress.solvedPuzzleIds }
        .sumOf { puzzle ->
          val hintsOnThis = progress.revealedHintCounts[puzzle.id] ?: 0
          (puzzle.basePoints - hintsOnThis * puzzle.hintPenalty).coerceAtLeast(50)
        }

    val wrongDeduction = progress.wrongAnswersCount * 15
    val completionBonus =
      if (progress.isCompleted) {
        val elapsedMinutes = (progress.elapsedTimeMs / 60_000L).toInt().coerceAtLeast(0)
        val speedBonus = (150 - elapsedMinutes * 10).coerceIn(30, 150)
        200 + speedBonus
      } else {
        0
      }

    return (solvedPoints + completionBonus - wrongDeduction).coerceAtLeast(if (progress.isCompleted) 100 else 0)
  }

  fun inspectObject(
    room: EscapeRoomDefinition,
    progress: EscapeRoomProgress,
    obj: EscapeInteractiveObject,
    nowMs: Long = System.currentTimeMillis(),
  ): Pair<EscapeRoomProgress, EscapeClue?> {
    val base = if (progress.startedAtMs == 0L) progress.copy(startedAtMs = nowMs) else progress
    if (!isObjectUnlocked(obj, base)) {
      return base to null
    }

    val updatedInspected = base.inspectedObjectIds + obj.id
    val clue = obj.clueRewardId?.let { room.clueById(it) }
    val updatedClues =
      if (clue != null) base.collectedClueIds + clue.id else base.collectedClueIds

    val newlyCollected =
      if (clue != null && clue.id !in base.collectedClueIds) clue else null

    val next =
      base.copy(
        inspectedObjectIds = updatedInspected,
        collectedClueIds = updatedClues,
      )
    val liveScore = computeLiveScore(room, next)
    return next.copy(
      finalScore = liveScore,
      bestScore = maxOf(next.bestScore, liveScore),
    ) to newlyCollected
  }

  fun moveToZone(
    room: EscapeRoomDefinition,
    progress: EscapeRoomProgress,
    targetZoneId: String,
    nowMs: Long = System.currentTimeMillis(),
  ): EscapeRoomProgress {
    val zone = room.zoneById(targetZoneId) ?: return progress
    if (!isZoneUnlocked(zone, progress)) return progress
    val base = if (progress.startedAtMs == 0L) progress.copy(startedAtMs = nowMs) else progress
    return base.copy(currentZoneId = zone.id)
  }

  fun revealNextHint(
    room: EscapeRoomDefinition,
    progress: EscapeRoomProgress,
    puzzle: EscapePuzzle,
  ): Pair<EscapeRoomProgress, String?> {
    val currentCount = progress.revealedHintCounts[puzzle.id] ?: 0
    if (currentCount >= puzzle.hints.size) {
      return progress to puzzle.hints.lastOrNull()
    }
    val nextHint = puzzle.hints[currentCount]
    val nextMap = progress.revealedHintCounts + (puzzle.id to (currentCount + 1))
    val nextProgress =
      progress.copy(
        revealedHintCounts = nextMap,
        hintsUsedCount = progress.hintsUsedCount + 1,
      )
    val liveScore = computeLiveScore(room, nextProgress)
    return nextProgress.copy(
      finalScore = liveScore,
      bestScore = maxOf(nextProgress.bestScore, liveScore),
    ) to nextHint
  }

  fun evaluatePuzzleSubmission(
    room: EscapeRoomDefinition,
    progress: EscapeRoomProgress,
    puzzle: EscapePuzzle,
    selectedOptionIds: Set<String> = emptySet(),
    numericInputText: String = "",
    selectedOrderedIds: List<String> = emptyList(),
    selectedBlankAnswers: Map<String, String> = emptyMap(),
    nowMs: Long = System.currentTimeMillis(),
  ): EscapePuzzleSubmissionOutcome {
    val base = if (progress.startedAtMs == 0L) progress.copy(startedAtMs = nowMs) else progress

    val isCorrect: Boolean
    val feedbackTitle: String
    val feedbackMessage: String

    when (puzzle.inputType) {
      EscapePuzzleInputType.SINGLE_CHOICE -> {
        val chosenId = selectedOptionIds.firstOrNull()
          ?: return EscapePuzzleSubmissionOutcome(
            isCorrect = false,
            feedbackTitle = "هنوز گزینه‌ای انتخاب نشده",
            feedbackMessage = "ابتدا یکی از گزینه‌ها را انتخاب کن و سپس دکمه بررسی را بزن.",
            stepByStepExplanation = emptyList(),
            misconceptionSummary = puzzle.misconceptionSummary,
            updatedProgress = base,
          )
        val chosenOption = puzzle.options.firstOrNull { it.id == chosenId }
        isCorrect = selectedOptionIds == puzzle.correctOptionIds
        if (isCorrect) {
          feedbackTitle = "قفل با موفقیت باز شد!"
          feedbackMessage = "تحلیل شما کاملاً دقیق بود و سازوکار این بخش بازگشایی شد."
        } else {
          feedbackTitle = "قفل هنوز قفل است — دام مفهومی!"
          feedbackMessage =
            chosenOption?.wrongFeedback?.takeIf { it.isNotBlank() }
              ?: "گزینه انتخابی با داده‌های مسئله سازگار نیست. راهنمای کارآگاه و توضیحات را بررسی کن."
        }
      }

      EscapePuzzleInputType.MULTI_SELECT -> {
        if (selectedOptionIds.isEmpty()) {
          return EscapePuzzleSubmissionOutcome(
            isCorrect = false,
            feedbackTitle = "هنوز گزینه‌ای انتخاب نشده",
            feedbackMessage = "دست‌کم یک گزینه را انتخاب کن و سپس قفل را بررسی کن.",
            stepByStepExplanation = emptyList(),
            misconceptionSummary = puzzle.misconceptionSummary,
            updatedProgress = base,
          )
        }
        isCorrect = selectedOptionIds == puzzle.correctOptionIds
        if (isCorrect) {
          feedbackTitle = "تمامی گزاره‌های درست شناسایی شدند!"
          feedbackMessage = "دقت عالی در تفکیک گزاره‌های درست و دام‌ها باعث باز شدن قفل شد."
        } else {
          val missing = puzzle.correctOptionIds - selectedOptionIds
          val wrongPicked = selectedOptionIds - puzzle.correctOptionIds
          val wrongReasons =
            wrongPicked.mapNotNull { id ->
              puzzle.options.firstOrNull { it.id == id }?.wrongFeedback?.takeIf { it.isNotBlank() }
            }
          feedbackTitle = "ترکیب انتخابی کامل یا دقیق نیست"
          feedbackMessage =
            buildString {
              if (wrongReasons.isNotEmpty()) {
                append(wrongReasons.joinToString("\n• ", prefix = "• "))
              }
              if (missing.isNotEmpty()) {
                if (isNotEmpty()) append("\n")
                append("توجه کن: هنوز ${missing.size} گزاره درست دیگر را انتخاب نکرده‌ای.")
              }
              if (isEmpty()) {
                append("مجموعه انتخاب‌ها را دوباره با تعریف رسمی مقایسه کن.")
              }
            }
        }
      }

      EscapePuzzleInputType.NUMERIC_INPUT -> {
        val normalized = normalizeDigitsToAscii(numericInputText).trim()
        val parsed = normalized.toIntOrNull()
        val expected = puzzle.expectedNumericAnswer
        isCorrect = parsed != null && expected != null && parsed == expected
        if (isCorrect) {
          feedbackTitle = "رمز عددی صحیح وارد شد!"
          feedbackMessage = "محاسبه دقیق شما مدار امنیتی این ایستگاه را غیرفعال کرد."
        } else if (parsed == null) {
          feedbackTitle = "ورودی نامعتبر"
          feedbackMessage = "لطفاً یک عدد صحیح معتبر برای رمز قفل وارد کن."
          return EscapePuzzleSubmissionOutcome(
            isCorrect = false,
            feedbackTitle = feedbackTitle,
            feedbackMessage = feedbackMessage,
            stepByStepExplanation = emptyList(),
            misconceptionSummary = puzzle.misconceptionSummary,
            updatedProgress = base,
          )
        } else {
          feedbackTitle = "رمز عددی نادرست است"
          feedbackMessage =
            puzzle.numericMisconceptionHints[parsed]
              ?: "عدد «$parsed» قفل را باز نکرد. روابط مسئله یا سرنخ کارآگاه را دوباره بررسی کن."
        }
      }

      EscapePuzzleInputType.ORDERING -> {
        val target = puzzle.orderingTargetIds
        if (selectedOrderedIds.size != target.size) {
          return EscapePuzzleSubmissionOutcome(
            isCorrect = false,
            feedbackTitle = "چینش هنوز کامل نیست",
            feedbackMessage = "همه ${target.size} مورد را به ترتیب خواسته‌شده بچین و سپس ثبت کن.",
            stepByStepExplanation = emptyList(),
            misconceptionSummary = puzzle.misconceptionSummary,
            updatedProgress = base,
          )
        }
        isCorrect = selectedOrderedIds == target
        if (isCorrect) {
          feedbackTitle = "ترتیب منطقی دقیقاً قفل شد!"
          feedbackMessage = "چینش مرحله‌به‌مرحله یا ترتیبی شما کاملاً درست است و سازوکار باز شد."
        } else {
          val firstMismatchIdx = selectedOrderedIds.indices.firstOrNull { selectedOrderedIds[it] != target[it] } ?: 0
          val pickedId = selectedOrderedIds[firstMismatchIdx]
          val pickedOpt = puzzle.options.firstOrNull { it.id == pickedId }
          feedbackTitle = "ترتیب انتخابی ایراد دارد"
          feedbackMessage =
            pickedOpt?.wrongFeedback?.takeIf { it.isNotBlank() }
              ?: "در جایگاه ${firstMismatchIdx + 1}، عضو «${pickedOpt?.label ?: pickedId}» در ترتیب درست خود قرار ندارد. دو عضو نزدیک را دوباره مقایسه کن."
        }
      }

      EscapePuzzleInputType.MULTI_BLANK -> {
        val slots = puzzle.blankSlots
        val unansweredCount = slots.count { selectedBlankAnswers[it.id].isNullOrBlank() }
        if (unansweredCount > 0) {
          return EscapePuzzleSubmissionOutcome(
            isCorrect = false,
            feedbackTitle = "تکمیل جای‌خالی‌ها کامل نیست",
            feedbackMessage = "هنوز $unansweredCount بخش خالی مانده است؛ همه خانه‌ها را پر کن و دوباره بررسی بزن.",
            stepByStepExplanation = emptyList(),
            misconceptionSummary = puzzle.misconceptionSummary,
            updatedProgress = base,
          )
        }
        val wrongSlots = slots.filter { selectedBlankAnswers[it.id] != it.correctChoiceId }
        isCorrect = wrongSlots.isEmpty() && slots.isNotEmpty()
        if (isCorrect) {
          feedbackTitle = "تمامی بخش‌ها دقیقاً تکمیل شدند!"
          feedbackMessage = "تحلیل چندبخشی شما بدون هیچ خطایی قفل ایستگاه را گشود."
        } else {
          val firstWrong = wrongSlots.first()
          val chosenChoiceId = selectedBlankAnswers[firstWrong.id]
          val chosenOpt = firstWrong.choices.firstOrNull { it.id == chosenChoiceId }
          feedbackTitle = "در ${wrongSlots.size} بخش نیاز به بازنگری هست"
          feedbackMessage =
            chosenOpt?.wrongFeedback?.takeIf { it.isNotBlank() }
              ?: "بخش «${firstWrong.prompt}» دقیق نیست؛ گزینه انتخابی را با شرط مسئله تطبیق بده."
        }
      }
    }

    val wasAlreadySolved = puzzle.id in base.solvedPuzzleIds
    return if (isCorrect) {
      val updatedSolved = base.solvedPuzzleIds + puzzle.id
      val linkedObject = room.objects.firstOrNull { it.puzzleId == puzzle.id }
      val rewardClue = linkedObject?.clueRewardId?.let { room.clueById(it) }
      val updatedClues =
        if (rewardClue != null) base.collectedClueIds + rewardClue.id else base.collectedClueIds
      val unlockedZone =
        linkedObject?.unlocksZoneId?.let { room.zoneById(it) }?.title

      val allSolved = updatedSolved.containsAll(room.puzzles.map { it.id })
      val justCompleted = allSolved && !base.isCompleted

      val updated =
        base.copy(
          solvedPuzzleIds = updatedSolved,
          collectedClueIds = updatedClues,
          correctAnswersCount =
            if (wasAlreadySolved) base.correctAnswersCount else base.correctAnswersCount + 1,
          isCompleted = base.isCompleted || allSolved,
          completedAtMs =
            if (justCompleted) nowMs else base.completedAtMs,
        )
      val scoreBefore = base.finalScore
      val scoreAfter = computeLiveScore(room, updated)
      val finalUpdated = updated.copy(
        finalScore = scoreAfter,
        bestScore = maxOf(base.bestScore, scoreAfter),
      )

      EscapePuzzleSubmissionOutcome(
        isCorrect = true,
        feedbackTitle = feedbackTitle,
        feedbackMessage = feedbackMessage,
        stepByStepExplanation = puzzle.stepByStepExplanation,
        misconceptionSummary = puzzle.misconceptionSummary,
        unlockedNextZoneTitle = unlockedZone,
        newlyCollectedClue =
          if (rewardClue != null && rewardClue.id !in base.collectedClueIds) rewardClue else null,
        roomJustCompleted = justCompleted,
        pointsDelta = (scoreAfter - scoreBefore).coerceAtLeast(0),
        updatedProgress = finalUpdated,
      )
    } else {
      val nextAttemptForPuzzle = (base.wrongAttemptsByPuzzle[puzzle.id] ?: 0) + 1
      val updatedWrongMap = base.wrongAttemptsByPuzzle + (puzzle.id to nextAttemptForPuzzle)
      val adaptiveScaffold =
        when {
          nextAttemptForPuzzle >= 3 && puzzle.hints.isNotEmpty() -> {
            val hintText = puzzle.hints.last()
            "$feedbackMessage\n\nسرنخ کمکی خودکار (بدون جریمه امتیاز): $hintText"
          }
          nextAttemptForPuzzle == 2 && puzzle.hints.isNotEmpty() -> {
            val hintText = puzzle.hints.first()
            "$feedbackMessage\n\nپیشنهاد کارآگاه پس از ۲ تلاش: $hintText"
          }
          else -> feedbackMessage
        }

      val updated =
        base.copy(
          wrongAnswersCount = base.wrongAnswersCount + 1,
          wrongAttemptsByPuzzle = updatedWrongMap,
        )
      val scoreAfter = computeLiveScore(room, updated)
      val finalUpdated = updated.copy(
        finalScore = scoreAfter,
        bestScore = maxOf(base.bestScore, scoreAfter),
      )

      EscapePuzzleSubmissionOutcome(
        isCorrect = false,
        feedbackTitle = feedbackTitle,
        feedbackMessage = adaptiveScaffold,
        stepByStepExplanation = emptyList(),
        misconceptionSummary = puzzle.misconceptionSummary,
        pointsDelta = scoreAfter - base.finalScore,
        updatedProgress = finalUpdated,
      )
    }
  }

  companion object {
    fun normalizeDigitsToAscii(input: String): String {
      val sb = StringBuilder(input.length)
      for (ch in input) {
        when (ch) {
          in '۰'..'۹' -> sb.append(('0'.code + (ch.code - '۰'.code)).toChar())
          in '٠'..'٩' -> sb.append(('0'.code + (ch.code - '٠'.code)).toChar())
          '−', '–', '﹣' -> sb.append('-')
          '﹢' -> sb.append('+')
          ' ', '\t', '\n', '\r', '\u200C', '\u066C', ',', '،' -> Unit
          else -> sb.append(ch)
        }
      }
      return sb.toString()
    }
  }
}

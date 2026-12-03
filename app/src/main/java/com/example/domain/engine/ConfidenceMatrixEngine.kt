package com.example.domain.engine

import com.example.domain.model.AttemptRecord
import com.example.domain.model.ConfidenceLevel
import com.example.domain.model.ConfidenceOutcomeCell

/**
 * ماتریس کامل ۳×۲ اطمینان (ConfidenceLevel × درستی پاسخ)
 * ۶ حالت مجزا با برچسب‌های احتمالی و وزن تسلط.
 */
class ConfidenceMatrixEngine {

  fun classify(confidence: ConfidenceLevel, isCorrect: Boolean): ConfidenceOutcomeCell {
    return when (confidence) {
      ConfidenceLevel.CERTAIN ->
        if (isCorrect) ConfidenceOutcomeCell.CERTAIN_CORRECT
        else ConfidenceOutcomeCell.CERTAIN_WRONG
      ConfidenceLevel.HESITANT ->
        if (isCorrect) ConfidenceOutcomeCell.HESITANT_CORRECT
        else ConfidenceOutcomeCell.HESITANT_WRONG
      ConfidenceLevel.GUESSING ->
        if (isCorrect) ConfidenceOutcomeCell.GUESSING_CORRECT
        else ConfidenceOutcomeCell.GUESSING_WRONG
    }
  }

  fun summarizeCalibration(attempts: List<AttemptRecord>): List<String> {
    if (attempts.isEmpty()) return emptyList()
    val notes = mutableListOf<String>()
    val certainWrong = attempts.count { it.outcomeCell == ConfidenceOutcomeCell.CERTAIN_WRONG }
    val guessingCorrect = attempts.count { it.outcomeCell == ConfidenceOutcomeCell.GUESSING_CORRECT }
    val certainCorrect = attempts.count { it.outcomeCell == ConfidenceOutcomeCell.CERTAIN_CORRECT }
    val hesitantCorrect = attempts.count { it.outcomeCell == ConfidenceOutcomeCell.HESITANT_CORRECT }

    if (certainWrong >= 2) {
      notes.add("در $certainWrong مورد با اطمینان بالا گزینه اشتباه انتخاب شده؛ احتمالاً یک باور غلط پنهان نیاز به بررسی در بخش «به کارآگاه یاد بده» دارد.")
    }
    if (guessingCorrect >= 2) {
      notes.add("$guessingCorrect پاسخ درستِ حدسی ثبت شده که در تسلط نهایی محاسبه نمی‌شوند تا ارزیابی واقعی بماند.")
    }
    if (hesitantCorrect >= 2) {
      notes.add("در $hesitantCorrect مورد پاسخ درست همراه با تردید بوده؛ مرور فاصله‌دار به تثبیت اعتمادبه‌نفس علمی کمک می‌کند.")
    }
    if (certainCorrect >= 4 && certainWrong == 0) {
      notes.add("هم‌خوانی اطمینان با پاسخ‌های درست بسیار خوب است ($certainCorrect مورد تسلط آگاهانه).")
    }
    return notes
  }
}

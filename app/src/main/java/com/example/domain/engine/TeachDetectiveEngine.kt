package com.example.domain.engine

import com.example.domain.model.DetectiveMood
import com.example.domain.model.TeachDetectiveCase
import com.example.domain.model.TeachEvaluationResult
import com.example.domain.model.TeachEvaluationRule
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * موتور منطقی مکانیزم ب: «به کارآگاه یاد بده»
 * کاملاً آفلاین و بدون AI ابری؛ درستی مثال نقض را با محاسبه واقعی فرمول بررسی می‌کند،
 * نه با تطبیق تصادفی یا شانسی، و اگر استدلال ناقص باشد پرسش چالشی بعدی می‌پرسد.
 */
class TeachDetectiveEngine {

  fun evaluate(
    teachCase: TeachDetectiveCase,
    firstValue: Int,
    secondValue: Int,
    selectedReasoningAnswers: Map<Int, String>,
  ): TeachEvaluationResult {
    val counterEval = checkCounterExample(teachCase.evaluationRule, firstValue, secondValue)

    val totalBlanks = teachCase.reasoningBlanks.size
    val correctBlanks =
      teachCase.reasoningBlanks.indices.count { idx ->
        selectedReasoningAnswers[idx] == teachCase.reasoningBlanks[idx].correctOption
      }
    val allBlanksAnswered = selectedReasoningAnswers.size >= totalBlanks
    val isReasoningComplete = totalBlanks > 0 && correctBlanks == totalBlanks

    val reasoningFeedback =
      when {
        !allBlanksAnswered -> "برای قانع کردن کارآگاه، گام استدلال را هم تکمیل کن."
        isReasoningComplete -> "استدلال ساختاریافته دقیقاً نشان داد چرا باور کارآگاه غلط بوده است."
        else -> "مثال نقض خوب است، اما بخشی از استدلال هنوز با منطق ریاضی هم‌خوان نیست ($correctBlanks از $totalBlanks گام درست)."
      }

    val isConvinced = counterEval.isValid && isReasoningComplete

    val followUpPrompt: String? =
      when {
        isConvinced -> null
        !counterEval.isValid -> counterEval.followUpQuestion
        !allBlanksAnswered -> "عددهای نقضت خوب بودند! حالا به من بگو دقیقاً چرا این دو طرف با هم برابر نشدند؟"
        else -> "اختلاف عددی را نشان دادی، اما استدلالت هنوز قانع‌کننده نیست؛ دوباره بخش علت را بررسی کن."
      }

    val mood =
      when {
        isConvinced -> DetectiveMood.CONVINCED
        !counterEval.isValid -> DetectiveMood.THINKING
        else -> DetectiveMood.SURPRISED
      }

    return TeachEvaluationResult(
      isCounterExampleValid = counterEval.isValid,
      counterExampleFeedback = counterEval.feedback,
      lhsDisplay = counterEval.lhsText,
      rhsDisplay = counterEval.rhsText,
      isReasoningComplete = isReasoningComplete,
      reasoningFeedback = reasoningFeedback,
      isConvinced = isConvinced,
      detectiveFollowUpPrompt = followUpPrompt,
      detectiveMood = mood,
    )
  }

  private data class CounterCheck(
    val isValid: Boolean,
    val lhsText: String,
    val rhsText: String,
    val feedback: String,
    val followUpQuestion: String,
  )

  private fun checkCounterExample(rule: TeachEvaluationRule, a: Int, b: Int): CounterCheck {
    return when (rule) {
      TeachEvaluationRule.BINOMIAL_SUM_COUNTEREXAMPLE -> {
        val lhs = (a + b) * (a + b)
        val rhs = a * a + b * b
        val valid = lhs != rhs
        CounterCheck(
          isValid = valid,
          lhsText = "($a + $b)² = $lhs",
          rhsText = "$a² + $b² = $rhs",
          feedback =
            if (valid) "مثال نقض معتبر است! $lhs ≠ $rhs (اختلاف = ${lhs - rhs}، یعنی همان 2ab)."
            else "با a=$a و b=$b دو طرف هر دو برابر $lhs شدند!",
          followUpQuestion = "اینجا هر دو طرف برابر $lhs شدند چون جمله 2ab صفر شد! اگر دو عدد غیرصفر مثل a=1 و b=2 بگذاریم چه؟",
        )
      }

      TeachEvaluationRule.BINOMIAL_DIFF_COUNTEREXAMPLE -> {
        val lhs = (a - b) * (a - b)
        val rhs = a * a - b * b
        val valid = lhs != rhs
        CounterCheck(
          isValid = valid,
          lhsText = "($a - $b)² = $lhs",
          rhsText = "$a² - $b² = $rhs",
          feedback =
            if (valid) "مثال نقض دقیق است: $lhs ≠ $rhs."
            else "برای a=$a و b=$b هر دو عبارت برابر $lhs شدند!",
          followUpQuestion = "این انتخاب تصادفاً دو طرف را مساوی کرد (مثلاً b=0 یا a=b). عددهایی انتخاب کن که a≠b و b≠0 باشند!",
        )
      }

      TeachEvaluationRule.POWER_PRODUCT_EXPONENT_ADD -> {
        // پایه = 2، بررسی 2^a * 2^b در برابر 2^(a*b) vs 2^(a+b)
        val lhsExp = a + b
        val rhsExp = a * b
        val valid = lhsExp != rhsExp
        CounterCheck(
          isValid = valid,
          lhsText = "2^$a × 2^$b = 2^($a+$b) = 2^$lhsExp",
          rhsText = "ادعای غلط کارآگاه: 2^($a×$b) = 2^$rhsExp",
          feedback =
            if (valid) "مثال نقض دقیق است: توان واقعی $lhsExp است نه $rhsExp."
            else "برای توان‌های $a و $b، اتفاقاً $a+$b = $a×$b = $lhsExp شد!",
          followUpQuestion = "مثلاً برای m=2 و n=2 حاصل جمع و ضرب هر دو ۴ می‌شود! توان‌های دیگری امتحان کن تا کارآگاه قانع شود.",
        )
      }

      TeachEvaluationRule.NEGATIVE_BASE_EVEN_POWER -> {
        // بررسی (-a)^2 در برابر -(a^2)
        val lhs = (-a) * (-a)
        val rhs = -(a * a)
        val valid = lhs != rhs
        CounterCheck(
          isValid = valid,
          lhsText = "(-$a)² = $lhs",
          rhsText = "-($a²) = $rhs",
          feedback =
            if (valid) "عالی! (-$a)² = $lhs مثبت است اما -$a² = $rhs منفی است."
            else "برای صفر هر دو طرف صفر می‌شوند!",
          followUpQuestion = "با عدد صفر علامت مثبت و منفی تفاوتی نمی‌سازد! یک عدد غیرصفر مثل x=3 امتحان کن.",
        )
      }

      TeachEvaluationRule.SQRT_OF_SUM_COUNTEREXAMPLE -> {
        // اعدادی مثل a=9, b=16 که جذر تکی رند دارند ولی sqrt(a+b) != sqrt(a)+sqrt(b)
        val sa = sqrt(a.toDouble())
        val sb = sqrt(b.toDouble())
        val sumRoot = sqrt((a + b).toDouble())
        val valid = a > 0 && b > 0 && kotlin.math.abs(sumRoot - (sa + sb)) > 1e-6
        val sumRounded = ((sumRoot * 100).toInt()) / 100.0
        val sepRounded = (((sa + sb) * 100).toInt()) / 100.0
        CounterCheck(
          isValid = valid,
          lhsText = "√($a + $b) = √${a + b} ≈ $sumRounded",
          rhsText = "√$a + √$b ≈ $sepRounded",
          feedback =
            if (valid) "کاملاً درست! √${a + b} ≈ $sumRounded با $sepRounded برابر نیست."
            else "اگر یکی از عددها صفر یا منفی باشد، مثال نقض خوبی برای رادیکال جمع نیست!",
          followUpQuestion = "برای نقض این ادعا دو عدد مثبت (مثل ۹ و ۱۶) انتخاب کن تا تفاوت √(a+b) و √a+√b کاملاً روشن شود.",
        )
      }

      TeachEvaluationRule.NEGATIVE_EXPONENT_NOT_NEGATIVE_SIGN -> {
        // a^(-b) در برابر -(a^b) برای a >= 2 و b >= 1
        val lhsVal = if (a != 0) a.toDouble().pow(-b.toDouble()) else 0.0
        val rhsVal = -(a.toDouble().pow(b.toDouble()))
        val valid = a > 1 && b >= 1 && kotlin.math.abs(lhsVal - rhsVal) > 1e-6
        CounterCheck(
          isValid = valid,
          lhsText = "$a^(-$b) = 1/${a.toDouble().pow(b.toDouble()).toInt()} (مثبت)",
          rhsText = "-($a^$b) = ${rhsVal.toInt()} (منفی)",
          feedback =
            if (valid) "مثال نقض روشن است: توان منفی عدد را معکوس و مثبت نگه می‌دارد، نه منفی!"
            else "برای پایه $a و توان $b بررسی توان منفی گویا نیست.",
          followUpQuestion = "پایه مثبت بزرگ‌تر از ۱ (مثل ۲ یا ۳) و توان مثبت (مثل ۲) انتخاب کن تا معکوس بودن در برابر منفی بودن دیده شود.",
        )
      }

      TeachEvaluationRule.POWER_OF_ZERO_ONE -> {
        val sum = a + b
        val valid = sum != 0
        CounterCheck(
          isValid = valid,
          lhsText = "($a + $b)^0 = ($sum)^0 = 1",
          rhsText = "ادعای غلط کارآگاه: 0",
          feedback =
            if (valid) "مثال نقض معتبر است: هر پایه غیرصفر ($sum) به توان صفر برابر ۱ است."
            else "اینجا پایه صفر شد (0^0 تعریف‌نشده است)!",
          followUpQuestion = "مجموع دو عدد نباید صفر شود! عددهایی بگذار که پایه غیرصفر شود.",
        )
      }

      TeachEvaluationRule.DISTRIBUTIVE_MINUS_OVER_PAREN -> {
        // -(a - b) در برابر -a - b
        val lhs = -(a - b)
        val rhs = -a - b
        val valid = lhs != rhs
        CounterCheck(
          isValid = valid,
          lhsText = "-($a - $b) = ${-a} + $b = $lhs",
          rhsText = "ادعای غلط: -$a - $b = $rhs",
          feedback =
            if (valid) "درست است! منفی پشت پرانتز علامت هر دو جمله را تغییر می‌دهد: $lhs ≠ $rhs."
            else "برای b=0 هر دو طرف برابر ${-a} می‌شوند!",
          followUpQuestion = "اگر عدد دوم صفر باشد تغییر علامتش دیده نمی‌شود! یک b غیرصفر انتخاب کن.",
        )
      }

      TeachEvaluationRule.INEQUALITY_FLIP_NEGATIVE_DIV -> {
        // بررسی نامعادله -2x < b با جایگذاری عدد آزمایشی a = x
        // اگر کارآگاه بگوید x < -b/2، مقدار x در بازه x > -b/2 که نامعادله اصلی را درست می‌کند نقضش می‌کند
        val threshold = -b / 2.0
        val satisfiesOriginal = (-2 * a) < b
        val contradictsWrongClaim = a >= threshold
        val valid = satisfiesOriginal && contradictsWrongClaim
        CounterCheck(
          isValid = valid,
          lhsText = "در نامعادله اصلی: -2($a) = ${-2 * a} < $b (${if (satisfiesOriginal) "درست" else "غلط"})",
          rhsText = "ادعای غلط کارآگاه: $a < $threshold (${if (!contradictsWrongClaim) "درست" else "غلط"})",
          feedback =
            if (valid) "آفرین! x=$a در نامعادله اصلی صدق می‌کند اما ادعای کارآگاه ($a < $threshold) را نقض می‌کند؛ پس جهت نامعادله باید برعکس شود."
            else "عدد x=$a ادعای کارآگاه را نقض نکرد! عددی انتخاب کن که -2x < $b را درست کند ولی کمتر از $threshold نباشد.",
          followUpQuestion = "کارآگاه ادعا می‌کند جواب x < $threshold است؛ عددی بزرگ‌تر از $threshold امتحان کن که در -2x < $b صدق کند!",
        )
      }

      TeachEvaluationRule.SLOPE_RISE_OVER_RUN -> {
        // دو نقطه (0,0) و (a, b) -> شیب واقعی b/a در برابر ادعای غلط a/b
        val valid = a != 0 && b != 0 && kotlin.math.abs(a) != kotlin.math.abs(b)
        CounterCheck(
          isValid = valid,
          lhsText = "شیب درست Δy/Δx = $b/$a",
          rhsText = "ادعای غلط کارآگاه Δx/Δy = $a/$b",
          feedback =
            if (valid) "عالی! تغییر عرض ($b) تقسیم بر تغییر طول ($a) با برعکس آن برابر نیست."
            else "اگر Δx و Δy برابر یا صفر باشند تفاوت فرمول دیده نمی‌شود!",
          followUpQuestion = "مقدارهای متفاوت و غیرصفر برای Δx و Δy انتخاب کن (مثلاً Δx=2 و Δy=6) تا تفاوت شیب دیده شود.",
        )
      }

      TeachEvaluationRule.LINE_INTERCEPT_X_ZERO -> {
        // خط y = 2x + b در نقطه (0, b) محور y را قطع می‌کند؛ کارآگاه ادعا می‌کند (b, 0) روی خط است
        val lhsAtZero = 2 * 0 + b
        val rhsAtWrongPoint = 2 * b + b
        val valid = b != 0 && lhsAtZero != 0 && rhsAtWrongPoint != 0
        CounterCheck(
          isValid = valid,
          lhsText = "در x=0: y = 2(0) + $b = $lhsAtZero (روی محور عرض‌ها)",
          rhsText = "در نقطه ادعایی ($b, 0): 2($b)+$b = $rhsAtWrongPoint ≠ 0",
          feedback =
            if (valid) "دقیقاً! عرض از مبدأ یعنی مقدار y وقتی x=0 است، نه اینکه x=$b باشد."
            else "برای b=0 خط از مبدأ می‌گذرد و هر دو نقطه یکی می‌شوند!",
          followUpQuestion = "یک عرض از مبدأ غیرصفر (مثل b=4) انتخاب کن تا نشان دهی نقطه (b, 0) روی خط y = 2x + b نیست.",
        )
      }

      TeachEvaluationRule.SYSTEM_SUBSTITUTION_BOTH_VARS -> {
        // دستگاه: x + y = 5 و x - y = 1 (جواب x=3, y=2)
        // کارآگاه ادعا می‌کند هر زوجی که فقط در معادله اول صدق کند جواب دستگاه است (مثل x=4, y=1)
        val eq1 = a + b == 5
        val eq2 = a - b == 1
        val valid = eq1 && !eq2
        CounterCheck(
          isValid = valid,
          lhsText = "معادله اول: $a + $b = ${a + b} (درست: ${if (eq1) "بله" else "خیر"})",
          rhsText = "معادله دوم: $a - $b = ${a - b} (برابر ۱: ${if (eq2) "بله" else "خیر"})",
          feedback =
            if (valid) "مثال نقض عالی است! ($a, $b) در معادله اول صدق کرد ولی در معادله دوم غلط است، پس جواب دستگاه نیست."
            else if (eq1 && eq2) "($a, $b) تصادفاً جواب واقعی دستگاه است و ادعای غلط کارآگاه را نقض نمی‌کند!"
            else "($a, $b) حتی در معادله اول (x + y = 5) هم صدق نکرد!",
          followUpQuestion = "زوجی انتخاب کن که جمعشان ۵ شود ولی تفاضلشان ۱ نشود (مثلاً ۴ و ۱ یا ۵ و ۰)!",
        )
      }
    }
  }
}

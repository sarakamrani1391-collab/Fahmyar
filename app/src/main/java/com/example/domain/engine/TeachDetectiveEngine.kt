package com.example.domain.engine

import com.example.domain.model.DetectiveMood
import com.example.domain.model.TeachDetectiveCase
import com.example.domain.model.TeachEvaluationResult
import com.example.domain.model.TeachEvaluationRule
import java.math.BigInteger
import kotlin.math.abs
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

  private fun checkCounterExample(rule: TeachEvaluationRule, aInt: Int, bInt: Int): CounterCheck {
    val a = aInt.toLong()
    val b = bInt.toLong()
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
        val valid = a > 0 && b > 0 && abs(sumRoot - (sa + sb)) > 1e-6
        val sumRounded = ((sumRoot * 100).toLong()) / 100.0
        val sepRounded = (((sa + sb) * 100).toLong()) / 100.0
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
        val safeExp = bInt.coerceIn(0, 30)
        val positivePow =
          if (a > 1 && bInt >= 1) BigInteger.valueOf(a).pow(safeExp).toString()
          else "0"
        val valid = a > 1 && bInt >= 1
        CounterCheck(
          isValid = valid,
          lhsText = if (valid) "$a^(-$b) = 1/$positivePow (مثبت)" else "$a^(-$b)",
          rhsText = if (valid) "-($a^$b) = -$positivePow (منفی)" else "-($a^$b)",
          feedback =
            if (valid) "مثال نقض روشن است: توان منفی عدد را معکوس و مثبت نگه می‌دارد، نه منفی!"
            else "برای پایه $a و توان $b بررسی توان منفی گویا نیست.",
          followUpQuestion = "پایه مثبت بزرگ‌تر از ۱ (مثل ۲ یا ۳) و توان مثبت (مثل ۲) انتخاب کن تا معکوس بودن در برابر منفی بودن دیده شود.",
        )
      }

      TeachEvaluationRule.POWER_OF_ZERO_ONE -> {
        val sum = a + b
        val valid = sum != 0L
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
        val valid = a != 0L && b != 0L && abs(a) != abs(b)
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
        val lhsAtZero = 2L * 0L + b
        val rhsAtWrongPoint = 2L * b + b
        val valid = b != 0L && lhsAtZero != 0L && rhsAtWrongPoint != 0L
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
        val eq1 = a + b == 5L
        val eq2 = a - b == 1L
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

      TeachEvaluationRule.COMMON_TERM_BINOMIAL_PRODUCT -> {
        // در x=1 بررسی (1+a)(1+b) در برابر 1 + a*b
        val lhs = (1 + a) * (1 + b)
        val rhs = 1 + a * b
        val valid = lhs != rhs
        CounterCheck(
          isValid = valid,
          lhsText = "در x=1: (1 + $a)(1 + $b) = $lhs",
          rhsText = "ادعای غلط کارآگاه: 1² + ($a×$b) = $rhs",
          feedback =
            if (valid) "مثال نقض معتبر است! $lhs ≠ $rhs (اختلاف = ${(a + b)}×1 به علت جمله میانی (a+b)x)."
            else "چون $a + $b = 0 شد، اتفاقاً اتحاد مزدوج رخ داد و جمله وسط از بین رفت!",
          followUpQuestion = "اگر a و b قرینه هم نباشند (a + b ≠ 0)، آن‌وقت جمله (a+b)x ظاهر می‌شود؛ دو عدد با جمع غیرصفر انتخاب کن.",
        )
      }

      TeachEvaluationRule.SET_UNION_CARDINALITY_OVERCOUNT -> {
        // a = تعداد اعضای مشترک n(A ∩ B), b = تعداد اعضای اختصاصی هر مجموعه
        val onlyCount = b.coerceAtLeast(1L)
        val setA = onlyCount + a
        val setB = onlyCount + a
        val actualUnion = 2L * onlyCount + a
        val wrongUnion = setA + setB
        val valid = a > 0L && b > 0L && actualUnion != wrongUnion
        CounterCheck(
          isValid = valid,
          lhsText = "تعداد واقعی n(A ∪ B) = $actualUnion (اشتراک = $a)",
          rhsText = "ادعای غلط کارآگاه: n(A) + n(B) = $setA + $setB = $wrongUnion",
          feedback =
            if (valid) "دقیق است! اعضای مشترک ($a عضو) دو بار شمرده شدند؛ پس جمع $wrongUnion غلط و مقدار واقعی $actualUnion است."
            else "اینجا دو مجموعه جدا از هم هستند (اشتراک = $a) یا عضو اختصاصی مثبت نیست؛ برای نقض باید اشتراک ناتهی باشد!",
          followUpQuestion = "وقتی اشتراک صفر باشد مجموعه‌ها جدا هستند و جمع درست است؛ اگر حداقل ۱ عضو مشترک ($a > 0) داشته باشند چه؟",
        )
      }

      TeachEvaluationRule.SET_DIFFERENCE_NOT_COMMUTATIVE -> {
        // A = {1..a}, B = {1..b} (هر دو ناتهی)
        val valid = a > 0L && b > 0L && a != b
        val aMinusBCount = (a - b).coerceAtLeast(0L)
        val bMinusACount = (b - a).coerceAtLeast(0L)
        CounterCheck(
          isValid = valid,
          lhsText = "برای A={1..$a} و B={1..$b}: تعداد اعضای A − B برابر $aMinusBCount",
          rhsText = "تعداد اعضای B − A برابر $bMinusACount",
          feedback =
            if (valid) "مثال نقض روشن است! A − B ($aMinusBCount عضو) با B − A ($bMinusACount عضو) برابر نیست."
            else "چون تعداد اعضای دو مجموعه برابر (یا نامعتبر) انتخاب شد، تفاضل هر دو یکسان درآمد!",
          followUpQuestion = "اگر دو مجموعه اندازه متفاوت مثلاً A با ۴ عضو و B با ۲ عضو انتخاب کنی، آیا A − B و B − A هنوز برابرند؟",
        )
      }

      TeachEvaluationRule.ABS_VALUE_SUM_NOT_SUM_ABS -> {
        val lhs = kotlin.math.abs(a + b)
        val rhs = kotlin.math.abs(a) + kotlin.math.abs(b)
        val valid = lhs != rhs
        CounterCheck(
          isValid = valid,
          lhsText = "|$a + ($b)| = |$a + $b| = $lhs",
          rhsText = "|$a| + |$b| = $rhs",
          feedback =
            if (valid) "عالی! چون یکی مثبت و یکی منفی است، در جمع اثر هم را خنثی می‌کنند و $lhs < $rhs می‌شود."
            else "چون دو عدد هم‌علامت (یا صفر) هستند، هر دو طرف برابر $lhs شدند!",
          followUpQuestion = "برای عددهای هم‌علامت تساوی همیشه برقرار است! یک عدد مثبت و یک عدد منفی (مثلاً -3 و +5) امتحان کن.",
        )
      }

      TeachEvaluationRule.SQRT_OF_SQUARE_ABS -> {
        // بررسی ادعای √(x²) = x برای a = x
        val absVal = abs(a)
        val valid = a < 0L
        CounterCheck(
          isValid = valid,
          lhsText = "√(($a)²) = √${a * a} = $absVal",
          rhsText = "ادعای غلط کارآگاه: x = $a",
          feedback =
            if (valid) "مثال نقض کامل! مجذور $a مثبت می‌شود (${a * a}) و ریشه دوم همیشه نامنفی ($absVal) است، پس √(x²) = |x| ≠ $a."
            else "برای عدد نامنفی $a اتفاقاً √(${a}²) = $absVal درست درمی‌آید!",
          followUpQuestion = "برای عددهای مثبت و صفر حق با توست، اما اگر x یک عدد منفی مثل -4 باشد حاصل √((-4)²) چند می‌شود؟",
        )
      }

      TeachEvaluationRule.TRIANGLE_AAA_NOT_CONGRUENT -> {
        // a = ضریب تشابه k، b = ضلع پایه s مثلث قائم‌الزاویه (3s, 4s, 5s)
        val valid = a >= 2L && b >= 1L
        CounterCheck(
          isValid = valid,
          lhsText = "مثلث اول: اضلاع (${3 * b}, ${4 * b}, ${5 * b}) | مثلث دوم (ضریب $a): (${3 * a * b}, ${4 * a * b}, ${5 * a * b})",
          rhsText = "هر سه زاویه هر دو مثلث یکسان است اما نسبت اضلاع ۱ به $a است.",
          feedback =
            if (valid) "مثال نقض دقیق! زوایای دو مثلث برابرند ولی اضلاع متفاوت‌اند؛ پس این دو مثلث فقط متشابه‌اند نه هم‌نهشت."
            else "با ضریب تشابه $a عملاً دو مثلث هم‌اندازه شدند!",
          followUpQuestion = "برای نقض هم‌نهشتی باید ضریب بزرگ‌نمایی k ≥ 2 و طول پایه مثبت انتخاب کنی تا زوایا برابر ولی اضلاع نابرابر شوند.",
        )
      }

      TeachEvaluationRule.TRIANGLE_INEQUALITY_CONDITION -> {
        // ضلع سوم ثابت ۱۰ است؛ دانش‌آموز دو ضلع a و b را انتخاب می‌کند
        val valid = a > 0L && b > 0L && (a + b) <= 10L
        CounterCheck(
          isValid = valid,
          lhsText = "مجموع دو ضلع کوچک‌تر: $a + $b = ${a + b}",
          rhsText = "ضلع سوم: 10 (${if (a + b <= 10L) "نامساوی مثلثی نقض شد!" else "مثلث ساخته می‌شود"})",
          feedback =
            if (valid) "مثال نقض درست است! چون $a + $b ≤ 10 است، دو پاره خط به هم نمی‌رسند و مثلثی تشکیل نمی‌شود."
            else "با این سه ضلع مثبت، مجموع دو ضلع (${a + b}) از ۱۰ بیشتر شد و مثلث واقعی ساخته شد!",
          followUpQuestion = "برای رد ادعای کارآگاه دو ضلع مثبت انتخاب کن که مجموعشان کوچک‌تر یا مساوی ۱۰ شود (مثل ۳ و ۵).",
        )
      }

      TeachEvaluationRule.RATIONAL_EXPR_CANCEL_ADDEND -> {
        // بررسی (a + b) / a در برابر 1 + b (خط زدن جمع‌شونده به جای عامل ضرب)
        val valid = a > 1L && b != 0L
        val lhsText =
          if (a != 0L) "($a + $b) / $a = ${a + b}/$a"
          else "مخرج صفر و عبارت تعریف‌نشده است!"
        CounterCheck(
          isValid = valid,
          lhsText = lhsText,
          rhsText = "ادعای غلط کارآگاه (بعد از خط زدن $a): 1 + $b = ${1 + b}",
          feedback =
            if (valid) "کاملاً درست! کسر ${a + b}/$a برابر ${1 + b} نیست؛ در صورت و مخرج فقط عامل‌های ضرب‌شده ساده می‌شوند نه جملات جمع."
            else "با انتخاب a=$a و b=$b دو طرف تصادفاً برابر شدند یا مخرج صفر شد!",
          followUpQuestion = "اگر مخرج برابر ۱ یا جمله دوم برابر ۰ باشد خطا دیده نمی‌شود! مقدار a بزرگ‌تر از ۱ و b غیرصفر انتخاب کن.",
        )
      }

      TeachEvaluationRule.RATIONAL_UNDEFINED_ZERO_DENOMINATOR -> {
        // عبارت (x + 3) / (x - b) با جایگذاری x = a
        val denom = a - b
        val valid = denom == 0L
        CounterCheck(
          isValid = valid,
          lhsText = "در x = $a: مخرج (x − $b) = $a − $b = $denom",
          rhsText =
            if (valid) "تقسیم (${a + 3}) بر صفر ← تعریف‌نشده!"
            else "حاصل تعریف‌شده است: (${a + 3}) / $denom",
          feedback =
            if (valid) "مثال نقض دقیق! به ازای x = $a مخرج کسر صفر می‌شود و عبارت گویا تعریف‌نشده است."
            else "برای x = $a مخرج برابر $denom (غیرصفر) شد و کسر عدد معتبری به دست آمد!",
          followUpQuestion = "باید مقداری برای x انتخاب کنی که مخرج (x − $b) را دقیقاً صفر کند (یعنی x = $b)!",
        )
      }

      TeachEvaluationRule.SPHERE_VOLUME_SCALE_WITH_RADIUS -> {
        // a = شعاع اولیه r، b = ضریب افزایش شعاع k
        val rCubed = BigInteger.valueOf(a).pow(3)
        val kCubed = BigInteger.valueOf(b).pow(3)
        val valid = a > 0L && b > 1L
        CounterCheck(
          isValid = valid,
          lhsText = "برای r=$a و ضریب شعاع k=$b: نسبت واقعی حجم جدید به قدیم = ($b)³ = $kCubed برابر",
          rhsText = "ادعای غلط کارآگاه: حجم هم $b برابر می‌شود (با توان ۱، نه ${rCubed}×$kCubed)",
          feedback =
            if (valid) "مثال نقض روشن! چون شعاع در فرمول حجم کره به توان ۳ می‌رسد (4/3 πr³)، $b برابر شدن شعاع حجم را $kCubed برابر می‌کند."
            else "اگر ضریب تغییر شعاع ۱ (یا شعاع نامعتبر) باشد تغییری دیده نمی‌شود!",
          followUpQuestion = "شعاع مثبت و ضریب تغییر k بزرگ‌تر از ۱ (مثل ۲ یا ۳) انتخاب کن تا تفاوت k و k³ کاملاً دیده شود.",
        )
      }

      TeachEvaluationRule.PYRAMID_VS_PRISM_ONE_THIRD -> {
        // a = مساحت قاعده S، b = ارتفاع h
        val prismVol = a * b
        val valid = a > 0L && b > 0L
        val pyramidText =
          if (prismVol % 3L == 0L) "${prismVol / 3L}"
          else "$prismVol / 3"
        CounterCheck(
          isValid = valid,
          lhsText = "حجم واقعی هرم = 1/3 × ($a × $b) = $pyramidText",
          rhsText = "ادعای غلط کارآگاه (حجم منشور): $a × $b = $prismVol",
          feedback =
            if (valid) "مثال نقض دقیق! حجم هرم و مخروط دقیقاً یک‌سوم حجم منشور یا استوانه هم‌قاعده و هم‌ارتفاع ($pyramidText ≠ $prismVol) است."
            else "مساحت قاعده و ارتفاع باید هر دو عددهای مثبت باشند.",
          followUpQuestion = "یک مساحت قاعده مثبت و ارتفاع مثبت (مثلاً S=6 و h=4) انتخاب کن تا اختلاف حجم منشور و هرم مشخص شود.",
        )
      }
    }
  }
}

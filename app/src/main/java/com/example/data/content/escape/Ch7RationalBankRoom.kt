package com.example.data.content.escape

import com.example.domain.model.EscapeBlankSlot
import com.example.domain.model.EscapeClue
import com.example.domain.model.EscapeInteractiveObject
import com.example.domain.model.EscapeObjectKind
import com.example.domain.model.EscapePuzzle
import com.example.domain.model.EscapePuzzleInputType
import com.example.domain.model.EscapePuzzleOption
import com.example.domain.model.EscapeRoomDefinition
import com.example.domain.model.EscapeRoomVisualTheme
import com.example.domain.model.EscapeZone

internal val chapter7RationalBankRoom: EscapeRoomDefinition =
  EscapeRoomDefinition(
    id = "room_ch7",
    chapterId = "math9_ch7",
    chapterNumber = 7,
    chapterTitle = "عبارت‌های گویا",
    roomTitle = "بانک کسرهای مرموز (مخزن و تقسیم)",
    tagline = "دامنه عبارت گویا پس از ساده‌سازی، تفکیک کسر، سفسطه آیدا و قضیه باقی‌مانده",
    storyIntro =
      "گاوصندوق‌های «بانک کسرهای مرموز» به دلیل حذف کردن عامل‌های صفرکننده‌ی مخرج و خطاهای درجه‌ی باقی‌مانده در تقسیم چندجمله‌ای‌ها مسدود شده‌اند! در ۳ سالن امنیتی بانک، دامنه واقعی را بازیابی کن تا رمز خروج آزاد شود.",
    escapeVictoryStory =
      "خزانه کسرها ایمن شد کارآگاه! با حفظ مقادیر تعریف‌نشده در ساده‌سازی حنیف و سبحان، تجزیه به کسرهای جزئی، اصلاح سفسطه درجه باقی‌مانده آیدا، کاربرد قضیه باقی‌مانده داریوش، تغییرناپذیری باقی‌مانده در مقسوم‌علیه ضریب‌دار و یافتن باقی‌مانده حاصل‌ضرب دو چندجمله‌ای، همه لوله‌های بانک به درستی باز شدند.",
    estimatedMinutes = 22,
    difficultyLabel = "تکمیلی و دقیق",
    isPlayable = true,
    visualTheme = EscapeRoomVisualTheme.RATIONAL_BANK,
    badgeTitle = "کلیددار خزانه گویا",
    badgeDescription = "تسلط کامل بر دامنه کسرهای جبری، کسرهای جزئی و تقسیم چندجمله‌ای‌ها در فصل ۷",
    zones =
      listOf(
        EscapeZone(
          id = "ch7_zone_lobby",
          orderIndex = 1,
          title = "بخش ۱: تالار لوله‌های کسر گویا",
          subtitle = "نقطه شروع · شرط تعریف‌پذیری پس از ساده‌سازی و تفکیک کسر",
          ambianceNote =
            "فشارسنج‌های لوله‌ها با مقادیر ریشه‌ی مخرج تنظیم می‌شوند. دقت کن با خط زدن صورت و مخرج، نقطه‌های ممنوعه را پاک نکنی!",
          floorThemeRole = "ENTRANCE",
          requiredSolvedPuzzleId = null,
          adjacentZoneIds = listOf("ch7_zone_division"),
        ),
        EscapeZone(
          id = "ch7_zone_division",
          orderIndex = 2,
          title = "بخش ۲: اتاق محاسبه و تقسیم چکشی",
          subtitle = "بازگشایی‌شده با قفل ۳ · تقسیم تقسیم‌کننده، درجه باقی‌مانده و داریوش",
          ambianceNote =
            "دفترچه‌های تقسیم چندجمله‌ای با چند برگه خطای معروف روی میزها قرار دارند. باید خطای درجه باقی‌مانده را متوقف کنی.",
          floorThemeRole = "LIBRARY",
          requiredSolvedPuzzleId = "p7_3_division_reconstruct",
          lockedReason = "ابتدا قفل ۳ (بازسازی مقسوم‌علیه در تقسیم چندجمله‌ای) در تالار اول را باز کن.",
          adjacentZoneIds = listOf("ch7_zone_lobby", "ch7_zone_vault"),
        ),
        EscapeZone(
          id = "ch7_zone_vault",
          orderIndex = 3,
          title = "بخش ۳: خزانه مرکزی قضیه باقی‌مانده",
          subtitle = "بازگشایی‌شده با قفل ۶ · باقی‌مانده ضرب و مقسوم‌علیه درجه‌دو",
          ambianceNote =
            "درِ فولادی خزانه با رمزهای چندمتغیره باقی‌مانده بسته شده است؛ با ترفند جایگذاری ریشه‌های مقسوم‌علیه در برابر دروازه بایست!",
          floorThemeRole = "OBSERVATORY",
          requiredSolvedPuzzleId = "p7_6_scaled_divisor_rem",
          lockedReason = "ابتدا قفل ۶ (تغییرناپذیری باقی‌مانده تحت مقسوم‌علیه ۳x − ۱) را بگشا.",
          adjacentZoneIds = listOf("ch7_zone_division"),
        ),
      ),
    clues =
      listOf(
        EscapeClue(
          id = "ch7_clue_domain",
          title = "قانون طلایی حنیف و زینب (دامنه)",
          badgeLabel = "سرنخ ۱",
          storyText =
            "روی شیر اصلی لوله حک شده: «ساده‌سازی (x − 2) از صورت و مخرج فقط برای x ≠ 2 مجاز است؛ بنابراین مقادیر ممنوعه‌ی اولیه‌ی مخرج پس از ساده‌سازی نیز هرگز مجاز نمی‌شوند!»",
          mathTip =
            "در تقسیمِ دو عبارتِ گویای (A/B) ÷ (C/D)، علاوه بر ریشه‌های مخرجِ اصلی B و D، ریشه‌های **صورت کسر دوم (C)** نیز مخرج می‌شوند و باید حذف شوند!",
        ),
        EscapeClue(
          id = "ch7_clue_partial",
          title = "ترفند تجزیه به کسرهای جزئی",
          badgeLabel = "سرنخ ۲",
          storyText =
            "در تساوی اتحادِ دو عبارت گویا مثل a/x + b/(x−1) + c/(x−2)، برای یافتن فوری هر ثابت می‌توانی پس از مخرج مشترک، ریشه‌های ۰، ۱ و ۲ را در صورت قرار دهی!",
          mathTip =
            "روش پوشش (Cover-up): برای یافتن a مقدار x = 0 را در کل صورت مساوی با مخرج مشترک قرار بده تا b و c خودبه‌خود در ۰ ضرب شوند.",
        ),
        EscapeClue(
          id = "ch7_clue_deg_rem",
          title = "حکم قطعی درجه باقی‌مانده",
          badgeLabel = "سرنخ ۳",
          storyText =
            "هر گاه A(x) را بر B(x) تقسیم کنیم (B ≠ 0)، تنها زمانی تقسیم تمام شده است که یا باقی‌مانده R(x) = 0 باشد و یا درجه R **اکیداً کوچک‌تر** از درجه B شود!",
          mathTip =
            "اگر آیدا تقسیمِ بر یک درجه‌دو را با باقی‌مانده‌ای از درجه ۲ رها کند، هنوز یک مرحله تقسیم دیگر باقی مانده است (مثل خطای A=BQ+R بدون شرط درجه).",
        ),
        EscapeClue(
          id = "ch7_clue_dariush",
          title = "قضیه باقی‌مانده داریوش",
          badgeLabel = "سرنخ ۴",
          storyText =
            "از رابطه P(x) = (x − α)·Q(x) + R بلافاصله با گذاشتن x = α داریم: باقی‌مانده تقسیم P(x) بر (x − α) دقیقاً برابر عدد **P(α)** است!",
          mathTip =
            "وقتی مقسوم‌علیه (ax − b) است، ریشه‌اش α = b/a بوده و با ضرب و تقسیم سریع ثابت می‌شود باقی‌مانده هنوز P(b/a) می‌ماند ولی خارج‌قسمت بر a تقسیم می‌شود.",
        ),
        EscapeClue(
          id = "ch7_clue_quadratic_rem",
          title = "فرم خطی باقی‌مانده در تقسیم بر درجه‌دو",
          badgeLabel = "سرنخ ۵",
          storyText =
            "چون مقسوم‌علیهِ (x − 1)(x − 3) درجه‌دو است، باقی‌مانده حداکثر درجه ۱ یعنی به شکل R(x) = mx + n خواهد بود!",
          mathTip =
            "با قرار دادن دو ریشه ۱ و ۳ در P(x) = (x − 1)(x − 3)Q(x) + (mx + n)، دو معادله و دو مجهولِ ساده برای m و n به دست می‌آید.",
        ),
        EscapeClue(
          id = "ch7_clue_prod_rem",
          title = "تغییرناپذیری ضرب در باقی‌مانده‌ها",
          badgeLabel = "سرنخ ۶",
          storyText =
            "اگر F = D·Q₁ + R₁ و G = D·Q₂ + R₂ باشد، در حاصل‌ضرب F·G تمام جملات شامل D با خود D بخش‌پذیرند و باقی‌مانده F·G همان باقی‌ماندهِ (R₁·R₂) بر D است!",
          mathTip =
            "کافی است دو باقی‌مانده خطی R₁(x) و R₂(x) را در هم ضرب کرده و نتیجه درجه‌دو را یک مرحله دیگر بر D(x) تقسیم کنی!",
        ),
      ),
    puzzles =
      listOf(
        EscapePuzzle(
          id = "p7_1_domain_cancellation",
          title = "قفل ۱: شیرهای نقاط تعریف‌نشده",
          subtitle = "حفظ دامنه اصلی در ساده‌سازی و تقسیم عبارت‌های گویا",
          difficultyTierLabel = "متوسط",
          storyPrompt =
            "حنیف و سبحان درباره مقادیر غیرمجازِ عبارت کسریِ زیر (شامل تقسیم دو کسر گویا) اختلاف نظر دارند. تمام مقادیری از x را انتخاب کن که **عبارت را تعریف‌نشده می‌کنند**!",
          mathQuestion =
            "عبارتِ گویای زیر داده شده است:\nE(x) = [ (x² − ۹) / (x² − ۴) ] ÷ [ (x + ۳) / (x − ۱) ]\nکدام مقادیرِ زیر برای x **غیرمجاز (تعریف‌نشده)** هستند؟ (همه مقادیر غیرمجاز را انتخاب کن)",
          inputType = EscapePuzzleInputType.MULTI_SELECT,
          options =
            listOf(
              EscapePuzzleOption("dom_2", "x = ۲"),
              EscapePuzzleOption("dom_neg2", "x = −۲"),
              EscapePuzzleOption("dom_1", "x = ۱"),
              EscapePuzzleOption("dom_neg3", "x = −۳"),
              EscapePuzzleOption(
                "dom_3",
                "x = +۳",
                wrongFeedback = "عدد x = +۳ فقط صورتِ کسر اول (x² − ۹) را صفر می‌کند و هیچ مخرجی را (حتی پس از معکوس شدن کسر دوم) صفر نمی‌کند؛ پس کاملاً مجاز است!",
              ),
            ),
          correctOptionIds = setOf("dom_2", "dom_neg2", "dom_1", "dom_neg3"),
          hints =
            listOf(
              "مخرج کسر اول (x² − 4) ریشه‌های ۲ و −۲ دارد؛ مخرج کسر دوم (x − 1) ریشه‌ی ۱ دارد؛ آیا ریشه‌ی دیگری هم هنگام تبدیل تقسیم به ضربِ معکوس وارد مخرج می‌شود؟",
              "در تقسیم کسرها بر (x + 3)/(x − 1)، کسر دوم به (x − 1)/(x + 3) تبدیل می‌شود پس x + 3 = 0 ⇒ x = −3 (هرچند با صورت ساده شود!) نیز ممنوع است!",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: در کسر اول، مخرجِ x² − ۴ = (x−2)(x+2) برای x = ۲ و x = −۲ صفر می‌شود ← غیرمجاز.",
              "گام ۲: در کسر دوم پیش از معکوس کردن، مخرج x − ۱ برای x = ۱ صفر است ← غیرمجاز.",
              "گام ۳: برای تعریف‌شدن تقسیم، کل کسر مقسوم‌علیه یعنی (x + 3)/(x − 1) نباید صفر شود؛ پس x + 3 ≠ 0 ⇒ x = −۳ نیز غیرمجاز است (حتی با آنکه پس از تبدیل به ضرب با x+3 در صورت ساده می‌شود).",
              "گام ۴: در x = +3 صورت کسر اول صفر و حاصل کل عبارت ۰ می‌شود که کاملاً تعریف‌شده است.",
            ),
          misconceptionSummary =
            "اشتباه رایج: فراموش کردن ریشه مخرج اولیه کسر دوم (x=1) یا ریشه صورت مقسوم‌علیه پس از ساده‌سازی (x=−3).",
          conceptTag = "دامنه تعریف‌شدگی و تقسیم عبارت گویا",
          basePoints = 175,
        ),
        EscapePuzzle(
          id = "p7_2_partial_fractions",
          title = "قفل ۲: تجزیه خزانه به کسرهای جزئی",
          subtitle = "تعیین ضرایب ثابت تفکیک کسر با مخرج سه‌عاملی",
          difficultyTierLabel = "سخت",
          storyPrompt =
            "سه لوله ورودی با ضرایب نامعلوم a، b و c به مخزنِ مشترکِ `(5x² − 7x + 4) / [x(x−1)(x−2)]` می‌ریزند. کد قفل برابر مقدار عددی **۲a − b + c** است!",
          mathQuestion =
            "اگر اتحادِ زیر به ازای همه‌ی xهای مجاز (x ≠ ۰, ۱, ۲) برقرار باشد:\n(۵x² − ۷x + ۴) / [x(x − ۱)(x − ۲)] = a / x  +  b / (x − ۱)  +  c / (x − ۲)\nمقدار عددیِ **۲a − b + c** کدام است؟",
          inputType = EscapePuzzleInputType.NUMERIC_INPUT,
          expectedNumericAnswer = 11,
          numericUnitLabel = "واحد",
          numericMisconceptionHints =
            mapOf(
              5 to "۵ مجموعِ ساده a + b + c است (ضریب x² در صورت)؛ سؤال ترکیبِ **۲a − b + c** را خواسته تا تک‌تک a، b و c را پیدا کنی!",
              7 to "دقت کن b برابر **منفی ۲ (−2)** است! پس در عبارتِ ۲a − b + c داریم ۲(۲) − (−۲) + ۵ = ۴ + ۲ + ۵ = ۱۱ نه ۴ − ۲ + ۵!",
              3 to "علاوه بر علامت منفی b، احتمالاً a را ۱ گرفته‌ای یا در جایگذاری x=2 ضریب (2−0)(2−1) = 2 را در مخرج تقسیم نکرده‌ای!",
            ),
          hints =
            listOf(
              "دو طرف تساوی را در مخرجِ مشترکِ x(x−1)(x−2) ضرب کن تا برسید به: 5x² − 7x + 4 = a(x−1)(x−2) + bx(x−2) + cx(x−1).",
              "به ترتیب سه ریشه x = 0، x = 1 و x = 2 را در این اتحاد جایگذاری کن: از x=0 می‌شود 4 = 2a ⇒ a = 2!",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: مخرج مشترک می‌گیریم: 5x² − 7x + 4 = a(x−1)(x−2) + bx(x−2) + cx(x−1).",
              "گام ۲: با x = 0 داریم: 4 = a(−1)(−2) = 2a ⇒ a = ۲.",
              "گام ۳: با x = 1 داریم: 5 − 7 + 4 = 2 = b(1)(−1) = −b ⇒ b = −۲.",
              "گام ۴: با x = 2 داریم: 20 − 14 + 4 = 10 = c(2)(1) = 2c ⇒ c = ۵.",
              "گام ۵: محاسبه کد نهایی: ۲a − b + c = ۲(۲) − (−۲) + ۵ = ۴ + ۲ + ۵ = ۱۱.",
            ),
          misconceptionSummary =
            "اشتباه رایج: اشتباه در علامت‌گذاری هنگام جایگذاری در اتحاد، به‌خصوص منفیِ −b برای x = 1.",
          conceptTag = "تجزیه عبارت گویا به کسرهای جزئی",
          basePoints = 195,
        ),
        EscapePuzzle(
          id = "p7_3_division_reconstruct",
          title = "قفل ۳: بازسازی مقسوم‌علیه تقسیم",
          subtitle = "استفاده از رابطه تقسیم A = B·Q + R و شرط درجه",
          difficultyTierLabel = "متوسط",
          storyPrompt =
            "در دفترچه بانک، چندجمله‌ایِ مقسوم A(x) = x³ − ۲x² + ۵x − ۷ بر مقسوم‌علیهِ نامعلومِ B(x) تقسیم شده و خارج‌قسمت Q(x) = x − ۳ و باقی‌مانده R(x) = ۸ شده است.",
          mathQuestion =
            "اگر در تقسیم چندجمله‌ایِ A(x) = x³ − ۲x² + ۵x − ۷ بر B(x)، خارج‌قسمت برابر **x − ۳** و باقی‌مانده برابر **۸** باشد، مقسوم‌علیهِ **B(x)** کدام چندجمله‌ای است؟",
          inputType = EscapePuzzleInputType.SINGLE_CHOICE,
          options =
            listOf(
              EscapePuzzleOption("div_ok", "x² + x + ۵"),
              EscapePuzzleOption(
                "div_bad1",
                "x² + x − ۵",
                wrongFeedback = "امتحان کن: (x−3)(x²+x−5) + 8 ثابتش می‌شود +15 + 8 = +23 ≠ −7! حواست باشد باقی‌مانده را از −۷ کم کنی: −۷ − ۸ = −۱۵ و (−۱۵)/(−۳) = +۵.",
              ),
              EscapePuzzleOption(
                "div_bad2",
                "x² − ۵x + ۲",
                wrongFeedback = "ضریب x² در حاصل ضربِ (x−3)(x²−5x+2) می‌شود −3−5 = −8 ≠ −2!",
              ),
              EscapePuzzleOption(
                "div_bad3",
                "x² + x + ۸",
                wrongFeedback = "مقسوم‌علیه را بدون کم کردنِ باقی‌مانده 8 بر (x−3) تقسیم کردی؛ باید ابتدا A(x) − R(x) را بسازی.",
              ),
            ),
          correctOptionIds = setOf("div_ok"),
          hints =
            listOf(
              "از رابطه اساسی تقسیم A(x) = B(x)·Q(x) + R(x) داریم: B(x)·(x − 3) = A(x) − 8.",
              "ابتدا x³ − 2x² + 5x − 7 − 8 = x³ − 2x² + 5x − 15 را بر (x − 3) تقسیم کن!",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: A(x) − R(x) = (x³ − ۲x² + ۵x − ۷) − ۸ = x³ − ۲x² + ۵x − ۱۵.",
              "گام ۲: این عبارت را بر Q(x) = x − ۳ تقسیم چکشی می‌کنیم:",
              "گام ۳: جمله اول x² ⇒ می‌ماند x² + ۵x − ۱۵ ؛ جمله دوم +x ⇒ می‌ماند ۵x − ۱۵ ؛ جمله سوم +۵ ⇒ باقی‌مانده ۰.",
              "گام ۴: پس B(x) = x² + x + ۵ است (که درجه‌اش ۲ > درجه R = ۰ و کاملاً معتبر است).",
            ),
          misconceptionSummary =
            "اشتباه رایج: اضافه کردن باقی‌مانده به جای کم کردنِ آن از مقسوم پیش از تقسیم بر خارج‌قسمت.",
          conceptTag = "رابطه تقسیم چندجمله‌ای‌ها",
          basePoints = 165,
        ),
        EscapePuzzle(
          id = "p7_4_ayda_remainder_fallacy",
          title = "قفل ۴: مچ‌گیری در تقسیم آیدا",
          subtitle = "کشف خطای «درجه باقی‌مانده ≥ درجه مقسوم‌علیه»",
          difficultyTierLabel = "متوسط",
          storyPrompt =
            "حسابرس بانک، یعنی آیدا، تساویِ `x⁴ + 2x³ − x² + 5x + 1 = (x² + 1)(x² + 2x − 3) + (x² + 3x + 4)` را نوشته و ادعا کرده باقی‌مانده تقسیم بر (x² + 1) برابر `x² + 3x + 4` است!",
          mathQuestion =
            "بررسی می‌کنیم: تساویِ جبریِ آیدا از نظر بسط دادن **کاملاً درست** است! پس خطای او در اعلامِ «باقی‌مانده = x² + ۳x + ۴» چیست و **باقی‌مانده واقعی** کدام است؟",
          inputType = EscapePuzzleInputType.MULTI_BLANK,
          blankSlots =
            listOf(
              EscapeBlankSlot(
                id = "ayda_1",
                prompt = "چرا x² + 3x + 4 نمی‌تواند باقی‌مانده تقسیم بر (x² + 1) باشد؟",
                choices =
                  listOf(
                    EscapePuzzleOption("ay1_ok", "درجه باقی‌مانده باید اکیداً کمتر از درجه مقسوم‌علیه (۲) باشد ولی اینجا درجه ۲ است"),
                    EscapePuzzleOption(
                      "ay1_bad1",
                      "چون در بسط آیدا ضریب x² درست حساب نشده و اتحاد غلط است",
                      wrongFeedback = "بسط بده! (x²+1)(x²+2x-3) + (x²+3x+4) = x⁴+2x³-2x²+2x-3 + x²+3x+4 = x⁴+2x³-x²+5x+1؛ اتحاد کاملاً درست است!",
                    ),
                  ),
                correctChoiceId = "ay1_ok",
              ),
              EscapeBlankSlot(
                id = "ayda_2",
                prompt = "پس از ادامه تقسیم، باقی‌مانده واقعیِ تقسیم بر (x² + 1) چیست؟",
                choices =
                  listOf(
                    EscapePuzzleOption("ay2_ok", "۳x + ۳"),
                    EscapePuzzleOption(
                      "ay2_bad1",
                      "۳x + ۵",
                      wrongFeedback = "در تقسیم (x² + 3x + 4) بر (x² + 1)، واحد ۱ کم می‌شود: ۴ − ۱ = +۳ نه +۵!",
                    ),
                    EscapePuzzleOption(
                      "ay2_bad2",
                      "۳x + ۴",
                      wrongFeedback = "وقتی x² + 1 را از x² + 3x + 4 کم می‌کنی، عدد ثابت ۱ هم باید از ۴ کم شود!",
                    ),
                  ),
                correctChoiceId = "ay2_ok",
              ),
              EscapeBlankSlot(
                id = "ayda_3",
                prompt = "خارج‌قسمتِ واقعی و اصلاح‌شده چه تغییری می‌کند؟",
                choices =
                  listOf(
                    EscapePuzzleOption("ay3_ok", "x² + ۲x − ۲ (یعنی ۱ واحد به آن اضافه می‌شود)"),
                    EscapePuzzleOption(
                      "ay3_bad1",
                      "x² + ۲x − ۴ (یعنی ۱ واحد کم می‌شود)",
                      wrongFeedback = "چون x² + 3x + 4 = (x² + 1)(1) + (3x + 3) است، پس 1 واحد به خارج‌قسمت قبلی (-3 + 1 = -2) اضافه می‌شود!",
                    ),
                  ),
                correctChoiceId = "ay3_ok",
              ),
            ),
          hints =
            listOf(
              "شرط رسمی باقی‌مانده: درجه R(x) < درجه B(x). اینجا درجه B یعنی (x² + 1) برابر ۲ است پس باقی‌مانده فقط می‌تواند ثابت یا درجه‌یک باشد.",
              "عبارت اضافی (x² + 3x + 4) را یک بار دیگر بر (x² + 1) تقسیم کن: (x² + 1) + (3x + 3)!",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: در تقسیم بر B(x) = x² + 1 که درجه ۲ دارد، درجه باقی‌مانده حتماً باید کمتر از ۲ باشد؛ پس x² + 3x + 4 باقی‌مانده نیست.",
              "گام ۲: آن را ادامه می‌دهیم: x² + 3x + 4 = 1·(x² + 1) + (3x + 3).",
              "گام ۳: جایگذاری در رابطه کل: P(x) = (x² + 1)(x² + 2x − 3 + 1) + (3x + 3) = (x² + 1)(x² + 2x − 2) + (3x + 3).",
            ),
          misconceptionSummary =
            "اشتباه رایج: بسنده کردن به درستی یک اتحاد جبری A=BQ+R بدون چک کردن شرط کلیدیِ deg(R) < deg(B).",
          conceptTag = "شرط درجه باقی‌مانده و ادامه تقسیم",
          basePoints = 185,
        ),
        EscapePuzzle(
          id = "p7_5_dariush_divisibility",
          title = "قفل ۵: کد بخش‌پذیری داریوش",
          subtitle = "یافتن پارامترهای بخش‌پذیری با ریشه‌های مقسوم‌علیه",
          difficultyTierLabel = "سخت",
          storyPrompt =
            "صندوق دوم نیازمند آن است که چندجمله‌ایِ دارای دو مجهول m و n بر هر دو دوجمله‌ایِ `(x − 1)` و `(x + 2)` دقیقاً بخش‌پذیر باشد!",
          mathQuestion =
            "چندجمله‌ایِ **P(x) = ۲x³ + mx² + nx − ۶** هم بر **(x − ۱)** و هم بر **(x + ۲)** بخش‌پذیر است (باقی‌مانده هر دو صفر است).\nمقدار عددیِ حاصلِ **m + ۲n** کدام است؟",
          inputType = EscapePuzzleInputType.NUMERIC_INPUT,
          expectedNumericAnswer = 3,
          numericUnitLabel = "واحد",
          numericMisconceptionHints =
            mapOf(
              -1 to "این فقط مقدار n = −1 است! سؤال مقدار **m + ۲n** یعنی ۵ + ۲(−۱) = ۳ را می‌خواهد.",
              7 to "علامت منفیِ n = −1 را در ۵ + ۲n رعایت نکردی! ۵ + ۲(−۱) = ۳ است نه ۷.",
              4 to "عدد ۴ برابر m + n است، نه m + 2n؛ از دستگاه داریوش m = 5 و n = −1 را جداگانه بیاب.",
              1 to "احتمالاً در حل دستگاه علامت x = −2 را جابه‌جا زدی؛ P(−2) = −16 + 4m − 2n − 6 = 0 می‌شود 2m − n = 11.",
            ),
          hints =
            listOf(
              "طبق قضیه باقی‌مانده داریوش، بخش‌پذیری بر (x−1) یعنی P(1) = 0 و بخش‌پذیری بر (x+2) یعنی P(−2) = 0.",
              "دستگاه { 2 + m + n − 6 = 0 ⇒ m + n = 4 } و { -16 + 4m − 2n − 6 = 0 ⇒ 4m − 2n = 22 ⇒ 2m − n = 11 } را حل کن!",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: P(1) = 2(1) + m + n − 6 = 0 ⇒ m + n = 4.",
              "گام ۲: P(−2) = 2(−8) + 4m − 2n − 6 = 0 ⇒ 4m − 2n = 22 ⇒ 2m − n = 11.",
              "گام ۳: با جمع دو معادله داریم 3m = 15 ⇒ m = 5؛ و سپس n = 4 − 5 = −1.",
              "گام ۴: بنابراین مقدار نهایی m + 2n = 5 + 2(−1) = ۳ است (چک: P(x) = 2x³ + 5x² − x − 6 که هم در x = 1 و هم در x = −2 صفر می‌شود).",
            ),
          misconceptionSummary =
            "اشتباه رایج: جایگذاری +۲ به جای −۲ برای مقسوم‌علیهِ (x + 2)، یا فراموش کردن ضریب ۲ در m + 2n.",
          conceptTag = "قضیه باقی‌مانده و دستگاه بخش‌پذیری",
          basePoints = 200,
        ),
        EscapePuzzle(
          id = "p7_6_scaled_divisor_rem",
          title = "قفل ۶: کلید مقسوم‌علیهِ ضریب‌دار",
          subtitle = "اثر تغییر ضریب مقسوم‌علیه از (x − 1/3) به (3x − 1) روی Q و R",
          difficultyTierLabel = "سخت",
          storyPrompt =
            "خزانه می‌پرسد: وقتی چندجمله‌ایِ P(x) را به جای تقسیم بر `(x − ۱/۳)` بر `(۳x − ۱)` تقسیم کنیم، خارج‌قسمت و باقی‌مانده چه تغییری می‌کنند؟",
          mathQuestion =
            "می‌دانیم اگر چندجمله‌ای P(x) را بر **(x − ۱/۳)** تقسیم کنیم، خارج‌قسمت برابر **Q(x)** و باقی‌مانده برابر **۷** می‌شود.\nحال اگر همان P(x) را بر **(۳x − ۱)** تقسیم کنیم، خارج‌قسمت و باقی‌مانده جدید کدام‌اند؟",
          inputType = EscapePuzzleInputType.SINGLE_CHOICE,
          options =
            listOf(
              EscapePuzzleOption("sc_ok", "خارج‌قسمت: Q(x) / 3  و  باقی‌مانده: همان ۷"),
              EscapePuzzleOption(
                "sc_bad1",
                "خارج‌قسمت: Q(x) / 3  و  باقی‌مانده: ۷/۳",
                wrongFeedback = "تله مشهور! باقی‌مانده عددی ۷ با ضریب‌گرفتن از (x − 1/3) تغییر نمی‌کند! چون P(x) = (x − 1/3)·Q(x) + 7 = (3x − 1)·[Q(x)/3] + 7.",
              ),
              EscapePuzzleOption(
                "sc_bad2",
                "خارج‌قسمت: ۳·Q(x)  و  باقی‌مانده: همان ۷",
                wrongFeedback = "چون مقسوم‌علیه ۳ برابر بزرگ‌تر شده است، برای ثابت ماندن حاصل ضرب باید خارج‌قسمت **بر ۳ تقسیم** شود نه در ۳ ضرب!",
              ),
              EscapePuzzleOption(
                "sc_bad3",
                "خارج‌قسمت: ۳·Q(x)  و  باقی‌مانده: ۲۱",
                wrongFeedback = "وقتی مقسوم‌علیه ۳x − 1 ریشه‌اش هنوز x = 1/3 است، P(1/3) برابر ۷ می‌ماند نه ۲۱ و خارج‌قسمت هم تقسیم بر ۳ می‌شود!",
              ),
            ),
          correctOptionIds = setOf("sc_ok"),
          hints =
            listOf(
              "رابطه تقسیمِ اول را بنویس: P(x) = (x − 1/3)·Q(x) + 7.",
              "فقط عاملِ اول را در ۳ ضرب کن و برای خنثی‌شدن، خارج‌قسمت را بر ۳ تقسیم کن تا حاصل P(x) دست‌نخورده بماند: روی باقی‌مانده ۷ چه اثری دارد؟ هیچ!",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: طبق فرض داریم: P(x) = (x − 1/3)·Q(x) + 7.",
              "گام ۲: چون 3x − 1 = 3(x − 1/3) است، می‌نویسیم P(x) = [3(x − 1/3)] · [Q(x)/3] + 7 = (3x − 1) · (Q(x)/3) + 7.",
              "گام ۳: درجه باقی‌مانده ۷ (صفر) همچنان از درجه (3x − 1) یعنی ۱ کوچک‌تر است؛ پس خارج‌قسمت Q(x)/3 و باقی‌مانده **همان ۷** است.",
            ),
          misconceptionSummary =
            "اشتباه رایج: تقسیم کردن یا ضرب کردنِ باقی‌مانده هنگام تغییر مقیاس مقسوم‌علیه.",
          conceptTag = "تغییر مقیاس مقسوم‌علیه در تقسیم چندجمله‌ای‌ها",
          basePoints = 195,
        ),
        EscapePuzzle(
          id = "p7_7_quadratic_remainder",
          title = "قفل ۷: ترکیب باقی‌مانده‌ها بر مقسوم درجه‌دو",
          subtitle = "یافتن باقی‌مانده خطی R(x) = mx + n بر (x−1)(x−3)",
          difficultyTierLabel = "پیشرفته و ترکیبی",
          storyPrompt =
            "در گاوصندوق اصلی، دو شرط جداگانه روی باقی‌مانده تقسیم یک چندجمله‌ایِ نامعلومِ P(x) بر عامل‌های خطی (x−1) و (x−3) داده شده است.",
          mathQuestion =
            "باقی‌مانده‌ی تقسیم چندجمله‌ایِ P(x) بر **(x − ۱)** برابر **۵**، و بر **(x − ۳)** برابر **۱۱** است.\nاگر باقی‌مانده‌ی تقسیمِ P(x) بر **(x − ۱)(x − ۳)** برابر چندجمله‌ایِ **R(x)** باشد، مقدار عددیِ **R(۴)** چند است؟",
          inputType = EscapePuzzleInputType.NUMERIC_INPUT,
          expectedNumericAnswer = 14,
          numericUnitLabel = "واحد",
          numericMisconceptionHints =
            mapOf(
              55 to "دام معروف! باقی‌مانده تقسیم بر حاصل‌ضرب (x−1)(x−3) برابر ضرب باقی‌مانده‌ها (5×11=55) نیست؛ باید فرم خطی R(x) = mx + n را با P(1)=5 و P(3)=11 بسازی!",
              16 to "باقی‌مانده جمعِ دو عدد (5+11=16) هم نیست! درجه مقسوم‌علیه ۲ است، پس باقی‌مانده خطی R(x) = mx + n با شیب m=(11-5)/(3-1)=3 است.",
              11 to "۱۱ مقدار R(3) است نه R(4)؛ چون خط شیب ۳ دارد در x = 4 به ۱۱ + ۳ = ۱۴ می‌رسد!",
            ),
          hints =
            listOf(
              "چون مقسوم‌علیه (x − 1)(x − 3) درجه ۲ است، باقی‌مانده حداکثر درجه ۱ دارد پس به شکل R(x) = mx + n است و P(x) = (x−1)(x−3)Q(x) + mx + n.",
              "با جایگذاری x = 1 و x = 3 داریم R(1) = P(1) = 5 و R(3) = P(3) = 11. این دو نقطه یک خط با شیب ۳ می‌سازند: R(x) = ۳x + ۲!",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: P(x) = (x − 1)(x − 3)Q(x) + R(x) که درجه R(x) ≤ ۱ است ⇒ R(x) = mx + n.",
              "گام ۲: با قرار دادن x = ۱ ⇒ P(1) = R(1) = m + n = ۵.",
              "گام ۳: با قرار دادن x = ۳ ⇒ P(3) = R(3) = ۳m + n = ۱۱.",
              "گام ۴: از تفریق دو معادله: ۲m = ۶ ⇒ m = ۳ و n = ۲ ⇒ R(x) = ۳x + ۲.",
              "گام ۵: محاسبه مقدار درخواستی: R(۴) = ۳(۴) + ۲ = ۱۴.",
            ),
          misconceptionSummary =
            "اشتباه رایج: ضرب یا جمعِ باقی‌مانده‌ها به جای تشکیل معادله باقی‌ماندهِ خطیِ mx + n.",
          conceptTag = "قضیه باقی‌مانده با مقسوم‌علیه درجه‌دو",
          basePoints = 225,
        ),
        EscapePuzzle(
          id = "p7_8_product_remainder",
          title = "قفل نهایی: باقی‌مانده ضربِ دو چندجمله‌ای",
          subtitle = "کاهش درجه باقی‌ماندهِ R₁(x)·R₂(x) بر مقسوم‌علیه (x² − 1)",
          difficultyTierLabel = "پیشرفته و ترکیبی",
          storyPrompt =
            "آخرین دروازه بانک کسرها! دو چندجمله‌ایِ بزرگِ F(x) و G(x) هر دو بر (x² − 1) تقسیم شده‌اند و باقی‌مانده‌هایشان معلوم است. باقی‌مانده حاصل‌ضربشان کدام است؟",
          mathQuestion =
            "باقی‌مانده تقسیمِ F(x) بر **(x² − ۱)** برابر **(۲x + ۱)** و باقی‌مانده تقسیمِ G(x) بر **(x² − ۱)** برابر **(x − ۳)** است.\nباقی‌مانده تقسیمِ حاصل‌ضربِ **F(x)·G(x)** بر **(x² − ۱)** کدام چندجمله‌ای است؟",
          inputType = EscapePuzzleInputType.SINGLE_CHOICE,
          options =
            listOf(
              EscapePuzzleOption("pr_ok", "−۵x − ۱"),
              EscapePuzzleOption(
                "pr_bad1",
                "۲x² − ۵x − ۳",
                wrongFeedback = "تله درجه‌دو! عبارت 2x² − 5x − 3 خودش درجه ۲ دارد و هم‌درجه با مقسوم‌علیه (x² − 1) است؛ باید یک مرحله دیگر بر (x² − 1) تقسیم کنی (یعنی x² را با ۱ جایگزین کنی)!",
              ),
              EscapePuzzleOption(
                "pr_bad2",
                "−۵x − ۵",
                wrongFeedback = "جمله ثابت را درست کم نکردی: از −3 + 2(1) به −1 می‌رسیم، چون 2x² = 2(x²−1) + 2 است پس ثابت می‌شود +2 − 3 = −1!",
              ),
              EscapePuzzleOption(
                "pr_bad3",
                "۳x − ۲",
                wrongFeedback = "شما دو باقی‌مانده را به جای ضرب کردن با هم **جمع** زدید! اینجا حاصل‌ضرب F(x)·G(x) خواسته شده است.",
              ),
            ),
          correctOptionIds = setOf("pr_ok"),
          hints =
            listOf(
              "اگر F = (x²−1)Q₁ + (2x+1) و G = (x²−1)Q₂ + (x−3) را در هم ضرب کنی، همه جملاتِ دارای عامل (x²−1) بر (x²−1) بخش‌پذیرند!",
              "پس باقی‌مانده‌ی کل، همان باقی‌ماندهِ (2x+1)(x−3) = 2x² − 5x − 3 بر (x² − 1) است! هر جا x² می‌بینی با +1 جایگزین کن (یا تقسیم چکشی انجام بده)!",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: در ضرب F(x)·G(x) تنها قسمتی که بر (x² − 1) تقسیم نشده است، حاصل‌ضرب دو باقی‌مانده یعنی (۲x + ۱)(x − ۳) است.",
              "گام ۲: بسط می‌دهیم: (۲x + ۱)(x − ۳) = ۲x² − ۵x − ۳.",
              "گام ۳: این عبارت درجه ۲ دارد و باید بر (x² − 1) تقسیم شود: ۲x² − ۵x − ۳ = ۲(x² − ۱) − ۵x − ۱.",
              "گام ۴: بنابراین باقی‌مانده نهایی برابر **−۵x − ۱** است (تست سریع در ریشه‌ها: برای x=1 داریم 3×(-2) = -6 = -5(1)-1 و برای x=-1 داریم (-1)(-4) = 4 = -5(-1)-1).",
            ),
          misconceptionSummary =
            "اشتباه رایج: رها کردنِ حاصل‌ضربِ دو باقی‌مانده (۲x² − ۵x − ۳) بدون کم کردن مضرب‌های مقسوم‌علیه (x² − ۱).",
          conceptTag = "باقی‌مانده حاصل‌ضرب چندجمله‌ای‌ها",
          basePoints = 250,
        ),
      ),
    objects =
      listOf(
        // بخش ۱: تالار لوله‌های گویا
        EscapeInteractiveObject(
          id = "ch7_obj_board_dom",
          zoneId = "ch7_zone_lobby",
          title = "منشور فشار و دامنه",
          shortTag = "سرنخ دامنه",
          kind = EscapeObjectKind.CLUE_BOARD,
          isoX = 0.14f,
          isoY = 0.22f,
          elevation = 0.34f,
          inspectDescription = "قاعده حفظ ریشه‌های مخرج در ساده‌سازی و تقسیم دو کسر.",
          clueRewardId = "ch7_clue_domain",
        ),
        EscapeInteractiveObject(
          id = "ch7_obj_valve_dom",
          zoneId = "ch7_zone_lobby",
          title = "شیر فلکه‌ی نقاط ممنوعه",
          shortTag = "قفل ۱ (دامنه)",
          kind = EscapeObjectKind.PIPE_VALVE,
          isoX = 0.44f,
          isoY = 0.28f,
          elevation = 0.26f,
          inspectDescription = "بستن تمام xهای صفرکننده مخرج در تقسیم دو عبارت گویا.",
          puzzleId = "p7_1_domain_cancellation",
          clueRewardId = "ch7_clue_partial",
        ),
        EscapeInteractiveObject(
          id = "ch7_obj_machine_partial",
          zoneId = "ch7_zone_lobby",
          title = "مخزن تفکیک کسر جزئی",
          shortTag = "قفل ۲ (تفکیک)",
          kind = EscapeObjectKind.CODE_MACHINE,
          isoX = 0.72f,
          isoY = 0.78f,
          elevation = 0.22f,
          inspectDescription = "کشف ضرایب a، b و c در اتحاد سه‌لوله‌ای کسرهای جزئی.",
          puzzleId = "p7_2_partial_fractions",
          requiredSolvedPuzzleIds = setOf("p7_1_domain_cancellation"),
          lockedMessage = "لوله‌های مخزن قفل است! ابتدا قفل ۱ (شیر فلکه نقاط ممنوعه) را حل کن.",
        ),
        EscapeInteractiveObject(
          id = "ch7_obj_chest_div",
          zoneId = "ch7_zone_lobby",
          title = "صندوقچه بازسازی تقسیم",
          shortTag = "قفل ۳ (مقسوم‌علیه)",
          kind = EscapeObjectKind.CIPHER_CHEST,
          isoX = 0.48f,
          isoY = 0.66f,
          elevation = 0.18f,
          inspectDescription = "یافتن چندجمله‌ای مقسوم‌علیه B(x) از روی خارج‌قسمت و باقی‌مانده.",
          puzzleId = "p7_3_division_reconstruct",
          requiredSolvedPuzzleIds = setOf("p7_2_partial_fractions"),
          lockedMessage = "صندوقچه بسته است! ابتدا قفل ۲ (کسرهای جزئی) را حل کن.",
          clueRewardId = "ch7_clue_deg_rem",
          unlocksZoneId = "ch7_zone_division",
        ),
        EscapeInteractiveObject(
          id = "ch7_obj_door_div",
          zoneId = "ch7_zone_lobby",
          title = "درِ اتاق محاسبه و تقسیم",
          shortTag = "در به بخش ۲",
          kind = EscapeObjectKind.ZONE_DOOR,
          isoX = 0.88f,
          isoY = 0.24f,
          elevation = 0.38f,
          inspectDescription = "دروازه منتهی به بخش تقسیم چکشی و قضیه باقی‌مانده.",
          requiredSolvedPuzzleIds = setOf("p7_3_division_reconstruct"),
          lockedMessage = "درِ اتاق تقسیم بسته است! ابتدا قفل ۳ (صندوقچه بازسازی تقسیم) را بگشا.",
          targetZoneId = "ch7_zone_division",
        ),
        // بخش ۲: اتاق تقسیم
        EscapeInteractiveObject(
          id = "ch7_obj_desk_ayda",
          zoneId = "ch7_zone_division",
          title = "دفترچه حسابرسی آیدا",
          shortTag = "قفل ۴ (خطای آیدا)",
          kind = EscapeObjectKind.DESK_LEDGER,
          isoX = 0.20f,
          isoY = 0.22f,
          elevation = 0.24f,
          inspectDescription = "اصلاح تساوی تقسیم با باقی‌مانده‌ی هم‌درجه با مقسوم‌علیه.",
          puzzleId = "p7_4_ayda_remainder_fallacy",
          clueRewardId = "ch7_clue_dariush",
        ),
        EscapeInteractiveObject(
          id = "ch7_obj_shelf_dariush",
          zoneId = "ch7_zone_division",
          title = "قفسه بخش‌پذیری داریوش",
          shortTag = "قفل ۵ (بخش‌پذیری)",
          kind = EscapeObjectKind.BOOKSHELF_LOCK,
          isoX = 0.48f,
          isoY = 0.66f,
          elevation = 0.36f,
          inspectDescription = "تنظیم ضرایب m و n برای بخش‌پذیری هم‌زمان بر (x−1) و (x+2).",
          puzzleId = "p7_5_dariush_divisibility",
          requiredSolvedPuzzleIds = setOf("p7_4_ayda_remainder_fallacy"),
          lockedMessage = "قفسه داریوش قفل است! ابتدا قفل ۴ (دفترچه حسابرسی آیدا) را حل کن.",
        ),
        EscapeInteractiveObject(
          id = "ch7_obj_valve_scale",
          zoneId = "ch7_zone_division",
          title = "ترازوی مقسوم‌علیه ضریب‌دار",
          shortTag = "قفل ۶ (۳x − ۱)",
          kind = EscapeObjectKind.SCALE_BALANCE,
          isoX = 0.72f,
          isoY = 0.80f,
          elevation = 0.22f,
          inspectDescription = "مقایسه باقی‌مانده و خارج‌قسمت در تقسیم بر (x − ۱/۳) و (۳x − ۱).",
          puzzleId = "p7_6_scaled_divisor_rem",
          requiredSolvedPuzzleIds = setOf("p7_5_dariush_divisibility"),
          lockedMessage = "ترازو بسته است! ابتدا قفل ۵ (قفسه داریوش) را حل کن.",
          clueRewardId = "ch7_clue_quadratic_rem",
          unlocksZoneId = "ch7_zone_vault",
        ),
        EscapeInteractiveObject(
          id = "ch7_obj_door_vault",
          zoneId = "ch7_zone_division",
          title = "درِ فولادی خزانه",
          shortTag = "در به بخش ۳",
          kind = EscapeObjectKind.ZONE_DOOR,
          isoX = 0.88f,
          isoY = 0.24f,
          elevation = 0.38f,
          inspectDescription = "دروازه زرهی به خزانه مرکزی قضیه باقی‌مانده.",
          requiredSolvedPuzzleIds = setOf("p7_6_scaled_divisor_rem"),
          lockedMessage = "درِ خزانه قفل است! ابتدا قفل ۶ (ترازوی ۳x − ۱) را باز کن.",
          targetZoneId = "ch7_zone_vault",
        ),
        // بخش ۳: خزانه مرکزی
        EscapeInteractiveObject(
          id = "ch7_obj_board_prod",
          zoneId = "ch7_zone_vault",
          title = "لوح باقی‌ماندهِ ضرب",
          shortTag = "سرنخ ضرب و باقیمانده",
          kind = EscapeObjectKind.CLUE_BOARD,
          isoX = 0.14f,
          isoY = 0.22f,
          elevation = 0.34f,
          inspectDescription = "چگونگی تقلیلِ باقی‌مانده حاصل‌ضرب R₁(x)·R₂(x) بر مقسوم‌علیه.",
          clueRewardId = "ch7_clue_prod_rem",
        ),
        EscapeInteractiveObject(
          id = "ch7_obj_chest_quad",
          zoneId = "ch7_zone_vault",
          title = "گاوصندوق درجه‌دوی R(x)",
          shortTag = "قفل ۷ (مقسوم درجه‌۲)",
          kind = EscapeObjectKind.CIPHER_CHEST,
          isoX = 0.62f,
          isoY = 0.74f,
          elevation = 0.20f,
          inspectDescription = "پیداکردن خطِ باقی‌مانده R(x) = mx + n بر (x−1)(x−3).",
          puzzleId = "p7_7_quadratic_remainder",
        ),
        EscapeInteractiveObject(
          id = "ch7_obj_exit_ch7",
          zoneId = "ch7_zone_vault",
          title = "دروازه خروجی بانک کسرها",
          shortTag = "قفل نهایی (خروج)",
          kind = EscapeObjectKind.EXIT_GATE,
          isoX = 0.88f,
          isoY = 0.24f,
          elevation = 0.40f,
          inspectDescription = "مهر نهایی خزانه با معمای باقی‌مانده حاصل‌ضرب F(x)·G(x).",
          puzzleId = "p7_8_product_remainder",
          requiredSolvedPuzzleIds = setOf("p7_7_quadratic_remainder"),
          lockedMessage = "دروازه پایانی قفل است! ابتدا قفل ۷ (گاوصندوق درجه‌دو) را باز کن.",
          isFinalExit = true,
        ),
      ),
  )

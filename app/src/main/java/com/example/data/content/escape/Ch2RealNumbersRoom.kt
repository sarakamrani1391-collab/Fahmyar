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
import com.example.domain.model.MathDiagramType
import com.example.domain.model.MathVisualDiagram
import com.example.domain.model.NumberLineInterval
import com.example.domain.model.NumberLinePoint
import com.example.domain.model.NumberLineSpec

internal val chapter2RealNumbersRoom: EscapeRoomDefinition =
  EscapeRoomDefinition(
    id = "room_ch2",
    chapterId = "math9_ch2",
    chapterNumber = 2,
    chapterTitle = "عددهای حقیقی",
    roomTitle = "پرونده عددهای گمشده (آزمایشگاه اندازه‌گیری)",
    tagline = "کسرهای میانه و متناوب، درخت کالکین–ویلف، محور گنگ‌ها و قدرمطلق‌های تودرتو",
    storyIntro =
      "در آزمایشگاه اندازه‌گیری رصدخانه، کپسول‌های استاندارد طول و زمان بین کسرهای گویا و مقیاس‌های گنگ قفل شده‌اند. همراه با کارآگاه از ۳ بخش آزمایشگاه عبور کن تا عددهای گمشده را بازیابی و درِ خروج را باز کنی.",
    escapeVictoryStory =
      "عالی کارآگاه! با یافتن کسر منحصربه‌فرد میانه، بازکردن قفل اعشار متناوب، مرتب‌سازی اعداد گنگ، ردیابی درخت کالکین–ویلف و ساده‌سازی قدرمطلق‌های π²، مقیاس‌های آزمایشگاه دقیق کالیبره شدند و قفل خروج باز شد.",
    estimatedMinutes = 20,
    difficultyLabel = "تکمیلی و تحلیلی",
    isPlayable = true,
    visualTheme = EscapeRoomVisualTheme.MEASUREMENT_LAB,
    badgeTitle = "کلیددار محور پیوسته",
    badgeDescription = "تسلط کامل بر اعداد گویا، گنگ، محور حقیقی و قدرمطلق در فصل ۲",
    zones =
      listOf(
        EscapeZone(
          id = "ch2_zone_fractions",
          orderIndex = 1,
          title = "بخش ۱: تالار کسرها و اعشار متناوب",
          subtitle = "نقطه شروع · ۳ قفل آغازین تا راهروی محور",
          ambianceNote =
            "ترازوی کسری و دستگاه دوره گردش روی میزها قرار دارند. با سرنخ میانه، قفل کسر و ترتیب گنگ‌ها را بشکن.",
          floorThemeRole = "ENTRANCE",
          requiredSolvedPuzzleId = null,
          adjacentZoneIds = listOf("ch2_zone_axis"),
        ),
        EscapeZone(
          id = "ch2_zone_axis",
          orderIndex = 2,
          title = "بخش ۲: راهروی محور اعداد و کالکین–ویلف",
          subtitle = "بازگشایی‌شده با قفل ۳ · ساخت هندسی گنگ‌ها",
          ambianceNote =
            "محور نورانی روی کف راهرو کشیده شده و درخت دودویی کسرها روی دیوار می‌درخشد. مسیر کسرها و مجموعه‌های گنگ را رمزگشایی کن.",
          floorThemeRole = "LIBRARY",
          requiredSolvedPuzzleId = "p2_3_irrational_order",
          lockedReason = "ابتدا قفل ۳ (ترتیب کارت‌های حقیقی) در تالار کسرها را باز کن.",
          adjacentZoneIds = listOf("ch2_zone_fractions", "ch2_zone_vault"),
        ),
        EscapeZone(
          id = "ch2_zone_vault",
          orderIndex = 3,
          title = "بخش ۳: گاوصندوق قدرمطلق و تقریب",
          subtitle = "بازگشایی‌شده با قفل ۶ · چالش نهایی آزمایشگاه",
          ambianceNote =
            "دو قفل آخر در برابر دروازه آزمایشگاه قرار دارند: معادله قدرمطلق‌های شامل π² و مجموعه توان‌دار (-۱)^x.",
          floorThemeRole = "OBSERVATORY",
          requiredSolvedPuzzleId = "p2_6_set_classification",
          lockedReason = "ابتدا قفل ۶ (تشخیص عددهای گنگ) در راهروی محور را حل کن.",
          adjacentZoneIds = listOf("ch2_zone_axis"),
        ),
      ),
    clues =
      listOf(
        EscapeClue(
          id = "ch2_clue_mediant",
          title = "کارت کسر میانه و مقایسه",
          badgeLabel = "سرنخ ۱",
          storyText =
            "روی ترازوی آزمایشگاه حک شده: «برای دو کسر مثبت a/b < c/d، کسر میانه‌ی (a+c)/(b+d) همیشه اکیداً بین آن دو قرار می‌گیرد!»",
          mathTip =
            "کسر میانه بین ۷/۱۰ و ۵/۷ برابر (۷+۵)/(۱۰+۷) = ۱۲/۱۷ است و با کوچک‌ترین مخرج ممکن در آن بازه ساخته می‌شود.",
        ),
        EscapeClue(
          id = "ch2_clue_repeating",
          title = "برگه اعشار متناوب مرکب",
          badgeLabel = "سرنخ ۲",
          storyText =
            "در تبدیل 0.ab̅c به کسر متعارفی، فراموش نکن بخش غیرتکراری را از عدد کامل کم کنی و برای بخش غیرتکراری به تعداد رقم‌هایش صفر در مخرج بگذاری!",
          mathTip =
            "برای تبدیل 0.2(18) کافی است ۱۰۰۰x = 218.(18) را از ۱۰x = 2.(18) کم کنیم: ۹۹۰x = ۲۱۶.",
        ),
        EscapeClue(
          id = "ch2_clue_tree",
          title = "نقشه درخت کالکین–ویلف",
          badgeLabel = "سرنخ ۳",
          storyText =
            "در درخت کالکین–ویلف از هر کسر n/m دو فرزند چپ n/(m+n) (کوچک‌تر از ۱) و راست (n+m)/m (بزرگ‌تر از ۱) ساخته می‌شود.",
          mathTip =
            "برای پیداکردن والد یک کسرِ مثبت p/q: اگر p < q باشد والد آن p/(q−p) و اگر p > q باشد والد آن (p−q)/q است.",
        ),
        EscapeClue(
          id = "ch2_clue_irrational_trap",
          title = "جدول تله‌های عددهای گویا و گنگ",
          badgeLabel = "سرنخ ۴",
          storyText =
            "یادداشت کارآگاه: «ظاهر رادیکالی یا اعشاری بی‌پایان همیشه نشانه گنگ بودن نیست؛ گاهی دو گنگ در ضرب یا اعشار متناوب زیر رادیکال گویا می‌شوند!»",
          mathTip =
            "مثلاً ۱٫۷̅ = ۱۶/۹ است پس ریشه دومش ۴/۳ و گویا می‌شود؛ اما تفاضل یک عدد گنگ با یک عدد گویای غیرصفر همیشه گنگ است.",
        ),
        EscapeClue(
          id = "ch2_clue_abs_sign",
          title = "آیین‌نامه تعیین علامت قدرمطلق",
          badgeLabel = "سرنخ ۵",
          storyText =
            "پیش از برداشتن علامت قدرمطلق |A − B| حتماً مربع یا تقریب مطمئن A و B را مقایسه کن تا جهت تفاضل برعکس نشود.",
          mathTip =
            "می‌دانیم ۳٫۱ < π < ۳٫۲؛ پس ۹٫۶۱ < π² < ۱۰٫۲۴ (دقیق‌تر π² ≈ ۹٫۸۷). بنابراین ۱۵ − π² مثبت و π² − ۷ نیز مثبت است.",
        ),
        EscapeClue(
          id = "ch2_clue_parity",
          title = "کلید زوج و فرد در (-۱)^x",
          badgeLabel = "سرنخ ۶",
          storyText =
            "روی قفل خروج نوشته است: «وقتی x عددی منفی است، علامت (-۱)^x فقط به زوج یا فرد بودنِ خود x بستگی دارد نه علامتش!»",
          mathTip =
            "برای x = -2 داریم (-۱)^(-۲) = +۱ ولی برای x = -1 داریم (-۱)^(-۱) = -۱.",
        ),
      ),
    puzzles =
      listOf(
        EscapePuzzle(
          id = "p2_1_mediant_fraction",
          title = "قفل ۱: کسر منحصربه‌فرد ترازو",
          subtitle = "مقایسه کسرها و ویژگی کسر میانه",
          difficultyTierLabel = "متوسط",
          storyPrompt =
            "ترازوی کسرها فقط یک وزنه با مخرج کوچک‌تر از ۲۰ را می‌پذیرد که دقیقاً بین کفه ۷/۱۰ و کفه ۵/۷ بنشیند.",
          mathQuestion =
            "چند کسر متعارفی ساده‌شده‌ی c/d (با d < 20) وجود دارد که شرط ۷/۱۰ < c/d < ۵/۷ را برقرار کند، و آن کسر کدام است؟",
          inputType = EscapePuzzleInputType.SINGLE_CHOICE,
          options =
            listOf(
              EscapePuzzleOption("opt_a", "تنها یک کسر وجود دارد و برابر ۱۲/۱۷ است"),
              EscapePuzzleOption(
                "opt_b",
                "تنها یک کسر وجود دارد و برابر ۱۱/۱۶ است",
                wrongFeedback = "دقت کن: ۱۱/۱۶ = ۰٫۶۸۷۵ است که از ۷/۱۰ = ۰٫۷ کوچک‌تر بوده و اصلاً در این بازه نیست!",
              ),
              EscapePuzzleOption(
                "opt_c",
                "دو کسر در این بازه با مخرج کمتر از ۲۰ وجود دارند (۱۱/۱۵ و ۱۲/۱۷)",
                wrongFeedback = "بررسی کن: ۱۱/۱۵ = ۰٫۷۳۳ از ۵/۷ ≈ ۰٫۷۱۴ بزرگ‌تر است و بیرون از بازه قرار می‌گیرد!",
              ),
              EscapePuzzleOption(
                "opt_d",
                "هیچ کسری با مخرج کوچک‌تر از ۲۰ در این بازه پیدا نمی‌شود",
                wrongFeedback = "با قانون میانه (a+c)/(b+d) داریم (۷+۵)/(۱۰+۷) = ۱۲/۱۷ ≈ ۰٫۷۰۵۸ که با مخرج ۱۷ کاملاً بین ۰٫۷ و ۰٫۷۱۴۳ است.",
              ),
            ),
          correctOptionIds = setOf("opt_a"),
          hints =
            listOf(
              "از خاصیت میانه دو کسر ۷/۱۰ و ۵/۷ استفاده کن: کسر (۷+۵)/(۱۰+۷) چه عددی است؟",
              "برای مخرج‌های ۱ تا ۱۹، بررسی کن آیا کسری بین ۰٫۷ و ۰٫۷۱۴۲۸ هست یا نه: مثلاً ۷d/10 < c < 5d/7.",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: نامساوی ۷/۱۰ < c/d < ۵/۷ را با مخرج مشترک به ۷d < 10c و ۷c < 5d تبدیل می‌کنیم.",
              "گام ۲: یعنی ۰٫۷d < c < ۰٫۷۱۴۲۸d؛ پس اختلاف دو کران برابر d/۷۰ است.",
              "گام ۳: با آزمایش مخرج‌های d < 20، تنها برای d = 17 در بازه (۱۱٫۹ , ۱۲٫۱۴) عدد صحیح c = 12 قرار می‌گیرد.",
              "گام ۴: جالب آنکه ۱۲/۱۷ دقیقاً میانه دو کسر (۷+۵)/(۱۰+۷) است؛ پس تنها یک کسر با مخرج زیر ۲۰ یعنی ۱۲/۱۷ وجود دارد.",
            ),
          misconceptionSummary =
            "اشتباه رایج: فراموش کردن ویژگی میانه (a+c)/(b+d) یا آزمایش نکردن دقیق حدود نامساوی برای d < 20.",
          conceptTag = "مقایسه کسرها و کسر میانه",
          basePoints = 150,
        ),
        EscapePuzzle(
          id = "p2_2_repeating_period",
          title = "قفل ۲: تبدیل متناوب مرکب دفترچه",
          subtitle = "تبدیل عدد اعشاری متناوب به کسر ساده",
          difficultyTierLabel = "متوسط",
          storyPrompt =
            "دفترچه اندازه‌گیری مقدار عدد x = ۰٫۲۱۸۱۸۱۸... را در حالت ساده‌شده به شکل p/q می‌خواهد و رمز قفل برابر مجموع p + q است.",
          mathQuestion =
            "اگر عدد اعشاری متناوب x = 0.2(18) (یعنی ...۰٫۲۱۸۱۸۱۸) را به کسرِ ساده‌نشدنی p/q تبدیل کنیم، مقدار p + q کدام است؟",
          inputType = EscapePuzzleInputType.NUMERIC_INPUT,
          expectedNumericAnswer = 67,
          numericUnitLabel = "واحد",
          numericMisconceptionHints =
            mapOf(
              1116 to "شما کسر ۲۱۸/۹۹۹ را گرفتی! ولی رقم ۲ تکراری نیست و مخرج باید یک ۹ و دو ۹ و یک ۰ یعنی ۹۹۰ باشد و ۲ هم از ۲۱۸ کم شود.",
              604 to "شما ۲۱۸/۹۹۰ = ۱۰۹/۴۹۵ را جمع زدی (۱۰۹+۴۹۵=۶۰۴)، ولی فراموش کردی بخش غیرتکراری «۲» را از ۲۱۸ کم کنی (۲۱۸ − ۲ = ۲۱۶).",
              271 to "عدد ۲۱۶ + ۵۵ = ۲۷۱ نادرست است؛ کسر ۲۱۶/۹۹۰ ساده می‌شود (ب.م.م = ۱۸) که صورت و مخرج را به ۱۲ و ۵۵ کاهش می‌دهد.",
            ),
          hints =
            listOf(
              "۱۰x = ۲٫۱۸۱۸... و ۱۰۰۰x = ۲۱۸٫۱۸۱۸... است؛ اگر این دو معادله را از هم کم کنی قسمت متناوب حذف می‌شود.",
              "از ۹۹۰x = ۲۱۶ داریم x = ۲۱۶/۹۹۰؛ صورت و مخرج را بر ۱۸ ساده کن تا p و q پیدا شوند.",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: فرض می‌کنیم x = 0.2181818...",
              "گام ۲: دو طرف را در ۱۰ و ۱۰۰۰ ضرب می‌کنیم: 10x = 2.1818... و 1000x = 218.1818...",
              "گام ۳: با تفریق دو رابطه داریم 990x = 218 − 2 = 216 ⇒ x = 216/990.",
              "گام ۴: صورت و مخرج را بر ۱۸ تقسیم می‌کنیم: p/q = 12/55 (متباین نسبت به هم). پس p + q = 12 + 55 = 67.",
            ),
          misconceptionSummary =
            "اشتباه رایج: کم نکردن رقم غیرتکراری (۲) از صورت یا قراردادن ۹۹۹ به جای ۹۹۰ در مخرج اعشار متناوب مرکب.",
          conceptTag = "تبدیل اعشار متناوب مرکب به کسر",
          basePoints = 160,
        ),
        EscapePuzzle(
          id = "p2_3_irrational_order",
          title = "قفل ۳: قفسه ترتیب مقیاس‌های گنگ",
          subtitle = "مقایسه دقیق اعداد گنگ و گویا نزدیک به هم",
          difficultyTierLabel = "سخت",
          storyPrompt =
            "روی قفسه ۴ میله با مقادیر منفی نزدیک به هم چیده شده‌اند. برای باز کردن درِ راهروی محور، آن‌ها را از کوچک‌ترین به بزرگ‌ترین (بالا به پایین: ۱=کوچک‌ترین، ۴=بزرگ‌ترین) بچین.",
          mathQuestion =
            "این ۴ عدد حقیقی را از کوچک‌ترین به بزرگ‌ترین مرتب کن:\n(π ≈ 3.1416 ، √3 ≈ 1.7321 ، √2 ≈ 1.4142)",
          inputType = EscapePuzzleInputType.ORDERING,
          options =
            listOf(
              EscapePuzzleOption(
                "ord_a",
                "−√3",
                wrongFeedback = "مقدار −√3 حدود −1.7321 است؛ بین −22/7+1.4 (≈ −1.7429) و −1−1/√2 (≈ −1.7071) قرار می‌گیرد.",
              ),
              EscapePuzzleOption(
                "ord_d",
                "−1 − 1/√2",
                wrongFeedback = "از آنجا که 1/√2 = √2/2 ≈ 0.7071 است، −1 − 1/√2 ≈ −1.7071 بزرگ‌ترین عدد این مجموعه منفی است!",
              ),
              EscapePuzzleOption(
                "ord_b",
                "π − 5",
                wrongFeedback = "مقدار π − 5 حدود −1.8584 است و از بقیه‌ی اعداد بیشتر به سمت چپ محور رفته، پس باید کوچک‌ترین (اولین) باشد!",
              ),
              EscapePuzzleOption(
                "ord_c",
                "1.4 − 22/7",
                wrongFeedback = "کسر 22/7 ≈ 3.1429 است، پس 1.4 − 22/7 ≈ −1.7429 می‌شود که از −√3 (≈ −1.7321) کوچک‌تر و از π−5 بزرگ‌تر است.",
              ),
            ),
          orderingTargetIds = listOf("ord_b", "ord_c", "ord_a", "ord_d"),
          hints =
            listOf(
              "مقدار تقریبی هر چهار عدد را تا سه‌رقم اعشار بنویس: در اعداد منفی، قدرمطلق بزرگ‌تر یعنی عدد کوچک‌تر!",
              "1/√2 برابر √2/2 ≈ 0.707 است؛ پس −1 − 1/√2 ≈ −1.707، در حالی که −√3 ≈ −1.732 و 1.4 − 22/7 = 1.4 − 3.1428 ≈ −1.743.",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: π − 5 ≈ 3.1416 − 5 = −1.8584 (قدرمطلق ۱٫۸۵۸ ← کوچک‌ترین).",
              "گام ۲: 1.4 − 22/7 ≈ 1.4 − 3.1429 = −1.7429.",
              "گام ۳: −√3 ≈ −1.7321 (از −1.7429 بزرگ‌تر است چون قدرمطلق کوچکتری دارد).",
              "گام ۴: −1 − 1/√2 = −1 − √2/2 ≈ −1.7071 ← بزرگ‌ترین عدد روی محور.",
            ),
          misconceptionSummary =
            "اشتباه رایج: برعکس کردن جهت ترتیب در اعداد منفی یا اشتباه گرفتن π با ۲۲/۷ به صورت دقیق.",
          conceptTag = "مقایسه و ترتیب اعداد گویا و گنگ",
          basePoints = 180,
          diagram =
            MathVisualDiagram(
              id = "ch2_diag_order",
              type = MathDiagramType.NUMBER_LINE,
              title = "موقعیت تقریبی اعداد بین −۲ و −۱٫۵ روی محور",
              caption = "در سمت منفی محور، هر چه به صفر نزدیک‌تر شویم عدد بزرگ‌تر است.",
              numberLineSpec =
                NumberLineSpec(
                  minValue = -3,
                  maxValue = 0,
                  points =
                    listOf(
                      NumberLinePoint(-1.858, "π − 5", isIrrational = true),
                      NumberLinePoint(-1.743, "1.4 − 22/7", isIrrational = false),
                      NumberLinePoint(-1.732, "−√3", isIrrational = true),
                      NumberLinePoint(-1.707, "−1 − 1/√2", isIrrational = true),
                    ),
                ),
            ),
        ),
        EscapePuzzle(
          id = "p2_4_numberline_construction",
          title = "قفل ۴: مختصات پرگار روی محور",
          subtitle = "ساخت هندسی عدد گنگ با مرکز غیر از مبدأ",
          difficultyTierLabel = "سخت",
          storyPrompt =
            "دستگاه محور اعداد، مثلث قائم‌الزاویه OAB با ضلع‌های قائمه ۲ و ۱ را از نقطه‌ی A = −1 روی محور بنا کرده و پرگار را به سمت راست چرخانده است!",
          mathQuestion =
            "روی محور اعداد حقیقی، پاره خطی از نقطه‌ی A = −1 تا B = +1 روی محور جدا کرده (طول AB = 2) و در نقطه B عمودی به طول BC = 1 رسم می‌کنیم. حال به مرکز نقطه‌ی A = −1 و شعاع AC کمانی رسم می‌کنیم تا محور را در جهت **مثبت (سمت راست A)** در نقطه M قطع کند. مختصات نقطه M کدام است؟",
          inputType = EscapePuzzleInputType.SINGLE_CHOICE,
          options =
            listOf(
              EscapePuzzleOption("opt_m1", "−1 + √5"),
              EscapePuzzleOption(
                "opt_m2",
                "√5",
                wrongFeedback = "طول شعاع AC = √5 درست است، اما مرکز کمان نقطه −1 است نه مبدأ 0! پس باید فاصله √5 را از −1 جلو بروی.",
              ),
              EscapePuzzleOption(
                "opt_m3",
                "1 + √5",
                wrongFeedback = "شعاع دایره از مرکز A = −1 اندازه گرفته شده نه از نقطه B = +1!",
              ),
              EscapePuzzleOption(
                "opt_m4",
                "−1 + √3",
                wrongFeedback = "ضلع‌های قائمه برابر ۲ و ۱ هستند، پس طبق فیثاغورس AC² = 2² + 1² = 5 نه 3!",
              ),
            ),
          correctOptionIds = setOf("opt_m1"),
          hints =
            listOf(
              "ابتدا طول وتر AC را در مثلث قائم‌الزاویه ABC با ضلع‌های AB = 1 − (−1) = 2 و BC = 1 حساب کن.",
              "نقطه روی محور به اندازه شعاع در سمت راست مرکز قرار می‌گیرد: یعنی مختصات مرکز + شعاع.",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: فاصله بین A = −1 و B = 1 برابر AB = 2 واحد است.",
              "گام ۲: در مثلث قائم‌الزاویه ABC، با قضیه فیثاغورس داریم AC = √(2² + 1²) = √5.",
              "گام ۳: چون مرکز کمان روی A = −1 و حرکت به سمت راست (جهت مثبت) به اندازه √5 است، مختصات نقطه M برابر −1 + √5 می‌شود.",
            ),
          misconceptionSummary =
            "اشتباه رایج: نوشتن مستقیم طول وتر (√5) بدون در نظر گرفتن مختصات مرکز پرگار (A = −1).",
          conceptTag = "نمایش هندسی اعداد گنگ روی محور",
          basePoints = 185,
          diagram =
            MathVisualDiagram(
              id = "ch2_diag_constr",
              type = MathDiagramType.NUMBER_LINE,
              title = "کمان پرگار از مرکز A = −1 به شعاع √5",
              caption = "نقطه M در سمت راست ۰ و نزدیک ۱٫۲۳۶ روی محور قرار می‌گیرد.",
              numberLineSpec =
                NumberLineSpec(
                  minValue = -2,
                  maxValue = 3,
                  points =
                    listOf(
                      NumberLinePoint(-1.0, "A = -1"),
                      NumberLinePoint(1.0, "B = 1"),
                      NumberLinePoint(1.236, "M = -1 + √5", isIrrational = true),
                    ),
                ),
            ),
        ),
        EscapePuzzle(
          id = "p2_5_calkin_wilf",
          title = "قفل ۵: کد مسیر درخت کالکین–ویلف",
          subtitle = "ردیابی کسرها در دنباله درختی کالکین–ویلف",
          difficultyTierLabel = "پیشرفته و ترکیبی",
          storyPrompt =
            "قانون درخت کالکین–ویلف این است: هر کسر n/m دو فرزند چپ n/(m+n) و راست (n+m)/m دارد. ردیابی معکوس کسر هدفِ ۵/۷ را تا رسیدن به ریشه‌ی ۱/۱ تکمیل کن!",
          mathQuestion =
            "با توجه به قانون درخت کالکین–ویلف، خانه‌های خالی مسیر برگشت از کسر ۵/۷ به ریشه ۱/۱ را کامل کن:",
          inputType = EscapePuzzleInputType.MULTI_BLANK,
          blankSlots =
            listOf(
              EscapeBlankSlot(
                id = "slot_parent_5_7",
                prompt = "والد مستقیم کسر ۵/۷ چیست؟",
                choices =
                  listOf(
                    EscapePuzzleOption("p1_a", "۵/۲"),
                    EscapePuzzleOption(
                      "p1_b",
                      "۲/۷",
                      wrongFeedback = "در فرزند چپ یعنی n/(m+n) = ۵/۷ صورت ثابت می‌ماند (n=5) و مخرج قدیمی برابر m = 7 − 5 = 2 است، نه ۲/۷!",
                    ),
                    EscapePuzzleOption(
                      "p1_c",
                      "۵/۱۲",
                      wrongFeedback = "۵/۱۲ فرزندِ چپِ ۵/۷ است نه والد آن!",
                    ),
                  ),
                correctChoiceId = "p1_a",
              ),
              EscapeBlankSlot(
                id = "slot_parent_5_2",
                prompt = "والد کسر ۵/۲ چیست؟",
                choices =
                  listOf(
                    EscapePuzzleOption("p2_a", "۳/۲"),
                    EscapePuzzleOption(
                      "p2_b",
                      "۵/۳",
                      wrongFeedback = "چون ۵ > ۲ است، این کسر فرزند راست (n+m)/m = ۵/۲ بوده که مخرجش m=2 ثابت می‌ماند و صورت قبلی n = 5 − 2 = 3 است.",
                    ),
                    EscapePuzzleOption(
                      "p2_c",
                      "۲/۳",
                      wrongFeedback = "در کسرهای بزرگ‌تر از ۱ مخرج والد تغییر نمی‌کند (m = 2).",
                    ),
                  ),
                correctChoiceId = "p2_a",
              ),
              EscapeBlankSlot(
                id = "slot_parent_3_2",
                prompt = "والد کسر ۳/۲ قبل از رسیدن به ۱/۱ چیست؟",
                choices =
                  listOf(
                    EscapePuzzleOption("p3_a", "۱/۲"),
                    EscapePuzzleOption(
                      "p3_b",
                      "۳/۱",
                      wrongFeedback = "چون ۳/۲ > ۱ است پس از (n+m)/m آمده که m=2 و n=3−2=1، یعنی کسر ۱/۲.",
                    ),
                  ),
                correctChoiceId = "p3_a",
              ),
            ),
          hints =
            listOf(
              "هر کسری که از ۱ کوچک‌تر است (n < m) حتماً فرزندِ چپ است و مخرجِ والدش از کم کردنِ صورت از مخرج به دست می‌آید.",
              "فرزندان چپ و راست از ۱/۱ شروع می‌شوند: ۱/۱ ← چپ: ۱/۲ ← راست: ۳/۲ ← راست: ۵/۲ ← چپ: ۵/۷.",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: ۵/۷ < ۱ است؛ پس با شکل n/(m+n) از n/m ساخته شده که n = 5 و m = 7 − 5 = 2 ⇒ والد = ۵/۲.",
              "گام ۲: ۵/۲ > ۱ است؛ پس با شکل (n+m)/m ساخته شده که m = 2 و n = 5 − 2 = 3 ⇒ والد = ۳/۲.",
              "گام ۳: ۳/۲ > ۱ است؛ پس m = 2 و n = 3 − 2 = 1 ⇒ والد = ۱/۲ که خود فرزند چپ ریشه ۱/۱ است.",
            ),
          misconceptionSummary =
            "اشتباه رایج: جابه‌جا کردن صورت و مخرج در حرکت رو به عقب یا اشتباه گرفتن فرزند با والد در درخت کالکین–ویلف.",
          conceptTag = "الگوی کسرها و درخت کالکین–ویلف",
          basePoints = 200,
        ),
        EscapePuzzle(
          id = "p2_6_set_classification",
          title = "قفل ۶: غربال اعداد گنگ",
          subtitle = "تفکیک دقیق عددهای گنگ از تله‌های ظاهری گویا",
          difficultyTierLabel = "سخت",
          storyPrompt =
            "برای ورود به گاوصندوق تقریب، دستگاه غربالگر را طوری تنظیم کن که فقط و فقط عددهای **گنگ (ℚ')** را جدا کند.",
          mathQuestion =
            "کدام یک از اعداد زیر **گنگ (اصم)** هستند؟ (همه موارد درست را انتخاب کن)",
          inputType = EscapePuzzleInputType.MULTI_SELECT,
          options =
            listOf(
              EscapePuzzleOption("opt_g1", "۰٫۱۰۱۱۰۰۱۱۱۰۰۰۰۱۱۱۱۱..."),
              EscapePuzzleOption(
                "opt_g2",
                "√(۱٫۷̅)",
                wrongFeedback = "تله اعشار متناوب زیر رادیکال! داریم ۱٫۷̅ = ۱ + ۷/۹ = ۱۶/۹ و جذرش می‌شود ۴/۳ که کاملاً گویاست!",
              ),
              EscapePuzzleOption("opt_g3", "۲۲/۷ − π"),
              EscapePuzzleOption(
                "opt_g4",
                "(√3 − √2)(√3 + √2)",
                wrongFeedback = "تله اتحاد مزدوج! حاصل ضرب برابر ۳ − ۲ = ۱ است که یک عدد طبیعی و گویاست!",
              ),
              EscapePuzzleOption("opt_g5", "√۰٫۹"),
            ),
          correctOptionIds = setOf("opt_g1", "opt_g3", "opt_g5"),
          hints =
            listOf(
              "تک‌تک عبارت‌ها را قبل از قضاوت تا حد امکان ساده کن: ۱٫۷̅ برابر چه کسری است؟ ۰٫۹ چطور؟",
              "توجه کن ۲۲/۷ تقریب گویای π است نه مساویِ واقعیِ π! بنابراین ۲۲/۷ − π ≠ ۰ بوده و گنگ باقی می‌ماند.",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: ۰٫۱۰۱۱۰۰۱۱۱... الگوی منظمِ غیرمتناوب دارد (تعداد صفرها و یک‌ها مدام زیاد می‌شود)، پس گنگ است.",
              "گام ۲: ۱٫۷̅ = ۱۶/۹ ⇒ √(۱۶/۹) = ۴/۳ (گویا).",
              "گام ۳: ۲۲/۷ عدد گویا و π گنگ است؛ تفاضل گویا و گنگ همواره گنگ است (۲۲/۷ ≠ π).",
              "گام ۴: (√3−√2)(√3+√2) = 3−2 = 1 (گویا).",
              "گام ۵: √۰٫۹ = √(۹/۱۰) = ۳/√۱۰ که به دلیل √۱۰ در مخرج گنگ است.",
            ),
          misconceptionSummary =
            "اشتباه رایج: فرض اینکه ۲۲/۷ برابر دقیق π است، یا گویا پنداشتن √۰٫۹ (اشتباه گرفتن با √۰٫۰۹ = ۰٫۳).",
          conceptTag = "تشخیص اعداد گویا و گنگ",
          basePoints = 200,
        ),
        EscapePuzzle(
          id = "p2_7_nested_abs_irrational",
          title = "قفل ۷: دیواره قدرمطلق‌های تودرتو",
          subtitle = "تعیین علامت عبارت‌های شامل π² و قدرمطلق تو در تو",
          difficultyTierLabel = "پیشرفته و ترکیبی",
          storyPrompt =
            "رمز گاوصندوق، مقدارِ دقیق و صحیحِ عبارتِ زیر است که در ظاهر عددِ گنگِ π² دارد اما با تعیین علامتِ درست به یک عدد صحیح زیبا ساده می‌شود!",
          mathQuestion =
            "حاصل ساده‌شده‌ی عبارت زیر را بیابید:\nE = |۱۵ − π²| + |π² − ۷| + |−۲ − |۱ − |−۲|||",
          inputType = EscapePuzzleInputType.NUMERIC_INPUT,
          expectedNumericAnswer = 11,
          numericUnitLabel = "واحد",
          numericMisconceptionHints =
            mapOf(
              5 to "احتمالاً |−۲ − |۱−۲|| را برابر −۳ گرفتی و از ۸ کم کردی؛ ولی قدرمطلق بیرونی همیشه علامت را مثبت می‌کند (+۳)!",
              7 to "به علامت |۱−|−۲|| دقت کن: |−۲| = ۲، پس |۱−۲| = ۱ و سپس |−۲−۱| = ۳ می‌شود نه ۱.",
              9 to "اگر علامت π² − 7 را اشتباه منفی فرض کرده باشی عبارت از بین نمی‌رود؛ بررسی کن π > 3 ⇒ π² > 9 > 7.",
              13 to "فقط در بخش عددی دچار خطای محاسبه علامت شدی: |−۲ − |۱ − |−۲||| = |−۲ − |−۱|| = |−۲ − ۱| = ۳ و ۸ + ۳ = ۱۱.",
            ),
          hints =
            listOf(
              "می‌دانیم ۳ < π < ۴ و دقیق‌تر ۹ < π² < ۱۰ (چون π ≈ ۳٫۱۴). پس علامتِ درونِ هر دو قدرمطلقِ اول مثبت است!",
              "بخش سوم را از درونی‌ترین قدرمطلق باز کن: اول |−۲| = ۲، بعد |۱ − ۲| = ۱، و در آخر |−۲ − ۱|.",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: چون π ≈ ۳٫۱۴۱۶ است، داریم ۹ < π² < ۱۰؛ پس ۱۵ − π² > ۰ و π² − ۷ > ۰.",
              "گام ۲: بنابراین |۱۵ − π²| + |π² − ۷| = (۱۵ − π²) + (π² − ۷) = ۱۵ − ۷ = ۸.",
              "گام ۳: از داخل به خارج بخش سوم را حساب می‌کنیم: |−۲| = ۲ ⇒ |۱ − ۲| = |−۱| = ۱ ⇒ |−۲ − ۱| = |−۳| = ۳.",
              "گام ۴: جمع نهایی E = ۸ + ۳ = ۱۱.",
            ),
          misconceptionSummary =
            "اشتباه رایج: ترس از عدد π² و جایگذاری تقریبی آن یا خطا در ترتیب باز کردن قدرمطلق‌های تودرتو.",
          conceptTag = "قدرمطلق و ساده‌سازی عبارات حقیقی",
          basePoints = 220,
        ),
        EscapePuzzle(
          id = "p2_8_parity_abs_set",
          title = "قفل نهایی: دروازه مجموعه و قدرمطلق",
          subtitle = "ترکیب مجموعه‌های شرطی، اعداد صحیح و قدرمطلق",
          difficultyTierLabel = "پیشرفته و ترکیبی",
          storyPrompt =
            "آخرین قفل آزمایشگاه عددهای حقیقی! مجموعه‌ی B را با شرطِ قدرمطلقی روی اعداد صحیح تشکیل بده و مجموع اعضای متمایز آن را وارد کن.",
          mathQuestion =
            "مجموعه‌ی B = { (-۱)^x · |x − ۳|²  |  x ∈ ℤ , |x| ≤ ۲ } تعریف شده است.\nمجموع همه‌ی اعضای مجموعه‌ی B برابر چند است؟",
          inputType = EscapePuzzleInputType.NUMERIC_INPUT,
          expectedNumericAnswer = 15,
          numericUnitLabel = "واحد",
          numericMisconceptionHints =
            mapOf(
              23 to "حواست باشد x های منفی (-1 و -2) هم شرط |x| ≤ 2 را دارند! شاید (-1)^(-1) = -1 را مثبت گرفته‌ای.",
              16 to "عضوِ متناظر با x = 0 را فراموش نکردی؟ (-۱)^۰ × |۰ − ۳|² = ۱ × ۹ = ۹.",
              47 to "جمع مقادیر مطلق اعضا (۱+۴+۹+۱۶+۲۵=۵۵) یا بی‌توجهی به علامت (-۱)^x در x = -1 باعث عدد بزرگ‌تر شد.",
              55 to "علامتِ (-۱)^x برای x های فرد (-۱ و ۱) منفی است و باعث تفریق ۱۶ و ۴ می‌شود.",
            ),
          hints =
            listOf(
              "ابتدا همه اعداد صحیح x با شرط |x| ≤ ۲ را بنویس: {−۲، −۱، ۰، ۱، ۲}.",
              "مقدار عبارت را برای هر پنج عضو حساب کن: به یاد داشته باش برای توان منفیِ زوج مثل −۲، حاصل (-۱)^(-۲) برابر +۱ است.",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: مقادیر مجاز x عبارت‌اند از: −۲، −۱، ۰، ۱ و ۲.",
              "گام ۲: برای x = −۲ ← (+۱) × |−۵|² = +۲۵ ؛ برای x = −۱ ← (−۱) × |−۴|² = −۱۶.",
              "گام ۳: برای x = ۰ ← (+۱) × |−۳|² = +۹ ؛ برای x = ۱ ← (−۱) × |−۲|² = −۴ ؛ برای x = ۲ ← (+۱) × |−۱|² = +۱.",
              "گام ۴: اعضای متمایز B برابر {−۱۶، −۴، ۱، ۹، ۲۵} است و مجموعشان: ۲۵ − ۱۶ + ۹ − ۴ + ۱ = ۱۵.",
            ),
          misconceptionSummary =
            "اشتباه رایج: نادیده گرفتن x های منفی در نامساوی |x| ≤ ۲ یا اشتباه در علامت (-۱)^x با توان منفی.",
          conceptTag = "مجموعه، قدرمطلق و اعداد صحیح",
          basePoints = 250,
          diagram =
            MathVisualDiagram(
              id = "ch2_diag_interval",
              type = MathDiagramType.NUMBER_LINE,
              title = "اعضای صحیح در بازه‌ی [−۲ , ۲] مطابق شرط |x| ≤ ۲",
              numberLineSpec =
                NumberLineSpec(
                  minValue = -3,
                  maxValue = 3,
                  intervals = listOf(NumberLineInterval(-2.0, 2.0, startInclusive = true, endInclusive = true)),
                  points = listOf(NumberLinePoint(-2.0, "-2"), NumberLinePoint(0.0, "0"), NumberLinePoint(2.0, "2")),
                ),
            ),
        ),
      ),
    objects =
      listOf(
        // بخش ۱: تالار کسرها
        EscapeInteractiveObject(
          id = "ch2_obj_board1",
          zoneId = "ch2_zone_fractions",
          title = "تابلوی میانه کسرها",
          shortTag = "سرنخ میانه",
          kind = EscapeObjectKind.CLUE_BOARD,
          isoX = 0.14f,
          isoY = 0.22f,
          elevation = 0.35f,
          inspectDescription = "فرمول جادویی کسر میانه بین دو کسر روی تابلو یادداشت شده است.",
          clueRewardId = "ch2_clue_mediant",
        ),
        EscapeInteractiveObject(
          id = "ch2_obj_scale",
          zoneId = "ch2_zone_fractions",
          title = "ترازوی کسر مرموز",
          shortTag = "قفل ۱ (میانه)",
          kind = EscapeObjectKind.SCALE_BALANCE,
          isoX = 0.45f,
          isoY = 0.28f,
          elevation = 0.25f,
          inspectDescription = "ترازوی کالیبراسیون بین وزنه‌های ۷/۱۰ و ۵/۷ متوقف شده است.",
          puzzleId = "p2_1_mediant_fraction",
          clueRewardId = "ch2_clue_repeating",
        ),
        EscapeInteractiveObject(
          id = "ch2_obj_ledger",
          zoneId = "ch2_zone_fractions",
          title = "دفترچه دوره گردش",
          shortTag = "قفل ۲ (متناوب)",
          kind = EscapeObjectKind.DESK_LEDGER,
          isoX = 0.72f,
          isoY = 0.78f,
          elevation = 0.18f,
          inspectDescription = "دفترچه محاسبات اعشار متناوب روی میز قرار دارد.",
          puzzleId = "p2_2_repeating_period",
          requiredSolvedPuzzleIds = setOf("p2_1_mediant_fraction"),
          lockedMessage = "قفلساز دفترچه قفل است! ابتدا قفل ۱ (ترازوی کسر) را حل کن.",
        ),
        EscapeInteractiveObject(
          id = "ch2_obj_rack_order",
          zoneId = "ch2_zone_fractions",
          title = "قفسه میله‌های گنگ",
          shortTag = "قفل ۳ (ترتیب)",
          kind = EscapeObjectKind.BOOKSHELF_LOCK,
          isoX = 0.48f,
          isoY = 0.66f,
          elevation = 0.34f,
          inspectDescription = "چهار میله مدرج با مقادیر منفی نزدیک به هم باید مرتب شوند.",
          puzzleId = "p2_3_irrational_order",
          requiredSolvedPuzzleIds = setOf("p2_2_repeating_period"),
          lockedMessage = "میله‌ها مهار شده‌اند! ابتدا قفل ۲ (دفترچه دوره گردش) را باز کن.",
          unlocksZoneId = "ch2_zone_axis",
        ),
        EscapeInteractiveObject(
          id = "ch2_obj_door_axis",
          zoneId = "ch2_zone_fractions",
          title = "درِ راهروی محور",
          shortTag = "در به بخش ۲",
          kind = EscapeObjectKind.ZONE_DOOR,
          isoX = 0.88f,
          isoY = 0.24f,
          elevation = 0.38f,
          inspectDescription = "مسیر ورود به راهروی محور پیوسته اعداد حقیقی.",
          requiredSolvedPuzzleIds = setOf("p2_3_irrational_order"),
          lockedMessage = "در راهرو بسته است! قفل ۳ (مرتب‌سازی میله‌های گنگ) را حل کن.",
          targetZoneId = "ch2_zone_axis",
        ),
        // بخش ۲: راهروی محور اعداد
        EscapeInteractiveObject(
          id = "ch2_obj_compass_console",
          zoneId = "ch2_zone_axis",
          title = "کنسول پرگار و محور",
          shortTag = "قفل ۴ (پرگار)",
          kind = EscapeObjectKind.NUMBER_LINE_CONSOLE,
          isoX = 0.18f,
          isoY = 0.20f,
          elevation = 0.26f,
          inspectDescription = "خط‌کش و پرگار دیجیتال محور اعداد روی این کنسول روشن است.",
          puzzleId = "p2_4_numberline_construction",
          clueRewardId = "ch2_clue_tree",
        ),
        EscapeInteractiveObject(
          id = "ch2_obj_tree_machine",
          zoneId = "ch2_zone_axis",
          title = "رمزنگار کالکین–ویلف",
          shortTag = "قفل ۵ (درخت کسر)",
          kind = EscapeObjectKind.CODE_MACHINE,
          isoX = 0.62f,
          isoY = 0.48f,
          elevation = 0.22f,
          inspectDescription = "ماشین مسیرهای دودویی درخت کالکین–ویلف برای ردیابی ۵/۷.",
          puzzleId = "p2_5_calkin_wilf",
          requiredSolvedPuzzleIds = setOf("p2_4_numberline_construction"),
          lockedMessage = "چرخ‌دنده مسیر درخت متوقف است! ابتدا قفل ۴ (کنسول پرگار) را حل کن.",
          clueRewardId = "ch2_clue_irrational_trap",
        ),
        EscapeInteractiveObject(
          id = "ch2_obj_sieve_chest",
          zoneId = "ch2_zone_axis",
          title = "صندوقچه غربال اعداد گنگ",
          shortTag = "قفل ۶ (غربال گنگ)",
          kind = EscapeObjectKind.CIPHER_CHEST,
          isoX = 0.72f,
          isoY = 0.80f,
          elevation = 0.18f,
          inspectDescription = "دستگاه تفکیک اعداد گنگ و گویا در انتهای راهرو.",
          puzzleId = "p2_6_set_classification",
          requiredSolvedPuzzleIds = setOf("p2_5_calkin_wilf"),
          lockedMessage = "تسمه صندوقچه بسته است! ابتدا قفل ۵ (کالکین–ویلف) را کامل کن.",
          unlocksZoneId = "ch2_zone_vault",
        ),
        EscapeInteractiveObject(
          id = "ch2_obj_door_vault",
          zoneId = "ch2_zone_axis",
          title = "درِ گاوصندوق قدرمطلق",
          shortTag = "در به بخش ۳",
          kind = EscapeObjectKind.ZONE_DOOR,
          isoX = 0.88f,
          isoY = 0.24f,
          elevation = 0.38f,
          inspectDescription = "ورودی گاوصندوق تقریب و قدرمطلق.",
          requiredSolvedPuzzleIds = setOf("p2_6_set_classification"),
          lockedMessage = "قفل مغناطیسی فعال است! ابتدا قفل ۶ (صندوقچه غربال) را باز کن.",
          targetZoneId = "ch2_zone_vault",
        ),
        // بخش ۳: گاوصندوق قدرمطلق
        EscapeInteractiveObject(
          id = "ch2_obj_board_abs",
          zoneId = "ch2_zone_vault",
          title = "تابلوی تعیین علامت π²",
          shortTag = "سرنخ قدرمطلق",
          kind = EscapeObjectKind.CLUE_BOARD,
          isoX = 0.16f,
          isoY = 0.22f,
          elevation = 0.34f,
          inspectDescription = "تخمین دقیق π² و علامت عبارت‌های قدرمطلقی روی دیوار.",
          clueRewardId = "ch2_clue_abs_sign",
        ),
        EscapeInteractiveObject(
          id = "ch2_obj_abs_console",
          zoneId = "ch2_zone_vault",
          title = "پانل قدرمطلق تودرتو",
          shortTag = "قفل ۷ (قدرمطلق)",
          kind = EscapeObjectKind.CODE_MACHINE,
          isoX = 0.64f,
          isoY = 0.74f,
          elevation = 0.20f,
          inspectDescription = "پانل عددی برای محاسبه عبارت شامل π².",
          puzzleId = "p2_7_nested_abs_irrational",
          clueRewardId = "ch2_clue_parity",
        ),
        EscapeInteractiveObject(
          id = "ch2_obj_exit_ch2",
          zoneId = "ch2_zone_vault",
          title = "دروازه خروج آزمایشگاه",
          shortTag = "قفل نهایی (خروج)",
          kind = EscapeObjectKind.EXIT_GATE,
          isoX = 0.88f,
          isoY = 0.24f,
          elevation = 0.40f,
          inspectDescription = "آخرین قفل آزمایشگاه عددهای حقیقی در انتظار کد نهایی است.",
          puzzleId = "p2_8_parity_abs_set",
          requiredSolvedPuzzleIds = setOf("p2_7_nested_abs_irrational"),
          lockedMessage = "مهر نهایی فعال است! ابتدا قفل ۷ (پانل قدرمطلق تودرتو) را باز کن.",
          isFinalExit = true,
        ),
      ),
  )

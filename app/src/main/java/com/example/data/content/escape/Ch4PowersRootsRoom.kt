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

internal val chapter4PowersRootsRoom: EscapeRoomDefinition =
  EscapeRoomDefinition(
    id = "room_ch4",
    chapterId = "math9_ch4",
    chapterNumber = 4,
    chapterTitle = "توان و ریشه",
    roomTitle = "معبد توان و ریشه (محفظه‌های انرژی)",
    tagline = "برج توان‌های تودرتو، شمارش پایه‌های منفی، نماد علمی، تله √(a²) و روش ابراهیم",
    storyIntro =
      "هسته‌های انرژی معبد باستانی توان و ریشه به علت اشتباه در توان‌های منفی و علامت‌های ریشه‌گیری قفل شده‌اند. از ۳ تالار انرژی عبور کن و هر ۸ هسته را هم‌تراز کن تا درِ خروج گشوده شود!",
    escapeVictoryStory =
      "انرژی معبد متعادل شد! با چیرگی بر ترتیب توان‌های منفی، شمارش زوج‌های (m, n) با پایه منفی، رمزگشایی برج ۲^(۲^(۲^۲))، تمیز نماد علمی، احتیاط علامت در √((a−6)⁶(a−3)³)، روش ابراهیم برای ∛۱۲ و گویاکردن مخرج فرجه ۳، تمام هسته‌ها فعال شدند.",
    estimatedMinutes = 20,
    difficultyLabel = "چالشی و تکمیلی",
    isPlayable = true,
    visualTheme = EscapeRoomVisualTheme.POWERS_TEMPLE,
    badgeTitle = "مهندس هسته‌های توان و ریشه",
    badgeDescription = "تسلط کامل بر قوانین توان صحیح، نماد علمی و ریشه‌گیری فرجه nام در فصل ۴",
    zones =
      listOf(
        EscapeZone(
          id = "ch4_zone_gate",
          orderIndex = 1,
          title = "بخش ۱: تالار توان‌های صحیح و منفی",
          subtitle = "نقطه شروع · مقایسه، پایه‌های منفی و برج توان",
          ambianceNote =
            "سه هسته آبی رنگ توان در تالار اول برق می‌زنند. بدون کنترل پایه‌های منفی، برج توان به کار نمی‌افتد.",
          floorThemeRole = "ENTRANCE",
          requiredSolvedPuzzleId = null,
          adjacentZoneIds = listOf("ch4_zone_reactor"),
        ),
        EscapeZone(
          id = "ch4_zone_reactor",
          orderIndex = 2,
          title = "بخش ۲: رآکتور نماد علمی و علامت رادیکال",
          subtitle = "بازگشایی‌شده با قفل ۳ · دام‌های استاندارد علمی و √(x²)",
          ambianceNote =
            "رآکتور مرکزی با مقیاس‌های نجومی و رادیکال‌های دارای متغیر در حال تپش است. به شرط علامت داخل رادیکال دقت ویژه کن.",
          floorThemeRole = "LIBRARY",
          requiredSolvedPuzzleId = "p4_3_power_tower",
          lockedReason = "ابتدا قفل ۳ (برج توان‌های تودرتو) را در تالار اول حل کن.",
          adjacentZoneIds = listOf("ch4_zone_gate", "ch4_zone_sanctum"),
        ),
        EscapeZone(
          id = "ch4_zone_sanctum",
          orderIndex = 3,
          title = "بخش ۳: محراب ریشه سوم و دروازه خروج",
          subtitle = "بازگشایی‌شده با قفل ۶ · رادیکال‌های تودرتو و گویاکردن فرجه ۳",
          ambianceNote =
            "در انتهای معبد، سنگ‌نوشته‌ی «ابراهیم» برای تقریب ∛ و دستگاه گویاکردن کسرهای فرجه ۳ قرار دارند.",
          floorThemeRole = "OBSERVATORY",
          requiredSolvedPuzzleId = "p4_6_nested_radical_product",
          lockedReason = "ابتدا قفل ۶ (معادله رادیکال‌های تودرتو) را در رآکتور حل کن.",
          adjacentZoneIds = listOf("ch4_zone_reactor"),
        ),
      ),
    clues =
      listOf(
        EscapeClue(
          id = "ch4_clue_neg_exp",
          title = "قاعده پایه منفی و توان زوج",
          badgeLabel = "سرنخ ۱",
          storyText =
            "روی هسته معبد حک شده: «هرگاه m^n = ۲^k باشد، فقط پایه‌های مثبت را نشمار! اگر n زوج باشد، منفیِ آن پایه هم دقیقاً همان حاصل مثبت را می‌دهد!»",
          mathTip =
            "به عنوان نمونه (-۲)^۲۰ = ۲^۲۰ و (-۴)^۱۰ = ۲^۲۰ است؛ اما (-۲^۲۰)^۱ = -۲^۲۰ ≠ ۲^۲۰!",
        ),
        EscapeClue(
          id = "ch4_clue_power_tower",
          title = "اولیت پرانتز در برج توان",
          badgeLabel = "سرنخ ۲",
          storyText =
            "در محاسبه a^(b^c) همیشه توان‌رسانی از بالا به پایین انجام می‌شود؛ یعنی ابتدا b^c را حساب می‌کنیم نه (a^b)^c!",
          mathTip =
            "۲^(۲^(۲^۲)) = ۲^(۲^۴) = ۲^۱۶ است؛ در حالی که (((۲^۲)^۲)^۲) برابر ۲^۸ می‌شد.",
        ),
        EscapeClue(
          id = "ch4_clue_sci",
          title = "ضابطه سخت‌گیرانه نماد علمی",
          badgeLabel = "سرنخ ۳",
          storyText =
            "برای اینکه عبارت a × 10^n نماد علمی معتبر باشد، شرط اجباری ۱ ≤ |a| < ۱۰ باید بدون اغماض برقرار باشد.",
          mathTip =
            "مثلاً ۰٫۹۹۹ × ۱۰^۸ چون از ۱ کوچک‌تر است و ۱۰ × ۱۰^۴ چون مساوی ۱۰ است، هیچ‌کدام نماد علمی نیستند!",
        ),
        EscapeClue(
          id = "ch4_clue_abs_root",
          title = "قانون طلایی √(u²n) = |u|^n",
          badgeLabel = "سرنخ ۴",
          storyText =
            "در خروج عامل از زیر رادیکال با فرجه زوج، هیچ‌وقت علامتِ قدرمطلق را پیش از تعیین علامتِ کران‌ها حذف نکن!",
          mathTip =
            "اگر ۳ < a < ۵ باشد، آنگاه (a − ۶) منفی است (پس |a−۶| = ۶−a) اما (a − ۳) مثبت است و بیرون می‌آید.",
        ),
        EscapeClue(
          id = "ch4_clue_ebrahim",
          title = "تکنیک ابراهیم برای ارقام اعشاری ∛N",
          badgeLabel = "سرنخ ۵",
          storyText =
            "برای یافتن دو رقم اول پس از ممیزِ ∛N بدون ماشین‌حساب، دنبال عددی k بگرد که k³ < N × ۱۰^۶ < (k+۱)³ باشد!",
          mathTip =
            "زیرا ضربِ N در ۱۰^۶ پس از ریشه‌گیری سوم در ۱۰۰ ضرب می‌شود و ارقام صدم را به عدد صحیح می‌رساند.",
        ),
        EscapeClue(
          id = "ch4_clue_cube_rat",
          title = "تکمیل مکعب در مخرج فرجه ۳",
          badgeLabel = "سرنخ ۶",
          storyText =
            "برای گویاکردن 1/∛a اشتباه رایجِ ضرب در ∛a فقط مخرج را به ∛(a²) می‌رساند؛ باید مخرج را به مکعب کامل برسانی!",
          mathTip =
            "برای نمونه 1/∛9 = 1/∛(3²) را باید در ∛3 ضرب کرد تا مخرج ∛27 = 3 شود.",
        ),
      ),
    puzzles =
      listOf(
        EscapePuzzle(
          id = "p4_1_negative_fraction_order",
          title = "قفل ۱: ترتیب هسته‌های توان منفی",
          subtitle = "مقایسه مقادیر منفی و کسری با توان‌های صحیح",
          difficultyTierLabel = "متوسط",
          storyPrompt =
            "چهار میله انرژی در تالار اول دارای توان‌های منفی و علامت‌های نزدیک هستند. میله‌ها را از **کوچک‌ترین به بزرگ‌ترین** مرتب کن.",
          mathQuestion =
            "چهار عدد زیر را از کوچک به بزرگ (۱=کوچک‌ترین، ۴=بزرگ‌ترین) بچین:",
          inputType = EscapePuzzleInputType.ORDERING,
          options =
            listOf(
              EscapePuzzleOption(
                "o_a",
                "(-1/4)^(-1)",
                wrongFeedback = "کسر (-۱/۴)^(-۱) برابر −۴ است که کوچک‌ترین عدد این مجموعه منفی است!",
              ),
              EscapePuzzleOption(
                "o_c",
                "-(1/2)^2",
                wrongFeedback = "علامت منفی بیرون پرانتز است؛ پس -(۱/۲)^۲ = -۱/۴ که بین -۱/۲ و +۱/۱۶ قرار می‌گیرد.",
              ),
              EscapePuzzleOption(
                "o_d",
                "(-1/2)^4",
                wrongFeedback = "توان ۴ زوج است و منفی را مثبت می‌کند: (-۱/۲)^۴ = +۱/۱۶ ← بزرگ‌ترین عدد!",
              ),
              EscapePuzzleOption(
                "o_b",
                "(-1/2)^(-1)",
                wrongFeedback = "کسر (-۱/۲)^(-۱) برابر −۲ است که از −۴ بزرگ‌تر و از −۱/۴ کوچک‌تر است.",
              ),
            ),
          orderingTargetIds = listOf("o_a", "o_b", "o_c", "o_d"),
          hints =
            listOf(
              "تک‌تک عبارت‌ها را به کسر یا عدد ساده تبدیل کن: توان -۱ کسر را معکوس می‌کند (علامت عوض نمی‌شود).",
              "حواست باشد: در -(۱/۲)^۲ توان ۲ روی منفی اثر ندارد (حاصل = -۱/۴)، اما در (-۱/۲)^۴ توان ۴ روی منفی اثر دارد (+۱/۱۶).",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: (-۱/۴)^(-۱) = −۴ (کوچک‌ترین).",
              "گام ۲: (-۱/۲)^(-۱) = −۲.",
              "گام ۳: -(۱/۲)^۲ = −۱/۴.",
              "گام ۴: (-۱/۲)^۴ = +۱/۱۶ (تنها عدد مثبت، پس بزرگ‌ترین).",
            ),
          misconceptionSummary =
            "اشتباه رایج: اشتباه گرفتن توان منفی با قرینه کردن علامت یا یکسان فرض کردن -a^n با (-a)^n.",
          conceptTag = "مقایسه توان‌های صحیح و علامت",
          basePoints = 155,
        ),
        EscapePuzzle(
          id = "p4_2_mn_pairs_2_20",
          title = "قفل ۲: رمز زوج‌های مرتب توان‌دار",
          subtitle = "شمارش (m, n) ∈ ℤ×ℤ در معادله m^n = ۲^۲۰",
          difficultyTierLabel = "سخت",
          storyPrompt =
            "قفل شمارشگر فقط تعداد کلِ جفت اعدادِ صحیحِ (m, n) را می‌پذیرد که انرژی آن‌ها دقیقاً برابر ۲^۲۰ شود؛ فریب پایه‌های منفی را نخور!",
          mathQuestion =
            "چند جفتِ مرتبِ **عدد صحیح** (m, n) ∈ ℤ × ℤ وجود دارد که در معادله‌ی\nm^n = ۲^۲۰\nصدق کنند؟ (دقت کن m می‌تواند منفی هم باشد!)",
          inputType = EscapePuzzleInputType.NUMERIC_INPUT,
          expectedNumericAnswer = 10,
          numericUnitLabel = "جفت",
          numericMisconceptionHints =
            mapOf(
              6 to "عدد ۶ فقط شمارشگر مقادیر **مثبت** m است ({2, 4, 16, 32, 1024, 2^20})؛ اما وقتی n زوج است مقدار منفی -m هم دقیقاً +۲^۲۰ می‌دهد!",
              12 to "شما برای هر ۶ مقسوم‌علیه مثبت، یک قرینه منفی هم در نظر گرفتی؛ اما n=5 (پایه ±۱۶) و n=1 (پایه -۲^۲۰) فردند و نتیجه را منفی می‌کنند!",
              5 to "مقسوم‌علیه‌های مثبت ۲۰ دقیقاً ۶ عدد هستند (۱، ۲، ۴، ۵، ۱۰، ۲۰) نه ۵ عدد.",
              20 to "شما تعداد کل جواب‌ها را با خود نمای ۲۰ اشتباه گرفتی.",
            ),
          hints =
            listOf(
              "ابتدا چک کن آیا n می‌تواند منفی یا صفر باشد؟ برای |m| ≥ ۱ و n ≤ ۰ مقدار m^n ≤ ۱ است پس ممکن نیست؛ بنابراین n حتماً مقسوم‌علیهِ مثبت ۲۰ است.",
              "مقسوم‌علیه‌های مثبت ۲۰ عبارت‌اند از {1, 2, 4, 5, 10, 20}. برای هر n زوج (4 تا از 6 حالت!) هم پایه +2^(20/n) و هم پایه -2^(20/n) مجازند!",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: چون m و n صحیح‌اند و حاصل ۲^۲۰ > ۱ است، پس n باید عددی طبیعی و مقسوم‌علیه ۲۰ باشد: n ∈ {1, 2, 4, 5, 10, 20}.",
              "گام ۲: برای هر ۶ مقدار n، پایه‌های مثبت 2^(20/n) جواب می‌دهند ← ۶ جفت: (2,20), (4,10), (16,5), (32,4), (1024,2), (2^20, 1).",
              "گام ۳: برای توان‌های **زوج** n ∈ {2, 4, 10, 20} (دقیقاً ۴ مقدار)، پایه‌های منفی هم جواب می‌دهند: (-2,20), (-4,10), (-32,4), (-1024,2).",
              "گام ۴: در n = 1 و n = 5 توان فرد است و پایه منفی حاصل منفی می‌دهد؛ پس مجموعاً ۶ + ۴ = ۱۰ جفت معتبر داریم.",
            ),
          misconceptionSummary =
            "اشتباه رایج: نادیده گرفتن پایه‌های منفی هنگام توان زوج (رسیدن به ۶) یا تعمیم پایه‌های منفی به توان‌های فرد (رسیدن به ۱۲).",
          conceptTag = "شمارش حالت‌های توان با پایه‌های صحیح و منفی",
          basePoints = 195,
        ),
        EscapePuzzle(
          id = "p4_3_power_tower",
          title = "قفل ۳: برج توان‌های پلکانی",
          subtitle = "سلسله توان‌های تودرتو و تبدیل پایه ۲ به ۴",
          difficultyTierLabel = "سخت",
          storyPrompt =
            "برای بازکردن مسیر رآکتور، باید دو پارامتر x (بر حسب توان ۲) و y را در تساوی برج توان زیر کشف کنی.",
          mathQuestion =
            "اگر در معادله‌ی زیر داشته باشیم:\n۲^(۲^(۲^۲)) = ۲^(۲^۲) × x = ۴^(y³)\nدر این صورت اگر x = ۲^k باشد، مقدارِ مجموعِ **k + y** چند است؟",
          inputType = EscapePuzzleInputType.NUMERIC_INPUT,
          expectedNumericAnswer = 14,
          numericUnitLabel = "واحد",
          numericMisconceptionHints =
            mapOf(
              6 to "دام اولویت برج توان! ۲^(۲^(۲^۲)) برابر (((۲^۲)^۲)^۲) = ۲^۸ نیست! توان‌رسانی از بالا حساب می‌شود: ۲^۲=۴ ← ۲^۴=۱۶ ← ۲^۱۶.",
              10 to "در معادله‌ی ۴^(y³) = ۲^۱۶ پایه ۴ را به ۲² تبدیل کن: ۲^(2y³) = ۲^۱۶ ⇒ y³ = ۸ ⇒ y = ۲ (و k = ۱۲، پس مجموع ۱۴ است).",
              16 to "عدد ۱۶ توانِ نهایی کلِ عبارت (۲^۱۶) است، نه مقدارِ k + y!",
              20 to "شما به جای کم کردن نمای ۴ از ۱۶ (۱۶ − ۴ = ۱۲) توان‌ها را اشتباهاً جمع یا تقسیم کردی (۱۶/۴ = ۴؟).",
            ),
          hints =
            listOf(
              "برج سمت چپ را از بالاترین طبقه محاسبه کن: ۲^۲ = ۴، سپس ۲^۴ = ۱۶؛ پس کل سمت چپ برابر ۲^۱۶ است!",
              "از ۲^۱۶ = ۲^۴ × ۲^k داریم k = ۱۶ − ۴ = ۱۲؛ و از ۴^(y³) = ۲^(2y³) = ۲^۱۶ داریم y³ = ۸ پس y = ۲.",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: سمت چپ از بالا حساب می‌شود: ۲^(۲^(۲^۲)) = ۲^(۲^۴) = ۲^۱۶.",
              "گام ۲: از ۲^۱۶ = ۲^۴ × ۲^k نتیجه می‌گیریم ۴ + k = ۱۶ ⇒ k = ۱۲.",
              "گام ۳: از ۴^(y³) = (۲²)^(y³) = ۲^(۲y³) = ۲^۱۶ نتیجه می‌گیریم ۲y³ = ۱۶ ⇒ y³ = ۸ ⇒ y = ۲.",
              "گام ۴: بنابراین k + y = ۱۲ + ۲ = ۱۴.",
            ),
          misconceptionSummary =
            "اشتباه رایج: محاسبه برج توان از پایین به بالا و تبدیل آن به ضرب توان‌ها (۲^۸) به جای ۲^(۲^۴) = ۲^۱۶.",
          conceptTag = "برج توان و معادلات نمایی",
          basePoints = 200,
        ),
        EscapePuzzle(
          id = "p4_4_scientific_notation_filter",
          title = "قفل ۴: فیلتر نماد علمی رآکتور",
          subtitle = "تشخیص ضابطه دقیق ۱ ≤ |a| < ۱۰ و عملیات با نماد علمی",
          difficultyTierLabel = "متوسط",
          storyPrompt =
            "پانل ورودی رآکتور چند عدد بزرگ و کوچک را نشان می‌دهد؛ فقط آن‌هایی را علامت بزن که **کاملاً درست و مطابق تعریف رسمی نماد علمی** نوشته شده‌اند (یا معادلشان).",
          mathQuestion =
            "کدام موارد زیر، یک **نماد علمی استاندارد و معتبر** هستند؟ (همه موارد درست را انتخاب کن)",
          inputType = EscapePuzzleInputType.MULTI_SELECT,
          options =
            listOf(
              EscapePuzzleOption("opt_sci1", "۱ × ۱۰^(−۱۲)"),
              EscapePuzzleOption(
                "opt_sci2",
                "۰٫۹۹۹ × ۱۰^۸",
                wrongFeedback = "نامعتبر! ضریب ۰٫۹۹۹ اکیداً کوچک‌تر از ۱ است و شرط ۱ ≤ |a| < ۱۰ را نقض می‌کند (درستش ۹٫۹۹ × ۱۰^۷ است).",
              ),
              EscapePuzzleOption(
                "opt_sci3",
                "۱۰ × ۱۰^(−۵)",
                wrongFeedback = "نامعتبر! در تعریف نماد علمی ضریب باید اکیداً کوچک‌تر از ۱۰ باشد؛ خود ۱۰ مجاز نیست (درستش ۱ × ۱۰^(−۴) است).",
              ),
              EscapePuzzleOption("opt_sci4", "۹٫۹۸ × ۱۰^۰"),
              EscapePuzzleOption(
                "opt_sci5",
                "۲٫۵ × ۱۰^(۰٫۵)",
                wrongFeedback = "نامعتبر! در نماد علمی، توانِ پایه ۱۰ حتماً باید عدد **صحیح** باشد نه اعشاری ۰٫۵!",
              ),
            ),
          correctOptionIds = setOf("opt_sci1", "opt_sci4"),
          hints =
            listOf(
              "تعریف رسمی را خط‌کش بگذار: در a × 10^n هم باید ۱ ≤ a < ۱۰ باشد (۱ مجاز است ولی ۱۰ نه!) و هم n ∈ ℤ (صحیح) باشد.",
              "دقت کن که ۱۰^۰ = ۱ یک توان صحیح است؛ پس ۹٫۹۸ × ۱۰^۰ کاملاً معتبر است!",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: در ۱ × ۱۰^(−۱۲)، ضریب ۱ در بازه [۱, ۱۰) و توان −۱۲ صحیح است ← معتبر.",
              "گام ۲: در ۰٫۹۹۹ × ۱۰^۸ ضریب < ۱ ← نامعتبر.",
              "گام ۳: در ۱۰ × ۱۰^(−۵) ضریب برابر ۱۰ (نه < ۱۰) ← نامعتبر.",
              "گام ۴: در ۹٫۹۸ × ۱۰^۰ ضریب در [۱, ۱۰) و توان ۰ عدد صحیح است ← معتبر.",
              "گام ۵: در ۲٫۵ × ۱۰^(۰٫۵) توانِ ۱۰ صحیح نیست ← نامعتبر.",
            ),
          misconceptionSummary =
            "اشتباه رایج: مجاز دانستن ضریب ۱۰ یا ۰٫۹۹۹ در نماد علمی یا نپذیرفتن توان صفر (۱۰^۰).",
          conceptTag = "ضابطه استاندارد نماد علمی",
          basePoints = 160,
        ),
        EscapePuzzle(
          id = "p4_5_variable_radical_sign",
          title = "قفل ۵: تله علامت در ساده‌سازی رادیکال",
          subtitle = "قانون √(x²) = |x| در بازه‌ی محدود متغیر",
          difficultyTierLabel = "سخت",
          storyPrompt =
            "سیستم خنک‌کننده روی بازه‌ی ۳ < a < ۵ کار می‌کند. برای بیرون کشیدن عامل‌های توان‌دار از زیر رادیکال باید علامت دقیق تک‌تک عبارت‌ها را تنظیم کنی.",
          mathQuestion =
            "اگر بدانیم **۳ < a < ۵** است، حاصل ساده‌شده‌ی عبارت زیر را در دو بخشِ مشخص شده کامل کن:\nR = √( (a − ۶)² · (a − ۳)³ )",
          inputType = EscapePuzzleInputType.MULTI_BLANK,
          blankSlots =
            listOf(
              EscapeBlankSlot(
                id = "rad_slot1",
                prompt = "بخش بیرون‌آمده از زیر رادیکال برای عامل (a − ۶)² کدام است؟",
                choices =
                  listOf(
                    EscapePuzzleOption("rs1_ok", "(۶ − a)"),
                    EscapePuzzleOption(
                      "rs1_bad1",
                      "(a − ۶)",
                      wrongFeedback = "تله علامت! چون a < 5 < 6 است پس a − 6 منفی می‌شود و √((a−6)²) = |a − 6| = 6 − a خواهد شد!",
                    ),
                    EscapePuzzleOption(
                      "rs1_bad2",
                      "(a − ۶)²",
                      wrongFeedback = "توان ۲ زیر رادیکال با فرجه ۲ ساده می‌شود و تبدیل به توان ۱ قدرمطلقی می‌گردد.",
                    ),
                  ),
                correctChoiceId = "rs1_ok",
              ),
              EscapeBlankSlot(
                id = "rad_slot2",
                prompt = "بخش باقی‌مانده و بیرون‌آمده برای عامل (a − ۳)³ چیست؟",
                choices =
                  listOf(
                    EscapePuzzleOption("rs2_ok", "(a − ۳)√(a − ۳)"),
                    EscapePuzzleOption(
                      "rs2_bad1",
                      "(۳ − a)√(۳ − a)",
                      wrongFeedback = "چون a > 3 است مقدار (a − 3) مثبت می‌باشد؛ پس هیچ منفی نباید اضافه شود و زیر رادیکال هم منفی نمی‌شود!",
                    ),
                    EscapePuzzleOption(
                      "rs2_bad2",
                      "−(a − ۳)√(a − ۳)",
                      wrongFeedback = "علامت منفیِ بخش (۶−a) در پرانتز خودِ آن لحاظ شده و نباید دوباره به کل عبارت ضرب شود.",
                    ),
                  ),
                correctChoiceId = "rs2_ok",
              ),
            ),
          hints =
            listOf(
              "یک عدد نمونه در بازه (۳, ۵) مثل a = ۴ را برای تست علامت هر پرانتز در ذهن امتحان کن: ۴ − ۶ = −۲ (منفی) ولی ۴ − ۳ = +۱ (مثبت).",
              "عبارت (a−3)³ را به شکل (a−3)² · (a−3) بنویس تا یک عامل توان ۲ بیرون بیاید.",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: برای ۳ < a < ۵، مقدار a − ۶ < ۰ منفی و مقدار a − ۳ > ۰ مثبت است.",
              "گام ۲: از √((a − ۶)²) = |a − ۶| چون داخل منفی است قرینه‌اش یعنی (۶ − a) بیرون می‌آید.",
              "گام ۳: از √((a − ۳)³) = |a − ۳|√(a − ۳) چون داخل مثبت است، خودِ (a − ۳)√(a − ۳) حاصل می‌شود.",
              "گام ۴: نتیجه کل: R = (۶ − a)(a − ۳)√(a − ۳).",
            ),
          misconceptionSummary =
            "اشتباه رایج: نوشتن √(x²) = x بدون چک کردن علامت، در حالی که وقتی پایه منفی است حاصل برابر -x خواهد شد.",
          conceptTag = "خروج از رادیکال با قدرمطلق و شرط علامت",
          basePoints = 195,
        ),
        EscapePuzzle(
          id = "p4_6_nested_radical_product",
          title = "قفل ۶: معادله رادیکال‌های زنجیره‌ای",
          subtitle = "تبدیل ریشه تو‌در‌تو به توان کسری و حل معادله",
          difficultyTierLabel = "سخت",
          storyPrompt =
            "این آخرین قفل رآکتور پیش از محراب است! معادله رادیکال تودرتوی زیر را برای یافتن مقدار x حل کن.",
          mathQuestion =
            "اگر داشته باشیم:\n√( ۲ · √( ۲ · √(۲x) ) ) = ۴\nمقدار عددی x کدام است؟",
          inputType = EscapePuzzleInputType.NUMERIC_INPUT,
          expectedNumericAnswer = 512,
          numericUnitLabel = "واحد",
          numericMisconceptionHints =
            mapOf(
              8 to "به این توجه کن که برای خلاص شدن از ۳ رادیکال تودرتو باید ۳ بار دو طرف را به توان ۲ برسانی (۴² = ۱۶، ۱۶² = ۲۵۶ و...).",
              128 to "شما ۴ را به ۱۶ رساندی اما ۲ اول را هم به جای تقسیم روی کلِ طرف دوم جا انداختی! گام‌به‌گام توان ۲ برسان.",
              256 to "در مرحله آخر تقسیم بر ۲ را فراموش کردی! ۲۵۶ × ۴؟ یا ۱۰۲۴/۲ = ۵۱۲.",
              64 to "توان دومِ ۱۶ می‌شود ۲۵۶ نه ۶۴!",
            ),
          hints =
            listOf(
              "از بیرونی‌ترین رادیکال شروع کن: دو طرف را به توان ۲ برسان تا ۲ · √(۲ · √(۲x)) = ۱۶ شود.",
              "حالا تقسیم بر ۲ کن: √(۲ · √(۲x)) = ۸. دوباره توان ۲ برسان: ۲ · √(۲x) = ۶۴ ⇒ √(۲x) = ۳۲ ⇒ ۲x = ۱۰۲۴!",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: با به توان ۲ رساندن بیرونی‌ترین رادیکال: ۲ · √(۲ · √(۲x)) = ۴² = ۱۶ ⇒ √(۲ · √(۲x)) = ۸.",
              "گام ۲: با به توان ۲ رساندن مرحله دوم: ۲ · √(۲x) = ۸² = ۶۴ ⇒ √(۲x) = ۳۲.",
              "گام ۳: با به توان ۲ رساندن آخرین رادیکال: ۲x = ۳۲² = ۱۰۲۴ ⇒ x = ۵۱۲.",
              "گام ۴ (بررسی با توان کسری): ۲^(1/2 + 1/4 + 1/8) · x^(1/8) = 2² ⇒ 2^(7/8) · x^(1/8) = 2^(16/8) ⇒ x = 2⁹ = ۵۱۲.",
            ),
          misconceptionSummary =
            "اشتباه رایج: ضرب کردن توان یا فراموش کردن تاثیر عدد ۲ هنگام هر بار به توان ۲ رساندن.",
          conceptTag = "معادلات رادیکالی تودرتو",
          basePoints = 205,
        ),
        EscapePuzzle(
          id = "p4_7_ebrahim_cube_digits",
          title = "قفل ۷: روش ابراهیم برای ارقام اعشاری ∛۱۲",
          subtitle = "تقریب عدد گنگ با فرجه ۳ تا دو رقم اعشار بدون ماشین‌حساب",
          difficultyTierLabel = "پیشرفته و ترکیبی",
          storyPrompt =
            "روی سنگ‌نوشته‌ی محراب، روش ابراهیم حک شده است: برای دانستنِ ارقام اعشاری ریشه سوم یک عدد، آن را در ۱۰ به توانِ مضربِ ۳ ضرب کن و بین دو مکعبِ متوالی محصور کن!",
          mathQuestion =
            "می‌خواهیم **دو رقم اولِ پس از ممیز** عدد ∛۱۲ (یعنی مقدار تقریبی با دو رقم اعشار و بدون گرد کردن رو به بالا، شکل `2.AB`) را پیدا کنیم.\nمی‌دانیم: ۲۲۸³ = ۱۱٬۸۵۲٬۳۵۲ و ۲۲۹³ = ۱۲٬۰۰۸٬۹۸۹ است.\nعدد صحیحِ دو‌رقمیِ `AB` (دو رقم بعد از ممیز در نمایش ۲٫AB...) چند است؟",
          inputType = EscapePuzzleInputType.NUMERIC_INPUT,
          expectedNumericAnswer = 28,
          numericUnitLabel = "رقم",
          numericMisconceptionHints =
            mapOf(
              29 to "تله تقریب و گرد کردن! چون ۱۲٬۰۰۰٬۰۰۰ بین ۲۲۸³ و ۲۲۹³ است، مقدار دقیق برابر ۲٫۲۸۹... می‌باشد؛ دو رقمِ اولِ بعد از ممیز خودِ ۲۸ است (و با گرد کردن ۲٫۲۹ می‌شد، اما سؤال «دو رقم اول بعد از ممیز» را خواسته).",
              22 to "۲۲ فقط بخش صحیح و دهم را با تقریب ۱۰³ می‌دهد؛ وقتی در ۱۰^۶ ضرب می‌کنیم سه رقم ۲۲۸ به ۲٫۲۸ تبدیل می‌شود!",
              89 to "رقم دهم (۲) را از قلم انداختی! ۲٫۲۸۹... دارای صدم ۲۸ است نه ۸۹.",
            ),
          hints =
            listOf(
              "عدد ۱۲ را در ۱۰^۶ (= ۱٬۰۰۰٬۰۰۰) ضرب کن تا ریشه سومش در ۱۰۰ (= ∛(10^6)) ضرب شود!",
              "از نامساوی ۲۲۸³ < ۱۲٬۰۰۰٬۰۰۰ < ۲۲۹³ نتیجه می‌شود ۲۲۸ < ۱۰۰·∛۱۲ < ۲۲۹؛ حالا تقسیم بر ۱۰۰ کن!",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: برای یافتن تا رقم صدم، نامساوی ۲۲۸³ < ۱۲٬۰۰۰٬۰۰۰ < ۲۲۹³ را می‌نویسیم.",
              "گام ۲: از طرفین ریشه سوم می‌گیریم: ۲۲۸ < ∛(۱۲ × ۱۰^۶) < ۲۲۹ ⇒ ۲۲۸ < ۱۰۰ · ∛۱۲ < ۲۲۹.",
              "گام ۳: دو طرف را بر ۱۰۰ تقسیم می‌کنیم: ۲٫۲۸ < ∛۱۲ < ۲٫۲۹.",
              "گام ۴: بنابراین ∛۱۲ = ۲٫۲۸... است و دو رقم اول بعد از ممیز همان **۲۸** می‌شود.",
            ),
          misconceptionSummary =
            "اشتباه رایج: سردرگمی در اینکه برای دو رقم اعشار در ریشه سوم باید عدد زیر رادیکال را در چند ضرب کرد (۱۰^۶، نه ۱۰^۲ و نه ۱۰^۴!).",
          conceptTag = "روش ابراهیم و محصورسازی ریشه سوم",
          basePoints = 220,
        ),
        EscapePuzzle(
          id = "p4_8_cube_root_rationalize",
          title = "قفل نهایی: گویاکردن دروازه فرجه ۳",
          subtitle = "ساده‌سازی و گویاکردن مخرج کسرهای شامل ریشه سوم",
          difficultyTierLabel = "پیشرفته و ترکیبی",
          storyPrompt =
            "آخرین سازوکار معبد برای گشودن دروازه خروج، ساده‌سازی و گویاکردن مخرج دو کسر با ریشه سوم و جمع آن‌ها را می‌طلبد!",
          mathQuestion =
            "مقدار ساده‌شده‌ی عبارت زیر را حساب کنید:\nK = ( ۶ / ∛۹ ) + ( ۶ / ∛۷۲ )\nاگر حاصل برابر a · ∛۳ باشد، عددِ صحیحِ **a** (ضریب ∛۳) چند است؟",
          inputType = EscapePuzzleInputType.NUMERIC_INPUT,
          expectedNumericAnswer = 3,
          numericUnitLabel = "ضریب",
          numericMisconceptionHints =
            mapOf(
              2 to "۲ فقط ضریب کسر اول است (۶/∛۹ = ۲∛۳)؛ کسر دوم ۶/∛۷۲ با ساده کردن ∛۷۲ = ۲∛۹ به ۳/∛۹ = ∛۳ تبدیل می‌شود و مجموع آن‌ها ۳ می‌شود!",
              4 to "در تبدیل ∛۷۲ = ∛(۸×۹) = ۲∛۹ دقت کن؛ ریشه سومِ ۸ برابر ۲ است نه ۲/۲ یا ۱!",
              1 to "احتمالاً کسر دوم (۶/∛۷۲ = ∛۳) را تنها نوشته‌ای یا حاصل دو کسر را اشتباهاً تفریق کرده‌ای.",
              6 to "بدون گویا کردن مخرج نباید صورت‌ها را کنار هم گذاشت یا مستقیماً بر ۳ تقسیم نکرد!",
            ),
          hints =
            listOf(
              "ابتدا ∛۷۲ را تجزیه کن: ۷۲ = ۸ × ۹ است و ∛۸ = ۲، پس ∛۷۲ = ۲ · ∛۹!",
              "برای گویا کردن مخرجِ ∛۹ = ∛(۳²)، صورت و مخرج را در ∛۳ ضرب کن (نه ∛۹!) تا مخرج برابر ∛۲۷ = ۳ شود.",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: برای کسر اول صورت و مخرج را در ∛۳ ضرب می‌کنیم: ۶/∛۹ = (۶·∛۳) / ∛۲۷ = (۶·∛۳)/۳ = ۲∛۳.",
              "گام ۲: در کسر دوم داریم ∛۷۲ = ∛(۸ × ۹) = ۲∛۹؛ پس ۶/∛۷۲ = ۶ / (۲∛۹) = ۳/∛۹.",
              "گام ۳: با گویا کردن کسر دوم (ضرب در ∛۳/∛۳) داریم: (۳·∛۳)/∛۲۷ = ∛۳.",
              "گام ۴: جمع نهایی: K = ۲∛۳ + ∛۳ = ۳ · ∛۳؛ بنابراین ضریب a = ۳ است.",
            ),
          misconceptionSummary =
            "اشتباه رایج: ضرب کردنِ کسرِ با مخرج ∛۹ در ∛۹ به جای ∛۳، یا ناتوانی در شکستن ∛۷۲ به ۲∛۹.",
          conceptTag = "گویا کردن مخرج کسرهای فرجه سوم",
          basePoints = 245,
        ),
      ),
    objects =
      listOf(
        // بخش ۱: تالار توان‌های صحیح و منفی
        EscapeInteractiveObject(
          id = "ch4_obj_board_neg",
          zoneId = "ch4_zone_gate",
          title = "لوح توان منفی و برج",
          shortTag = "سرنخ توان",
          kind = EscapeObjectKind.CLUE_BOARD,
          isoX = 0.14f,
          isoY = 0.22f,
          elevation = 0.34f,
          inspectDescription = "فرمان کار با پایه‌های منفی در توان‌های زوج و فرد.",
          clueRewardId = "ch4_clue_neg_exp",
        ),
        EscapeInteractiveObject(
          id = "ch4_obj_core_order",
          zoneId = "ch4_zone_gate",
          title = "هسته ترتیب توان‌ها",
          shortTag = "قفل ۱ (ترتیب)",
          kind = EscapeObjectKind.POWER_CORE,
          isoX = 0.44f,
          isoY = 0.26f,
          elevation = 0.28f,
          inspectDescription = "چهار میله انرژی منفی و کسری باید به ترتیب صعودی چیده شوند.",
          puzzleId = "p4_1_negative_fraction_order",
          clueRewardId = "ch4_clue_power_tower",
        ),
        EscapeInteractiveObject(
          id = "ch4_obj_chest_pairs",
          zoneId = "ch4_zone_gate",
          title = "صندوقچه زوج‌های ۲^۲۰",
          shortTag = "قفل ۲ (زوج m,n)",
          kind = EscapeObjectKind.CIPHER_CHEST,
          isoX = 0.72f,
          isoY = 0.78f,
          elevation = 0.18f,
          inspectDescription = "قفل شمارشگر تعداد زوج‌های صحیح در معادله m^n = ۲^۲۰.",
          puzzleId = "p4_2_mn_pairs_2_20",
          requiredSolvedPuzzleIds = setOf("p4_1_negative_fraction_order"),
          lockedMessage = "تسمه انرژی بسته است! ابتدا قفل ۱ (هسته ترتیب توان‌ها) را حل کن.",
        ),
        EscapeInteractiveObject(
          id = "ch4_obj_tower_machine",
          zoneId = "ch4_zone_gate",
          title = "برج توان‌های پلکانی",
          shortTag = "قفل ۳ (برج توان)",
          kind = EscapeObjectKind.CODE_MACHINE,
          isoX = 0.48f,
          isoY = 0.66f,
          elevation = 0.22f,
          inspectDescription = "ماشین برج توان ۲^(۲^(۲^۲)) که دروازه رآکتور را می‌گشاید.",
          puzzleId = "p4_3_power_tower",
          requiredSolvedPuzzleIds = setOf("p4_2_mn_pairs_2_20"),
          lockedMessage = "برج توان خاموش است! ابتدا قفل ۲ (زوج‌های ۲^۲۰) را باز کن.",
          unlocksZoneId = "ch4_zone_reactor",
        ),
        EscapeInteractiveObject(
          id = "ch4_obj_door_reactor",
          zoneId = "ch4_zone_gate",
          title = "درِ رآکتور نماد علمی",
          shortTag = "در به بخش ۲",
          kind = EscapeObjectKind.ZONE_DOOR,
          isoX = 0.88f,
          isoY = 0.24f,
          elevation = 0.38f,
          inspectDescription = "دروازه زرهی به رآکتور نماد علمی و ریشه‌گیری.",
          requiredSolvedPuzzleIds = setOf("p4_3_power_tower"),
          lockedMessage = "رآکتور قفل است! ابتدا قفل ۳ (برج توان) را حل کن.",
          targetZoneId = "ch4_zone_reactor",
        ),
        // بخش ۲: رآکتور
        EscapeInteractiveObject(
          id = "ch4_obj_board_sci",
          zoneId = "ch4_zone_reactor",
          title = "تابلوی ضابطه نماد علمی",
          shortTag = "سرنخ نماد علمی",
          kind = EscapeObjectKind.CLUE_BOARD,
          isoX = 0.14f,
          isoY = 0.22f,
          elevation = 0.34f,
          inspectDescription = "شرط دقیق ضریب ۱ ≤ |a| < ۱۰ و دام‌های اعشاری.",
          clueRewardId = "ch4_clue_sci",
        ),
        EscapeInteractiveObject(
          id = "ch4_obj_sci_shelf",
          zoneId = "ch4_zone_reactor",
          title = "قفسه نمادهای علمی",
          shortTag = "قفل ۴ (نماد علمی)",
          kind = EscapeObjectKind.BOOKSHELF_LOCK,
          isoX = 0.46f,
          isoY = 0.26f,
          elevation = 0.36f,
          inspectDescription = "فیلتر تشخیص نمایش‌های معتبر و نامعتبر نماد علمی.",
          puzzleId = "p4_4_scientific_notation_filter",
          clueRewardId = "ch4_clue_abs_root",
        ),
        EscapeInteractiveObject(
          id = "ch4_obj_core_sign",
          zoneId = "ch4_zone_reactor",
          title = "رآکتور علامت √(x²)",
          shortTag = "قفل ۵ (قدرمطلق)",
          kind = EscapeObjectKind.POWER_CORE,
          isoX = 0.48f,
          isoY = 0.68f,
          elevation = 0.26f,
          inspectDescription = "تنظیم خروجی رادیکال در بازه ۳ < a < ۵.",
          puzzleId = "p4_5_variable_radical_sign",
          requiredSolvedPuzzleIds = setOf("p4_4_scientific_notation_filter"),
          lockedMessage = "رآکتور در حالت انتظار است! ابتدا قفل ۴ (فیلتر نماد علمی) را حل کن.",
        ),
        EscapeInteractiveObject(
          id = "ch4_obj_nested_desk",
          zoneId = "ch4_zone_reactor",
          title = "دستگاه رادیکال تودرتو",
          shortTag = "قفل ۶ (زنجیره‌ای)",
          kind = EscapeObjectKind.DESK_LEDGER,
          isoX = 0.72f,
          isoY = 0.80f,
          elevation = 0.20f,
          inspectDescription = "حل معادله سه‌پله‌ای √(۲√(۲√(۲x))) = ۴.",
          puzzleId = "p4_6_nested_radical_product",
          requiredSolvedPuzzleIds = setOf("p4_5_variable_radical_sign"),
          lockedMessage = "دستگاه قفل است! ابتدا قفل ۵ (رآکتور علامت √(x²)) را تنظیم کن.",
          unlocksZoneId = "ch4_zone_sanctum",
        ),
        EscapeInteractiveObject(
          id = "ch4_obj_door_sanctum",
          zoneId = "ch4_zone_reactor",
          title = "درِ محراب ریشه سوم",
          shortTag = "در به بخش ۳",
          kind = EscapeObjectKind.ZONE_DOOR,
          isoX = 0.88f,
          isoY = 0.24f,
          elevation = 0.38f,
          inspectDescription = "گذرگاه به محراب روش ابراهیم و دروازه نهایی معبد.",
          requiredSolvedPuzzleIds = setOf("p4_6_nested_radical_product"),
          lockedMessage = "محراب بسته است! ابتدا قفل ۶ (رادیکال زنجیره‌ای) را بگشا.",
          targetZoneId = "ch4_zone_sanctum",
        ),
        // بخش ۳: محراب ریشه سوم
        EscapeInteractiveObject(
          id = "ch4_obj_board_ebrahim",
          zoneId = "ch4_zone_sanctum",
          title = "سنگ‌نوشته ابراهیم",
          shortTag = "سرنخ ابراهیم",
          kind = EscapeObjectKind.CLUE_BOARD,
          isoX = 0.14f,
          isoY = 0.22f,
          elevation = 0.34f,
          inspectDescription = "راز یافتن رقم‌های اعشاری ریشه سوم با ضرب در ۱۰^۶.",
          clueRewardId = "ch4_clue_ebrahim",
        ),
        EscapeInteractiveObject(
          id = "ch4_obj_ebrahim_core",
          zoneId = "ch4_zone_sanctum",
          title = "هسته تقریب ∛۱۲",
          shortTag = "قفل ۷ (ابراهیم)",
          kind = EscapeObjectKind.POWER_CORE,
          isoX = 0.62f,
          isoY = 0.72f,
          elevation = 0.26f,
          inspectDescription = "محصورسازی مکعبی برای استخراج دو رقم اول بعد از ممیز ∛۱۲.",
          puzzleId = "p4_7_ebrahim_cube_digits",
          clueRewardId = "ch4_clue_cube_rat",
        ),
        EscapeInteractiveObject(
          id = "ch4_obj_exit_ch4",
          zoneId = "ch4_zone_sanctum",
          title = "دروازه فرجه ۳ خروج",
          shortTag = "قفل نهایی (خروج)",
          kind = EscapeObjectKind.EXIT_GATE,
          isoX = 0.88f,
          isoY = 0.24f,
          elevation = 0.40f,
          inspectDescription = "دروازه پایانی معبد با کسرهای نیازمند گویاکردن فرجه ۳.",
          puzzleId = "p4_8_cube_root_rationalize",
          requiredSolvedPuzzleIds = setOf("p4_7_ebrahim_cube_digits"),
          lockedMessage = "قفل دروازه فعال است! ابتدا قفل ۷ (روش ابراهیم برای ∛۱۲) را حل کن.",
          isFinalExit = true,
        ),
      ),
  )

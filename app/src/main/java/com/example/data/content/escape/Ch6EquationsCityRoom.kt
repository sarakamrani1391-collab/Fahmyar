package com.example.data.content.escape

import com.example.domain.model.CoordinateGraphSpec
import com.example.domain.model.CoordinateLineSpec
import com.example.domain.model.CoordinatePointSpec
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

internal val chapter6EquationsCityRoom: EscapeRoomDefinition =
  EscapeRoomDefinition(
    id = "room_ch6",
    chapterId = "math9_ch6",
    chapterNumber = 6,
    chapterTitle = "خط و معادله‌های خطی",
    roomTitle = "شهر معادلات (ایستگاه مختصات و خطوط)",
    tagline = "هم‌خطی، معمای فیبوناچی ۶۴=۶۵، سه فرم معادله خط، سطح |x|+|y| و دستگاه پارامتری",
    storyIntro =
      "شبکه ریل‌های قطارِ «شهر معادلات» به خاطر خطا در محاسبه شیب و تقاطع دستگاه‌ها قفل شده است! از ایستگاه مرکزی تا برج مراقبت تقاطع‌ها پیش برو و مسیر خروج را باز کن.",
    escapeVictoryStory =
      "ریل‌ها هم‌تراز شدند کارآگاه! با کشف کج‌شدگی شیب ۳/۸ در برابر ۲/۵ در پازل فیبوناچی، تشخیص محدودیت سه فرم معادله خط، محاسبه مساحت لوزی |x|+|y|=4، زمان دو برابر شدن شمع‌ها، یافتن تلاقی‌های طبیعی دستگاه و نقطه‌ی ثابتِ دسته خطوط سهیل، قطار شهر معادلات با ایمنی کامل از دروازه خارج شد.",
    estimatedMinutes = 22,
    difficultyLabel = "تحلیلی و دستگاهی",
    isPlayable = true,
    visualTheme = EscapeRoomVisualTheme.EQUATIONS_CITY,
    badgeTitle = "ناظر شبکه‌ی خطوط",
    badgeDescription = "تسلط بر شیب، معادله خط، نمودار قدرمطلقی و دستگاه معادلات خطی در فصل ۶",
    zones =
      listOf(
        EscapeZone(
          id = "ch6_zone_station",
          orderIndex = 1,
          title = "بخش ۱: ایستگاه شیب و نقاط هم‌خط",
          subtitle = "نقطه شروع · هم‌خطی، پارادوکس ۶۴=۶۵ و سه فرم خط",
          ambianceNote =
            "نقشه شهر روی صفحه مختصات نصب شده و پارادوکس معروف تخته شطرنج روی دیوار چشمک می‌زند.",
          floorThemeRole = "ENTRANCE",
          requiredSolvedPuzzleId = null,
          adjacentZoneIds = listOf("ch6_zone_junction"),
        ),
        EscapeZone(
          id = "ch6_zone_junction",
          orderIndex = 2,
          title = "بخش ۲: تقاطع منحنی‌های تکه‌ای و نرخ‌ها",
          subtitle = "بازگشایی‌شده با قفل ۳ · شکل |x|+|y|، شمع‌های خطی و وضعیت دستگاه",
          ambianceNote =
            "دو قطار شتاب‌گرفته و تایمر دو شمع در این تقاطع قرار دارند. برای رفتن به برج مراقبت باید وضعیت خطوط موازی را هم بشناسی.",
          floorThemeRole = "LIBRARY",
          requiredSolvedPuzzleId = "p6_3_three_line_forms",
          lockedReason = "ابتدا قفل ۳ (جدول محدودیت سه فرم معادله خط) در ایستگاه ۱ را تکمیل کن.",
          adjacentZoneIds = listOf("ch6_zone_station", "ch6_zone_tower"),
        ),
        EscapeZone(
          id = "ch6_zone_tower",
          orderIndex = 3,
          title = "بخش ۳: برج مراقبت دستگاه‌ها و دروازه خروج",
          subtitle = "بازگشایی‌شده با قفل ۶ · تلاقی در ℕ×ℕ و تله دسته خطوط سهیل",
          ambianceNote =
            "کنترلر نهایی برج با دستگاه‌های پارامتری کار می‌کند. با یافتن ریشه‌های طبیعی و نقطه ثابت دسته خطوط، شهر باز می‌شود.",
          floorThemeRole = "OBSERVATORY",
          requiredSolvedPuzzleId = "p6_6_parallel_system",
          lockedReason = "ابتدا قفل ۶ (تنظیم دستگاه بدون جواب / موازی) را در تقاطع حل کن.",
          adjacentZoneIds = listOf("ch6_zone_junction"),
        ),
      ),
    clues =
      listOf(
        EscapeClue(
          id = "ch6_clue_slope_collinear",
          title = "قاعده شیب در نقاط هم‌خط",
          badgeLabel = "سرنخ ۱",
          storyText =
            "برای آنکه سه نقطه A، B و C هم‌خط باشند، شیب AB باید با شیب BC برابر باشد (با بررسی حالتِ استثنای خط عمودی که هر سه x برابر باشند!).",
          mathTip =
            "در معادله کسریِ هم‌خطی (k−0)/(0+1) = (2−k)/(k−0) دقت کن k=0 مخرج را صفر می‌کند و جواب نیست؛ ضمناً ریشه منفی را دور نینداز!",
        ),
        EscapeClue(
          id = "ch6_clue_fib_paradox",
          title = "کارت افشای پارادوکس ۶۴ = ۶۵",
          badgeLabel = "سرنخ ۲",
          storyText =
            "چشمِ انسان اختلاف ۰٫۰۲۵ را در شیب نمی‌بیند، اما فرمول ریاضیِ شیب بلافاصله لو می‌دهد که قطعاتِ مستطیل ۵×۱۳ روی یک خط راست قرار نگرفته‌اند!",
          mathTip =
            "شیبِ مثلث ۳×۸ برابر ۳/۸ = ۰٫۳۷۵ و شیبِ بخش ذوزنقه با قاعده‌های ۳ و ۵ و ارتفاع ۵ برابر ۲/۵ = ۰٫۴۰۰ است؛ اختلافشان یک متوازی‌الاضلاعِ باریک با مساحت دقیقِ ۱ می‌سازد.",
        ),
        EscapeClue(
          id = "ch6_clue_line_forms",
          title = "آیین‌نامه محدودیت ۳ فرم معادله خط",
          badgeLabel = "سرنخ ۳",
          storyText =
            "چرا فرمِ عمومی ax + by + c = 0 از همه کامل‌تر است؟ چون هم خطوط افقی/عمودی و هم خطوطِ گذرنده از مبدأ را نمایش می‌دهد!",
          mathTip =
            "فرم y = mx + b نمی‌تواند خط عمودی x = c را بسازد؛ و فرم x/a + y/b = 1 نمی‌تواند خط‌های گذرنده از مبدأ (0,0) یا موازی محورها را بنویسد.",
        ),
        EscapeClue(
          id = "ch6_clue_abs_diamond",
          title = "الماس قدرمطلقی روی مختصات",
          badgeLabel = "سرنخ ۴",
          storyText =
            "معادله |x| + |y| = k در چهار ناحیه دستگاه مختصات چهار پاره خط متقارن رسم می‌کند که روی هم یک مربع/لوزی چرخیده می‌سازند.",
          mathTip =
            "قطرهای لوزی |x| + |y| = k روی محورهای مختصات از −k تا +k به طول ۲k کشیده شده‌اند؛ پس مساحت برابر (۲k × ۲k) / ۲ = ۲k² است!",
        ),
        EscapeClue(
          id = "ch6_clue_natural_int",
          title = "راز برخورد در اعداد طبیعی ℕ",
          badgeLabel = "سرنخ ۵",
          storyText =
            "وقتی در یک دستگاه پارامتری پس از حذفِ y به رابطه‌ای مثل (a − ۶)x = ۷ می‌رسی، اگر x طبیعی باشد پس (a − ۶) باید مقسوم‌علیه مثبت ۷ باشد!",
          mathTip =
            "برای مقادیر منفیِ (a − 6) خود x منفی شده و دیگر در مجموعه ℕ قرار نمی‌گیرد.",
        ),
        EscapeClue(
          id = "ch6_clue_family",
          title = "ترفند یافتن نقطه ثابتِ دسته خطوط",
          badgeLabel = "سرنخ ۶",
          storyText =
            "اگر خطی شامل پارامتر k باشد، کافی است جملات را بر حسب k دسته‌بندی کنی: k·A(x,y) + B(x,y) = 0؛ نقطه‌ای که هم A=0 و هم B=0 را صفر کند، نقطه عبور دائمی است!",
          mathTip =
            "وقتی هر دو خط A=0 و B=0 هم‌زمان صفر شوند، به ازای **هر** عدد حقیقی k تساوی k(0) + 0 = 0 برقرار است.",
        ),
      ),
    puzzles =
      listOf(
        EscapePuzzle(
          id = "p6_1_collinear_points",
          title = "قفل ۱: ریل هم‌خط سه ایستگاه",
          subtitle = "یافتن تمام مقادیر k برای هم‌خطی سه نقطه",
          difficultyTierLabel = "متوسط",
          storyPrompt =
            "برای اینکه قطار بدون تغییر مسیر از سه ایستگاه A(−1, 0)، B(0, k) و C(k, 2) عبور کند، این سه نقطه باید روی یک خط راست باشند.",
          mathQuestion =
            "سه نقطه‌ی A(−1, 0)، B(0, k) و C(k, 2) روی یک خط راست قرار دارند.\nتمام مقادیرِ ممکن برای عددِ حقیقیِ **k** کدام‌اند؟",
          inputType = EscapePuzzleInputType.MULTI_SELECT,
          options =
            listOf(
              EscapePuzzleOption("col_1", "k = ۱"),
              EscapePuzzleOption("col_neg2", "k = −۲"),
              EscapePuzzleOption(
                "col_0",
                "k = ۰",
                wrongFeedback = "تست کن: اگر k = ۰ باشد نقاط A(−1, 0) و B(0, 0) روی محور x و نقطه C(0, 2) بیرون محور x است؛ پس اصلاً هم‌خط نیستند!",
              ),
              EscapePuzzleOption(
                "col_2",
                "k = ۲",
                wrongFeedback = "برای k = 2، شیب AB برابر ۲/۱ = ۲ است، در حالی که بین B(0, 2) و C(2, 2) شیب برابر ۰ می‌شود!",
              ),
            ),
          correctOptionIds = setOf("col_1", "col_neg2"),
          hints =
            listOf(
              "شیبِ پاره‌خط AB را برابر شیبِ پاره‌خط BC قرار بده: (k − 0)/(0 − (-1)) = (2 − k)/(k − 0).",
              "از معادله k = (2 − k)/k به معادله درجه‌دوم k² + k − 2 = 0 (یعنی (k−1)(k+2) = 0) می‌رسی!",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: برای k = 0 نقاط (−1,0)، (0,0) و (0,2) هم‌خط نیستند (xها برابر نیستند)؛ پس k ≠ 0.",
              "گام ۲: تساوی شیب AB و BC: k / 1 = (2 − k) / k ⇒ k² = 2 − k ⇒ k² + k − 2 = 0.",
              "گام ۳: تجزیه (k − 1)(k + 2) = 0 دو ریشه‌ی k = 1 و k = −2 را می‌دهد.",
              "گام ۴: بررسی: برای k=1 نقاط (-1,0),(0,1),(1,2) روی خط y=x+1 و برای k=-2 نقاط (-1,0),(0,-2),(-2,2) روی خط y=-2x-2 هم‌خطند.",
            ),
          misconceptionSummary =
            "اشتباه رایج: نادیده گرفتن ریشه‌ی منفی k = −۲ هنگام حل معادله، یا چک نکردن k = 0.",
          conceptTag = "شرط هم‌خطی و برابری شیب‌ها",
          basePoints = 165,
        ),
        EscapePuzzle(
          id = "p6_2_fibonacci_64_65",
          title = "قفل ۲: افشای راز شطرنج ۶۴ = ۶۵",
          subtitle = "تحلیل شیب خطوط در پارادوکس فیبوناچی مساحت",
          difficultyTierLabel = "متوسط",
          storyPrompt =
            "معمار ایستگاه یک مربع ۸×۸ (مساحت ۶۴) را به ۴ تکه بریده و در قابی به ابعاد ۵×۱۳ (مساحت ۶۵!) چیده است. این ۱ واحدِ اضافه از کجا پیدا شده؟",
          mathQuestion =
            "یک مربع ۸×۸ به دو مثلث قائم‌الزاویه با ضلع‌های قائمه ۳ و ۸، و دو ذوزنقه قائم با ارتفاع ۵ و قاعده‌های ۳ و ۵ بریده شده و به صورت مستطیل ۵×۱۳ چیده می‌شود (شکل مقابل).\nدلیلِ ریاضیِ اختلافِ ۶۴ و ۶۵ چیست؟",
          inputType = EscapePuzzleInputType.SINGLE_CHOICE,
          options =
            listOf(
              EscapePuzzleOption("fib_ok", "شیب وتر مثلث (۳/۸ = ۰٫۳۷۵) با شیب ساق مایل ذوزنقه (۲/۵ = ۰٫۴۰) برابر نیست و وسط مستطیل شکافی به مساحت ۱ می‌ماند"),
              EscapePuzzleOption(
                "fib_bad1",
                "مساحت کل دو مثلث و دو ذوزنقه واقعاً ۶۵ است و فرمول مساحت مربع برای برش مورب تغییر می‌کند",
                wrongFeedback = "هرگز مساحت کل قطعات با بریدن عوض نمی‌شود! جمع قطعات ۲×(۳×۸/۲) + ۲×((۳+۵)×۵/۲) = ۲۴ + ۴۰ = ۶۴ است.",
              ),
              EscapePuzzleOption(
                "fib_bad2",
                "قطعات روی هم هم‌پوشانی (تداخل) به مساحت ۱ دارند و مساحتشان از ۶۴ کمتر نشان داده می‌شود",
                wrongFeedback = "اگر هم‌پوشانی داشتند مساحتِ قابِ بیرونی باید ۶۳ می‌شد نه ۶۵! چون قاب ۶۵ است، یک شکافِ خالی با مساحت ۱ بینشان وجود دارد.",
              ),
              EscapePuzzleOption(
                "fib_bad3",
                "اضلاع ۵ و ۱۳ بر هم عمود نیستند و شکل بیرونی یک متوازی‌الاضلاع است نه مستطیل",
                wrongFeedback = "قاب بیرونی دقیقاً مستطیل ۵×۱۳ با زاویه‌های ۹۰° است؛ خطا روی قطر درونی اتفاق می‌افتد جایی که شیب‌ها هم‌خوانی ندارند.",
              ),
            ),
          correctOptionIds = setOf("fib_ok"),
          hints =
            listOf(
              "از گوشه پایین‌چپ مستطیلِ ۵×۱۳ (در مختصات (0,0) تا (13,5)) شیب هر تکه روی قطر را حساب کن: از (0,0) به (8,3) و از (8,3) به (13,5).",
              "آیا کسر ۳/۸ با کسر ۲/۵ برابر است؟ چون ۳×۵ = ۱۵ ≠ ۱۶ = ۲×۸، دو خط روی هم منطبق نمی‌شوند!",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: مساحت واقعی ۴ تکه برابر ۶۴ واحد مربع است.",
              "گام ۲: شیب وتر مثلث در امتداد افق: m₁ = ۳/۸ = ۰٫۳۷۵؛ و شیب ضلع مورب ذوزنقه: m₂ = (۵ − ۳)/۵ = ۲/۵ = ۰٫۴۰۰.",
              "گام ۳: چون m₁ ≠ m₂ است، لبه‌های دو طرف قطر یک خط راست نمی‌سازند، بلکه یک متوازی‌الاضلاعِ باریکِ توخالی در امتداد قطر می‌سازند.",
              "گام ۴: مساحتِ آن حفره خالی دقیقاً برابر ۶۵ − ۶۴ = ۱ واحد است!",
            ),
          misconceptionSummary =
            "اشتباه رایج: اعتماد کردن به هم‌راستاییِ ظاهری در شکل بدون بررسی عددیِ تساوی شیب‌ها (m₁ = m₂).",
          conceptTag = "شیب خط و تشخیص هم‌خط نبودن ظاهری",
          basePoints = 160,
          diagram =
            MathVisualDiagram(
              id = "ch6_diag_fib",
              type = MathDiagramType.COORDINATE_LINE_GRAPH,
              title = "مقایسه دو شیب نزدیک m₁ = ۳/۸ و m₂ = ۲/۵",
              caption = "مسیر (0,0)←(8,3)←(13,5) خط راست نیست و کمی خمیده است.",
              coordinateSpec =
                CoordinateGraphSpec(
                  xMin = 0,
                  xMax = 14,
                  yMin = 0,
                  yMax = 6,
                  lines =
                    listOf(
                      CoordinateLineSpec("شیب 5/13 ≈ 0.385", slope = 5.0 / 13.0, yIntercept = 0.0),
                      CoordinateLineSpec("شیب مثلث 3/8 = 0.375", slope = 0.375, yIntercept = 0.0),
                    ),
                  points =
                    listOf(
                      CoordinatePointSpec(0.0, 0.0, "(0,0)"),
                      CoordinatePointSpec(8.0, 3.0, "(8,3)"),
                      CoordinatePointSpec(13.0, 5.0, "(13,5)"),
                    ),
                ),
            ),
        ),
        EscapePuzzle(
          id = "p6_3_three_line_forms",
          title = "قفل ۳: جدول محدودیت فرم‌های معادله خط",
          subtitle = "شناخت خطوطی که هر فرم معادله خط از نمایش آن ناتوان است",
          difficultyTierLabel = "سخت",
          storyPrompt =
            "در دستگاه صدور بلیت، سه قالب معادله خط نصب شده: شیب‌-عرض (y=mx+b)، دومقطع (x/a + y/b = 1) و فرم استاندارد عمومی (Ax + By + C = 0). برای بازکردن درِ تقاطع، محدودیت دقیق هر فرم را تعیین کن!",
          mathQuestion =
            "در جدول زیر مشخص کن هر معادله خط خاص با کدام فرم(ها) قابل نوشتن **نیست**:",
          inputType = EscapePuzzleInputType.MULTI_BLANK,
          blankSlots =
            listOf(
              EscapeBlankSlot(
                id = "lf_1",
                prompt = "خط عمودی x = ۴ را با کدام فرم نمی‌توان نوشت؟",
                choices =
                  listOf(
                    EscapePuzzleOption("lf1_ok", "فقط در فرم‌های y = mx + b و x/a + y/b = 1 ناممکن است"),
                    EscapePuzzleOption(
                      "lf1_bad1",
                      "در هیچ یک از سه فرم (حتی Ax+By+C=0) قابل نوشتن نیست",
                      wrongFeedback = "چرا! در فرم عمومی با B=0 داریم ۱·x + ۰·y − ۴ = ۰ که دقیقاً خط عمودی x=4 را می‌سازد.",
                    ),
                    EscapePuzzleOption(
                      "lf1_bad2",
                      "فقط در فرم y = mx + b ناممکن است ولی با x/a + y/b = 1 نوشته می‌شود",
                      wrongFeedback = "در فرم x/a + y/b = 1 چون خط عمودی عرض از مبدأ b ندارد و ضریب y صفر نیست، قابل نوشتن نیست!",
                    ),
                  ),
                correctChoiceId = "lf1_ok",
              ),
              EscapeBlankSlot(
                id = "lf_2",
                prompt = "خط گذرنده از مبدأ y = ۳x (با مبدأ (۰,۰)) در کدام فرم نمی‌گنجد؟",
                choices =
                  listOf(
                    EscapePuzzleOption("lf2_ok", "در فرم x/a + y/b = 1 قابل نوشتن نیست"),
                    EscapePuzzleOption(
                      "lf2_bad1",
                      "در فرم y = mx + b قابل نوشتن نیست",
                      wrongFeedback = "با قرار دادن m = 3 و b = 0 به راحتی به صورت y = 3x + 0 نوشته می‌شود!",
                    ),
                    EscapePuzzleOption(
                      "lf2_bad2",
                      "با قرار دادن a = 0 و b = 0 در x/a + y/b = 1 نوشته می‌شود",
                      wrongFeedback = "تقسیم بر صفر (x/0 + y/0) تعریف‌نشده و غیرمجاز است!",
                    ),
                  ),
                correctChoiceId = "lf2_ok",
              ),
              EscapeBlankSlot(
                id = "lf_3",
                prompt = "در خط ۲x − ۷y + ۴ = ۰ کدام ربع دستگاه مختصات هیچ نقطه‌ای از خط ندارد؟",
                choices =
                  listOf(
                    EscapePuzzleOption("lf3_ok", "ربع چهارم (x > 0, y < 0)"),
                    EscapePuzzleOption(
                      "lf3_bad1",
                      "ربع اول (x > 0, y > 0)",
                      wrongFeedback = "به ازای x=5 داریم ۷y = ۱۴ ⇒ y = ۲ > 0 که دقیقاً در ربع اول است!",
                    ),
                    EscapePuzzleOption(
                      "lf3_bad2",
                      "ربع دوم (x < 0, y > 0)",
                      wrongFeedback = "تقاطع با محور عرض‌ها (۰, ۴/۷) و با محور طول‌ها (−۲, ۰) است؛ پس خط بین (−۲,۰) و (۰,۴/۷) دقیقاً از ربع دوم می‌گذرد!",
                    ),
                  ),
                correctChoiceId = "lf3_ok",
              ),
            ),
          hints =
            listOf(
              "فرم x/a + y/b = 1 هم عرض از مبدأ (b≠0) و هم طول از مبدأ (a≠0) می‌خواهد؛ پس هم خط افقی/عمودی و هم خط گذرنده از مبدأ را جا می‌گذارد!",
              "برای ۲x − ۷y + ۴ = ۰ تقاطع با محورها (−۲, ۰) و (۰, +۴/۷) را روی محور مختصات مجسم کن تا ببینی خط از کدام ناحیه عبور نمی‌کند.",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: خط x = ۴ شیب تعریف‌نشده دارد و عرض از مبدأ b ندارد، پس نه در y=mx+b و نه در x/a+y/b=1 نمی‌گنجد (ولی 1x+0y-4=0 در فرم عمومی معتبر است).",
              "گام ۲: خط y = ۳x از (۰,۰) می‌گذرد پس a=0 و b=0 است که مخرج را صفر می‌کند و در فرم دومقطع نمی‌آید.",
              "گام ۳: نقاط برخورد ۲x − ۷y + ۴ = ۰ با محورها (−۲, ۰) روی محور x منفی و (۰, ۴/۷) روی محور y مثبت است؛ پس خط از ربع‌های اول، دوم و سوم می‌گذرد و از **ربع چهارم** اصلاً رد نمی‌شود.",
            ),
          misconceptionSummary =
            "اشتباه رایج: تصور عمومی بودنِ فرم‌های y=mx+b و x/a+y/b=1 برای کل خطوط صفحه و بی‌توجهی به خطوط عمودی یا گذرنده از مبدأ.",
          conceptTag = "سه فرم معادله خط و موقعیت در ربع‌های مختصات",
          basePoints = 195,
        ),
        EscapePuzzle(
          id = "p6_4_piecewise_abs_area",
          title = "قفل ۴: مساحت منطقه قدرمطلقی ریل",
          subtitle = "رسم نمودار |x| + |y| = ۴ و محاسبه مساحت محصور",
          difficultyTierLabel = "سخت",
          storyPrompt =
            "سنسور تقاطع محدوده‌ی امن دور ایستگاه را با رابطه قدرمطلقیِ `|x| + |y| ≤ ۴` تعریف کرده است. مساحت این محدوده چند واحد مربع است؟",
          mathQuestion =
            "مجموعه نقاط صفحه با مختصات (x, y) که در رابطه **|x| + |y| = ۴** صدق می‌کنند، یک چهارضلعی بسته می‌سازند.\n**مساحت** ناحیه محصور درون این چهارضلعی چند واحد مربع است؟",
          inputType = EscapePuzzleInputType.NUMERIC_INPUT,
          expectedNumericAnswer = 32,
          numericUnitLabel = "واحد مربع",
          numericMisconceptionHints =
            mapOf(
              16 to "عدد ۱۶ مساحت این چهارضلعی نیست؛ هر ربع یک مثلث قائم‌الزاویه به مساحت (۴ × ۴)/۲ = ۸ می‌سازد و مجموع چهار ربع برابر ۴ × ۸ = ۳۲ است.",
              64 to "۶۴ = ۸² مساحت مربع محاطیِ بزرگ‌ترِ با ضلع ۸ است (که تمام لوزی را احاطه کرده)؛ مساحتِ خودِ لوزی نصفِ آن یعنی ۳۲ است!",
              8 to "۸ فقط مساحت **یک** ربع از این شکل (در ربع اول: مثلث قائم‌الزاویه ۴×۴/۲) است؛ کل شکل ۴ ربعِ متقارن دارد (۴ × ۸ = ۳۲)!",
            ),
          hints =
            listOf(
              "نقاط برخورد نمودار با محورهای مختصات را پیدا کن: وقتی x = 0 پس y = ±4؛ و وقتی y = 0 پس x = ±4.",
              "چهار ربع را به هم وصل کن: یک لوزی (در واقع مربع چرخیده!) به وجود می‌آید که طول **هر دو قطرش** از −۴ تا +۴ برابر ۸ واحد است! مساحت لوزی = (قطر بزرگ × قطر کوچک) / ۲.",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: در ربع اول x+y=4 ← از (4,0) به (0,4)؛ در ربع دوم -x+y=4 ← از (0,4) به (-4,0)؛ در ربع سوم -x-y=4 و در ربع چهارم x-y=4.",
              "گام ۲: رئوس چهارضلعی برابر (4,0)، (0,4)، (-4,0) و (0,-4) هستند که یک مربعِ چرخیده با قطرهای عمود بر هم به طول ۸ تشکیل می‌دهند.",
              "گام ۳: مساحت لوزی = (۸ × ۸) / ۲ = ۳۲ واحد مربع (یا ۴ مثلثِ ربعِ به مساحتِ ۴×۴/۲ = ۸ که ۴×۸ = ۳۲).",
            ),
          misconceptionSummary =
            "اشتباه رایج: اشتباه گرفتنِ نصف قطر (۴) به جای طولِ ضلع (۴√۲) و به‌دست‌آوردنِ ۱۶، یا گرفتن فقط یک ربع (۸).",
          conceptTag = "نمودار خطی شامل قدرمطلق و مساحت",
          basePoints = 190,
          diagram =
            MathVisualDiagram(
              id = "ch6_diag_diamond",
              type = MathDiagramType.COORDINATE_LINE_GRAPH,
              title = "چهار راس محدوده |x| + |y| = 4 روی محورها",
              coordinateSpec =
                CoordinateGraphSpec(
                  xMin = -5,
                  xMax = 5,
                  yMin = -5,
                  yMax = 5,
                  lines =
                    listOf(
                      CoordinateLineSpec("x + y = 4 (ربع اول)", slope = -1.0, yIntercept = 4.0),
                      CoordinateLineSpec("x − y = 4 (ربع چهارم)", slope = 1.0, yIntercept = -4.0),
                    ),
                  points =
                    listOf(
                      CoordinatePointSpec(4.0, 0.0, "(4,0)"),
                      CoordinatePointSpec(0.0, 4.0, "(0,4)"),
                      CoordinatePointSpec(-4.0, 0.0, "(-4,0)"),
                      CoordinatePointSpec(0.0, -4.0, "(0,-4)"),
                    ),
                ),
            ),
        ),
        EscapePuzzle(
          id = "p6_5_candle_rates",
          title = "قفل ۵: معادله خط سوختن دو شمع",
          subtitle = "مدل‌سازی خطی با نرخ‌های متفاوت کاهش ارتفاع",
          difficultyTierLabel = "سخت",
          storyPrompt =
            "دو شمع با **طولِ اولیه یکسان** هم‌زمان روشن شده‌اند. شمعِ اول در ۴ ساعت و شمعِ دوم در ۵ ساعت به‌طور کامل می‌سوزد. پس از چند دقیقه ارتفاع باقی‌مانده شمعِ دوم دقیقاً **دو برابر** شمعِ اول است؟",
          mathQuestion =
            "دو شمعِ هم‌قد هم‌زمان روشن می‌شوند؛ اولی در ۴ ساعت (۲۴۰ دقیقه) و دومی در ۵ ساعت (۳۰۰ دقیقه) کامل تمام می‌شود.\nپس از چند **دقیقه** از زمان روشن کردن، طول باقی‌مانده‌ی شمعِ دوم دقیقاً **۲ برابر** طول باقی‌مانده شمعِ اول خواهد شد؟",
          inputType = EscapePuzzleInputType.NUMERIC_INPUT,
          expectedNumericAnswer = 200,
          numericUnitLabel = "دقیقه",
          numericMisconceptionHints =
            mapOf(
              180 to "۱۸۰ دقیقه یعنی ۳ ساعت! پس از ۳ ساعت شمع اول ۱/۴ و شمع دوم ۲/۵ از طولش مانده که نسبتشان ۲/۵ ÷ ۱/۴ = ۸/۵ = ۱٫۶ است نه ۲!",
              160 to "شاید نسبت‌ها را برعکس گرفتی؛ فرمول صحیح برای زمان t بر حسب ساعت این است: (1 − t/5) = 2(1 − t/4).",
              240 to "پس از ۲۴۰ دقیقه (۴ ساعت) شمع اول کاملاً صفر می‌شود و اصلاً نصف شمع دوم نیست!",
            ),
          hints =
            listOf(
              "طول اولیه هر دو شمع را L (یا ۱ واحد) فرض کن! پس از t ساعت، کسرِ باقیمانده از شمع اول (1 − t/4) و از شمع دوم (1 − t/5) است.",
              "معادله ۱ − t/۵ = ۲(۱ − t/۴) را برحسب t حل کن تا زمان بر حسب ساعت به دست آید (t = 10/3 ساعت) و سپس به دقیقه تبدیل کن!",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: نرخ مصرف ساعتی شمع اول ۱/۴ و شمع دوم ۱/۵ است؛ پس در ساعت t ارتفاعشان H₁(t) = L(1 − t/4) و H₂(t) = L(1 − t/5) است.",
              "گام ۲: قرار می‌دهیم H₂ = ۲·H₁ ⇒ ۱ − t/۵ = ۲(۱ − t/۴) = ۲ − t/۲.",
              "گام ۳: جابه‌جایی: t/۲ − t/۵ = ۲ − ۱ ⇒ ۳t/۱۰ = ۱ ⇒ t = ۱۰/۳ ساعت.",
              "گام ۴: تبدیل به دقیقه: (۱۰/۳) × ۶۰ = ۲۰۰ دقیقه (۳ ساعت و ۲۰ دقیقه). کنترل: در t=10/3 داریم H₁ = 1−5/6 = 1/6 و H₂ = 1−2/3 = 1/3 = 2×(1/6).",
            ),
          misconceptionSummary =
            "اشتباه رایج: برابر قرار دادنِ مقدار سوخته‌شده به جای مقدار **باقی‌مانده**، یا گزارش پاسخ بر حسب ساعت (۳) به جای دقیقه (۲۰۰).",
          conceptTag = "مدل‌سازی خطی نرخ ثابت",
          basePoints = 205,
        ),
        EscapePuzzle(
          id = "p6_6_parallel_system",
          title = "قفل ۶: وضعیت ریل‌های موازی دستگاه",
          subtitle = "تشخیص بدون‌جوابی، تک‌جوابی و هم‌پوشانی در دستگاه پارامتری",
          difficultyTierLabel = "متوسط",
          storyPrompt =
            "تقاطع بعدی تنها زمانی بدون برخورد (موازی و بدون جواب) باز می‌ماند که ضرایب x و y در هر دو معادله هم‌نسبت باشند اما عرضِ ثابت متفاوت باشد!",
          mathQuestion =
            "برای کدام مقدار عددِ حقیقیِ **k**، دستگاه دو معادله خطیِ زیر **هیچ جوابی ندارد** (دو خط موازی و غیرمنطبق می‌شوند)؟\n{ 3x − 2y = k\n{ kx + 3y = 1395",
          inputType = EscapePuzzleInputType.SINGLE_CHOICE,
          options =
            listOf(
              EscapePuzzleOption("sys_ok", "k = −۹/۲ (منفی ۴٫۵)"),
              EscapePuzzleOption(
                "sys_bad1",
                "k = +۹/۲",
                wrongFeedback = "برای k = +9/2 نسبت xها (3 / 4.5 = +2/3) ولی نسبت yها (-2 / 3) قرینه است! شیب یکی ۳/۲ و دیگری -۳/۲ می‌شود پس متقاطعند.",
              ),
              EscapePuzzleOption(
                "sys_bad2",
                "k = −۲",
                wrongFeedback = "برای k = −2 نسبت ضرایب x می‌شود -3/2 که با -2/3 برابر نیست و خطوط در یک نقطه تقاطع دارند!",
              ),
              EscapePuzzleOption(
                "sys_bad3",
                "هیچ مقدار k خطوط را موازی نمی‌کند",
                wrongFeedback = "وقتی ضرایب متناسب شوند یعنی 3/k = -2/3، دقیقاً یک مقدار k = -9/2 پیدا می‌شود که شیب هر دو خط را یکسان (3/2) و عدد ثابت را متفاوت می‌کند!",
              ),
            ),
          correctOptionIds = setOf("sys_ok"),
          hints =
            listOf(
              "شرط موازی بودن دو خط a₁x + b₁y = c₁ و a₂x + b₂y = c₂ آن است که a₁/a₂ = b₁/b₂ ≠ c₁/c₂ باشد.",
              "نسبت ۳/k = −۲/۳ را طرفین‌وسطین کن و چک کن آیا برای k به دست آمده نسبت c₁/c₂ برابر −۲/۳ می‌شود یا متفاوت است!",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: برای موازی بودن دو خط، شیبشان (یا نسبت ضرایب x و y) باید برابر باشد: ۳/k = −۲/۳ ⇒ −۲k = ۹ ⇒ k = −۹/۲.",
              "گام ۲: بررسی عدم انطباق: نسبت ثوابت برابر (−۹/۲) / ۱۳۹۵ = −۱/۳۱۰ است که با نسبتِ مشترک −۲/۳ کاملاً متفاوت است.",
              "گام ۳: پس برای k = −۹/۲ خطوط کاملاً موازی و مجزا بوده و دستگاه بی‌جواب است.",
            ),
          misconceptionSummary =
            "اشتباه رایج: فراموش کردن علامت منفی ضریب −2y هنگام نوشتن نسبت ضرایب یا گرفتن شیب اشتباه.",
          conceptTag = "شرایط دستگاه خطی بدون جواب (خطوط موازی)",
          basePoints = 180,
        ),
        EscapePuzzle(
          id = "p6_7_natural_intersection",
          title = "قفل ۷: مختصات طبیعیِ محل تلاقی",
          subtitle = "حل دستگاه پارامتری با شرط مقسوم‌علیه بودن در ℕ",
          difficultyTierLabel = "پیشرفته و ترکیبی",
          storyPrompt =
            "کنترلر اول برج تنها زمانی پاسخ را می‌پذیرد که محل تقاطع دو خط یک نقطه با مختصات **اعداد طبیعی (x, y ∈ ℕ = {1, 2, 3, ...})** باشد!",
          mathQuestion =
            "دستگاه دو خط زیر داده شده است:\n{ y = ۳x + ۲\n{ y = (a/۲)x − ۳/۲\nاگر پارامتر **a یک عدد صحیح** باشد و محل برخورد این دو خط در ربع اول با **x و y هر دو طبیعی (∈ ℕ)** قرار گیرد، **مجموع همه‌ی مقادیر ممکنِ a** کدام است؟",
          inputType = EscapePuzzleInputType.NUMERIC_INPUT,
          expectedNumericAnswer = 20,
          numericUnitLabel = "واحد",
          numericMisconceptionHints =
            mapOf(
              14 to "شما مقسوم‌علیه‌های منفی (−۱ و −۷) را با a=5 و a=-1 حساب کردی؛ در حالی که برای آن مقادیر، x منفی می‌شود و طبیعی نیست! مقادیر معتبر a=7 و a=13 با مجموع ۲۰ هستند.",
              8 to "مقدار ۸ حاصلِ x=1 + x=7 است، ولی سؤال **مجموعِ مقادیر پارامترِ a** را خواسته نه مجموع مقادیر x!",
              13 to "فقط حالت x = ۱ (که a = ۱۳ می‌دهد) را شمردی! حالتِ x = ۷ (که a − ۶ = ۱ ⇒ a = ۷ و y = ۲۳ ∈ ℕ می‌دهد) را از قلم انداختی!",
              7 to "فقط حالت x = ۷ (که a = ۷ می‌دهد) را نوشتی؛ حالت x = ۱ (که a = ۱۳ می‌دهد) نیز x=1, y=5 ∈ ℕ است!",
            ),
          hints =
            listOf(
              "دو y را مساوی بگذار و کل معادله را در ۲ ضرب کن تا مخرج‌ها حذف شوند: ۶x + ۴ = ax − ۳ ⇒ (a − ۶)x = ۷!",
              "چون x ∈ ℕ و a − ۶ عدد صحیح است، پس x باید مقسوم‌علیه مثبت ۷ باشد: یعنی x ∈ {1, 7}! برای هر کدام مقدار y = 3x + 2 هم خودبه‌خود طبیعی است؛ حالا a را در هر دو حالت بیاب.",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: ۳x + ۲ = (a/۲)x − ۳/۲ ⇒ با ضرب در ۲: ۶x + ۴ = ax − ۳ ⇒ (a − ۶)x = ۷.",
              "گام ۲: چون x و a صحیح و x > ۰ است، هم x و هم (a − ۶) باید مقسوم‌علیه مثبت ۷ یعنی {۱, ۷} باشند.",
              "گام ۳: اگر x = ۱ ⇒ a − ۶ = ۷ ⇒ a = ۱۳ (در این حالت y = ۳(۱)+۲ = ۵ ∈ ℕ، معتبر).",
              "گام ۴: اگر x = ۷ ⇒ a − ۶ = ۱ ⇒ a = ۷ (در این حالت y = ۳(۷)+۲ = ۲۳ ∈ ℕ، معتبر).",
              "گام ۵: مجموع همه‌ی مقادیرِ مجازِ a برابر ۷ + ۱۳ = ۲۰.",
            ),
          misconceptionSummary =
            "اشتباه رایج: اشتباه گرفتن مجموع مقادیرِ x (یعنی ۸) با مجموع مقادیر پارامترِ a (یعنی ۲۰) یا جا انداختن یکی از دو مقسوم‌علیه ۷.",
          conceptTag = "تقاطع طبیعی دستگاه پارامتری و شمارش مقسوم‌علیه‌ها",
          basePoints = 225,
        ),
        EscapePuzzle(
          id = "p6_8_soheil_line_family",
          title = "قفل نهایی: نقطه ثابت دسته خطوط دروازه",
          subtitle = "یافتن نقطه هم‌رسی همه‌ی خطوط یک دسته پارامتری (تله سهیل)",
          difficultyTierLabel = "پیشرفته و ترکیبی",
          storyPrompt =
            "دروازه خروج شهر معادلات تنها زمانی باز می‌شود که ایستگاهِ مرکزی و ثابتِ دسته خطوطِ `(2k + 1)x + (k − 3)y − (k + 11) = 0` را پیدا کنی؛ نقطه‌ای که همه خطوط این خانواده، مستقل از مقدار k، از آن می‌گذرند!",
          mathQuestion =
            "تمام خطوط متعلق به خانواده‌ی زیر (به ازای هر عدد حقیقی k):\n(۲k + ۱)x + (k − ۳)y − (k + ۱۱) = ۰\nاز یک نقطه ثابتِ مشترکِ **(x₀ , y₀)** می‌گذرند.\nمقدار عددیِ **x₀ − y₀** کدام است؟",
          inputType = EscapePuzzleInputType.NUMERIC_INPUT,
          expectedNumericAnswer = 5,
          numericUnitLabel = "واحد",
          numericMisconceptionHints =
            mapOf(
              -1 to "عدد −۱ حاصلِ جمعِ x₀ + y₀ = ۲ + (−۳) = −۱ است! دقت کن سؤال **تفاضلِ x₀ − y₀** یعنی ۲ − (−۳) = +۵ را خواسته است.",
              1 to "به علامتِ تفریقِ منفی دقت کن: برای نقطه (2, -3) مقدار x₀ − y₀ برابر 2 − (−3) = 2 + 3 = 5 است نه −۱ یا ۱!",
              -5 to "احتمالاً x₀ و y₀ را قرینه یا جا‌به‌جا کم کردی (y₀ − x₀ = −3 − 2 = −5).",
            ),
          hints =
            listOf(
              "دو راه داری! راه ۱: معادله را بر حسب پارامتر k فاکتورگیری کن: k(2x + y − 1) + (x − 3y − 11) = 0 و هر دو پرانتز را هم‌زمان صفر بگذار.",
              "راه ۲ (سریع!): دو مقدار ساده مثل k = 0 (خط x − 3y = 11) و k = 3 (خط 7x = 14 ⇒ x = 2!) قرار بده و دستگاه ساده‌شان را حل کن!",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: معادله را بر حسب k دسته‌بندی می‌کنیم: k(2x + y − 1) + (x − 3y − 11) = 0.",
              "گام ۲: برای آنکه تساوی به ازای هر k برقرار باشد، باید دستگاه { 2x + y = 1 , x − 3y = 11 } برقرار شود (همان‌طور که k=3 مستقیم می‌داد 7x−0y−14=0 ⇒ x₀ = 2).",
              "گام ۳: از x₀ = 2 در معادله اول داریم 2(2) + y₀ = 1 ⇒ y₀ = −3 (بررسی در دومی: 2 − 3(−3) = 11 صحیح!).",
              "گام ۴: نقطه مشترک (۲, −۳) است؛ پس x₀ − y₀ = ۲ − (−۳) = ۵.",
            ),
          misconceptionSummary =
            "اشتباه رایج: خطا در منفیِ پرانتزِ ثابت (−k − 11) هنگام دسته‌بندی k، یا جمع زدنِ ۲ + (−۳) به جای ۲ − (−۳) در مرحله آخر.",
          conceptTag = "دسته خطوط هم‌رس و یافتن نقطه ثابت",
          basePoints = 250,
        ),
      ),
    objects =
      listOf(
        // بخش ۱: ایستگاه شیب و نقاط هم‌خط
        EscapeInteractiveObject(
          id = "ch6_obj_board_col",
          zoneId = "ch6_zone_station",
          title = "نقشه خط‌کشی ریل‌ها",
          shortTag = "سرنخ هم‌خطی",
          kind = EscapeObjectKind.CLUE_BOARD,
          isoX = 0.14f,
          isoY = 0.22f,
          elevation = 0.34f,
          inspectDescription = "قاعده تساوی شیب‌ها و شرط عدم صفربودن مخرج در هم‌خطی.",
          clueRewardId = "ch6_clue_slope_collinear",
        ),
        EscapeInteractiveObject(
          id = "ch6_obj_term_col",
          zoneId = "ch6_zone_station",
          title = "ترمینال ریل هم‌خط",
          shortTag = "قفل ۱ (هم‌خطی)",
          kind = EscapeObjectKind.COORDINATE_TERMINAL,
          isoX = 0.44f,
          isoY = 0.28f,
          elevation = 0.28f,
          inspectDescription = "تنظیم پارامتر k برای هم‌خط کردن سه ایستگاه A، B و C.",
          puzzleId = "p6_1_collinear_points",
          clueRewardId = "ch6_clue_fib_paradox",
        ),
        EscapeInteractiveObject(
          id = "ch6_obj_desk_fib",
          zoneId = "ch6_zone_station",
          title = "تابلوی شطرنج ۶۴ = ۶۵",
          shortTag = "قفل ۲ (فیبوناچی)",
          kind = EscapeObjectKind.DESK_LEDGER,
          isoX = 0.72f,
          isoY = 0.78f,
          elevation = 0.20f,
          inspectDescription = "بررسی معمای معروف گمشدن ۱ واحد مساحت بین ۸×۸ و ۵×۱۳.",
          puzzleId = "p6_2_fibonacci_64_65",
          requiredSolvedPuzzleIds = setOf("p6_1_collinear_points"),
          lockedMessage = "نقشه شطرنج قفل است! ابتدا قفل ۱ (ترمینال ریل هم‌خط) را باز کن.",
          clueRewardId = "ch6_clue_line_forms",
        ),
        EscapeInteractiveObject(
          id = "ch6_obj_machine_forms",
          zoneId = "ch6_zone_station",
          title = "دستگاه بلیت ۳ فرم خط",
          shortTag = "قفل ۳ (۳ فرم خط)",
          kind = EscapeObjectKind.CODE_MACHINE,
          isoX = 0.48f,
          isoY = 0.66f,
          elevation = 0.22f,
          inspectDescription = "تحلیل محدودیت سه فرم معادله خط و ربع خالی ۲x − ۷y + ۴ = ۰.",
          puzzleId = "p6_3_three_line_forms",
          requiredSolvedPuzzleIds = setOf("p6_2_fibonacci_64_65"),
          lockedMessage = "دستگاه بلیت متوقف است! ابتدا قفل ۲ (شطرنج ۶۴=۶۵) را تحلیل کن.",
          unlocksZoneId = "ch6_zone_junction",
        ),
        EscapeInteractiveObject(
          id = "ch6_obj_door_junction",
          zoneId = "ch6_zone_station",
          title = "گذرگاه تقاطع مرکزی",
          shortTag = "در به بخش ۲",
          kind = EscapeObjectKind.ZONE_DOOR,
          isoX = 0.88f,
          isoY = 0.24f,
          elevation = 0.38f,
          inspectDescription = "سکوهای ریل تقاطع به سمت نمودار |x|+|y| و نرخ شمع‌ها.",
          requiredSolvedPuzzleIds = setOf("p6_3_three_line_forms"),
          lockedMessage = "گذرگاه بسته است! ابتدا قفل ۳ (دستگاه بلیت ۳ فرم خط) را تکمیل کن.",
          targetZoneId = "ch6_zone_junction",
        ),
        // بخش ۲: تقاطع
        EscapeInteractiveObject(
          id = "ch6_obj_board_diamond",
          zoneId = "ch6_zone_junction",
          title = "تابلوی الماس مختصات",
          shortTag = "سرنخ الماس",
          kind = EscapeObjectKind.CLUE_BOARD,
          isoX = 0.14f,
          isoY = 0.22f,
          elevation = 0.34f,
          inspectDescription = "راهنمای رسم |x| + |y| = k در چهار ربع دستگاه مختصات.",
          clueRewardId = "ch6_clue_abs_diamond",
        ),
        EscapeInteractiveObject(
          id = "ch6_obj_term_diamond",
          zoneId = "ch6_zone_junction",
          title = "صفحه الماس |x|+|y|=4",
          shortTag = "قفل ۴ (الماس)",
          kind = EscapeObjectKind.COORDINATE_TERMINAL,
          isoX = 0.46f,
          isoY = 0.26f,
          elevation = 0.28f,
          inspectDescription = "محاسبه مساحت لوزی محصور شده توسط رابطه قدرمطلقی.",
          puzzleId = "p6_4_piecewise_abs_area",
        ),
        EscapeInteractiveObject(
          id = "ch6_obj_chest_candle",
          zoneId = "ch6_zone_junction",
          title = "ساعت شمع‌های خطی",
          shortTag = "قفل ۵ (شمع‌ها)",
          kind = EscapeObjectKind.CIPHER_CHEST,
          isoX = 0.48f,
          isoY = 0.68f,
          elevation = 0.18f,
          inspectDescription = "تایمر سوختنِ دو شمع ۴ ساعته و ۵ ساعته.",
          puzzleId = "p6_5_candle_rates",
          requiredSolvedPuzzleIds = setOf("p6_4_piecewise_abs_area"),
          lockedMessage = "تایمر شمع قفل است! ابتدا قفل ۴ (صفحه الماس) را حل کن.",
        ),
        EscapeInteractiveObject(
          id = "ch6_obj_scale_parallel",
          zoneId = "ch6_zone_junction",
          title = "سوزن‌بان خطوط موازی",
          shortTag = "قفل ۶ (موازی)",
          kind = EscapeObjectKind.SCALE_BALANCE,
          isoX = 0.72f,
          isoY = 0.80f,
          elevation = 0.22f,
          inspectDescription = "تنظیم پارامتر k برای بی‌جواب کردن دستگاه و جلوگیری از برخورد.",
          puzzleId = "p6_6_parallel_system",
          requiredSolvedPuzzleIds = setOf("p6_5_candle_rates"),
          lockedMessage = "سوزن‌بان قفل است! ابتدا قفل ۵ (ساعت شمع‌ها) را تنظیم کن.",
          clueRewardId = "ch6_clue_natural_int",
          unlocksZoneId = "ch6_zone_tower",
        ),
        EscapeInteractiveObject(
          id = "ch6_obj_door_tower",
          zoneId = "ch6_zone_junction",
          title = "درِ برج مراقبت",
          shortTag = "در به بخش ۳",
          kind = EscapeObjectKind.ZONE_DOOR,
          isoX = 0.88f,
          isoY = 0.24f,
          elevation = 0.38f,
          inspectDescription = "پله‌های منتهی به برج مراقبت نهایی شهر معادلات.",
          requiredSolvedPuzzleIds = setOf("p6_6_parallel_system"),
          lockedMessage = "درِ برج مراقبت بسته است! ابتدا قفل ۶ (سوزن‌بان خطوط موازی) را باز کن.",
          targetZoneId = "ch6_zone_tower",
        ),
        // بخش ۳: برج مراقبت
        EscapeInteractiveObject(
          id = "ch6_obj_board_family",
          zoneId = "ch6_zone_tower",
          title = "کارت دسته خطوط سهیل",
          shortTag = "سرنخ هم‌رسی",
          kind = EscapeObjectKind.CLUE_BOARD,
          isoX = 0.14f,
          isoY = 0.22f,
          elevation = 0.34f,
          inspectDescription = "راهکار دسته‌بندی بر حسب پارامتر k برای یافتن نقطه ثابت.",
          clueRewardId = "ch6_clue_family",
        ),
        EscapeInteractiveObject(
          id = "ch6_obj_term_natural",
          zoneId = "ch6_zone_tower",
          title = "کنسول تلاقی‌های طبیعی",
          shortTag = "قفل ۷ (تلاقی ℕ)",
          kind = EscapeObjectKind.COORDINATE_TERMINAL,
          isoX = 0.62f,
          isoY = 0.74f,
          elevation = 0.28f,
          inspectDescription = "یافتن مجموع مقادیر صحیح a برای محل تقاطع طبیعی.",
          puzzleId = "p6_7_natural_intersection",
        ),
        EscapeInteractiveObject(
          id = "ch6_obj_exit_ch6",
          zoneId = "ch6_zone_tower",
          title = "دروازه خروجی ایستگاه شهر",
          shortTag = "قفل نهایی (خروج)",
          kind = EscapeObjectKind.EXIT_GATE,
          isoX = 0.88f,
          isoY = 0.24f,
          elevation = 0.40f,
          inspectDescription = "کنترلر پایانی دسته خطوط برای خروج قطار از شهر معادلات.",
          puzzleId = "p6_8_soheil_line_family",
          requiredSolvedPuzzleIds = setOf("p6_7_natural_intersection"),
          lockedMessage = "دروازه پایانی قفل است! ابتدا قفل ۷ (کنسول تلاقی‌های طبیعی) را حل کن.",
          isFinalExit = true,
        ),
      ),
  )

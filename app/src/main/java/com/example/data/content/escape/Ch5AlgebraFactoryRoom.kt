package com.example.data.content.escape

import com.example.domain.model.AlgebraAreaSpec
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

internal val chapter5AlgebraFactoryRoom: EscapeRoomDefinition =
  EscapeRoomDefinition(
    id = "room_ch5",
    chapterId = "math9_ch5",
    chapterNumber = 5,
    chapterTitle = "عبارت‌های جبری",
    roomTitle = "کارخانه عبارت‌های جبری (خط تولید اتحاد)",
    tagline = "چندجمله‌ای متعادل، مربع‌سازی سه‌راهی، مجموع مربعات، تکمیل مربع درجه ۴ و نامعادله پارامتری",
    storyIntro =
      "تسمه‌نقاله‌ی کارخانه اتحادها و تجزیه به دلیل تزریق چندجمله‌ای‌های نامعتبر و اشتباه در تجزیه درجه ۴ از حرکت باز ایستاده! ۳ سالن کارخانه را تعمیر و کدهای جبری را تنظیم کن تا در خروجی باز شود.",
    escapeVictoryStory =
      "تولید از سر گرفته شد کارآگاه! با تفکیک چندجمله‌ای از |x| و √(x²)، تنظیم چندجمله‌ای متعادل، یافتن ریشه‌های مجموع مربعات، تکمیل مربع چندجمله‌ای درجه ۴، جمع ضرایب فرد بسط مربعی، جمع تلسکوپی مزدوج و تعیین شرط نامعادله پارامتری، خط تولید کارخانه با دقت ۱۰۰٪ راه افتاد.",
    estimatedMinutes = 22,
    difficultyLabel = "تکمیلی و جبری",
    isPlayable = true,
    visualTheme = EscapeRoomVisualTheme.ALGEBRA_FACTORY,
    badgeTitle = "معمار اتحاد و تجزیه",
    badgeDescription = "تسلط کامل بر چندجمله‌ای‌ها، اتحادهای پیشرفته، تجزیه درجه ۴ و نامعادله در فصل ۵",
    zones =
      listOf(
        EscapeZone(
          id = "ch5_zone_intake",
          orderIndex = 1,
          title = "بخش ۱: سالن دریافت و کنترل چندجمله‌ای",
          subtitle = "نقطه شروع · غربال تک‌جمله‌ای، متعادل و مجموع مربعات",
          ambianceNote =
            "تسمه‌ی ورودی عبارت‌های مختلف را عبور می‌دهد. پیش از ورود به پرس مربع‌سازی، باید عبارت‌های غیرچندجمله‌ای را جدا کنی.",
          floorThemeRole = "ENTRANCE",
          requiredSolvedPuzzleId = null,
          adjacentZoneIds = listOf("ch5_zone_press"),
        ),
        EscapeZone(
          id = "ch5_zone_press",
          orderIndex = 2,
          title = "بخش ۲: بخش پرس مربع‌سازی و رادیکال اتحاد",
          subtitle = "بازگشایی‌شده با قفل ۳ · مربع‌سازی سه‌راهی و جذر (a ± b√c)",
          ambianceNote =
            "پرس هیدرولیک کارخانه می‌تواند یک دوجمله‌ای را به ۳ شکل متفاوت مربع کامل کند و رادیکال‌های تودرتو را باز نماید.",
          floorThemeRole = "LIBRARY",
          requiredSolvedPuzzleId = "p5_3_sum_of_squares_zero",
          lockedReason = "ابتدا قفل ۳ (مجموع سه مربع کامل برابر صفر) را در سالن ورودی حل کن.",
          adjacentZoneIds = listOf("ch5_zone_intake", "ch5_zone_dispatch"),
        ),
        EscapeZone(
          id = "ch5_zone_dispatch",
          orderIndex = 3,
          title = "بخش ۳: سالن بسته‌بندی و خروجی نامعادله",
          subtitle = "بازگشایی‌شده با قفل ۶ · مجموع تلسکوپی و نامعادله پارامتری",
          ambianceNote =
            "در انتهای خط تولید، بسته‌های مزدوج و دروازه پارامتری a²x > ax + 1 در انتظار تأیید نهایی تو هستند.",
          floorThemeRole = "OBSERVATORY",
          requiredSolvedPuzzleId = "p5_6_poly_square_odd_coeffs",
          lockedReason = "ابتدا قفل ۶ (جمع ضرایب فرد مربع چندجمله‌ای) را در بخش پرس بگشا.",
          adjacentZoneIds = listOf("ch5_zone_press"),
        ),
      ),
    clues =
      listOf(
        EscapeClue(
          id = "ch5_clue_poly_def",
          title = "منشور تعریف دقیق چندجمله‌ای",
          badgeLabel = "سرنخ ۱",
          storyText =
            "اپراتور خط تولید یادداشت گذاشته: «در یک چندجمله‌ای برحسب x، متغیر حق ندارد زیر رادیکال، در مخرج، در قدرمطلق یا با توان منفی/کسری بیاید؛ ولی خودِ عدد ثابتِ ۱۸^(−۱) کاملاً مجاز است!»",
          mathTip =
            "عبارت √(x²) برابر |x| است نه چندجمله‌ای x! اما √(x⁴ + 2x² + 1) اگرچه ظاهر رادیکالی دارد چون x² + 1 همیشه مثبت است برابر چندجمله‌ای x² + 1 می‌شود!",
        ),
        EscapeClue(
          id = "ch5_clue_balanced",
          title = "برگه مشخصات چندجمله‌ای متعادل",
          badgeLabel = "سرنخ ۲",
          storyText =
            "یک چندجمله‌ای متعادل بر حسب x و y باید نسبت به تک‌تک متغیرها خطی (حداکثر توان ۱ هر متغیر به‌صورت جداگانه) باشد و مجموع ضرایبش یعنی P(1, 1) برابر صفر شود.",
          mathTip =
            "توجه کن جمله‌ای مثل xy بر حسب x درجه ۱ و بر حسب y درجه ۱ است، پس خطیِ هر متغیر مجاز است؛ اما x² مجاز نیست!",
        ),
        EscapeClue(
          id = "ch5_clue_sum_squares",
          title = "تکنیک طلایی مجموع مربعات",
          badgeLabel = "سرنخ ۳",
          storyText =
            "وقتی یک معادله چندمتغیره مثل A² + B² + C² = 0 به دست می‌آید، از آنجا که مربعِ هر عدد حقیقی غیرمنفی است، تک‌تک جملات باید هم‌زمان صفر شوند.",
          mathTip =
            "در x² + y² + z²/4 − 4x + 6y − 3z + 22 = 0 هر متغیر را با ضریب خطی خود جداگانه مربع کامل کن تا جمع ثوابت (4 + 9 + 9 = 22) دقیق شود.",
        ),
        EscapeClue(
          id = "ch5_clue_odd_coeffs",
          title = "ترفند P(1) و P(−1) برای ضرایب زوج و فرد",
          badgeLabel = "سرنخ ۴",
          storyText =
            "برای یافتن مجموع ضرایب توان‌های فردِ یک چندجمله‌ای عظیم Q(x)، هرگز نیاز به بسط کامل نیست!",
          mathTip =
            "مجموع ضرایب فرد همیشه برابر [Q(1) − Q(−1)] / 2 و مجموع ضرایب زوج برابر [Q(1) + Q(−1)] / 2 است.",
        ),
        EscapeClue(
          id = "ch5_clue_telescoping",
          title = "کلید زنجیره تلسکوپی مزدوج",
          badgeLabel = "سرنخ ۵",
          storyText =
            "کسرهای 1/(√k + √(k+1)) با ضرب در مزدوجِ √(k+1) − √k به تفاضل ساده تبدیل شده و همگی به جز دو جمله اول و آخر خط می‌خورند!",
          mathTip =
            "مخرج (√(k+1) + √k)(√(k+1) − √k) برابر (k+1) − k = 1 می‌شود.",
        ),
        EscapeClue(
          id = "ch5_clue_param_ineq",
          title = "هشدار علامت ضریب در نامعادله",
          badgeLabel = "سرنخ ۶",
          storyText =
            "در حل a²x > ax + 1 هیچ‌گاه پیش از تعیین علامت (a² − a) طرفین را تقسیم نکن؛ ضمناً اگر ضریب x صفر شود دیگر نامعادله درجه یک نیست!",
          mathTip =
            "شرط داشتنِ جوابِ x > 1/(a²−a) بدون تغییر جهت نامساوی آن است که a² − a = a(a − 1) اکیداً مثبت باشد (نه فقط غیرصفر!).",
        ),
      ),
    puzzles =
      listOf(
        EscapePuzzle(
          id = "p5_1_polynomial_validity",
          title = "قفل ۱: غربالگر چندجمله‌ای‌های واقعی",
          subtitle = "تشخیص چندجمله‌ای بر حسب x از عبارات غیرچندجمله‌ای",
          difficultyTierLabel = "متوسط",
          storyPrompt =
            "بر روی تسمه نقاله ورودی ۴ عبارت جبری قرار گرفته‌اند. فقط عبارت‌هایی را انتخاب کن که **در هر حالت برای متغیر حقیقی x یک چندجمله‌ای محسوب می‌شوند**.",
          mathQuestion =
            "کدام عبارت‌های زیر بر حسب متغیر x **یک چندجمله‌ای** هستند؟ (تمام موارد درست را انتخاب کن)",
          inputType = EscapePuzzleInputType.MULTI_SELECT,
          options =
            listOf(
              EscapePuzzleOption("p1_a", "۱۸^(−۱) · x² + √۵ · x − π"),
              EscapePuzzleOption(
                "p1_b",
                "x³ − ۲ · √(x²) + ۱",
                wrongFeedback = "تله رادیکال! داریم √(x²) = |x| که تابع قدرمطلق است و یک چندجمله‌ای بر حسب x محسوب نمی‌شود!",
              ),
              EscapePuzzleOption(
                "p1_c",
                "x⁴ + ۲x^(−۱) − ۳",
                wrongFeedback = "متغیر x توان منفی دارد (x^(−۱) = 1/x)؛ پس این عبارت گویاست نه چندجمله‌ای.",
              ),
              EscapePuzzleOption("p1_d", "√(x⁴ + ۶x² + ۹) − ۲x"),
            ),
          correctOptionIds = setOf("p1_a", "p1_d"),
          hints =
            listOf(
              "توان منفی یا رادیکال روی **عدد ثابت** (مثل ۱۸^(−۱) یا √۵) هیچ ایرادی به چندجمله‌ای بودن نمی‌گیرد؛ فقط توان **متغیر x** باید حسابی (0, 1, 2, ...) باشد.",
              "عبارت زیر رادیکالِ گزینه آخر یک مربع کامل است: x⁴ + ۶x² + ۹ = (x² + ۳)². چون x² + ۳ همیشه مثبت است، جذرش چه می‌شود؟",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: در ۱۸^(−۱)x² + √۵·x − π تمام ضرایب ثابت حقیقی و تمام توان‌های x صحیح نامنفی (۲، ۱، ۰) هستند ← چندجمله‌ای است.",
              "گام ۲: √(x²) = |x| که برای x منفی برابر −x و برای x مثبت برابر x است؛ پس یک چندجمله‌ای نیست.",
              "گام ۳: وجود x^(−۱) عبارت را غیرچندجمله‌ای می‌کند.",
              "گام ۴: چون x² + ۳ همواره مثبت است، √((x² + ۳)²) = x² + ۳؛ پس کل عبارت مساوی x² − ۲x + ۳ بوده و کاملاً یک چندجمله‌ای است!",
            ),
          misconceptionSummary =
            "اشتباه رایج: رد کردن ضرایب رادیکالی/توان منفی روی اعداد ثابت، یا ساده‌سازی غلط √(x²) به صورت x.",
          conceptTag = "تعریف دقیق چندجمله‌ای",
          basePoints = 160,
        ),
        EscapePuzzle(
          id = "p5_2_balanced_polynomial",
          title = "قفل ۲: رمز چندجمله‌ای متعادل",
          subtitle = "خطی بودن در هر متغیر و صفر بودن مجموع ضرایب",
          difficultyTierLabel = "متوسط",
          storyPrompt =
            "طبق تعریف دفترچه کارخانه، چندجمله‌ای دو‌متغیره P(x, y) را «متعادل» گوییم اگر نسبت به x و نسبت به y جداگانه حداکثر درجه ۱ باشد و مجموع ضرایبش صفر شود.",
          mathQuestion =
            "چندجمله‌ایِ P(x, y) = (a − ۲)x² + bxy + ۵x − ۳y + c داده شده است.\nاگر P(x, y) یک **چندجمله‌ای متعادل** باشد، مقدار عددیِ حاصلِ **a + b + c** کدام است؟",
          inputType = EscapePuzzleInputType.SINGLE_CHOICE,
          options =
            listOf(
              EscapePuzzleOption("b_ok", "۰"),
              EscapePuzzleOption(
                "b_bad1",
                "۲",
                wrongFeedback = "شما فقط شرط خطی بودن در x یعنی a − 2 = 0 ⇒ a = 2 را پیدا کردی، اما شرط مجموع ضرایب P(1,1) = 0 می‌دهد b + c = -2 ⇒ پس جمع هر سه ۲ + (-۲) = ۰ می‌شود!",
              ),
              EscapePuzzleOption(
                "b_bad2",
                "−۲",
                wrongFeedback = "اگر جمع کل −۲ شود یعنی فقط b + c = −2 را نوشتی و فراموش کردی مقدار a = ۲ را هم به مجموع اضافه کنی!",
              ),
              EscapePuzzleOption(
                "b_bad3",
                "به دلیل نامشخص بودن b و c به‌تنهایی قابل محاسبه نیست",
                wrongFeedback = "اگرچه b و c جداگانه نامشخصند، ولی مجموعِ (b + c) از شرط P(1, 1) = 0 دقیقاً برابر −۲ به دست می‌آید و در نتیجه a + b + c یکتاست!",
              ),
            ),
          correctOptionIds = setOf("b_ok"),
          hints =
            listOf(
              "برای آنکه P بر حسب x درجه ۱ باشد باید ضریب x² یعنی (a − ۲) صفر شود تا a = ۲ به دست آید؛ جمله bxy بر حسب هر متغیر درجه ۱ و مجاز است.",
              "شرط دوم متعادل بودن آن است که مجموع ضرایب صفر شود: یعنی a − 2 + b + 5 − 3 + c = 0.",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: برای خطی بودن بر حسب x، توان ۲ غیرمجاز است؛ پس a − ۲ = ۰ ⇒ a = ۲.",
              "گام ۲: جمله bxy نسبت به x توان ۱ و نسبت به y توان ۱ دارد و مشکلی ایجاد نمی‌کند.",
              "گام ۳: از صفر بودن مجموع کل ضرایب (در x=1, y=1): ۰ + b + ۵ − ۳ + c = ۰ ⇒ b + c = −۲.",
              "گام ۴: بنابراین a + b + c = ۲ + (−۲) = ۰.",
            ),
          misconceptionSummary =
            "اشتباه رایج: پنداشتنِ xy به عنوان جمله غیرخطی در متغیرها یا بی‌توجهی به اینکه می‌توان مجموع (b + c) را بدون داشتن تک‌تکشان یافت.",
          conceptTag = "چندجمله‌ای متعادل و جمع ضرایب",
          basePoints = 165,
        ),
        EscapePuzzle(
          id = "p5_3_sum_of_squares_zero",
          title = "قفل ۳: کد سه‌گانه مجموع مربعات",
          subtitle = "تفکیک و مربع‌سازی هم‌زمان سه متغیر در یک معادله",
          difficultyTierLabel = "سخت",
          storyPrompt =
            "پانل کالیبراسیون بخش اول یک معادله سه‌متغیره دارد اما باید مقدار دقیق x + y + z را برای باز کردن درِ بخش پرس بیابی!",
          mathQuestion =
            "برای اعداد حقیقی x، y و z رابطه‌ی زیر برقرار است:\nx² + y² + (z² / ۴) − ۴x + ۶y − ۳z + ۲۲ = ۰\nمقدار عددیِ **x + y + z** کدام است؟",
          inputType = EscapePuzzleInputType.NUMERIC_INPUT,
          expectedNumericAnswer = 5,
          numericUnitLabel = "واحد",
          numericMisconceptionHints =
            mapOf(
              2 to "چک کن: در بخش (z²/4 − 3z + 9) = (z/2 − 3)² ریشه برابر z/2 = 3 یعنی z = 6 است نه z = 3!",
              -5 to "علامتِ ریشه هر مربع کامل برعکس ضریب داخل پرانتز است: (x−2)²=0 ⇒ x = +2 و (y+3)²=0 ⇒ y = -3.",
              11 to "به علامتِ y دقت کن! از (y + 3)² = 0 مقدار y = −3 به دست می‌آید نه +۳!",
              4 to "در مربع کاملِ (z/2 − 3)² = (z²/4) − 3z + 9 مقدار z برابر ۶ است؛ دوباره با ۲ − ۳ + ۶ جمع بزن.",
            ),
          hints =
            listOf(
              "جملات مربوط به هر متغیر را کنار هم بچین: (x² − 4x + ...) + (y² + 6y + ...) + (z²/4 − 3z + ...) = 0.",
              "ثابتِ لازم برای سه مربع کامل دقیقاً می‌شود ۴ + ۹ + ۹ = ۲۲! پس کل عبارت می‌شود (x−2)² + (y+3)² + (z/2 − 3)² = 0.",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: ۲۲ را به ۴ + ۹ + ۹ می‌شکنیم و در گروه‌های سه‌گانه می‌چینیم.",
              "گام ۲: (x² − ۴x + ۴) + (y² + ۶y + ۹) + (z²/۴ − ۳z + ۹) = ۰ ⇒ (x − ۲)² + (y + ۳)² + (z/۲ − ۳)² = ۰.",
              "گام ۳: چون مجموع سه مربع غیرمنفی صفر است، تک‌تکشان صفرند: x = ۲ ، y = −۳ و z/۲ = ۳ ⇒ z = ۶.",
              "گام ۴: بنابراین x + y + z = ۲ + (−۳) + ۶ = ۵.",
            ),
          misconceptionSummary =
            "اشتباه رایج: اشتباه در کسر z²/4 − 3z و گرفتن z = 3 به جای z = 6، یا جابه‌جا کردن علامت ریشه‌ها.",
          conceptTag = "مربع‌سازی و حل معادله با مجموع مربعات",
          basePoints = 190,
        ),
        EscapePuzzle(
          id = "p5_4_square_completion_3ways",
          title = "قفل ۴: پرس مربع‌سازی سه‌راهی",
          subtitle = "ساخت مربع کامل از دو جمله به چند روش (لیلا، مینا و مهشید)",
          difficultyTierLabel = "سخت",
          storyPrompt =
            "اپراتور پرس می‌گوید برای آنکه عبارت `x⁴ + 4x² + P` با اضافه‌کردن یک **تک‌جمله‌ایِ P** (با ضرایب صحیح/گویا) تبدیل به مربع کامل یک چندجمله‌ای شود، چند انتخابِ درستِ P وجود دارد!",
          mathQuestion =
            "برای آنکه عبارتِ **x⁴ + ۴x² + P** به صورت مربع کاملِ یک چندجمله‌ای برحسب x درآید، کدام انتخاب‌ها برای تک‌جمله‌ایِ **P** درست هستند؟ (همه موارد صحیح را انتخاب کن)",
          inputType = EscapePuzzleInputType.MULTI_SELECT,
          options =
            listOf(
              EscapePuzzleOption("sq_a", "P = ۴"),
              EscapePuzzleOption("sq_b", "P = ۴x³"),
              EscapePuzzleOption("sq_c", "P = −۴x²"),
              EscapePuzzleOption(
                "sq_d",
                "P = ۱۶",
                wrongFeedback = "برای x⁴ + 4x² + 16 دو برابرِ ضربِ جذرها می‌شود 2(x²)(4) = 8x² نه 4x²! پس مربع کامل نیست.",
              ),
              EscapePuzzleOption(
                "sq_e",
                "P = ۲x²",
                wrongFeedback = "عبارت x⁴ + 6x² جذر چندجمله‌ای کامل ندارد؛ تنها اگر 6x² به مربع کامل دیگری ختم می‌شد یا x² حذف می‌شد درست بود.",
              ),
            ),
          correctOptionIds = setOf("sq_a", "sq_b", "sq_c"),
          hints =
            listOf(
              "به سه نقشِ ممکن فکر کن: یا P جمله ثابت است (x² + 2)²، یا P خودش جمله وسط 2ab است ((x² + 2x)²)، یا P یکی از جمله‌های قبلی را خنثی می‌کند!",
              "چک کن: اگر P = 4x³ آنگاه x⁴ + 4x³ + 4x² = (x² + 2x)² است؛ و اگر P = -4x² آنگاه کل عبارت برابر (x²)² می‌شود!",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱ (روش اول - P جمله سوم): x⁴ + 4x² + 4 = (x² + 2)² ← پس P = ۴ درست است.",
              "گام ۲ (روش دوم - P جمله وسط 2ab): x⁴ + 4x³ + 4x² = (x² + 2x)² ← پس P = ۴x³ درست است.",
              "گام ۳ (روش سوم - حذف جمله اضافی): x⁴ + 4x² − 4x² = (x²)² ← پس P = −۴x² نیز مربع کامل است.",
              "گام ۴: اما P = 16 و P = 2x² مربع کامل هیچ چندجمله‌ای نیستند.",
            ),
          misconceptionSummary =
            "اشتباه رایج: تصور اینکه برای تکمیل مربع یک عبارتِ دوجمله‌ایِ داده شده فقط **یک** جواب یکتا وجود دارد.",
          conceptTag = "روش‌های متعدد ساخت مربع کامل چندجمله‌ای",
          basePoints = 195,
          diagram =
            MathVisualDiagram(
              id = "ch5_diag_area",
              type = MathDiagramType.ALGEBRA_AREA_MODEL,
              title = "مدل مساحتی تکمیل مربع (x² + 2)²",
              algebraAreaSpec =
                AlgebraAreaSpec(
                  expressionTitle = "(x² + 2)² = x⁴ + 4x² + 4",
                  rowParts = listOf("x²", "2"),
                  colParts = listOf("x²", "2"),
                  cellProducts = listOf("x⁴", "2x²", "2x²", "4"),
                  summaryFormula = "یا تغییر نقش جمله‌ها به (x² + 2x)² یا (x²)²",
                ),
            ),
        ),
        EscapePuzzle(
          id = "p5_5_nested_square_radical",
          title = "قفل ۵: رمزگشای جذر (a ± b√c)",
          subtitle = "ساده‌سازی رادیکال‌های دوتایی با اتحاد مربع دوجمله‌ای",
          difficultyTierLabel = "سخت",
          storyPrompt =
            "دو قطعه رادیکالی پیچیده از پرس بیرون آمده‌اند. هر کدام را به شکل اتحاد مربع دوجمله‌ای تبدیل کن تا جذرشان بیرون بیاید و مجموعشان را مشخص کن!",
          mathQuestion =
            "دو عبارت A = √(۲۹ − ۱۲√۵) و B = √(۱۹ + ۸√۳) را ساده کنید و خانه‌های زیر را پر کنید:",
          inputType = EscapePuzzleInputType.MULTI_BLANK,
          blankSlots =
            listOf(
              EscapeBlankSlot(
                id = "nsr_1",
                prompt = "شکل ساده‌شده و مثبتِ A = √(۲۹ − ۱۲√۵) کدام است؟",
                choices =
                  listOf(
                    EscapePuzzleOption("a_ok", "۲√۵ − ۳"),
                    EscapePuzzleOption(
                      "a_bad1",
                      "۳ − ۲√۵",
                      wrongFeedback = "تله علامت! چون (۲√۵)² = ۲۰ و ۳² = ۹ است، پس ۲√۵ > ۳؛ خروجی رادیکال با فرجه زوج نمی‌تواند منفی باشد!",
                    ),
                    EscapePuzzleOption(
                      "a_bad2",
                      "۶ − √۵",
                      wrongFeedback = "امتحان کن: (۶ − √۵)² = ۳۶ + ۵ − ۱۲√۵ = ۴۱ − ۱۲√۵ که با ۲۹ برابر نیست!",
                    ),
                  ),
                correctChoiceId = "a_ok",
              ),
              EscapeBlankSlot(
                id = "nsr_2",
                prompt = "شکل ساده‌شده‌ی B = √(۱۹ + ۸√۳) کدام است؟",
                choices =
                  listOf(
                    EscapePuzzleOption("b_ok", "۴ + √۳"),
                    EscapePuzzleOption(
                      "b_bad1",
                      "۲ + ۲√۳",
                      wrongFeedback = "مربع (۲ + ۲√۳) برابر ۴ + ۱۲ + ۸√۳ = ۱۶ + ۸√۳ است نه ۱۹ + ۸√۳!",
                    ),
                    EscapePuzzleOption(
                      "b_bad2",
                      "۴ + ۳√۳",
                      wrongFeedback = "ضریبِ وسط ۲ × ۴ × √۳ = ۸√۳ است؛ پس جمله‌ها ۴ و √۳ هستند نه ۳√۳.",
                    ),
                  ),
                correctChoiceId = "b_ok",
              ),
              EscapeBlankSlot(
                id = "nsr_3",
                prompt = "حاصل جمع A + B به ساده‌ترین شکل کدام است؟",
                choices =
                  listOf(
                    EscapePuzzleOption("c_ok", "۱ + ۲√۵ + √۳"),
                    EscapePuzzleOption(
                      "c_bad1",
                      "۷ − ۲√۵ − √۳",
                      wrongFeedback = "در جمع (۲√۵ − ۳) + (۴ + √۳) بخش گویا می‌شود −۳ + ۴ = +۱!",
                    ),
                  ),
                correctChoiceId = "c_ok",
              ),
            ),
          hints =
            listOf(
              "جمله رادیکالی را به شکل 2·a·b بنویس: در ۱۲√۵ داریم 2 × (۲√۵) × (۳)؛ چک کن آیا (۲√۵)² + ۳² = ۲۰ + ۹ = ۲۹ می‌شود؟",
              "برای B = √(۱۹ + ۸√۳): 8√3 = 2 × 4 × √3؛ چک کن ۴² + (√۳)² = ۱۶ + ۳ = ۱۹!",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: ۲۹ − ۱۲√۵ = (۲√۵)² − ۲(۲√۵)(۳) + ۳² = (۲√۵ − ۳)². چون ۲√۵ ≈ ۴٫۴۷ > ۳ است، پس A = ۲√۵ − ۳.",
              "گام ۲: ۱۹ + ۸√۳ = ۴² + ۲(۴)(√۳) + (√۳)² = (۴ + √۳)² ⇒ B = ۴ + √۳.",
              "گام ۳: جمع کل A + B = (۲√۵ − ۳) + (۴ + √۳) = ۱ + ۲√۵ + √۳.",
            ),
          misconceptionSummary =
            "اشتباه رایج: جابه‌جا کردن دو جمله در تفاضل (۳ − ۲√۵) بدون مقایسه مربعات، که منجر به خروجی منفی برای رادیکال می‌شود.",
          conceptTag = "ساده‌سازی رادیکال‌های دوتایی با اتحاد مربع",
          basePoints = 200,
        ),
        EscapePuzzle(
          id = "p5_6_poly_square_odd_coeffs",
          title = "قفل ۶: ضرایب فرد مربعِ چندجمله‌ای",
          subtitle = "یافتن مجموع ضرایب توان‌های فرد بدون بسط دادن",
          difficultyTierLabel = "پیشرفته و ترکیبی",
          storyPrompt =
            "دستگاه بسته‌بندی می‌خواهد چندجمله‌ای ۱۰جمله‌ای زیر را به توان ۲ برساند و از مجموعِ ضرایبِ توان‌های **فردِ** حاصل، رمز درب سالن آخر را بسازد!",
          mathQuestion =
            "فرض کنید Q(x) = ( ۱ + ۲x + ۳x² + ۴x³ + ... + ۱۰x⁹ )² را بسط داده‌ایم.\n**مجموع ضرایبِ تمام جملاتِ با توان فرد** (یعنی ضریب x + ضریب x³ + ضریب x⁵ + ...) در Q(x) چند است؟",
          inputType = EscapePuzzleInputType.NUMERIC_INPUT,
          expectedNumericAnswer = 1500,
          numericUnitLabel = "واحد",
          numericMisconceptionHints =
            mapOf(
              3025 to "عدد ۳۰۲۵ (= ۵۵²) مجموعِ **تمام** ضرایب Q(1) (هم زوج و هم فرد) است! باید ضرایب توان‌های زوج را با کمک Q(−۱) جدا کنی.",
              1525 to "عدد ۱۵۲۵ = (۳۰۲۵ + ۲۵)/۲ مجموع ضرایب توان‌های **زوج** است! برای توان‌های فرد باید بین Q(1) و Q(-1) علامت تفریق بگذاری نه جمع.",
              3000 to "فراموش کردی تفاضل Q(1) − Q(−۱) = ۳۰۲۵ − ۲۵ = ۳۰۰۰ را بر ۲ تقسیم کنی!",
              55 to "۵۵ فقط مجموع ضرایب قبل از به توان ۲ رسیدن (P(1)) است.",
            ),
          hints =
            listOf(
              "اگر P(x) = 1 + 2x + ... + 10x⁹ و Q(x) = [P(x)]² باشد، ابتدا P(1) = 1+2+...+10 = ۵۵ و P(−۱) = 1−2+3−4+...+9−10 = −۵ را حساب کن.",
              "بنابراین Q(1) = ۵۵² = ۳۰۲۵ و Q(−۱) = (−۵)² = ۲۵. مجموع ضرایب فرد همیشه برابر [Q(1) − Q(−1)] / 2 است!",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: داریم Q(x) = a₀ + a₁x + a₂x² + ... + a₁₈x¹⁸ که در آن x = 1 مجموع کل ضرایب و x = -1 ضرایب زوج منهای ضرایب فرد را می‌دهد.",
              "گام ۲: از P(1) = ۱+۲+...+۱۰ = ۵۵ داریم Q(1) = ۵۵² = ۳۰۲۵.",
              "گام ۳: از P(−۱) = (۱−۲) + (۳−۴) + (۵−۶) + (۷−۸) + (۹−۱۰) = −۵ داریم Q(−۱) = (−۵)² = ۲۵.",
              "گام ۴: تفاضل Q(1) − Q(−۱) = ۲(a₁ + a₃ + ...) ⇒ مجموع ضرایب فرد = (۳۰۲۵ − ۲۵) / ۲ = ۱۵۰۰.",
            ),
          misconceptionSummary =
            "اشتباه رایج: بسط دادن مستقیم یا جا انداختنِ تقسیم بر ۲ در فرمول [Q(1) − Q(−1)] / 2، یا جابه‌جا کردن زوج و فرد.",
          conceptTag = "مجموع ضرایب فرد و زوج در چندجمله‌ای",
          basePoints = 225,
        ),
        EscapePuzzle(
          id = "p5_7_telescoping_degree4",
          title = "قفل ۷: زنجیره ۹۹تایی اتحاد مزدوج",
          subtitle = "گویا کردن و جمع تلسکوپی کسرهای رادیکالی",
          difficultyTierLabel = "پیشرفته و ترکیبی",
          storyPrompt =
            "تسمه‌ی خروجی شامل ۹۹ بسته کسر رادیکالیِ متوالی است. با اتحاد مزدوج آن‌ها را به هم متصل و جمع کل را وارد کن!",
          mathQuestion =
            "مقدارِ دقیقِ جمع زیر را حساب کنید:\nS = ۱/(√۱ + √۲) + ۱/(√۲ + √۳) + ۱/(√۳ + √۴) + ... + ۱/(√۹۹ + √۱۰۰)",
          inputType = EscapePuzzleInputType.NUMERIC_INPUT,
          expectedNumericAnswer = 9,
          numericUnitLabel = "واحد",
          numericMisconceptionHints =
            mapOf(
              10 to "تله جمله اول! √۱ = ۱ از انتهای زنجیره باقی می‌ماند و از √۱۰۰ = ۱۰ کم می‌شود (۱۰ − ۱ = ۹، نه خود ۱۰)!",
              11 to "به جای تفریق، ۱ و ۱۰ را با هم جمع کردی (۱۰ + ۱ = ۱۱)؛ در مزدوجِ جمله اول داریم √۲ − √۱ که منفیِ √۱ دارد.",
              99 to "۹۹ تعداد کسرهاست، نه مجموعشان!",
            ),
          hints =
            listOf(
              "صورت و مخرجِ هر کسرِ kام یعنی 1/(√k + √(k+1)) را در مزدوج مخرج یعنی (√(k+1) − √k) ضرب کن.",
              "پس هر جمله مساوی √(k+1) − √k می‌شود! جملات را بنویس تا ببینی کدام عددهای میانی همگی خط می‌خورند.",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: برای هر k از ۱ تا ۹۹ داریم: 1/(√(k+1) + √k) = (√(k+1) − √k) / ((k+1) − k) = √(k+1) − √k.",
              "گام ۲: بنابراین S = (√۲ − √۱) + (√۳ − √۲) + (√۴ − √۳) + ... + (√۱۰۰ − √۹۹).",
              "گام ۳: تمام جملاتِ وسط دو‌به‌دو قرینه و حذف می‌شوند؛ فقط −√۱ + √۱۰۰ باقی می‌ماند.",
              "گام ۴: S = ۱۰ − ۱ = ۹.",
            ),
          misconceptionSummary =
            "اشتباه رایج: فراموش کردن تفریقِ −√۱ در جمع تلسکوپی و گزارش √۱۰۰ = ۱۰.",
          conceptTag = "اتحاد مزدوج و جمع‌های تلسکوپی",
          basePoints = 220,
        ),
        EscapePuzzle(
          id = "p5_8_parametric_inequality",
          title = "قفل نهایی: دروازه نامعادله پارامتری",
          subtitle = "شرط درجه اول بودن و حفظ جهت نامعادله a²x > ax + ۱",
          difficultyTierLabel = "پیشرفته و ترکیبی",
          storyPrompt =
            "آخرین دریچه‌ی کارخانه روی متغیر x و پارامترِ حساسِ a بسته شده است! باید بگویی برای کدام مقادیر پارامتر a، مجموعه‌جواب نامعادله دقیقاً به شکل x > 1/(a²−a) درمی‌آید.",
          mathQuestion =
            "نامعادله‌ی **a²x > ax + ۱** برحسب مجهول x داده شده است.\nبرای کدام مقادیرِ پارامترِ حقیقی **a**، این نامعادله یک نامعادله خطی درجه اول با مجموعه‌جوابِ **x > 1 / (a² − a)** دارد (یعنی علامتِ نامعادله برعکس نشود و تقسیم بر صفر نیز رخ ندهد)؟",
          inputType = EscapePuzzleInputType.SINGLE_CHOICE,
          options =
            listOf(
              EscapePuzzleOption("ineq_ok", "a > ۱  یا  a < ۰"),
              EscapePuzzleOption(
                "ineq_bad1",
                "فقط کافی است a ≠ ۰ و a ≠ ۱ باشد",
                wrongFeedback = "دام معروف! برای ۰ < a < ۱ (مثلاً a = 1/2) مقدار a² − a = 1/4 − 1/2 = −1/4 **منفی** است و هنگام تقسیم جهت نامعادله برعکس شده و می‌شود x < 1/(a²−a)!",
              ),
              EscapePuzzleOption(
                "ineq_bad2",
                "فقط برای a > ۱ برقرار است (مقادیر منفی ممکن نیستند)",
                wrongFeedback = "چک کن: اگر a = −۲ باشد، داریم a² − a = ۴ − (−۲) = +۶ > ۰؛ پس برای a < 0 هم ضریب مثبت است و جهت عوض نمی‌شود!",
              ),
              EscapePuzzleOption(
                "ineq_bad3",
                "برای ۰ < a < ۱",
                wrongFeedback = "در بازه (۰, ۱) مقدار a² از a کوچک‌تر است، پس (a² − a) منفی بوده و جهت نامساوی برعکس می‌شود!",
              ),
            ),
          correctOptionIds = setOf("ineq_ok"),
          hints =
            listOf(
              "ابتدا همه جملاتِ شامل x را یک سمت ببر و فاکتور بگیر: (a² − a)x > 1.",
              "حالا برای اینکه هنگام تقسیم بر (a² − a) مخرج صفر نشود و جهت «>» حفظ شود، حتماً باید a(a − 1) > 0 باشد؛ روی جدول علامت (۰ و ۱) را چک کن!",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: نامعادله را به فرم (a² − a)x > 1 مرتب می‌کنیم: a(a − ۱)x > ۱.",
              "گام ۲: اگر a = 0 یا a = 1 باشد، سمت چپ ۰ > ۱ شده و هیچ جوابی وجود ندارد.",
              "گام ۳: اگر ۰ < a < ۱ باشد (مثلاً a = ۰٫۵)، ضریب a(a − ۱) منفی است و تقسیم جهت را به x < ۱/(a²−a) برعکس می‌کند.",
              "گام ۴: تنها زمانی که هم ضریب غیرصفر و هم مثبت است (و جهت > حفظ می‌شود) وقتی است که a < 0 یا a > 1.",
            ),
          misconceptionSummary =
            "اشتباه رایج: بسنده کردن به شرط غیرصفر بودن مخرج (a ≠ 0, 1) بدون بررسی تغییر جهت نامعادله در بازه ۰ < a < ۱.",
          conceptTag = "تحلیل نامعادله پارامتری و تعیین علامت",
          basePoints = 250,
        ),
      ),
    objects =
      listOf(
        // بخش ۱: سالن ورودی کارخانه
        EscapeInteractiveObject(
          id = "ch5_obj_board_poly",
          zoneId = "ch5_zone_intake",
          title = "منشور استاندارد چندجمله‌ای",
          shortTag = "سرنخ چندجمله‌ای",
          kind = EscapeObjectKind.CLUE_BOARD,
          isoX = 0.14f,
          isoY = 0.22f,
          elevation = 0.34f,
          inspectDescription = "تفاوت √(x²) با چندجمله‌ای و قوانین توان حسابی.",
          clueRewardId = "ch5_clue_poly_def",
        ),
        EscapeInteractiveObject(
          id = "ch5_obj_belt_poly",
          zoneId = "ch5_zone_intake",
          title = "تسمه غربال چندجمله‌ای",
          shortTag = "قفل ۱ (چندجمله‌ای)",
          kind = EscapeObjectKind.CONVEYOR_PRESS,
          isoX = 0.44f,
          isoY = 0.28f,
          elevation = 0.25f,
          inspectDescription = "تفکیک عبارات چندجمله‌ای از رادیکال قدرمطلقی و توان منفی.",
          puzzleId = "p5_1_polynomial_validity",
          clueRewardId = "ch5_clue_balanced",
        ),
        EscapeInteractiveObject(
          id = "ch5_obj_scale_balanced",
          zoneId = "ch5_zone_intake",
          title = "ترازوی متعادل‌ساز P(x,y)",
          shortTag = "قفل ۲ (متعادل)",
          kind = EscapeObjectKind.SCALE_BALANCE,
          isoX = 0.72f,
          isoY = 0.78f,
          elevation = 0.20f,
          inspectDescription = "کالیبراسیون چندجمله‌ای متعادل با حذف x² و صفرکردن P(1,1).",
          puzzleId = "p5_2_balanced_polynomial",
          requiredSolvedPuzzleIds = setOf("p5_1_polynomial_validity"),
          lockedMessage = "ترازو قفل است! ابتدا قفل ۱ (تسمه غربال چندجمله‌ای) را حل کن.",
        ),
        EscapeInteractiveObject(
          id = "ch5_obj_chest_squares",
          zoneId = "ch5_zone_intake",
          title = "صندوقچه سه‌مربع کامل",
          shortTag = "قفل ۳ (مجموع مربعات)",
          kind = EscapeObjectKind.CIPHER_CHEST,
          isoX = 0.48f,
          isoY = 0.66f,
          elevation = 0.18f,
          inspectDescription = "قفل سه‌متغیره x² + y² + z²/4 − 4x + 6y − 3z + 22 = 0.",
          puzzleId = "p5_3_sum_of_squares_zero",
          requiredSolvedPuzzleIds = setOf("p5_2_balanced_polynomial"),
          lockedMessage = "صندوقچه بسته است! ابتدا قفل ۲ (ترازوی متعادل‌ساز) را حل کن.",
          clueRewardId = "ch5_clue_sum_squares",
          unlocksZoneId = "ch5_zone_press",
        ),
        EscapeInteractiveObject(
          id = "ch5_obj_door_press",
          zoneId = "ch5_zone_intake",
          title = "درِ بخش پرس اتحاد",
          shortTag = "در به بخش ۲",
          kind = EscapeObjectKind.ZONE_DOOR,
          isoX = 0.88f,
          isoY = 0.24f,
          elevation = 0.38f,
          inspectDescription = "ورودی بخش پرس مربع‌سازی و رادیکال دوتایی.",
          requiredSolvedPuzzleIds = setOf("p5_3_sum_of_squares_zero"),
          lockedMessage = "دروازه پرس قفل است! ابتدا قفل ۳ (مجموع مربعات) را بگشا.",
          targetZoneId = "ch5_zone_press",
        ),
        // بخش ۲: بخش پرس
        EscapeInteractiveObject(
          id = "ch5_obj_press_3ways",
          zoneId = "ch5_zone_press",
          title = "پرس مربع‌سازی سه‌راهی",
          shortTag = "قفل ۴ (مربع کامل)",
          kind = EscapeObjectKind.CONVEYOR_PRESS,
          isoX = 0.20f,
          isoY = 0.22f,
          elevation = 0.26f,
          inspectDescription = "یافتن تمام تک‌جمله‌ای‌های سازنده‌ی مربع کامل از x⁴ + 4x².",
          puzzleId = "p5_4_square_completion_3ways",
          clueRewardId = "ch5_clue_odd_coeffs",
        ),
        EscapeInteractiveObject(
          id = "ch5_obj_ledger_nested",
          zoneId = "ch5_zone_press",
          title = "میز ساده‌ساز √(a±b√c)",
          shortTag = "قفل ۵ (جذر اتحاد)",
          kind = EscapeObjectKind.DESK_LEDGER,
          isoX = 0.48f,
          isoY = 0.66f,
          elevation = 0.20f,
          inspectDescription = "گشودن رادیکال‌های دوتایی ۲۹−۱۲√۵ و ۱۹+۸√۳ با علامت درست.",
          puzzleId = "p5_5_nested_square_radical",
          requiredSolvedPuzzleIds = setOf("p5_4_square_completion_3ways"),
          lockedMessage = "میز پرس خاموش است! ابتدا قفل ۴ (پرس مربع‌سازی سه‌راهی) را حل کن.",
        ),
        EscapeInteractiveObject(
          id = "ch5_obj_machine_odd",
          zoneId = "ch5_zone_press",
          title = "شمارنده ضرایب توان فرد",
          shortTag = "قفل ۶ (ضرایب فرد)",
          kind = EscapeObjectKind.CODE_MACHINE,
          isoX = 0.72f,
          isoY = 0.80f,
          elevation = 0.22f,
          inspectDescription = "محاسبه مجموع ضرایب توان‌های فرد در مربع یک ده‌جمله‌ای.",
          puzzleId = "p5_6_poly_square_odd_coeffs",
          requiredSolvedPuzzleIds = setOf("p5_5_nested_square_radical"),
          lockedMessage = "شمارنده قفل است! ابتدا قفل ۵ (جذر اتحاد) را تکمیل کن.",
          unlocksZoneId = "ch5_zone_dispatch",
        ),
        EscapeInteractiveObject(
          id = "ch5_obj_door_dispatch",
          zoneId = "ch5_zone_press",
          title = "درِ سالن بسته‌بندی",
          shortTag = "در به بخش ۳",
          kind = EscapeObjectKind.ZONE_DOOR,
          isoX = 0.88f,
          isoY = 0.24f,
          elevation = 0.38f,
          inspectDescription = "گذرگاه به سالن پایانی تلسکوپی و نامعادله پارامتری.",
          requiredSolvedPuzzleIds = setOf("p5_6_poly_square_odd_coeffs"),
          lockedMessage = "در سالن پایانی بسته است! ابتدا قفل ۶ (ضرایب فرد) را حل کن.",
          targetZoneId = "ch5_zone_dispatch",
        ),
        // بخش ۳: بسته‌بندی و نامعادله
        EscapeInteractiveObject(
          id = "ch5_obj_board_tele",
          zoneId = "ch5_zone_dispatch",
          title = "تابلوی تلسکوپی مزدوج",
          shortTag = "سرنخ تلسکوپی",
          kind = EscapeObjectKind.CLUE_BOARD,
          isoX = 0.14f,
          isoY = 0.22f,
          elevation = 0.34f,
          inspectDescription = "راهبرد حذف جملات وسط در جمع کسرهای رادیکالی.",
          clueRewardId = "ch5_clue_telescoping",
        ),
        EscapeInteractiveObject(
          id = "ch5_obj_shelf_tele",
          zoneId = "ch5_zone_dispatch",
          title = "بسته ۹۹تایی مزدوج",
          shortTag = "قفل ۷ (جمع مزدوج)",
          kind = EscapeObjectKind.BOOKSHELF_LOCK,
          isoX = 0.60f,
          isoY = 0.72f,
          elevation = 0.34f,
          inspectDescription = "جمع تلسکوپی ۹۹ کسر متوالی از √۱ تا √۱۰۰.",
          puzzleId = "p5_7_telescoping_degree4",
          clueRewardId = "ch5_clue_param_ineq",
        ),
        EscapeInteractiveObject(
          id = "ch5_obj_exit_ch5",
          zoneId = "ch5_zone_dispatch",
          title = "دروازه نامعادله پارامتری",
          shortTag = "قفل نهایی (خروج)",
          kind = EscapeObjectKind.EXIT_GATE,
          isoX = 0.88f,
          isoY = 0.24f,
          elevation = 0.40f,
          inspectDescription = "آخرین شیر ایمنی کارخانه با نامعادله a²x > ax + 1.",
          puzzleId = "p5_8_parametric_inequality",
          requiredSolvedPuzzleIds = setOf("p5_7_telescoping_degree4"),
          lockedMessage = "دروازه خروجی قفل است! ابتدا قفل ۷ (زنجیره ۹۹تایی مزدوج) را حل کن.",
          isFinalExit = true,
        ),
      ),
  )

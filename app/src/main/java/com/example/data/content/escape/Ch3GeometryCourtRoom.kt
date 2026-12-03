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
import com.example.domain.model.GeometryTriangleSpec
import com.example.domain.model.GeometryTrianglesSpec
import com.example.domain.model.MathDiagramType
import com.example.domain.model.MathVisualDiagram

internal val chapter3GeometryCourtRoom: EscapeRoomDefinition =
  EscapeRoomDefinition(
    id = "room_ch3",
    chapterId = "math9_ch3",
    chapterNumber = 3,
    chapterTitle = "استدلال و اثبات در هندسه",
    roomTitle = "دادگاه هندسه (پرونده‌ی قضایای گمشده)",
    tagline = "رتبه‌بندی رئوس هم‌نهشتی، سفسطه ناصِر، خطوط کمکی و تله‌ی تشابه چندضلعی‌ها",
    storyIntro =
      "در تالار دادگاه هندسه، پرونده‌های متهمانی وجود دارد که از روی ظاهر شکل‌ها و بدون رعایت ترتیب رئوس یا خطوط کمکی معتبر رأی صادر کرده‌اند! در ۳ بخش دادگاه، استدلال‌های غلط را رد و با اثبات معتبر دروازه خروج را باز کن.",
    escapeVictoryStory =
      "قاضی قانع شد! با تفکیک تناظر رئوس در چهارضلعی، یافتن خطای پنهان سفسطه «همه مثلث‌ها متساوی‌الساقین‌اند»، محاسبه زاویه ۷۰°–۱۷۰°، چیدن اثبات میانه و بررسی نسبت ۱ به √۲ کاغذ A4، حکم آزادی از دادگاه هندسه امضا شد.",
    estimatedMinutes = 22,
    difficultyLabel = "استدلالی و اثباتی",
    isPlayable = true,
    visualTheme = EscapeRoomVisualTheme.GEOMETRY_COURT,
    badgeTitle = "دادستان برهان هندسی",
    badgeDescription = "تسلط بر هم‌نهشتی، کشف استدلال‌های سفسطه‌آمیز و تشابه در فصل ۳",
    zones =
      listOf(
        EscapeZone(
          id = "ch3_zone_lobby",
          orderIndex = 1,
          title = "بخش ۱: تالار پرونده‌های هم‌نهشتی",
          subtitle = "نقطه شروع · ترتیب رئوس و فرض‌های هم‌نهشتی",
          ambianceNote =
            "دفتر کل قضایا و پرونده‌های هم‌نهشتی مثلث‌ها در ورودی دادگاه باز هستند. از داده‌های قطعی و مثال نقض شروع کن.",
          floorThemeRole = "ENTRANCE",
          requiredSolvedPuzzleId = null,
          adjacentZoneIds = listOf("ch3_zone_tribunal"),
        ),
        EscapeZone(
          id = "ch3_zone_tribunal",
          orderIndex = 2,
          title = "بخش ۲: صحن دادرسی و خطوط کمکی",
          subtitle = "بازگشایی‌شده با قفل ۳ · چیدمان برهان و خطای سفسطه",
          ambianceNote =
            "در جایگاه شهود، خطاهای معروف منطقی مثل سفسطه ناصِر و استدلال خط کمکی در انتظار محکومیت یا تأیید تو هستند.",
          floorThemeRole = "LIBRARY",
          requiredSolvedPuzzleId = "p3_3_quad_angle_70_170",
          lockedReason = "ابتدا قفل ۳ (زاویه‌یابی چهارضلعی ۷۰° و ۱۷۰°) را در تالار اول حل کن.",
          adjacentZoneIds = listOf("ch3_zone_lobby", "ch3_zone_chamber"),
        ),
        EscapeZone(
          id = "ch3_zone_chamber",
          orderIndex = 3,
          title = "بخش ۳: اتاق حکم نهایی و تشابه",
          subtitle = "بازگشایی‌شده با قفل ۶ · استاندارد کاغذ و حکم تشابه",
          ambianceNote =
            "چندضلعی‌های فریبنده و ورق‌های کاغذ استاندارد ISO کنار درِ خروجی دادگاه چیده شده‌اند.",
          floorThemeRole = "OBSERVATORY",
          requiredSolvedPuzzleId = "p3_6_nasir_fallacy",
          lockedReason = "ابتدا سفسطه مشهور قفل ۶ (برهان جعلی مثلث متساوی‌الساقین) را رسوا کن.",
          adjacentZoneIds = listOf("ch3_zone_tribunal"),
        ),
      ),
    clues =
      listOf(
        EscapeClue(
          id = "ch3_clue_vertex_order",
          title = "مُهر تناظر رئوس",
          badgeLabel = "سرنخ ۱",
          storyText =
            "روی میز منشی دادگاه نوشته است: «در نوشتن △ABD ≅ △BCD جای تک‌تک حروف قضاوت است؛ راس اول به اول، دوم به دوم و سوم به سوم متناظر می‌شود!»",
          mathTip =
            "از △ABD ≅ △BCD نتیجه می‌شود AB = BC، BD = CD و AD = BD، نه لزوماً AB = AD!",
        ),
        EscapeClue(
          id = "ch3_clue_parallel_aux",
          title = "نقشه خط کمکی موازی و نیمساز",
          badgeLabel = "سرنخ ۲",
          storyText =
            "وقتی نیمسازِ یک زاویه با خطِ موازیِ ضلع برخورد می‌کند، همیشه یک مثلث متساوی‌الساقین تولید می‌شود!",
          mathTip =
            "در روش حل زاویه ۷۰°–۱۷۰° در چهارضلعی AB=BC=CD، خط کمکی از C موازی BA یا ساخت مثلث متساوی‌الاضلاع کلید گشایش است.",
        ),
        EscapeClue(
          id = "ch3_clue_median_ext",
          title = "راهبرد امتداد میانه به اندازه خودش",
          badgeLabel = "سرنخ ۳",
          storyText =
            "هر گاه در مسئله‌ای میانه AM داده شده ولی مثلث‌ها کنار هم قرار نگرفته‌اند، میانه را به اندازه خودش امتداد بده تا یک متوازی‌الاضلاع پنهان بسازی!",
          mathTip =
            "امتداد AM تا N به اندازه AM=MN باعث هم‌نهشتی △ABM ≅ △NCM به حالت (ض‌ز‌ض) با زوایای متقابل‌به‌رأس می‌شود.",
        ),
        EscapeClue(
          id = "ch3_clue_proof_gap",
          title = "عدسی بازبینی سفسطه شکل",
          badgeLabel = "سرنخ ۴",
          storyText =
            "یادداشت کارآگاه: «بسیاری از اثبات‌های جعلی هندسه تمام مراحل جبری‌شان درست است؛ خطا دقیقاً در رسم نادرستِ محل تقاطع داخل یا خارجِ مثلث رخ می‌دهد!»",
          mathTip =
            "در سفسطه مشهور «همه مثلث‌ها متساوی‌الساقین‌اند» محل برخورد نیمساز زاویه با عمودمنصف ضلعِ مقابل همیشه **خارج** از مثلث است و یکی از پای عمودها روی امتداد ضلع می‌افتد!",
        ),
        EscapeClue(
          id = "ch3_clue_similarity",
          title = "شرط دوگانه تشابه چندضلعی‌ها",
          badgeLabel = "سرنخ ۵",
          storyText =
            "فقط برای مثلث‌ها کافی است زاویه‌ها برابر یا اضلاع متناسب باشند؛ از چهارضلعی به بالا هر دو شرط هم‌زمان لازم‌اند!",
          mathTip =
            "مربع و مستطیل زوایای برابر (۹۰°) دارند اما متشابه نیستند؛ مربع و لوزی اضلاع متناسب دارند اما متشابه نیستند.",
        ),
        EscapeClue(
          id = "ch3_clue_iso_paper",
          title = "راز استاندارد کاغذ A4",
          badgeLabel = "سرنخ ۶",
          storyText =
            "هنگام تا کردن مستطیلی با اضلاع a < b از وسط ضلع بزرگ‌تر (b/2)، مستطیل کوچک‌تر تنها زمانی با اولی متشابه است که b/a = a/(b/2) باشد.",
          mathTip =
            "از تساوی b/a = 2a/b داریم b² = 2a² یعنی نسبت طول به عرض در تمام کاغذهای A0..A4 دقیقاً برابر √۲ است!",
        ),
      ),
    puzzles =
      listOf(
        EscapePuzzle(
          id = "p3_1_congruence_vertex_order",
          title = "قفل ۱: تناظر دقیق رئوس",
          subtitle = "استخراج تساوی‌های قطعی از △ABD ≅ △BCD",
          difficultyTierLabel = "متوسط",
          storyPrompt =
            "در پرونده اول آمده که در چهارضلعی ABCD دو مثلث هم‌نهشتِ △ABD ≅ △BCD تشکیل شده‌اند. کدام تساوی‌ها **همیشه و در هر چهارضلعی با این شرط** قطعاً برقرارند؟",
          mathQuestion =
            "می‌دانیم △ABD ≅ △BCD است. کدام گزاره‌های زیر **قطعاً درست** هستند؟ (همه موارد حتمی را انتخاب کن)",
          inputType = EscapePuzzleInputType.MULTI_SELECT,
          options =
            listOf(
              EscapePuzzleOption("opt_c1", "AB = BC"),
              EscapePuzzleOption("opt_c2", "∠ADB = ∠BDC"),
              EscapePuzzleOption(
                "opt_c3",
                "AB = AD",
                wrongFeedback = "نادرست! در تناظر A↔B ، B↔C ، D↔D ضلع AB متناظر BC است و AD متناظر BD؛ هیچ اجباری نیست AB برابر AD باشد.",
              ),
              EscapePuzzleOption("opt_c4", "AD = BD"),
              EscapePuzzleOption(
                "opt_c5",
                "چهارضلعی ABCD حتماً متوازی‌الاضلاع است",
                wrongFeedback = "مثال نقض: در مثلث متساوی‌الاضلاع یا چهارضلعی کاغذپَرانی که BD = AD = CD باشد، لزوماً AB با CD موازی نیست!",
              ),
            ),
          correctOptionIds = setOf("opt_c1", "opt_c2", "opt_c4"),
          hints =
            listOf(
              "ترتیب حروف △ABD ≅ △BCD را زیر هم بنویس: راس اول A با B، راس دوم B با C و راس سوم D با D متناظر است.",
              "حواست به ضلع سوم باشد: ضلع AD (حرف اول و سوم مثلث چپ) متناظر با BD (حرف اول و سوم مثلث راست) است!",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: از نوشتار △ABD ≅ △BCD تناظر رئوس چنین است: A↔B ، B↔C ، D↔D.",
              "گام ۲: اضلاع متناظر برابرند: AB = BC (اول-دوم)، BD = CD (دوم-سوم) و AD = BD (اول-سوم).",
              "گام ۳: زوایای متناظر در حرف سوم: ∠ADB = ∠BDC قطعاً برابرند.",
              "گام ۴: با وجود AD = BD = CD، اندازه‌ی AB = BC می‌تواند متفاوت باشد (کافی است مثلث BDC متساوی‌الساقین با قاعده متفاوت از BD نباشد)؛ بنابراین AB = AD یا متوازی‌الاضلاع بودن الزامی ندارد.",
            ),
          misconceptionSummary =
            "اشتباه رایج: حدس زدن تساوی اضلاع از روی ظاهر چهارضلعی به جای خواندن ترتیب دقیق حروف در هم‌نهشتی.",
          conceptTag = "تناظر رئوس در هم‌نهشتی مثلث‌ها",
          basePoints = 160,
          diagram =
            MathVisualDiagram(
              id = "ch3_diag_vert",
              type = MathDiagramType.GEOMETRIC_TRIANGLES,
              title = "تناظر رئوس در △ABD ≅ △BCD",
              geometrySpec =
                GeometryTrianglesSpec(
                  firstTriangle = GeometryTriangleSpec("△ABD (A↔B , B↔C , D↔D)"),
                  secondTriangle = GeometryTriangleSpec("△BCD"),
                  relationLabel = "AB = BC و AD = BD = CD",
                ),
            ),
        ),
        EscapePuzzle(
          id = "p3_2_incenter_parallel",
          title = "قفل ۲: خط موازی و دو نیمساز",
          subtitle = "استفاده از خاصیت نیمساز و خط موازی",
          difficultyTierLabel = "متوسط",
          storyPrompt =
            "در پرونده‌ی مهندسی دادگاه، خطِ DE از محل تقاطعِ دو نیمساز (تشویق‌شده با اضلاع AB و AC) به موازاتِ ضلع BC کشیده شده است.",
          mathQuestion =
            "در مثلث ABC، نیمسازهای زاویه‌های B و C همدیگر را در نقطه‌ی I قطع می‌کنند.\nاز I خطی موازیِ ضلع BC رسم می‌کنیم تا AB را در D و AC را در E قطع کند.\nاگر طول BD = ۵ و طول CE = ۷ باشد، طول کل پاره خط DE کدام است؟",
          inputType = EscapePuzzleInputType.NUMERIC_INPUT,
          expectedNumericAnswer = 12,
          numericUnitLabel = "واحد",
          numericMisconceptionHints =
            mapOf(
              2 to "چرا ۷ − ۵ = ۲ گرفتی؟ نقطه I بین D و E قرار دارد و DE = DI + IE است نه تفاضل آن‌ها!",
              6 to "نصفِ مجموعِ دو ضلع در اینجا به کار نمی‌آید؛ چون DE برابر جمع مستقیم دو ساق DI + IE است.",
              35 to "حاصل‌ضربِ ۵ و ۷ نیست! هر یک از مثلث‌های BDI و CEI متساوی‌الساقین هستند.",
            ),
          hints =
            listOf(
              "از موازی بودن DE با BC و خط مورب BI استفاده کن: زوایای متناوب (Z شکل) با هم برابرند!",
              "چون ∠DIB = ∠IBC و ∠IBC = ∠DBI (نیمساز)، مثلث BDI متساوی‌الساقین است؛ پس DI = BD = ۵!",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: چون DE ∥ BC و BI مورب است، زاویه‌های متناوب داخلی برابرند: ∠DIB = ∠IBC.",
              "گام ۲: از سوی دیگر BI نیمساز زاویه B است؛ پس ∠DBI = ∠IBC ⇒ ∠DIB = ∠DBI.",
              "گام ۳: بنابراین مثلث BDI متساوی‌الساقین است و داریم DI = BD = ۵.",
              "گام ۴: به طور مشابه در مثلث CEI داریم ∠EIC = ∠ICB = ∠ECI ⇒ IE = CE = ۷.",
              "گام ۵: چون I روی پاره خط DE است، DE = DI + IE = ۵ + ۷ = ۱۲.",
            ),
          misconceptionSummary =
            "اشتباه رایج: تلاش برای یافتن تشابه با ضلع BC در حالی که ضلع BC اصلاً داده نشده و کلید مسئله مثلث‌های متساوی‌الساقین است.",
          conceptTag = "خطوط موازی، نیمساز و مثلث متساوی‌الساقین",
          basePoints = 165,
        ),
        EscapePuzzle(
          id = "p3_3_quad_angle_70_170",
          title = "قفل ۳: معمای چهارضلعی ۷۰° و ۱۷۰°",
          subtitle = "رسم خط کمکی در چهارضلعی با ۳ ضلع مساوی",
          difficultyTierLabel = "پیشرفته و ترکیبی",
          storyPrompt =
            "پرونده سنگین بایگانی! قاضی می‌گوید اگر در چهارضلعی محدب ABCD سه ضلع متوالی برابر باشند (AB = BC = CD) و زاویه‌های B و C معلوم باشند، زاویه A به‌طور یکتا تعیین می‌شود.",
          mathQuestion =
            "در چهارضلعی محدب ABCD داریم AB = BC = CD و زاویه‌های ∠B = ۷۰° و ∠C = ۱۷۰° است.\nاندازه زاویه ∠BAD (زاویه داخلی در رأس A) چند درجه است؟",
          inputType = EscapePuzzleInputType.NUMERIC_INPUT,
          expectedNumericAnswer = 85,
          numericUnitLabel = "درجه",
          numericMisconceptionHints =
            mapOf(
              55 to "۵۵° فقط زاویه ∠BAC در مثلث متساوی‌الساقین ABC است؛ ولی بخش دیگری از زاویه A داخل مثلث ACD قرار دارد که باید جمع شود (۵۵° + ۳۰° = ۸۵°)!",
              65 to "۶۵° مکمل زاویه ۱۱۵° در مثلث ACD می‌شد اگر CD=CA بود، اما اینجا دو زاویه مجهول دیگر با هم جمع می‌شوند؛ خط کمکی مثلث متساوی‌الاضلاع یا موازی بکش.",
              120 to "مجموع چهار زاویه ۳۶۰° است پس A + D = 120°، اما زاویه D برابر ۳۵° است نه نصف ۱۲۰°!",
              95 to "مقدار ۹۵° با زوایای داخلی مثلث‌های کمکی هم‌خوانی ندارد؛ با رسم مثلث متساوی‌الاضلاع یا لوزی کمکی روی ضلع BC می‌بینیم ∠EAD = ۲۵° و از زاویه ۱۱۰° کم می‌شود: ۱۱۰° − ۲۵° = ۸۵°.",
            ),
          hints =
            listOf(
              "قطر AC را رسم کن: در مثلث متساوی‌الساقین ABC (که AB = BC و ∠B = ۷۰°)، زاویه‌های ∠BAC و ∠BCA هر دو ۵۵° هستند و پس ∠ACD = ۱۷۰° − ۵۵° = ۱۱۵°.",
              "یک راه شاهکار (خط کمکی بیرون/درون): در داخل/بیرون مثلث به ضلع AB = BC نقطه‌ی E را طوری بساز که ABCE متوازی‌الاضلاع شود (CE ∥ BA و CE = BA = BC = CD)؛ آنگاه ∠ECD = ۱۷۰° − ۱۱۰° = ۶۰° و مثلث ECD متساوی‌الاضلاع می‌شود!",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: نقطه‌ی E را طوری انتخاب می‌کنیم که چهارضلعی ABCE یک متوازی‌الاضلاع (و چون AB = BC، یک لوزی) باشد.",
              "گام ۲: در این لوزی، ∠BAE = ∠BCE = ۱۸۰° − ۷۰° = ۱۱۰°، ∠AEC = ۷۰° و CE = AE = AB = BC = CD است.",
              "گام ۳: از اینجا ∠ECD = ∠BCD − ∠BCE = ۱۷۰° − ۱۱۰° = ۶۰° به دست می‌آید.",
              "گام ۴: چون CE = CD و زاویه بینشان ۶۰° است، مثلث ECD متساوی‌الاضلاع است؛ پس ED = CE = AE و در جهت محدبِ چندضلعی داریم ∠AED = ∠AEC + ∠CED = ۷۰° + ۶۰° = ۱۳۰°.",
              "گام ۵: در مثلث متساوی‌الساقین AED داریم ∠EAD = (۱۸۰° − ۱۳۰°)/۲ = ۲۵°؛ بنابراین ∠BAD = ∠BAE − ∠EAD = ۱۱۰° − ۲۵° = ۸۵°.",
            ),
          misconceptionSummary =
            "اشتباه رایج: پنداشتن اینکه AC = CD است یا گرفتن تقارن زاویه A و D (۶۰° هر کدام) در نبود اطلاعات برابر.",
          conceptTag = "حل مسئله هندسی با خط کمکی لوزی و مثلث متساوی‌الاضلاع",
          basePoints = 250,
        ),
        EscapePuzzle(
          id = "p3_4_median_proof_order",
          title = "قفل ۴: چیدمان برهان امتداد میانه",
          subtitle = "ترتیب منطقی اثبات قضیه مقایسه میانه با نیم‌مجموع اضلاع",
          difficultyTierLabel = "سخت",
          storyPrompt =
            "منشی دادگاه برگه‌های اثبات قضیه «در هر مثلث ABC، میانه AM از نصف مجموع دو ضلع مجاورش کوچک‌تر است (AM < (AB+AC)/2)» را روی زمین ریخته است! مراحل برهان را از گام ۱ تا ۴ مرتب کن.",
          mathQuestion =
            "چهار مرحله زیر را برای اثبات اینکه AM < (AB + AC)/2 است به ترتیب صحیح منطقی بچین (۱=آغاز، ۴=نتیجه پایانی):",
          inputType = EscapePuzzleInputType.ORDERING,
          options =
            listOf(
              EscapePuzzleOption(
                "ord_p3",
                "هم‌نهشتی △ABM ≅ △NCM به حالت (ض‌ز‌ض) ← پس AB = NC",
                wrongFeedback = "قبل از حکم هم‌نهشتی باید حتماً خط کمکی N را تعریف و امتداد داده باشی!",
              ),
              EscapePuzzleOption(
                "ord_p1",
                "امتداد میانه AM تا نقطه N به اندازه AM = MN و وصل N به C",
                wrongFeedback = "هر برهانی که از نقطه کمکی استفاده می‌کند باید با تعریف همان خط کمکی شروع شود!",
              ),
              EscapePuzzleOption(
                "ord_p4",
                "اعمال نامساوی مثلث در △ANC: چون AN < AC + NC پس 2AM < AC + AB ⇒ حکم",
                wrongFeedback = "نامساوی مثلث آخرین گام برای نتیجه‌گیری حکم پس از اثبات AB = NC است.",
              ),
              EscapePuzzleOption(
                "ord_p2",
                "بررسی تساوی‌های BM = CM (میانه)، AM = MN (ساخت) و زوایای متقابل‌به‌رأس در M",
                wrongFeedback = "فهرست کردن سه شرط مساویِ دو ضلع و زاویه بین باید بلافاصله قبل از حکم هم‌نهشتی بیاید.",
              ),
            ),
          orderingTargetIds = listOf("ord_p1", "ord_p2", "ord_p3", "ord_p4"),
          hints =
            listOf(
              "اول باید نقطه کمکی N تعریف شود، سپس سه شرطِ (ضلع - زاویه - ضلع) فهرست گردند.",
              "بعد از اعلام هم‌نهشتی و نتیجه گرفتن AB = NC، در مثلث ANC از نامساوی مثلثی AN < AC + CN نتیجه می‌گیریم.",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: امتداد میانه AM به اندازه خودش تا N (AM = MN) و رسم NC.",
              "گام ۲: بیان فرض‌ها: BM = CM (تعریف میانه)، AM = MN و ∠AMB = ∠NMC (متقابل به رأس).",
              "گام ۳: استنتاج هم‌نهشتی △ABM ≅ △NCM (ض‌ز‌ض) و در نتیجه AB = NC.",
              "گام ۴: در مثلث ANC داریم AN < AC + NC که با جایگذاری AN = 2AM و NC = AB حکم به دست می‌آید.",
            ),
          misconceptionSummary =
            "اشتباه رایج: جابه‌جا کردن حکم هم‌نهشتی با شرایط آن یا استناد به نامساوی مثلث پیش از ثابت کردن برابری NC = AB.",
          conceptTag = "ساختار برهان استنتاجی و امتداد میانه",
          basePoints = 180,
        ),
        EscapePuzzle(
          id = "p3_5_orthocenter_altitude",
          title = "قفل ۵: زاویه‌یابی ارتفاع‌ها و نیم‌دایره",
          subtitle = "استفاده از مثلث‌های قائم‌الزاویه در ارتفاع و زاویه متمم",
          difficultyTierLabel = "سخت",
          storyPrompt =
            "در پرونده‌ی مهندسی سازه، ارتفاع‌های AD و BE در مثلث حاده ABC کشیده شده‌اند تا به محل تلاقی H برسند.",
          mathQuestion =
            "در مثلث حاده‌الزاویه ABC، دو ارتفاع AD (بر ضلع BC) و BE (بر ضلع AC) همدیگر را در نقطه H قطع می‌کنند.\nاگر بدانیم ∠BAC = ۵۵° و ∠ABC = ۷۵° است، زاویه حاده‌ی بین دو ارتفاع یعنی ∠AHE چند درجه است؟",
          inputType = EscapePuzzleInputType.NUMERIC_INPUT,
          expectedNumericAnswer = 50,
          numericUnitLabel = "درجه",
          numericMisconceptionHints =
            mapOf(
              130 to "عدد ۱۳۰° زاویه منفرجه ∠DHE (یا ∠AHB) است! سؤال زاویه حاده‌ی ∠AHE را خواسته که مکمل ۱۳۰° است.",
              55 to "۵۵° زاویه رأس A است، نه زاویه محل برخورد ارتفاع‌ها! در چهارضلعی CDHE زاویه C چقدر است؟",
              15 to "احتمالاً فقط متمم ۷۵° را حساب کردی و یادت رفت زاویه رأس C = ۵۰° را به چهارضلعی CDHE یا مثلث AHE ربط بدهی.",
              35 to "زاویه ۳۵° متمم ۵۵° نیست و به پاسخ ربطی ندارد؛ در مثلث قائم‌الزاویه AEH باید متممِ ∠EAH = ۴۰° را به دست آوری که ۵۰° می‌شود.",
            ),
          hints =
            listOf(
              "ابتدا سومین زاویه مثلث یعنی ∠C را پیدا کن: ۱۸۰° − (۵۵° + ۷۵°) = ۵۰°.",
              "در چهارضلعی CDHE دو زاویه D و E هر دو ۹۰° هستند! یا ساده‌تر: در مثلث قائم‌الزاویه AEH مقدار ∠EAH = ۹۰° − ۵۰° = ۴۰° است؛ پس ∠AHE چقدر است؟",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: در مثلث ABC مجموع زوایا ۱۸۰° است؛ پس ∠C = ۱۸۰° − (۵۵° + ۷۵°) = ۵۰°.",
              "گام ۲: در مثلث قائم‌الزاویه ADC داریم ∠DAC = ۹۰° − ∠C = ۹۰° − ۵۰° = ۴۰°.",
              "گام ۳: در مثلث قائم‌الزاویه AEH نیز ∠AEH = ۹۰° و ∠EAH = ۴۰° است؛ پس ∠AHE = ۹۰° − ۴۰° = ۵۰°.",
              "گام ۴ (راه سریع): در چهارضلعی CDHE زاویه‌های D و E قائمه (۹۰°) هستند، پس ∠DHE = ۱۸۰° − ۵۰° = ۱۳۰° و مکمل آن ∠AHE = ۵۰°.",
            ),
          misconceptionSummary =
            "اشتباه رایج: گزارش زاویه منفرجه ۱۳۰° به جای زاویه حاده ۵۰° یا اشتباه در تعیین زاویه متمم در مثلث قائم‌الزاویه.",
          conceptTag = "ارتفاع‌ها و جمع زوایای مثلث",
          basePoints = 190,
        ),
        EscapePuzzle(
          id = "p3_6_nasir_fallacy",
          title = "قفل ۶: رسواکردن سفسطه ناصِر",
          subtitle = "کشف خطای پنهان در اثبات جعلی «همه مثلث‌ها متساوی‌الساقین‌اند»",
          difficultyTierLabel = "پیشرفته و ترکیبی",
          storyPrompt =
            "شاگردی به نام ناصِر ادعا کرده ثابت می‌کند هر مثلث ABC متساوی‌الساقین است! کل مراحلِ نوشته‌شده‌اش ظاهراً بی‌نقص است، اما یکی از فرض‌های ترسیمی او روی شکل غیرممکن است. دقیقاً کدام بخشِ استدلال ناصِر خطای اصلی است؟",
          mathQuestion =
            "در استدلال ناصِر برای مثلث ABC (با AB ≠ AC):\n۱) نیمساز زاویه A و عمودمنصفِ BC در نقطه O تلاقی می‌کنند؛\n۲) از O عمودهای OE و OF را بر دو ضلع AB و AC می‌زنیم ⇒ △AOE ≅ △AOF و △OBE ≅ △OCF؛\n۳) او می‌نویسد: «چون AE = AF و BE = CF، پس AB = AE + BE = AF + CF = AC!»\nکدام جمله، خطای ریشه‌ای و واقعیِ این سفسطه را افشا می‌کند؟",
          inputType = EscapePuzzleInputType.SINGLE_CHOICE,
          options =
            listOf(
              EscapePuzzleOption("opt_n1", "نقطه O همیشه بیرون مثلث است و دقیقاً یکی از پای عمودهای E یا F روی امتداد ضلع می‌افتد؛ بنابراین یکی جمع (+) و دیگری تفریق (−) می‌شود"),
              EscapePuzzleOption(
                "opt_n2",
                "نیمساز زاویه A و عمودمنصف ضلع مقابل BC اگر AB ≠ AC باشد اصلاً همدیگر را قطع نمی‌کنند و همیشه موازی‌اند",
                wrongFeedback = "نادرست! وقتی AB ≠ AC باشد نیمساز و عمودمنصف هرگز موازی نیستند و دقیقاً روی کمان دایره محیطی در بیرون مثلث هم‌رس می‌شوند.",
              ),
              EscapePuzzleOption(
                "opt_n3",
                "هم‌نهشتی △AOE ≅ △AOF غلط است چون وتر مشترک OA کافی نیست و حالت هم‌نهشتی برقرار نمی‌شود",
                wrongFeedback = "اتفاقاً هر دو مثلث قائم‌الزاویه با وتر مشترک OA و زاویه حاده مساوی (نیمساز) کاملاً هم‌نهشتند (حالت وَتر و یک زاویه تند)!",
              ),
              EscapePuzzleOption(
                "opt_n4",
                "هر دو نقطه E و F حتماً داخل مثلث روی دو ضلع می‌افتند، اما OE با OF برابر نیست",
                wrongFeedback = "به علت قرارگیری O روی نیمساز زاویه A، فاصله آن از دو ضلع همواره برابر است (OE = OF) و هر دو روی ضلع نمی‌افتند!",
              ),
            ),
          correctOptionIds = setOf("opt_n1"),
          hints =
            listOf(
              "هر دو هم‌نهشتی (△AOE ≅ △AOF و △OBE ≅ △OCF) از نظر جبری و قوانین هم‌نهشتی ۱۰۰٪ صحیح‌اند! پس خطا فقط در رابطه بین پاره‌خط‌هاست.",
              "نقطه تقاطع نیمساز و عمودمنصف روی وسط کمان BC در دایره محیطی (خارج از مثلث) است: یک پای عمود داخل ضلع و پای عمود دیگر روی امتداد ضلع می‌افتد!",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: در هر مثلث غیرمتساوی‌الساقین (مثلاً AB > AC)، نقطه تقاطع نیمسازِ A و عمودمنصفِ BC یعنی O قطعاً در **بیرون** مثلث و روی دایره محیطی قرار می‌گیرد.",
              "گام ۲: از بررسی زاویه‌ها، یکی از عمودها (بر ضلع بزرگ‌تر AB) در داخل پاره خط AB فرود می‌آید (E بین A و B: پس AB = AE + EB)،",
              "گام ۳: اما عمود بر ضلع کوچک‌تر AC بیرون از پاره خط AC و روی امتداد آن فرود می‌آید (C بین A و F: پس AC = AF − FC)!",
              "گام ۴: چون AE = AF و BE = CF داریم، دیگر AE + BE برابر AF − CF نیست و سفسطه فرو می‌ریزد.",
            ),
          misconceptionSummary =
            "اشتباه رایج: گمان بردن به غلط بودنِ هم‌نهشتی‌ها در سفسطه ناصِر، در حالی که خطا ناشی از اتکای کورکورانه به شکل رسم‌شده (تلاقی درونی) است.",
          conceptTag = "کشف خطای هندسی و سفسطه رسم",
          basePoints = 220,
        ),
        EscapePuzzle(
          id = "p3_7_similarity_counterexample",
          title = "قفل ۷: دادگاه تعریف تشابه",
          subtitle = "تشخیص مثال نقض برای تشابه چندضلعی‌های با n > 3",
          difficultyTierLabel = "سخت",
          storyPrompt =
            "شهرام در دادگاه ادعا کرده: «برای متشابه‌بودن دو شش‌ضلعی محدب، کافی است تمام زاویه‌های متناظرشان برابر باشند (مثل مثلث)!» یا برعکس «فقط تناسب اضلاع کافی است».",
          mathQuestion =
            "در مورد تشابه دو شکل هندسی، کدام جمله‌ها **درست** هستند؟ (تمام موارد صحیح را انتخاب کن)",
          inputType = EscapePuzzleInputType.MULTI_SELECT,
          options =
            listOf(
              EscapePuzzleOption("opt_s1", "دو مستطیل با نسبت اضلاع متفاوت، تمام زاویه‌هایشان ۹۰° و برابر است ولی متشابه نیستند"),
              EscapePuzzleOption("opt_s2", "دو لوزی با زاویه‌های ۶۰° و ۷۰° اضلاع متناظرشان متناسب است ولی متشابه نیستند"),
              EscapePuzzleOption(
                "opt_s3",
                "اگر دو پنج‌ضلعی هر دو منتظم باشند، ممکن است متشابه نباشند",
                wrongFeedback = "هر دو پنج‌ضلعی منتظم تمام زاویه‌هایشان ۱۰۸° و تمام اضلاعشان متناظر به نسبت یکسان k است؛ پس **همواره** متشابه‌اند!",
              ),
              EscapePuzzleOption("opt_s4", "برای اثبات تشابه دو مثلث، برابری دو زاویه متناظر (AA) به‌تنهایی کافی است"),
            ),
          correctOptionIds = setOf("opt_s1", "opt_s2", "opt_s4"),
          hints =
            listOf(
              "دو شرط لازم برای تشابه چندضلعی‌ها: هم برابری زاویه‌ها و هم تناسب اضلاع؛ مگر در مثلث که یکی دیگری را نتیجه می‌دهد.",
              "در پنج‌ضلعی منتظم همه زاویه‌ها ثابت (۱۰۸°) و همه ضلع‌های هر شکل با هم مساوی‌اند؛ پس نسبت دو پنج‌ضلعی منتظم همیشه برقرار است.",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: مستطیل‌های ۱×۲ و ۱×۳ تمام زاویه‌هایشان ۹۰° است اما ۱/۱ ≠ ۲/۳، پس فقط برابری زوایا برای n≥۴ کافی نیست.",
              "گام ۲: لوزی‌های با ضلع ۱ و زاویه‌های تند ۶۰° و ۷۰° نسبت ضلعِ ۱ به ۱ دارند ولی زاویه‌هایشان برابر نیست، پس فقط تناسب اضلاع کافی نیست.",
              "گام ۳: تمام چندضلعی‌های منتظمِ هم‌تعداد ضلع همیشه متشابه‌اند (پس گزینه ۳ نادرست است).",
              "گام ۴: در مثلث، حالت تشابه دو زاویه (AA) همیشه باعث تناسب اضلاع هم می‌شود و کافی است.",
            ),
          misconceptionSummary =
            "اشتباه رایج: تعمیم قانون مثلث (کفایتِ AA یا SSS به تنهایی) به چهارضلعی‌ها و چندضلعی‌های بالاتر.",
          conceptTag = "شرایط تشابه چندضلعی‌ها و مثال نقض",
          basePoints = 195,
        ),
        EscapePuzzle(
          id = "p3_8_iso_a4_ratio",
          title = "قفل نهایی: راز ورق کاغذ A4",
          subtitle = "کاربرد تشابه در استاندارد جهانی ابعاد کاغذ (ISO 216)",
          difficultyTierLabel = "پیشرفته و ترکیبی",
          storyPrompt =
            "روی دروازه خروج، دستگاه برش کاغذ قرار دارد. اگر یک برگه کاغذ را از وسط ضلع بزرگ‌ترش نصف کنیم، باید شکل نصف‌شده دقیقاً با شکل اصلی متشابه باشد تا نسبت ابعاد به هم نخورد!",
          mathQuestion =
            "یک برگه مستطیل‌شکل به طول b و عرض a داریم که با بریدن آن از وسط طول (تبدیل به دو مستطیل کوچک‌تر با اضلاع a و b/2)، هر برگه جدید با برگه اصلی **متشابه** است.\nدر خانه‌های خالی زیر استدلال و نسبت ابعاد استاندارد ورق A4 را تکمیل کن:",
          inputType = EscapePuzzleInputType.MULTI_BLANK,
          blankSlots =
            listOf(
              EscapeBlankSlot(
                id = "a4_slot1",
                prompt = "تناسب بین طول به عرض در ورق بزرگ و ورق نصف‌شده کدام است؟",
                choices =
                  listOf(
                    EscapePuzzleOption("c1_ok", "b / a = a / (b/2)"),
                    EscapePuzzleOption(
                      "c1_bad1",
                      "b / a = (b/2) / a",
                      wrongFeedback = "در مستطیل جدید، ضلع بزرگ‌تر a و ضلع کوچک‌تر b/2 است! نباید b/2 را در صورت بگذاری.",
                    ),
                    EscapePuzzleOption(
                      "c1_bad2",
                      "a · b = a · (b/2)",
                      wrongFeedback = "تشابه یعنی برابری نسبت اضلاع متناظر نه برابری مساحت‌ها!",
                    ),
                  ),
                correctChoiceId = "c1_ok",
              ),
              EscapeBlankSlot(
                id = "a4_slot2",
                prompt = "با طرفین‌وسطین، نسبت دقیق b / a کدام عدد است؟",
                choices =
                  listOf(
                    EscapePuzzleOption("c2_ok", "√۲"),
                    EscapePuzzleOption(
                      "c2_bad1",
                      "۲",
                      wrongFeedback = "از b² = 2a² جذر می‌گیریم و به b/a = √۲ می‌رسیم نه ۲!",
                    ),
                    EscapePuzzleOption(
                      "c2_bad2",
                      "۳/۲",
                      wrongFeedback = "اگر ۳/۲ بود آنگاه ۹/۴ برابر ۲ نمی‌شد!",
                    ),
                  ),
                correctChoiceId = "c2_ok",
              ),
              EscapeBlankSlot(
                id = "a4_slot3",
                prompt = "اگر مساحت کاغذ A0 دقیقاً ۱ مترمربع باشد و A1 تا A4 هر بار نصف شوند، مساحت یک برگ A4 چند بخش از A0 است؟",
                choices =
                  listOf(
                    EscapePuzzleOption("c3_ok", "۱/۱۶ مترمربع"),
                    EscapePuzzleOption(
                      "c3_bad1",
                      "۱/۸ مترمربع",
                      wrongFeedback = "از A0 به A4 چهار بار نصف کردن داریم: A1=۱/۲، A2=۱/۴، A3=۱/۸ و A4=۱/۱۶!",
                    ),
                    EscapePuzzleOption(
                      "c3_bad2",
                      "۱/۴ مترمربع",
                      wrongFeedback = "هر مرحله شماره، کاغذ را به نصف می‌بُرَد (توان ۲^۴ = ۱۶).",
                    ),
                  ),
                correctChoiceId = "c3_ok",
              ),
            ),
          hints =
            listOf(
              "توجه کن که چون b > a و پس از نصف شدن طولِ جدیدِ برگه همان a است، پس بزرگ به کوچک در برگه جدید می‌شود a به (b/2).",
              "هر شماره‌ی بعدی از سری A نصف شماره‌ی قبلی است (۴ مرحله نصف شدن از A0 تا A4).",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: در ورق اصلی نسبت بزرگ به کوچک b/a و در نیمه‌ی آن بزرگ به کوچک برابر a/(b/2) است.",
              "گام ۲: از تساوی b/a = 2a/b داریم b² = 2a² ⇒ b/a = √2 (نسبت طلایی استاندارد ISO 216).",
              "گام ۳: با چهار بار نصف کردن پیاپی از A0 به A1 ← A2 ← A3 ← A4 می‌رسیم، پس مساحت A4 برابر (۱/۲)⁴ = ۱/۱۶ مترمربع است.",
            ),
          misconceptionSummary =
            "اشتباه رایج: نوشتن تناسب برعکس (b/2 به a) در مستطیل جدید به جای تشخیص اینکه عرضِ قبلی (a) اکنون طولِ جدید شده است.",
          conceptTag = "کاربرد تشابه و استاندارد ISO 216",
          basePoints = 240,
        ),
      ),
    objects =
      listOf(
        // بخش ۱: تالار پرونده‌های هم‌نهشتی
        EscapeInteractiveObject(
          id = "ch3_obj_board_vert",
          zoneId = "ch3_zone_lobby",
          title = "منشور منشی دادگاه",
          shortTag = "سرنخ تناظر",
          kind = EscapeObjectKind.CLUE_BOARD,
          isoX = 0.14f,
          isoY = 0.22f,
          elevation = 0.34f,
          inspectDescription = "لوح یادآوری اهمیت ترتیب حروف در هم‌نهشتی مثلث‌ها.",
          clueRewardId = "ch3_clue_vertex_order",
        ),
        EscapeInteractiveObject(
          id = "ch3_obj_bench_vert",
          zoneId = "ch3_zone_lobby",
          title = "میز پرونده تناظر رئوس",
          shortTag = "قفل ۱ (رئوس)",
          kind = EscapeObjectKind.GEOMETRY_BENCH,
          isoX = 0.44f,
          isoY = 0.28f,
          elevation = 0.25f,
          inspectDescription = "پرونده △ABD ≅ △BCD برای استخراج احکام حتمی.",
          puzzleId = "p3_1_congruence_vertex_order",
          clueRewardId = "ch3_clue_parallel_aux",
        ),
        EscapeInteractiveObject(
          id = "ch3_obj_chest_parallel",
          zoneId = "ch3_zone_lobby",
          title = "صندوقچه دو نیمساز",
          shortTag = "قفل ۲ (نیمساز)",
          kind = EscapeObjectKind.CIPHER_CHEST,
          isoX = 0.72f,
          isoY = 0.80f,
          elevation = 0.18f,
          inspectDescription = "طرح مثلثی با دو نیمساز متقاطع روی خط موازی.",
          puzzleId = "p3_2_incenter_parallel",
          requiredSolvedPuzzleIds = setOf("p3_1_congruence_vertex_order"),
          lockedMessage = "صندوقچه قفل است! ابتدا قفل ۱ (میز تناظر رئوس) را حل کن.",
        ),
        EscapeInteractiveObject(
          id = "ch3_obj_desk_70_170",
          zoneId = "ch3_zone_lobby",
          title = "میز برهان ۷۰°–۱۷۰°",
          shortTag = "قفل ۳ (۷۰°–۱۷۰°)",
          kind = EscapeObjectKind.DESK_LEDGER,
          isoX = 0.48f,
          isoY = 0.68f,
          elevation = 0.20f,
          inspectDescription = "پرونده معمای چهارضلعی محدب با سه ضلع مساوی.",
          puzzleId = "p3_3_quad_angle_70_170",
          requiredSolvedPuzzleIds = setOf("p3_2_incenter_parallel"),
          lockedMessage = "بند چرمی پرونده بسته است! ابتدا قفل ۲ (صندوقچه دو نیمساز) را باز کن.",
          unlocksZoneId = "ch3_zone_tribunal",
        ),
        EscapeInteractiveObject(
          id = "ch3_obj_door_tribunal",
          zoneId = "ch3_zone_lobby",
          title = "درِ صحن دادرسی",
          shortTag = "در به بخش ۲",
          kind = EscapeObjectKind.ZONE_DOOR,
          isoX = 0.88f,
          isoY = 0.24f,
          elevation = 0.38f,
          inspectDescription = "درِ چوبی بزرگ به سمت صحن استدلال و خطوط کمکی.",
          requiredSolvedPuzzleIds = setOf("p3_3_quad_angle_70_170"),
          lockedMessage = "درِ صحن بسته است! ابتدا قفل ۳ (چهارضلعی ۷۰°–۱۷۰°) را باز کن.",
          targetZoneId = "ch3_zone_tribunal",
        ),
        // بخش ۲: صحن دادرسی
        EscapeInteractiveObject(
          id = "ch3_obj_board_median",
          zoneId = "ch3_zone_tribunal",
          title = "تابلوی راهبرد میانه",
          shortTag = "سرنخ میانه",
          kind = EscapeObjectKind.CLUE_BOARD,
          isoX = 0.16f,
          isoY = 0.20f,
          elevation = 0.34f,
          inspectDescription = "تکنیک طلایی امتداد میانه به اندازه خودش روی تابلو.",
          clueRewardId = "ch3_clue_median_ext",
        ),
        EscapeInteractiveObject(
          id = "ch3_obj_shelf_proof",
          zoneId = "ch3_zone_tribunal",
          title = "قفسه چیدمان برهان",
          shortTag = "قفل ۴ (برهان)",
          kind = EscapeObjectKind.BOOKSHELF_LOCK,
          isoX = 0.48f,
          isoY = 0.26f,
          elevation = 0.36f,
          inspectDescription = "کارت‌های درهم‌ریخته‌ی اثبات میانه منتظر مرتب‌شدن هستند.",
          puzzleId = "p3_4_median_proof_order",
        ),
        EscapeInteractiveObject(
          id = "ch3_obj_bench_ortho",
          zoneId = "ch3_zone_tribunal",
          title = "سکوهای ارتفاع مثلث",
          shortTag = "قفل ۵ (ارتفاع)",
          kind = EscapeObjectKind.GEOMETRY_BENCH,
          isoX = 0.48f,
          isoY = 0.68f,
          elevation = 0.22f,
          inspectDescription = "زاویه‌سنج ارتفاع‌های مثلث حاده‌الزاویه.",
          puzzleId = "p3_5_orthocenter_altitude",
          requiredSolvedPuzzleIds = setOf("p3_4_median_proof_order"),
          lockedMessage = "سکوی زاویه‌سنج غیرفعال است! ابتدا قفل ۴ (چیدمان برهان) را حل کن.",
          clueRewardId = "ch3_clue_proof_gap",
        ),
        EscapeInteractiveObject(
          id = "ch3_obj_machine_nasir",
          zoneId = "ch3_zone_tribunal",
          title = "پرونده سفسطه ناصِر",
          shortTag = "قفل ۶ (سفسطه)",
          kind = EscapeObjectKind.CODE_MACHINE,
          isoX = 0.74f,
          isoY = 0.80f,
          elevation = 0.22f,
          inspectDescription = "برهان جعلی اثبات متساوی‌الساقین بودن تمام مثلث‌ها!",
          puzzleId = "p3_6_nasir_fallacy",
          requiredSolvedPuzzleIds = setOf("p3_5_orthocenter_altitude"),
          lockedMessage = "پرونده مهروموم است! ابتدا قفل ۵ (زاویه‌یابی ارتفاع‌ها) را بگشا.",
          unlocksZoneId = "ch3_zone_chamber",
        ),
        EscapeInteractiveObject(
          id = "ch3_obj_door_chamber",
          zoneId = "ch3_zone_tribunal",
          title = "درِ اتاق حکم نهایی",
          shortTag = "در به بخش ۳",
          kind = EscapeObjectKind.ZONE_DOOR,
          isoX = 0.88f,
          isoY = 0.24f,
          elevation = 0.38f,
          inspectDescription = "دروازه منتهی به اتاق بررسی تشابه و حکم نهایی.",
          requiredSolvedPuzzleIds = setOf("p3_6_nasir_fallacy"),
          lockedMessage = "درِ اتاق حکم بسته است! ابتدا قفل ۶ (سفسطه ناصِر) را باز کن.",
          targetZoneId = "ch3_zone_chamber",
        ),
        // بخش ۳: اتاق حکم نهایی
        EscapeInteractiveObject(
          id = "ch3_obj_board_sim",
          zoneId = "ch3_zone_chamber",
          title = "ترازوی تشابه چندضلعی",
          shortTag = "قفل ۷ (تشابه)",
          kind = EscapeObjectKind.SCALE_BALANCE,
          isoX = 0.26f,
          isoY = 0.24f,
          elevation = 0.28f,
          inspectDescription = "تشخیص شرط کافی برای تشابه چندضلعی‌های گوناگون.",
          puzzleId = "p3_7_similarity_counterexample",
          clueRewardId = "ch3_clue_iso_paper",
        ),
        EscapeInteractiveObject(
          id = "ch3_obj_clue_sim_tip",
          zoneId = "ch3_zone_chamber",
          title = "دفترچه شرایط تشابه",
          shortTag = "سرنخ تشابه",
          kind = EscapeObjectKind.CLUE_BOARD,
          isoX = 0.56f,
          isoY = 0.74f,
          elevation = 0.22f,
          inspectDescription = "خلاصه مثال‌های نقض مستطیل و لوزی در برابر مربع.",
          clueRewardId = "ch3_clue_similarity",
        ),
        EscapeInteractiveObject(
          id = "ch3_obj_exit_ch3",
          zoneId = "ch3_zone_chamber",
          title = "دروازه خروج دادگاه (A4)",
          shortTag = "قفل نهایی (خروج)",
          kind = EscapeObjectKind.EXIT_GATE,
          isoX = 0.88f,
          isoY = 0.24f,
          elevation = 0.40f,
          inspectDescription = "قفل نهایی با تناسب استاندارد کاغذ A4.",
          puzzleId = "p3_8_iso_a4_ratio",
          requiredSolvedPuzzleIds = setOf("p3_7_similarity_counterexample"),
          lockedMessage = "دروازه خروج قفل است! ابتدا قفل ۷ (دادگاه تشابه) را حل کن.",
          isFinalExit = true,
        ),
      ),
  )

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
import com.example.domain.model.Solid3dFigureSpec
import com.example.domain.model.Solid3dKind

val chapter8SolidsIslandRoom: EscapeRoomDefinition =
  EscapeRoomDefinition(
    id = "room_ch8",
    chapterId = "math9_ch8",
    chapterNumber = 8,
    chapterTitle = "حجم و مساحت",
    roomTitle = "جزیره گنج‌های سه‌بعدی",
    tagline = "سرریز کره در استوانه، قضیه کیومرث و اویلر، چهاروجهی درون مکعب و دوران مخروط و هرم",
    storyIntro =
      "در واپسین بخش ماجراجویی، قایق کارآگاه در جزیره گنج‌های سه‌بعدی پهلو گرفته است! برای باز کردن گنج‌خانه نهایی باید از ساحل اجسام دوّار و تالار چندوجهی‌های اویلر و افلاطونی بگذری و دقت محاسبات حجم و سطح جانبی خود را ثابت کنی.",
    escapeVictoryStory =
      "فوق‌العاده بود معمارِ ریاضی! از سرریز دقیق کره تا کشف رأس‌های جسم کیومرث، اثبات زاویه‌ای چندوجهی‌های افلاطونی، استخراج چهاروجهی از مکعب، دفاع از ارتفاع جانبی هرم و رد شدن از تله مشهور مثلث منفرجه دوران‌یافته، تمام ۸ اتاق فرار ریاضی نهم را با افتخار فتح کردی!",
    estimatedMinutes = 20,
    difficultyLabel = "تکمیلی و پیشرفته",
    isPlayable = true,
    visualTheme = EscapeRoomVisualTheme.SOLIDS_ISLAND,
    badgeTitle = "نشان معمار اجسام فضایی",
    badgeDescription = "فتح کامل جزیره گنج‌های سه‌بعدی (حجم، مساحت، اویلر و اجسام دوّار)",
    zones =
      listOf(
        EscapeZone(
          id = "ch8_zone_shore",
          orderIndex = 1,
          title = "بخش ۱: ساحل گنج‌ها و اجسام دوّار",
          subtitle = "نقطه شروع · سرریز کره در استوانه و نیم‌کره توپر",
          ambianceNote =
            "در کنار موج‌های آرام جزیره، یک مخزن استوانه‌ای شفاف و ترازوی مقایسه حجم و مساحت قرار دارند. سرنخ ساحل، تله‌ی شعاع و قطر را افشا می‌کند.",
          floorThemeRole = "ENTRANCE",
          requiredSolvedPuzzleId = null,
          adjacentZoneIds = listOf("ch8_zone_polyhedra"),
        ),
        EscapeZone(
          id = "ch8_zone_polyhedra",
          orderIndex = 2,
          title = "بخش ۲: تالار چندوجهی‌ها و افلاطونی‌ها",
          subtitle = "بازگشایی‌شده با قفل ۲ · رابطه اویلر و چهاروجهیِ مکعب",
          ambianceNote =
            "در تالار میانی، مجسمه‌ی توپ بیست‌وسه‌وجهی، پنج چندوجهی منتظم افلاطونی و یک مکعب برش‌خورده قرار دارند.",
          floorThemeRole = "LIBRARY",
          requiredSolvedPuzzleId = "p8_2_sphere_vs_shell",
          lockedReason = "ابتدا قفل ترازوی کره و نیم‌کره در ساحل گنج‌ها را باز کن.",
          adjacentZoneIds = listOf("ch8_zone_shore", "ch8_zone_revolution"),
        ),
        EscapeZone(
          id = "ch8_zone_revolution",
          orderIndex = 3,
          title = "بخش ۳: گنج‌خانه هرم و دوران‌های نهایی",
          subtitle = "بازگشایی‌شده با قفل ۵ · تندیس هرم و دوئل بهرام و مژده",
          ambianceNote =
            "در گنج‌خانه نهایی، سکوی هرم مربع‌القاعده، دستگاه دوران ذوزنقه و صندوق گنج دروازه پایان قرار گرفته‌اند.",
          floorThemeRole = "OBSERVATORY",
          requiredSolvedPuzzleId = "p8_5_tetrahedron_in_cube",
          lockedReason = "ابتدا حجم چهاروجهی محاط در مکعب را در تالار چندوجهی‌ها بشکن.",
          adjacentZoneIds = listOf("ch8_zone_polyhedra"),
        ),
      ),
    clues =
      listOf(
        EscapeClue(
          id = "clue8_volume_trap",
          title = "کارت تله‌ی قطر و شعاع",
          badgeLabel = "سرنخ ۱",
          storyText =
            "روی تابلوی ساحل با حروف درشت نوشته شده: «پیش از گذاشتن عدد در 4/3 πr³ حتماً ببین قطر داده شده یا شعاع!»",
          mathTip =
            "هنگام غوطه‌ور کردن کامل یک کره درون استوانه نیمه‌پر، حجم آب سرریزشده برابر است با (حجم کره) منهای (حجمِ فضای خالیِ بالای آب در استوانه).",
        ),
        EscapeClue(
          id = "clue8_hemisphere_shell",
          title = "مُهرِ دایره کفِ نیم‌کره",
          badgeLabel = "سرنخ ۲",
          storyText =
            "با تنظیم تانک سرریز، کارآگاه یادآوری کرد که نیم‌کره‌ی توپر یک سطحِ صافِ دایره‌ای در کف دارد!",
          mathTip =
            "مساحت رویه خمیده نیم‌کره 2πr² است، اما اگر «نیم‌کره توپر» باشد باید مساحت قاعده دایره‌ای πr² را هم به آن اضافه کنی تا بشود 3πr².",
        ),
        EscapeClue(
          id = "clue8_euler_edge_formula",
          title = "طومار یال‌شماری کیومرث و اویلر",
          badgeLabel = "سرنخ ۳",
          storyText =
            "در تالار چندوجهی‌ها طومار قدیمی می‌گوید هر یال دقیقاً مرز مشترک میان دو وجه چندضلعی است!",
          mathTip =
            "در هر چندوجهی محدب: اول از مجموع ضلع‌های تمام وجه‌ها یال را بیاب (2E = Σ تعداد ضلع‌های وجه‌ها) و سپس با رابطه اویلر (V − E + F = 2) تعداد رأس V را حساب کن.",
        ),
        EscapeClue(
          id = "clue8_tetra_cube_cut",
          title = "کارت برش چهار گوشه مکعب",
          badgeLabel = "سرنخ ۴",
          storyText =
            "برای یافتن حجم چهاروجهی منتظم درون مکعب، نیازی به فرمول‌های سنگین ارتفاع جذردار نیست!",
          mathTip =
            "اگر ۴ رأس یک‌درمیان مکعب به ضلع a را به هم وصل کنیم، ۴ هرمِ قائم‌الزاویه گوشه با قاعده مثلث (a²/2) و ارتفاع a کنده می‌شوند؛ مجموع ۴ هرم = 4 × (1/3 × a²/2 × a) = (2/3)a³ و پس باقیمانده = a³/3 است.",
        ),
        EscapeClue(
          id = "clue8_apothem_rule",
          title = "هشدار ارتفاع جانبی (h') در هرم",
          badgeLabel = "سرنخ ۵",
          storyText =
            "روی چراغ گنج‌خانه حک شده: «برای مساحت مثلث‌های جانبی هرم، ارتفاعِ عمودی هرم (h) را با ارتفاعِ کجِ مثلث جانبی اشتباه نگیر!»",
          mathTip =
            "در هرم منتظم مربع‌القاعده به ضلع a و ارتفاع عمودی h، ارتفاع جانبیِ مثلث از قضیه فیثاغورس برابر l = √((a/2)² + h²) است.",
        ),
        EscapeClue(
          id = "clue8_revolution_subtraction",
          title = "نکته‌ی دوران خارج از ضلع",
          badgeLabel = "سرنخ ۶",
          storyText =
            "دوئل بهرام و مژده در کتاب تکمیلی: وقتی ارتفاع خارج از قاعده می‌افتد، دو مخروط درون هم قرار می‌گیرند!",
          mathTip =
            "دوران مثلث منفرجه‌الزاویه حول ضلع مجاور زاویه باز، مثل «مخروط بزرگ» منهای «مخروط توخالی بیرونی» است، نه جمعِ آن‌ها!",
        ),
      ),
    puzzles =
      listOf(
        EscapePuzzle(
          id = "p8_1_submerged_overflow",
          title = "قفل ۱: سرریز کره‌ی غوطه‌ور",
          subtitle = "محاسبه دقیق حجم سرریز برحسب ضریب π",
          difficultyTierLabel = "متوسط",
          storyPrompt =
            "یک مخزن استوانه‌ای شفاف در ساحل گنج قرار دارد که تا نزدیکی لبه پر از آب است. وقتی یک گوی آهنی سنگین را کامل در آن می‌اندازیم، بخشی از آب بیرون می‌ریزد!",
          mathQuestion =
            "شعاع قاعده‌ی استوانه‌ای **R = ۱۲** و ارتفاع کل آن **۲۰** است و تا ارتفاع **۱۸** از آب پر شده است.\nیک کره‌ی توپر به **قطر ۱۸** را کاملاً داخل استوانه فرو می‌بریم.\nحجم آب سرریزشده از مخزن برابر `K·π` است؛ مقدار عددی **K** چند است؟",
          inputType = EscapePuzzleInputType.NUMERIC_INPUT,
          expectedNumericAnswer = 684,
          numericUnitLabel = "ضریب π",
          numericMisconceptionHints =
            mapOf(
              972 to "۹۷۲ کل حجم کره (972π) است؛ اما قبل از سرریز شدن، ۲ واحد ارتفاعِ خالیِ استوانه (288π) پر می‌شود!",
              288 to "۲۸۸ فقط حجمِ فضای خالی بالای آبِ استوانه است؛ آب سرریزشده برابر تفاوت حجم کره و فضای خالی است (972 − 288).",
              7488 to "خطای مشهور! قطر ۱۸ را به جای شعاع r = 9 در فرمول کره گذاشتی!",
              7776 to "قطر ۱۸ را به جای شعاع ۹ در فرمول کره گذاشتی؛ نصف قطر یعنی r = 9 است.",
            ),
          hints =
            listOf(
              "اول دقت کن: قطر کره ۱۸ است؛ پس شعاعش r = ۹ می‌شود و حجم کره برابر (4/3)π × 9³ = 972π است.",
              "فضای خالیِ بالای آب در استوانه ارتفاعِ 20 − 18 = 2 و شعاع 12 دارد: V_خالی = π × 12² × 2 = 288π. پس سرریز = 972π − 288π!",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: چون قطر کره ۱۸ است، شعاع کره r = 9 می‌باشد: V_کره = (4/3)π(9³) = (4/3)π(729) = 972π.",
              "گام ۲: استوانه تا ارتفاع ۱۸ پر است و تا ۲۰ فقط ۲ واحد جای خالی دارد: V_خالی = π × 12² × 2 = 288π.",
              "گام ۳: با فروبردن کامل کره، آبِ سرریزشده برابر 972π − 288π = ۶۸۴π است؛ بنابراین K = ۶۸۴.",
            ),
          misconceptionSummary =
            "اشتباه رایج: جایگذاریِ قطر به جای شعاع در فرمول حجم کره، یا فراموش کردنِ کسر کردنِ فضای خالیِ بالای آب.",
          conceptTag = "حجم کره و استوانه با مسئله غوطه‌وری",
          basePoints = 175,
          diagram =
            MathVisualDiagram(
              id = "diag_ch8_overflow",
              type = MathDiagramType.SOLID_3D_FIGURE,
              title = "مخزن استوانه‌ای (R=12, H=20) و کره غوطه‌ور (قطر 18)",
              solid3dSpec =
                Solid3dFigureSpec(
                  kind = Solid3dKind.CYLINDER,
                  radiusLabel = "R=12 , r_کره=9",
                  heightLabel = "H=20 (آب تا 18)",
                  baseDescription = "V_سرریز = V_کره − V_خالی",
                ),
            ),
        ),
        EscapePuzzle(
          id = "p8_2_sphere_vs_shell",
          title = "قفل ۲: ترازوی کره و نیم‌کره توپر",
          subtitle = "رابطه حجم و مساحت کره و سطح قاعده نیم‌کره",
          difficultyTierLabel = "متوسط",
          storyPrompt =
            "روی ترازوی ساحلی ۴ گزاره درباره‌ی کره و نیم‌کره نوشته شده است؛ فقط علامت‌زدن همه‌ی گزاره‌هایِ کاملاً درست، درِ تالار چندوجهی‌ها را باز می‌کند.",
          mathQuestion =
            "کدام‌یک از گزاره‌های زیر در هندسه فضایی **همواره درست** هستند؟ (ممکن است بیش از یک گزینه درست باشد)",
          inputType = EscapePuzzleInputType.MULTI_SELECT,
          options =
            listOf(
              EscapePuzzleOption(
                id = "sp_a",
                label = "اگر مقدار عددیِ حجم و مساحت یک کره برابر شوند، شعاع آن حتماً r = ۳ است",
              ),
              EscapePuzzleOption(
                id = "sp_b",
                label = "مساحت کل یک نیم‌کره‌ی توپر به شعاع r برابر 2πr² است",
                wrongFeedback =
                  "تله‌ی مشهور کتاب! مساحت رویه خمیده‌ی نیم‌کره 2πr² است، اما یک «نیم‌کره توپر» یک سطح دایره‌ایِ کف به مساحت πr² هم دارد؛ پس مساحت کلش **3πr²** است!",
              ),
              EscapePuzzleOption(
                id = "sp_c",
                label = "با ۲ برابر کردن شعاع کره، حجم آن ۸ برابر و مساحتش ۴ برابر می‌شود",
              ),
              EscapePuzzleOption(
                id = "sp_d",
                label = "یک نیم‌کره توپرِ r=3 و استوانه با قاعده r=3 و ارتفاع h=2 حجم یکسان ندارند",
                wrongFeedback =
                  "حجم نیم‌کره = (2/3)π(27) = 18π و حجم استوانه = π(9)(2) = 18π است؛ یعنی حجمشان دقیقاً **یکسان** است! پس گزاره نادرست است.",
              ),
            ),
          correctOptionIds = setOf("sp_a", "sp_c"),
          hints =
            listOf(
              "معادله (4/3)πr³ = 4πr² را ساده کن تا r به دست آید.",
              "فرق بین «رویه خمیده نیم‌کره» و «مساحت کل نیم‌کره توپر» در داشتنِ دایره کف (πr²) است!",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: از (4/3)πr³ = 4πr² با تقسیم بر 4πr² (برای r>0) داریم r/3 = 1 ⇒ r = 3 (گزاره اول درست).",
              "گام ۲: مساحت کل نیم‌کره توپر = نصف رویه کره (2πr²) + مساحت دایره مقطع (πr²) = 3πr² است (گزاره دوم غلط).",
              "گام ۳: چون حجم متناسب با r³ و مساحت متناسب با r² است، دوبرابر شدن r حجم را 2³ = 8 برابر و مساحت را 2² = 4 برابر می‌کند (گزاره سوم درست).",
              "گام ۴: حجم نیم‌کره r=3 برابر 18π و استوانه r=3, h=2 نیز 18π است پس حجم یکسانی دارند و گزاره چهارم غلط است.",
            ),
          misconceptionSummary =
            "اشتباه رایج: نادیده گرفتن دایره مقطع در محاسبه مساحت کل نیم‌کره‌ی توپر (استفاده از 2πr² به جای 3πr²).",
          conceptTag = "مساحت و حجم کره و نیم‌کره توپر",
          basePoints = 180,
        ),
        EscapePuzzle(
          id = "p8_3_kiomars_polyhedron",
          title = "قفل ۳: تندیس چندوجهی کیومرث و اویلر",
          subtitle = "پیداکردن تعداد رأس‌های جسم توپ فوتبال از قانون یال‌ها",
          difficultyTierLabel = "سخت",
          storyPrompt =
            "در مرکز تالار دوم، مدلی هندسی شبیه به توپ فوتبال (متشکل از پنج‌ضلعی‌ها و شش‌ضلعی‌های منتظم) زیر نور قرار گرفته و قفل پایه‌اش تعداد رأس‌های این جسم را می‌طلبد!",
          mathQuestion =
            "یک چندوجهیِ محدب دارای **۱۲ وجهِ پنج‌ضلعی** و **۲۰ وجهِ شش‌ضلعی** است (پس در کل F = ۳۲ وجه دارد).\nبا استفاده از قانون یال‌ها و فرمول اویلر، این چندوجهی دقیقاً چند **رأس (V)** دارد؟",
          inputType = EscapePuzzleInputType.NUMERIC_INPUT,
          expectedNumericAnswer = 60,
          numericUnitLabel = "رأس",
          numericMisconceptionHints =
            mapOf(
              90 to "۹۰ تعداد **یال‌ها (E)** است (180 ÷ 2 = 90)؛ اکنون با رابطه اویلر V − E + F = 2 تعداد **رأس‌ها (V)** را بیاب!",
              180 to "۱۸۰ مجموع ضلع‌های وجه‌ها بدون تقسیم بر ۲ است؛ هر یال بین ۲ وجه مشترک است پس E = 90 و سپس V − 90 + 32 = 2 ⇒ V = 60.",
              32 to "۳۲ تعداد کل **وجه‌ها (F)** است (12 + 20)؛ سؤال تعداد **رأس‌ها (V)** را می‌خواهد.",
              58 to "نزدیک بودی! در فرمول اویلر V − E + F = 2 داریم: V = 2 + 90 − 32 = 60 (عدد ۲ سمت راست را فراموش کردی).",
            ),
          hints =
            listOf(
              "اول تعداد کل ضلع‌های جداگانه را حساب کن: (12 × 5) + (20 × 6) = 180. چون هر یال دقیقاً ۲ وجه را به هم وصل می‌کند، تعداد یال‌ها E = 180 ÷ 2 = 90 است.",
              "حالا با رابطه مشهور اویلر V − E + F = 2 وقتی E = 90 و F = 32 باشند، V را به دست آور!",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: تعداد کل وجه‌ها برابر F = 12 + 20 = 32 وجه است.",
              "گام ۲: طبق قضیه کیومرث (شمارش مضاعف یال‌ها): 2E = 12(5) + 20(6) = 60 + 120 = 180 ⇒ E = 90 یال.",
              "گام ۳: از رابطه اویلر برای چندوجهی‌های محدب داریم V − E + F = 2.",
              "گام ۴: V − 90 + 32 = 2 ⇒ V − 58 = 2 ⇒ V = ۶۰ رأس.",
            ),
          misconceptionSummary =
            "اشتباه رایج: تقسیم نکردن مجموع اضلاع بر ۲ برای به دست آوردن E، یا جابه‌جا کردن E و V در فرمول اویلر.",
          conceptTag = "قضیه یال‌ها و فرمول اویلر V−E+F=2",
          basePoints = 200,
        ),
        EscapePuzzle(
          id = "p8_4_platonic_solids",
          title = "قفل ۴: راز پنج جسم افلاطونی",
          subtitle = "شرط هندسیِ مجموع زوایای کنج و انواع چندوجهی منتظم",
          difficultyTierLabel = "سخت",
          storyPrompt =
            "روی صندوقچه‌ی تالار دوم، سه عبارت ناقص درباره علتِ «تنها ۵ نوع بودن چندوجهی‌های منتظم (افلاطونی)» در کتاب تکمیلی حکاکی شده است.",
          mathQuestion =
            "سه جای خالیِ استدلالِ هندسی افلاطون و اقلیدس را درباره علت وجود تنها ۵ چندوجهی منتظم تکمیل کن:",
          inputType = EscapePuzzleInputType.MULTI_BLANK,
          blankSlots =
            listOf(
              EscapeBlankSlot(
                id = "pl_1",
                prompt = "برای تشکیل یک گوشه‌ی فضایی (کنج) در هر رأس، حداقل چند وجه باید به هم برسند؟",
                choices =
                  listOf(
                    EscapePuzzleOption("pl1_ok", "حداقل ۳ وجه"),
                    EscapePuzzleOption(
                      "pl1_bad1",
                      "حداقل ۲ وجه",
                      wrongFeedback = "با دو چندضلعی صاف فقط یک زاویه دووجهی یا ورق تاخورده می‌سازی و فضای سه‌بعدی بسته نمی‌شود؛ حداقل ۳ وجه لازم است!",
                    ),
                    EscapePuzzleOption(
                      "pl1_bad2",
                      "حداقل ۴ وجه",
                      wrongFeedback = "در مکعب و چهاروجهی و دوازده‌وجهی، دقیقاً ۳ وجه در هر رأس به هم می‌رسند!",
                    ),
                  ),
                correctChoiceId = "pl1_ok",
              ),
              EscapeBlankSlot(
                id = "pl_2",
                prompt = "شرط اصلیِ مجموع زوایای داخلیِ وجه‌هایِ حاضر در هر رأس چیست؟",
                choices =
                  listOf(
                    EscapePuzzleOption("pl2_ok", "اکیداً کمتر از ۳۶۰ درجه باشد"),
                    EscapePuzzleOption(
                      "pl2_bad1",
                      "مساوی یا بزرگ‌تر از ۳۶۰ درجه باشد",
                      wrongFeedback = "اگر مجموع زاویه‌ها ۳۶۰° شود (مثل ۳ شش‌ضلعی منتظم: 3×120° = 360°)، صفحه‌ای تخت و هموار می‌شود و اصلاً خم نمی‌شود!",
                    ),
                  ),
                correctChoiceId = "pl2_ok",
              ),
              EscapeBlankSlot(
                id = "pl_3",
                prompt = "با شش‌ضلعیِ منتظم (زاویه ۱۲۰°) حداکثر چند چندوجهی افلاطونی می‌سازیم؟",
                choices =
                  listOf(
                    EscapePuzzleOption("pl3_ok", "صفر تا (هیچ‌کدام؛ چون 3×120° = 360° است)"),
                    EscapePuzzleOption(
                      "pl3_bad1",
                      "یک چندوجهی افلاطونی",
                      wrongFeedback = "با کنار هم گذاشتن ۳ شش‌ضلعی منتظم (3 × 120° = 360°) کفِ تخت کندوی عسل ساخته می‌شود، نه یک جسم بسته منتظم!",
                    ),
                  ),
                correctChoiceId = "pl3_ok",
              ),
            ),
          hints =
            listOf(
              "یک کاغذ صاف را تصور کن: اگر مجموع زوایا ۳۶۰° باشد کاملاً تخت است؛ برای برجسته شدن گوشه باید مجموع زوایا از ۳۶۰° کمتر باشد.",
              "۳ تا مثلث (180°)، ۴ تا مثلث (240°)، ۵ تا مثلث (300°)، ۳ تا مربع (270°) و ۳ تا پنج‌ضلعی (3×108° = 324°) فقط همین ۵ حالت کمتر از ۳۶۰° می‌شوند!",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: برای تشکیل کنج فضایی در هر رأس حداقل ۳ وجه لازم است و مجموع زوایای داخلی در آن رأس باید اکیداً < 360° باشد.",
              "گام ۲: مثلث متساوی‌الاضلاع (60°) با ۳، ۴ یا ۵ وجه مجموع‌های 180°، 240° و 300° می‌سازد (چهاروجهی، هشت‌وجهی، بیست‌وجهی).",
              "گام ۳: مربع (90°) با ۳ وجه (270° → مکعب) و پنج‌ضلعی (108°) با ۳ وجه (324° → دوازده‌وجهی) کار می‌کند؛ اما ۳ شش‌ضلعی (3×120° = 360°) تخت می‌شود و هیچ جسمی نمی‌سازد.",
            ),
          misconceptionSummary =
            "اشتباه رایج: تصور اینکه شش‌ضلعی‌های منتظم می‌توانند به تنهایی چندوجهی افلاطونی بسازند یا مجموع ۳۶۰ درجه مجاز است.",
          conceptTag = "شرایط هندسی چندوجهی‌های منتظم افلاطونی",
          basePoints = 190,
        ),
        EscapePuzzle(
          id = "p8_5_tetrahedron_in_cube",
          title = "قفل ۵: چهاروجهی نهفته درون مکعب",
          subtitle = "استخراج حجم چهاروجهی با کسر ۴ هرم گوشه از مکعب",
          difficultyTierLabel = "سخت",
          storyPrompt =
            "دستگاه برش لیزری تالار یک مکعب به ضلع ۶ را طوری برش داده است که ۴ گوشه‌اش برداشته شده و در مرکزش یک «چهاروجهی منتظم» باقی مانده است!",
          mathQuestion =
            "یک مکعب به ضلع **a = ۶** داریم.\n۴ رأسِ یک‌درمیانِ این مکعب را به هم وصل می‌کنیم تا یک **چهاروجهیِ منتظم** درون مکعب ساخته شود.\nحجم این چهاروجهی منتظم چند واحد مکعب است؟",
          inputType = EscapePuzzleInputType.NUMERIC_INPUT,
          expectedNumericAnswer = 72,
          numericUnitLabel = "واحد مکعب",
          numericMisconceptionHints =
            mapOf(
              108 to "۱۰۸ نصف حجم مکعب است (216 ÷ 2)؛ هر چهار هرمِ کنده‌شده حجم (2/3) مکعب را می‌برند پس **یک‌سوم** می‌ماند نه نصف!",
              144 to "۱۴۴ مجموع حجمِ **۴ هرمِ گوشه‌ایِ دورریخته‌شده** است (4 × 36 = 144)! حجم چهاروجهیِ باقی‌مانده برابر 216 − 144 = 72 است.",
              36 to "۳۶ حجم فقط **یک** هرم گوشه (a³/6) است؛ حجم چهاروجهی وسط دو برابر آن یعنی a³/3 = 72 است!",
              216 to "۲۱۶ کل حجم مکعب است، نه چهاروجهیِ محاط در آن!",
            ),
          hints =
            listOf(
              "به جای فرمول ارتفاع چهاروجهی، از روش هوشمند کتاب تکمیلی برو: کل حجم مکعب 6³ = 216 است. چه قطعاتی از اطرافش بریده شده‌اند؟",
              "۴ هرم مثلث‌القاعده‌ی قائم در گوشه‌ها کنده می‌شوند! قاعده هر هرم نصف مربعِ یک وجه مکعب (6×6/2 = 18) و ارتفاعش ضلع 6 است: V_هرم = (1/3) × 18 × 6 = 36.",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: حجم کل مکعب برابر V_مکعب = 6³ = 216 است.",
              "گام ۲: از ۴ گوشه‌ی باقیمانده، ۴ هرمِ هم‌نهشت بریده می‌شوند که هر کدام قاعده‌ای مثلثی‌قائم با اضلاع ۶ و ۶ (مساحت 18) و ارتفاع ۶ دارند.",
              "گام ۳: حجم هر هرم گوشه = (1/3) × 18 × 6 = 36 است؛ پس مجموع حجم ۴ هرم = 4 × 36 = 144.",
              "گام ۴: حجم چهاروجهی منتظم درونی = 216 − 144 = ۷۲ (یعنی دقیقاً ۱/۳ حجم مکعب!).",
            ),
          misconceptionSummary =
            "اشتباه رایج: پنداشتنِ حجم چهاروجهی محاط به‌عنوان نصف حجم مکعب (۱۰۸) یا اعلام حجم قطعات بریده‌شده (۱۴۴) به جای جسم میانی.",
          conceptTag = "تفریق حجم هرم‌های گوشه برای یافتن چهاروجهی در مکعب",
          basePoints = 220,
          diagram =
            MathVisualDiagram(
              id = "diag_ch8_tetra",
              type = MathDiagramType.SOLID_3D_FIGURE,
              title = "چهاروجهی محاط در مکعب a=6",
              solid3dSpec =
                Solid3dFigureSpec(
                  kind = Solid3dKind.PYRAMID,
                  slantOrEdgeLabel = "ضلع مکعب = ۶",
                  baseDescription = "V_چهاروجهی = V_مکعب − ۴·V_هرم‌گوشه",
                ),
            ),
        ),
        EscapePuzzle(
          id = "p8_6_square_pyramid_area",
          title = "قفل ۶: مساحت کل هرم مربع‌القاعده",
          subtitle = "یافتن ارتفاع جانبی از فیثاغورس پیش از مساحت وجه‌ها",
          difficultyTierLabel = "سخت",
          storyPrompt =
            "در گنج‌خانه‌ی پایانی، سکوی طلاییِ هرم منتظمی قرار دارد که برای خنثی‌کردن زنگ خطرش باید کل مساحت رویه‌ها و کف آن را محاسبه کنی.",
          mathQuestion =
            "یک هرم منتظم با **قاعده مربعی به ضلع ۱۲** و **ارتفاع عمودیِ h = ۸** مفروض است.\n**مساحت کلِ** این هرم (مجموع مساحت کف و ۴ مثلث جانبی) چند واحد مربع است؟",
          inputType = EscapePuzzleInputType.NUMERIC_INPUT,
          expectedNumericAnswer = 384,
          numericUnitLabel = "واحد مربع",
          numericMisconceptionHints =
            mapOf(
              336 to "تله ارتفاع! شما از ارتفاع عمودی h = 8 مستقیماً برای مساحت مثلث جانبی (12×8/2 = 48) استفاده کردی؛ ارتفاعِ مایلِ مثلث جانبی با فیثاغورس برابر √(6² + 8²) = **10** است!",
              240 to "۲۴۰ فقط مساحتِ جانبیِ ۴ مثلث است (4 × 60)؛ سؤال **مساحت کل** را با احتسابِ کفِ مربعی (12² = 144) می‌خواهد!",
              144 to "۱۴۴ فقط مساحت قاعده مربعی هرم است!",
              528 to "برای ارتفاع جانبی نباید از ضلع 12 استفاده کنی؛ مثلث قائم‌الزاویه درون هرم از «نصف ضلع = ۶» و «ارتفاع عمودی = ۸» تشکیل می‌شود.",
            ),
          hints =
            listOf(
              "از مرکز قاعده مربعی (نصف ضلع = ۶) تا پای ارتفاع عمودی، و تا رأس هرم (ارتفاع = ۸) یک مثلث قائم‌الزاویه هست؛ وترِ آن همان ارتفاع مثلث جانبی (l) است!",
              "ارتفاع جانبی l = √(6² + 8²) = 10. پس مساحت هر مثلث جانبی = (12 × 10)/2 = 60. یادت نرود ۴ مثلث + مربع کف (144) را جمع کنی!",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: مساحت کف مربعی هرم = 12² = 144.",
              "گام ۲: فاصله مرکز مربع تا وسط ضلع قاعده برابر 12 ÷ 2 = 6 است. با ارتفاع عمودی h = 8، ارتفاعِ جانبیِ هر مثلث برابر است با: l = √(6² + 8²) = √100 = 10.",
              "گام ۳: مساحت جانبی ۴ مثلث = 4 × (12 × 10 ÷ 2) = 4 × 60 = 240.",
              "گام ۴: مساحت کل هرم = 144 + 240 = ۳۸۴.",
            ),
          misconceptionSummary =
            "اشتباه رایج: به‌کارگیری ارتفاع عمودی (h) به جای ارتفاع جانبی (l) در فرمول مساحت مثلث‌های جانبی هرم.",
          conceptTag = "ارتفاع جانبی و مساحت کل هرم منتظم",
          basePoints = 225,
        ),
        EscapePuzzle(
          id = "p8_7_cone_frustum_revolution",
          title = "قفل ۷: مخروطِ ناقصِ حاصل از دوران ذوزنقه",
          subtitle = "تبدیل ذوزنقه قائم به تفاضل دو مخروط هم‌محور",
          difficultyTierLabel = "پیشرفته",
          storyPrompt =
            "دستگاه چرخان گنج‌خانه یک ورقه‌ی ذوزنقه قائم را با سرعت بالا حول ساقِ قائمِ آن می‌چرخاند و یک «مخروط ناقص» می‌سازد!",
          mathQuestion =
            "در یک ذوزنقه قائم، دو قاعده موازی به طول‌های **r = ۳** و **R = ۶** بر ساقِ قائم به طول **h = ۴** عمود هستند.\nاگر این ذوزنقه را یک دور کامل **حول ساقِ قائم (h = ۴)** دوران دهیم، حجم جسمِ فضاییِ به‌دست‌آمده برابر `V·π` می‌شود؛ مقدار عددی **V** چند است؟",
          inputType = EscapePuzzleInputType.NUMERIC_INPUT,
          expectedNumericAnswer = 84,
          numericUnitLabel = "ضریب π",
          numericMisconceptionHints =
            mapOf(
              252 to "ضریب ۱/۳ را در فرمول حجم مخروط فراموش کردی! حاصل 252 باید تقسیم بر ۳ شود تا بشود **۸۴**.",
              81 to "تله میانگین شعاع! میانگین شعاع (4.5)² × 4 = 81 نادرست است؛ باید مخروط کوچک بالایی را از مخروط بزرگ کم کنی!",
              108 to "۱۰۸ حجم استوانه‌ای با شعاع ۳ نیست و همچنین خطای تناسب ارتفاع مخروط بالایی دارد.",
              96 to "در ادامه ساق قائم، مخروط بالایی ارتفاعش برابر 4 است (چون 3/6 = h_بالا / (h_بالا + 4) ⇒ h_بالا = 4)؛ محاسبه 1/3·(36·8 − 9·4) = 84 است!",
            ),
          hints =
            listOf(
              "ساقِ مایل ذوزنقه و ساق قائم را ادامه بده تا در بالا به هم برسند و یک مخروط کامل بسازند! با قضیه تالس در مثلث، ارتفاعِ مخروط کوچک بالایی h₁ از نسبت 3/6 = h₁ / (h₁ + 4) برابر **۴** به دست می‌آید.",
              "پس حجم مخروط ناقص = حجم مخروط بزرگ (R=6, H=8) منهای حجم مخروط کوچک بالایی (r=3, h=4): یعنی (1/3)π·(6²·8 − 3²·4)!",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: با امتداد اضلاع، یک مثلث قائم‌الزاویه به قاعده 6 و ارتفاع کل H = 4 + h₁ تشکیل می‌شود؛ طبق تشابه (تالس): h₁ / (h₁ + 4) = 3/6 = 1/2 ⇒ h₁ = 4 و کل ارتفاع H = 8.",
              "گام ۲: حجم مخروط بزرگ = (1/3)π(6²)(8) = (1/3)π(288) = 96π.",
              "گام ۳: حجم مخروط کوچک بالایی = (1/3)π(3²)(4) = (1/3)π(36) = 12π.",
              "گام ۴: حجم مخروط ناقص = 96π − 12π = ۸۴π ⇒ پس V = ۸۴.",
            ),
          misconceptionSummary =
            "اشتباه رایج: گرفتن استوانه با شعاع میانگینِ دو قاعده، یا فراموش کردن ضریب ۱/۳ مخروط.",
          conceptTag = "دوران ذوزنقه قائم و حجم مخروط ناقص",
          basePoints = 240,
          diagram =
            MathVisualDiagram(
              id = "diag_ch8_frustum",
              type = MathDiagramType.SOLID_3D_FIGURE,
              title = "دوران ذوزنقه (r=3, R=6, h=4) حول ساق قائم",
              solid3dSpec =
                Solid3dFigureSpec(
                  kind = Solid3dKind.CONE,
                  radiusLabel = "r=3 , R=6",
                  heightLabel = "h=4 (مخروط کل H=8)",
                  baseDescription = "V = V_بزرگ − V_کوچک",
                ),
            ),
        ),
        EscapePuzzle(
          id = "p8_8_bahram_mozhdeh_obtuse",
          title = "قفل نهایی: دوئل بهرام و مژده روی مثلث منفرجه",
          subtitle = "دوران مثلث منفرجه‌الزاویه وقتی ارتفاع خارج از ضلع می‌افتد",
          difficultyTierLabel = "پیشرفته و ترکیبی",
          storyPrompt =
            "این آخرین قفل تمام اتاق‌های فرار ریاضی نهم است! دروازه گنج بر سر بحث معروفِ بهرام و مژده در کتاب تکمیلی قفل شده است؛ تصمیم بگیر کدام دانش‌آموز درست می‌گوید.",
          mathQuestion =
            "مثلثِ منفرجه‌الزاویه **ABC** داریم به طوری که ضلع **BC = ۱۰** است.\nارتفاع **AH = ۶** روی **امتدادِ ضلع BC** (بیرون از پاره خط BC و در طرف C) فرود آمده به‌طوری‌که **HC = ۴** (و بنابراین BH = ۱۴) است.\nمثلث ABC را حولِ خطِ **BC** یک دور کامل دوران می‌دهیم:\n• **مژده** می‌گوید حجم جسم حاصل جمعِ دو مخروط یعنی `216π` است.\n• **بهرام** می‌گوید حجم جسم حاصل تفاضلِ دو مخروط یعنی `120π` است.\nحق با کیست و حجم واقعی چند است؟",
          inputType = EscapePuzzleInputType.SINGLE_CHOICE,
          options =
            listOf(
              EscapePuzzleOption("opt_bahram_120", "حق با بهرام است؛ حجم واقعی برابر ۱۲۰π می‌باشد"),
              EscapePuzzleOption(
                "opt_mozhdeh_216",
                "حق با مژده است؛ حجم واقعی برابر ۲۱۶π می‌باشد",
                wrongFeedback =
                  "مژده فراموش کرده که مثلث ABC فقط روی پاره خط BC قرار دارد و روی قسمتِ امتدادیافته HC هیچ سطحی وجود ندارد! مخروطِ بیرونی HC توخالی است و باید **کم** شود!",
              ),
              EscapePuzzleOption(
                "opt_sum_other",
                "حق با هیچ‌کدام نیست؛ چون ارتفاع ۶ است، حجم می‌شود (1/3)π·6²·14 = ۱۶۸π",
                wrongFeedback =
                  "۱۶۸π حجم کل مخروطِ بزرگِ ABH بدون کسر کردنِ مخروطِ توخالیِ ACH (حجم ۴۸π) است؛ با کسر ۴۸π از ۱۶۸π همان ۱۲۰π به دست می‌آید!",
              ),
              EscapePuzzleOption(
                "opt_trap_hc",
                "چون BC=10 است، دو مخروط با ارتفاع‌های 6 و 4 می‌سازیم و حجم می‌شود ۸۴π",
                wrongFeedback =
                  "ارتفاع عمودیِ دوران‌یافته همیشه **HC و BH** (روی محور دوران BC) هستند و **شعاعِ مشترک** برابر طول ارتفاعِ عمودی یعنی **AH = 6** است!",
              ),
            ),
          correctOptionIds = setOf("opt_bahram_120"),
          hints =
            listOf(
              "تفاوت با مثلث حاده‌زاویه: وقتی پای ارتفاع H بیرون از پاره خط BC قرار بگیرد، مثلثِ ABH با دوران یک مخروط بزرگِ توپر به شعاع AH = 6 و ارتفاع BH = 14 می‌سازد.",
              "اما پاره خط HC اصلاً جزئی از مثلث ABC نیست! یعنی مخروطِ ACH با شعاع 6 و ارتفاع 4 فضای خالی درون مخروط بزرگ است و باید از آن کم شود: (1/3)π(36)(14 − 4)!",
            ),
          stepByStepExplanation =
            listOf(
              "گام ۱: چون ارتفاع AH = 6 روی امتداد BC افتاده، دورانِ مثلث قائمِ ABH یک مخروط بزرگ به شعاع r = AH = 6 و ارتفاع BH = 10 + 4 = 14 می‌سازد: V₁ = (1/3)π(6²)(14) = 168π.",
              "گام ۲: مثلثِ ACH بیرون از مثلثِ اصلی ABC است؛ پس با دوران، یک مخروط توخالی به شعاع r = 6 و ارتفاع HC = 4 تشکیل می‌دهد: V₂ = (1/3)π(6²)(4) = 48π.",
              "گام ۳: حجم جسم واقعی برابر تفاضل دو مخروط است: V = 168π − 48π = (1/3)π·36·(14 − 4) = ۱۲۰π.",
              "گام ۴: بنابراین حق با **بهرام** است و نکته طلایی اینجاست که همیشه V = (1/3)π·h²·(طولِ ضلعِ محور دوران یعنی BC) برقرار است!",
            ),
          misconceptionSummary =
            "اشتباه رایج: جمع زدن دو مخروط در حالتِ منفرجه‌الزاویه (روشِ مثلث حاده‌زاویه) به جای کم کردن مخروط توخالیِ امتداد ضلع.",
          conceptTag = "دوران مثلث منفرجه‌الزاویه و تفسیر هندسی تفاضل مخروط‌ها",
          basePoints = 270,
        ),
      ),
    objects =
      listOf(
        // بخش ۱: ساحل گنج‌ها
        EscapeInteractiveObject(
          id = "ch8_obj_shore_board",
          zoneId = "ch8_zone_shore",
          title = "تابلوی موج و تله قطر",
          shortTag = "سرنخ ۱ (قطر و شعاع)",
          kind = EscapeObjectKind.CLUE_BOARD,
          isoX = 0.16f,
          isoY = 0.20f,
          elevation = 0.34f,
          inspectDescription =
            "تابلوی چوبی ساحل دو فرمول مهم کره و هشدار جایگذاری قطر به جای شعاع را نمایش می‌دهد.",
          clueRewardId = "clue8_volume_trap",
        ),
        EscapeInteractiveObject(
          id = "ch8_obj_overflow_tank",
          zoneId = "ch8_zone_shore",
          title = "مخزن سرریز کره در استوانه",
          shortTag = "قفل ۱ (سرریز کره)",
          kind = EscapeObjectKind.SOLID_PEDESTAL,
          isoX = 0.42f,
          isoY = 0.52f,
          elevation = 0.28f,
          inspectDescription =
            "استوانه‌ای مدرج با کره‌ی سنگین آهنی که آماده اندازه‌گیری حجم سرریز آب است.",
          puzzleId = "p8_1_submerged_overflow",
          clueRewardId = "clue8_hemisphere_shell",
        ),
        EscapeInteractiveObject(
          id = "ch8_obj_sphere_scale",
          zoneId = "ch8_zone_shore",
          title = "ترازوی کره و نیم‌کره توپر",
          shortTag = "قفل ۲ (کره و نیم‌کره)",
          kind = EscapeObjectKind.SCALE_BALANCE,
          isoX = 0.72f,
          isoY = 0.82f,
          elevation = 0.22f,
          inspectDescription =
            "ترازویی که مساحت کل و حجم کره و نیم‌کره توپر را با هم می‌سنجد.",
          puzzleId = "p8_2_sphere_vs_shell",
          requiredSolvedPuzzleIds = setOf("p8_1_submerged_overflow"),
          lockedMessage = "ابتدا قفل «مخزن سرریز کره در استوانه» را بشکن.",
          unlocksZoneId = "ch8_zone_polyhedra",
        ),
        EscapeInteractiveObject(
          id = "ch8_obj_door_polyhedra",
          zoneId = "ch8_zone_shore",
          title = "درِ تالار چندوجهی‌ها",
          shortTag = "در به بخش ۲",
          kind = EscapeObjectKind.ZONE_DOOR,
          isoX = 0.90f,
          isoY = 0.24f,
          elevation = 0.38f,
          inspectDescription =
            "دروازه مرمرین به تالار چندوجهی‌های اویلر و افلاطونی.",
          requiredSolvedPuzzleIds = setOf("p8_2_sphere_vs_shell"),
          lockedMessage = "ابتدا قفل ۲ در ساحل گنج‌ها را حل کن.",
          targetZoneId = "ch8_zone_polyhedra",
        ),
        // بخش ۲: تالار چندوجهی‌ها و افلاطونی‌ها
        EscapeInteractiveObject(
          id = "ch8_obj_euler_scroll",
          zoneId = "ch8_zone_polyhedra",
          title = "لوح یال‌شماری کیومرث و اویلر",
          shortTag = "سرنخ ۳ (اویلر)",
          kind = EscapeObjectKind.CLUE_BOARD,
          isoX = 0.24f,
          isoY = 0.56f,
          elevation = 0.20f,
          inspectDescription =
            "نقش‌برجسته سنگی که رابطه شمارش مضاعف یال‌ها و فرمول اویلر را نشان می‌دهد.",
          clueRewardId = "clue8_euler_edge_formula",
        ),
        EscapeInteractiveObject(
          id = "ch8_obj_soccer_pedestal",
          zoneId = "ch8_zone_polyhedra",
          title = "سکوی توپ چندوجهی ۳۲وجهی",
          shortTag = "قفل ۳ (رأس اویلر)",
          kind = EscapeObjectKind.SOLID_PEDESTAL,
          isoX = 0.18f,
          isoY = 0.20f,
          elevation = 0.34f,
          inspectDescription =
            "تندیس بلورین یک چندوجهی دارای ۱۲ پنج‌ضلعی و ۲۰ شش‌ضلعی که تعداد رأس‌های خود را می‌طلبد.",
          puzzleId = "p8_3_kiomars_polyhedron",
          clueRewardId = "clue8_tetra_cube_cut",
        ),
        EscapeInteractiveObject(
          id = "ch8_obj_platonic_vault",
          zoneId = "ch8_zone_polyhedra",
          title = "صندوقچه ۵ جسم افلاطونی",
          shortTag = "قفل ۴ (افلاطونی)",
          kind = EscapeObjectKind.CIPHER_CHEST,
          isoX = 0.52f,
          isoY = 0.50f,
          elevation = 0.24f,
          inspectDescription =
            "صندوقچه حکاکی‌شده با طرح پنج جسم منتظم و استدلال ۳۶۰ درجه‌ی گوشه.",
          puzzleId = "p8_4_platonic_solids",
          requiredSolvedPuzzleIds = setOf("p8_3_kiomars_polyhedron"),
          lockedMessage = "ابتدا قفل «سکوی توپ چندوجهی» را باز کن.",
        ),
        EscapeInteractiveObject(
          id = "ch8_obj_tetra_cube",
          zoneId = "ch8_zone_polyhedra",
          title = "برش‌گر مکعب و چهاروجهی",
          shortTag = "قفل ۵ (چهاروجهی مکعب)",
          kind = EscapeObjectKind.CODE_MACHINE,
          isoX = 0.74f,
          isoY = 0.82f,
          elevation = 0.22f,
          inspectDescription =
            "دستگاه لیزری برش ۴ گوشه مکعب برای استخراج چهاروجهی منتظم درونی.",
          puzzleId = "p8_5_tetrahedron_in_cube",
          requiredSolvedPuzzleIds = setOf("p8_4_platonic_solids"),
          lockedMessage = "ابتدا قفل ۴ روی «صندوقچه ۵ جسم افلاطونی» را حل کن.",
          clueRewardId = "clue8_apothem_rule",
          unlocksZoneId = "ch8_zone_revolution",
        ),
        EscapeInteractiveObject(
          id = "ch8_obj_door_revolution",
          zoneId = "ch8_zone_polyhedra",
          title = "دروازه گنج‌خانه نهایی",
          shortTag = "در به بخش ۳",
          kind = EscapeObjectKind.ZONE_DOOR,
          isoX = 0.90f,
          isoY = 0.24f,
          elevation = 0.38f,
          inspectDescription =
            "درِ زرین منتهی به آخرین اتاق در کل بازی: گنج‌خانه هرم و دوران‌های نهایی!",
          requiredSolvedPuzzleIds = setOf("p8_5_tetrahedron_in_cube"),
          lockedMessage = "ابتدا قفل ۵ را در تالار چندوجهی‌ها حل کن.",
          targetZoneId = "ch8_zone_revolution",
        ),
        // بخش ۳: گنج‌خانه هرم و دوران‌های نهایی
        EscapeInteractiveObject(
          id = "ch8_obj_apothem_lamp",
          zoneId = "ch8_zone_revolution",
          title = "چراغ راهنمای دوران منفرجه",
          shortTag = "سرنخ ۶ (دوران منفرجه)",
          kind = EscapeObjectKind.CLUE_BOARD,
          isoX = 0.34f,
          isoY = 0.56f,
          elevation = 0.20f,
          inspectDescription =
            "نقشه‌ای از مثلث منفرجه‌الزاویه که ارتفاعش بیرون از قاعده می‌افتد.",
          clueRewardId = "clue8_revolution_subtraction",
        ),
        EscapeInteractiveObject(
          id = "ch8_obj_pyramid_altar",
          zoneId = "ch8_zone_revolution",
          title = "محراب هرم مربع‌القاعده",
          shortTag = "قفل ۶ (مساحت هرم)",
          kind = EscapeObjectKind.SOLID_PEDESTAL,
          isoX = 0.18f,
          isoY = 0.20f,
          elevation = 0.36f,
          inspectDescription =
            "هرم منتظم با قاعده مربع ۱۲ و ارتفاع عمودی ۸؛ نیازمند محاسبه ارتفاع جانبی!",
          puzzleId = "p8_6_square_pyramid_area",
        ),
        EscapeInteractiveObject(
          id = "ch8_obj_frustum_lathe",
          zoneId = "ch8_zone_revolution",
          title = "دستگاه دوران ذوزنقه قائم",
          shortTag = "قفل ۷ (مخروط ناقص)",
          kind = EscapeObjectKind.TREASURE_RELIQUARY,
          isoX = 0.68f,
          isoY = 0.82f,
          elevation = 0.24f,
          inspectDescription =
            "تراشِ دوّار ذوزنقه قائم که با تفاضل دو مخروط، حجم مخروط ناقص را می‌سنجد.",
          puzzleId = "p8_7_cone_frustum_revolution",
          requiredSolvedPuzzleIds = setOf("p8_6_square_pyramid_area"),
          lockedMessage = "ابتدا قفل ۶ روی «محراب هرم مربع‌القاعده» را حل کن.",
        ),
        EscapeInteractiveObject(
          id = "ch8_obj_reliquary_exit",
          zoneId = "ch8_zone_revolution",
          title = "گنجینه پایانی جزیره (دروازه خروج)",
          shortTag = "قفل نهایی (خروج کل)",
          kind = EscapeObjectKind.EXIT_GATE,
          isoX = 0.90f,
          isoY = 0.24f,
          elevation = 0.42f,
          inspectDescription =
            "صندوق گنج زرین و دروازه بزرگ آزادی جزیره! حل بحث بهرام و مژده آخرین مهر کل بازی است.",
          puzzleId = "p8_8_bahram_mozhdeh_obtuse",
          requiredSolvedPuzzleIds = setOf("p8_7_cone_frustum_revolution"),
          lockedMessage = "ابتدا قفل ۷ روی «دستگاه دوران ذوزنقه قائم» را بشکن.",
          isFinalExit = true,
        ),
      ),
  )

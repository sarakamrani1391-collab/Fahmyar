package com.example.data.content

import com.example.data.content.escape.chapter2RealNumbersRoom
import com.example.data.content.escape.chapter3GeometryCourtRoom
import com.example.data.content.escape.chapter4PowersRootsRoom
import com.example.data.content.escape.chapter5AlgebraFactoryRoom
import com.example.data.content.escape.chapter6EquationsCityRoom
import com.example.data.content.escape.chapter7RationalBankRoom
import com.example.data.content.escape.chapter8SolidsIslandRoom
import com.example.domain.model.EscapeClue
import com.example.domain.model.EscapeInteractiveObject
import com.example.domain.model.EscapeObjectKind
import com.example.domain.model.EscapePuzzle
import com.example.domain.model.EscapePuzzleInputType
import com.example.domain.model.EscapePuzzleOption
import com.example.domain.model.EscapeRoomDefinition
import com.example.domain.model.EscapeRoomVisualTheme
import com.example.domain.model.EscapeZone
import com.example.domain.model.Venn3PreviewSpec

/**
 * کاتالوگ رسمی اتاق‌های فرار ریاضی پایه نهم
 * شامل اتاق کاملاً تعاملی فصل ۱ (مجموعه‌ها) الهام‌گرفته از مباحث تکمیلی و ۷ اتاق آتی فصل‌های ۲ تا ۸.
 */
object EscapeRoomCatalog {

  val chapter1SetsRoom: EscapeRoomDefinition =
    EscapeRoomDefinition(
      id = "room_ch1",
      chapterId = "math9_ch1",
      chapterNumber = 1,
      chapterTitle = "مجموعه‌ها",
      roomTitle = "راز تالار بایگانی مجموعه‌ها",
      tagline = "مأموریت ویژه فصل اول · از عضویت و افراز تا نمودار ون، بی‌شمارش و فضای نمونه",
      storyIntro =
        "در جریان بررسی آرشیو المپیاد مدرسه، درهای عمارت سرگردِ مجموعه‌ساز ناگهان قفل شدند! کارآگاه یادگیری همراه توست: با کاوش ۳ بخش متصل این عمارت، جمع‌آوری سرنخ‌های پنهان و گشودن ۶ قفل مفهومی مجموعه‌ها، دروازه طلایی خروج را باز کن.",
      escapeVictoryStory =
        "آفرین کارآگاه! با تسلط بر تفاوت ظریف ∈ و ⊆ و تفاضل مجموعه‌های تو‌در‌تو، شمارش افرازهای مقید، تحلیل برخورد در عملگر ⊕، کمینه‌یابی در نمودار ون سه‌گانه، تناظر یک‌به‌یک «بی‌شمارش» و تقلیل فضای نمونه، هر ۶ مهر امنیتی را گشودی و با موفقیت از عمارت مجموعه‌ها خارج شدی.",
      estimatedMinutes = 15,
      difficultyLabel = "چالشی و تکمیلی",
      isPlayable = true,
      visualTheme = EscapeRoomVisualTheme.ARCHIVES_SETS,
      badgeTitle = "نشان استادِ مجموعه‌ساز",
      badgeDescription = "گشودن راز تالار بایگانی مجموعه‌ها (افراز، عملگر ⊕، ون سه‌گانه و بی‌شمارش)",
      zones =
        listOf(
          EscapeZone(
            id = "zone_hall",
            orderIndex = 1,
            title = "بخش ۱: تالار ورودی و میز بایگانی",
            subtitle = "نقطه شروع · قفل اول در راه کتابخانه",
            ambianceNote =
              "نور ملایم بر میز نگهبانی و تابلوی بایگانی می‌تابد. سرنخ تابلوی ورودی را بخوان و دفترچه‌ی عضویت روی میز را رمزگشایی کن.",
            floorThemeRole = "ENTRANCE",
            requiredSolvedPuzzleId = null,
            adjacentZoneIds = listOf("zone_library"),
          ),
          EscapeZone(
            id = "zone_library",
            orderIndex = 2,
            title = "بخش ۲: کتابخانه‌ی افراز و عملگرها",
            subtitle = "بازگشایی‌شده با قفل ۱ · دو ایستگاه استدلالی",
            ambianceNote =
              "قفسه‌های قدی کتابخانه پر از پرونده‌های افراز و صندوقچه‌های رمزگذاری‌شده است. یادداشت میز مطالعه به حل رمز صندوقچه کمک می‌کند.",
            floorThemeRole = "LIBRARY",
            requiredSolvedPuzzleId = "p1_nested_membership",
            lockedReason = "ابتدا قفل «میز نگهبانی و دفترچه عضویت» در تالار ورودی را باز کن.",
            adjacentZoneIds = listOf("zone_hall", "zone_observatory"),
          ),
          EscapeZone(
            id = "zone_observatory",
            orderIndex = 3,
            title = "بخش ۳: رصدخانه‌ی ون و دروازه خروج",
            subtitle = "بازگشایی‌شده با قفل ۳ · نبرد نهایی خروج",
            ambianceNote =
              "پروژکتور سه‌دایره‌ای نمودار ون روی دیوار می‌درخشد و دروازه طلایی خروج در انتهای سکو منتظر آخرین رمز احتمال است.",
            floorThemeRole = "OBSERVATORY",
            requiredSolvedPuzzleId = "p3_pairwise_sum",
            lockedReason = "ابتدا رمز «صندوقچه‌ی عملیات ⊕» در کتابخانه را بشکن تا درِ رصدخانه باز شود.",
            adjacentZoneIds = listOf("zone_library"),
          ),
        ),
      clues =
        listOf(
          EscapeClue(
            id = "clue_nested_membership",
            title = "کارت بایگانی: عضویت، زیرمجموعه و تفاضل",
            badgeLabel = "سرنخ ۱",
            storyText =
              "برگه‌ای با خط کارآگاه روی تابلوی ورودی چسبانده شده است: «در مجموعه‌های تو‌در‌تو فریب آکولاد را نخور؛ تفاضل A − B فقط اعضای مستقیمِ مشترک را حذف می‌کند!»",
            mathTip =
              "عبارت x ∈ A یعنی عینِ x یکی از اعضای مستقیم A است؛ اما S ⊆ A یعنی تک‌تک اعضایِ درون S باید مستقیماً در A حضور داشته باشند.",
          ),
          EscapeClue(
            id = "clue_partition_seal",
            title = "مُهر افرازِ سرگرد",
            badgeLabel = "سرنخ ۲",
            storyText =
              "با باز شدن قفل اول، مهری برنجی با کتیبه‌ی «شمارش افرازهای مقید» به کوله‌پشتی اضافه شد.",
            mathTip =
              "یک افراز، کل مجموعه را به زیرمجموعه‌های ناتهی و دو‌به‌دو مجزا تقسیم می‌کند. برای شمارش افرازهای مقید، می‌توانی کل حالت‌های باقیمانده را دسته‌بندی کنی یا از اصل متمم کمک بگیری (تعداد افرازهای ۳ عضو = ۵ و ۴ عضو = ۱۵).",
          ),
          EscapeClue(
            id = "clue_pairwise_tip",
            title = "یادداشت برخورد در جمع دونه‌به‌دونه",
            badgeLabel = "سرنخ ۳",
            storyText =
              "روی میز کتابخانه کاغذی تاشده دیده می‌شود: «وقتی n(A ⊕ B) از n(A)·n(B) کمتر است، یعنی بعضی جمع‌ها تکراری درآمده‌اند!»",
            mathTip =
              "برای شمارش اعضای A ⊕ B اول حاصل جمعِ اعضای معلوم را بنویس و سپس بررسی کن دو عضو جدیدِ ناشی از x چند بار در آن فهرست تکرار می‌شوند؛ حواست به حذف هم‌پوشانی کامل باشد.",
          ),
          EscapeClue(
            id = "clue_chain_scroll",
            title = "طومار تمایز اعضا در عملگر ⊕",
            badgeLabel = "سرنخ ۴",
            storyText =
              "در قفسه افراز طوماری پیدا شد که یادآوری می‌کند اعضای یک مجموعه متمایزند و برخوردِ دوگانه کلِ عضوهای جدید را می‌بلعد.",
            mathTip =
              "اگر A = {1, 4, x} سه عضو متمایز داشته باشد، حتماً x ≠ 1 و x ≠ 4 است؛ به علاوه وقتی هر دو حاصلِ جدیدِ ناشی از x از قبل وجود داشته باشند، تعداد کل اعضای A ⊕ B اضافه نمی‌شود!",
          ),
          EscapeClue(
            id = "clue_bijection_lens",
            title = "عدسی تناظر یک‌به‌یک (بی‌شمارش)",
            badgeLabel = "سرنخ ۵",
            storyText =
              "پشت تابلوی ون یک عدسی حکاکی‌شده پنهان بود: «به جای نوشتن تک‌تک کدها، هر ویژگی را به انتخابِ مستقل در زیرمجموعه‌ها ترجمه کن!»",
            mathTip =
              "هر زیرمجموعه غیرتهی از ارقام متمایز، دقیقاً به یک ترتیبِ اکیداً صعودی چیده می‌شود! برای آنکه هر دو ویژگی (مثلاً هم زوج و هم فرد) برقرار شوند، می‌توانی به دو زیرمجموعه مجزا تقسیمش کنی یا از شمول و عدم شمول بهره ببری.",
          ),
          EscapeClue(
            id = "clue_sample_space_note",
            title = "کپسول تقلیل فضای نمونه",
            badgeLabel = "سرنخ ۶",
            storyText =
              "کپسول نورانی روی میز رصد پیامی درخشان دارد: «وقتی شرطی از قبل قطعی شده، کل فضای ۱۶تایی را دور بریز!»",
            mathTip =
              "در احتمال مشروط بدون فرمول، فقط اعضای باقیمانده‌ای را که در همه شروط صدق می‌کنند به‌عنوان فضای نمونه جدید S' در مخرج بگذار.",
          ),
        ),
      puzzles =
        listOf(
          EscapePuzzle(
            id = "p1_nested_membership",
            title = "قفل ۱: دفترچه‌ی عضویت تو‌در‌تو",
            subtitle = "شناخت دقیق عضویت ∈، زیرمجموعه ⊆ و تفاضل مجموعه‌ها",
            storyPrompt =
              "دفترچه نگهبانی فقط زمانی صفحه اول خود را می‌گشاید که تمام گزاره‌هایِ درست درباره مجموعه‌ی رمزگشایی‌شده را یکجا علامت بزنی.",
            mathQuestion =
              "فرض کنید مجموعه‌ی A = { ∅ , {∅, 1} , {1, {2}} , 2 } داده شده است.\nکدام یک از گزاره‌های زیر **درست** هستند؟ (ممکن است بیش از یک گزینه درست باشد)",
            inputType = EscapePuzzleInputType.MULTI_SELECT,
            options =
              listOf(
                EscapePuzzleOption(
                  id = "opt_1a",
                  label = "{∅} ⊆ A",
                ),
                EscapePuzzleOption(
                  id = "opt_1b",
                  label = "{∅, 1} ⊆ A",
                  wrongFeedback =
                    "گزاره «{∅, 1} ⊆ A» نادرست است! بسته {∅, 1} خود یکی از اعضای A است ({∅, 1} ∈ A)، اما برای زیرمجموعه بودن باید تک‌تک اعضای آن یعنی ∅ و 1 مستقیماً در A باشند که عدد 1 به‌صورت مستقل عضو A نیست.",
                ),
                EscapePuzzleOption(
                  id = "opt_1c",
                  label = "{2, {1, {2}}} ⊆ A",
                ),
                EscapePuzzleOption(
                  id = "opt_1d",
                  label = "n(A − {1, 2}) = 2",
                  wrongFeedback =
                    "گزاره «n(A − {1, 2}) = 2» نادرست است! تفاضل A − {1, 2} فقط اعضای مستقیمِ A را که در {1, 2} هستند حذف می‌کند. چون 1 ∉ A است و فقط 2 ∈ A حذف می‌شود، A − {1, 2} همچنان ۳ عضو دارد نه ۲ عضو!",
                ),
              ),
            correctOptionIds = setOf("opt_1a", "opt_1c"),
            hints =
              listOf(
                "سرنخ کارآگاه: تک‌تک اعضای مستقیمِ ۴تایی A را زیر هم بنویس: ∅ ، {∅, 1} ، {1, {2}} و 2. آیا خودِ عدد 1 جزو این ۴ عضو هست؟",
                "برای تفاضل A − {1, 2} حواست باشد که عدد 1 در داخل آکولادِ دیگران پنهان است و عضو مستقیم A نیست؛ پس فقط عدد 2 از A کم می‌شود!",
              ),
            stepByStepExplanation =
              listOf(
                "گام ۱: ۴ عضوِ مستقل مجموعه A عبارت‌اند از: ∅ ، {∅, 1} ، {1, {2}} و 2. توجه کن که خودِ عدد 1 مستقیماً عضو A نیست (1 ∉ A).",
                "گام ۲: چون ∅ ∈ A است، پس مجموعه‌ی تک‌عضویِ {∅} زیرمجموعه A است ({∅} ⊆ A درست است).",
                "گام ۳: اگرچه {∅, 1} ∈ A است، ولی چون 1 ∉ A می‌باشد پس {∅, 1} ⊆ A نادرست است.",
                "گام ۴: هر دو عضوِ مجموعه‌ی {2, {1, {2}}} یعنی 2 و {1, {2}} مستقیماً در A حضور دارند، پس {2, {1, {2}}} ⊆ A درست است.",
                "گام ۵: در تفاضل A − {1, 2} چون 1 ∉ A و 2 ∈ A است، فقط عضوِ 2 حذف می‌شود و {∅, {∅, 1}, {1, {2}}} با ۳ عضو باقی می‌ماند؛ بنابراین n(A − {1, 2}) = 3 است.",
              ),
            misconceptionSummary =
              "اشتباه رایج: یکسان فرض کردن عضو بودنِ یک بسته ({∅, 1} ∈ A) با زیرمجموعه بودنِ اعضای آن، یا پنداشتن اینکه تفاضل می‌تواند اعضای داخل آکولادهای تو‌در‌تو را هم حذف کند.",
            conceptTag = "عضویت، زیرمجموعه و تفاضل مجموعه‌های تو‌در‌تو",
            basePoints = 170,
          ),
          EscapePuzzle(
            id = "p2_partition_complement",
            title = "قفل ۲: قفسه افرازهای مقید",
            subtitle = "شمارش افرازهای یک مجموعه با شروط هم‌گروهی و جدایی",
            storyPrompt =
              "روی قفسه بایگانی کتابخانه، پرونده رمزگذاری پنج کد محرمانه قفل شده است. تعداد کل افرازهای معتبرِ مطابق با پروتکل امنیتی سرگرد را بیاب!",
            mathQuestion =
              "می‌خواهیم مجموعه‌ی پنج‌عضویِ M = {1, 2, 3, 4, 5} را **افراز** کنیم (به زیرمجموعه‌های ناتهی و دو‌به‌دو مجزا تقسیم کنیم که اجتماعشان برابر M شود)؛ به شرط آنکه:\n• عددهای **1 و 2** حتماً در **یک بخشِ واحد** قرار بگیرند،\n• اما عدد **3** در بخشِ شامل 1 و 2 **نباشد**.\nدر مجموع چند افرازِ معتبر وجود دارد؟",
            inputType = EscapePuzzleInputType.NUMERIC_INPUT,
            expectedNumericAnswer = 10,
            numericUnitLabel = "افراز",
            numericMisconceptionHints =
              mapOf(
                5 to "عدد ۵ فقط حالت‌هایی است که {1, 2} به‌تنهایی یک بخشِ دو‌عضوی تشکیل دهد؛ اما بخش شامل 1 و 2 می‌تواند عدد 4 یا 5 (یا هر دو) را هم در خود جای دهد!",
                15 to "عدد ۱۵ تعداد کل افرازهایی است که 1 و 2 با هم‌اند (حتی اگر 3 هم کنارشان باشد!). باید ۵ حالتی را که {1, 2, 3} با هم هستند از ۱۵ کم کنی.",
                4 to "عدد ۴ فقط تعداد انتخاب‌های بخشِ اول (از نظر بودن یا نبودنِ 4 و 5 کنار {1, 2}) است؛ برای هر انتخاب باید اعضای باقیمانده را هم افراز کنی!",
                8 to "اینجا افراز می‌شماریم نه زیرمجموعه (2^3 = 8)! توجه کن بخش‌های دیگرِ افراز بدون ترتیب‌اند و می‌توانند تک‌تک یا با هم گروه شوند.",
              ),
            hints =
              listOf(
                "سرنخ کارآگاه (روش دسته‌بندی): بخشِ B که شامل 1 و 2 است ولی 3 را ندارد، فقط می‌تواند یکی از ۴ حالتِ {1,2} ، {1,2,4} ، {1,2,5} یا {1,2,4,5} باشد. بقیه‌ی اعداد در هر حالت به چند روش افراز می‌شوند؟",
                "سرنخ دوم (روش متمم): اگر {1,2} را یک بسته واحد بگیریم، با {3,4,5} کلاً ۴ شیء داریم که ۱۵ افراز می‌سازند. حالا افرازهایی را که 3 هم داخلِ بسته‌ی {1,2} رفته کم کن!",
              ),
            stepByStepExplanation =
              listOf(
                "گام ۱ (روش اول - دسته‌بندی بخش شامل {1,2}): چون 3 ∉ B است، زیرمجموعه B که شامل 1 و 2 است فقط می‌تواند یکی از ۴ حالت زیر باشد:",
                "گام ۲: اگر B = {1, 2} باشد، اعضای باقیمانده {3, 4, 5} به ۵ روش افراز می‌شوند: {3,4,5} ، {3},{4,5} ، {4},{3,5} ، {5},{3,4} و {3},{4},{5}.",
                "گام ۳: اگر B = {1, 2, 4} یا B = {1, 2, 5} باشد، هر بار ۲ عضوِ باقیمانده به ۲ روش افراز می‌شوند (یکجا یا جدا از هم) ⇒ ۲ + ۲ = ۴ افراز.",
                "گام ۴: اگر B = {1, 2, 4, 5} باشد، فقط {3} باقی می‌ماند که ۱ روش دارد. جمع کل: ۵ + ۲ + ۲ + ۱ = ۱۰ افراز.",
                "گام ۵ (بررسی با روش متمم): کل افرازهایی که 1 و 2 با هم‌اند برابر تعداد افرازهای ۴ عضوِ {(1,2), 3, 4, 5} یعنی ۱۵ است، و حالت‌های غیرمجاز (هم‌گروهی 1، 2 و 3) برابر افرازهای ۳ عضوِ {(1,2,3), 4, 5} یعنی ۵ است؛ پس ۱۵ − ۵ = ۱۰ افراز.",
              ),
            misconceptionSummary =
              "اشتباه رایج: فرض کردن اینکه {1, 2} حتماً باید به‌تنهایی یک بخش باشد (پاسخ ۵) یا فراموش کردن حذف حالت‌های حضور ۳ در کنار {1, 2} (پاسخ ۱۵).",
            conceptTag = "افراز مجموعه و شمارش حالت‌های مقید",
            basePoints = 200,
          ),
          EscapePuzzle(
            id = "p3_pairwise_sum",
            title = "قفل ۳: صندوقچه‌ی رمز جمع دونه‌به‌دونه ⊕",
            subtitle = "هم‌پوشانی جمع اعضا و شرط تمایز اعضای مجموعه",
            storyPrompt =
              "برای شکستن قفل صندوقچه‌ی زرهی کتابخانه و گشودن درِ رصدخانه، معادله‌ی کاردینالیته جمع دونه‌به‌دونه را حل کن.",
            mathQuestion =
              "جمع دونه‌به‌دونه‌ی دو مجموعه را با A ⊕ B = {a + b | a ∈ A, b ∈ B} نشان می‌دهیم.\nفرض کنید A = {1, 4, x} (با سه عضوِ متمایز یعنی x ≠ 1 و x ≠ 4) و B = {0, 2} باشد.\nاگر مجموعه‌ی A ⊕ B **دقیقاً ۵ عضو** داشته باشد، مجموع همه‌ی مقادیرِ ممکن برای x کدام است؟",
            inputType = EscapePuzzleInputType.SINGLE_CHOICE,
            options =
              listOf(
                EscapePuzzleOption(
                  id = "opt_3a",
                  label = "۱۰",
                ),
                EscapePuzzleOption(
                  id = "opt_3b",
                  label = "۱۱",
                  wrongFeedback =
                    "مقدار منفی x = -1 را از قلم انداختی! برای x = -1 داریم A ⊕ B = {-1, 1, 3, 4, 6} که دقیقاً ۵ عضو دارد (جمع ۲ + ۳ + ۶ = ۱۱ فقط مقادیر مثبت بود).",
                ),
                EscapePuzzleOption(
                  id = "opt_3c",
                  label = "۵",
                  wrongFeedback =
                    "فقط دو مقدارِ کرانی x = -1 و x = 6 را حساب کردی (-1 + 6 = 5) و دو مقدارِ میانیِ x = 2 و x = 3 را که هر کدام دقیقاً یک برخورد با {1, 3, 4, 6} می‌سازند جا انداختی!",
                ),
                EscapePuzzleOption(
                  id = "opt_3d",
                  label = "۱۵",
                  wrongFeedback =
                    "مقدارهای x = 1 و x = 4 را هم اشتباهاً جمع زدی! برای x = 1 مجموعه {1, 3} هر دو عضوش در {1, 3, 4, 6} تکرار می‌شوند و A ⊕ B فقط ۴ عضو پیدا می‌کند (تازه شرط تمایز اعضا هم نقض می‌شود).",
                ),
              ),
            correctOptionIds = setOf("opt_3a"),
            hints =
              listOf(
                "سرنخ کارآگاه: ابتدا {1, 4} ⊕ {0, 2} را حساب کن که می‌شود {1, 3, 4, 6} (۴ عضو). حالا برای آنکه {x, x + 2} جمع کل را ۵ کند، دقیقاً **یکی** از x یا x + 2 باید در {1, 3, 4, 6} باشد.",
                "حواست به دو تله باشد: اگر x = 1 یا x = 4 شود، هم مجموعه A دوعضوی می‌شود و هم هر دو عددِ {x, x + 2} با {1, 3, 4, 6} هم‌پوشانی می‌کنند و تعداد عضو همان ۴ می‌ماند!",
              ),
            stepByStepExplanation =
              listOf(
                "گام ۱: داریم {1, 4} ⊕ {0, 2} = {1+0, 1+2, 4+0, 4+2} = {1, 3, 4, 6} که ۴ عضو دارد.",
                "گام ۲: عضوِ x دو حاصل {x, x + 2} می‌سازد. برای آنکه n(A ⊕ B) از ۴ به ۵ برسد، دقیقاً یک عضو از {x, x + 2} باید در {1, 3, 4, 6} بیفتد و عضو دیگر جدید باشد.",
                "گام ۳: اگر x ∈ {1, 3, 4, 6} باشد: برای x = 1 داریم {1, 3} (هر دو تکراری، n=4) و برای x = 4 داریم {4, 6} (هر دو تکراری، n=4) که نامعتبرند؛ اما x = 3 ({3, 5}) و x = 6 ({6, 8}) هر دو معتبرند.",
                "گام ۴: اگر x + 2 ∈ {1, 3, 4, 6} باشد آنگاه x ∈ {-1, 1, 2, 4}. غیر از ۱ و ۴، دو مقدارِ x = -1 ({-1, 1}) و x = 2 ({2, 4}) هر دو دقیقاً ۱ عضو جدید اضافه می‌کنند و معتبرند.",
                "گام ۵: بنابراین مقادیرِ معتبر x برابرند با {-1, 2, 3, 6} و مجموعشان: -1 + 2 + 3 + 6 = ۱۰.",
              ),
            misconceptionSummary =
              "اشتباه رایج: نادیده گرفتن برخورد دوگانه و شرط تمایز (x ≠ 1, 4) یا جا انداختنِ ریشه‌ی منفی و حالت‌های میانی در معادلات ⊕.",
            conceptTag = "جمع دونه‌به‌دونه و تحلیل برخورد مجموعه‌ها",
            basePoints = 210,
          ),
          EscapePuzzle(
            id = "p4_venn_inclusion",
            title = "قفل ۴: کمینه‌یابی در نمودار ون سه‌گانه",
            subtitle = "نامساوی‌هایِ ناشی از ناصفر نبودنِ نواحی نمودار ون",
            storyPrompt =
              "پروژکتور رصدخانه آمار سه انجمن علمی را نشان می‌دهد، اما برچسبِ «تعداد کل افراد» سوخته است! برای دریافت عدسی تناظر، کمترین تعداد کل ممکن را با تحلیل نواحی ون کشف کن.",
            mathQuestion =
              "در یک مرکز علمی، هر دانش‌آموز در **حداقل یکی** از سه انجمن رصد (A)، کدنویسی (B) و هندسه (C) عضو است، اما تعداد کل شرکت‌کنندگان n(A ∪ B ∪ C) **معلوم نیست**.\n• n(A) = 24 ، n(B) = 20 ، n(C) = 18\n• n(A ∩ B) = 11 ، n(A ∩ C) = 12 ، n(B ∩ C) = 10\n**کمترین مقدارِ ممکن** برای تعداد کل شرکت‌کنندگان، یعنی n(A ∪ B ∪ C)، چند نفر است؟",
            inputType = EscapePuzzleInputType.NUMERIC_INPUT,
            expectedNumericAnswer = 33,
            numericUnitLabel = "نفر",
            numericMisconceptionHints =
              mapOf(
                29 to "دام معروف! با گذاشتن x = 0 در فرمول، مقدار ۲۹ به دست می‌آید؛ اما اگر اشتراک هر سه صفر باشد، بخشِ «فقط C» می‌شود 18 - (12 + 10) = -4 که غیرممکن است!",
                30 to "شما فقط غیرمنفی بودنِ «فقط B» را چک کردید (x ≥ 1 ⇒ 29 + 1 = 30)؛ اما در x = 1 بخشِ «فقط C» هنوز منفی است (18 - 12 - 10 + 1 = -3)!",
                4 to "عدد ۴ کمترین مقدارِ ممکن برای اشتراک هر سه انجمن (x = n(A ∩ B ∩ C)) است؛ سؤال **کمترین تعداد کل شرکت‌کنندگان** n(A ∪ B ∪ C) = 29 + x را می‌خواهد.",
                39 to "عدد ۳۹ بیشترین مقدارِ ممکن برای کل شرکت‌کنندگان است (با بیشترین اشتراک سه‌تایی یعنی x = 10)؛ سؤال **کمترین** مقدار را خواسته است!",
              ),
            hints =
              listOf(
                "سرنخ ۱: فرض کن n(A ∩ B ∩ C) = x باشد. از فرمول شمول و عدم شمول داریم: n(A ∪ B ∪ C) = (24+20+18) − (11+12+10) + x = 29 + x. پس باید کمترین x ممکن را پیدا کنی.",
                "سرنخ ۲: هیچ‌کدام از ۷ ناحیه نمودار ون نمی‌تواند **منفی** شود! تعداد اعضای «فقط C» برابر 18 − (12 + 10 − x) = x − 4 است؛ پس x دست‌کم باید چقدر باشد؟",
              ),
            stepByStepExplanation =
              listOf(
                "گام ۱: اگر x = n(A ∩ B ∩ C) بگیریم، با اصل شمول و عدم شمول داریم: n(A ∪ B ∪ C) = (24+20+18) − (11+12+10) + x = 62 − 33 + x = 29 + x.",
                "گام ۲: بنابراین کمینه شدنِ کل اجتماع معادل با کمینه شدنِ x است؛ به شرطی که هیچ‌یک از ۷ ناحیه نمودار ون منفی نشوند:",
                "گام ۳: تعداد اعضای «فقط A» برابر 24 − (11+12−x) = x + 1 ≥ 0، تعداد «فقط B» برابر 20 − (11+10−x) = x − 1 ≥ 0 ⇒ x ≥ 1، و تعداد «فقط C» برابر 18 − (12+10−x) = x − 4 ≥ 0 ⇒ **x ≥ 4**.",
                "گام ۴: در x = 4 هر ۷ ناحیه غیرمنفی‌اند (فقط A=5، فقط B=3، فقط C=0، دوتایی‌ها به ترتیب 7، 8، 6 و سه‌تایی = 4). پس کمترین کل ممکن = 29 + 4 = ۳۳ نفر.",
              ),
            misconceptionSummary =
              "اشتباه رایج: قرار دادنِ x = 0 برای کمینه‌سازی اجتماع، بدون بررسی اینکه نواحی تک‌عضوی (به‌خصوص کوچک‌ترین مجموعه C) منفی نشوند.",
            conceptTag = "کمینه‌یابی در نمودار ون سه‌گانه و غیرمنفی بودن نواحی",
            basePoints = 240,
            venn3Spec =
              Venn3PreviewSpec(
                universalLabel = "حداقل n(A∪B∪C) = ؟",
                setALabel = "رصد (24)",
                setBLabel = "کد (20)",
                setCLabel = "هندسه (18)",
                totalUnionCount = 0,
                countA = 24,
                countB = 20,
                countC = 18,
                interAB = 11,
                interAC = 12,
                interBC = 10,
              ),
          ),
          EscapePuzzle(
            id = "p5_bijection_codes",
            title = "قفل ۵: دستگاه رمزنگار کدهای صعودی دوگانه",
            subtitle = "شمارش با تناظر یک‌به‌یک (بی‌شمارش) و شروط هم‌زمان",
            storyPrompt =
              "دستگاه کناری دروازه خروج برای غیرفعال‌سازی قفل دوم می‌پرسد چه تعداد رمزِ اکیداً صعودی می‌تواند بسازد که ترکیبی از رقم‌های زوج و فرد باشد.",
            mathQuestion =
              "دستگاه رمزنگار کدهایی می‌سازد که:\n۱) از رقم‌های متمایز مجموعه‌ی D = {1, 2, 3, 4, 5, 6} تشکیل می‌شوند،\n۲) رقم‌های آن‌ها از چپ به راست **اکیداً صعودی** هستند (مثلاً 14 یا 2356 معتبر است، اما 52 غیرمجاز است)،\n۳) هر کد حتماً باید هم **حداقل یک رقم فرد** و هم **حداقل یک رقم زوج** داشته باشد (پس مثلاً 135 یا 24 غیرمجازند).\nدر کل چند کدِ معتبر وجود دارد؟",
            inputType = EscapePuzzleInputType.NUMERIC_INPUT,
            expectedNumericAnswer = 49,
            numericUnitLabel = "کد",
            numericMisconceptionHints =
              mapOf(
                48 to "دام شمول و عدم شمول! وقتی از ۶۴ (کل زیرمجموعه‌ها) هم ۸ زیرمجموعه‌ی تمام‌فرد و هم ۸ زیرمجموعه‌ی تمام‌زوج را کم کردی (64 - 8 - 8 = 48)، مجموعه‌ی تهی ∅ را **دو بار** کم کرده‌ای!",
                57 to "عدد ۵۷ فقط شرط «حداقل ۲ رقم» را اعمال کرده و کدهای تمام‌فرد (مثل 135) و تمام‌زوج (مثل 246) را حذف نکرده است!",
                64 to "عدد ۶۴ کل زیرمجموعه‌های D است (2^6) که شامل تهی، کدهای تمام‌فرد و تمام‌زوج هم می‌شود.",
                9 to "عدد ۹ فقط تعداد کدهایِ دقیقاً دورقمیِ شامل یک فرد و یک زوج است (3 × 3 = 9)؛ کدهای ۳، ۴، ۵ و ۶ رقمی هم معتبرند!",
              ),
            hints =
              listOf(
                "سرنخ ۱ (تناظر ضرب): هر کدِ معتبر یکتا از انتخابِ یک زیرمجموعه‌ی **ناتهی** از ارقام فرد {1, 3, 5} (به چند روش؟ 2^3 − 1 = 7) و یک زیرمجموعه‌ی **ناتهی** از ارقام زوج {2, 4, 6} ساخته شده و سپس صعودی چیده می‌شود!",
                "سرنخ ۲ (روش متمم): از کل زیرمجموعه‌های D یعنی 2^6 = 64، زیرمجموعه‌هایِ فاقدِ رقم زوج (⊆ {1,3,5}، ۸ تا) و فاقدِ رقم فرد (⊆ {2,4,6}، ۸ تا) را کم کن؛ ولی یادت باشد ∅ مشترک است و نباید دو بار کم شود!",
              ),
            stepByStepExplanation =
              listOf(
                "گام ۱: هر زیرمجموعه از {1..6} که هم با {1, 3, 5} و هم با {2, 4, 6} اشتراکِ ناتهی داشته باشد، دقیقاً یک چیدمان اکیداً صعودی و بنابراین یک کدِ معتبر می‌سازد.",
                "گام ۲ (روش اول - تناظر مستقیم): برای بخشِ فرد از {1, 3, 5} به جز ∅ دقیقاً 2^3 − 1 = ۷ انتخاب ناتهی داریم و برای بخش زوج از {2, 4, 6} نیز ۷ انتخاب ناتهی داریم.",
                "گام ۳: از ترکیب مستقل هر جفت و مرتب‌سازی صعودیِ یکتا، تعداد کدها برابر است با: ۷ × ۷ = ۴۹ کد معتبر.",
                "گام ۴ (بررسی با شمول و عدم شمول): کل زیرمجموعه‌ها = 64؛ زیرمجموعه‌های بدون رقم زوج = 8؛ بدون رقم فرد = 8؛ اشتراکشان {∅} = 1. پس 64 − (8 + 8 − 1) = ۴۹.",
              ),
            misconceptionSummary =
              "اشتباه رایج: کم کردنِ دوباره مجموعه‌ی تهی ∅ در اصل شمول و عدم شمول (رسیدن به ۴۸) یا نادیده گرفتنِ کدهای ۳ تا ۶ رقمی.",
            conceptTag = "تناظر یک‌به‌یک (بی‌شمارش) و شمول و عدم شمول",
            basePoints = 250,
          ),
          EscapePuzzle(
            id = "p6_restricted_sample_space",
            title = "قفل نهایی: دروازه طلایی احتمال مقید",
            subtitle = "محاسبه احتمال با تقلیل فضای نمونه‌ی مجموعه‌ای",
            storyPrompt =
              "این آخرین مانع پیش روی تو و کارآگاه است! قفل احتمال روی دروازه طلایی خروج را دقیق تحلیل کن تا درهای عمارت به روی تو باز شوند.",
            mathQuestion =
              "یک سکه سالم را ۴ بار پشت‌سرهم پرتاب می‌کنیم.\nاگر **از قبل بدانیم** هم در مجموعِ ۴ پرتاب **حداقل ۲ بار «رو» آمده** و هم **پرتابِ دوم دقیقاً «پشت» بوده است**،\nاحتمال اینکه در کلِ ۴ پرتاب **دقیقاً ۲ بار «رو» آمده باشد** کدام است؟",
            inputType = EscapePuzzleInputType.SINGLE_CHOICE,
            options =
              listOf(
                EscapePuzzleOption(
                  id = "opt_6a",
                  label = "3/4",
                ),
                EscapePuzzleOption(
                  id = "opt_6b",
                  label = "6/11",
                  wrongFeedback =
                    "تله‌ی شرط اول! شما فقط شرطِ «حداقل ۲ رو» را در مخرج ۱۱تایی اعمال کردید اما اطلاعِ قطعی درباره «پشت بودنِ پرتاب دوم» را در تقلیل فضای نمونه نادیده گرفتید.",
                ),
                EscapePuzzleOption(
                  id = "opt_6c",
                  label = "3/8",
                  wrongFeedback =
                    "شما شرط «پرتاب دوم پشت است» را در نظر گرفتید (۸ حالت)، ولی یادتان رفت که شرط «حداقل ۲ رو» ۴ حالت دیگر را هم از فضای نمونه خط می‌زند!",
                ),
                EscapePuzzleOption(
                  id = "opt_6d",
                  label = "3/16",
                  wrongFeedback =
                    "مخرج ۱۶ کل فضای پرتاب ۴ سکه بدون هیچ پیش‌دانسته‌ای است؛ وقتی می‌دانیم شروطی رخ داده‌اند فضای نمونه به مجموعه‌ی کوچک‌تر S' کاهش می‌یابد.",
                ),
              ),
            correctOptionIds = setOf("opt_6a"),
            hints =
              listOf(
                "سرنخ ۱: چون پرتاب دوم حتماً «پشت» (T) است، فقط ۳ جای خالی دیگر (پرتاب‌های اول، سوم و چهارم) داریم که 2^3 = 8 حالت می‌سازند.",
                "سرنخ ۲: از بین این ۸ حالت، شرطِ «حداقل ۲ بار رو» فقط حالت‌هایی را نگه می‌دارد که حداقل ۲ تا از آن ۳ جای خالی «رو» باشند: یعنی ۳ حالتِ «دقیقاً ۲ رو» و ۱ حالتِ «۳ رو». حالا کسر احتمال را بنویس!",
              ),
            stepByStepExplanation =
              listOf(
                "گام ۱: با تثبیت پرتاب دوم روی «پشت (T)»، نتیجه ۴ پرتاب به شکل (_, T, _, _) است و ۳ جایگاه آزاد با 2^3 = 8 حالت هم‌شانس باقی می‌ماند.",
                "گام ۲: شرط دوم می‌گوید کل روها حداقل ۲ تاست؛ پس از بین ۳ جایگاه آزاد، باید ۲ تا یا ۳ تا «رو (H)» باشند:",
                "گام ۳: فضای نمونه‌ی مقید S' = {HTHH, HTHT, HTTH, TTHH} که دقیقاً n(S') = 4 عضو هم‌شانس دارد.",
                "گام ۴: پیشامد مطلوب E (دقیقاً ۲ رو) برابر با {HTHT, HTTH, TTHH} با n(E) = 3 عضو است؛ پس P = 3/4.",
              ),
            misconceptionSummary =
              "اشتباه رایج: تقسیم تعداد حالت‌های مطلوب بر کل فضای ۱۶تایی اولیه یا اعمال فقط یکی از دو شرط در کاهش فضای نمونه.",
            conceptTag = "احتمال و تقلیل فضای نمونه",
            basePoints = 260,
          ),
        ),
      objects =
        listOf(
          // --- بخش ۱: تالار ورودی ---
          EscapeInteractiveObject(
            id = "obj_board_intro",
            zoneId = "zone_hall",
            title = "تابلوی بایگانی ورودی",
            shortTag = "سرنخ تابلوی ورودی",
            kind = EscapeObjectKind.CLUE_BOARD,
            isoX = 0.16f,
            isoY = 0.20f,
            elevation = 0.36f,
            inspectDescription =
              "تابلوی چوبی سرگرد پر از برگه‌های رنگی است. روی برگه زرد یادداشتی مهم درباره تفاوت «عضویت ∈»، «زیرمجموعه ⊆» و تفاضل مجموعه‌ها دیده می‌شود.",
            clueRewardId = "clue_nested_membership",
          ),
          EscapeInteractiveObject(
            id = "obj_desk_ledger",
            zoneId = "zone_hall",
            title = "میز نگهبانی و دفترچه عضویت",
            shortTag = "قفل ۱ (دفترچه)",
            kind = EscapeObjectKind.DESK_LEDGER,
            isoX = 0.72f,
            isoY = 0.82f,
            elevation = 0.18f,
            inspectDescription =
              "دفترچه چرمیِ قفل‌دار روی میز نگهبانی قرار دارد. باز کردن رمز آن کلیدِ درِ زرهی کتابخانه است.",
            clueRewardId = "clue_partition_seal",
            puzzleId = "p1_nested_membership",
            unlocksZoneId = "zone_library",
          ),
          EscapeInteractiveObject(
            id = "obj_door_library",
            zoneId = "zone_hall",
            title = "درِ زرهی کتابخانه",
            shortTag = "در به بخش ۲",
            kind = EscapeObjectKind.ZONE_DOOR,
            isoX = 0.90f,
            isoY = 0.24f,
            elevation = 0.38f,
            inspectDescription =
              "گذرگاه قوس‌دار به سمت کتابخانه‌ی افراز و عملگرها. با گشودن قفل دفترچه نگهبانی، چفت فولادی این در کنار می‌رود.",
            requiredSolvedPuzzleIds = setOf("p1_nested_membership"),
            lockedMessage =
              "قفل مغناطیسی درِ کتابخانه بسته است! ابتدا «قفل ۱» را روی میز نگهبانی در همین تالار حل کن.",
            targetZoneId = "zone_library",
          ),
          // --- بخش ۲: کتابخانه‌ی افراز و عملگرها ---
          EscapeInteractiveObject(
            id = "obj_clue_library_table",
            zoneId = "zone_library",
            title = "میز مطالعه کتابخانه",
            shortTag = "سرنخ عملیات ⊕",
            kind = EscapeObjectKind.CLUE_BOARD,
            isoX = 0.34f,
            isoY = 0.56f,
            elevation = 0.20f,
            inspectDescription =
              "روی میز مطالعه دفترچه‌ای درباره تداخل جمع‌ها در عملگر A ⊕ B باز مانده است.",
            clueRewardId = "clue_pairwise_tip",
          ),
          EscapeInteractiveObject(
            id = "obj_shelf_partition",
            zoneId = "zone_library",
            title = "قفسه بایگانی افرازها",
            shortTag = "قفل ۲ (افراز)",
            kind = EscapeObjectKind.BOOKSHELF_LOCK,
            isoX = 0.16f,
            isoY = 0.16f,
            elevation = 0.38f,
            inspectDescription =
              "کشوی سریِ قفسه افرازها با رمز عددی ۲رقمی قفل شده است. با شمارش افرازهای مقید، طومار تمایز اعضا و قفل صندوقچه آزاد می‌شود.",
            clueRewardId = "clue_chain_scroll",
            puzzleId = "p2_partition_complement",
          ),
          EscapeInteractiveObject(
            id = "obj_chest_chain",
            zoneId = "zone_library",
            title = "صندوقچه رمز عملیات ⊕",
            shortTag = "قفل ۳ (صندوقچه)",
            kind = EscapeObjectKind.CIPHER_CHEST,
            isoX = 0.74f,
            isoY = 0.84f,
            elevation = 0.18f,
            inspectDescription =
              "صندوقچه‌ی برنجیِ سنگین در میانه کتابخانه. حل رمزِ آن، درِ رصدخانه‌ی ون را می‌گشاید.",
            puzzleId = "p3_pairwise_sum",
            requiredSolvedPuzzleIds = setOf("p2_partition_complement"),
            lockedMessage =
              "تسمه امنیتی صندوقچه هنوز بسته است! ابتدا قفل ۲ روی «قفسه بایگانی افرازها» را باز کن.",
            unlocksZoneId = "zone_observatory",
          ),
          EscapeInteractiveObject(
            id = "obj_door_observatory",
            zoneId = "zone_library",
            title = "دروازه‌ی قوس‌دار رصدخانه",
            shortTag = "در به بخش ۳",
            kind = EscapeObjectKind.ZONE_DOOR,
            isoX = 0.90f,
            isoY = 0.24f,
            elevation = 0.38f,
            inspectDescription =
              "پله‌های نورانی این دروازه به رصدخانه‌ی ون و دروازه خروج می‌رسند.",
            requiredSolvedPuzzleIds = setOf("p3_pairwise_sum"),
            lockedMessage =
              "درِ رصدخانه مهروموم است! ابتدا «قفل ۳ (صندوقچه رمز)» را در همین بخش حل کن.",
            targetZoneId = "zone_observatory",
          ),
          // --- بخش ۳: رصدخانه‌ی ون و دروازه خروج ---
          EscapeInteractiveObject(
            id = "obj_venn_board",
            zoneId = "zone_observatory",
            title = "تابلوی نوری نمودار ون",
            shortTag = "قفل ۴ (ون سه‌گانه)",
            kind = EscapeObjectKind.VENN_PROJECTOR,
            isoX = 0.16f,
            isoY = 0.16f,
            elevation = 0.38f,
            inspectDescription =
              "پروژکتور رصدخانه ۳ دایره همپوشان رنگی روی دیوار می‌تاباند و رمز عددیِ کمترین تعداد کلِ ممکن در اجتماع سه انجمن را می‌طلبد.",
            clueRewardId = "clue_bijection_lens",
            puzzleId = "p4_venn_inclusion",
          ),
          EscapeInteractiveObject(
            id = "obj_clue_prob_capsule",
            zoneId = "zone_observatory",
            title = "کپسول یادداشت احتمال",
            shortTag = "سرنخ فضای نمونه",
            kind = EscapeObjectKind.CLUE_BOARD,
            isoX = 0.34f,
            isoY = 0.56f,
            elevation = 0.20f,
            inspectDescription =
              "کپسول شیشه‌ای آبی‌رنگ روی پایه رصدخانه نکته‌ای طلایی درباره تقلیل فضای نمونه در اختیارت می‌گذارد.",
            clueRewardId = "clue_sample_space_note",
          ),
          EscapeInteractiveObject(
            id = "obj_cipher_machine",
            zoneId = "zone_observatory",
            title = "دستگاه رمزنگار کدهای صعودی",
            shortTag = "قفل ۵ (بی‌شمارش)",
            kind = EscapeObjectKind.CODE_MACHINE,
            isoX = 0.74f,
            isoY = 0.84f,
            elevation = 0.18f,
            inspectDescription =
              "دستگاه مکانیکیِ چرخ‌دنده‌دار که کل تعداد کدهای صعودیِ دارای هم رقم زوج و هم رقم فرد را به‌عنوان رمز رهاسازی می‌خواهد.",
            puzzleId = "p5_bijection_codes",
            requiredSolvedPuzzleIds = setOf("p4_venn_inclusion"),
            lockedMessage =
              "چرخ‌دنده‌های دستگاه خاموش‌اند! ابتدا «قفل ۴ (تابلوی نوری نمودار ون)» را روشن و حل کن.",
          ),
          EscapeInteractiveObject(
            id = "obj_exit_gate",
            zoneId = "zone_observatory",
            title = "دروازه طلایی خروج",
            shortTag = "قفل نهایی (خروج)",
            kind = EscapeObjectKind.EXIT_GATE,
            isoX = 0.90f,
            isoY = 0.24f,
            elevation = 0.40f,
            inspectDescription =
              "دروازه عظیم خروج از عمارت مجموعه‌ها! پس از شکستن ۵ قفل پیشین، فقط یک معمای احتمال مقید بین تو و آزادی فاصله دارد.",
            puzzleId = "p6_restricted_sample_space",
            requiredSolvedPuzzleIds = setOf("p5_bijection_codes"),
            lockedMessage =
              "مهر نهایی دروازه خروج فعال است! باید ابتدا قفل ۴ (ون) و قفل ۵ (دستگاه کدهای صعودی) را باز کنی.",
            isFinalExit = true,
          ),
        ),
    )

  val allRooms: List<EscapeRoomDefinition> =
    listOf(
      chapter1SetsRoom,
      chapter2RealNumbersRoom,
      chapter3GeometryCourtRoom,
      chapter4PowersRootsRoom,
      chapter5AlgebraFactoryRoom,
      chapter6EquationsCityRoom,
      chapter7RationalBankRoom,
      chapter8SolidsIslandRoom,
    )

  fun roomById(roomId: String): EscapeRoomDefinition? = allRooms.firstOrNull { it.id == roomId }
}

package com.example.challenge

import com.example.data.model.ChallengeQuestion
import com.example.data.model.ChallengeType
import com.example.data.model.DifficultyLevel
import com.example.data.model.QuestionSource
import com.example.i18n.AppLanguage

object OfflineQuestionBank {

    fun triviaQuestions(difficulty: DifficultyLevel, language: AppLanguage): List<ChallengeQuestion.ChoiceQuestion> {
        val list = if (language == AppLanguage.AR) arabicTrivia else englishTrivia
        return list.filter { it.difficulty == difficulty }
    }

    fun logicQuestions(difficulty: DifficultyLevel, language: AppLanguage): List<ChallengeQuestion.ChoiceQuestion> {
        val list = if (language == AppLanguage.AR) arabicLogic else englishLogic
        return list.filter { it.difficulty == difficulty }
    }

    fun typingPhrases(difficulty: DifficultyLevel, language: AppLanguage): List<ChallengeQuestion.TypingQuestion> {
        val list = if (language == AppLanguage.AR) arabicTyping else englishTyping
        return list.filter { it.difficulty == difficulty }
    }

    fun totalTriviaCount(language: AppLanguage): Int =
        if (language == AppLanguage.AR) arabicTrivia.size else englishTrivia.size

    fun totalLogicCount(language: AppLanguage): Int =
        if (language == AppLanguage.AR) arabicLogic.size else englishLogic.size

    fun totalTypingCount(language: AppLanguage): Int =
        if (language == AppLanguage.AR) arabicTyping.size else englishTyping.size

    private fun q(
        id: String,
        type: ChallengeType,
        diff: DifficultyLevel,
        prompt: String,
        options: List<String>,
        correct: Int
    ) = ChallengeQuestion.ChoiceQuestion(
        id = id,
        difficulty = diff,
        type = type,
        prompt = prompt,
        options = options,
        correctIndex = correct,
        source = QuestionSource.OFFLINE_BANK
    )

    private fun t(id: String, diff: DifficultyLevel, phrase: String) =
        ChallengeQuestion.TypingQuestion(
            id = id,
            difficulty = diff,
            targetPhrase = phrase,
            source = QuestionSource.OFFLINE_BANK
        )

    // ==================== ARABIC TRIVIA ====================
    private val arabicTrivia = listOf(
        // EASY
        q("ar_tr_e1", ChallengeType.TRIVIA, DifficultyLevel.EASY,
            "ما هو أكبر كوكب في المجموعة الشمسية؟",
            listOf("المشتري", "زحل", "المريخ", "الأرض"), 0),
        q("ar_tr_e2", ChallengeType.TRIVIA, DifficultyLevel.EASY,
            "ما هي عاصمة المملكة المغربية؟",
            listOf("الدار البيضاء", "الرباط", "فاس", "مراكش"), 1),
        q("ar_tr_e3", ChallengeType.TRIVIA, DifficultyLevel.EASY,
            "كم عدد قارات العالم السبع؟",
            listOf("5 قارات", "6 قارات", "7 قارات", "8 قارات"), 2),
        q("ar_tr_e4", ChallengeType.TRIVIA, DifficultyLevel.EASY,
            "ما هو الغاز الأساسي الذي يتنفسه الإنسان للبقاء حياً؟",
            listOf("الهيليوم", "ثاني أكسيد الكربون", "الأكسجين", "الأرجون"), 2),
        q("ar_tr_e5", ChallengeType.TRIVIA, DifficultyLevel.EASY,
            "ما هو أطول نهر في قارة أفريقيا؟",
            listOf("نهر النيل", "نهر الكونغو", "نهر النيجر", "نهر الزامبيزي"), 0),

        // MEDIUM
        q("ar_tr_m1", ChallengeType.TRIVIA, DifficultyLevel.MEDIUM,
            "ما هو الرمز الكيميائي لعنصر الذهب؟",
            listOf("Ag", "Au", "Gd", "Fe"), 1),
        q("ar_tr_m2", ChallengeType.TRIVIA, DifficultyLevel.MEDIUM,
            "من هو العالم العربي الملقّب بمؤسس علم الجبر؟",
            listOf("ابن سينا", "الخوارزمي", "ابن الهيثم", "البيروني"), 1),
        q("ar_tr_m3", ChallengeType.TRIVIA, DifficultyLevel.MEDIUM,
            "في أي قارة تقع سلسلة جبال الأنديز؟",
            listOf("آسيا", "أوروبا", "أمريكا الجنوبية", "أمريكا الشمالية"), 2),
        q("ar_tr_m4", ChallengeType.TRIVIA, DifficultyLevel.MEDIUM,
            "كم عدد عظام جسم الإنسان البالغ تقريباً؟",
            listOf("186 عظمة", "206 عظمات", "230 عظمة", "256 عظمة"), 1),
        q("ar_tr_m5", ChallengeType.TRIVIA, DifficultyLevel.MEDIUM,
            "أي كوكب يُعرف باسم الكوكب الأحمر؟",
            listOf("عطارد", "الزهرة", "المريخ", "أورانوس"), 2),

        // HARD
        q("ar_tr_h1", ChallengeType.TRIVIA, DifficultyLevel.HARD,
            "ما هو أعمق خندق محيطي معروف على سطح الأرض؟",
            listOf("خندق بورتوريكو", "خندق تونغا", "خندق ماريانا", "خندق جاوة"), 2),
        q("ar_tr_h2", ChallengeType.TRIVIA, DifficultyLevel.HARD,
            "أي عالم ألّف كتاب (المناظر) الذي وضع أسس علم البصريات الحديث؟",
            listOf("الحسن بن الهيثم", "جابر بن حيان", "الرازي", "الفارابي"), 0),
        q("ar_tr_h3", ChallengeType.TRIVIA, DifficultyLevel.HARD,
            "ما هو المعدن الوحيد الذي يكون في الحالة السائلة في درجة حرارة الغرفة؟",
            listOf("الغاليوم", "الزئبق", "الرصاص", "السيزيوم"), 1),
        q("ar_tr_h4", ChallengeType.TRIVIA, DifficultyLevel.HARD,
            "ما هي سرعة الضوء التقريبية في الفراغ؟",
            listOf("150,000 كم/ث", "300,000 كم/ث", "450,000 كم/ث", "600,000 كم/ث"), 1),
        q("ar_tr_h5", ChallengeType.TRIVIA, DifficultyLevel.HARD,
            "ما هي أصغر دولة في العالم من حيث المساحة؟",
            listOf("موناكو", "سان مارينو", "الفاتيكان", "ليختنشتاين"), 2),

        // EXTREME
        q("ar_tr_x1", ChallengeType.TRIVIA, DifficultyLevel.EXTREME,
            "ما هو العنصر الكيميائي الذي يمتلك العدد الذري 74 ويُستخدم في فتائل المصابيح؟",
            listOf("التنغستن (W)", "البلاتين (Pt)", "التيتانيوم (Ti)", "الكوبالت (Co)"), 0),
        q("ar_tr_x2", ChallengeType.TRIVIA, DifficultyLevel.EXTREME,
            "ما اسم القمر الأكبر التابع لكوكب زحل والذي يمتلك غلافاً جوياً كثيفاً؟",
            listOf("أوروبا", "غانيميد", "تيتان", "إنسيلادوس"), 2),
        q("ar_tr_x3", ChallengeType.TRIVIA, DifficultyLevel.EXTREME,
            "في أي عام تم فك رموز حجر رشيد رسمياً على يد جان فرانسوا شامبليون؟",
            listOf("1799", "1815", "1822", "1838"), 2),
        q("ar_tr_x4", ChallengeType.TRIVIA, DifficultyLevel.EXTREME,
            "أي مضيق بحري يفصل بين قارتي آسيا وأمريكا الشمالية؟",
            listOf("مضيق ملقا", "مضيق بيرنغ", "مضيق هرمز", "مضيق ماجلان"), 1),
        q("ar_tr_x5", ChallengeType.TRIVIA, DifficultyLevel.EXTREME,
            "ما هي الطبقة الجوية التي تحترق فيها معظم الشهب قبل وصولها للأرض؟",
            listOf("التروبوسفير", "الستراتوسفير", "الميزوسفير", "الإكسوسفير"), 2)
    )

    // ==================== ENGLISH TRIVIA ====================
    private val englishTrivia = listOf(
        // EASY
        q("en_tr_e1", ChallengeType.TRIVIA, DifficultyLevel.EASY,
            "Which planet is the largest in our solar system?",
            listOf("Jupiter", "Saturn", "Neptune", "Earth"), 0),
        q("en_tr_e2", ChallengeType.TRIVIA, DifficultyLevel.EASY,
            "What is the capital city of Japan?",
            listOf("Kyoto", "Osaka", "Tokyo", "Sapporo"), 2),
        q("en_tr_e3", ChallengeType.TRIVIA, DifficultyLevel.EASY,
            "How many continents are there on Earth?",
            listOf("5", "6", "7", "8"), 2),
        q("en_tr_e4", ChallengeType.TRIVIA, DifficultyLevel.EASY,
            "Which ocean is the largest on Earth?",
            listOf("Atlantic Ocean", "Indian Ocean", "Pacific Ocean", "Arctic Ocean"), 2),
        q("en_tr_e5", ChallengeType.TRIVIA, DifficultyLevel.EASY,
            "What gas do plants primarily absorb during photosynthesis?",
            listOf("Oxygen", "Carbon Dioxide", "Helium", "Argon"), 1),

        // MEDIUM
        q("en_tr_m1", ChallengeType.TRIVIA, DifficultyLevel.MEDIUM,
            "What is the chemical symbol for Gold?",
            listOf("Ag", "Au", "Gd", "Go"), 1),
        q("en_tr_m2", ChallengeType.TRIVIA, DifficultyLevel.MEDIUM,
            "Which scholar is widely credited as the father of Algebra?",
            listOf("Al-Khwarizmi", "Ibn Sina", "Euclid", "Pythagoras"), 0),
        q("en_tr_m3", ChallengeType.TRIVIA, DifficultyLevel.MEDIUM,
            "How many bones are in the adult human body?",
            listOf("186", "206", "226", "246"), 1),
        q("en_tr_m4", ChallengeType.TRIVIA, DifficultyLevel.MEDIUM,
            "In which continent is the Andes mountain range located?",
            listOf("Asia", "Europe", "South America", "Africa"), 2),
        q("en_tr_m5", ChallengeType.TRIVIA, DifficultyLevel.MEDIUM,
            "Which planet has the most prominent ring system?",
            listOf("Mars", "Venus", "Saturn", "Mercury"), 2),

        // HARD
        q("en_tr_h1", ChallengeType.TRIVIA, DifficultyLevel.HARD,
            "What is the deepest known oceanic trench on Earth?",
            listOf("Tonga Trench", "Mariana Trench", "Java Trench", "Puerto Rico Trench"), 1),
        q("en_tr_h2", ChallengeType.TRIVIA, DifficultyLevel.HARD,
            "Which metal is liquid at standard room temperature?",
            listOf("Gallium", "Mercury", "Bismuth", "Zinc"), 1),
        q("en_tr_h3", ChallengeType.TRIVIA, DifficultyLevel.HARD,
            "Who authored the foundational Book of Optics (Kitab al-Manazir)?",
            listOf("Ibn al-Haytham", "Al-Biruni", "Galileo Galilei", "Kepler"), 0),
        q("en_tr_h4", ChallengeType.TRIVIA, DifficultyLevel.HARD,
            "What is the approximate speed of light in a vacuum?",
            listOf("150,000 km/s", "300,000 km/s", "420,000 km/s", "600,000 km/s"), 1),
        q("en_tr_h5", ChallengeType.TRIVIA, DifficultyLevel.HARD,
            "Which country has the smallest land area in the world?",
            listOf("Monaco", "San Marino", "Vatican City", "Liechtenstein"), 2),

        // EXTREME
        q("en_tr_x1", ChallengeType.TRIVIA, DifficultyLevel.EXTREME,
            "Which element has atomic number 74 and the highest melting point of pure metals?",
            listOf("Tungsten (W)", "Platinum (Pt)", "Osmium (Os)", "Titanium (Ti)"), 0),
        q("en_tr_x2", ChallengeType.TRIVIA, DifficultyLevel.EXTREME,
            "Which moon of Saturn possesses a dense nitrogen-rich atmosphere?",
            listOf("Europa", "Ganymede", "Titan", "Enceladus"), 2),
        q("en_tr_x3", ChallengeType.TRIVIA, DifficultyLevel.EXTREME,
            "Which strait separates Asia from North America?",
            listOf("Strait of Malacca", "Bering Strait", "Strait of Hormuz", "Strait of Gibraltar"), 1),
        q("en_tr_x4", ChallengeType.TRIVIA, DifficultyLevel.EXTREME,
            "In which atmospheric layer do most meteors burn up?",
            listOf("Troposphere", "Stratosphere", "Mesosphere", "Exosphere"), 2),
        q("en_tr_x5", ChallengeType.TRIVIA, DifficultyLevel.EXTREME,
            "In what year did Jean-François Champollion announce the decipherment of the Rosetta Stone?",
            listOf("1799", "1815", "1822", "1836"), 2)
    )

    // ==================== ARABIC LOGIC PUZZLES ====================
    private val arabicLogic = listOf(
        // EASY
        q("ar_lg_e1", ChallengeType.LOGIC, DifficultyLevel.EASY,
            "أكمل المتتالية الرقمية: 2، 4، 8، 16، ...؟",
            listOf("24", "30", "32", "36"), 2),
        q("ar_lg_e2", ChallengeType.LOGIC, DifficultyLevel.EASY,
            "أكمل المتتالية: 5، 10، 15، 20، ...؟",
            listOf("22", "25", "30", "35"), 1),
        q("ar_lg_e3", ChallengeType.LOGIC, DifficultyLevel.EASY,
            "إذا كان اليوم هو الثلاثاء، فما هو اليوم بعد 3 أيام؟",
            listOf("الخميس", "الجمعة", "السبت", "الأحد"), 1),
        q("ar_lg_e4", ChallengeType.LOGIC, DifficultyLevel.EASY,
            "أي كلمة تختلف عن البقية؟",
            listOf("تفاح", "موز", "جزر", "برتقال"), 2),
        q("ar_lg_e5", ChallengeType.LOGIC, DifficultyLevel.EASY,
            "أكمل النمط: 100، 90، 80، 70، ...؟",
            listOf("65", "60", "55", "50"), 1),

        // MEDIUM
        q("ar_lg_m1", ChallengeType.LOGIC, DifficultyLevel.MEDIUM,
            "أكمل المتتالية: 1، 1، 2، 3، 5، 8، ...؟",
            listOf("11", "12", "13", "15"), 2),
        q("ar_lg_m2", ChallengeType.LOGIC, DifficultyLevel.MEDIUM,
            "سالم أطول من خالد، وخالد أطول من عمر. من الأقصر؟",
            listOf("سالم", "خالد", "عمر", "متساوون"), 2),
        q("ar_lg_m3", ChallengeType.LOGIC, DifficultyLevel.MEDIUM,
            "أكمل المتتالية: 3، 6، 11، 18، 27، ...؟",
            listOf("36", "38", "40", "42"), 1),
        q("ar_lg_m4", ChallengeType.LOGIC, DifficultyLevel.MEDIUM,
            "إذا استغرقت 5 آلات 5 دقائق لصنع 5 قطع، فكم دقيقة تحتاج 100 آلة لصنع 100 قطعة؟",
            listOf("1 دقيقة", "5 دقائق", "20 دقيقة", "100 دقيقة"), 1),
        q("ar_lg_m5", ChallengeType.LOGIC, DifficultyLevel.MEDIUM,
            "أكمل المتتالية: 2، 6، 12، 20، 30، ...؟",
            listOf("40", "42", "44", "48"), 1),

        // HARD
        q("ar_lg_h1", ChallengeType.LOGIC, DifficultyLevel.HARD,
            "أكمل المتتالية: 2، 5، 11، 23، 47، ...؟",
            listOf("89", "94", "95", "96"), 2),
        q("ar_lg_h2", ChallengeType.LOGIC, DifficultyLevel.HARD,
            "في سباق جري، تجاوزتَ المتسابق الذي في المركز الثاني. ما مركزك الآن؟",
            listOf("الأول", "الثاني", "الثالث", "الرابع"), 1),
        q("ar_lg_h3", ChallengeType.LOGIC, DifficultyLevel.HARD,
            "إذا كانت جميع الزهور نباتات، وبعض النباتات تذبل سريعاً، فأي استنتاج مؤكد دائماً؟",
            listOf("جميع الزهور تذبل سريعاً", "بعض الزهور تذبل سريعاً", "كل زهرة هي نبات", "لا توجد نباتات غير الزهور"), 2),
        q("ar_lg_h4", ChallengeType.LOGIC, DifficultyLevel.HARD,
            "أكمل المتتالية: 1، 4، 9، 16، 25، 36، ...؟",
            listOf("45", "47", "49", "52"), 2),
        q("ar_lg_h5", ChallengeType.LOGIC, DifficultyLevel.HARD,
            "ساعة متوقفة تماماً لا تعمل. كم مرة تُظهر الوقت الصحيح خلال 24 ساعة؟",
            listOf("ولا مرة", "مرة واحدة", "مرتان", "12 مرة"), 2),

        // EXTREME
        q("ar_lg_x1", ChallengeType.LOGIC, DifficultyLevel.EXTREME,
            "أكمل المتتالية: 3، 7، 15، 31، 63، ...؟",
            listOf("125", "126", "127", "129"), 2),
        q("ar_lg_x2", ChallengeType.LOGIC, DifficultyLevel.EXTREME,
            "زنبقة مائية تتضاعف مساحتها كل يوم. إذا غطّت البحيرة كاملة في اليوم 48، ففي أي يوم غطّت نصف البحيرة؟",
            listOf("اليوم 24", "اليوم 36", "اليوم 46", "اليوم 47"), 3),
        q("ar_lg_x3", ChallengeType.LOGIC, DifficultyLevel.EXTREME,
            "ثمن مضرب وكرة معاً 110 ريالات. المضرب أغلى من الكرة بـ 100 ريال. كم ثمن الكرة؟",
            listOf("10 ريالات", "5 ريالات", "15 ريالاً", "20 ريالاً"), 1),
        q("ar_lg_x4", ChallengeType.LOGIC, DifficultyLevel.EXTREME,
            "أكمل المتتالية: 1، 2، 6، 24، 120، ...؟",
            listOf("360", "600", "720", "840"), 2),
        q("ar_lg_x5", ChallengeType.LOGIC, DifficultyLevel.EXTREME,
            "إذا كان 15% من عدد ما يساوي 45، فما هو ثُلث ذلك العدد؟",
            listOf("90", "100", "120", "150"), 1)
    )

    // ==================== ENGLISH LOGIC PUZZLES ====================
    private val englishLogic = listOf(
        // EASY
        q("en_lg_e1", ChallengeType.LOGIC, DifficultyLevel.EASY,
            "Complete the sequence: 2, 4, 8, 16, ...?",
            listOf("24", "30", "32", "36"), 2),
        q("en_lg_e2", ChallengeType.LOGIC, DifficultyLevel.EASY,
            "If today is Tuesday, what day is it 3 days from now?",
            listOf("Thursday", "Friday", "Saturday", "Sunday"), 1),
        q("en_lg_e3", ChallengeType.LOGIC, DifficultyLevel.EASY,
            "Which item is the odd one out?",
            listOf("Apple", "Banana", "Carrot", "Orange"), 2),
        q("en_lg_e4", ChallengeType.LOGIC, DifficultyLevel.EASY,
            "Complete the pattern: 100, 90, 80, 70, ...?",
            listOf("65", "60", "55", "50"), 1),
        q("en_lg_e5", ChallengeType.LOGIC, DifficultyLevel.EASY,
            "Complete the sequence: 5, 10, 15, 20, ...?",
            listOf("22", "25", "30", "35"), 1),

        // MEDIUM
        q("en_lg_m1", ChallengeType.LOGIC, DifficultyLevel.MEDIUM,
            "Complete the Fibonacci sequence: 1, 1, 2, 3, 5, 8, ...?",
            listOf("11", "12", "13", "15"), 2),
        q("en_lg_m2", ChallengeType.LOGIC, DifficultyLevel.MEDIUM,
            "If 5 machines make 5 widgets in 5 minutes, how long do 100 machines take to make 100 widgets?",
            listOf("1 min", "5 min", "20 min", "100 min"), 1),
        q("en_lg_m3", ChallengeType.LOGIC, DifficultyLevel.MEDIUM,
            "Complete the sequence: 3, 6, 11, 18, 27, ...?",
            listOf("36", "38", "40", "42"), 1),
        q("en_lg_m4", ChallengeType.LOGIC, DifficultyLevel.MEDIUM,
            "Maya is taller than Noor, and Noor is taller than Tariq. Who is the shortest?",
            listOf("Maya", "Noor", "Tariq", "Cannot tell"), 2),
        q("en_lg_m5", ChallengeType.LOGIC, DifficultyLevel.MEDIUM,
            "Complete the sequence: 2, 6, 12, 20, 30, ...?",
            listOf("40", "42", "44", "48"), 1),

        // HARD
        q("en_lg_h1", ChallengeType.LOGIC, DifficultyLevel.HARD,
            "Complete the sequence: 2, 5, 11, 23, 47, ...?",
            listOf("89", "94", "95", "96"), 2),
        q("en_lg_h2", ChallengeType.LOGIC, DifficultyLevel.HARD,
            "You are in a race and overtake the person in 2nd place. What place are you in now?",
            listOf("1st place", "2nd place", "3rd place", "4th place"), 1),
        q("en_lg_h3", ChallengeType.LOGIC, DifficultyLevel.HARD,
            "All roses are flowers. Some flowers fade quickly. Which statement MUST be true?",
            listOf("All roses fade quickly", "Some roses fade quickly", "Every rose is a flower", "No flowers last long"), 2),
        q("en_lg_h4", ChallengeType.LOGIC, DifficultyLevel.HARD,
            "A completely stopped analog clock shows the exact correct time how many times in 24 hours?",
            listOf("0 times", "1 time", "2 times", "12 times"), 2),
        q("en_lg_h5", ChallengeType.LOGIC, DifficultyLevel.HARD,
            "Complete the squares sequence: 1, 4, 9, 16, 25, 36, ...?",
            listOf("45", "47", "49", "52"), 2),

        // EXTREME
        q("en_lg_x1", ChallengeType.LOGIC, DifficultyLevel.EXTREME,
            "Complete the sequence: 3, 7, 15, 31, 63, ...?",
            listOf("125", "126", "127", "129"), 2),
        q("en_lg_x2", ChallengeType.LOGIC, DifficultyLevel.EXTREME,
            "A lily pad doubles in size daily and covers a pond on day 48. On which day did it cover half?",
            listOf("Day 24", "Day 36", "Day 46", "Day 47"), 3),
        q("en_lg_x3", ChallengeType.LOGIC, DifficultyLevel.EXTREME,
            "A bat and ball cost $110 total. The bat costs $100 more than the ball. How much is the ball?",
            listOf("$10", "$5", "$15", "$20"), 1),
        q("en_lg_x4", ChallengeType.LOGIC, DifficultyLevel.EXTREME,
            "Complete the factorial sequence: 1, 2, 6, 24, 120, ...?",
            listOf("360", "600", "720", "840"), 2),
        q("en_lg_x5", ChallengeType.LOGIC, DifficultyLevel.EXTREME,
            "If 15% of a number is 45, what is one-third of that number?",
            listOf("90", "100", "120", "150"), 1)
    )

    // ==================== ARABIC TYPING PHRASES ====================
    private val arabicTyping = listOf(
        // EASY
        t("ar_tp_e1", DifficultyLevel.EASY, "صباح النشاط والعمل"),
        t("ar_tp_e2", DifficultyLevel.EASY, "أنا مستيقظ تماماً الآن"),
        t("ar_tp_e3", DifficultyLevel.EASY, "يوم جديد وفرصة جديدة"),
        t("ar_tp_e4", DifficultyLevel.EASY, "التركيز يصنع الفرق"),

        // MEDIUM
        t("ar_tp_m1", DifficultyLevel.MEDIUM, "استيقظت مبكراً لأنجز أهدافي اليوم بكل همة"),
        t("ar_tp_m2", DifficultyLevel.MEDIUM, "لا غفوة بعد الآن، العقل حاضر واليوم ينتظرني"),
        t("ar_tp_m3", DifficultyLevel.MEDIUM, "الخطوة الأولى نحو النجاح تبدأ بترك السرير فوراً"),
        t("ar_tp_m4", DifficultyLevel.MEDIUM, "انضباط الصباح يمنحني هدوءاً وقوة طوال اليوم"),

        // HARD
        t("ar_tp_h1", DifficultyLevel.HARD, "الساعة تدق الآن: أستيقظ بوعي كامل، أتنفس بعمق، وأبدأ يومي بثبات"),
        t("ar_tp_h2", DifficultyLevel.HARD, "لن أعود للنوم؛ كل دقيقة في هذا الصباح استثمار حقيقي في مستقبلي"),
        t("ar_tp_h3", DifficultyLevel.HARD, "الانضباط الذاتي يعني اختيار الهدف الأسمى بدلاً من الراحة المؤقتة"),
        t("ar_tp_h4", DifficultyLevel.HARD, "خطة اليوم واضحة: 100% تركيز، 0% تسويف، وانطلاقة قوية نحو الإنجاز"),

        // EXTREME
        t("ar_tp_x1", DifficultyLevel.EXTREME, "تيقّظ-2026: أتعهد بالاستيقاظ الكامل الآن دون غفوة، والالتزام بجدولي بدقة 100% منذ اللحظة الأولى!"),
        t("ar_tp_x2", DifficultyLevel.EXTREME, "التركيز العميق (Deep Focus) يتطلب عقلاً حاضراً؛ كتابة هذه الجملة تثبت أنني استيقظت بكامل وعيي."),
        t("ar_tp_x3", DifficultyLevel.EXTREME, "رمز اليقظة #409: النجاح لا يأتي بالمصادفة بل بتكرار العادات الصباحية المنضبطة يوماً بعد يوم."),
        t("ar_tp_x4", DifficultyLevel.EXTREME, "مهمة الفجر مكتملة! سأغادر السرير خلال 10 ثوانٍ، أشرب كوب ماء، وأستثمر هذا الصباح بأفضل شكل ممكن.")
    )

    // ==================== ENGLISH TYPING PHRASES ====================
    private val englishTyping = listOf(
        // EASY
        t("en_tp_e1", DifficultyLevel.EASY, "I am wide awake now"),
        t("en_tp_e2", DifficultyLevel.EASY, "Rise and own today"),
        t("en_tp_e3", DifficultyLevel.EASY, "Focus starts this morning"),
        t("en_tp_e4", DifficultyLevel.EASY, "No snooze only action"),

        // MEDIUM
        t("en_tp_m1", DifficultyLevel.MEDIUM, "I am fully awake and ready to build momentum today"),
        t("en_tp_m2", DifficultyLevel.MEDIUM, "Every disciplined morning creates a stronger version of me"),
        t("en_tp_m3", DifficultyLevel.MEDIUM, "Leaving bed right now beats ten more minutes of sleep"),
        t("en_tp_m4", DifficultyLevel.MEDIUM, "Sharp mind, steady breath, and clear priorities for today"),

        // HARD
        t("en_tp_h1", DifficultyLevel.HARD, "Discipline over comfort: 100% focus, 0% snooze, and full clarity starting right now."),
        t("en_tp_h2", DifficultyLevel.HARD, "The first hour of the morning sets the rhythm for every decision I make today."),
        t("en_tp_h3", DifficultyLevel.HARD, "I choose deliberate action over sleepy habits; my feet hit the floor immediately."),
        t("en_tp_h4", DifficultyLevel.HARD, "Precision check #24: I am alert, upright, and committed to executing my morning plan."),

        // EXTREME
        t("en_tp_x1", DifficultyLevel.EXTREME, "AwakeIQ-2026 Verification: I am 100% conscious, upright, and permanently silencing snooze mode right now!"),
        t("en_tp_x2", DifficultyLevel.EXTREME, "Protocol [Alpha-7]: Deep focus requires an awake mind; typing every symbol accurately proves I am truly up."),
        t("en_tp_x3", DifficultyLevel.EXTREME, "Dawn Checkpoint #809: Consistency compounds quietly every morning when discipline outlasts the urge to sleep."),
        t("en_tp_x4", DifficultyLevel.EXTREME, "Zero Excuses! Within 10 seconds I will stand up, drink water, and start my highest-leverage task cleanly.")
    )
}

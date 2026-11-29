package com.example.data.local

data class AlphabetItem(
    val upper: Char,
    val lower: Char,
    val namePronunciationAr: String,
    val soundHintAr: String,
    val exampleWord: String,
    val exampleAr: String,
    val emoji: String
)

object CurriculumSeedData {

    val levelCodes = listOf("A1", "A2", "B1", "B2", "C1", "C2")
    val levelNamesAr = listOf(
        "المبتدئ من الصفر",
        "الأساسي",
        "المتوسط",
        "فوق المتوسط",
        "المتقدم",
        "الإتقان"
    )

    val alphabet: List<AlphabetItem> = listOf(
        AlphabetItem('A', 'a', "إي", "يُنطق مثل الألف الممدودة أو الفتحة", "Apple", "تفاحة", "🍎"),
        AlphabetItem('B', 'b', "بي", "يُنطق مثل حرف الباء", "Ball", "كرة", "⚽"),
        AlphabetItem('C', 'c', "سي", "يُنطق كافاً غالباً أو سيناً قبل e, i, y", "Cat", "قطة", "🐱"),
        AlphabetItem('D', 'd', "دي", "يُنطق مثل حرف الدال", "Dog", "كلب", "🐶"),
        AlphabetItem('E', 'e', "إي", "يُنطق كالكسرة الخفيفة أو الياء", "Egg", "بيضة", "🥚"),
        AlphabetItem('F', 'f', "إف", "يُنطق مثل حرف الفاء", "Fish", "سمكة", "🐟"),
        AlphabetItem('G', 'g', "جي", "يُنطق جيماً قاهرية غالباً", "Girl", "فتاة", "👧"),
        AlphabetItem('H', 'h', "إيتش", "يُنطق مثل حرف الهاء", "Hat", "قبعة", "🎩"),
        AlphabetItem('I', 'i', "آي", "يُنطق كالكسرة أو آي", "Ice", "ثلج", "🧊"),
        AlphabetItem('J', 'j', "جاي", "يُنطق جيماً معطشة", "Juice", "عصير", "🧃"),
        AlphabetItem('K', 'k', "كي", "يُنطق مثل حرف الكاف", "Key", "مفتاح", "🔑"),
        AlphabetItem('L', 'l', "إل", "يُنطق مثل حرف اللام", "Lion", "أسد", "🦁"),
        AlphabetItem('M', 'm', "إم", "يُنطق مثل حرف الميم", "Moon", "قمر", "🌙"),
        AlphabetItem('N', 'n', "إن", "يُنطق مثل حرف النون", "Nose", "أنف", "👃"),
        AlphabetItem('O', 'o', "أو", "يُنطق مثل الضمة الممدودة", "Orange", "برتقالة", "🍊"),
        AlphabetItem('P', 'p', "بي (ثقيلة)", "باء ثقيلة مع نفخ هواء", "Pen", "قلم", "🖊️"),
        AlphabetItem('Q', 'q', "كيو", "يُنطق كو غالباً مع حرف u", "Queen", "ملكة", "👑"),
        AlphabetItem('R', 'r', "آر", "راء إنجليزية ناعمة", "Rain", "مطر", "🌧️"),
        AlphabetItem('S', 's', "إس", "يُنطق مثل حرف السين", "Sun", "شمس", "☀️"),
        AlphabetItem('T', 't', "تي", "يُنطق مثل حرف التاء", "Tree", "شجرة", "🌳"),
        AlphabetItem('U', 'u', "يو", "يُنطق كالفتحة الخفيفة أو يو", "Umbrella", "مظلة", "☂️"),
        AlphabetItem('V', 'v', "في", "فاء مهتزة بالشفة والأسنان", "Van", "شاحنة صغيرة", "🚐"),
        AlphabetItem('W', 'w', "دبليو", "يُنطق مثل حرف الواو", "Water", "ماء", "💧"),
        AlphabetItem('X', 'x', "إكس", "يُنطق كس", "Box", "صندوق", "📦"),
        AlphabetItem('Y', 'y', "واي", "يُنطق مثل حرف الياء", "Yellow", "أصفر", "💛"),
        AlphabetItem('Z', 'z', "زي", "يُنطق مثل حرف الزاي", "Zebra", "حمار وحشي", "🦓")
    )

    val vocabItems: List<VocabEntity> = listOf(
        // Level 0 (A1)
        VocabEntity(levelIndex = 0, word = "Apple", arabicTranslation = "تفاحة", arabicPronunciation = "أَبِل", emoji = "🍎", exampleEn = "I eat an apple every morning.", exampleAr = "آكل تفاحة كل صباح.", category = "طعام"),
        VocabEntity(levelIndex = 0, word = "Water", arabicTranslation = "ماء", arabicPronunciation = "ووتر", emoji = "💧", exampleEn = "Please give me a glass of water.", exampleAr = "من فضلك أعطني كوب ماء.", category = "طعام"),
        VocabEntity(levelIndex = 0, word = "Book", arabicTranslation = "كتاب", arabicPronunciation = "بُوك", emoji = "📖", exampleEn = "This book is very useful.", exampleAr = "هذا الكتاب مفيد جداً.", category = "دراسة"),
        VocabEntity(levelIndex = 0, word = "House", arabicTranslation = "منزل", arabicPronunciation = "هاوس", emoji = "🏠", exampleEn = "Our house is near the park.", exampleAr = "منزلنا قريب من الحديقة.", category = "مكان"),
        VocabEntity(levelIndex = 0, word = "Friend", arabicTranslation = "صديق", arabicPronunciation = "فْرِند", emoji = "🤝", exampleEn = "Ali is my best friend.", exampleAr = "علي هو أفضل صديق لي.", category = "أشخاص"),
        VocabEntity(levelIndex = 0, word = "Sun", arabicTranslation = "شمس", arabicPronunciation = "صَن", emoji = "☀️", exampleEn = "The sun is bright today.", exampleAr = "الشمس مشرقة اليوم.", category = "طبيعة"),
        VocabEntity(levelIndex = 0, word = "Car", arabicTranslation = "سيارة", arabicPronunciation = "كار", emoji = "🚗", exampleEn = "My father drives a blue car.", exampleAr = "والدي يقود سيارة زرقاء.", category = "مواصلات"),
        VocabEntity(levelIndex = 0, word = "Teacher", arabicTranslation = "معلم", arabicPronunciation = "تيتشر", emoji = "👩‍🏫", exampleEn = "The teacher explains the lesson clearly.", exampleAr = "المعلمة تشرح الدرس بوضوح.", category = "مهن"),
        VocabEntity(levelIndex = 0, word = "Coffee", arabicTranslation = "قهوة", arabicPronunciation = "كوفي", emoji = "☕", exampleEn = "I drink coffee in the morning.", exampleAr = "أشرب القهوة في الصباح.", category = "طعام"),
        VocabEntity(levelIndex = 0, word = "Family", arabicTranslation = "عائلة", arabicPronunciation = "فاميلي", emoji = "👨‍👩‍👧‍👦", exampleEn = "I love my family.", exampleAr = "أنا أحب عائلتي.", category = "أشخاص"),

        // Level 1 (A2)
        VocabEntity(levelIndex = 1, word = "Airport", arabicTranslation = "مطار", arabicPronunciation = "إيربورت", emoji = "✈️", exampleEn = "We arrived at the airport early.", exampleAr = "وصلنا إلى المطار مبكراً.", category = "سفر"),
        VocabEntity(levelIndex = 1, word = "Ticket", arabicTranslation = "تذكرة", arabicPronunciation = "تِكِت", emoji = "🎫", exampleEn = "I bought a train ticket online.", exampleAr = "اشتريت تذكرة قطار عبر الإنترنت.", category = "سفر"),
        VocabEntity(levelIndex = 1, word = "Kitchen", arabicTranslation = "مطبخ", arabicPronunciation = "كِتْشِن", emoji = "🍳", exampleEn = "Dinner is ready in the kitchen.", exampleAr = "العشاء جاهز في المطبخ.", category = "منزل"),
        VocabEntity(levelIndex = 1, word = "Weather", arabicTranslation = "طقس", arabicPronunciation = "ويذَر", emoji = "⛅", exampleEn = "The weather is mild today.", exampleAr = "الطقس معتدل اليوم.", category = "طبيعة"),
        VocabEntity(levelIndex = 1, word = "Doctor", arabicTranslation = "طبيب", arabicPronunciation = "دوكتور", emoji = "🩺", exampleEn = "You should visit a doctor.", exampleAr = "ينبغي أن تزور الطبيب.", category = "صحة"),
        VocabEntity(levelIndex = 1, word = "Market", arabicTranslation = "سوق", arabicPronunciation = "ماركِت", emoji = "🛒", exampleEn = "She buys fresh vegetables from the market.", exampleAr = "تشتري خضاراً طازجة من السوق.", category = "تسوق"),
        VocabEntity(levelIndex = 1, word = "Holiday", arabicTranslation = "عطلة", arabicPronunciation = "هوليدي", emoji = "🏖️", exampleEn = "We had a great holiday by the sea.", exampleAr = "قضينا عطلة رائعة بجانب البحر.", category = "سفر"),
        VocabEntity(levelIndex = 1, word = "Message", arabicTranslation = "رسالة", arabicPronunciation = "مِسِج", emoji = "💬", exampleEn = "Send me a message when you arrive.", exampleAr = "أرسل لي رسالة عندما تصل.", category = "تواصل"),

        // Level 2 (B1)
        VocabEntity(levelIndex = 2, word = "Experience", arabicTranslation = "خبرة / تجربة", arabicPronunciation = "إكسْبِيريَنس", emoji = "🎓", exampleEn = "She has five years of work experience.", exampleAr = "لديها خمس سنوات من خبرة العمل.", category = "عمل"),
        VocabEntity(levelIndex = 2, word = "Environment", arabicTranslation = "بيئة", arabicPronunciation = "إنفايرونمنت", emoji = "🌍", exampleEn = "Protecting the environment is everyone's duty.", exampleAr = "حماية البيئة واجب الجميع.", category = "مجتمع"),
        VocabEntity(levelIndex = 2, word = "Decision", arabicTranslation = "قرار", arabicPronunciation = "دِسِجَن", emoji = "⚖️", exampleEn = "Making the right decision takes thought.", exampleAr = "اتخاذ القرار الصحيح يحتاج تفكيراً.", category = "تفكير"),
        VocabEntity(levelIndex = 2, word = "Achieve", arabicTranslation = "يحقق", arabicPronunciation = "أتشيف", emoji = "🏆", exampleEn = "Hard work helps you achieve your goals.", exampleAr = "العمل الجاد يساعدك على تحقيق أهدافك.", category = "نجاح"),
        VocabEntity(levelIndex = 2, word = "Improve", arabicTranslation = "يحسّن", arabicPronunciation = "إمبروف", emoji = "📈", exampleEn = "Daily practice will improve your speaking.", exampleAr = "التدريب اليومي سيحسّن تحدثك.", category = "تعلم"),
        VocabEntity(levelIndex = 2, word = "Opportunity", arabicTranslation = "فرصة", arabicPronunciation = "أوبورتيونِتي", emoji = "🚪", exampleEn = "This job is a wonderful opportunity.", exampleAr = "هذه الوظيفة فرصة رائعة.", category = "عمل"),
        VocabEntity(levelIndex = 2, word = "Comfortable", arabicTranslation = "مريح", arabicPronunciation = "كَومفرتَبول", emoji = "🛋️", exampleEn = "This chair is very comfortable.", exampleAr = "هذا الكرسي مريح جداً.", category = "حياة"),
        VocabEntity(levelIndex = 2, word = "Advice", arabicTranslation = "نصيحة", arabicPronunciation = "أدفايس", emoji = "💡", exampleEn = "Thank you for your helpful advice.", exampleAr = "شكراً لك على نصيحتك المفيدة.", category = "تواصل"),

        // Level 3 (B2)
        VocabEntity(levelIndex = 3, word = "Ambition", arabicTranslation = "طموح", arabicPronunciation = "أمبِشَن", emoji = "🎯", exampleEn = "Her ambition drove her to start a company.", exampleAr = "طموحها دفعها لتأسيس شركة.", category = "نجاح"),
        VocabEntity(levelIndex = 3, word = "Reliable", arabicTranslation = "موثوق", arabicPronunciation = "ريلايَبول", emoji = "🔒", exampleEn = "We need a reliable partner for the project.", exampleAr = "نحتاج شريكاً موثوقاً للمشروع.", category = "صفات"),
        VocabEntity(levelIndex = 3, word = "Negotiate", arabicTranslation = "يفاوض", arabicPronunciation = "نِغوشيَيت", emoji = "🤝", exampleEn = "They met to negotiate the contract terms.", exampleAr = "التقوا للتفاوض حول شروط العقد.", category = "عمل"),
        VocabEntity(levelIndex = 3, word = "Consequence", arabicTranslation = "نتيجة / عاقبة", arabicPronunciation = "كونسِكوينس", emoji = "➡️", exampleEn = "Every choice carries a consequence.", exampleAr = "كل خيار يحمل نتيجة.", category = "تحليل"),
        VocabEntity(levelIndex = 3, word = "Efficient", arabicTranslation = "فعّال / كفؤ", arabicPronunciation = "إفِشَنت", emoji = "⚙️", exampleEn = "This new system is faster and more efficient.", exampleAr = "هذا النظام الجديد أسرع وأكثر كفاءة.", category = "تقنية"),
        VocabEntity(levelIndex = 3, word = "Perspective", arabicTranslation = "منظور / وجهة نظر", arabicPronunciation = "بيرسبِكتِف", emoji = "👁️", exampleEn = "Travel widens your perspective on life.", exampleAr = "السفر يوسّع منظورك للحياة.", category = "فكر"),
        VocabEntity(levelIndex = 3, word = "Adapt", arabicTranslation = "يتكيف", arabicPronunciation = "أدابت", emoji = "🦎", exampleEn = "Great teams adapt quickly to change.", exampleAr = "الفرق الرائعة تتكيف بسرعة مع التغيير.", category = "مهارات"),
        VocabEntity(levelIndex = 3, word = "Sustainable", arabicTranslation = "مستدام", arabicPronunciation = "سَستينَبول", emoji = "♻️", exampleEn = "Solar energy is a sustainable solution.", exampleAr = "الطاقة الشمسية حل مستدام.", category = "بيئة"),

        // Level 4 (C1)
        VocabEntity(levelIndex = 4, word = "Inevitable", arabicTranslation = "حتمي", arabicPronunciation = "إنِفِتَبول", emoji = "⏳", exampleEn = "Change is an inevitable part of growth.", exampleAr = "التغيير جزء حتمي من النمو.", category = "فكر"),
        VocabEntity(levelIndex = 4, word = "Meticulous", arabicTranslation = "دقيق جداً", arabicPronunciation = "مِتِكيولَس", emoji = "🔍", exampleEn = "She kept meticulous notes during research.", exampleAr = "احتفظت بملاحظات دقيقة جداً أثناء البحث.", category = "صفات"),
        VocabEntity(levelIndex = 4, word = "Scrutinize", arabicTranslation = "يمحّص / يدقق", arabicPronunciation = "سكروتِنايز", emoji = "🧐", exampleEn = "Auditors scrutinize every financial record.", exampleAr = "يدقق المراجعون في كل سجل مالي.", category = "أكاديمي"),
        VocabEntity(levelIndex = 4, word = "Resilient", arabicTranslation = "مرن وقادر على التعافي", arabicPronunciation = "رِزِليَنت", emoji = "💪", exampleEn = "Resilient learners turn setbacks into lessons.", exampleAr = "المتعلمون المرنون يحولون العثرات إلى دروس.", category = "صفات"),
        VocabEntity(levelIndex = 4, word = "Ubiquitous", arabicTranslation = "منتشر في كل مكان", arabicPronunciation = "يوبيكويتَس", emoji = "🌐", exampleEn = "Smartphones have become ubiquitous.", exampleAr = "أصبحت الهواتف الذكية منتشرة في كل مكان.", category = "تقنية"),
        VocabEntity(levelIndex = 4, word = "Pragmatic", arabicTranslation = "عملي / واقعي", arabicPronunciation = "براغماتِك", emoji = "🛠️", exampleEn = "Let us take a pragmatic approach to the problem.", exampleAr = "دعنا نتبع نهجاً عملياً لحل المشكلة.", category = "عمل"),
        VocabEntity(levelIndex = 4, word = "Mitigate", arabicTranslation = "يخفف من حدة", arabicPronunciation = "مِتِغيت", emoji = "🛡️", exampleEn = "Early planning helps mitigate risks.", exampleAr = "التخطيط المبكر يساعد على تخفيف المخاطر.", category = "إدارة"),
        VocabEntity(levelIndex = 4, word = "Elaborate", arabicTranslation = "يفصّل / يشرح بإسهاب", arabicPronunciation = "إلابوريت", emoji = "📝", exampleEn = "Could you elaborate on your proposal?", exampleAr = "هل يمكنك التفصيل في مقترحك؟", category = "أكاديمي"),

        // Level 5 (C2)
        VocabEntity(levelIndex = 5, word = "Ephemeral", arabicTranslation = "زائل / عابر", arabicPronunciation = "إفيمِرال", emoji = "🫧", exampleEn = "Fame can be fleeting and ephemeral.", exampleAr = "قد تكون الشهرة عابرة وزائلة.", category = "أدب"),
        VocabEntity(levelIndex = 5, word = "Serendipity", arabicTranslation = "صدفة سعيدة", arabicPronunciation = "سيرِندِبيتي", emoji = "🍀", exampleEn = "Meeting my mentor at that café was pure serendipity.", exampleAr = "لقاء مرشدي في ذلك المقهى كان صدفة سعيدة.", category = "أدب"),
        VocabEntity(levelIndex = 5, word = "Quintessential", arabicTranslation = "المثال الأبرز / الجوهري", arabicPronunciation = "كوينتِسِنشال", emoji = "👑", exampleEn = "Hospitality is the quintessential trait of this region.", exampleAr = "الكرم هو السمة الجوهرية الأبرز لهذه المنطقة.", category = "بلاغة"),
        VocabEntity(levelIndex = 5, word = "Eloquent", arabicTranslation = "فصيح / بليغ", arabicPronunciation = "إلوكوينت", emoji = "🎤", exampleEn = "The speaker delivered an eloquent address.", exampleAr = "ألقى المتحدث كلمة بليغة.", category = "بلاغة"),
        VocabEntity(levelIndex = 5, word = "Paradigm", arabicTranslation = "نموذج فكري", arabicPronunciation = "بارادايم", emoji = "📐", exampleEn = "Artificial intelligence triggered a paradigm shift.", exampleAr = "أحدث الذكاء الاصطناعي تحولاً في النموذج الفكري.", category = "أكاديمي"),
        VocabEntity(levelIndex = 5, word = "Juxtapose", arabicTranslation = "يضع جنباً إلى جنب للمقارنة", arabicPronunciation = "جاكستابوز", emoji = "↔️", exampleEn = "The novel juxtaposes tradition with modernity.", exampleAr = "تضع الرواية التقاليد جنباً إلى جنب مع الحداثة.", category = "أدب"),
        VocabEntity(levelIndex = 5, word = "Ineffable", arabicTranslation = "يعجز اللسان عن وصفه", arabicPronunciation = "إنِفَبول", emoji = "✨", exampleEn = "They stood in awe of the ineffable beauty.", exampleAr = "وقفوا منبهرين أمام الجمال الذي لا يوصف.", category = "أدب"),
        VocabEntity(levelIndex = 5, word = "Obfuscate", arabicTranslation = "يُعمّي / يُعتم المعنى", arabicPronunciation = "أوبفاسكيت", emoji = "🌫️", exampleEn = "Jargon should clarify ideas, not obfuscate them.", exampleAr = "المصطلحات يجب أن توضح الأفكار لا أن تعمّيها.", category = "بلاغة")
    )

    val grammarLessons: List<GrammarEntity> = listOf(
        GrammarEntity(
            levelIndex = 0,
            titleAr = "الفعل المساعد (to be: am / is / are)",
            ruleFormula = "I am | He/She/It is | You/We/They are",
            explanationAr = "نستخدم الفعل (to be) في المضارع للتعريف بالنفس والوصف. تأتي am مع الضمير I فقط، وتأتي is مع المفرد الغائب (he, she, it)، وتأتي are مع الجمع والمخاطب (you, we, they).",
            examplesSerialized = "I am a student.|أنا طالب.;;She is happy today.|هي سعيدة اليوم.;;They are good friends.|هم أصدقاء جيدون.",
            questionsSerialized = "She ___ an English teacher.|am,is,are|1|نستخدم is مع المفرد المؤنث she.;;We ___ ready to learn.|is,am,are|2|نستخدم are مع الضمير we.;;I ___ from Iraq.|is,are,am|2|الضمير I يأخذ am دائماً."
        ),
        GrammarEntity(
            levelIndex = 0,
            titleAr = "أدوات التعريف والتنكير (a / an / the)",
            ruleFormula = "a + ساكن | an + حرف متحرك (a,e,i,o,u) | the للمعرّف",
            explanationAr = "تُستخدم a قبل الاسم المفرد النكرة الذي يبدأ بصوت ساكن، وan قبل الاسم المفرد النكرة الذي يبدأ بصوت علة (a, e, i, o, u)، أما the فتُستخدم للشيء المحدد والمعروف.",
            examplesSerialized = "I have a book.|لدي كتاب.;;She eats an apple.|هي تأكل تفاحة.;;The sun is warm.|الشمس دافئة.",
            questionsSerialized = "He bought ___ umbrella.|a,an,the|1|كلمة umbrella تبدأ بصوت متحرك فنستخدم an.;;I saw ___ cat in the garden.|a,an,are|0|كلمة cat تبدأ بصوت ساكن نكرة فنستخدم a."
        ),
        GrammarEntity(
            levelIndex = 1,
            titleAr = "الماضي البسيط (Past Simple)",
            ruleFormula = "الفاعل + الفعل + ed (أو التصريف الثاني الشاذ)",
            explanationAr = "نستخدم الماضي البسيط للتعبير عن حدث وقع وانتهى في الماضي. للأفعال المنتظمة نضيف -ed مثل walk -> walked، وهناك أفعال شاذة يجب حفظها مثل go -> went و see -> saw.",
            examplesSerialized = "I visited my uncle yesterday.|زرت عمي أمس.;;He went to the airport early.|ذهب إلى المطار مبكراً.;;Did you buy a ticket?|هل اشتريت تذكرة؟",
            questionsSerialized = "Yesterday I ___ to the market.|go,went,goed|1|الفعل go شاذ وماضيه went.;;She ___ the door quickly.|opened,open,opens|0|الفعل open منتظم ونضيف له ed في الماضي.;;___ you see the doctor?|Do,Did,Was|1|للسؤال في الماضي البسيط نستخدم Did."
        ),
        GrammarEntity(
            levelIndex = 2,
            titleAr = "المضارع التام (Present Perfect)",
            ruleFormula = "have / has + التصريف الثالث (V3)",
            explanationAr = "نستخدم المضارع التام للتحدث عن تجارب حياتية سابقة دون تحديد وقتها، أو عن حدث بدأ في الماضي وما زال أثره مستمراً حتى الآن. نستخدم has مع المفرد وhave مع الباقي.",
            examplesSerialized = "I have visited Istanbul twice.|زرت إسطنبول مرتين.;;She has improved her English.|لقد حسّنت لغتها الإنجليزية.;;Have you ever tried sushi?|هل جربت السوشي من قبل؟",
            questionsSerialized = "He ___ finished his report.|have,has,had|1|مع الفاعل المفرد he نستخدم has.;;I have ___ many new words.|learn,learned,learning|1|بعد have نستخدم التصريف الثالث learned."
        ),
        GrammarEntity(
            levelIndex = 3,
            titleAr = "الجملة الشرطية الثانية (Second Conditional)",
            ruleFormula = "If + Past Simple , would + Verb",
            explanationAr = "نستخدم الشرطية الثانية للتعبير عن مواقف افتراضية أو خيالية في الحاضر أو المستقبل. لاحظ أننا نستخدم were مع جميع الضمائر في الصيغة الرسمية بعد if.",
            examplesSerialized = "If I had more time, I would read more books.|لو كان لدي وقت أكثر، لقرأت كتباً أكثر.;;If I were you, I would accept the offer.|لو كنت مكانك، لقبلت العرض.",
            questionsSerialized = "If I ___ rich, I would build a school.|am,were,will be|1|في الشرطية الثانية نستخدم الماضي أو were.;;She ___ come if you invited her.|would,will,did|0|جواب الشرط في الشرطية الثانية يبدأ بـ would."
        ),
        GrammarEntity(
            levelIndex = 4,
            titleAr = "المبني للمجهول (Passive Voice)",
            ruleFormula = "المفعول به + be (حسب الزمن) + التصريف الثالث (V3)",
            explanationAr = "نستخدم المبني للمجهول عندما يكون الحدث أو النتيجة أهم من الشخص الذي قام بالفعل، أو عندما يكون الفاعل غير معروف.",
            examplesSerialized = "The report was written carefully.|كُتب التقرير بعناية.;;English is spoken around the world.|تُتحدث الإنجليزية حول العالم.",
            questionsSerialized = "The window ___ by the storm.|broke,was broken,has break|1|المبني للمجهول في الماضي: was + التصريف الثالث broken.;;Coffee ___ in Brazil.|is grown,grows,is grow|0|is grown تعني تُزرع."
        ),
        GrammarEntity(
            levelIndex = 5,
            titleAr = "الانعكاس البلاغي بعد أدوات النفي (Inversion)",
            ruleFormula = "Never / Rarely / Seldom + فعل مساعد + فاعل + فعل أساسي",
            explanationAr = "في الأساليب الرسمية والأدبية المتقدمة (C2)، عندما نبدأ الجملة بعبارة نفي مثل Never أو Rarely أو Not only، نقلب ترتيب الفعل المساعد والفاعل للتأكيد.",
            examplesSerialized = "Never have I witnessed such dedication.|لم أشهد قط مثل هذا التفاني.;;Rarely does an opportunity like this arise.|نادراً ما تسنح فرصة كهذه.",
            questionsSerialized = "Rarely ___ he arrive late to meetings.|does,do,is|0|مع he نستخدم الفعل المساعد does قبل الفاعل.;;Never ___ I heard a more eloquent speech.|had,have,has|1|مع الضمير I نستخدم have في الانعكاس."
        )
    )

    val conversationLines: List<ConversationEntity> = listOf(
        // A1
        ConversationEntity(levelIndex = 0, topicAr = "التحية والتعارف", lineOrder = 1, speaker = "Omar", textEn = "Hello! How are you today?", textAr = "مرحباً! كيف حالك اليوم؟"),
        ConversationEntity(levelIndex = 0, topicAr = "التحية والتعارف", lineOrder = 2, speaker = "Sara", textEn = "I am fine, thank you. And you?", textAr = "أنا بخير، شكراً لك. وأنت؟"),
        ConversationEntity(levelIndex = 0, topicAr = "التحية والتعارف", lineOrder = 3, speaker = "Omar", textEn = "I am great! What is your name?", textAr = "أنا رائع! ما اسمك؟"),
        ConversationEntity(levelIndex = 0, topicAr = "التحية والتعارف", lineOrder = 4, speaker = "Sara", textEn = "My name is Sara. Nice to meet you.", textAr = "اسمي سارة. تشرفت بمعرفتك."),
        // A2
        ConversationEntity(levelIndex = 1, topicAr = "في محطة القطار", lineOrder = 1, speaker = "Traveler", textEn = "Excuse me, where is the train station?", textAr = "لو سمحت، أين تقع محطة القطار؟"),
        ConversationEntity(levelIndex = 1, topicAr = "في محطة القطار", lineOrder = 2, speaker = "Local", textEn = "Go straight ahead and turn left at the traffic light.", textAr = "امشِ مباشرة للأمام ثم انعطف يساراً عند الإشارة."),
        ConversationEntity(levelIndex = 1, topicAr = "في محطة القطار", lineOrder = 3, speaker = "Traveler", textEn = "How much is a single ticket to the center?", textAr = "كم سعر تذكرة ذهاب واحدة إلى وسط المدينة؟"),
        ConversationEntity(levelIndex = 1, topicAr = "في محطة القطار", lineOrder = 4, speaker = "Local", textEn = "It costs ten dollars. Have a safe trip!", textAr = "تكلفتها عشرة دولارات. رحلة آمنة!"),
        // B1
        ConversationEntity(levelIndex = 2, topicAr = "العمل والسفر", lineOrder = 1, speaker = "Layla", textEn = "What do you do for a living?", textAr = "ما هي مهنتك؟"),
        ConversationEntity(levelIndex = 2, topicAr = "العمل والسفر", lineOrder = 2, speaker = "Tariq", textEn = "I work as a software engineer. What about you?", textAr = "أعمل مهندس برمجيات. وماذا عنك؟"),
        ConversationEntity(levelIndex = 2, topicAr = "العمل والسفر", lineOrder = 3, speaker = "Layla", textEn = "I teach English. Have you ever travelled abroad?", textAr = "أُدرّس الإنجليزية. هل سافرت للخارج من قبل؟"),
        ConversationEntity(levelIndex = 2, topicAr = "العمل والسفر", lineOrder = 4, speaker = "Tariq", textEn = "Yes, I have visited Turkey and Malaysia for work.", textAr = "نعم، زرت تركيا وماليزيا للعمل."),
        // B2
        ConversationEntity(levelIndex = 3, topicAr = "مراجعة تقرير عمل", lineOrder = 1, speaker = "Nora", textEn = "Could you give me some feedback on my quarterly report?", textAr = "هل يمكنك إعطائي ملاحظاتك حول تقريري الربع سنوي؟"),
        ConversationEntity(levelIndex = 3, topicAr = "مراجعة تقرير عمل", lineOrder = 2, speaker = "Kareem", textEn = "Certainly. It is clearly structured, though the introduction could be shorter.", textAr = "بالتأكيد. الترتيب واضح، رغم أن المقدمة يمكن أن تكون أقصر."),
        ConversationEntity(levelIndex = 3, topicAr = "مراجعة تقرير عمل", lineOrder = 3, speaker = "Nora", textEn = "I appreciate your honesty. What else would you suggest?", textAr = "أقدّر صراحتك. ماذا تقترح أيضاً؟"),
        ConversationEntity(levelIndex = 3, topicAr = "مراجعة تقرير عمل", lineOrder = 4, speaker = "Kareem", textEn = "If I were you, I would add a brief summary chart at the top.", textAr = "لو كنت مكانك لأضفت رسماً ملخصاً مختصراً في البداية."),
        // C1
        ConversationEntity(levelIndex = 4, topicAr = "مستقبل العمل عن بُعد", lineOrder = 1, speaker = "Dr. Huda", textEn = "Do you think remote work is sustainable in the long run?", textAr = "هل تعتقدين أن العمل عن بُعد مستدام على المدى الطويل؟"),
        ConversationEntity(levelIndex = 4, topicAr = "مستقبل العمل عن بُعد", lineOrder = 2, speaker = "Zaid", textEn = "It largely hinges on how effectively teams adapt their communication.", textAr = "يعتمد إلى حد كبير على مدى فعالية تكيّف الفرق في تواصلها."),
        ConversationEntity(levelIndex = 4, topicAr = "مستقبل العمل عن بُعد", lineOrder = 3, speaker = "Dr. Huda", textEn = "Nevertheless, studies show productivity often rises when commutes disappear.", textAr = "ومع ذلك، تُظهر الدراسات أن الإنتاجية ترتفع غالباً عند اختفاء التنقل اليومي."),
        ConversationEntity(levelIndex = 4, topicAr = "مستقبل العمل عن بُعد", lineOrder = 4, speaker = "Zaid", textEn = "I tend to agree, provided organizations mitigate feelings of isolation.", textAr = "أميل للموافقة، بشرط أن تخفف المؤسسات من مشاعر العزلة."),
        // C2
        ConversationEntity(levelIndex = 5, topicAr = "مفهوم النجاح", lineOrder = 1, speaker = "Amira", textEn = "The notion of success is inherently subjective and culturally fluid.", textAr = "مفهوم النجاح ذاتي بطبيعته ومتغير ثقافياً."),
        ConversationEntity(levelIndex = 5, topicAr = "مفهوم النجاح", lineOrder = 2, speaker = "Sami", textEn = "Precisely; it hinges upon what an individual deems meaningful.", textAr = "بالضبط؛ إنه يتوقف على ما يعتبره الفرد ذا قيمة ومعنى."),
        ConversationEntity(levelIndex = 5, topicAr = "مفهوم النجاح", lineOrder = 3, speaker = "Amira", textEn = "One might argue that relentless ambition sometimes eclipses contentment.", textAr = "قد يجادل البعض بأن الطموح الجامح يطغى أحياناً على القناعة."),
        ConversationEntity(levelIndex = 5, topicAr = "مفهوم النجاح", lineOrder = 4, speaker = "Sami", textEn = "That is a compelling perspective; balance remains quintessential.", textAr = "هذه وجهة نظر مقنعة؛ يظل التوازن هو الجوهر الأهم.")
    )

    val readingPassages: List<ReadingEntity> = listOf(
        ReadingEntity(
            levelIndex = 0,
            titleAr = "توم وكلبه الصغير",
            textEn = "Tom has a small dog. The dog is brown and very friendly. Every morning, Tom walks with his dog in the green park near his house.",
            textAr = "لدى توم كلب صغير. الكلب بني اللون وودود جداً. كل صباح، يتمشى توم مع كلبه في الحديقة الخضراء القريبة من منزله.",
            questionAr = "أين يتمشى توم مع كلبه كل صباح؟",
            optionsCsv = "في المدرسة,في الحديقة القريبة من منزله,في السوق",
            correctIndex = 1,
            explanationAr = "ذكر النص: Tom walks with his dog in the green park near his house."
        ),
        ReadingEntity(
            levelIndex = 1,
            titleAr = "عطلة الصيف في القرية",
            textEn = "Last summer, our family visited my grandmother in the village. The weather was fresh and cool. We picked ripe fruit from the garden and told stories until sunset.",
            textAr = "في الصيف الماضي، زارت عائلتنا جدتي في القرية. كان الطقس منعشاً ولطيفاً. قطفنا فاكهة ناضجة من الحديقة وحكينا القصص حتى غروب الشمس.",
            questionAr = "كيف كان الطقس في القرية؟",
            optionsCsv = "حار جداً,ممطر وعاصف,منعش ولطيف",
            correctIndex = 2,
            explanationAr = "ورد في النص: The weather was fresh and cool."
        ),
        ReadingEntity(
            levelIndex = 2,
            titleAr = "سر إتقان اللغات",
            textEn = "Learning a new language requires patience and consistency. Many learners quit too early, yet those who practice for just fifteen minutes every day steadily gain confidence and fluency.",
            textAr = "يتطلب تعلم لغة جديدة الصبر والاستمرارية. يستسلم كثير من المتعلمين مبكراً، لكن أولئك الذين يتدربون لمدة خمس عشرة دقيقة فقط كل يوم يكتسبون الثقة والطلاقة بثبات.",
            questionAr = "ما العامل الذي يساعد المتعلم على اكتساب الطلاقة؟",
            optionsCsv = "الحفظ لمرة واحدة في الشهر,التدرب اليومي المستمر ولو لـ 15 دقيقة,تجنب التحدث",
            correctIndex = 1,
            explanationAr = "ذكر النص أن التدرب 15 دقيقة يومياً يمنح الثقة والطلاقة."
        ),
        ReadingEntity(
            levelIndex = 3,
            titleAr = "التقنية والتواصل الإنساني",
            textEn = "Although modern messaging apps have made global communication effortless, psychologists warn that relying solely on screens may weaken authentic face-to-face empathy.",
            textAr = "على الرغم من أن تطبيقات المراسلة الحديثة جعلت التواصل العالمي سهلاً، يحذر علماء النفس من أن الاعتماد على الشاشات وحدها قد يُضعف التعاطف الحقيقي وجهاً لوجه.",
            questionAr = "ما التحذير الذي يطرحه علماء النفس؟",
            optionsCsv = "التقنية بطيئة جداً,الاعتماد على الشاشات فقط قد يضعف التعاطف المباشر,تطبيقات المراسلة مكلفة",
            correctIndex = 1,
            explanationAr = "النص يشير إلى أن الاعتماد الحصري على الشاشات قد يضعف التفاعل والتعاطف المباشر."
        ),
        ReadingEntity(
            levelIndex = 4,
            titleAr = "العمل الجماعي والسياسات البيئية",
            textEn = "Addressing climate change demands coordinated collective action; individual lifestyle changes, however admirable, cannot substitute for systemic innovation and policy reform.",
            textAr = "تتطلب معالجة التغير المناخي عملاً جماعياً منسقاً؛ فالتغييرات الفردية في نمط الحياة، مهما كانت جديرة بالتقدير، لا تغني عن الابتكار المؤسسي وإصلاح السياسات.",
            questionAr = "ما الفكرة الرئيسية في الفقرة؟",
            optionsCsv = "الجهود الفردية تكفي وحدها,لا بد من عمل جماعي وإصلاح سياسات مع الجهود الفردية,التغير المناخي غير مهم",
            correctIndex = 1,
            explanationAr = "تؤكد الفقرة ضرورة العمل الجماعي المنسق وإصلاح السياسات إلى جانب الجهود الفردية."
        ),
        ReadingEntity(
            levelIndex = 5,
            titleAr = "اللغة والفكر",
            textEn = "Language is far more than a passive conduit for pre-formed ideas; through metaphor and nuance, it actively sculpts the very contours of what human minds are able to conceive.",
            textAr = "اللغة ليست مجرد قناة سلبية تنقل أفكاراً جاهزة؛ بل إنها من خلال الاستعارة والدقائق التعبيرية تنحت بفاعلية حدود ما تستطيع العقول البشرية تصوره.",
            questionAr = "كيف يصف النص دور اللغة؟",
            optionsCsv = "مجرد أداة نقل محايدة,تشكّل بفاعلية حدود ما نتصوره,تمنع التفكير الإبداعي",
            correctIndex = 1,
            explanationAr = "يرى النص أن اللغة تنحت وتشكل حدود ما يستطيع العقل تصوره."
        )
    )

    val stories: List<StoryEntity> = listOf(
        StoryEntity(
            levelIndex = 0,
            titleAr = "القطة والفأر الذكي",
            titleEn = "The Cat and the Clever Mouse",
            textEn = "A hungry cat saw a tiny mouse near the kitchen door. The mouse ran quickly behind a wooden box. The cat waited for an hour and fell asleep. Quietly, the clever mouse walked out and went safely home.",
            textAr = "رأت قطة جائعة فأراً صغيراً قرب باب المطبخ. ركض الفأر بسرعة خلف صندوق خشبي. انتظرت القطة ساعة ثم غفت. بهدوء، خرج الفأر الذكي وعاد إلى بيته بأمان.",
            moralAr = "الهدوء والتفكير السريع ينقذان من المواقف الصعبة."
        ),
        StoryEntity(
            levelIndex = 1,
            titleAr = "الهدية الأجمل",
            titleEn = "The Most Beautiful Gift",
            textEn = "Ali wanted to surprise his mother on her birthday. He saved his pocket money for two whole weeks. On Friday morning, he bought a bright yellow flower and wrote a thank-you card. When his mother saw it, she smiled warmly and hugged him.",
            textAr = "أراد علي مفاجأة والدته في عيد ميلادها. وفّر مصروفه لأسبوعين كاملين. في صباح الجمعة، اشترى زهرة صفراء مشرقة وكتب بطاقة شكر. عندما رأتها أمه ابتسمت بدفء وعانقته.",
            moralAr = "الاهتمام والامتنان أغلى من ثمن الهدية."
        ),
        StoryEntity(
            levelIndex = 2,
            titleAr = "الرحلة التي تأخرت",
            titleEn = "The Delayed Flight",
            textEn = "Nora missed her morning flight because of heavy city traffic. At first she felt disappointed, but instead of giving up, she spoke politely with the airline agent. She caught the evening plane and met a writer on board who inspired her next project.",
            textAr = "فاتت نورا رحلتها الصباحية بسبب الازدحام المروري الشديد. شعرت بخيبة أمل في البداية، لكنها بدلاً من الاستسلام تحدثت بلطف مع موظف الطيران. لحقت بطائرة المساء وتعرفت على كاتب ألهمها لمشروعها القادم.",
            moralAr = "المرونة وتحويل العقبات قد يفتحان فرصاً غير متوقعة."
        ),
        StoryEntity(
            levelIndex = 3,
            titleAr = "المكتبة القديمة",
            titleEn = "The Old Bookshop",
            textEn = "In a quiet corner of the city stood a small bookshop filled with dusty shelves. Its owner, Mr. Hassan, knew every book by heart. Whenever a young student stepped inside looking lost, he never just handed over a title; he listened to their curiosity and opened a new world.",
            textAr = "في زاوية هادئة من المدينة كان هناك متجر كتب صغير مليء بالرفوف المغبرة. كان صاحبه الأستاذ حسن يحفظ كل كتاب عن ظهر قلب. كلما دخل طالب حائر، لم يكن يكتفي بإعطائه عنوان كتاب، بل يستمع لشغفه ويفتح له عالماً جديداً.",
            moralAr = "المعلم الحقيقي يوقظ الفضول قبل أن يقدم المعلومة."
        )
    )

    val writingPrompts: List<WritingPromptEntity> = listOf(
        WritingPromptEntity(levelIndex = 0, promptAr = "أنا أشرب القهوة كل صباح", expectedEn = "i drink coffee every morning", hintAr = "استخدم: I + drink + coffee + every morning"),
        WritingPromptEntity(levelIndex = 0, promptAr = "هي معلمة جيدة", expectedEn = "she is a good teacher", hintAr = "تذكر أداة النكرة a قبل الصفة والمفرد"),
        WritingPromptEntity(levelIndex = 0, promptAr = "لدي كتاب جديد", expectedEn = "i have a new book", hintAr = "have = لدي / أملك"),
        WritingPromptEntity(levelIndex = 1, promptAr = "ذهبنا إلى المطار أمس", expectedEn = "we went to the airport yesterday", hintAr = "الماضي من go هو went"),
        WritingPromptEntity(levelIndex = 1, promptAr = "الطقس جميل اليوم", expectedEn = "the weather is nice today", hintAr = "weather = الطقس"),
        WritingPromptEntity(levelIndex = 2, promptAr = "أريد أن أحسن لغتي الإنجليزية", expectedEn = "i want to improve my english", hintAr = "improve = يحسن"),
        WritingPromptEntity(levelIndex = 2, promptAr = "هل سافرت للخارج من قبل؟", expectedEn = "have you ever travelled abroad", hintAr = "ابدأ بـ Have you ever"),
        WritingPromptEntity(levelIndex = 3, promptAr = "لو كنت مكانك لقبلت العرض", expectedEn = "if i were you i would accept the offer", hintAr = "الشرطية الثانية: If I were you, I would..."),
        WritingPromptEntity(levelIndex = 4, promptAr = "التخطيط المبكر يخفف المخاطر", expectedEn = "early planning mitigates risks", hintAr = "mitigate = يخفف"),
        WritingPromptEntity(levelIndex = 5, promptAr = "التوازن يظل جوهرياً للنجاح", expectedEn = "balance remains quintessential for success", hintAr = "quintessential = جوهري / أساسي")
    )
}

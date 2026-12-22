// قاموس رموز مفسر الأحلام (مدمج بالكامل بدون إنترنت) — همس الظلال
package com.example.data.content

data class DreamSymbol(
    val id: String,
    val title: String,
    val keywords: List<String>,
    val interpretation: String,
    val reflection: String,
    val question: String
)

object DreamSymbolsDictionary {

    val symbols: List<DreamSymbol> = listOf(
        DreamSymbol(
            id = "water",
            title = "ماء / بحر / سباحة",
            keywords = listOf("ماء", "مياه", "بحر", "محيط", "سباحه", "اسبح", "غرق", "موج", "امواج", "نهر"),
            interpretation = "يعكس الماء في عالم الأحلام عمق مشاعرك وما يجري في لاوعيك بعيداً عن الضوضاء اليومية. صفاؤه يدل على سكينة عاطفية وتدفّق سلس للحياة، بينما يعبر اضطرابه أو موجه العالي عن توتر مكتوم أو تحوّل شعوري يطلب منك أن تعترف به بهدوء.",
            reflection = "المشاعر تشبه الماء؛ إن منعت جريانها تراكمت، وإن فهمت مجراها حملتك بسلام.",
            question = "ما الشعور الذي تحاول تجاوزه مؤخراً بدلاً من أن تصغي إلى رسالته؟"
        ),
        DreamSymbol(
            id = "flying",
            title = "طيران",
            keywords = listOf("طيران", "اطير", "يطير", "تطير", "تحليق", "احلق", "طرت", "جناح", "اجنحه"),
            interpretation = "الطيران في المنام لغة الروح حين تتوق إلى الحرية والارتفاع فوق ثقل الضغوط والتوقعات. كلما كان التحليق هادئاً وواثقاً دلّ على شعور بالقوة الداخلية والوضوح، أما الترنح أو الخوف أثناءه فيشير إلى تردد أمام خطوة تمنحك مساحة أوسع.",
            reflection = "الأجنحة الحقيقية تنبت في داخلك حين تخفّف عن قلبك ما لا يخصه.",
            question = "ما العبء الذي لو تركته اليوم لشعرت بأنك ترتفع من جديد؟"
        ),
        DreamSymbol(
            id = "falling",
            title = "سقوط",
            keywords = listOf("سقوط", "اسقط", "يسقط", "تسقط", "سقطت", "وقوع", "اوقع", "هوي", "هاويه", "انهيار"),
            interpretation = "يمثل السقوط إحساساً مؤقتاً بفقدان السيطرة أو خشية الخذلان والفشل في أمر تعلّق به قلبك كثيراً. كثيراً ما يزورنا هذا الرمز حين نحمل مسؤولية تفوق طاقتنا أو نقف على حافة قرار مصيري لم نحسمه بعد.",
            reflection = "ليست كل لحظة سقوط نهاية؛ أحياناً تكون دعوة لإرخاء قبضتك عمّا لم يعد يسندك.",
            question = "في أي جانب من حياتك تشعر أنك بحاجة إلى أرضٍ أكثر ثباتاً؟"
        ),
        DreamSymbol(
            id = "snake",
            title = "ثعبان",
            keywords = listOf("ثعبان", "افعي", "افعى", "حيه", "حنش", "عقرب", "لدغ", "سم"),
            interpretation = "يحمل الثعبان وجهين متقابلين في الرموز العميقة: تحذير من خطر مخفي أو قلق يلتف حول تفكيرك، وفي الوقت ذاته حكمة كامنة وطاقة تجدّد وتغيير. مراقبة سلوكه في الحلم تكشف هل تخشى تهديداً خارجياً أم تحوّلاً داخلياً مؤجلاً.",
            reflection = "ليس كل ما يخيفك عدواً صريحاً؛ بعضه حقيقة مستترة تنتظر أن تراها بوضوح.",
            question = "هل هناك أمر تتجنب النظر إليه مباشرة رغم أنك تشعر بوجوده حولك؟"
        ),
        DreamSymbol(
            id = "house",
            title = "بيت / غرفة",
            keywords = listOf("بيت", "منزل", "غرفه", "دار", "سكن", "قصر", "شقه", "جدران", "سقف"),
            interpretation = "البيت في الحلم هو خريطة ذاتك الداخلية بكل طوابقها الظاهرة وغرفها المغلقة. البيت الواسع المضيء يعكس اتساعاً وطمأنينة نفسية، أما الغرف المهجورة أو الضيقة فتدل على ذكريات مؤجلة أو قيود داخلية تطلب منك إعادة الترتيب والاهتمام.",
            reflection = "كما تعتني بمكان إقامتك، تحتاج غرف روحك إلى هواء وضوء متجدد.",
            question = "أي غرفة في داخلك أغلقت بابها منذ زمن وتحتاج اليوم إلى زيارة هادئة؟"
        ),
        DreamSymbol(
            id = "mirror",
            title = "مرآة",
            keywords = listOf("مراه", "مرايه", "انعكاس", "وجهي", "صورتي", "مرايا"),
            interpretation = "تواجهك المرآة بحقيقتك دون أقنعة أو مجاملات، وتكشف العلاقة الدقيقة بين ما تبدو عليه وما تشعر به فعلاً. إن كانت صورتك صافية فذلك علامة انسجام ووضوح، أما الضباب أو الكسر فيعكسان حيرة تجاه صورتك الذاتية أو خوفاً من الحكم.",
            reflection = "ما تراه في المرآة لا يطلب منك الكمال، بل يطلب صدق الاعتراف.",
            question = "ما الصفة التي تتردّد في تقبّلها حين تنظر إلى نفسك بصدق؟"
        ),
        DreamSymbol(
            id = "door",
            title = "باب",
            keywords = listOf("باب", "ابواب", "بوابه", "عتبه", "مدخل", "مخرج"),
            interpretation = "يرمز الباب إلى لحظات الانتقال والقرارات الفاصلة بين فصل قديم ومرحلة تنتظر خطوتك الأولى. الباب المفتوح يلوّح بفرصة حاضرة أو قبول جديد، بينما يدل الباب المغلق على حدود ضرورية أو تردد يحتاج إلى صبر قبل أن ينفرج.",
            reflection = "بعض الأبواب لا تنتظر القوة لفتحها، بل تنتظر أن تختار التوقيت الصحيح.",
            question = "ما الباب الذي تشعر أنه حان الوقت لطرقِه أو إغلاقه بهدوء؟"
        ),
        DreamSymbol(
            id = "key",
            title = "مفتاح",
            keywords = listOf("مفتاح", "مفاتيح", "اقفال"),
            interpretation = "المفتاح علامة رمزية على الحلول المستترة والقدرة على فتح أبواب كانت تبدو موصدة أمامك طويلاً. امتلاكه في الحلم يعكس يقظة وعيك بوجود مخرج قريب، بينما يرمز ضياعه إلى حيرة عابرة أو بحثك عن إجابة داخل المكان الخطأ.",
            reflection = "كثيراً ما نحمل المفتاح في أيدينا بينما نواصل البحث عن الباب في الخارج.",
            question = "ما اللغز الذي تظنه معقداً وقد يكون حلّه أقرب مما تتخيل؟"
        ),
        DreamSymbol(
            id = "rain",
            title = "مطر",
            keywords = listOf("مطر", "امطار", "شتاء", "غيث", "هطول", "تمطر", "بلل", "غيمه"),
            interpretation = "يحمل المطر معنى التنقية العميقة، فهو يغسل غبار التعب ويوقظ الأرض العطشى بعد انتظار طويل. قد يشير أحياناً إلى حزن لطيف يحتاج مساحة للخروج، أو إلى بداية خصبة تُنبت في حياتك هدوءاً وفرصاً لم تتوقعها.",
            reflection = "المطر لا يُفسد السماء؛ إنه يعيد للأرض قدرتها على الإزهار من جديد.",
            question = "ما الذي تحتاج أن تغسله من ذاكرتك لتفسح مجالاً لبداية أنقى؟"
        ),
        DreamSymbol(
            id = "darkness",
            title = "ظلام",
            keywords = listOf("ظلام", "عتمه", "مظلم", "سواد", "ظلمه", "ليل حالك", "ظل"),
            interpretation = "الظلام في الأحلام يرمز إلى المجهول والمساحات التي لم يصلها وضوح وعيك بعد. ليس بالضرورة نذير سوء، لكنه يعكس خوفاً طبيعياً مما لا تراه عينك أو مرحلة سكون عميقة تسبق انبلاج فجر جديد في تفكيرك.",
            reflection = "لا يحمل الظلام سوى ما ينتظر شعاعاً هادئاً يكشف ملامحه الحقيقية.",
            question = "ما المنطقة المجهولة في حياتك التي تثير قلقك لأنك لم تستكشفها بعد؟"
        ),
        DreamSymbol(
            id = "light",
            title = "ضوء / شمس",
            keywords = listOf("ضوء", "نور", "شمس", "شروق", "فجر", "صباح", "اشراق", "لمعه", "سراج"),
            interpretation = "الضوء والشمس رمزان لليقظة والوضوح واستعادة الأمل بعد فترة من الضباب أو الحيرة. ظهورهما في الحلم يشير إلى فكرة مشرقة أو إدراك حقيقي يعيد ترتيب أولوياتك ويمنح قلبك دفئاً وطمأنينة متجددة.",
            reflection = "شعاع واحد صادق يكفي لتبديد ساعات طويلة من الظلال.",
            question = "ما الحقيقة الواضحة التي أصبحت جاهزاً لتراها بضوء النهار اليوم؟"
        ),
        DreamSymbol(
            id = "cat",
            title = "قطة",
            keywords = listOf("قطه", "قط", "هر", "هره", "بسه", "قطط"),
            interpretation = "تجسّد القطة الاستقلالية الهادئة والحدس الرقيق والحذر الذكي في الاقتراب أو الابتعاد. حضورها في الحلم قد يذكّرك بحاجتك إلى حماية مساحتك الشخصية أو الثقة بإحساسك الداخلي حين تتداخل الإشارات من حولك.",
            reflection = "النعومة لا تنفي الحذر، والهدوء قد يخفي يقظةً بالغة.",
            question = "أين تحتاج أن تتمسك باستقلاليتك وحدودك برفق وثبات؟"
        ),
        DreamSymbol(
            id = "dog",
            title = "كلب",
            keywords = listOf("كلب", "كلاب", "جرو"),
            interpretation = "يمثل الكلب في الأحلام الوفاء العميق، والحماية، والصداقة التي تصمد في أوقات الضيق. إن بدا ودوداً فذلك يطمئنك بوجود سند صادق أو حاجة لصحبة حقيقية، أما نباحه أو مطاردته فقد يلفت انتباهك إلى وفاءٍ مختبَر أو توتر في علاقة قريبة.",
            reflection = "الأوفياء قلّة، لكن حضورهم يحرس الروح من برد الوحدة.",
            question = "من هم الأشخاص الذين تشعر بأمان حقيقي بمجرد وجودهم بقربك؟"
        ),
        DreamSymbol(
            id = "child",
            title = "طفل",
            keywords = listOf("طفل", "طفله", "رضيع", "مولود", "صبي", "بنت صغيره", "اولاد"),
            interpretation = "يرمز الطفل إلى البدايات البريئة والمشاريع التي لا تزال في مهدها، كما يعكس صوت الطفل الداخلي فيك وما يحتاجه من حنان واهتمام. قد يشير أيضاً إلى مسؤولية قادمة أو دعوة للنظر إلى الحياة بدهشة أقل تعقيداً.",
            reflection = "كل فكرة عظيمة تبدأ صغيرة وهشة وتطلب رعايةً لا قسوة.",
            question = "أي جزء بريء في داخلك أهملته وسط زحام المسؤوليات اليومية؟"
        ),
        DreamSymbol(
            id = "transport",
            title = "طائرة / قطار",
            keywords = listOf("طائره", "مطار", "قطار", "محطه", "سفر", "رحله", "تذكره"),
            interpretation = "تشير الطائرة أو القطار إلى مسار سريع للتغيير والانتقال من مرحلة إلى أخرى أكثر اتساعاً. اللحاق بهما يعبّر عن جاهزية وطموح نحو الهدف، بينما يعبر فواتهما عن قلق من التأخر أو خوف من تفويت فرصة مهمة.",
            reflection = "الاتجاه الذي تختاره أهم بكثير من سرعة القطار الذي تركبه.",
            question = "هل تمضي الآن في المسار الذي تريده أنت أم الذي توقّعه الآخرون؟"
        ),
        DreamSymbol(
            id = "mountain",
            title = "جبل",
            keywords = listOf("جبل", "قمه", "جبال", "صخره", "تسلق", "هضبه"),
            interpretation = "يمثل الجبل الطموح العالي والتحديات الكبيرة التي تصقل صبرك وعزيمتك أثناء الصعود. الوقوف عند القمة يبشّر بنظرة شاملة وإنجاز مستحق، أما صعوبة التسلق فتذكّرك بأن العقبات الضخمة تُعبَر بخطوات صغيرة متواصلة.",
            reflection = "لا يصعد الجبل من يخشى الريح، بل من يثق بصلابة خطوته.",
            question = "ما التحدي الذي يبدو شاهقاً اليوم لكنه سيمنحك رؤية أوسع حين تتجاوزه؟"
        ),
        DreamSymbol(
            id = "clock",
            title = "ساعة",
            keywords = listOf("ساعه", "وقت", "زمن", "عقارب", "منبه", "دقيقه", "تاخر"),
            interpretation = "ترتبط الساعة بوعيك العميق بالوقت والقلق من الفوات أو الضغط المرتبط بالمواعيد والتوقعات. الساعة المتوقفة قد تعبّر عن لحظة ماضية عالقة في ذاكرتك، بينما تشير دقّاتها الواضحة إلى حاجتك لمراجعة أولوياتك قبل أن يسرقك الاستعجال.",
            reflection = "ليست المشكلة في قلة الوقت، بل في منحه لما لا يمنحك سلاماً.",
            question = "ما الأمر الذي تستعجل حدوثه رغم أن توقيته لم ينضج بعد؟"
        ),
        DreamSymbol(
            id = "death",
            title = "موت",
            keywords = listOf("موت", "ميت", "وفاه", "قبر", "جنازه", "يموت", "مات"),
            interpretation = "الموت في لغة الرموز العميقة نادراً ما يعني النهاية الحرفية، بل يدل غالباً على تحوّل جذري وإغلاق فصل قديم لم يعد يشبهك لتبدأ حياة أخرى أكثر وعياً. إنه توديعٌ لعادة أو دور أو جرح قديم قبل أن تولد نسختك التالية.",
            reflection = "كل ولادة جديدة تسبقها نهاية هادئة لمرحلة استنفدت معناها.",
            question = "ما المرحلة القديمة أو العادة التي حان وقت توديعها ليتجدد طريقك؟"
        ),
        DreamSymbol(
            id = "wedding",
            title = "عرس",
            keywords = listOf("عرس", "زفاف", "زواج", "عروس", "عريس", "فرح", "حفله"),
            interpretation = "يجسّد العرس فكرة الاتحاد والالتزام وتحقيق انسجام جديد بين جانبين من حياتك أو شخصيتك. قد يعكس تغييراً اجتماعياً قريباً أو تطلعاً إلى استقرار عاطفي وعلاقة قائمة على المودة والوضوح.",
            reflection = "أجمل اتحاد يبدأ حين تتوافق رغبة قلبك مع قناعة عقلك.",
            question = "ما الالتزام الذي تفكر في تبنيه وتتساءل إن كان يناسب روحك؟"
        ),
        DreamSymbol(
            id = "fire",
            title = "حريق",
            keywords = listOf("حريق", "نار", "لهب", "شعله", "احتراق", "يحترق", "دخان", "جمره"),
            interpretation = "النار عنصر مزدوج بين الغضب المشتعل والتطهير الذي يحرق الشوائب ليُفسح المجال لبداية نقية. الحريق الخارج عن السيطرة يدل على انفعال مكبوت يستنزفك، أما اللهب الهادئ فيرمز إلى شغف حيّ يضيء طريقك.",
            reflection = "الغضب نارٌ خامدة ما إن توجهها بالوعي حتى تصبح دفئاً لا دماراً.",
            question = "ما الشيء الذي تشعر أنه يشتعل داخلك ويطلب تعبيراً هادئاً وواضحاً؟"
        ),
        DreamSymbol(
            id = "illness",
            title = "مرض",
            keywords = listOf("مرض", "مريض", "الم", "تعب", "مستشفي", "مستشفى", "حمى", "دواء"),
            interpretation = "يشير المرض في الحلم إلى الإنهاك النفسي أو الجسدي وحاجتك الملحة إلى التوقف وإعادة الشحن بعيداً عن الضغط المتواصل. إنه جرس لطيف يهمس بأن تجاهل التعب لفترة طويلة يدفع الروح للبحث عن استراحة إجبارية.",
            reflection = "الراحة ليست هروباً من الواجب، بل احترام لحدود طاقتك الإنسانية.",
            question = "ما الإشارات التي يرسلها جسدك وقلبك ولم تمنحها انتباهك الكافي؟"
        ),
        DreamSymbol(
            id = "chase",
            title = "مطاردة",
            keywords = listOf("مطارده", "يطارد", "تطارد", "يطاردني", "هروب", "اهرب", "اركض", "لحق", "ملاحقه"),
            interpretation = "المطاردة من أكثر الرموز صدقاً في التعبير عن محاولة الهروب من مشكلة أو شعور مؤلم ترفض مواجهته. كلما استمر الركض تضخم حجم ما يلاحقك، وحين تلتفت إليه في وعيك يبدأ ثقله بالتراجع تدريجياً.",
            reflection = "ما تهرب منه يظل يتبعك حتى تقف وتسمع ما يريد قوله.",
            question = "ما الموقف أو القرار الذي تتجنّب مواجهته رغم علمك أنه ينتظرك؟"
        ),
        DreamSymbol(
            id = "window",
            title = "نافذة",
            keywords = listOf("نافذه", "شباك", "نوافذ", "ستاره", "اطلاله"),
            interpretation = "النافذة ترمز إلى منظور جديد وأفق واسع يتنفس منه عقلك حين تضيق به الجدران اليومية. النظر من نافذة مشرقة يعبّر عن تطلع للأمام وانفتاح على فرص قادمة، أما الزجاج المغلق أو المتسخ فقد يدل على رؤية ضبابية مؤقتة.",
            reflection = "تغيير زاوية النظر يبدّل حجم المشكلة قبل أن يتغير الواقع.",
            question = "كيف قد يبدو قلقك الحالي لو نظرت إليه من نافذة أوسع وأهدأ؟"
        ),
        DreamSymbol(
            id = "phone",
            title = "هاتف / اتصال",
            keywords = listOf("هاتف", "جوال", "موبايل", "اتصال", "مكالمه", "رساله", "تلفون", "رنين"),
            interpretation = "يعبّر الهاتف عن حاجتك للتواصل العميق أو انتظارك لرسالة وكلمة حاسمة تضع حداً للصمت. فقدان الإشارة أو تعطل الجهاز يشير إلى شعور بعدم الفهم أو انقطاع خيط تواصل مهم بينك وبين من حولك.",
            reflection = "أحياناً ننتظر اتصالاً من الخارج بينما الصوت الأهم قادم من الداخل.",
            question = "ما الرسالة التي تتمنى أن تصل إليك أو أن تملك شجاعة إرسالها؟"
        ),
        DreamSymbol(
            id = "money",
            title = "نقود",
            keywords = listOf("نقود", "مال", "فلوس", "ذهب", "عمله", "دراهم", "دولار", "محفظه", "ثروه"),
            interpretation = "النقود في الرموز النفسية لا تختصر الثراء المادي، بل ترمز إلى تقديرك لذاتك، وشعورك بالأمان، والطاقة التي تستثمرها في مشاريعك. خسارتها قد تعبر عن خوف من نقص القيمة أو الأمان، والعثور عليها يدل على اكتشاف مورد داخلي جديد.",
            reflection = "قيمتك الحقيقية تسبق ما تحمله في يديك وتبقى حين يتبدّل كل شيء.",
            question = "أين تستثمر طاقتك اليوم... وهل يعود ذلك عليك بطمأنينة حقيقية؟"
        ),
        DreamSymbol(
            id = "lock",
            title = "قفل",
            keywords = listOf("قفل", "مغلق", "موصد", "اقفلت", "مسكر"),
            interpretation = "يشير القفل إلى أسرار تحرسها بعناية أو عوائق مؤقتة تمنعك من المضي بسلاسة في خطوة معينة. كما يعبّر أحياناً عن حاجة صحية للحماية والخصوصية حين تشعر بأن الآخرين يقتربون أكثر مما تطمئن له.",
            reflection = "ليست كل الأقفال سجوناً؛ بعضها حدودٌ صُمّمت لحفظ سلامك.",
            question = "ما الذي تحرص على إبقائه خلف قفل... وهل حان وقت فتحه أم صيانته؟"
        ),
        DreamSymbol(
            id = "bridge",
            title = "جسر",
            keywords = listOf("جسر", "كوبري", "عبور", "اعبر", "معبر", "ضفه"),
            interpretation = "الجسر علامة واضحة على العبور والانتقال الواعي من حال إلى آخر، وإيجاد حل وسط يربط بين ضفتين متباعدتين. عبوره بثقة يرمز إلى قدرتك على تجاوز فجوة أو خلاف، أما اهتزازه فيعكس تردداً قبل خطوة تغيير مهمة.",
            reflection = "لا يُبنى الجسر ليُسكَن فوقه، بل ليعبر بك إلى أرض أرحب.",
            question = "ما المرحلة الانتقالية التي تقف على جسرها الآن بين الأمس والغد؟"
        ),
        DreamSymbol(
            id = "stairs",
            title = "سلالم",
            keywords = listOf("سلالم", "سلم", "درج", "اصعد", "صعود", "انزل", "نزول", "عتبات"),
            interpretation = "تجسّد السلالم فكرة التقدم التدريجي والصعود خطوةً بعد خطوة نحو نضج أو إنجاز أعلى. الصعود يشير إلى طموح ونمو، بينما قد يدل النزول على رحلة تأمل هادئة نحو الجذور والذاكرة لفهم ما ينقصك اليوم.",
            reflection = "القمة لا تطلب قفزة مستحيلة، بل درجةً واحدة متقنة في كل مرة.",
            question = "ما الدرجة الصغيرة التي إن صعدتها اليوم قرّبتك من هدفك؟"
        ),
        DreamSymbol(
            id = "storm",
            title = "عاصفة",
            keywords = listOf("عاصفه", "رياح", "ريح", "رعد", "برق", "اعصار", "غبار"),
            interpretation = "تعكس العاصفة اضطراباً داخلياً وتوتراً متراكماً يبلغ ذروته قبل أن يصفو الجو مجدداً. ورغم قسوتها الظاهرة، غالباً ما تحمل العواصف في معناها العميق تغييراً قادماً ينزع ما لم يعد ثابتاً في حياتك.",
            reflection = "بعد كل عاصفة قوية يغدو الهواء أنقى والرؤية أكثر اتساعاً.",
            question = "ما الثابت الذي يمكنك التمسك به حين تشتد الرياح حولك؟"
        ),
        DreamSymbol(
            id = "bird",
            title = "طائر",
            keywords = listOf("طائر", "عصفور", "حمامه", "نسر", "صقر", "طيور", "غراب"),
            interpretation = "الطائر رسول السماء والحرية والأفكار الخفيفة التي تحلق فوق هموم الأرض. تحليقه قريباً منك يبشّر بخبر منتظر أو إلهام مفاجئ، أما القفص فيرمز إلى شوقك للتعبير عن ذاتك بحرية دون قيود.",
            reflection = "الأحلام تشبه الطيور؛ إن أحسنت استقبالها حملتك إلى آفاق واسعة.",
            question = "ما الرسالة أو الفكرة التي تحلّق حولك مؤخراً ولم تتوقف لإصغائها؟"
        ),
        DreamSymbol(
            id = "lion",
            title = "أسد",
            keywords = listOf("اسد", "ليث", "شبل", "اسود", "زئير"),
            interpretation = "يرمز الأسد إلى الشجاعة الفطرية والقوة الهادئة والحضور المؤثر، أو إلى سلطة تشعر بثقلها في حياتك. مواجهته بثبات تعكس نضج ثقتك بنفسك وقدرتك على قيادة موقف صعب بحكمة واتزان.",
            reflection = "الشجاعة الحقيقية لا تحتاج إلى زئير؛ يكفي حضورها الواثق.",
            question = "أين في حياتك تحتاج اليوم أن تُظهر شجاعتك بدلاً من التراجع؟"
        ),
        DreamSymbol(
            id = "wolf",
            title = "ذئب",
            keywords = listOf("ذئب", "ذئاب", "عواء"),
            interpretation = "يجسّد الذئب الغريزة اليقظة والحدس الحاد والاعتماد على النفس في البيئات القاسية. قد يشير إلى شخص أو ظرف يختبر حذرك، كما يذكّرك بقوة صمودك وقدرتك على قراءة النوايا خلف الظلال.",
            reflection = "الحدس الحاد ليس سوء ظن، بل يقظة تحمي خطاك في الليل.",
            question = "هل تصغي إلى إحساسك الفطري حين يهمس لك بضرورة الحذر؟"
        ),
        DreamSymbol(
            id = "butterfly",
            title = "فراشة",
            keywords = listOf("فراشه", "فراشات", "شرنقه"),
            interpretation = "الفراشة أرقّ رموز التحوّل والجمال والانبعاث بعد فترة صبرٍ طويلة في العتمة. ظهورها يشير إلى أن تغييراً لطيفاً ينضج داخلك الآن، وسيخرج في وقته أكثر خفة وألواناً وإشراقاً.",
            reflection = "ما تشعر به الآن ضيقاً قد يكون الشرنقة التي تصنع بها أجنحتك.",
            question = "أي تحوّل هادئ تلاحظ ملامحه تتشكّل في شخصيتك هذه الأيام؟"
        ),
        DreamSymbol(
            id = "tree",
            title = "شجرة",
            keywords = listOf("شجره", "اشجار", "غابه", "غصن", "جذور", "ورق شجر", "نخله"),
            interpretation = "ترمز الشجرة إلى النمو المتزن، والانتماء، والجذور العميقة التي تربطك بعائلتك وماضيك وقيمك الثابتة. خضرتها وثمارها دلالة على عطاء متواصل، بينما تشير أغصانها اليابسة إلى جانب يحتاج عناية وتجديداً.",
            reflection = "كلما تعمقت جذورك في الأرض، صمدت فروعك أمام أقوى الرياح.",
            question = "ما القيمة أو العلاقة التي تمثل جذور الأمان في حياتك؟"
        ),
        DreamSymbol(
            id = "lake",
            title = "بحيرة",
            keywords = listOf("بحيره", "بركه", "غدير", "ماء ساكن"),
            interpretation = "البحيرة الساكنة مرآة للهدوء العميق والتأمل الصافي الذي يريك قاع مشاعرك دون اضطراب. ظهورها يبشّر بفترة استقرار نفسي أو يدعوك إلى الابتعاد مؤقتاً عن الضجيج كي تسمع أفكارك بوضوح.",
            reflection = "حين تسكن المياه، تعكس السماء بأدق نجومها.",
            question = "متى كانت آخر مرة منحت فيها ذهنك ساعةً من السكون التام؟"
        ),
        DreamSymbol(
            id = "glass",
            title = "زجاج",
            keywords = listOf("زجاج", "بلور", "كاس", "مكسور", "شظايا"),
            interpretation = "يعكس الزجاج الشفافية والوضوح، وفي الوقت نفسه الهشاشة والخوف من الانكسار العاطفي أو انكشاف السر. انكساره في الحلم يشير إلى توتر في ثقة أو علاقة، أو إلى نهاية صورة غير واقعية كنت تتشبث بها.",
            reflection = "الهشاشة ليست عيباً، بل دعوة لتعامل أرقّ مع القلوب الصادقة.",
            question = "ما الأمر الشفاف الذي تخشى أن ينكسر لو تحدّثت عنه بصراحة؟"
        ),
        DreamSymbol(
            id = "ring",
            title = "خاتم",
            keywords = listOf("خاتم", "خواتم", "دبله", "عهد"),
            interpretation = "يمثل الخاتم الالتزام والدائرة المكتملة والعهود التي تربطك بأشخاص أو مبادئ راسخة. ارتداؤه يعكس شعوراً بالاتصال والمسؤولية، بينما يرمز فقده إلى قلق من فتور علاقة أو وعد لم يكتمل بعد.",
            reflection = "الدائرة الكاملة تذكّرنا بأن ما نعطيه بصدق يعود إلينا.",
            question = "ما الوعد أو العلاقة التي تستحق منك اليوم اهتماماً ووضوحاً أكبر؟"
        ),
        DreamSymbol(
            id = "paper",
            title = "ورقة",
            keywords = listOf("ورقه", "اوراق", "رساله ورقيه", "صحيفه", "صفحه", "كتابه", "قلم"),
            interpretation = "الورقة البيضاء رمز للبدايات المفتوحة والقدر الذي لم يُخطّ سطره الأخير بعد، بينما تشير الورقة المكتوبة إلى حقيقة أو ذكرى أو قرار يحتاج قراءة واعية. تمزيقها يعبر عن رغبة في محو فصل قديم والانطلاق من جديد.",
            reflection = "كل يوم جديد صفحة بيضاء تنتظر الكلمات التي تختار كتابتها.",
            question = "لو كان بيدك كتابة سطر جديد في حكايتك الآن، ماذا ستكتب؟"
        ),
        DreamSymbol(
            id = "book",
            title = "كتاب",
            keywords = listOf("كتاب", "كتب", "مكتبه", "روايه", "مجلد", "اقرا"),
            interpretation = "الكتاب خزانة المعرفة والذاكرة والأسرار المكتوبة التي تنتظر من يفتحها بتأنٍّ. تصفحه يدل على بحثك عن فهم أعمق لموقف أو لشخصية ما، والعثور على كتاب قديم قد يذكّرك بحكمة عرفتها قديماً ونسيتها وسط الانشغال.",
            reflection = "بعض الإجابات لا تأتي فجأة، بل تنتظرك بين سطرين لم تنتبه لهما.",
            question = "ما الدرس القديم الذي حان الوقت لإعادة قراءته بعين اليوم؟"
        ),
        DreamSymbol(
            id = "moon",
            title = "قمر",
            keywords = listOf("قمر", "هلال", "بدر", "ضوء القمر", "قمري"),
            interpretation = "القمر سيد الحدس والمشاعر الخفية التي تظهر حين ينام صخب النهار. البدر يعبّر عن اكتمال شعور أو وضوح عاطفي يبلغ ذروته، بينما يشير الهلال إلى بداية هادئة ونمو رقيق لا يزال في أوله.",
            reflection = "حتى في نصف نوره، يظل القمر دليلاً يضيء طريق السائرين ليلاً.",
            question = "ما الشعور الخفي الذي يسطع في قلبك كلما حلّ السكون؟"
        ),
        DreamSymbol(
            id = "forest",
            title = "غابة / متاهة",
            keywords = listOf("متاهه", "تائه", "ضياع", "طريق مظلم", "ضائع", "تيه"),
            interpretation = "الضياع أو المتاهة يعكسان حيرة حقيقية أمام كثرة الخيارات وتداخل الأصوات من حولك. وجودك داخلها لا يعني أنك فقدت الطريق إلى الأبد، بل يشير إلى أنك تبحث عن بوصلتك الشخصية وسط توقعات متعارضة.",
            reflection = "من يتيه قليلاً عن الطرق المرسومة قد يعثر على دربه الأصيل.",
            question = "ما الصوت الذي تحاول تهدئته كي تسمع اتجاهك الخاص بوضوح؟"
        ),
        DreamSymbol(
            id = "star",
            title = "نجوم / سماء",
            keywords = listOf("نجمه", "نجوم", "سماء", "كوكب", "فضاء", "مجره"),
            interpretation = "تمثل النجوم والسماء الواسعة الأمل البعيد، والإلهام، والشعور بأن حياتك أرحب من أي قلق صغير يحيط بك اليوم. تأملها في الحلم يجدّد يقينك بأن الظلام لا يملك الكلمة الأخيرة.",
            reflection = "لا ترى النجوم إلا حين تكون السماء حالكةً بما يكفي.",
            question = "ما الحلم البعيد الذي لا يزال يضيء في سماء خيالك رغم مرور الوقت؟"
        )
    )

    private data class IndexedSymbol(
        val symbol: DreamSymbol,
        val normalizedTitle: String,
        val titleVariants: Set<String>,
        val normalizedKeywords: List<String>,
        val keywordVariants: Set<String>,
        val bigrams: Set<String>
    )

    private val defaultIndex: List<IndexedSymbol> by lazy { buildIndex(dreamSymbols) }

    private fun buildIndex(pool: List<DreamSymbol>): List<IndexedSymbol> =
        pool.map { symbol ->
            val normTitle = normalizeArabic(symbol.title)
            val titleTokens = tokenizeArabic(normTitle)
            val normKeywords = symbol.keywords.map { normalizeArabic(it) }.filter { it.isNotBlank() }
            val kwVariants = buildSet {
                normKeywords.forEach { kw ->
                    add(kw)
                    tokenizeArabic(kw).forEach { token -> addAll(expandArabicVariants(token)) }
                }
            }
            val titleVars = buildSet {
                titleTokens.forEach { addAll(expandArabicVariants(it)) }
            }
            val grams = extractBigrams(normTitle + " " + normKeywords.joinToString(" "))
            IndexedSymbol(
                symbol = symbol,
                normalizedTitle = normTitle,
                titleVariants = titleVars,
                normalizedKeywords = normKeywords,
                keywordVariants = kwVariants,
                bigrams = grams
            )
        }

    fun normalizeArabic(input: String): String {
        return input
            .replace(Regex("[\\u064B-\\u065F\\u0670\\u0640]"), "") // Remove tashkeel & tatweel
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ٱ', 'ا')
            .replace('ة', 'ه')
            .replace('ى', 'ي')
            .replace('ؤ', 'و')
            .replace('ئ', 'ي')
            .replace(Regex("[^\\p{L}\\p{N}\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
            .lowercase()
    }

    private fun tokenizeArabic(normalized: String): List<String> =
        normalized.split(" ").filter { it.isNotBlank() }

    private fun expandArabicVariants(rawWord: String): Set<String> {
        val word = rawWord.trim()
        if (word.isEmpty()) return emptySet()
        return buildSet {
            add(word)
            // Strip common conjunction/preposition prefixes (و، ف، ب، ل، ك)
            val candidates = mutableListOf(word)
            if (word.length >= 4 && word[0] in charArrayOf('و', 'ف', 'ب', 'ل', 'ك')) {
                candidates.add(word.substring(1))
            }
            candidates.toList().forEach { base ->
                add(base)
                // With / without definite article "ال"
                if (base.startsWith("ال") && base.length > 3) {
                    val noAl = base.substring(2)
                    add(noAl)
                    candidates.add(noAl)
                } else if (base.length >= 2) {
                    add("ال$base")
                }
            }
            // Strip common singular/plural/feminine suffixes
            candidates.toList().forEach { base ->
                if (base.length >= 4) {
                    when {
                        base.endsWith("ات") -> {
                            val stem = base.dropLast(2)
                            if (stem.length >= 2) {
                                add(stem)
                                add("${stem}ه")
                            }
                        }
                        base.endsWith("ون") || base.endsWith("ين") || base.endsWith("ان") -> {
                            val stem = base.dropLast(2)
                            if (stem.length >= 2) add(stem)
                        }
                        base.endsWith("يه") -> {
                            val stem = base.dropLast(2)
                            if (stem.length >= 2) add(stem)
                        }
                        base.endsWith("ه") && base.length >= 3 -> add(base.dropLast(1))
                    }
                }
                if (base.length >= 5 && (base.startsWith("ت") || base.startsWith("ي") || base.startsWith("ا"))) {
                    val withoutFirst = base.substring(1)
                    if (withoutFirst.length >= 3) add(withoutFirst)
                }
            }
        }
    }

    private fun extractBigrams(text: String): Set<String> {
        val compact = text.replace(" ", "")
        if (compact.length < 2) return if (compact.isNotEmpty()) setOf(compact) else emptySet()
        return buildSet {
            for (i in 0 until compact.length - 1) {
                add(compact.substring(i, i + 2))
            }
        }
    }

    fun analyzeDream(
        dreamText: String,
        pool: List<DreamSymbol> = dreamSymbols
    ): List<DreamSymbol> = analyzeDreamDetailed(dreamText, pool).matches.map { it.symbol }

    fun analyzeDreamDetailed(
        dreamText: String,
        pool: List<DreamSymbol> = dreamSymbols
    ): DreamAnalysisResult {
        val cleaned = normalizeArabic(dreamText)
        if (cleaned.isEmpty()) return DreamAnalysisResult(emptyList(), emptyList())

        val rawTokens = tokenizeArabic(cleaned)
        val tokenVariantLists = rawTokens.map { expandArabicVariants(it) }
        val inputAllVariants = tokenVariantLists.flatten().toSet()
        val index = if (pool === dreamSymbols) defaultIndex else buildIndex(pool)

        val scoredMatches = ArrayList<DreamSearchMatch>()

        for (entry in index) {
            var score = 0
            var hitCount = 0

            // 1. Direct phrase match against full normalized title
            if (entry.normalizedTitle.length >= 2 && cleaned.contains(entry.normalizedTitle)) {
                score += 12
                hitCount += 1
            }

            // 2. Multi-word keyword phrase matches
            for (kw in entry.normalizedKeywords) {
                if (kw.contains(" ") && cleaned.contains(kw)) {
                    score += 10
                    hitCount += 1
                }
            }

            // 3. Token-by-token matches (supports AL-prefix, prefixes, singular/plural, counts repetitions)
            for (tokenVars in tokenVariantLists) {
                var matchedToken = false
                if (tokenVars.any { it.length >= 2 && it in entry.titleVariants }) {
                    score += 6
                    hitCount += 1
                    matchedToken = true
                }
                if (tokenVars.any { it.length >= 2 && it in entry.keywordVariants }) {
                    score += 5
                    hitCount += 1
                    matchedToken = true
                }
                if (!matchedToken) {
                    val partialHit = entry.normalizedKeywords.any { kw ->
                        !kw.contains(" ") && kw.length >= 3 && tokenVars.any { tv ->
                            tv.length >= 3 && (tv == kw || (tv.length >= 4 && kw.startsWith(tv)) || (kw.length >= 4 && tv.startsWith(kw)))
                        }
                    }
                    if (partialHit) {
                        score += 2
                        hitCount += 1
                    }
                }
            }

            if (score > 0) {
                scoredMatches.add(DreamSearchMatch(entry.symbol, score, hitCount))
            }
        }

        if (scoredMatches.isNotEmpty()) {
            val sorted = scoredMatches.sortedWith(
                compareByDescending<DreamSearchMatch> { it.score }
                    .thenByDescending { it.hitCount }
                    .thenBy { it.symbol.title }
            )
            return DreamAnalysisResult(matches = sorted, suggestions = emptyList())
        }

        // Smart suggestions when no exact symbol matches
        val queryGrams = extractBigrams(inputAllVariants.joinToString(" "))
        val similar = index
            .map { entry ->
                val overlap = if (queryGrams.isEmpty() || entry.bigrams.isEmpty()) 0
                else queryGrams.count { it in entry.bigrams }
                entry.symbol to overlap
            }
            .filter { it.second >= 2 }
            .sortedByDescending { it.second }
            .take(6)
            .map { it.first }

        val fallback = if (similar.isNotEmpty()) {
            similar
        } else {
            val popularIds = listOf("water", "flying", "falling", "mirror", "moon", "key")
            popularIds.mapNotNull { pid -> pool.firstOrNull { it.id == pid } }
        }

        return DreamAnalysisResult(matches = emptyList(), suggestions = fallback)
    }
}

data class DreamSearchMatch(
    val symbol: DreamSymbol,
    val score: Int,
    val hitCount: Int
)

data class DreamAnalysisResult(
    val matches: List<DreamSearchMatch>,
    val suggestions: List<DreamSymbol>
)


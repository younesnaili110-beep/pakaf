package com.example.data

object AlgerianBacCurriculum {

    val dailyMotivationalQuotes: List<String> = listOf(
        "النجاح في البكالوريا لا يحتاج عبقرية، بل انضباطاً يومياً هادئاً.",
        "كل تمرين تحله اليوم هو نقطة مضمونة يوم الامتحان.",
        "تعب المراجعة مؤقت، أما فرحة النجاح فسترافقك طويلاً.",
        "ابدأ بخطوة صغيرة متقنة، فالمثابرة تهزم التراكم.",
        "لا تقارن بدايتك بنهاية غيرك؛ ركز على تقدمك اليومي.",
        "25 دقيقة من التركيز الحقيقي أفضل من 3 ساعات بالتشتت.",
        "المنهاج الجزائري واضح ومحدد؛ افهم الفكرة ثم طبّق على المواضيع الرسمية."
    )

    val lessons: List<BacLesson> = listOf(
        BacLesson(
            id = "math_exp_func",
            title = "الدالة الأسية النيبيرية (exp)",
            subject = "الرياضيات",
            streamIds = listOf("SE", "MT", "TM_GC", "TM_GE", "TM_GM", "TM_GP", "GE"),
            unitTitle = "التحليل — المحور الأول",
            explanation = "الدالة الأسية هي الدالة الوحيدة القابلة للاشتقاق على ℝ بحيث f'(x) = f(x) و f(0) = 1. تتميز بكونها موجبة تماماً على ℝ ومتزايدة تماماً، وتحوّل الجمع إلى جداء: e^(a+b) = e^a · e^b.",
            summary20Min = "• e^x > 0 دوماً على ℝ.\n• النهايات الشهيرة: lim(-∞) e^x = 0 ، lim(+∞) e^x = +∞ ، lim(+∞) e^x/x^n = +∞ ، lim(-∞) x^n·e^x = 0 ، lim(0) (e^x - 1)/x = 1.\n• المشتقة: (e^u)' = u' · e^u.\n• إشارة المشتقة تتبع إشارة u' أو العامل المضروب في e^x لأن e^x > 0 دائماً.",
            definitions = listOf(
                "العدد النيبيري e" to "العدد الحقيقي الوحيد الذي يحقق ln(e) = 1 وقيمته التقريبية 2.718.",
                "التزايد المقارن" to "تتفوق الدالة الأسية على كثيرات الحدود عند +∞ وتغلبها نحو الصفر عند -∞.",
                "المعادلة التفاضلية y' = ay + b" to "حلولها العامة من الشكل y(x) = C·e^(ax) - b/a حيث C ثابت حقيقي."
            ),
            tricks = listOf(
                "لإزالة حالة عدم التعيين عند +∞: أخرج e^x كعامل مشترك مباشرة.",
                "لإزالة حالة عدم التعيين عند -∞: انشر العبارة لتظهر x·e^x التي تؤول إلى 0.",
                "في المناقشة البيانية الوسيطية: اعزل الوسيط m أولاً ثم حدد نوع المناقشة (أفقية، مائلة، أو دورانية)."
            ),
            commonMistakes = listOf(
                "الاعتقاد بأن e^x يمكن أن ينعدم أو يصبح سالباً.",
                "نسيان اشتقاق الأس u(x) عند حساب (e^u)'.",
                "الخلط بين نهاية (e^x - 1)/x عند 0 ونهاية e^x/x عند +∞."
            ),
            comparisonHeaders = "الدالة الأسية e^x" to "الدالة اللوغاريتمية ln(x)",
            comparisonRows = listOf(
                ComparisonRow("مجموعة التعريف", "ℝ = ]-∞ , +∞[", "]0 , +∞["),
                ComparisonRow("الإشارة", "موجبة تماماً دائماً", "سالبة في ]0,1[ وموجبة في ]1,+∞["),
                ComparisonRow("المشتقة", "(e^x)' = e^x", "(ln x)' = 1/x"),
                ComparisonRow("العلاقة العكسية", "e^(ln x) = x (x > 0)", "ln(e^x) = x (x ∈ ℝ)")
            ),
            exercises = listOf(
                LessonExercise(
                    question = "احسب النهاية: lim(x→+∞) (x² + 1) / e^x",
                    hint = "فرّق الكسر واستعمل التزايد المقارن e^x / x² → +∞.",
                    solution = "(x²+1)/e^x = x²/e^x + 1/e^x → 0 + 0 = 0 لأن e^x/x² → +∞ عند +∞."
                ),
                LessonExercise(
                    question = "حل في ℝ المعادلة: e^(2x) - 3e^x + 2 = 0",
                    hint = "ضع متغيراً مساعداً X = e^x مع شرط X > 0.",
                    solution = "X² - 3X + 2 = 0 ⇔ (X-1)(X-2) = 0 ⇔ e^x = 1 أو e^x = 2 ⇔ x = 0 أو x = ln(2)."
                )
            ),
            formulas = listOf(
                "e^(a+b) = e^a · e^b",
                "(e^u(x))' = u'(x) · e^u(x)",
                "lim(x→0) (e^x - 1) / x = 1",
                "lim(x→+∞) e^x / x^n = +∞"
            )
        ),
        BacLesson(
            id = "phys_rc_circuit",
            title = "الظواهر الكهربائية — ثنائي القطب RC",
            subject = "الفيزياء",
            streamIds = listOf("SE", "MT", "TM_GC", "TM_GE", "TM_GM", "TM_GP"),
            unitTitle = "الوحدة الثالثة — الكهرباء",
            explanation = "يدرس هذا الدرس تطور التوتر الكهربائي بين طرفي مكثفة أثناء الشحن والتفريغ عبر ناقل أومي مقاومته R، وتحديد ثابت الزمن τ = R·C والطاقة المخزنة في المكثفة.",
            summary20Min = "• قانون جمع التوترات في الشحن: uC + uR = E ⇒ R·C·(duC/dt) + uC = E.\n• حل المعادلة في الشحن: uC(t) = E(1 - e^(-t/τ)).\n• في التفريغ: uC(t) = E·e^(-t/τ).\n• ثابت الزمن: τ = R·C (وحدته الثانية s)، يمثل زمن بلوغ 63% من E في الشحن أو بقاء 37% في التفريغ.\n• الطاقة المخزنة: Ec(t) = ½·C·uC²(t).",
            definitions = listOf(
                "سعة المكثفة C" to "النسبة q / uC وحدتها الفاراد (F)، تقيس قدرة المكثفة على تخزين الشحنة.",
                "ثابت الزمن τ" to "الزمن المميز لتطور ثنائي القطب RC ويساوي τ = R·C، يحدد بيانياً بتقاطع المماس عند t=0 مع المقارب.",
                "النظام الدائم" to "يبلغ عملياً عند t ≈ 5τ حيث تصبح المكثفة مشحونة كلياً وينعدم التيار i = 0."
            ),
            tricks = listOf(
                "لإثبات تجانس τ = R·C بالتحليل البعدي: [R] = [U]/[I] و [C] = [I]·[T]/[U] ومنه [τ] = [T].",
                "زمن نصف الشحن t½ = τ · ln(2) ≈ 0.693 τ.",
                "تأكد دائماً من تحويل السعة من μF (×10⁻⁶) أو mF (×10⁻³) إلى الفاراد قبل الحساب."
            ),
            commonMistakes = listOf(
                "نسيان تحويل المقاومة من kΩ إلى Ω أو السعة من μF إلى F.",
                "كتابة إشارة سالبة خاطئة لشدة التيار في التفريغ دون احترام جهة الاصطلاح.",
                "الخلط بين عبارة الطاقة الأعظمية ½CE² وزمن بلوغ نصف الطاقة الأعظمية."
            ),
            comparisonHeaders = "حالة الشحن" to "حالة التفريغ",
            comparisonRows = listOf(
                ComparisonRow("المعادلة التفاضلية", "duC/dt + uC/τ = E/τ", "duC/dt + uC/τ = 0"),
                ComparisonRow("عبارة uC(t)", "E(1 - e^(-t/τ))", "E·e^(-t/τ)"),
                ComparisonRow("عند t = τ", "uC(τ) = 0.63 E", "uC(τ) = 0.37 E"),
                ComparisonRow("التيار عند t = 0", "I₀ = E / R", "I₀ = -E / R (حسب الاصطلاح)")
            ),
            exercises = listOf(
                LessonExercise(
                    question = "مكثفة سعتها C = 100 μF تشحن عبر مقاومة R = 1 kΩ تحت مولد E = 12 V. احسب τ و E_max.",
                    hint = "حوّل الوحدات إلى SI ثم طبّق τ = R·C و E_max = ½·C·E².",
                    solution = "τ = 1000 × 100×10⁻⁶ = 0.1 s. الطاقة الأعظمية: E_max = 0.5 × 10⁻⁴ × 144 = 7.2 × 10⁻³ J."
                )
            ),
            formulas = listOf(
                "τ = R · C",
                "uC(t) = E(1 - e^(-t/τ))",
                "i(t) = C · (duC/dt)",
                "Ec = ½ · C · uC²"
            )
        ),
        BacLesson(
            id = "svt_protein_synth",
            title = "تركيب البروتين — الاستنساخ والترجمة",
            subject = "علوم الطبيعة والحياة",
            streamIds = listOf("SE", "MT"),
            unitTitle = "المجال الأول — التخصص الوظيفي للبروتينات",
            explanation = "يتم التعبير المورثي عبر مرحلتين أساسيتين: الاستنساخ داخل النواة بتدخل إنزيم ARN بوليميراز لتشكيل ARNm، ثم الترجمة في الهيولى على مستوى الريبوزومات لتشكيل سلسلة متعددة الببتيد.",
            summary20Min = "• الاستنساخ (النواة): ADN ← ARNm بإنزيم ARN بوليميراز + نيكليوتيدات ريبية حرة + طاقة.\n• الترجمة (الهيولى): البداية (AUG - ميثيونين)، الاستطالة (تشكل روابط ببتيدية)، النهاية (رامزات التوقف UAA, UAG, UGA).\n• تنشيط الأحماض الأمينية يربط الحمض الأميني بـ ARNt الموافق عبر إنزيم نوعي و ATP.",
            definitions = listOf(
                "الشفرة الوراثية" to "قاموس بيولوجي يربط كل ثلاثية نيكليوتيدات (رامزة) في ARNm بحمض أميني محدد.",
                "متعدد الريبوزوم (البوليزوم)" to "ارتباط عدة ريبوزومات بخيط واحد من ARNm لتركيب كمية كبيرة من نفس البروتين في وقت قصير.",
                "الرامزة المضادة" to "ثلاثية نيكليوتيدية على ARNt تتكامل مع رامزة ARNm لضمان دقة الترجمة."
            ),
            tricks = listOf(
                "السلسلة المستنسخة من ADN تكون مكملة لـ ARNm، بينما غير المستنسخة مماثلة له مع استبدال T بـ U.",
                "في التمارين العلمية للبكالوريا، طبّق دوماً المنهجية: استغلال الوثائق + الربط المنطقي + المصادقة على الفرضية."
            ),
            commonMistakes = listOf(
                "كتابة القاعدة T بدل U في سلسلة ARNm.",
                "اعتبار رامزة التوقف تشفر لحمض أميني في السلسلة الببتيدية."
            ),
            comparisonHeaders = "الاستنساخ" to "الترجمة",
            comparisonRows = listOf(
                ComparisonRow("المقر الخلوي", "النواة", "الهيولى (الشبكة الهيولية المحببة)"),
                ComparisonRow("العنصر الأساسي", "إنزيم ARN بوليميراز", "الريبوزوم + ARNt"),
                ComparisonRow("الناتج", "خيط ARNm ناضج", "سلسلة متعددة الببتيد (بروتين)")
            ),
            exercises = listOf(
                LessonExercise(
                    question = "إذا كانت السلسلة المستنسخة لـ ADN هي: TAC-GGA-ATT، ما هي سلسلة ARNm الناتجة؟",
                    hint = "طبّق التكامل A↔U و T↔A و C↔G.",
                    solution = "سلسلة ARNm هي: AUG-CCU-UAA (رامزة بداية AUG ثم برولين ثم رامزة توقف UAA)."
                )
            )
        ),
        BacLesson(
            id = "phil_freedom",
            title = "إشكالية الحرية والمسؤولية (جدلية)",
            subject = "الفلسفة",
            streamIds = listOf("LP", "SE", "MT", "GE", "LE", "TM_GC", "TM_GE", "TM_GM", "TM_GP"),
            unitTitle = "الأخلاق الموضوعية والنسبية",
            explanation = "تدور المقالة الفلسفية حول ما إذا كان الإنسان حراً حرية مطلقة في أفعاله أم خاضعاً لحتميات فيزيائية وبيولوجية واجتماعية، مع بيان كيف تؤسس الحرية للمسؤولية الأخلاقية.",
            summary20Min = "• الموقف 1 (الحتمية — نفي الحرية): سبينوزا، دوركايم، فرويد (القوانين الطبيعية، القهر الاجتماعي، اللاشعور).\n• الموقف 2 (الإثبات المطلق للحرية): المعتزلة، ديكارت، سارتر (الوجود يسبق الماهية، الشعور الداخلي).\n• التركيب (التجاوز): الحرية ليست نفياً للحتمية بل وعي بها وتحرر تدريجي عبر المعرفة والعمل (الماركسية + التصور المعاصر).",
            definitions = listOf(
                "الحتمية" to "مبدأ علمي يرى أن نفس الأسباب تؤدي بالضرورة إلى نفس النتائج في الطبيعة والمجتمع.",
                "المسؤولية" to "تحمل الفرد تبعات أفعاله أخلاقياً وقانونياً، وهي مشروطة بالوعي والحرية."
            ),
            tricks = listOf(
                "في الطريقة الجدلية: لا تذكر رأيك الشخصي في طرح المشكلة، بل أبرزه في التركيب والخاتمة.",
                "دعّم كل موقف بـ 3 حجج منطقية + مثال واقعي + قول فلسفي مضبوط."
            ),
            commonMistakes = listOf(
                "الخلط بين الجبرية (ميتافيزيقية) والحتمية (علمية).",
                "الاكتفاء بسرد الأقوال دون تحليلها أو نقدها موضوعياً."
            ),
            comparisonHeaders = "أنصار الحتمية" to "أنصار الحرية",
            comparisonRows = listOf(
                ComparisonRow("الأطروحة", "الإنسان مقيد بقوانين الطبيعة والمجتمع", "الإنسان مشروع حر يصنع ماهيته"),
                ComparisonRow("أبرز الفلاسفة", "سبينوزا، دوركايم، فرويد", "المعتزلة، ديكارت، جون بول سارتر"),
                ComparisonRow("النقد", "إلغاء المسؤولية والجزاء الأخلاقي", "المبالغة وتجاهل القيود الواقعية")
            ),
            exercises = listOf(
                LessonExercise(
                    question = "هل يمكن القول إن الحتمية تنفي الحرية الإنسانية؟ (خطط للمقالة)",
                    hint = "الطريقة جدلية لأن السؤال يبدأ بـ 'هل' ويقبل أطروحتين متعارضتين.",
                    solution = "1- طرح المشكلة (إبراز العناد الفلسفي). 2- الموقف الأول: الحتمية تلغي الحرية. 3- النقد. 4- الموقف الثاني: الإنسان حر رغم القيود. 5- النقد. 6- التركيب: التحرر وعي بالحتمية. 7- حل المشكلة."
                )
            )
        ),
        BacLesson(
            id = "hist_cold_war",
            title = "بروز الصراع وتشكل العالم (الحرب الباردة)",
            subject = "التاريخ والجغرافيا",
            streamIds = listOf("SE", "MT", "TM_GC", "TM_GE", "TM_GM", "TM_GP", "GE", "LP", "LE"),
            unitTitle = "التاريخ — الوحدة الأولى",
            explanation = "تحليل معايير تشكل العالم بعد 1945، أسباب الصراع الإيديولوجي بين المعسكر الشرقي (الاتحاد السوفياتي) والغربي (الولايات المتحدة)، والاستراتيجيات الاقتصادية والعسكرية لكل معسكر.",
            summary20Min = "• معايير تشكل العالم بعد 1945: تاريخية/سياسية (زوال الديكتاتوريات، هيئة الأمم)، اقتصادية (بروز النظام المالي بريتون وودز)، اجتماعية وعلمية.\n• استراتيجيات الغرب: مبدأ ترومان (12 مارس 1947)، مشروع مارشال (5 جوان 1947)، حلف الناتو (4 أفريل 1949).\n• استراتيجيات الشرق: مبدأ جدانوف (22 سبتمبر 1947)، الكوميكون (1949)، حلف وارسو (14 ماي 1955).",
            definitions = listOf(
                "الحرب الباردة" to "صراع إيديولوجي ومصلحي بين المعسكرين الشرقي والغربي استعملت فيه كل الوسائل ما عدا المواجهة العسكرية المباشرة.",
                "الستار الحديدي" to "مصطلح أطلقه تشرشل سنة 1946 لوصف الخط الوهمي الفاصل بين أوروبا الشرقية والغربية."
            ),
            tricks = listOf(
                "اربط دائماً الاستراتيجيات المتقابلة في جدول مزدوج لتسهيل الحفظ وعدم نسيان التواريخ.",
                "في المقال التاريخي التزم بـ: مقدمة (تمهيد + إشكالية) + عرض على شكل مطات واضحة + خاتمة."
            ),
            commonMistakes = listOf(
                "الخلط بين تاريخ مشروع مارشال (1947) ومشروع أيزنهاور (1957).",
                "كتابة عرض إنشائي مدمج بدل مطات منظمة يسهل على المصحح تنقيطها."
            ),
            comparisonHeaders = "المعسكر الغربي (و.م.أ)" to "المعسكر الشرقي (ا.س)",
            comparisonRows = listOf(
                ComparisonRow("السياسية", "مبدأ ترومان 1947", "مبدأ جدانوف 1947 + الكومنفورم"),
                ComparisonRow("الاقتصادية", "مشروع مارشال 1947", "منظمة الكوميكون 1949"),
                ComparisonRow("العسكرية", "حلف الناتو 1949", "حلف وارسو 1955")
            ),
            exercises = listOf(
                LessonExercise(
                    question = "اذكر الأهداف الخفية والمعلنة لمشروع مارشال 1947.",
                    hint = "المعلنة اقتصادية إنسانية، والخفية سياسية لاحتواء المد الشيوعي.",
                    solution = "المعلنة: إنعاش الاقتصاد الأوروبي وإعادة الإعمار. الخفية: ربط الاقتصاد الأوروبي بالدولار ومحاصرة المد الشيوعي في أوروبا الغربية."
                )
            )
        ),
        BacLesson(
            id = "ge_accounting_amort",
            title = "الاهتلاكات ونقص قيمة التثبيتات",
            subject = "التسيير المحاسبي والمالي",
            streamIds = listOf("GE"),
            unitTitle = "أعمال نهاية السنة",
            explanation = "دراسة الاهتلاك الخطي، المتناقص، والمتزايد للتثبيتات العينية، مع حساب خسارة القيمة والتنازل عن التثبيتات وتسجيل قيود التسوية في دفتر اليومية بتاريخ 31/12.",
            summary20Min = "• قسط الاهتلاك الخطي: A = Ma × t = Ma / n.\n• القيمة المحاسبية الصافية: VNC = Ma - ΣA - PV.\n• اختبار خسارة القيمة: إذا كان Pvn < VNC توجد خسارة PV = VNC - Pvn.\n• قيد الاهتلاك: من حـ/ 681 إلى حـ/ 281x.",
            definitions = listOf(
                "الاهتلاك" to "استهلاك المنافع الاقتصادية المرتبطة بأصل عيني أو معنوي وتوزيع تكلفته على مدته النفعية.",
                "خسارة القيمة (PV)" to "الفائض الموجب للقيمة المحاسبية الصافية على القيمة القابلة للتحصيل."
            ),
            tricks = listOf(
                "عند حدوث خسارة قيمة، تصبح VNC الجديدة هي القيمة القابلة للاهتلاك للسنوات المتبقية.",
                "تحقق من تاريخ الحيازة بالأشهر (قاعدة 15 يوماً) لحساب قسط السنة الأولى بدقة."
            ),
            commonMistakes = listOf(
                "إهمال تعديل قسط الاهتلاك بعد إثبات خسارة القيمة.",
                "نسيان تسجيل قسط اهتلاك سنة التنازل قبل قيد التنازل."
            ),
            comparisonHeaders = "الاهتلاك الخطي" to "خسارة القيمة",
            comparisonRows = listOf(
                ComparisonRow("الطبيعة", "حتمي ومنتظم كل سنة", "طارئة وغير منتظمة"),
                ComparisonRow("الحساب الدائن", "281x (اهتلاك التثبيتات)", "291x (خسائر القيمة)"),
                ComparisonRow("إمكانية الاسترجاع", "لا يُسترجع", "يُسترجع عبر حـ/ 781")
            ),
            exercises = listOf(
                LessonExercise(
                    question = "معدات نقل قيمتها 800,000 دج مدتها النفعية 5 سنوات، اقتنيت في 01/01/2023. احسب قسط 2023 و VNC نهاية 2024.",
                    hint = "المعدل الخطي t = 100 / 5 = 20%.",
                    solution = "A = 800,000 × 0.20 = 160,000 دج. بعد سنتين: ΣA = 320,000 ⇒ VNC(2024) = 480,000 دج."
                )
            ),
            formulas = listOf(
                "A = Ma / n = Ma · t",
                "VNC = Ma - ΣA - PV",
                "PV = VNC - Pvn (إذا كان VNC > Pvn)"
            )
        ),
        BacLesson(
            id = "tm_elec_logic",
            title = "الأنظمة الآلية والمنطق التعاقبي (القلابات والعدادات)",
            subject = "الهندسة الكهربائية",
            streamIds = listOf("TM_GE", "TM_GM", "TM_GC", "TM_GP"),
            unitTitle = "التحكم والمنطق التعاقبي",
            explanation = "تصميم العدادات اللاتزامنية والتزامنية باستعمال القلابات JK، وتحديد معامل العد (Modulo N) وإشارة الإرغام إلى الصفر (RAZ) للأنظمة الصناعية الآلية.",
            summary20Min = "• عدد القلابات n يحقق: 2^(n-1) < N ≤ 2^n.\n• القلاب JK في وضع التبديل عندما J = K = 1.\n• في العداد اللاتزامني التصاعدي بجبهة نازلة، نربط المخرج Q بمدخل الساعة H للقلاب الموالي.",
            definitions = listOf(
                "معامل العد (Modulo)" to "عدد الحالات المتتالية التي يمر بها العداد قبل العودة إلى الصفر.",
                "إشارة الإرغام RAZ" to "مدخل تصفير فوري يُفعّل عبر بوابة NAND/AND عند بلوغ الحالة N."
            ),
            tricks = listOf(
                "ارسم جدول الحقيقة الثنائي أولاً لتحديد البتات التي تساوي 1 عند الرقم N لبناء دارة الإرغام.",
                "فرّق جيداً بين مدخل CLR النشط بالمستوى المنخفض (0) والمستوى المرتفع (1)."
            ),
            commonMistakes = listOf(
                "التصفير عند N-1 بدل N مما ينقص دورة عد كاملة.",
                "عكس الجبهة الصاعدة والنازلة عند ربط الساعات."
            ),
            comparisonHeaders = "عداد لاتزامني" to "عداد تزامني",
            comparisonRows = listOf(
                ComparisonRow("توصيل الساعة H", "متسلسل من قلاب لآخر", "مشترك لجميع القلابات"),
                ComparisonRow("السرعة", "أبطأ بسبب زمن الانتشار", "سريع ودقيق"),
                ComparisonRow("البساطة", "سهل التركيب", "يتطلب معادلات J و K")
            ),
            exercises = listOf(
                LessonExercise(
                    question = "كم قلاباً نحتاج لتصميم عداد ذو معامل عد Modulo 10 (عشري)؟ وعند أي رقم نُفعّل RAZ؟",
                    hint = "2³ = 8 < 10 ≤ 16 = 2⁴.",
                    solution = "نحتاج 4 قلابات (Q3 Q2 Q1 Q0)، ونُفعّل RAZ عند الرقم 10 بالثنائي (1010) أي عند Q3=1 و Q1=1."
                )
            )
        ),
        BacLesson(
            id = "le_english_ethics",
            title = "Ethics in Business & Conditional Sentences",
            subject = "اللغة الإنجليزية",
            streamIds = listOf("LE", "LP", "SE", "MT", "GE", "TM_GC", "TM_GE", "TM_GM", "TM_GP"),
            unitTitle = "Unit 1 — Ill-Gotten Gains Never Prosper",
            explanation = "دراسة مفردات الأخلاقيات في الأعمال (مكافحة الفساد والتقليد) مع القواعد الأساسية للبكالوريا: Providing that / As long as (الشرط)، It's high time + Past Simple، و So...that / Such...that.",
            summary20Min = "• Providing that / As long as = If (الشرط): Future Simple + as long as + Present Simple.\n• It's high time / It's about time + Subject + Past Simple.\n• Expressing Wish: للندم في الماضي (Past Perfect)، للأمنية في الحاضر (Past Simple).",
            definitions = listOf(
                "Counterfeiting" to "التقليد غير القانوني للمنتجات الأصلية لتحقيق ربح غير مشروع.",
                "Whistleblowing" to "التبليغ عن ممارسات الفساد أو الغش داخل مؤسسة ما."
            ),
            tricks = listOf(
                "في سؤال Rewrite sentence B so that it means the same as A: راقب زمن الفعل بدقة بعد It's high time (دائماً Past Simple).",
                "في التعبير الكتابي (Written Expression): التزم بالمقدمة + 3 أفكار بالروابط (First, Moreover, Finally) + خاتمة."
            ),
            commonMistakes = listOf(
                "استعمال will مباشرة بعد Providing that أو As long as.",
                "استعمال Present Simple بدل Past Simple بعد It's high time."
            ),
            comparisonHeaders = "So + Adj + that" to "Such + Noun Phrase + that",
            comparisonRows = listOf(
                ComparisonRow("القاعدة", "So + صفة/ظرف + that", "Such + (a/an) + صفة + اسم + that"),
                ComparisonRow("مثال", "Corruption is so dangerous that...", "It is such a dangerous issue that...")
            ),
            exercises = listOf(
                LessonExercise(
                    question = "Rewrite: Governments should fight corruption now. → It's high time governments...",
                    hint = "حوّل الفعل fight إلى الماضي البسيط (Past Simple) واحذف should.",
                    solution = "It's high time governments fought corruption."
                )
            )
        ),
        BacLesson(
            id = "arabic_poetry_commitment",
            title = "الالتزام في الشعر العربي المعاصر والثورة الجزائرية",
            subject = "اللغة العربية",
            streamIds = listOf("LP", "LE", "SE", "MT", "GE", "TM_GC", "TM_GE", "TM_GM", "TM_GP"),
            unitTitle = "الأدب العربي — الشعر السياسي التحرري",
            explanation = "ظاهرة الالتزام في الشعر العربي الحديث حيث يسخر الشاعر قلمه لخدمة قضايا أمته الكبرى كالثورة الجزائرية والقضية الفلسطينية، مع دراسة خصائص الشعر الحر والرمز.",
            summary20Min = "• تعريف الالتزام: مشاركة الشاعر أمته آلامها وآمالها والسعي لتغيير واقعها نحو الأفضل.\n• أبرز الرواد: مفدي زكرياء، محمد العيد آل خليفة، محمود درويش، نزار قباني.\n• القيم: قيمة تاريخية، سياسية تحررية، وإنسانية.\n• النزعات: وطنية، قومية، ثورية تحررية.",
            definitions = listOf(
                "الالتزام" to "توظيف الأديب فنه لخدمة قضايا وطنه وأمته بوعي ومسؤولية واقتراح الحلول.",
                "التناص" to "تداخل نصوص تاريخية أو دينية أو أدبية داخل القصيدة لإغناء دلالتها."
            ),
            tricks = listOf(
                "في البناء اللغوي: تأكد من إعراب 'إذا' و 'لو' و الجمل التي لها محل من الإعراب لأنها تتكرر في أغلب مواضيع البكالوريا.",
                "فرّق بين النزعة الوطنية (وطن الشاعر) والقومية (الأمة العربية كلها)."
            ),
            commonMistakes = listOf(
                "الخلط بين الالتزام (موقف حر واعي) والإلزام (إكراه خارجي).",
                "ذكر الصور البيانية دون شرح سر بلاغتها (الإيجاز، التجسيد، التشخيص)."
            ),
            comparisonHeaders = "الالتزام" to "الإلزام",
            comparisonRows = listOf(
                ComparisonRow("الدافع", "نابع من ضمير الشاعر ووعيه الحر", "مفروض من سلطة خارجية"),
                ComparisonRow("الأثر الفني", "يُثري الصدق الفني والعاطفي", "يُضعف الإبداع ويجعله دعاية")
            ),
            exercises = listOf(
                LessonExercise(
                    question = "ما هي مظاهر الالتزام البارزة في شعر الثورة الجزائرية؟",
                    hint = "اذكر 4 مظاهر مع ربطها بالواقع الثوري.",
                    solution = "1- التغني بالثورة وأمجاد الشهداء. 2- فضح جرائم الاستعمار. 3- شحذ الهمم وبث الأمل. 4- توظيف ضمير الجمع 'نحن'."
                )
            )
        )
    )

    val officialExams: List<BacOfficialExam> = listOf(
        BacOfficialExam(
            id = "bac_2024_se_math",
            title = "بكالوريا 2024 — الرياضيات (علوم تجريبية)",
            subject = "الرياضيات",
            streamIds = listOf("SE", "MT", "TM_GC", "TM_GE", "TM_GM", "TM_GP"),
            year = 2024,
            durationMinutes = 30,
            officialNote = "موضوع تدريبي مستلهم من منهجية البكالوريا الرسمية (الدوال الأسية والمتتاليات).",
            questions = listOf(
                ExamQuestion(
                    id = "q1",
                    prompt = "ما هي نهاية الدالة f(x) = (x² + 3x) · e^(-x) لما يؤول x إلى +∞؟",
                    options = listOf("0", "+∞", "1", "-∞"),
                    correctIndex = 0,
                    topic = "التزايد المقارن في الدالة الأسية",
                    linkedLessonId = "math_exp_func",
                    points = 4.0,
                    explanation = "نكتب f(x) = x²/e^x + 3x/e^x، وبالتزايد المقارن كل حد يؤول إلى 0."
                ),
                ExamQuestion(
                    id = "q2",
                    prompt = "مشتقة الدالة g(x) = e^(3x - 1) على ℝ هي:",
                    options = listOf("e^(3x - 1)", "3 · e^(3x - 1)", "(3x - 1) · e^(3x - 1)", "3 · e^x"),
                    correctIndex = 1,
                    topic = "اشتقاق الدالة الأسية المركبة",
                    linkedLessonId = "math_exp_func",
                    points = 4.0,
                    explanation = "نطبق القاعدة (e^u)' = u' · e^u مع u(x) = 3x - 1 إذن u'(x) = 3."
                ),
                ExamQuestion(
                    id = "q3",
                    prompt = "مجموعة حلول المعادلة e^(2x) - e^x = 0 في ℝ هي:",
                    options = listOf("{0}", "{1}", "{0, 1}", "∅"),
                    correctIndex = 0,
                    topic = "المعادلات الأسية",
                    linkedLessonId = "math_exp_func",
                    points = 4.0,
                    explanation = "e^x(e^x - 1) = 0 وبما أن e^x > 0 فإن e^x = 1 ومنه x = 0."
                ),
                ExamQuestion(
                    id = "q4",
                    prompt = "الحل العام للمعادلة التفاضلية y' = 2y هو:",
                    options = listOf("C · e^(2x)", "2 · e^x + C", "C · e^(-2x)", "2x + C"),
                    correctIndex = 0,
                    topic = "المعادلات التفاضلية",
                    linkedLessonId = "math_exp_func",
                    points = 4.0,
                    explanation = "حلول y' = ay هي الدوال x ↦ C·e^(ax) حيث a = 2."
                ),
                ExamQuestion(
                    id = "q5",
                    prompt = "ما هي قيمة lim(x→0) (e^(2x) - 1) / x ؟",
                    options = listOf("0", "1", "2", "e"),
                    correctIndex = 2,
                    topic = "النهايات الشهيرة",
                    linkedLessonId = "math_exp_func",
                    points = 4.0,
                    explanation = "نضرب ونقسم على 2: 2 · [(e^(2x) - 1)/(2x)] → 2 × 1 = 2."
                )
            )
        ),
        BacOfficialExam(
            id = "bac_2023_phys_rc",
            title = "بكالوريا 2023 — الفيزياء (ثنائي القطب RC)",
            subject = "الفيزياء",
            streamIds = listOf("SE", "MT", "TM_GC", "TM_GE", "TM_GM", "TM_GP"),
            year = 2023,
            durationMinutes = 25,
            officialNote = "تمرين شامل حول المعادلة التفاضلية، التحليل البعدي، والطاقة المخزنة.",
            questions = listOf(
                ExamQuestion(
                    id = "p1",
                    prompt = "ما هو البعد الفيزيائي لثابت الزمن τ = R · C ؟",
                    options = listOf("[T] الزمن", "[I] شدة التيار", "[U] التوتر", "دون وحدة"),
                    correctIndex = 0,
                    topic = "التحليل البعدي لثابت الزمن",
                    linkedLessonId = "phys_rc_circuit",
                    points = 5.0,
                    explanation = "[R] = [U]/[I] و [C] = [I]·[T]/[U] إذن [R·C] = [T] وحدته الثانية."
                ),
                ExamQuestion(
                    id = "p2",
                    prompt = "أثناء شحن مكثفة، تبلغ قيمة التوتر uC عند اللحظة t = τ نسبة:",
                    options = listOf("37% من E", "50% من E", "63% من E", "99% من E"),
                    correctIndex = 2,
                    topic = "تطور التوتر في الشحن",
                    linkedLessonId = "phys_rc_circuit",
                    points = 5.0,
                    explanation = "uC(τ) = E(1 - e⁻¹) ≈ 0.63 E."
                ),
                ExamQuestion(
                    id = "p3",
                    prompt = "مكثفة C = 50 μF مشحونة تحت توتر E = 10 V. طاقتها المخزنة الأعظمية هي:",
                    options = listOf("2.5 × 10⁻³ J", "5.0 × 10⁻³ J", "2.5 × 10⁻² J", "0.5 J"),
                    correctIndex = 0,
                    topic = "الطاقة المخزنة في المكثفة",
                    linkedLessonId = "phys_rc_circuit",
                    points = 5.0,
                    explanation = "Ec = 0.5 × 50×10⁻⁶ × 10² = 2.5 × 10⁻³ J."
                ),
                ExamQuestion(
                    id = "p4",
                    prompt = "متى نعتبر عملياً أن المكثفة وصلت إلى النظام الدائم؟",
                    options = listOf("t = τ", "t = 2τ", "t = 5τ", "t = 0.5τ"),
                    correctIndex = 2,
                    topic = "النظام الدائم",
                    linkedLessonId = "phys_rc_circuit",
                    points = 5.0,
                    explanation = "عند t = 5τ تبلغ نسبة الشحن 99.3% وينعدم التيار عملياً."
                )
            )
        ),
        BacOfficialExam(
            id = "bac_2022_hist_coldwar",
            title = "بكالوريا 2022 — التاريخ والجغرافيا (الحرب الباردة)",
            subject = "التاريخ والجغرافيا",
            streamIds = listOf("SE", "MT", "TM_GC", "TM_GE", "TM_GM", "TM_GP", "GE", "LP", "LE"),
            year = 2022,
            durationMinutes = 20,
            officialNote = "أسئلة التواريخ والمصطلحات والاستراتيجيات الرسمية لكل الشعب.",
            questions = listOf(
                ExamQuestion(
                    id = "h1",
                    prompt = "في أي تاريخ أُعلن عن مشروع مارشال الاقتصادي؟",
                    options = listOf("12 مارس 1947", "5 جوان 1947", "4 أفريل 1949", "14 ماي 1955"),
                    correctIndex = 1,
                    topic = "تواريخ الحرب الباردة",
                    linkedLessonId = "hist_cold_war",
                    points = 5.0,
                    explanation = "أُعلن مشروع مارشال في 5 جوان 1947 لدعم أوروبا الغربية."
                ),
                ExamQuestion(
                    id = "h2",
                    prompt = "ما هي المنظمة الاقتصادية التي أنشأها الاتحاد السوفياتي رداً على مشروع مارشال؟",
                    options = listOf("الكومنفورم", "الكوميكون", "حلف وارسو", "حركة عدم الانحياز"),
                    correctIndex = 1,
                    topic = "استراتيجيات المعسكر الشرقي",
                    linkedLessonId = "hist_cold_war",
                    points = 5.0,
                    explanation = "منظمة الكوميكون (1949) هي مجلس التعاون الاقتصادي للمعسكر الشرقي."
                ),
                ExamQuestion(
                    id = "h3",
                    prompt = "من هو صاحب مصطلح 'الستار الحديدي' سنة 1946؟",
                    options = listOf("هاري ترومان", "ونستون تشرشل", "جوزيف ستالين", "أندري جدانوف"),
                    correctIndex = 1,
                    topic = "مصطلحات وشخصيات",
                    linkedLessonId = "hist_cold_war",
                    points = 5.0,
                    explanation = "أطلقه رئيس الوزراء البريطاني الأسبق ونستون تشرشل في خطاب فولتون 1946."
                ),
                ExamQuestion(
                    id = "h4",
                    prompt = "تأسس حلف شمال الأطلسي (الناتو) في:",
                    options = listOf("4 أفريل 1949", "14 ماي 1955", "24 أكتوبر 1945", "18 أفريل 1955"),
                    correctIndex = 0,
                    topic = "الأحلاف العسكرية",
                    linkedLessonId = "hist_cold_war",
                    points = 5.0,
                    explanation = "تأسس الناتو في 4 أفريل 1949 بواشنطن."
                )
            )
        ),
        BacOfficialExam(
            id = "bac_2024_ge_accounting",
            title = "بكالوريا 2024 — التسيير المحاسبي والمالي (الاهتلاكات)",
            subject = "التسيير المحاسبي والمالي",
            streamIds = listOf("GE"),
            year = 2024,
            durationMinutes = 25,
            officialNote = "أعمال نهاية السنة: الاهتلاك الخطي وخسائر القيمة.",
            questions = listOf(
                ExamQuestion(
                    id = "g1",
                    prompt = "أي حساب يُسجل في الجانب المدين عند إثبات قسط الاهتلاك السنوي؟",
                    options = listOf("681", "281", "781", "291"),
                    correctIndex = 0,
                    topic = "قيود الاهتلاك",
                    linkedLessonId = "ge_accounting_amort",
                    points = 10.0,
                    explanation = "حساب 681 (مخصصات الاهتلاكات والمؤونات وخسائر القيمة) يُسجل في المدين."
                ),
                ExamQuestion(
                    id = "g2",
                    prompt = "متى نثبت خسارة قيمة لتثبيت عيني في نهاية السنة؟",
                    options = listOf("عندما Pvn > VNC", "عندما Pvn < VNC", "عندما Pvn = Ma", "دائماً في السنة الأخيرة"),
                    correctIndex = 1,
                    topic = "اختبار خسارة القيمة",
                    linkedLessonId = "ge_accounting_amort",
                    points = 10.0,
                    explanation = "توجد خسارة قيمة إذا كانت القيمة القابلة للتحصيل Pvn أصغر من القيمة المحاسبية الصافية VNC."
                )
            )
        )
    )

    fun lessonsForStream(streamId: String): List<BacLesson> =
        lessons.filter { streamId in it.streamIds }.ifEmpty { lessons }

    fun examsForStream(streamId: String): List<BacOfficialExam> =
        officialExams.filter { streamId in it.streamIds }.ifEmpty { officialExams }
}

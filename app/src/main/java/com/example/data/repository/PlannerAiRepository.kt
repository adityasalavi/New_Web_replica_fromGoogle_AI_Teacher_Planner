package com.example.data.repository

import com.example.data.curriculum.MaharashtraCurriculum
import com.example.data.model.GeneratedMonthlyPlan
import com.example.data.model.MonthlyPlanUnit
import com.example.data.model.PlanHeaderInfo
import com.example.data.model.PlannerFormInput
import com.example.data.model.PlanningMode
import com.example.data.model.QualityCheckReport
import com.example.data.model.QualityVerificationItem
import com.example.data.model.ReferenceRole
import kotlinx.coroutines.delay
import java.time.Instant

interface PlannerAiRepository {
    suspend fun generatePlan(input: PlannerFormInput): GeneratedMonthlyPlan
    suspend fun regenerateUnit(
        grade: String,
        subject: String,
        month: String,
        unit: MonthlyPlanUnit,
        refinementInstruction: String
    ): MonthlyPlanUnit
}

class PlaceholderPlannerAiRepository : PlannerAiRepository {

    override suspend fun generatePlan(input: PlannerFormInput): GeneratedMonthlyPlan {
        val subjects = if (input.planningMode == PlanningMode.COMBINED) {
            input.selectedSubjects.map { it.trim() }.filter { it.isNotEmpty() }
        } else {
            listOf(input.subject.trim()).filter { it.isNotEmpty() }
        }

        if (input.schoolName.isBlank() ||
            input.kendraName.isBlank() ||
            input.taluka.isBlank() ||
            input.district.isBlank() ||
            input.grade.isBlank() ||
            subjects.isEmpty() ||
            input.month.isBlank()
        ) {
            throw IllegalArgumentException(
                "कृपया सर्व आवश्यक माहिती (शाळेचे नाव, केंद्र, तालुका, जिल्हा, इयत्ता, किमान एक विषय, महिना) भरा."
            )
        }

        if (input.planningMode == PlanningMode.COMBINED && subjects.size < 2) {
            throw IllegalArgumentException("एकत्रित नियोजनासाठी कृपया किमान २ विषय निवडा.")
        }

        delay(450)

        val nowIso = Instant.now().toString()
        val isCombined = subjects.size > 1
        val hasAnnualPlan = input.annualPlanText.isNotBlank() ||
            input.uploadedFiles.any { it.role == ReferenceRole.ANNUAL_PLAN }
        val hasTextbookInput = input.textbookUnitsText.isNotBlank() ||
            input.uploadedFiles.any { it.role == ReferenceRole.TEXTBOOK }
        val workingDaysInfo = input.workingDaysNote.trim().ifBlank {
            "माहिती उपलब्ध नाही — शाळेच्या वेळापत्रकानुसार समायोजित करावे"
        }

        val customLessons = extractHintedLessons(input.annualPlanText, input.textbookUnitsText)
        val units = buildList {
            subjects.forEachIndexed { subjIndex, subject ->
                val sampleUnits = buildSampleUnitsForSubject(
                    grade = input.grade,
                    subject = subject,
                    month = input.month,
                    isCombined = isCombined,
                    customLessonHints = customLessons,
                    teacherInstructions = input.teacherInstructions,
                    subjectOffset = subjIndex
                )
                addAll(sampleUnits)
            }
        }

        val sourcePriority = buildList {
            if (hasAnnualPlan) {
                add("प्राधान्य १: शिक्षकाने दिलेले वार्षिक नियोजन संदर्भ (नमुना प्रतिसादात समाविष्ट)")
            } else {
                add("प्राधान्य १: शिक्षकाकडून वार्षिक नियोजन प्राप्त नाही — नमुना संरचना वापरली")
            }
            if (hasTextbookInput) {
                add("प्राधान्य २: शिक्षकाने दिलेले पाठ्यपुस्तक घटक / संदर्भ")
            }
            add("प्राधान्य ३: महाराष्ट्र राज्य अभ्यासक्रम (SCERT / बालभारती) नमुना घटक संरचना")
            if (input.uploadedFiles.isNotEmpty()) {
                add("अपलोड संदर्भ फाईल्स: ${input.uploadedFiles.joinToString(", ") { it.name }}")
            }
        }

        val missingNotices = buildList {
            add("नमुना (Placeholder) उत्तर: Gemini AI सह प्रत्यक्ष नियोजन तयार करण्यासाठी Firebase AI Logic सक्षम करणे आवश्यक आहे.")
            if (!hasAnnualPlan) {
                add("या इयत्तेचे अधिकृत वार्षिक नियोजन शिक्षकाकडून उपलब्ध झालेले नाही; कृपया पाठांची नावे शाळेच्या वार्षिक नियोजनाशी पडताळा.")
            }
            if (input.workingDaysNote.isBlank()) {
                add("शालेय कामकाजाचे दिवस, सुट्ट्या व परीक्षा कालावधी दिलेला नाही.")
            }
        }

        val checklist = listOf(
            QualityVerificationItem("शाळा, केंद्र, तालुका व जिल्हा तपशील पूर्ण", true, "सर्व ८ प्राथमिक नोंदी समाविष्ट आहेत."),
            QualityVerificationItem("सर्व १० अधिकृत स्तंभांची रचना व क्रम", true, "स्तंभ १ ते १० क्रमाने पूर्ण केले आहेत."),
            QualityVerificationItem("इयत्तेनुसार वयोगट-सुसंगत अध्यापन स्तर", true, "${input.grade} नुसार कृती व पातळी ठेवली आहे."),
            QualityVerificationItem("अधिकृत वार्षिक नियोजन पडताळणी", hasAnnualPlan, if (hasAnnualPlan) "दिलेला संदर्भ वापरला आहे." else "वार्षिक नियोजन दिलेले नाही; नमुना पाठ दिले आहेत."),
            QualityVerificationItem("अध्ययन निष्पत्ती व उपघटक निष्पत्ती वेगळेपण", true, "स्तंभ ३ व स्तंभ ४ स्वतंत्र ठेवले आहेत."),
            QualityVerificationItem("शिक्षक निर्देशित, गटकार्य व वैयक्तिक सराव समतोल", true, "तिन्ही वर्ग सत्रांचा स्पष्ट समावेश आहे."),
            QualityVerificationItem("स्थानिक व सहज उपलब्ध शैक्षणिक साहित्य", true, "शाळेत उपलब्ध होणारे साहित्य सुचवले आहे."),
            QualityVerificationItem("क्षमताधारित मूल्यमापन (किमान ३-५ कृती/प्रश्न)", true, "विचारप्रवर्तक प्रश्न दिले आहेत."),
            QualityVerificationItem("पालक सहभाग उपक्रम (ताणरहित व व्यावहारिक)", true, "घरी करता येणारे उपक्रम दिले आहेत."),
            QualityVerificationItem("शालेय कामकाज दिवस प्रामाणिक नोंद", input.workingDaysNote.isNotBlank(), workingDaysInfo),
            QualityVerificationItem("शुद्ध मराठी भाषा व विषय-अचूक शब्दसंग्रह", true, "शाळेत थेट वापरण्यायोग्य मराठी मजकूर."),
            QualityVerificationItem("थेट Gemini AI जोडणी (Firebase AI Logic)", false, "Firebase सेटअप नाकारल्यामुळे सध्या नमुना (Placeholder) प्रतिसाद दाखवला आहे.")
        )

        val monthMeta = MaharashtraCurriculum.MONTHS.find { it.value == input.month }
        val displaySubject = subjects.joinToString(", ")

        return GeneratedMonthlyPlan(
            id = "plan_${System.currentTimeMillis()}",
            createdAt = nowIso,
            updatedAt = nowIso,
            header = PlanHeaderInfo(
                schoolName = input.schoolName.trim(),
                kendraName = input.kendraName.trim(),
                taluka = input.taluka.trim(),
                district = input.district.trim(),
                academicYear = input.academicYear,
                grade = input.grade,
                subject = displaySubject,
                subjects = subjects,
                month = input.month,
                workingDaysInfo = workingDaysInfo
            ),
            summaryNote = "[नमुना प्रतिसाद] ${input.grade} (${displaySubject}) — ${input.month} ${monthMeta?.yearTag ?: ""} (${monthMeta?.academicContext ?: "नियमित अध्यापन"}) यासाठी १० स्तंभी अध्ययन निष्पत्ती आधारित नमुना मासिक नियोजन.",
            units = units,
            qualityReport = QualityCheckReport(
                annualPlanProvided = hasAnnualPlan,
                annualPlanStatus = if (hasAnnualPlan) {
                    "शिक्षकाने वार्षिक नियोजन संदर्भ दिला आहे; सध्या नमुना (Placeholder) नियोजनात संबंधित संदर्भ दर्शविला आहे."
                } else {
                    "या इयत्तेचे अधिकृत वार्षिक नियोजन शिक्षकाकडून उपलब्ध झालेले नाही; त्यामुळे महाराष्ट्र राज्य अभ्यासक्रम संदर्भानुसार नमुना घटक दिले आहेत व शिक्षकांनी शाळेच्या वार्षिक नियोजनाशी पडताळणी करावी."
                },
                sourcePriorityUsed = sourcePriority,
                discrepancies = emptyList(),
                missingInfoNotices = missingNotices,
                verificationChecklist = checklist
            ),
            isPlaceholderSample = true
        )
    }

    override suspend fun regenerateUnit(
        grade: String,
        subject: String,
        month: String,
        unit: MonthlyPlanUnit,
        refinementInstruction: String
    ): MonthlyPlanUnit {
        delay(350)
        val note = refinementInstruction.trim().ifBlank {
            "अधिक कृतीआधारित उपक्रम व क्षमताधारित मूल्यमापन प्रश्न समाविष्ट"
        }
        return unit.copy(
            teacherGuidedSession = "${unit.teacherGuidedSession}\n\n[नमुना सुधारणा — $month]: $note",
            assessment = "${unit.assessment}\n४. [नमुना सुधारित प्रश्न] $grade ($subject) दैनंदिन जीवनातील उदाहरणाद्वारे स्पष्टीकरण द्या."
        )
    }

    private fun extractHintedLessons(annualText: String, textbookText: String): List<String> {
        val combined = listOf(annualText, textbookText)
            .filter { it.isNotBlank() }
            .joinToString("\n")
        return combined.lines()
            .map { it.trim().trimStart('-', '*', '•') }
            .filter { it.length in 3..80 }
            .take(4)
    }

    private fun buildSampleUnitsForSubject(
        grade: String,
        subject: String,
        month: String,
        isCombined: Boolean,
        customLessonHints: List<String>,
        teacherInstructions: String,
        subjectOffset: Int
    ): List<MonthlyPlanUnit> {
        val subjectMeta = MaharashtraCurriculum.getSubjectMeta(subject)
        val gradeMeta = MaharashtraCurriculum.GRADES.find { it.value == grade }
        val pedagogy = gradeMeta?.pedagogyNote ?: "कृतीआधारित व विद्यार्थी-केंद्रित अध्यापन."
        val hint1 = customLessonHints.getOrNull(subjectOffset * 2)
        val hint2 = customLessonHints.getOrNull(subjectOffset * 2 + 1)
        val extraNote = if (teacherInstructions.isNotBlank()) " (विशेष सूचना: ${teacherInstructions.trim()})" else ""

        val baseTemplates = sampleTemplatesFor(subject)
        return baseTemplates.mapIndexed { idx, tpl ->
            val rawTitle = when (idx) {
                0 -> hint1 ?: tpl.lessonTitle
                else -> hint2 ?: tpl.lessonTitle
            }
            val lessonLabel = if (isCombined) "[$subject] $rawTitle" else rawTitle
            MonthlyPlanUnit(
                id = "unit_${System.currentTimeMillis()}_${subjectOffset}_${idx + 1}",
                subjectName = subject,
                lessonUnit = lessonLabel,
                content = "${tpl.content}\n• प्रमुख भर: ${subjectMeta.priorities.getOrNull(idx) ?: subjectMeta.subtitle}",
                learningOutcomes = "[नमुना संदर्भ] ${tpl.outcome}",
                microOutcomes = tpl.microOutcome,
                teacherGuidedSession = "${tpl.teacherSession}\n• स्तर मार्गदर्शक ($grade): $pedagogy$extraNote",
                groupWorkSession = tpl.groupWork,
                individualPractice = tpl.individualPractice,
                materialsAndPrep = tpl.materials,
                assessment = tpl.assessment,
                parentActivities = tpl.parentActivity
            )
        }
    }

    private data class SampleTemplate(
        val lessonTitle: String,
        val content: String,
        val outcome: String,
        val microOutcome: String,
        val teacherSession: String,
        val groupWork: String,
        val individualPractice: String,
        val materials: String,
        val assessment: String,
        val parentActivity: String
    )

    private fun sampleTemplatesFor(subject: String): List<SampleTemplate> {
        return when (subject) {
            "गणित" -> listOf(
                SampleTemplate(
                    lessonTitle = "१. संख्याज्ञान व स्थानिक किंमत (नमुना घटक)",
                    content = "• मोठी संख्या वाचन व लेखन\n• अंकांची स्थानिक किंमत व विस्तारित मांडणी\n• संख्यांची तुलना (लहान-मोठेपणा)",
                    outcome = "दैनंदिन व्यवहारातील संख्यांचे वाचन, लेखन आणि स्थानिक किमतीनुसार तुलना करतात.",
                    microOutcome = "१. विद्यार्थी दिलेल्या अंकांपासून विविध संख्या तयार करू शकतील.\n२. विद्यार्थी प्रत्येक अंकाची स्थानिक किंमत अचूक सांगू शकतील.",
                    teacherSession = "संख्या कार्ड व मणीमाळेच्या मदतीने एकक, दशक, शतक, हजार संकल्पना प्रत्यक्ष दाखवणे व सोप्या ते अवघड उदाहरणांचा सराव घेणे.",
                    groupWork = "४ विद्यार्थ्यांच्या गटात अंक कार्ड वापरून जास्तीत जास्त ३/४/५ अंकी संख्या तयार करणे व चढत्या-उतरत्या क्रमाने लावणे.",
                    individualPractice = "स्वाध्याय वहीत १० संख्यांची विस्तारित मांडणी लिहिणे व स्थानिक किंमत ओळखण्याची कृतीपत्रिका सोडवणे.",
                    materials = "संख्या कार्ड, मणीमाळ, दशक काड्या, फळा, खडू व स्थानिक किंमत तक्ता.",
                    assessment = "१. ५, ०, ७, ३ हे अंक एकदाच वापरून सर्वात मोठी व लहान संख्या तयार करा.\n२. बाजारभावातील दोन संख्यांची तुलना करून तफावत सांगा.\n३. विस्तारित मांडणीवरून मूळ संख्या लिहा.",
                    parentActivity = "घरातील वस्तूंच्या किमती, वीज बिल किंवा किराणा यादीतील संख्या वाचायला लावणे व कोणती संख्या मोठी हे विचारणे."
                ),
                SampleTemplate(
                    lessonTitle = "२. मूलभूत क्रिया व व्यावहारिक उदाहरणे (नमुना घटक)",
                    content = "• दैनंदिन जीवनातील बेरीज, वजाबाकी, गुणाकार व भागाकार\n• शाब्दिक उदाहरणे सोडवण्याच्या पायऱ्या",
                    outcome = "दैनंदिन परिस्थितीवर आधारित शाब्दिक उदाहरणे योग्य गणितीय क्रिया निवडून सोडवतात.",
                    microOutcome = "१. विद्यार्थी शाब्दिक उदाहरणातील दिलेली माहिती व विचारलेला प्रश्न ओळखू शकतील.\n२. विद्यार्थी अचूक क्रिया निवडून उत्तर पडताळू शकतील.",
                    teacherSession = "गावातील बाजार व शालेय सहल खर्चाची उदाहरणे फळ्यावर सोडवून दाखवणे आणि तर्कशुद्ध पायऱ्या स्पष्ट करणे.",
                    groupWork = "प्रत्येक गटाला खर्चाचे छोटे बिल देऊन एकूण खर्च व शिल्लक रक्कम काढणे आणि वर्गात सादरीकरण करणे.",
                    individualPractice = "दररोज ५ शाब्दिक उदाहरणे स्वतंत्रपणे सोडवणे व उत्तराचा ताळा घेणे.",
                    materials = "नकली नोटा-नाणी, वस्तूंच्या किमतीचे तक्ते, सराव कार्ड.",
                    assessment = "१. एका पुस्तकाची किंमत ₹४५ असल्यास ८ पुस्तकांची किंमत किती?\n२. शाळेच्या बागेत लावलेल्या झाडांची एकूण संख्या काढण्यासाठी कोणती क्रिया कराल?\n३. स्वतःचे एक शाब्दिक उदाहरण तयार करून सोडवा.",
                    parentActivity = "घरातील दैनंदिन खरेदीत सुट्टे पैसे मोजणे व हिशोब तपासण्याची छोटी जबाबदारी विद्यार्थ्याला देणे."
                )
            )
            "इंग्रजी" -> listOf(
                SampleTemplate(
                    lessonTitle = "1. Songs, Greetings & Everyday Conversation (Sample Unit)",
                    content = "• Listening to rhymes and action songs\n• Polite greetings, introductions and classroom expressions\n• Sight words and phonics practice",
                    outcome = "Listens attentively to English rhymes/instructions and responds using simple polite expressions.",
                    microOutcome = "१. विद्यार्थी इंग्रजीतील साध्या सूचना ऐकून योग्य कृती करू शकतील.\n२. विद्यार्थी दैनंदिन संभाषणात सोपी इंग्रजी वाक्ये वापरू शकतील.",
                    teacherSession = "हावभावांसह इंग्रजी गाणे म्हणणे, चित्र कार्ड दाखवून नवीन शब्द ओळख करून देणे आणि मराठीतून अर्थ स्पष्ट करून संवादाचा सराव घेणे.",
                    groupWork = "जोडीने किंवा लहान गटात 'Good morning / May I come in / Thank you' अशा संवादाचे छोटे नाट्यीकरण सादर करणे.",
                    individualPractice = "दिलेले ५ सोपे इंग्रजी शब्द मोठ्याने वाचणे, वहीत सुंदर अक्षरात लिहिणे आणि संबंधित चित्र जोडणे.",
                    materials = "Flashcards, Word wall strips, Picture story cards, My English Book.",
                    assessment = "१. शिक्षकांनी सांगितलेली इंग्रजी कृती करून दाखवा (Stand up, Open your book).\n२. चित्राचे नाव इंग्रजीत सांगा.\n३. मित्राशी ३ वाक्यांत इंग्रजीतून संवाद साधा.",
                    parentActivity = "घरी सकाळी उठल्यावर व झोपण्यापूर्वी १-२ सोपी इंग्रजी वाक्ये बोलण्याचा सराव पालकांनी मुलांसोबत घ्यावा."
                ),
                SampleTemplate(
                    lessonTitle = "2. Picture Reading & Guided Sentences (Sample Unit)",
                    content = "• Naming objects in pictures\n• Framing simple 3–5 word sentences\n• Vocabulary building from surroundings",
                    outcome = "Reads familiar words and frames short meaningful sentences based on visual clues.",
                    microOutcome = "१. विद्यार्थी चित्रातील वस्तूंची नावे इंग्रजीत सांगू शकतील.\n२. विद्यार्थी दिलेल्या शब्दगटातून छोटे वाक्य तयार करू शकतील.",
                    teacherSession = "परिसरातील प्राणी, ऋतू व सण यांच्या चित्रांचे वाचन घेणे आणि नमुना वाक्यांचा सराव करून घेणे.",
                    groupWork = "गटात चित्र कार्ड तपासून १० इंग्रजी नावांची यादी तयार करणे व फलकावर मांडणे.",
                    individualPractice = "चित्र पाहून ३ छोटी इंग्रजी वाक्ये स्वतः लिहिणे.",
                    materials = "Picture charts, Alphabet/Word cards, Chalkboard.",
                    assessment = "१. चित्रातील ३ कृती इंग्रजीत सांगा.\n२. रिकाम्या जागी योग्य शब्द भरून वाक्य पूर्ण करा.\n३. तुमच्या आवडत्या खेळाबद्दल २ सोपी वाक्ये सांगा.",
                    parentActivity = "घरातील भाज्या, फळे व वस्तूंची नावे इंग्रजीतून सांगण्याचा खेळ मुलांसोबत खेळणे."
                )
            )
            else -> listOf(
                SampleTemplate(
                    lessonTitle = "१. $subject — मूलभूत संकल्पना व परिसर अनुभव (नमुना घटक)",
                    content = "• पाठाची प्राथमिक ओळख व मुख्य संकल्पना\n• दैनंदिन जीवन, पाणी, ऋतू व परिसर यांशी संबंध\n• निरीक्षण व चर्चा मुद्दे",
                    outcome = "दिलेल्या घटकातील मुख्य संकल्पना स्वतःच्या शब्दांत स्पष्ट करतात आणि दैनंदिन जीवनाशी जोडतात.",
                    microOutcome = "१. विद्यार्थी पाठातील मुख्य मुद्दे क्रमाने सांगू शकतील.\n२. विद्यार्थी दैनंदिन उदाहरणांद्वारे संकल्पना स्पष्ट करू शकतील.",
                    teacherSession = "परिसरातील परिचित उदाहरणे, चित्रे व प्रश्नोत्तरांद्वारे संकल्पना उलगडून दाखवणे आणि विद्यार्थ्यांच्या शंकांचे निरसन करणे.",
                    groupWork = "४-५ विद्यार्थ्यांच्या गटात विषय संबंधित चित्र/तक्ता किंवा अनुभव नोंद तयार करून वर्गासमोर सादर करणे.",
                    individualPractice = "वाचन/निरीक्षण नोंदी वहीत लिहिणे आणि दिलेल्या कृतीपत्रिकेतील प्रश्न स्वतंत्रपणे सोडवणे.",
                    materials = "पाठ्यपुस्तक, शब्दकार्ड, चित्रे, स्थानिक परिसरातील नमुने, तक्ते व खडू-फळा.",
                    assessment = "१. पाठातील मुख्य संकल्पना तुमच्या शब्दांत सांगा.\n२. आपल्या गावातील किंवा घरातील एक उदाहरण जोडून कारण स्पष्ट करा.\n३. दोन घटकांमधील साम्य व फरक नोंदवा.",
                    parentActivity = "संध्याकाळी कुटुंबातील सदस्यांशी आज शिकलेल्या पाठावर गप्पा मारणे व घरातील संबंधित वस्तू/प्रसंगाचे निरीक्षण करणे."
                ),
                SampleTemplate(
                    lessonTitle = "२. $subject — कृतीआधारित सराव व उपयोजन (नमुना घटक)",
                    content = "• उपघटकांचे वर्गीकरण व कारणमीमांसा\n• प्रात्यक्षिक कृती व समस्या निराकरण\n• मूल्यमापन व उजळणी",
                    outcome = "निरीक्षण, वर्गीकरण आणि तार्किक विचारांच्या आधारे विषय घटकाचे उपयोजन करतात.",
                    microOutcome = "१. विद्यार्थी गटचर्चेतून योग्य निष्कर्ष मांडू शकतील.\n२. विद्यार्थी नवीन परिस्थितीत शिकलेल्या ज्ञानाचा वापर करू शकतील.",
                    teacherSession = "प्रात्यक्षिक कृती, संवादात्मक प्रश्न आणि टप्प्याटप्प्याने समस्या सोडवण्याचे मार्गदर्शन करणे.",
                    groupWork = "प्रत्येक गटाला वेगळे उपकार्य देऊन गट प्रमुखाद्वारे वर्गात निष्कर्ष सादर करून घेणे.",
                    individualPractice = "स्वाध्याय, लघुलेखन/निरीक्षण तक्ता पूर्ण करणे आणि स्वतःचे उदाहरण तयार करणे.",
                    materials = "स्थानिक टाकाऊतून टिकाऊ साहित्य, तक्ते, सराव कार्ड, नकाशा/प्रतिकृती (विषयानुरूप).",
                    assessment = "१. दिलेल्या परिस्थितीवर आधारित योग्य पर्याय का निवडला ते सांगा.\n२. कृतीदरम्यान तुम्ही कोणते निरीक्षण नोंदवले?\n३. या ज्ञानाचा दैनंदिन जीवनात उपयोग कसा कराल?",
                    parentActivity = "आठवड्यातील एक दिवस मुलांसोबत निसर्ग/परिसर निरीक्षण किंवा वाचन उपक्रम ताणरहित वातावरणात राबवणे."
                )
            )
        }
    }
}

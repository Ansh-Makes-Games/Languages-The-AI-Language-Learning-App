package com.example.engine

enum class ExerciseType {
    MULTIPLE_CHOICE,
    FILL_IN_BLANK,
    WORD_ORDER,
    TRANSLATION,
    SCENARIO,
    CODE_COMPLETION,
    BUG_FIXING,
    OUTPUT_PREDICTION
}

data class CourseUnit(
    val id: String,
    val title: String,
    val description: String,
    val lessons: List<CourseLesson>
)

data class CourseLesson(
    val id: String,
    val title: String,
    val exercises: List<LessonExercise>
)

data class LessonExercise(
    val type: ExerciseType,
    val prompt: String,
    val context: String = "", // e.g. reading passage, conversational dialog, or source code block
    val options: List<String> = emptyList(),
    val correctAnswers: List<String>, // standard list of correct choices or in-order words (for ordering)
    val solutionCode: String = "",
    val explanation: String = ""
)

object ContentGenerator {

    val HumanLanguages = listOf(
        "English", "Hindi", "Urdu", "Bengali", "Punjabi", "Tamil", "Telugu", "Kannada", 
        "Malayalam", "Marathi", "Gujarati", "Spanish", "French", "German", "Italian", 
        "Portuguese", "Dutch", "Russian", "Ukraine", "Polish", "Turkish", "Arabic", 
        "Hebrew", "Persian", "Chinese", "Japanese", "Korean", "Thai", "Vietnamese", 
        "Indonesian", "Malay", "Swahili"
    )

    val ProgrammingLanguages = listOf(
        "Python", "Java", "JavaScript", "TypeScript", "C", "C++", "C#", "Rust", "Go", 
        "Kotlin", "Dart", "Swift", "PHP", "Ruby", "SQL", "Bash", "Lua", "R", "MATLAB", "Scala"
    )

    /**
     * Generates standard unit structures for selected human language
     */
    fun generateHumanSyllabus(lang: String): List<CourseUnit> {
        return listOf(
            CourseUnit(
                id = "unit1",
                title = "Unit 1: Foundations & Greetings",
                description = "Mastering standard welcomes, basic vocabulary noun pairs, and essential pronoun markers in $lang.",
                lessons = listOf(
                    CourseLesson(
                        id = "l1_1",
                        title = "Essential Greetings & Intros",
                        exercises = listOf(
                            LessonExercise(
                                type = ExerciseType.MULTIPLE_CHOICE,
                                prompt = "How do you say 'Hello' or the most generic warm welcoming greeting in $lang?",
                                options = getGreetingOptions(lang),
                                correctAnswers = listOf(getCorrectGreeting(lang)),
                                explanation = "Most standard social encounters kick off with this foundational expression."
                            ),
                            LessonExercise(
                                type = ExerciseType.FILL_IN_BLANK,
                                prompt = "Complete the friendly response: 'Yes, thank you' -> '___ , ${getThanksWord(lang)}'",
                                options = getYesNoOptions(lang),
                                correctAnswers = listOf(getYesWord(lang)),
                                explanation = "Affirmatives are key building blocks of daily dialogue."
                            ),
                            LessonExercise(
                                type = ExerciseType.WORD_ORDER,
                                prompt = "Rearrange words to translate: 'I am learning'",
                                options = getLearningWordsOptions(lang),
                                correctAnswers = getLearningWordsCorrect(lang),
                                explanation = "Subject-verb alignment is of core structural importance."
                            )
                        )
                    ),
                    CourseLesson(
                        id = "l1_2",
                        title = "Introducing Yourself & Origin",
                        exercises = listOf(
                            LessonExercise(
                                type = ExerciseType.SCENARIO,
                                prompt = "A conversational partner asks you: 'Where are you from?' Choose the most grammatically appropriate and natural self-representing answer.",
                                context = "Dialog: 'De dónde eres?' / 'Where are you from?'",
                                options = getOriginOptions(lang),
                                correctAnswers = listOf(getCorrectOrigin(lang)),
                                explanation = "Stating origin typically employs the origin prepositional markers."
                            ),
                            LessonExercise(
                                type = ExerciseType.TRANSLATION,
                                prompt = "Translate the sentence: 'Good day, my friend.'",
                                context = "Helpful hint: Keep note of masculine vs feminine adjectives.",
                                options = emptyList(),
                                correctAnswers = listOf(getGoodDayFriend(lang)),
                                explanation = "Friendly phrases use qualitative suffixes corresponding to social distance."
                            )
                        )
                    )
                )
            ),
            CourseUnit(
                id = "unit2",
                title = "Unit 2: Daily Social Routines & Cuisine",
                description = "Formulating breakfast plans, requesting directions to public squares, and expressing food preferences.",
                lessons = listOf(
                    CourseLesson(
                        id = "l2_1",
                        title = "Ordering Food & Drinks",
                        exercises = listOf(
                            LessonExercise(
                                type = ExerciseType.MULTIPLE_CHOICE,
                                prompt = "Which of the following items represents 'Water' in $lang?",
                                options = getWaterOptions(lang),
                                correctAnswers = listOf(getWaterWord(lang)),
                                explanation = "Hydration is the most vital survival vocabulary item."
                            ),
                            LessonExercise(
                                type = ExerciseType.FILL_IN_BLANK,
                                prompt = "Complete the dining order: 'Please, I want some ___ (Bread)'",
                                options = getBreadOptions(lang),
                                correctAnswers = listOf(getBreadWord(lang)),
                                explanation = "Refining restaurant ordering patterns creates operational fluency."
                            )
                        )
                    )
                )
            )
        )
    }

    /**
     * Generates standard units for selected programming language
     */
    fun generateProgSyllabus(lang: String): List<CourseUnit> {
        return listOf(
            CourseUnit(
                id = "unit1",
                title = "Unit 1: Syntax Foundations & Variables",
                description = "Understanding data declarations, structural operators, standard variables output streams, and string representations in $lang.",
                lessons = listOf(
                    CourseLesson(
                        id = "l1_1",
                        title = "Variables & Screen Outputs",
                        exercises = listOf(
                            LessonExercise(
                                type = ExerciseType.MULTIPLE_CHOICE,
                                prompt = "Which declaration format correctly binds an integer value to a literal variable 'score' in $lang?",
                                options = getVariableDeclarationChoices(lang),
                                correctAnswers = listOf(getCorrectVariableDecl(lang)),
                                explanation = "Defining memory tokens under standard styling rules avoids namespace conflicts."
                            ),
                            LessonExercise(
                                type = ExerciseType.OUTPUT_PREDICTION,
                                prompt = "What is the expected stdout output of the following command syntax sequence?",
                                context = getOutputCodeSnippet(lang),
                                options = getOutputChoices(lang),
                                correctAnswers = listOf(getCorrectOutput(lang)),
                                explanation = "Variables hold values that resolve sequentially on stack evaluations."
                            ),
                            LessonExercise(
                                type = ExerciseType.CODE_COMPLETION,
                                prompt = "Fill in the missing command fragment to correctly print 'Success' to the system screen console.",
                                context = getCodeCompletionSnippet(lang),
                                options = getCodeCompletionChoices(lang),
                                correctAnswers = listOf(getCorrectCodeCompletion(lang)),
                                explanation = "Output channels generally pipe text string buffers directly."
                            )
                        )
                    )
                )
            ),
            CourseUnit(
                id = "unit2",
                title = "Unit 2: Logic, Decisions & Control Loops",
                description = "Designing conditional forks with boolean conditions, configuring increment routines, and managing loops.",
                lessons = listOf(
                    CourseLesson(
                        id = "l2_1",
                        title = "Boolean logic Forks & Loop Ranges",
                        exercises = listOf(
                            LessonExercise(
                                type = ExerciseType.BUG_FIXING,
                                prompt = "The following snippet fails with syntax errors or bad indexing. Identify the correct fix parameter.",
                                context = getBugFixingSnippet(lang),
                                options = getBugFixingChoices(lang),
                                correctAnswers = listOf(getCorrectBugFix(lang)),
                                explanation = "Scope operators and boundary values are standard logic debugging hotspots."
                            )
                        )
                    )
                )
            )
        )
    }

    // --- PROCEDURAL LANGUAGE VOCABULARY HELPERS ---

    private fun getGreetingOptions(lang: String): List<String> = when (lang.lowercase()) {
        "spanish" -> listOf("Hola", "Adios", "Gracias", "Por favor")
        "french" -> listOf("Bonjour", "Au revoir", "Merci", "S'il vous plaît")
        "german" -> listOf("Hallo", "Tschüss", "Danke", "Bitte")
        "japanese" -> listOf("Konnichiwa (こんにちは)", "Sayonara", "Arigatou", "Hai")
        "hindi" -> listOf("Namaste (नमस्ते)", "Alvida", "Dhanyavad", "Haan")
        "urdu" -> listOf("Assalam-o-Alaikum (السلام علیکم)", "Khuda Hafiz", "Shukriya", "Ji Haan")
        "chinese" -> listOf("Nǐ hǎo (你好)", "Zàijiàn", "Xièxiè", "Qǐng")
        "russian" -> listOf("Privet (Привет)", "Poka", "Spasibo", "Pozhaluysta")
        "arabic" -> listOf("Marhaban (مرحباً)", "Ma'asalaama", "Shukran", "Min fadlik")
        else -> listOf("Hello / Hi", "Bye / Adieu", "Thank You", "Please")
    }

    private fun getCorrectGreeting(lang: String): String = when (lang.lowercase()) {
        "spanish" -> "Hola"
        "french" -> "Bonjour"
        "german" -> "Hallo"
        "japanese" -> "Konnichiwa (こんにちは)"
        "hindi" -> "Namaste (नमस्ते)"
        "urdu" -> "Assalam-o-Alaikum (السلام علیکم)"
        "chinese" -> "Nǐ hǎo (你好)"
        "russian" -> "Privet (Привет)"
        "arabic" -> "Marhaban (مرحباً)"
        else -> "Hello / Hi"
    }

    private fun getYesNoOptions(lang: String): List<String> = when (lang.lowercase()) {
        "spanish" -> listOf("Sí", "No", "Hola", "Amigo")
        "french" -> listOf("Oui", "Non", "Bonjour", "Ami")
        "german" -> listOf("Ja", "Nein", "Hallo", "Freund")
        "japanese" -> listOf("Hai (はい)", "Iie", "Konnichiwa", "Tomodachi")
        "hindi" -> listOf("Haan (हाँ)", "Nahi", "Namaste", "Dost")
        "urdu" -> listOf("Ji (جی)", "Nahi", "Assalam", "Dost")
        "chinese" -> listOf("Shì ( de )", "Bù", "Nǐ hǎo", "Péngyǒu")
        else -> listOf("Yes", "No", "Maybe", "Hello")
    }

    private fun getYesWord(lang: String): String = when (lang.lowercase()) {
        "spanish" -> "Sí"
        "french" -> "Oui"
        "german" -> "Ja"
        "japanese" -> "Hai (はい)"
        "hindi" -> "Haan (हाँ)"
        "urdu" -> "Ji (جی)"
        "chinese" -> "Shì ( de )"
        else -> "Yes"
    }

    private fun getThanksWord(lang: String): String = when (lang.lowercase()) {
        "spanish" -> "gracias"
        "french" -> "merci"
        "german" -> "danke"
        "japanese" -> "arigatou"
        "hindi" -> "dhanyavad"
        "urdu" -> "shukriya"
        "chinese" -> "xièxiè"
        else -> "thanks"
    }

    private fun getLearningWordsOptions(lang: String): List<String> = when (lang.lowercase()) {
        "spanish" -> listOf("aprendo", "Yo", "idiomas", "hablo")
        "french" -> listOf("j'apprends", "Je", "langues", "parle")
        "german" -> listOf("ich", "lerne", "Sprachen", "spreche")
        else -> listOf("I", "learning", "am", "languages")
    }

    private fun getLearningWordsCorrect(lang: String): List<String> = when (lang.lowercase()) {
        "spanish" -> listOf("Yo", "aprendo")
        "french" -> listOf("Je", "j'apprends")
        "german" -> listOf("ich", "lerne")
        else -> listOf("I", "am", "learning")
    }

    private fun getOriginOptions(lang: String): List<String> = when (lang.lowercase()) {
        "spanish" -> listOf("Soy de España.", "Tengo hambre.", "Me llamo Juan.", "Hace frío.")
        "french" -> listOf("Je viens de France.", "J'ai faim.", "Je m'appelle Jean.", "Il fait froid.")
        "german" -> listOf("Ich komme aus Deutschland.", "Ich habe Hunger.", "Ich heiße Hans.", "Es ist kalt.")
        else -> listOf("I'm from Earth.", "I need food.", "Inside a room.", "It is winter.")
    }

    private fun getCorrectOrigin(lang: String): String = when (lang.lowercase()) {
        "spanish" -> "Soy de España."
        "french" -> "Je viens de France."
        "german" -> "Ich komme aus Deutschland."
        else -> "I'm from Earth."
    }

    private fun getGoodDayFriend(lang: String): String = when (lang.lowercase()) {
        "spanish" -> "Buen día mi amigo"
        "french" -> "Bon jour mon ami"
        "german" -> "Guten Tag mein Freund"
        else -> "Good day my friend"
    }

    private fun getWaterOptions(lang: String): List<String> = when (lang.lowercase()) {
        "spanish" -> listOf("Agua", "Leche", "Cerveza", "Vino")
        "french" -> listOf("Eau", "Lait", "Bière", "Vin")
        "german" -> listOf("Wasser", "Milch", "Bier", "Wein")
        else -> listOf("Water", "Milk", "Beer", "Wine")
    }

    private fun getWaterWord(lang: String): String = when (lang.lowercase()) {
        "spanish" -> "Agua"
        "french" -> "Eau"
        "german" -> "Wasser"
        else -> "Water"
    }

    private fun getBreadOptions(lang: String): List<String> = when (lang.lowercase()) {
        "spanish" -> listOf("Pan", "Manzana", "Carne", "Pescado")
        "french" -> listOf("Pain", "Pomme", "Viande", "Poisson")
        "german" -> listOf("Brot", "Apfel", "Fleisch", "Fisch")
        else -> listOf("Bread", "Apple", "Meat", "Fish")
    }

    private fun getBreadWord(lang: String): String = when (lang.lowercase()) {
        "spanish" -> "Pan"
        "french" -> "Pain"
        "german" -> "Brot"
        else -> "Bread"
    }

    // --- PROCEDURAL PROGRAMMING LANGUAGE HELPERS ---

    private fun getVariableDeclarationChoices(lang: String): List<String> = when (lang.lowercase()) {
        "python" -> listOf("score = 100", "int score = 100;", "var score : Int = 100", "let score = 100;")
        "javascript", "typescript" -> listOf("let score = 100;", "val score = 100", "int score = 100;", "score := 100")
        "kotlin" -> listOf("val score: Int = 100", "score = 100", "int score = 100;", "var score := 100")
        "rust" -> listOf("let score: i32 = 100;", "score = 100;", "val score = 100;", "var score = 100;")
        "go" -> listOf("score := 100", "int score = 100", "let score = 100", "var score Int = 100")
        "sql" -> listOf("DECLARE @score INT = 100;", "let score = 100;", "score = 100;", "val score = 100")
        else -> listOf("score = 100", "let score = 100;", "val score = 100", "int score = 100;")
    }

    private fun getCorrectVariableDecl(lang: String): String = when (lang.lowercase()) {
        "python" -> "score = 100"
        "javascript", "typescript" -> "let score = 100;"
        "kotlin" -> "val score: Int = 100"
        "rust" -> "let score: i32 = 100;"
        "go" -> "score := 100"
        "sql" -> "DECLARE @score INT = 100;"
        else -> "score = 100"
    }

    private fun getOutputCodeSnippet(lang: String): String = when (lang.lowercase()) {
        "python" -> """
            x = 12
            y = 8
            print(x + y)
        """.trimIndent()
        "javascript", "typescript" -> """
            let x = 12;
            let y = 8;
            console.log(x + y);
        """.trimIndent()
        "kotlin" -> """
            val x = 12
            val y = 8
            println(x + y)
        """.trimIndent()
        "sql" -> """
            SELECT (12 + 8) AS result;
        """.trimIndent()
        else -> """
            int x = 12;
            int y = 8;
            print(x + y);
        """.trimIndent()
    }

    private fun getOutputChoices(lang: String): List<String> = listOf("4", "128", "20", "Syntax Error")

    private fun getCorrectOutput(lang: String): String = "20"

    private fun getCodeCompletionSnippet(lang: String): String = when (lang.lowercase()) {
        "python" -> """
            # Print success message
            ___("Success")
        """.trimIndent()
        "javascript", "typescript" -> """
            # Log success message
            ___.log("Success");
        """.trimIndent()
        "kotlin" -> """
            # standard output string
            ___("Success")
        """.trimIndent()
        "sql" -> """
            ___ * FROM members_table;
        """.trimIndent()
        else -> """
            ___("Success");
        """.trimIndent()
    }

    private fun getCodeCompletionChoices(lang: String): List<String> = when (lang.lowercase()) {
        "python" -> listOf("print", "echo", "console.log", "output")
        "javascript", "typescript" -> listOf("console", "System.print", "log", "window.out")
        "kotlin" -> listOf("println", "printf", "out.print", "Log.d")
        "sql" -> listOf("SELECT", "GET", "SHOW", "QUERY")
        else -> listOf("print", "println", "console.log", "echo")
    }

    private fun getCorrectCodeCompletion(lang: String): String = when (lang.lowercase()) {
        "python" -> "print"
        "javascript", "typescript" -> "console"
        "kotlin" -> "println"
        "sql" -> "SELECT"
        else -> "print"
    }

    private fun getBugFixingSnippet(lang: String): String = when (lang.lowercase()) {
        "python" -> """
            # Correct the indentation bug
            def count_to_three():
            for i in range(1, 4):
            print(i)
        """.trimIndent()
        "javascript" -> """
            # Missing parameter signature
            const greetUser = () => {
              return "Hello, " + name; 
            }
        """.trimIndent()
        else -> """
            # standard off-by-one check
            val arr = arrayOf(1, 2, 3)
            println(arr[3]) 
        """.trimIndent()
    }

    private fun getBugFixingChoices(lang: String): List<String> = when (lang.lowercase()) {
        "python" -> listOf("Indent the block statements inside python function body", "Use braces { } instead of indentations", "Remove colon mark after range declaration", "Replace range(1, 4) with range(0, 3)")
        "javascript" -> listOf("Add 'name' parameter into arrow signature greetUser = (name) =>", "Assign const array directly inside function execution", "Declare greetUser with capital G definition", "End function statement block with double semicolons")
        else -> listOf("Array index is out of bounds; maximum valid index is 2", "Convert Array to ArrayList manually in runtime", "Change arrayOf to listOf instead of array definition", "Change println statement to show index with negative brackets")
    }

    private fun getCorrectBugFix(lang: String): String = when (lang.lowercase()) {
        "python" -> "Indent the block statements inside python function body"
        "javascript" -> "Add 'name' parameter into arrow signature greetUser = (name) =>"
        else -> "Array index is out of bounds; maximum valid index is 2"
    }
}

package com.example.engine

import kotlin.math.max

object SpacedRepetitionEngine {

    data class SrsState(
        val interval: Int,
        val repetitions: Int,
        val easinessFactor: Float,
        val nextReviewMs: Long
    )

    /**
     * Executes the SM-2 spaced repetition calculation based on:
     * - quality: scoring response from 0 (complete failure) to 5 (perfect recall)
     * - previous params: [interval] (days), [repetitions], [easinessFactor]
     */
    fun calculateNextReview(
        quality: Int, // 0 to 5
        prevInterval: Int,
        prevRepetitions: Int,
        prevEasinessFactor: Float
    ): SrsState {
        val q = max(0, minOf(5, quality))
        
        // 1. Calculate repetitions (repetitions resets on incorrect responses q < 3)
        val reps = if (q >= 3) {
            prevRepetitions + 1
        } else {
            0
        }

        // 2. Calculate interval
        val interval = when (reps) {
            0 -> 1
            1 -> 1
            2 -> 6
            else -> {
                val calculated = (prevInterval * prevEasinessFactor).toInt()
                max(1, calculated)
            }
        }

        // 3. Calculate easiness factor
        // EF' = EF + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02))
        var ef = prevEasinessFactor + (0.1f - (5 - q) * (0.08f + (5 - q) * 0.02f))
        if (ef < 1.3f) {
            ef = 1.3f // bound minimum easiness factor as per SM-2 specifications
        }

        // 4. Calculate next review epoch millisecond timestamp
        val oneDayMs = 24L * 60L * 60L * 1000L
        val nextReviewMs = System.currentTimeMillis() + (interval * oneDayMs)

        return SrsState(
            interval = interval,
            repetitions = reps,
            easinessFactor = ef,
            nextReviewMs = nextReviewMs
        )
    }

    /**
     * Generates a starter pack of card items for a selected language when a course starts, so the review deck is loaded offline.
     */
    fun generateStarterCards(language: String): List<StarterCardTemplate> {
        return when (language.lowercase()) {
            "spanish" -> listOf(
                StarterCardTemplate("How do you translate: 'Good morning'?", "Buenos días", "Greeting used until noon."),
                StarterCardTemplate("How do you translate: 'Thank you very much'?", "Muchas gracias", "Polite gratitude."),
                StarterCardTemplate("How do you translate: 'Where is the bathroom?'?", "¿Dónde está el baño?", "Extremely useful travel question."),
                StarterCardTemplate("How do you translate: 'Nice to meet you'?", "Mucho gusto", "Introductory phrase."),
                StarterCardTemplate("How do you say: 'Goodbye'?", "Adiós", "Farewell greeting.")
            )
            "french" -> listOf(
                StarterCardTemplate("How do you say: 'Good evening'?", "Bonsoir", "Evening greeting."),
                StarterCardTemplate("How do you say: 'My name is...'?", "Je m'appelle...", "Personal introduction."),
                StarterCardTemplate("How do you say: 'Please (formal)'?", "S'il vous plaît", "Politeness indicator."),
                StarterCardTemplate("How do you say: 'How are you?'?", "Comment ça va?", "Casual wellness query."),
                StarterCardTemplate("How do you say: 'Pardon me'?", "Excusez-moi", "Apologetic attention request.")
            )
            "german" -> listOf(
                StarterCardTemplate("How do you say: 'Welcome'?", "Willkommen", "Welcoming greeting."),
                StarterCardTemplate("How do you say: 'How much does this cost?'?", "Wie viel kostet das?", "Shopping vocabulary."),
                StarterCardTemplate("How do you say: 'Do you speak English?'?", "Sprechen Sie Englisch?", "Language assistance."),
                StarterCardTemplate("How do you say: 'See you later'?", "Bis später", "Future farewell."),
                StarterCardTemplate("How do you say: 'I don't understand'?", "Ich verstehe nicht", "Comprehension aid.")
            )
            "python" -> listOf(
                StarterCardTemplate("How do you define a function in Python?", "def function_name():", "Uses 'def' followed by identifier and colon."),
                StarterCardTemplate("How do you print a string with formatted variables (f-string)?", "print(f'Hello {name}')", "f-prefix combined with placeholders inside curly braces."),
                StarterCardTemplate("How do you check length of a list 'items'?", "len(items)", "Builtin len() function returns item count."),
                StarterCardTemplate("How do you convert string '5' to an integer?", "int('5')", "Constructor int() performs type parsing."),
                StarterCardTemplate("How do you add an item 'apple' to list 'fruits'?", "fruits.append('apple')", "Modifies list in place by appending to tail.")
            )
            "javascript" -> listOf(
                StarterCardTemplate("How do you write a standard modern arrow function syntax?", "const myFunc = () => {}", "ES6 arrow syntax binds lexical scope."),
                StarterCardTemplate("How do you log a debug statement in the JS browser or node console?", "console.log(value)", "Standard console channel."),
                StarterCardTemplate("How do you declare a read-only constant block variable?", "const config = {}", "Block scope variable that cannot be reassigned."),
                StarterCardTemplate("How do you stringify an object 'data' to JSON?", "JSON.stringify(data)", "Standard encoder utility."),
                StarterCardTemplate("How do you map values of an array to double size?", "numbers.map(x => x * 2)", "Array transform projection.")
            )
            else -> listOf(
                StarterCardTemplate("Translate the core name of this tool", "Languages", "Main topic of your active learning course."),
                StarterCardTemplate("What is our offline database engine?", "Room DB", "SQLite abstract wrapper component."),
                StarterCardTemplate("What does SM-2 stand for?", "SuperMemo Model 2", "The core mathematical algorithmic driver of this scheduler.")
            )
        }
    }

    data class StarterCardTemplate(val prompt: String, val answer: String, val info: String)
}

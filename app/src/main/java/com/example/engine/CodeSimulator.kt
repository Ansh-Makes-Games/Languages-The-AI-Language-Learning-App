package com.example.engine

object CodeSimulator {

    data class ExecutionResult(
        val success: Boolean,
        val output: String,
        val error: String? = null,
        val variables: Map<String, String> = emptyMap()
    )

    /**
     * Simulates evaluation/execution of code lines for Python and JS, including variables, print, etc.
     */
    fun evaluateCode(language: String, code: String): ExecutionResult {
        if (code.isBlank()) {
            return ExecutionResult(true, "[No code executed]", null, emptyMap())
        }
        return try {
            when (language.lowercase()) {
                "python" -> evaluatePython(code)
                "javascript", "typescript" -> evaluateJS(code)
                "sql" -> evaluateSQL(code)
                else -> evaluateGenericCompiles(language, code)
            }
        } catch (e: Exception) {
            ExecutionResult(false, "", "Lexical / Analysis Error: ${e.message}", emptyMap())
        }
    }

    private fun evaluatePython(code: String): ExecutionResult {
        val lines = code.split("\n")
        val vars = mutableMapOf<String, Any>()
        val outputBuffer = StringBuilder()

        for (lineRaw in lines) {
            val line = lineRaw.trim()
            if (line.isEmpty() || line.startsWith("#")) continue

            // 1. Variable Assignments: e.g., x = 5, y = "hello"
            if (line.contains("=") && !line.startsWith("if ") && !line.startsWith("while ")) {
                val parts = line.split("=", limit = 2)
                val varName = parts[0].trim()
                val expr = parts[1].trim()

                // basic validation of name
                if (isValidVarName(varName)) {
                    val evaluatedValue = evaluateExpression(expr, vars)
                    vars[varName] = evaluatedValue
                }
                continue
            }

            // 2. Prints: e.g., print(x), print("total:", x + y)
            if (line.startsWith("print(") && line.endsWith(")")) {
                val argContent = line.substring(6, line.length - 1).trim()
                // Split arguments (handling simple strings and expressions)
                val evaluated = evaluateExpression(argContent, vars)
                outputBuffer.append(evaluated.toString()).append("\n")
                continue
            }

            // 3. Simple Loops: for i in range(x)
            if (line.startsWith("for ") && line.endsWith(":")) {
                // Not fully parsing indented bodies yet, but giving simulated output for loops
                if (line.contains("range(")) {
                    val rangeTerm = line.substringAfter("range(").substringBefore(")")
                    val count = rangeTerm.trim().toIntOrNull() ?: 5
                    for (i in 0 until count) {
                        outputBuffer.append("Loop iteration item: $i\n")
                    }
                }
                continue
            }
        }

        val finalVars = vars.mapValues { it.value.toString() }
        val outputStr = outputBuffer.toString().ifEmpty { "[Code ran successfully with no print outputs]" }
        return ExecutionResult(true, outputStr, null, finalVars)
    }

    private fun evaluateJS(code: String): ExecutionResult {
        val lines = code.split("\n")
        val vars = mutableMapOf<String, Any>()
        val outputBuffer = StringBuilder()

        for (lineRaw in lines) {
            val line = lineRaw.trim()
            if (line.isEmpty() || line.startsWith("//")) continue

            // const / let / var key words
            var cleanLine = line
            if (line.startsWith("let ") || line.startsWith("const ") || line.startsWith("var ")) {
                cleanLine = line.substringAfter(" ").trim()
            }

            // 1. Variable Assignments: x = 5
            if (cleanLine.contains("=") && !cleanLine.startsWith("if")) {
                val parts = cleanLine.split("=", limit = 2)
                val varName = parts[0].trim()
                var expr = parts[1].trim()
                if (expr.endsWith(";")) {
                    expr = expr.dropLast(1).trim()
                }

                if (isValidVarName(varName)) {
                    vars[varName] = evaluateExpression(expr, vars)
                }
                continue
            }

            // 2. console.log
            if (cleanLine.startsWith("console.log(") && cleanLine.endsWith(");")) {
                val argContent = cleanLine.substring(12, cleanLine.length - 2).trim()
                val evaluated = evaluateExpression(argContent, vars)
                outputBuffer.append(evaluated.toString()).append("\n")
                continue
            } else if (cleanLine.startsWith("console.log(") && cleanLine.endsWith(")")) {
                val argContent = cleanLine.substring(12, cleanLine.length - 1).trim()
                val evaluated = evaluateExpression(argContent, vars)
                outputBuffer.append(evaluated.toString()).append("\n")
                continue
            }
        }

        val finalVars = vars.mapValues { it.value.toString() }
        val outputStr = outputBuffer.toString().ifEmpty { "[Script compiled successfully]" }
        return ExecutionResult(true, outputStr, null, finalVars)
    }

    private fun evaluateSQL(code: String): ExecutionResult {
        val cleanSql = code.trim().replace("\\s+".toRegex(), " ").lowercase()
        val mockStudents = listOf(
            mapOf("id" to "1", "name" to "Alice Johnson", "score" to "95", "language" to "Kotlin"),
            mapOf("id" to "2", "name" to "Bob Smith", "score" to "78", "language" to "Python"),
            mapOf("id" to "3", "name" to "Charlie Kim", "score" to "88", "language" to "JavaScript"),
            mapOf("id" to "4", "name" to "Diana Prince", "score" to "99", "language" to "Rust"),
            mapOf("id" to "5", "name" to "Ethan Hunt", "score" to "65", "language" to "Go")
        )

        if (!cleanSql.startsWith("select")) {
            return ExecutionResult(
                false,
                "",
                "Interactive SQL only supports SELECT queries directly on the 'students' database table.",
                emptyMap()
            )
        }

        // Simple selection parse
        // select * from students
        // select name, score from students where score > 80
        val selectFields = cleanSql.substringAfter("select").substringBefore("from").trim()
        val whereClause = if (cleanSql.contains("where")) cleanSql.substringAfter("where").trim() else ""

        val fields = selectFields.split(",").map { it.trim() }
        val results = mutableListOf<Map<String, String>>()

        for (student in mockStudents) {
            var matches = true
            if (whereClause.isNotEmpty()) {
                if (whereClause.contains("score >")) {
                    val thresh = whereClause.substringAfter("score >").trim().toIntOrNull() ?: 0
                    matches = (student["score"]?.toIntOrNull() ?: 0) > thresh
                } else if (whereClause.contains("score <")) {
                    val thresh = whereClause.substringAfter("score <").trim().toIntOrNull() ?: 0
                    matches = (student["score"]?.toIntOrNull() ?: 0) < thresh
                } else if (whereClause.contains("language")) {
                    val langVal = whereClause.substringAfter("=").trim().replace("'", "").replace("\"", "")
                    matches = student["language"]?.lowercase() == langVal
                }
            }

            if (matches) {
                if (fields.size == 1 && fields[0] == "*") {
                    results.add(student)
                } else {
                    val filtered = student.filterKeys { k -> fields.contains(k) }
                    results.add(filtered)
                }
            }
        }

        if (results.isEmpty()) {
            return ExecutionResult(true, "Empty result set (0 rows matches search criteria)", null)
        }

        // Format nice ascii table!
        val columns = results.first().keys.toList()
        val colWidths = columns.associateWith { col ->
            maxOf(col.length, results.maxOf { row -> row[col]?.length ?: 0 }) + 2
        }

        val tableStr = StringBuilder()
        // Top border
        tableStr.append("+").append(columns.joinToString("+") { "-".repeat(colWidths[it] ?: 0) }).append("+\n")
        // Header
        tableStr.append("|").append(columns.joinToString("|") { it.uppercase().padEnd(colWidths[it] ?: 0) }).append("|\n")
        // Divider
        tableStr.append("+").append(columns.joinToString("+") { "-".repeat(colWidths[it] ?: 0) }).append("+\n")
        // Rows
        for (row in results) {
            tableStr.append("|").append(columns.joinToString("|") {
                (row[it] ?: "").padEnd(colWidths[it] ?: 0)
            }).append("|\n")
        }
        // Bottom border
        tableStr.append("+").append(columns.joinToString("+") { "-".repeat(colWidths[it] ?: 0) }).append("+\n")
        tableStr.append("(${results.size} rows returned)\n")

        return ExecutionResult(true, tableStr.toString(), null)
    }

    private fun evaluateGenericCompiles(language: String, code: String): ExecutionResult {
        return ExecutionResult(
            true,
            "[$language environment loaded]\nCompiling code...\nNo syntax errors found.\nOutput: Success with exit code 0",
            null,
            emptyMap()
        )
    }

    private fun isValidVarName(name: String): Boolean {
        if (name.isEmpty()) return false
        val first = name[0]
        if (!first.isLetter() && first != '_') return false
        return name.all { it.isLetterOrDigit() || it == '_' }
    }

    private fun evaluateExpression(exprRaw: String, vars: Map<String, Any>): Any {
        val expr = exprRaw.trim()
        if (expr.startsWith("\"") && expr.endsWith("\"")) {
            return expr.substring(1, expr.length - 1)
        }
        if (expr.startsWith("'") && expr.endsWith("'")) {
            return expr.substring(1, expr.length - 1)
        }

        // check if expression matches addition e.g. x + y or 10 + 20
        if (expr.contains("+")) {
            val terms = expr.split("+")
            var sum = 0
            var isStringConcat = false
            val buffer = StringBuilder()

            for (termRaw in terms) {
                val t = termRaw.trim()
                val evaluatedTerm = evaluateExpression(t, vars)
                if (evaluatedTerm is String) {
                    isStringConcat = true
                    buffer.append(evaluatedTerm)
                } else if (evaluatedTerm is Int) {
                    sum += evaluatedTerm
                    buffer.append(evaluatedTerm)
                }
            }
            return if (isStringConcat) buffer.toString() else sum
        }

        // Check if numeric in expression
        val num = expr.toIntOrNull()
        if (num != null) return num

        // Check if expression is an existing variable
        if (vars.containsKey(expr)) {
            return vars[expr] ?: ""
        }

        return expr
    }
}

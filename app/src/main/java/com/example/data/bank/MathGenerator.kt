package com.example.data.bank

import com.example.data.model.DifficultyLevel
import com.example.data.model.ExerciseQuestion
import com.example.data.model.SubjectArea
import kotlin.math.abs
import kotlin.random.Random

enum class MathTopic(val skillId: String, val label: String) {
    SUMAS("math_sumas", "Sumas"),
    RESTAS("math_restas", "Restas"),
    MULTIPLICACIONES("math_multiplicaciones", "Multiplicaciones"),
    DIVISIONES("math_divisiones", "Divisiones"),
    TABLAS("math_tablas", "Tablas del 1 al 12"),
    CALCULO_MENTAL("math_calculo_mental", "Cálculo mental"),
    PROBLEMAS("math_problemas", "Problemas cotidianos")
}

object MathGenerator {

    fun generateBatch(
        topic: MathTopic,
        level: DifficultyLevel,
        count: Int = 5,
        seedOffset: Int = 0,
        specificTable: Int? = null
    ): List<ExerciseQuestion> {
        val rng = Random(System.nanoTime() + seedOffset)
        return (0 until count).map { idx ->
            generateOne(topic, level, rng, idx, specificTable)
        }
    }

    fun generateOne(
        topic: MathTopic,
        level: DifficultyLevel,
        rng: Random = Random.Default,
        index: Int = 0,
        specificTable: Int? = null
    ): ExerciseQuestion {
        return when (topic) {
            MathTopic.SUMAS -> generateSuma(level, rng, index)
            MathTopic.RESTAS -> generateResta(level, rng, index)
            MathTopic.MULTIPLICACIONES -> generateMultiplicacion(level, rng, index)
            MathTopic.DIVISIONES -> generateDivision(level, rng, index)
            MathTopic.TABLAS -> generateTabla(level, rng, index, specificTable)
            MathTopic.CALCULO_MENTAL -> generateCalculoMental(level, rng, index)
            MathTopic.PROBLEMAS -> generateProblema(level, rng, index)
        }
    }

    private fun generateSuma(level: DifficultyLevel, rng: Random, idx: Int): ExerciseQuestion {
        val (a, b) = when (level) {
            DifficultyLevel.FACIL -> rng.nextInt(12, 55) to rng.nextInt(10, 44)
            DifficultyLevel.INTERMEDIO -> rng.nextInt(120, 480) to rng.nextInt(85, 390)
            DifficultyLevel.AVANZADO -> rng.nextInt(450, 1850) to rng.nextInt(320, 1450)
            DifficultyLevel.EXPERTO -> rng.nextInt(1250, 4900) to rng.nextInt(1150, 4600)
        }
        val ans = a + b
        val unitsA = a % 10
        val unitsB = b % 10
        val explanation = buildString {
            append("Sumamos $a + $b paso a paso:\n")
            append("1. Unidades: $unitsA + $unitsB = ${unitsA + unitsB}.\n")
            append("2. Sumamos decenas y centenas llevando si hace falta.\n")
            append("Resultado: $ans.")
        }
        return ExerciseQuestion(
            id = "math_suma_${level.level}_${a}_${b}_$idx",
            subject = SubjectArea.MATEMATICAS,
            skillId = MathTopic.SUMAS.skillId,
            skillName = MathTopic.SUMAS.label,
            level = level,
            prompt = "¿Cuánto es $a + $b?",
            options = buildNumericOptions(ans, rng),
            correctAnswer = ans.toString(),
            stepByStepExplanation = explanation,
            hint = "Prueba separar en centenas, decenas y unidades. Por ejemplo, suma primero ${a - unitsA} + ${b - unitsB}.",
            isWrittenInput = idx % 3 == 2
        )
    }

    private fun generateResta(level: DifficultyLevel, rng: Random, idx: Int): ExerciseQuestion {
        val (b, a) = when (level) {
            DifficultyLevel.FACIL -> {
                val sub = rng.nextInt(11, 39)
                sub to (sub + rng.nextInt(12, 58))
            }
            DifficultyLevel.INTERMEDIO -> {
                val sub = rng.nextInt(65, 290)
                sub to (sub + rng.nextInt(90, 420))
            }
            DifficultyLevel.AVANZADO -> {
                val sub = rng.nextInt(340, 1250)
                sub to (sub + rng.nextInt(410, 1600))
            }
            DifficultyLevel.EXPERTO -> {
                val sub = rng.nextInt(1200, 3800)
                sub to (sub + rng.nextInt(1400, 4900))
            }
        }
        val ans = a - b
        val explanation = "Para calcular $a - $b, empezamos por las unidades (si la cifra de arriba es menor, pedimos 1 decena prestada) y luego restamos decenas y centenas.\nComprobación: $ans + $b = $a."
        return ExerciseQuestion(
            id = "math_resta_${level.level}_${a}_${b}_$idx",
            subject = SubjectArea.MATEMATICAS,
            skillId = MathTopic.RESTAS.skillId,
            skillName = MathTopic.RESTAS.label,
            level = level,
            prompt = "¿Cuánto es $a - $b?",
            options = buildNumericOptions(ans, rng),
            correctAnswer = ans.toString(),
            stepByStepExplanation = explanation,
            hint = "Piensa cuánto le falta a $b para llegar a $a.",
            isWrittenInput = idx % 3 == 2
        )
    }

    private fun generateMultiplicacion(level: DifficultyLevel, rng: Random, idx: Int): ExerciseQuestion {
        val (a, b) = when (level) {
            DifficultyLevel.FACIL -> rng.nextInt(2, 10) to rng.nextInt(2, 10)
            DifficultyLevel.INTERMEDIO -> rng.nextInt(11, 35) to rng.nextInt(3, 9)
            DifficultyLevel.AVANZADO -> rng.nextInt(24, 75) to rng.nextInt(6, 13)
            DifficultyLevel.EXPERTO -> rng.nextInt(18, 48) to rng.nextInt(12, 26)
        }
        val ans = a * b
        val tens = (a / 10) * 10
        val units = a % 10
        val explanation = if (a >= 10) {
            "Descomponemos $a en $tens + $units:\n" +
                "• $tens × $b = ${tens * b}\n" +
                "• $units × $b = ${units * b}\n" +
                "Sumamos ambos resultados: ${tens * b} + ${units * b} = $ans."
        } else {
            "Multiplicar $a × $b significa sumar $a veces el número $b (o $b veces el $a). Resultado: $ans."
        }
        return ExerciseQuestion(
            id = "math_mult_${level.level}_${a}_${b}_$idx",
            subject = SubjectArea.MATEMATICAS,
            skillId = MathTopic.MULTIPLICACIONES.skillId,
            skillName = MathTopic.MULTIPLICACIONES.label,
            level = level,
            prompt = "¿Cuánto es $a × $b?",
            options = buildNumericOptions(ans, rng),
            correctAnswer = ans.toString(),
            stepByStepExplanation = explanation,
            hint = if (a >= 10) "Multiplica primero las decenas ($tens × $b) y luego las unidades ($units × $b)." else "Puedes contar de $b en $b, $a veces.",
            isWrittenInput = idx % 3 == 2
        )
    }

    private fun generateDivision(level: DifficultyLevel, rng: Random, idx: Int): ExerciseQuestion {
        // Avoid non-exact divisions at the beginning; introduce division with remainder/multi-step progressively in Avanzado/Experto
        if (level == DifficultyLevel.FACIL || level == DifficultyLevel.INTERMEDIO || idx % 2 == 0) {
            val divisor = when (level) {
                DifficultyLevel.FACIL -> rng.nextInt(2, 7)
                DifficultyLevel.INTERMEDIO -> rng.nextInt(4, 11)
                DifficultyLevel.AVANZADO -> rng.nextInt(6, 13)
                DifficultyLevel.EXPERTO -> rng.nextInt(8, 16)
            }
            val quotient = when (level) {
                DifficultyLevel.FACIL -> rng.nextInt(2, 10)
                DifficultyLevel.INTERMEDIO -> rng.nextInt(6, 16)
                DifficultyLevel.AVANZADO -> rng.nextInt(12, 28)
                DifficultyLevel.EXPERTO -> rng.nextInt(15, 42)
            }
            val dividend = divisor * quotient
            val explanation = "Dividir $dividend ÷ $divisor es repartir $dividend en $divisor grupos iguales.\n" +
                "Buscamos qué número multiplicado por $divisor da $dividend:\n" +
                "$divisor × $quotient = $dividend.\n" +
                "Por lo tanto, $dividend ÷ $divisor = $quotient."
            return ExerciseQuestion(
                id = "math_div_${level.level}_${dividend}_${divisor}_$idx",
                subject = SubjectArea.MATEMATICAS,
                skillId = MathTopic.DIVISIONES.skillId,
                skillName = MathTopic.DIVISIONES.label,
                level = level,
                prompt = "¿Cuánto es $dividend ÷ $divisor?",
                options = buildNumericOptions(quotient, rng),
                correctAnswer = quotient.toString(),
                stepByStepExplanation = explanation,
                hint = "Imagina que repartes $dividend caramelos en $divisor bolsitas iguales. ¿Qué número × $divisor = $dividend?",
                isWrittenInput = false
            )
        } else {
            // Progressive exact + remainder question in Avanzado/Experto
            val divisor = rng.nextInt(5, 10)
            val quotient = rng.nextInt(6, 15)
            val remainder = rng.nextInt(1, divisor)
            val dividend = divisor * quotient + remainder
            val correctText = "$quotient (sobran $remainder)"
            val distractors = listOf(
                "${quotient + 1} (sobran $remainder)",
                "$quotient (sobran ${(remainder % (divisor - 1)) + 1})",
                "${(quotient - 1).coerceAtLeast(1)} (sobran ${remainder + 1})"
            ).distinct().filter { it != correctText }.take(3)
            val options = (listOf(correctText) + distractors).shuffled(rng)
            val explanation = "Buscamos cuántas veces cabe $divisor dentro de $dividend sin pasarnos:\n" +
                "$divisor × $quotient = ${divisor * quotient}.\n" +
                "Restamos: $dividend - ${divisor * quotient} = $remainder.\n" +
                "Entonces el cociente es $quotient y el resto es $remainder."
            return ExerciseQuestion(
                id = "math_divrem_${level.level}_${dividend}_${divisor}_$idx",
                subject = SubjectArea.MATEMATICAS,
                skillId = MathTopic.DIVISIONES.skillId,
                skillName = MathTopic.DIVISIONES.label,
                level = level,
                prompt = "Si repartes $dividend figuritas en $divisor sobres iguales, ¿cuántas van en cada sobre y cuántas sobran?",
                options = options,
                correctAnswer = correctText,
                stepByStepExplanation = explanation,
                hint = "Multiplica $divisor por un número cercano para acercarte a $dividend sin pasarte.",
                isWrittenInput = false
            )
        }
    }

    private fun generateTabla(
        level: DifficultyLevel,
        rng: Random,
        idx: Int,
        specificTable: Int?
    ): ExerciseQuestion {
        val table = specificTable?.coerceIn(1, 12) ?: when (level) {
            DifficultyLevel.FACIL -> rng.nextInt(1, 6)
            DifficultyLevel.INTERMEDIO -> rng.nextInt(4, 10)
            DifficultyLevel.AVANZADO -> rng.nextInt(6, 13)
            DifficultyLevel.EXPERTO -> rng.nextInt(7, 13)
        }
        val factor = rng.nextInt(1, 13)
        val ans = table * factor
        val explanation = "En la tabla del $table: $table × $factor es sumar $table un total de $factor veces.\n" +
            "Por ejemplo, si sabes $table × ${(factor - 1).coerceAtLeast(1)} = ${table * (factor - 1).coerceAtLeast(1)}, al sumar $table obtienes $ans."
        return ExerciseQuestion(
            id = "math_tabla_${table}_${factor}_$idx",
            subject = SubjectArea.MATEMATICAS,
            skillId = MathTopic.TABLAS.skillId,
            skillName = "Tabla del $table",
            level = level,
            prompt = "¿Cuánto es $table × $factor?",
            options = buildNumericOptions(ans, rng),
            correctAnswer = ans.toString(),
            stepByStepExplanation = explanation,
            hint = "Recuerda que $table × 10 = ${table * 10} y $table × 5 = ${table * 5}. ¡Úsalo como punto de apoyo!",
            isWrittenInput = idx % 4 == 3
        )
    }

    private fun generateCalculoMental(level: DifficultyLevel, rng: Random, idx: Int): ExerciseQuestion {
        val variant = idx % 3
        return when (variant) {
            0 -> {
                val base = when (level) {
                    DifficultyLevel.FACIL -> rng.nextInt(2, 9) * 10
                    DifficultyLevel.INTERMEDIO -> rng.nextInt(11, 45) * 10
                    DifficultyLevel.AVANZADO -> rng.nextInt(12, 85) * 10
                    DifficultyLevel.EXPERTO -> rng.nextInt(25, 150) * 10
                }
                val add = when (level) {
                    DifficultyLevel.FACIL -> rng.nextInt(1, 9) * 10
                    DifficultyLevel.INTERMEDIO -> 99
                    DifficultyLevel.AVANZADO -> 198
                    DifficultyLevel.EXPERTO -> 299
                }
                val ans = base + add
                val trick = if (add % 10 == 9 || add % 10 == 8) {
                    val round = add + (10 - add % 10)
                    val diff = round - add
                    "Truco mental: suma primero $round ($base + $round = ${base + round}) y luego resta $diff → $ans."
                } else {
                    "Suma las decenas directamente: ${base / 10} + ${add / 10} = ${(base + add) / 10} decenas → $ans."
                }
                ExerciseQuestion(
                    id = "math_mental_${level.level}_${base}_${add}_$idx",
                    subject = SubjectArea.MATEMATICAS,
                    skillId = MathTopic.CALCULO_MENTAL.skillId,
                    skillName = MathTopic.CALCULO_MENTAL.label,
                    level = level,
                    prompt = "Calcula mentalmente: $base + $add",
                    options = buildNumericOptions(ans, rng),
                    correctAnswer = ans.toString(),
                    stepByStepExplanation = trick,
                    hint = "Redondea el segundo número a la centena o decena más cercana y ajusta al final.",
                    isWrittenInput = false
                )
            }
            1 -> {
                val halfBase = when (level) {
                    DifficultyLevel.FACIL -> rng.nextInt(6, 25) * 2
                    DifficultyLevel.INTERMEDIO -> rng.nextInt(25, 90) * 2
                    DifficultyLevel.AVANZADO -> rng.nextInt(90, 240) * 2
                    DifficultyLevel.EXPERTO -> rng.nextInt(180, 480) * 2
                }
                val ans = halfBase / 2
                ExerciseQuestion(
                    id = "math_mitad_${level.level}_${halfBase}_$idx",
                    subject = SubjectArea.MATEMATICAS,
                    skillId = MathTopic.CALCULO_MENTAL.skillId,
                    skillName = MathTopic.CALCULO_MENTAL.label,
                    level = level,
                    prompt = "¿Cuál es la mitad de $halfBase?",
                    options = buildNumericOptions(ans, rng),
                    correctAnswer = ans.toString(),
                    stepByStepExplanation = "La mitad de $halfBase se obtiene dividiendo entre 2. Puedes partirlo en partes cómodas: ${(halfBase / 10) * 10} ÷ 2 = ${(halfBase / 10) * 5} y ${halfBase % 10} ÷ 2 = ${(halfBase % 10) / 2}. Total: $ans.",
                    hint = "Separa las centenas, decenas y unidades y saca la mitad de cada parte.",
                    isWrittenInput = false
                )
            }
            else -> {
                val factor = when (level) {
                    DifficultyLevel.FACIL -> rng.nextInt(12, 35)
                    DifficultyLevel.INTERMEDIO -> rng.nextInt(15, 65)
                    DifficultyLevel.AVANZADO -> rng.nextInt(22, 95)
                    DifficultyLevel.EXPERTO -> rng.nextInt(35, 140)
                }
                val ans = factor * 2
                ExerciseQuestion(
                    id = "math_doble_${level.level}_${factor}_$idx",
                    subject = SubjectArea.MATEMATICAS,
                    skillId = MathTopic.CALCULO_MENTAL.skillId,
                    skillName = MathTopic.CALCULO_MENTAL.label,
                    level = level,
                    prompt = "¿Cuál es el doble de $factor?",
                    options = buildNumericOptions(ans, rng),
                    correctAnswer = ans.toString(),
                    stepByStepExplanation = "El doble de $factor es $factor + $factor (o $factor × 2) = $ans.",
                    hint = "Multiplica las decenas por 2 y suma el doble de las unidades.",
                    isWrittenInput = false
                )
            }
        }
    }

    private fun generateProblema(level: DifficultyLevel, rng: Random, idx: Int): ExerciseQuestion {
        val scenarios = listOf(
            "libros", "lápices", "semillas", "manzanas", "figuritas", "caramelos"
        )
        val item = scenarios[idx % scenarios.size]
        return when (level) {
            DifficultyLevel.FACIL -> {
                val a = rng.nextInt(12, 38)
                val b = rng.nextInt(8, 25)
                val ans = a + b
                ExerciseQuestion(
                    id = "math_prob_1_${a}_${b}_$idx",
                    subject = SubjectArea.MATEMATICAS,
                    skillId = MathTopic.PROBLEMAS.skillId,
                    skillName = MathTopic.PROBLEMAS.label,
                    level = level,
                    prompt = "Valentina tenía $a $item en su caja y su amiga Lucía le regaló $b más. ¿Cuántos $item tiene ahora?",
                    options = buildNumericOptions(ans, rng),
                    correctAnswer = ans.toString(),
                    stepByStepExplanation = "Como le regalaron más $item, debemos sumar:\n$a + $b = $ans $item.",
                    hint = "Fíjate si la cantidad aumenta o disminuye. Aquí se juntan ambas cantidades."
                )
            }
            DifficultyLevel.INTERMEDIO -> {
                val boxes = rng.nextInt(4, 9)
                val perBox = rng.nextInt(6, 13)
                val ans = boxes * perBox
                ExerciseQuestion(
                    id = "math_prob_2_${boxes}_${perBox}_$idx",
                    subject = SubjectArea.MATEMATICAS,
                    skillId = MathTopic.PROBLEMAS.skillId,
                    skillName = MathTopic.PROBLEMAS.label,
                    level = level,
                    prompt = "En la feria escolar prepararon $boxes cajas con $perBox $item cada una. ¿Cuántos $item hay en total?",
                    options = buildNumericOptions(ans, rng),
                    correctAnswer = ans.toString(),
                    stepByStepExplanation = "Cada caja tiene la misma cantidad ($perBox), así que multiplicamos:\n$boxes × $perBox = $ans $item.",
                    hint = "Cuando varios grupos tienen exactamente la misma cantidad, puedes multiplicar."
                )
            }
            DifficultyLevel.AVANZADO -> {
                val priceA = rng.nextInt(120, 260)
                val countA = rng.nextInt(2, 5)
                val paid = (priceA * countA) + rng.nextInt(40, 180)
                val ans = paid - (priceA * countA)
                ExerciseQuestion(
                    id = "math_prob_3_${priceA}_${countA}_$idx",
                    subject = SubjectArea.MATEMATICAS,
                    skillId = MathTopic.PROBLEMAS.skillId,
                    skillName = MathTopic.PROBLEMAS.label,
                    level = level,
                    prompt = "Sofía compró $countA cuadernos de $$priceA cada uno y pagó con $$paid. ¿Cuánto dinero le devolvieron de vuelto?",
                    options = buildNumericOptions(ans, rng),
                    correctAnswer = ans.toString(),
                    stepByStepExplanation = "Paso 1: Calculamos el gasto total: $countA × $priceA = ${countA * priceA}.\n" +
                        "Paso 2: Restamos al billete con que pagó: $paid - ${countA * priceA} = $$ans.",
                    hint = "Primero calcula cuánto cuestan los $countA cuadernos juntos, y luego réstalo de $$paid."
                )
            }
            DifficultyLevel.EXPERTO -> {
                val total = rng.nextInt(6, 12) * rng.nextInt(8, 15)
                val groups = listOf(4, 6, 8, 9, 12).firstOrNull { total % it == 0 } ?: 2
                val perGroup = total / groups
                val extra = rng.nextInt(3, 9)
                val ans = perGroup + extra
                ExerciseQuestion(
                    id = "math_prob_4_${total}_${groups}_$idx",
                    subject = SubjectArea.MATEMATICAS,
                    skillId = MathTopic.PROBLEMAS.skillId,
                    skillName = MathTopic.PROBLEMAS.label,
                    level = level,
                    prompt = "Diego repartió $total $item en partes iguales entre $groups estantes. Luego colocó $extra $item más en el primer estante. ¿Cuántos $item quedaron en ese primer estante?",
                    options = buildNumericOptions(ans, rng),
                    correctAnswer = ans.toString(),
                    stepByStepExplanation = "Paso 1: Repartimos $total ÷ $groups = $perGroup $item por estante.\n" +
                        "Paso 2: Sumamos los $extra agregados al primero: $perGroup + $extra = $ans $item.",
                    hint = "Primero reparte en partes iguales con una división y después suma los $extra que agregó."
                )
            }
        }
    }

    private fun buildNumericOptions(answer: Int, rng: Random): List<String> {
        val candidates = mutableSetOf(answer)
        val offsets = listOf(-10, -2, -1, 1, 2, 3, 5, 10, 12, -5)
        for (offset in offsets.shuffled(rng)) {
            if (candidates.size >= 4) break
            val candidate = answer + offset
            if (candidate >= 0 && candidate != answer) {
                candidates.add(candidate)
            }
        }
        var fallback = 1
        while (candidates.size < 4) {
            if (abs(answer + fallback) != answer) candidates.add(answer + fallback)
            fallback++
        }
        return candidates.map { it.toString() }.shuffled(rng)
    }
}

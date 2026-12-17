package com.example.data.bank

import com.example.data.model.DifficultyLevel
import com.example.data.model.ExerciseQuestion
import com.example.data.model.SubjectArea

data class ReadingTextItem(
    val id: String,
    val title: String,
    val stage: String, // "Vocales y Letras", "Sílabas", "Palabras y Oraciones", "Textos Cortos"
    val level: DifficultyLevel,
    val text: String,
    val questions: List<ExerciseQuestion>
)

data class VocabularyWord(
    val id: String,
    val word: String,
    val definition: String,
    val example: String,
    val level: DifficultyLevel
)

data class DictationItem(
    val id: String,
    val title: String,
    val sentence: String,
    val focusRule: String,
    val level: DifficultyLevel
)

data class OrderSentenceItem(
    val id: String,
    val skillId: String,
    val skillName: String,
    val level: DifficultyLevel,
    val shuffledWords: List<String>,
    val correctSentence: String,
    val hint: String
)

data class VowelLesson(
    val letter: String,
    val spokenName: String,
    val exampleWord: String,
    val spokenPhrase: String
)

data class PhonicsSyllable(
    val vowel: String,
    val displaySyllable: String,
    val spokenSyllable: String,
    val exampleWord: String,
    val splitWord: String,
    val pronunciationNote: String = ""
)

data class PhonicsConsonantFamily(
    val consonant: String,
    val spokenLetter: String,
    val syllables: List<PhonicsSyllable>
) {
    fun spokenCombo(syllable: PhonicsSyllable): String {
        val base = "La $spokenLetter con la ${syllable.vowel.lowercase()}, suena ${syllable.spokenSyllable}"
        return if (syllable.pronunciationNote.isNotBlank()) {
            "$base. ${syllable.pronunciationNote} Como en ${syllable.exampleWord}."
        } else {
            "$base, como en ${syllable.exampleWord}."
        }
    }
}

data class SyllableWordCard(
    val id: String,
    val syllables: List<String>,
    val word: String,
    val spokenSlow: String
)

data class PhonicsQuizQuestion(
    val id: String,
    val consonant: String,
    val spokenConsonant: String,
    val vowel: String,
    val prompt: String,
    val spokenPrompt: String,
    val options: List<String>,
    val correctAnswer: String,
    val explanation: String
)

object LanguageBank {

    val alphabetVowels = listOf("A", "E", "I", "O", "U")
    val alphabetConsonants = listOf(
        "B", "C", "D", "F", "G", "H", "J", "K", "L", "M",
        "N", "Ñ", "P", "Q", "R", "S", "T", "V", "W", "X", "Y", "Z"
    )

    val vowelLessons: List<VowelLesson> = listOf(
        VowelLesson("A", "a", "árbol", "Vocal a, como en árbol"),
        VowelLesson("E", "e", "estrella", "Vocal e, como en estrella"),
        VowelLesson("I", "i", "isla", "Vocal i, como en isla"),
        VowelLesson("O", "o", "oso", "Vocal o, como en oso"),
        VowelLesson("U", "u", "uva", "Vocal u, como en uva")
    )

    val phonicsFamilies: List<PhonicsConsonantFamily> = listOf(
        PhonicsConsonantFamily(
            consonant = "P",
            spokenLetter = "pe",
            syllables = listOf(
                PhonicsSyllable("A", "PA", "pa", "pato", "pa - to"),
                PhonicsSyllable("E", "PE", "pe", "pelota", "pe - lo - ta"),
                PhonicsSyllable("I", "PI", "pi", "piña", "pi - ña"),
                PhonicsSyllable("O", "PO", "po", "pollo", "po - llo"),
                PhonicsSyllable("U", "PU", "pu", "puerta", "puer - ta")
            )
        ),
        PhonicsConsonantFamily(
            consonant = "M",
            spokenLetter = "eme",
            syllables = listOf(
                PhonicsSyllable("A", "MA", "ma", "mamá", "ma - má"),
                PhonicsSyllable("E", "ME", "me", "mesa", "me - sa"),
                PhonicsSyllable("I", "MI", "mi", "miel", "miel"),
                PhonicsSyllable("O", "MO", "mo", "mono", "mo - no"),
                PhonicsSyllable("U", "MU", "mu", "música", "mú - si - ca")
            )
        ),
        PhonicsConsonantFamily(
            consonant = "S",
            spokenLetter = "ese",
            syllables = listOf(
                PhonicsSyllable("A", "SA", "sa", "sapo", "sa - po"),
                PhonicsSyllable("E", "SE", "se", "semilla", "se - mi - lla"),
                PhonicsSyllable("I", "SI", "si", "silla", "si - lla"),
                PhonicsSyllable("O", "SO", "so", "sol", "sol"),
                PhonicsSyllable("U", "SU", "su", "suma", "su - ma")
            )
        ),
        PhonicsConsonantFamily(
            consonant = "L",
            spokenLetter = "ele",
            syllables = listOf(
                PhonicsSyllable("A", "LA", "la", "lápiz", "lá - piz"),
                PhonicsSyllable("E", "LE", "le", "león", "le - ón"),
                PhonicsSyllable("I", "LI", "li", "libro", "li - bro"),
                PhonicsSyllable("O", "LO", "lo", "lobo", "lo - bo"),
                PhonicsSyllable("U", "LU", "lu", "luna", "lu - na")
            )
        ),
        PhonicsConsonantFamily(
            consonant = "T",
            spokenLetter = "te",
            syllables = listOf(
                PhonicsSyllable("A", "TA", "ta", "taza", "ta - za"),
                PhonicsSyllable("E", "TE", "te", "tela", "te - la"),
                PhonicsSyllable("I", "TI", "ti", "tigre", "ti - gre"),
                PhonicsSyllable("O", "TO", "to", "tomate", "to - ma - te"),
                PhonicsSyllable("U", "TU", "tu", "tulipán", "tu - li - pán")
            )
        ),
        PhonicsConsonantFamily(
            consonant = "D",
            spokenLetter = "de",
            syllables = listOf(
                PhonicsSyllable("A", "DA", "da", "dado", "da - do"),
                PhonicsSyllable("E", "DE", "de", "dedo", "de - do"),
                PhonicsSyllable("I", "DI", "di", "diente", "dien - te"),
                PhonicsSyllable("O", "DO", "do", "dona", "do - na"),
                PhonicsSyllable("U", "DU", "du", "dulce", "dul - ce")
            )
        ),
        PhonicsConsonantFamily(
            consonant = "N",
            spokenLetter = "ene",
            syllables = listOf(
                PhonicsSyllable("A", "NA", "na", "naranja", "na - ran - ja"),
                PhonicsSyllable("E", "NE", "ne", "nene", "ne - ne"),
                PhonicsSyllable("I", "NI", "ni", "nido", "ni - do"),
                PhonicsSyllable("O", "NO", "no", "noche", "no - che"),
                PhonicsSyllable("U", "NU", "nu", "nube", "nu - be")
            )
        ),
        PhonicsConsonantFamily(
            consonant = "F",
            spokenLetter = "efe",
            syllables = listOf(
                PhonicsSyllable("A", "FA", "fa", "faro", "fa - ro"),
                PhonicsSyllable("E", "FE", "fe", "feria", "fe - ria"),
                PhonicsSyllable("I", "FI", "fi", "fiesta", "fies - ta"),
                PhonicsSyllable("O", "FO", "fo", "foca", "fo - ca"),
                PhonicsSyllable("U", "FU", "fu", "fuego", "fue - go")
            )
        ),
        PhonicsConsonantFamily(
            consonant = "B",
            spokenLetter = "be",
            syllables = listOf(
                PhonicsSyllable("A", "BA", "ba", "barco", "bar - co"),
                PhonicsSyllable("E", "BE", "be", "bebé", "be - bé"),
                PhonicsSyllable("I", "BI", "bi", "bicicleta", "bi - ci - cle - ta"),
                PhonicsSyllable("O", "BO", "bo", "bota", "bo - ta"),
                PhonicsSyllable("U", "BU", "bu", "búho", "bú - ho")
            )
        ),
        PhonicsConsonantFamily(
            consonant = "C",
            spokenLetter = "ce",
            syllables = listOf(
                PhonicsSyllable("A", "CA", "ca", "casa", "ca - sa"),
                PhonicsSyllable("E", "CE", "ce", "cepillo", "ce - pi - llo", "Suena suave antes de la e."),
                PhonicsSyllable("I", "CI", "ci", "cisne", "cis - ne", "Suena suave antes de la i."),
                PhonicsSyllable("O", "CO", "co", "conejo", "co - ne - jo"),
                PhonicsSyllable("U", "CU", "cu", "cuna", "cu - na")
            )
        ),
        PhonicsConsonantFamily(
            consonant = "R",
            spokenLetter = "erre",
            syllables = listOf(
                PhonicsSyllable("A", "RA", "ra", "rana", "ra - na"),
                PhonicsSyllable("E", "RE", "re", "reloj", "re - loj"),
                PhonicsSyllable("I", "RI", "ri", "río", "rí - o"),
                PhonicsSyllable("O", "RO", "ro", "rosa", "ro - sa"),
                PhonicsSyllable("U", "RU", "ru", "rueda", "rue - da")
            )
        ),
        PhonicsConsonantFamily(
            consonant = "V",
            spokenLetter = "uve",
            syllables = listOf(
                PhonicsSyllable("A", "VA", "va", "vaca", "va - ca"),
                PhonicsSyllable("E", "VE", "ve", "vela", "ve - la"),
                PhonicsSyllable("I", "VI", "vi", "violín", "vio - lín"),
                PhonicsSyllable("O", "VO", "vo", "volcán", "vol - cán"),
                PhonicsSyllable("U", "VU", "vu", "vuelo", "vue - lo")
            )
        ),
        PhonicsConsonantFamily(
            consonant = "J",
            spokenLetter = "jota",
            syllables = listOf(
                PhonicsSyllable("A", "JA", "ja", "jardín", "jar - dín"),
                PhonicsSyllable("E", "JE", "je", "jefe", "je - fe"),
                PhonicsSyllable("I", "JI", "ji", "jirafa", "ji - ra - fa"),
                PhonicsSyllable("O", "JO", "jo", "joya", "jo - ya"),
                PhonicsSyllable("U", "JU", "ju", "juguete", "ju - gue - te")
            )
        ),
        PhonicsConsonantFamily(
            consonant = "G",
            spokenLetter = "ge",
            syllables = listOf(
                PhonicsSyllable("A", "GA", "ga", "gato", "ga - to"),
                PhonicsSyllable("E", "GE", "ge", "genio", "ge - nio", "Suena fuerte antes de la e."),
                PhonicsSyllable("I", "GI", "gi", "girasol", "gi - ra - sol", "Suena fuerte antes de la i."),
                PhonicsSyllable("O", "GO", "go", "gorra", "go - rra"),
                PhonicsSyllable("U", "GU", "gu", "gusano", "gu - sa - no")
            )
        ),
        PhonicsConsonantFamily(
            consonant = "Ñ",
            spokenLetter = "eñe",
            syllables = listOf(
                PhonicsSyllable("A", "ÑA", "ña", "piña", "pi - ña"),
                PhonicsSyllable("E", "ÑE", "ñe", "muñeca", "mu - ñe - ca"),
                PhonicsSyllable("I", "ÑI", "ñi", "meñique", "me - ñi - que"),
                PhonicsSyllable("O", "ÑO", "ño", "moño", "mo - ño"),
                PhonicsSyllable("U", "ÑU", "ñu", "ñandú", "ñan - dú")
            )
        ),
        PhonicsConsonantFamily(
            consonant = "CH",
            spokenLetter = "che",
            syllables = listOf(
                PhonicsSyllable("A", "CHA", "cha", "chaleco", "cha - le - co"),
                PhonicsSyllable("E", "CHE", "che", "leche", "le - che"),
                PhonicsSyllable("I", "CHI", "chi", "chivo", "chi - vo"),
                PhonicsSyllable("O", "CHO", "cho", "chocolate", "cho - co - la - te"),
                PhonicsSyllable("U", "CHU", "chu", "churro", "chu - rro")
            )
        )
    )

    val syllableWordCards: List<SyllableWordCard> = listOf(
        SyllableWordCard("sw_mama", listOf("MA", "MÁ"), "MAMÁ", "ma... má... mamá"),
        SyllableWordCard("sw_papa", listOf("PA", "PÁ"), "PAPÁ", "pa... pá... papá"),
        SyllableWordCard("sw_pato", listOf("PA", "TO"), "PATO", "pa... to... pato"),
        SyllableWordCard("sw_sapo", listOf("SA", "PO"), "SAPO", "sa... po... sapo"),
        SyllableWordCard("sw_luna", listOf("LU", "NA"), "LUNA", "lu... na... luna"),
        SyllableWordCard("sw_mesa", listOf("ME", "SA"), "MESA", "me... sa... mesa"),
        SyllableWordCard("sw_dado", listOf("DA", "DO"), "DADO", "da... do... dado"),
        SyllableWordCard("sw_sopa", listOf("SO", "PA"), "SOPA", "so... pa... sopa"),
        SyllableWordCard("sw_casa", listOf("CA", "SA"), "CASA", "ca... sa... casa"),
        SyllableWordCard("sw_tomate", listOf("TO", "MA", "TE"), "TOMATE", "to... ma... te... tomate"),
        SyllableWordCard("sw_pelota", listOf("PE", "LO", "TA"), "PELOTA", "pe... lo... ta... pelota"),
        SyllableWordCard("sw_mariposa", listOf("MA", "RI", "PO", "SA"), "MARIPOSA", "ma... ri... po... sa... mariposa")
    )

    val phonicsQuizQuestions: List<PhonicsQuizQuestion> = listOf(
        PhonicsQuizQuestion(
            id = "ph_q1",
            consonant = "P",
            spokenConsonant = "pe",
            vowel = "A",
            prompt = "¿Cómo suena la P con la A?",
            spokenPrompt = "Escucha: ¿cómo suena la pe con la a?",
            options = listOf("PA", "PE", "PI", "PO"),
            correctAnswer = "PA",
            explanation = "La P con la A suena PA, como en pato o papá."
        ),
        PhonicsQuizQuestion(
            id = "ph_q2",
            consonant = "M",
            spokenConsonant = "eme",
            vowel = "E",
            prompt = "¿Cómo suena la M con la E?",
            spokenPrompt = "Escucha: ¿cómo suena la eme con la e?",
            options = listOf("MA", "ME", "MI", "MO"),
            correctAnswer = "ME",
            explanation = "La M con la E suena ME, como en mesa."
        ),
        PhonicsQuizQuestion(
            id = "ph_q3",
            consonant = "S",
            spokenConsonant = "ese",
            vowel = "O",
            prompt = "¿Cómo suena la S con la O?",
            spokenPrompt = "Escucha: ¿cómo suena la ese con la o?",
            options = listOf("SA", "SE", "SO", "SU"),
            correctAnswer = "SO",
            explanation = "La S con la O suena SO, como en sol o sopa."
        ),
        PhonicsQuizQuestion(
            id = "ph_q4",
            consonant = "L",
            spokenConsonant = "ele",
            vowel = "U",
            prompt = "¿Cómo suena la L con la U?",
            spokenPrompt = "Escucha: ¿cómo suena la ele con la u?",
            options = listOf("LA", "LI", "LO", "LU"),
            correctAnswer = "LU",
            explanation = "La L con la U suena LU, como en luna."
        ),
        PhonicsQuizQuestion(
            id = "ph_q5",
            consonant = "T",
            spokenConsonant = "te",
            vowel = "I",
            prompt = "¿Cómo suena la T con la I?",
            spokenPrompt = "Escucha: ¿cómo suena la te con la i?",
            options = listOf("TA", "TE", "TI", "TO"),
            correctAnswer = "TI",
            explanation = "La T con la I suena TI, como en tigre."
        ),
        PhonicsQuizQuestion(
            id = "ph_q6",
            consonant = "D",
            spokenConsonant = "de",
            vowel = "A",
            prompt = "¿Cómo suena la D con la A?",
            spokenPrompt = "Escucha: ¿cómo suena la de con la a?",
            options = listOf("DA", "DE", "DI", "DO"),
            correctAnswer = "DA",
            explanation = "La D con la A suena DA, como en dado."
        ),
        PhonicsQuizQuestion(
            id = "ph_q7",
            consonant = "N",
            spokenConsonant = "ene",
            vowel = "I",
            prompt = "¿Cómo suena la N con la I?",
            spokenPrompt = "Escucha: ¿cómo suena la ene con la i?",
            options = listOf("NA", "NE", "NI", "NO"),
            correctAnswer = "NI",
            explanation = "La N con la I suena NI, como en nido."
        ),
        PhonicsQuizQuestion(
            id = "ph_q8",
            consonant = "P",
            spokenConsonant = "pe",
            vowel = "O",
            prompt = "¿Cómo suena la P con la O?",
            spokenPrompt = "Escucha: ¿cómo suena la pe con la o?",
            options = listOf("PA", "PE", "PO", "PU"),
            correctAnswer = "PO",
            explanation = "La P con la O suena PO, como en pollo."
        )
    )

    val syllableExercises: List<ExerciseQuestion> = listOf(
        ExerciseQuestion(
            id = "lec_sil_1",
            subject = SubjectArea.LECTURA,
            skillId = "lec_silabas",
            skillName = "Sílabas y palabras",
            level = DifficultyLevel.FACIL,
            prompt = "¿Cuántas sílabas tiene la palabra «ma-ri-po-sa»?",
            options = listOf("4 sílabas", "2 sílabas", "3 sílabas", "5 sílabas"),
            correctAnswer = "4 sílabas",
            stepByStepExplanation = "Al pronunciarla despacio contamos cuatro golpes de voz: ma - ri - po - sa.",
            hint = "Aplaude una vez por cada golpe de voz al decir «mariposa»."
        ),
        ExerciseQuestion(
            id = "lec_sil_2",
            subject = SubjectArea.LECTURA,
            skillId = "lec_silabas",
            skillName = "Sílabas y palabras",
            level = DifficultyLevel.FACIL,
            prompt = "Si ordenas las sílabas «la - es - tre - lla» (sin repetir), ¿qué palabra de 3 sílabas formas con «es - tre - lla»?",
            options = listOf("estrella", "escalera", "escuela", "espejo"),
            correctAnswer = "estrella",
            stepByStepExplanation = "Al unir es + tre + lla formamos «estrella».",
            hint = "Brilla en el cielo durante la noche."
        ),
        ExerciseQuestion(
            id = "lec_sil_3",
            subject = SubjectArea.LECTURA,
            skillId = "lec_silabas",
            skillName = "Sílabas y palabras",
            level = DifficultyLevel.INTERMEDIO,
            prompt = "¿Cuál de estas palabras es esdrújula (lleva la fuerza en la antepenúltima sílaba)?",
            options = listOf("brújula", "camino", "papel", "jardín"),
            correctAnswer = "brújula",
            stepByStepExplanation = "Brú-ju-la tiene la fuerza en «brú», la antepenúltima sílaba, y siempre lleva tilde.",
            hint = "Las palabras esdrújulas siempre llevan tilde en la tercera sílaba contando desde el final."
        ),
        ExerciseQuestion(
            id = "lec_sil_4",
            subject = SubjectArea.LECTURA,
            skillId = "lec_silabas",
            skillName = "Sílabas y palabras",
            level = DifficultyLevel.INTERMEDIO,
            prompt = "¿Qué palabra se forma al unir las sílabas «bi - blio - te - ca»?",
            options = listOf("biblioteca", "bicicleta", "botánica", "brújula"),
            correctAnswer = "biblioteca",
            stepByStepExplanation = "Uniendo bi + blio + te + ca obtenemos «biblioteca», el lugar donde guardamos y leemos libros.",
            hint = "Es un lugar tranquilo lleno de libros."
        )
    )

    val readingTexts: List<ReadingTextItem> = listOf(
        ReadingTextItem(
            id = "read_t1",
            title = "Las abejas y las flores",
            stage = "Textos Cortos",
            level = DifficultyLevel.FACIL,
            text = "Las abejas vuelan de flor en flor buscando néctar dulce para fabricar miel. Mientras se posan sobre los pétalos, llevan en sus patitas un polvo amarillo llamado polen. Al llevar ese polen a otra flor, ayudan a que nazcan nuevas frutas y semillas.",
            questions = listOf(
                ExerciseQuestion(
                    id = "read_t1_q1",
                    subject = SubjectArea.LECTURA,
                    skillId = "lec_comprension",
                    skillName = "Comprensión lectora",
                    level = DifficultyLevel.FACIL,
                    prompt = "¿Qué buscan las abejas en las flores?",
                    options = listOf("Néctar dulce.", "Gotas de lluvia.", "Hojas secas.", "Piedritas brillantes."),
                    correctAnswer = "Néctar dulce.",
                    stepByStepExplanation = "El texto dice al comienzo que las abejas buscan néctar dulce para fabricar miel.",
                    hint = "Relee la primera oración del texto."
                ),
                ExerciseQuestion(
                    id = "read_t1_q2",
                    subject = SubjectArea.LECTURA,
                    skillId = "lec_comprension",
                    skillName = "Comprensión lectora",
                    level = DifficultyLevel.FACIL,
                    prompt = "¿Por qué son importantes las abejas para las plantas?",
                    options = listOf(
                        "Porque transportan polen y ayudan a que nazcan frutas y semillas.",
                        "Porque riegan la tierra con sus alas.",
                        "Porque espantan a todos los pájaros.",
                        "Porque pintan los pétalos de colores."
                    ),
                    correctAnswer = "Porque transportan polen y ayudan a que nazcan frutas y semillas.",
                    stepByStepExplanation = "Al mover el polen de una flor a otra realizan la polinización, necesaria para formar frutas y semillas.",
                    hint = "Fíjate qué ocurre con el polvo amarillo llamado polen."
                )
            )
        ),
        ReadingTextItem(
            id = "read_t2",
            title = "El diario de la expedición polar",
            stage = "Textos Cortos",
            level = DifficultyLevel.INTERMEDIO,
            text = "En la Antártida, el viento sopla con fuerza sobre enormes llanuras de hielo. Los científicos usan trajes térmicos especiales para conservar el calor del cuerpo mientras miden la temperatura del océano. Aunque el paisaje parece completamente blanco, bajo el agua viven peces, pingüinos y pequeñas criaturas llamadas krill que alimentan a las ballenas.",
            questions = listOf(
                ExerciseQuestion(
                    id = "read_t2_q1",
                    subject = SubjectArea.LECTURA,
                    skillId = "lec_comprension",
                    skillName = "Comprensión lectora",
                    level = DifficultyLevel.INTERMEDIO,
                    prompt = "¿Para qué usan los científicos trajes térmicos en la Antártida?",
                    options = listOf(
                        "Para conservar el calor del cuerpo.",
                        "Para nadar más rápido que los pingüinos.",
                        "Para reflejar la luz de las estrellas.",
                        "Para pesar el hielo del suelo."
                    ),
                    correctAnswer = "Para conservar el calor del cuerpo.",
                    stepByStepExplanation = "En la segunda oración explica que los trajes térmicos ayudan a mantener el calor corporal.",
                    hint = "Busca la frase que menciona los trajes especiales."
                ),
                ExerciseQuestion(
                    id = "read_t2_q2",
                    subject = SubjectArea.LECTURA,
                    skillId = "lec_comprension",
                    skillName = "Comprensión lectora",
                    level = DifficultyLevel.INTERMEDIO,
                    prompt = "¿Qué podemos deducir del texto sobre la vida en la Antártida?",
                    options = listOf(
                        "Que aunque arriba parezca vacía por el hielo, debajo del agua hay mucha vida.",
                        "Que ningún animal puede vivir cerca del Polo Sur.",
                        "Que las ballenas solo comen hielo.",
                        "Que en la Antártida siempre hace calor."
                    ),
                    correctAnswer = "Que aunque arriba parezca vacía por el hielo, debajo del agua hay mucha vida.",
                    stepByStepExplanation = "Esa es una inferencia basada en el contraste final: aunque el paisaje parece blanco, bajo el agua viven peces, pingüinos y krill.",
                    hint = "Observa la última oración: ¿qué hay debajo del agua?"
                )
            )
        ),
        ReadingTextItem(
            id = "read_t3",
            title = "El faro de la costa",
            stage = "Textos Cortos",
            level = DifficultyLevel.AVANZADO,
            text = "Antes de que existieran los mapas digitales en los barcos, los faros guiaban a los marineros durante la noche y la niebla. Cada faro tenía un ritmo propio de destellos de luz: algunos brillaban dos veces seguidas y otros hacían una pausa larga. Al contar esos destellos, la tripulación sabía exactamente frente a qué costa estaba navegando y evitaba acercarse demasiado a las rocas.",
            questions = listOf(
                ExerciseQuestion(
                    id = "read_t3_q1",
                    subject = SubjectArea.LECTURA,
                    skillId = "lec_comprension",
                    skillName = "Comprensión lectora",
                    level = DifficultyLevel.AVANZADO,
                    prompt = "¿Cómo sabían los marineros frente a qué costa se encontraban?",
                    options = listOf(
                        "Contando el ritmo propio de destellos de cada faro.",
                        "Llamando por teléfono a la ciudad.",
                        "Observando el color de las olas.",
                        "Midiendo la altura de las nubes."
                    ),
                    correctAnswer = "Contando el ritmo propio de destellos de cada faro.",
                    stepByStepExplanation = "Cada faro tenía un patrón único de destellos de luz, como una firma luminosa para orientarse.",
                    hint = "Lee cómo brillaban los faros en la segunda oración."
                ),
                ExerciseQuestion(
                    id = "read_t3_q2",
                    subject = SubjectArea.LECTURA,
                    skillId = "lec_comprension",
                    skillName = "Comprensión lectora",
                    level = DifficultyLevel.AVANZADO,
                    prompt = "¿Por qué era peligroso acercarse demasiado a la costa sin ver el faro?",
                    options = listOf(
                        "Porque el barco podía chocar contra las rocas ocultas en la oscuridad o niebla.",
                        "Porque el agua de la costa era demasiado dulce.",
                        "Porque los faros se apagaban al amanecer.",
                        "Porque las velas del barco se mojaban."
                    ),
                    correctAnswer = "Porque el barco podía chocar contra las rocas ocultas en la oscuridad o niebla.",
                    stepByStepExplanation = "El texto concluye que la luz del faro evitaba que los barcos se acercaran demasiado a las rocas.",
                    hint = "Revisa la última frase del párrafo."
                )
            )
        )
    )

    val vocabularyWords: List<VocabularyWord> = listOf(
        VocabularyWord(
            id = "voc_1",
            word = "Perseverancia",
            definition = "Seguir intentando con calma y esfuerzo aunque algo cueste al principio.",
            example = "Con perseverancia, Lucía aprendió a leer la hora en el reloj de su abuela.",
            level = DifficultyLevel.FACIL
        ),
        VocabularyWord(
            id = "voc_2",
            word = "Empatía",
            definition = "Capacidad de imaginar cómo se siente otra persona y acompañarla con respeto.",
            example = "Martina mostró empatía al pensar que su compañero estaría preocupado por su cuaderno.",
            level = DifficultyLevel.FACIL
        ),
        VocabularyWord(
            id = "voc_3",
            word = "Constelación",
            definition = "Grupo de estrellas que, vistas desde la Tierra, parecen formar una figura en el cielo.",
            example = "En verano se observa fácilmente la constelación de Escorpio.",
            level = DifficultyLevel.INTERMEDIO
        ),
        VocabularyWord(
            id = "voc_4",
            word = "Hipótesis",
            definition = "Idea o suposición inicial que un científico pone a prueba con un experimento.",
            example = "La hipótesis de Sara era que la planta con más luz crecería más fuerte.",
            level = DifficultyLevel.AVANZADO
        ),
        VocabularyWord(
            id = "voc_5",
            word = "Solidaridad",
            definition = "Ayuda generosa y colaboración desinteresada hacia quienes la necesitan.",
            example = "La jornada de limpieza en la playa fue un hermoso gesto de solidaridad.",
            level = DifficultyLevel.INTERMEDIO
        ),
        VocabularyWord(
            id = "voc_6",
            word = "Inferencia",
            definition = "Conclusión a la que llegamos juntando pistas de lo que leemos y lo que ya sabemos.",
            example = "Si el suelo está mojado al despertar, hacemos la inferencia de que llovió de noche.",
            level = DifficultyLevel.EXPERTO
        )
    )

    val spellingQuestions: List<ExerciseQuestion> = listOf(
        // B / V
        ExerciseQuestion(
            id = "ort_bv_1",
            subject = SubjectArea.ESCRITURA,
            skillId = "esc_ortografia_bv",
            skillName = "Ortografía B y V",
            level = DifficultyLevel.FACIL,
            prompt = "Elige la palabra escrita correctamente:",
            options = listOf("Caminaba", "Caminava", "Kaminava", "Caminava"),
            correctAnswer = "Caminaba",
            stepByStepExplanation = "Todas las terminaciones del pasado en -aba (caminaba, jugaba, cantaba) se escriben siempre con B.",
            hint = "Recuerda la regla: los verbos terminados en -aba van con B."
        ),
        ExerciseQuestion(
            id = "ort_bv_2",
            subject = SubjectArea.ESCRITURA,
            skillId = "esc_ortografia_bv",
            skillName = "Ortografía B y V",
            level = DifficultyLevel.INTERMEDIO,
            prompt = "Completa la oración: «El paisaje de la montaña era muy ___». ",
            options = listOf("bonito y verde", "vonito y berde", "bonito y berde", "vonito y verde"),
            correctAnswer = "bonito y verde",
            stepByStepExplanation = "«Bonito» se escribe con B y «verde» se escribe con V.",
            hint = "Piensa en palabras de la misma familia: verdor, verdura."
        ),
        ExerciseQuestion(
            id = "ort_bv_3",
            subject = SubjectArea.ESCRITURA,
            skillId = "esc_ortografia_bv",
            skillName = "Ortografía B y V",
            level = DifficultyLevel.AVANZADO,
            prompt = "¿Cuál opción está escrita correctamente?",
            options = listOf("amabilidad y envío", "amavilidad y embío", "amabilidad y embío", "amavilidad y envío"),
            correctAnswer = "amabilidad y envío",
            stepByStepExplanation = "Las palabras terminadas en -bilidad (como amabilidad) van con B; después de N (envío) siempre se escribe V.",
            hint = "Regla clave: después de M va B (cambio) y después de N va V (enviar)."
        ),
        // C / S / Z
        ExerciseQuestion(
            id = "ort_csz_1",
            subject = SubjectArea.ESCRITURA,
            skillId = "esc_ortografia_csz",
            skillName = "Ortografía C, S y Z",
            level = DifficultyLevel.FACIL,
            prompt = "¿Cuál es el plural correcto de «lápiz»?",
            options = listOf("lápices", "lápizes", "lápises", "lápizeses"),
            correctAnswer = "lápices",
            stepByStepExplanation = "Las palabras terminadas en Z cambian la Z por C al pasar al plural: lápiz → lápices, pez → peces.",
            hint = "En español nunca escribimos Z antes de E."
        ),
        ExerciseQuestion(
            id = "ort_csz_2",
            subject = SubjectArea.ESCRITURA,
            skillId = "esc_ortografia_csz",
            skillName = "Ortografía C, S y Z",
            level = DifficultyLevel.INTERMEDIO,
            prompt = "Elige la forma correcta de completar: «Su ___ nos dio mucha alegría».",
            options = listOf("decisión", "desición", "dezisión", "decizión"),
            correctAnswer = "decisión",
            stepByStepExplanation = "«Decisión» se escribe primero con C (de decidir) y termina en -sión.",
            hint = "Viene del verbo decidir."
        ),
        // G / J
        ExerciseQuestion(
            id = "ort_gj_1",
            subject = SubjectArea.ESCRITURA,
            skillId = "esc_ortografia_gj",
            skillName = "Ortografía G y J",
            level = DifficultyLevel.INTERMEDIO,
            prompt = "Elige la palabra escrita correctamente:",
            options = listOf("proteger", "protejer", "protheger", "proteguer"),
            correctAnswer = "proteger",
            stepByStepExplanation = "Los verbos terminados en -ger y -gir (proteger, elegir, dirigir) se escriben con G, excepto tejer y crujir.",
            hint = "Casi todos los verbos terminados en -ger van con G."
        ),
        ExerciseQuestion(
            id = "ort_gj_2",
            subject = SubjectArea.ESCRITURA,
            skillId = "esc_ortografia_gj",
            skillName = "Ortografía G y J",
            level = DifficultyLevel.AVANZADO,
            prompt = "¿Cómo se escribe el sonido suave de la G antes de E en «___ente» para una lámpara?",
            options = listOf("juguete", "jugete", "guguete", "jujuete"),
            correctAnswer = "juguete",
            stepByStepExplanation = "Para que la G suene suave antes de E o I necesita una U muda en medio: gue, gui (juguete, guitarra).",
            hint = "Sin la U sonaría fuerte como «gente»."
        ),
        // H
        ExerciseQuestion(
            id = "ort_h_1",
            subject = SubjectArea.ESCRITURA,
            skillId = "esc_ortografia_h",
            skillName = "Uso de la H",
            level = DifficultyLevel.FACIL,
            prompt = "¿Cuál grupo de palabras lleva H inicial correctamente?",
            options = listOf("huevo, huella y hielo", "uevo, uella y ielo", "huevo, uella y hielo", "uevo, huella y ielo"),
            correctAnswer = "huevo, huella y hielo",
            stepByStepExplanation = "Todas las palabras que empiezan con hue- o hie- llevan H al comienzo.",
            hint = "Recuerda: hue- y hie- siempre empiezan con H."
        ),
        // Tildes & signos
        ExerciseQuestion(
            id = "ort_tilde_1",
            subject = SubjectArea.ESCRITURA,
            skillId = "esc_tildes_signos",
            skillName = "Tildes y signos",
            level = DifficultyLevel.INTERMEDIO,
            prompt = "¿Cuál pregunta está escrita correctamente en español?",
            options = listOf(
                "¿Dónde guardaste el árbol de papel?",
                "Donde guardaste el arbol de papel?",
                "¿Donde guardaste el árbol de papel.",
                "¿Dónde guardaste el arbol de papel?"
            ),
            correctAnswer = "¿Dónde guardaste el árbol de papel?",
            stepByStepExplanation = "En español usamos signo de apertura (¿) y cierre (?), «Dónde» lleva tilde por ser pregunta y «árbol» es grave terminada en L.",
            hint = "Revisa que tenga signos al inicio y al final, y las tildes en «Dónde» y «árbol»."
        )
    )

    val orderSentences: List<OrderSentenceItem> = listOf(
        OrderSentenceItem(
            id = "ord_1",
            skillId = "esc_ordenar_oraciones",
            skillName = "Ordenar oraciones",
            level = DifficultyLevel.FACIL,
            shuffledWords = listOf("bajo", "Martina", "un", "cuaderno", "encontró", "el", "banco."),
            correctSentence = "Martina encontró un cuaderno bajo el banco.",
            hint = "Empieza por el nombre con mayúscula y termina con la palabra que tiene punto."
        ),
        OrderSentenceItem(
            id = "ord_2",
            skillId = "esc_ordenar_oraciones",
            skillName = "Ordenar oraciones",
            level = DifficultyLevel.INTERMEDIO,
            shuffledWords = listOf("las", "estrellas", "brillan", "en", "cielo", "el", "despejado."),
            correctSentence = "Las estrellas brillan en el cielo despejado.",
            hint = "Recuerda que la primera palabra lleva mayúscula inicial («Las»)."
        ),
        OrderSentenceItem(
            id = "ord_3",
            skillId = "esc_ordenar_oraciones",
            skillName = "Ordenar oraciones",
            level = DifficultyLevel.AVANZADO,
            shuffledWords = listOf("trabajo", "El", "en", "equipo", "mejores", "logra", "resultados."),
            correctSentence = "El trabajo en equipo logra mejores resultados.",
            hint = "¿Qué es lo que logra mejores resultados?"
        )
    )

    val dictations: List<DictationItem> = listOf(
        DictationItem(
            id = "dic_1",
            title = "Mañana en el jardín",
            sentence = "Hoy brilló el sol en el jardín y la semilla verde creció.",
            focusRule = "Uso de H (hoy), B (brilló), V (verde) y tildes (brilló, jardín, creció).",
            level = DifficultyLevel.FACIL
        ),
        DictationItem(
            id = "dic_2",
            title = "Noche de estrellas",
            sentence = "¿Viste cómo brillaba la brújula junto al mapa de estrellas?",
            focusRule = "Signos ¿?, terminación -aba con B y esdrújula brújula.",
            level = DifficultyLevel.INTERMEDIO
        ),
        DictationItem(
            id = "dic_3",
            title = "Cuidando la playa",
            sentence = "Todas las personas podemos proteger los océanos con pequeños gestos.",
            focusRule = "Verbo proteger con G y tilde en océanos.",
            level = DifficultyLevel.AVANZADO
        )
    )
}

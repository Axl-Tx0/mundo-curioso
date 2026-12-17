package com.example.data.bank

import com.example.data.model.DifficultyLevel
import com.example.data.model.DiscoverModule
import com.example.data.model.ExerciseQuestion
import com.example.data.model.SubjectArea

data class MemoryPair(
    val pairId: String,
    val labelA: String,
    val labelB: String
)

data class WordBuilderChallenge(
    val id: String,
    val targetWord: String,
    val hint: String,
    val level: DifficultyLevel
)

data class SequenceChallenge(
    val id: String,
    val sequence: List<Int>,
    val answer: Int,
    val options: List<String>,
    val explanation: String,
    val level: DifficultyLevel
)

data class RiddleChallenge(
    val id: String,
    val riddle: String,
    val options: List<String>,
    val answer: String,
    val explanation: String
)

data class LogicPuzzleChallenge(
    val id: String,
    val title: String,
    val prompt: String,
    val options: List<String>,
    val answer: String,
    val explanation: String,
    val level: DifficultyLevel
)

object DiscoverAndGamesBank {

    val discoverModules: List<DiscoverModule> = listOf(
        DiscoverModule(
            id = "disc_cuerpo",
            title = "Cuerpo humano y hábitos saludables",
            category = "Biología",
            summary = "Nuestro cuerpo es una máquina maravillosa que necesita agua, descanso, movimiento y alimentos variados para funcionar con energía.",
            sections = listOf(
                "El corazón y los pulmones" to "El corazón late unas 100.000 veces al día para llevar oxígeno y nutrientes por la sangre. Los pulmones toman oxígeno del aire cada vez que respiras.",
                "Hábitos que te cuidan" to "Dormir entre 9 y 11 horas a los 10 años ayuda a tu cerebro a guardar lo aprendido. Beber agua, comer frutas y verduras y moverte jugando fortalece huesos y músculos."
            ),
            curiosities = listOf(
                "Tu corazón tiene aproximadamente el tamaño de tu puño cerrado.",
                "El esqueleto de una persona adulta tiene 206 huesos, ¡y casi la mitad están en manos y pies!"
            ),
            diagramType = "BODY",
            questions = listOf(
                ExerciseQuestion(
                    id = "disc_cuerpo_q1",
                    subject = SubjectArea.DESCUBRE,
                    skillId = "disc_cuerpo",
                    skillName = "Cuerpo humano",
                    level = DifficultyLevel.FACIL,
                    prompt = "¿Qué órgano bombea la sangre a todo el cuerpo?",
                    options = listOf("El corazón.", "El estómago.", "La piel.", "El oído."),
                    correctAnswer = "El corazón.",
                    stepByStepExplanation = "El corazón impulsa la sangre por venas y arterias llevando oxígeno a cada célula.",
                    hint = "Puedes sentir sus latidos colocando la mano en el lado izquierdo del pecho."
                ),
                ExerciseQuestion(
                    id = "disc_cuerpo_q2",
                    subject = SubjectArea.DESCUBRE,
                    skillId = "disc_cuerpo",
                    skillName = "Cuerpo humano",
                    level = DifficultyLevel.INTERMEDIO,
                    prompt = "¿Por qué es tan importante dormir bien por la noche?",
                    options = listOf(
                        "Porque ayuda al cuerpo a descansar y al cerebro a consolidar lo aprendido.",
                        "Porque hace que desaparezcan los huesos.",
                        "Porque reemplaza por completo la necesidad de tomar agua.",
                        "Porque detiene los latidos del corazón."
                    ),
                    correctAnswer = "Porque ayuda al cuerpo a descansar y al cerebro a consolidar lo aprendido.",
                    stepByStepExplanation = "Durante el sueño el cerebro organiza recuerdos nuevos y el cuerpo repara energías.",
                    hint = "Piensa en cómo te sientes para estudiar cuando duermes bien."
                )
            )
        ),
        DiscoverModule(
            id = "disc_animales",
            title = "Animales y sus hábitats",
            category = "Naturaleza",
            summary = "Cada animal tiene adaptaciones especiales para vivir en su hábitat: desiertos, selvas, océanos o montañas.",
            sections = listOf(
                "Hábitats del planeta" to "El hábitat es el hogar natural donde un animal encuentra alimento, refugio y clima adecuado. Por ejemplo, el pingüino emperador tiene una capa de grasa y plumas densas para el frío antártico.",
                "Cadenas de la vida" to "Todos los seres vivos se conectan: las plantas producen alimento con la luz del sol, los herbívoros comen plantas y los carnívoros mantienen el equilibrio."
            ),
            curiosities = listOf(
                "Los búhos como Mimo pueden girar la cabeza hasta 270 grados para observar sin hacer ruido.",
                "El pulpo tiene tres corazones y sangre de color azulado."
            ),
            diagramType = "HABITAT",
            questions = listOf(
                ExerciseQuestion(
                    id = "disc_anim_q1",
                    subject = SubjectArea.DESCUBRE,
                    skillId = "disc_animales",
                    skillName = "Animales y hábitats",
                    level = DifficultyLevel.FACIL,
                    prompt = "¿Cómo se llama el lugar natural donde un animal vive y encuentra su alimento?",
                    options = listOf("Hábitat.", "Constelación.", "Termómetro.", "Diccionario."),
                    correctAnswer = "Hábitat.",
                    stepByStepExplanation = "El hábitat reúne las condiciones de agua, alimento y refugio que necesita cada especie.",
                    hint = "Empieza con H y lleva tilde en la primera sílaba."
                )
            )
        ),
        DiscoverModule(
            id = "disc_plantas",
            title = "Plantas y naturaleza",
            category = "Botánica",
            summary = "Las plantas fabrican su propio alimento mediante la fotosíntesis y liberan el oxígeno que respiramos.",
            sections = listOf(
                "Partes de la planta" to "La raíz absorbe agua y sales minerales del suelo; el tallo sostiene la planta y transporta nutrientes; las hojas captan la luz solar.",
                "La fotosíntesis" to "Con luz del sol, agua y dióxido de carbono del aire, las hojas verdes producen glucosa (energía) y liberan oxígeno limpio."
            ),
            curiosities = listOf(
                "Un solo árbol grande puede producir oxígeno suficiente para varias personas cada día.",
                "Algunas flores, como el girasol joven, siguen el recorrido del sol durante el día."
            ),
            diagramType = "PLANT",
            questions = listOf(
                ExerciseQuestion(
                    id = "disc_plant_q1",
                    subject = SubjectArea.DESCUBRE,
                    skillId = "disc_plantas",
                    skillName = "Plantas y naturaleza",
                    level = DifficultyLevel.FACIL,
                    prompt = "¿Qué parte de la planta absorbe el agua de la tierra?",
                    options = listOf("La raíz.", "La flor.", "El fruto.", "La semilla."),
                    correctAnswer = "La raíz.",
                    stepByStepExplanation = "Las raíces crecen bajo la tierra para sujetar la planta y absorber agua y nutrientes.",
                    hint = "Está escondida debajo del suelo."
                )
            )
        ),
        DiscoverModule(
            id = "disc_espacio",
            title = "Sistema solar y espacio",
            category = "Astronomía",
            summary = "La Tierra gira alrededor del Sol junto con otros siete planetas vecinos formando el Sistema Solar.",
            sections = listOf(
                "Planetas rocosos y gaseosos" to "Los cuatro más cercanos al Sol (Mercurio, Venus, Tierra y Marte) son rocosos. Más lejos están los gigantes Júpiter, Saturno, Urano y Neptuno.",
                "Día, noche y estaciones" to "La Tierra tarda 24 horas en girar sobre sí misma (rotación, que produce el día y la noche) y 365 días en dar la vuelta al Sol (traslación)."
            ),
            curiosities = listOf(
                "En Saturno los anillos están hechos de millones de trozos de hielo y roca.",
                "La luz del Sol tarda unos 8 minutos en llegar hasta la Tierra."
            ),
            diagramType = "SOLAR",
            questions = listOf(
                ExerciseQuestion(
                    id = "disc_esp_q1",
                    subject = SubjectArea.DESCUBRE,
                    skillId = "disc_espacio",
                    skillName = "Sistema solar",
                    level = DifficultyLevel.INTERMEDIO,
                    prompt = "¿Qué movimiento de la Tierra produce el día y la noche?",
                    options = listOf(
                        "La rotación sobre su propio eje.",
                        "Los saltos de la Luna.",
                        "El movimiento de las nubes.",
                        "Los anillos de Saturno."
                    ),
                    correctAnswer = "La rotación sobre su propio eje.",
                    stepByStepExplanation = "Al girar sobre sí misma en 24 horas, la mitad iluminada vive el día y la opuesta la noche.",
                    hint = "Imagina girar lentamente frente a una lámpara."
                )
            )
        ),
        DiscoverModule(
            id = "disc_agua",
            title = "Agua, clima y medioambiente",
            category = "Ecología",
            summary = "El agua viaja sin parar en un ciclo natural entre los océanos, las nubes, la lluvia y los ríos.",
            sections = listOf(
                "El ciclo del agua" to "El calor del sol evapora el agua de mares y ríos; el vapor sube y se condensa formando nubes; luego cae como lluvia o nieve (precipitación) y vuelve al suelo.",
                "Cuidar cada gota" to "Cerrar la canilla al cepillarse los dientes, no arrojar plásticos a ríos o playas y reciclar ayuda a proteger la vida marina."
            ),
            curiosities = listOf(
                "Más del 70 % de la superficie de la Tierra está cubierta por agua, pero solo una pequeña parte es agua dulce.",
                "Una sola gota puede tardar días o siglos en completar su viaje por el planeta."
            ),
            diagramType = "WATER",
            questions = listOf(
                ExerciseQuestion(
                    id = "disc_agua_q1",
                    subject = SubjectArea.DESCUBRE,
                    skillId = "disc_agua",
                    skillName = "Agua y clima",
                    level = DifficultyLevel.INTERMEDIO,
                    prompt = "¿Cómo se llama el paso en que el vapor de agua se enfría en lo alto y forma nubes?",
                    options = listOf("Condensación.", "Erupción.", "Gravedad.", "Fricción."),
                    correctAnswer = "Condensación.",
                    stepByStepExplanation = "Cuando el vapor se enfría se transforma en gotitas diminutas que forman nubes: eso es condensación.",
                    hint = "Empieza con «Con-»."
                )
            )
        ),
        DiscoverModule(
            id = "disc_geografia",
            title = "Continentes, países y mapas",
            category = "Geografía",
            summary = "Los mapas nos permiten ubicarnos usando los puntos cardinales y conocer los continentes y océanos de la Tierra.",
            sections = listOf(
                "Los continentes y océanos" to "Nuestro planeta tiene grandes masas de tierra llamadas continentes: América, Europa, África, Asia, Oceanía y Antártida, rodeadas por océanos como el Atlántico y el Pacífico.",
                "Leer un mapa" to "La rosa de los vientos muestra Norte, Sur, Este y Oeste. La escala indica cuánta distancia real representa cada centímetro del dibujo."
            ),
            curiosities = listOf(
                "La cordillera de los Andes, en América del Sur, es la cadena montañosa continental más larga del mundo.",
                "El océano Pacífico es tan grande que ocupa casi un tercio de todo el planeta."
            ),
            diagramType = "MAP",
            questions = listOf(
                ExerciseQuestion(
                    id = "disc_geo_q1",
                    subject = SubjectArea.DESCUBRE,
                    skillId = "disc_geografia",
                    skillName = "Continentes y mapas",
                    level = DifficultyLevel.FACIL,
                    prompt = "¿Cuál es el océano más grande del planeta Tierra?",
                    options = listOf("Océano Pacífico.", "Océano Ártico.", "Mar Mediterráneo.", "Río Amazonas."),
                    correctAnswer = "Océano Pacífico.",
                    stepByStepExplanation = "El océano Pacífico cubre casi un tercio de la superficie terrestre.",
                    hint = "Su nombre significa «tranquilo»."
                )
            )
        ),
        DiscoverModule(
            id = "disc_historia",
            title = "Historia y cultura general",
            category = "Cultura",
            summary = "Conocer inventos antiguos y culturas pasadas nos ayuda a entender cómo llegamos a vivir como hoy.",
            sections = listOf(
                "Grandes inventos de la historia" to "La rueda facilitó el transporte, la escritura permitió guardar historias para futuras generaciones y la imprenta acercó los libros a millones de personas.",
                "Culturas antiguas" to "En América florecieron grandes civilizaciones como los mayas, aztecas e incas, con admirables observatorios astronómicos, puentes y terrazas agrícolas."
            ),
            curiosities = listOf(
                "Los incas enviaban mensajes por los Andes mediante mensajeros veloces llamados chasquis.",
                "Las primeras bibliotecas de la antigüedad guardaban rollos de papiro y tablillas de arcilla."
            ),
            diagramType = "HISTORY",
            questions = listOf(
                ExerciseQuestion(
                    id = "disc_hist_q1",
                    subject = SubjectArea.DESCUBRE,
                    skillId = "disc_historia",
                    skillName = "Historia y cultura",
                    level = DifficultyLevel.INTERMEDIO,
                    prompt = "¿Qué invento permitió multiplicar los libros y acercar la lectura a muchas más personas?",
                    options = listOf("La imprenta.", "El televisor.", "El submarino.", "El paracaídas."),
                    correctAnswer = "La imprenta.",
                    stepByStepExplanation = "Antes de la imprenta los libros se copiaban uno por uno a mano; imprimirlos multiplicó el acceso al saber.",
                    hint = "Tiene relación con la palabra «imprimir»."
                )
            )
        )
    )

    // Game 1: Memoria sets
    val memorySets: Map<String, List<MemoryPair>> = mapOf(
        "Animales" to listOf(
            MemoryPair("m1", "🦉 Búho", "Ve de noche"),
            MemoryPair("m2", "🐧 Pingüino", "Vive en hielo"),
            MemoryPair("m3", "🐝 Abeja", "Lleva polen"),
            MemoryPair("m4", "🐢 Tortuga", "Caparazón"),
            MemoryPair("m5", "🐬 Delfín", "Salta en el mar"),
            MemoryPair("m6", "🦋 Mariposa", "Tiene alas")
        ),
        "Números" to listOf(
            MemoryPair("n1", "6 × 4", "24"),
            MemoryPair("n2", "7 × 8", "56"),
            MemoryPair("n3", "45 ÷ 5", "9"),
            MemoryPair("n4", "18 + 17", "35"),
            MemoryPair("n5", "9 × 9", "81"),
            MemoryPair("n6", "100 - 36", "64")
        ),
        "Palabras" to listOf(
            MemoryPair("p1", "Sol", "Estrella"),
            MemoryPair("p2", "Mapa", "Brújula"),
            MemoryPair("p3", "Raíz", "Planta"),
            MemoryPair("p4", "Libro", "Cuento"),
            MemoryPair("p5", "Gota", "Nube"),
            MemoryPair("p6", "Lápiz", "Cuaderno")
        )
    )

    // Game 2: Forma palabras
    val wordBuilders: List<WordBuilderChallenge> = listOf(
        WordBuilderChallenge("wb_1", "BRÚJULA", "Instrumento que siempre señala el norte.", DifficultyLevel.FACIL),
        WordBuilderChallenge("wb_2", "CUADERNO", "Sirve para escribir tareas y dibujar.", DifficultyLevel.FACIL),
        WordBuilderChallenge("wb_3", "PLANETA", "La Tierra y Marte son uno de ellos.", DifficultyLevel.FACIL),
        WordBuilderChallenge("wb_4", "OCÉANO", "Gran masa de agua salada que separa continentes.", DifficultyLevel.INTERMEDIO),
        WordBuilderChallenge("wb_5", "SEMILLA", "Si recibe agua y sol, de ella nace una planta.", DifficultyLevel.INTERMEDIO),
        WordBuilderChallenge("wb_6", "AMISTAD", "Cariño y apoyo sincero entre amigos.", DifficultyLevel.INTERMEDIO),
        WordBuilderChallenge("wb_7", "GALAXIA", "Enorme conjunto de millones de estrellas.", DifficultyLevel.AVANZADO),
        WordBuilderChallenge("wb_8", "EMPATÍA", "Ponerse en el lugar de otra persona.", DifficultyLevel.AVANZADO)
    )

    // Game 4: Detective de secuencias
    val sequences: List<SequenceChallenge> = listOf(
        SequenceChallenge("seq_1", listOf(4, 8, 12, 16), 20, listOf("18", "20", "22", "24"), "Cada paso suma +4 (4, 8, 12, 16, 20).", DifficultyLevel.FACIL),
        SequenceChallenge("seq_2", listOf(50, 45, 40, 35), 30, listOf("25", "30", "32", "20"), "La secuencia baja de 5 en 5 (-5).", DifficultyLevel.FACIL),
        SequenceChallenge("seq_3", listOf(2, 4, 8, 16), 32, listOf("24", "28", "32", "36"), "Cada número es el doble del anterior (× 2): 16 × 2 = 32.", DifficultyLevel.INTERMEDIO),
        SequenceChallenge("seq_4", listOf(3, 6, 10, 15), 21, listOf("19", "20", "21", "22"), "Sumamos +3, luego +4, luego +5; ahora toca +6: 15 + 6 = 21.", DifficultyLevel.AVANZADO),
        SequenceChallenge("seq_5", listOf(100, 91, 82, 73), 64, listOf("62", "64", "65", "66"), "Cada número disminuye 9 (-9): 73 - 9 = 64.", DifficultyLevel.AVANZADO),
        SequenceChallenge("seq_6", listOf(1, 4, 9, 16), 25, listOf("20", "24", "25", "27"), "Son cuadrados perfectos: 1×1, 2×2, 3×3, 4×4, sigue 5×5 = 25.", DifficultyLevel.EXPERTO)
    )

    // Game 5: Adivinanzas
    val riddles: List<RiddleChallenge> = listOf(
        RiddleChallenge("adv_1", "Tiene hojas pero no es un árbol, tiene lomo pero no es un caballo, y guarda mundos enteros en su interior.", listOf("Un libro", "Una mesa", "Una nube", "Un zapato"), "Un libro", "Las páginas de un libro se llaman hojas y su borde es el lomo."),
        RiddleChallenge("adv_2", "Cuanto más se seca, más se moja. ¿Qué es?", listOf("Una toalla", "Un paraguas", "El sol", "Una piedra"), "Una toalla", "La toalla absorbe el agua para secar a las personas."),
        RiddleChallenge("adv_3", "Sube cargada, baja vacía, y si no se apura se enfría la sopa.", listOf("La cuchara", "La silla", "La bicicleta", "La ventana"), "La cuchara", "Lleva la sopa desde el plato hasta la boca."),
        RiddleChallenge("adv_4", "Tengo agujas pero no sé coser, tengo números pero no sé leer, y doy la hora sin hablar.", listOf("El reloj", "La regla", "El lápiz", "La brújula"), "El reloj", "Como el reloj antiguo de la abuela de Lucía, tiene aguja corta y larga."),
        RiddleChallenge("adv_5", "Vuelo de flor en flor sin cansarme, fabrico dulce dorado y ayudo al jardín.", listOf("La abeja", "La hormiga", "El pez", "La tortuga"), "La abeja", "Las abejas producen miel y polinizan las flores.")
    )

    // Game 6: Explora el mundo
    val worldQuiz: List<ExerciseQuestion> = listOf(
        ExerciseQuestion("geo_1", SubjectArea.JUEGOS, "game_mundo", "Explora el mundo", DifficultyLevel.FACIL, "¿En qué continente se encuentran México, Colombia, Perú y Argentina?", listOf("América", "Europa", "Asia", "Oceanía"), "América", "Todos esos países pertenecen al continente americano.", "Observa un mapa de nuestro continente."),
        ExerciseQuestion("geo_2", SubjectArea.JUEGOS, "game_mundo", "Explora el mundo", DifficultyLevel.INTERMEDIO, "¿Cuál es el río más caudaloso del mundo, ubicado en América del Sur?", listOf("Río Amazonas", "Río Nilo", "Río Támesis", "Río Danubio"), "Río Amazonas", "El río Amazonas atraviesa la gran selva sudamericana y lleva más agua que ningún otro.", "Lleva el mismo nombre que la gran selva sudamericana."),
        ExerciseQuestion("geo_3", SubjectArea.JUEGOS, "game_mundo", "Explora el mundo", DifficultyLevel.INTERMEDIO, "Si miras hacia donde sale el Sol por la mañana, ¿qué punto cardinal tienes enfrente?", listOf("Este", "Oeste", "Sur", "Norte"), "Este", "El Sol siempre sale por el Este y se oculta por el Oeste.", "Empieza con la letra E."),
        ExerciseQuestion("geo_4", SubjectArea.JUEGOS, "game_mundo", "Explora el mundo", DifficultyLevel.AVANZADO, "¿Cuál es la cadena montañosa más larga de América del Sur?", listOf("Cordillera de los Andes", "Montes Pirineos", "Himalaya", "Alpes"), "Cordillera de los Andes", "Los Andes recorren el borde occidental de América del Sur.", "Empieza con «An...».")
    )

    // Game 7: Misión científica
    val scienceQuiz: List<ExerciseQuestion> = listOf(
        ExerciseQuestion("sci_1", SubjectArea.JUEGOS, "game_ciencia", "Misión científica", DifficultyLevel.FACIL, "¿Qué gas necesitan las personas y los animales al respirar?", listOf("Oxígeno", "Helio", "Vapor de sal", "Arena"), "Oxígeno", "Nuestros pulmones toman oxígeno del aire y las plantas ayudan a producirlo.", "Lo producen los árboles y plantas verdes."),
        ExerciseQuestion("sci_2", SubjectArea.JUEGOS, "game_ciencia", "Misión científica", DifficultyLevel.INTERMEDIO, "¿Cuál es el planeta más grande del Sistema Solar?", listOf("Júpiter", "Marte", "Mercurio", "Venus"), "Júpiter", "Júpiter es un gigante gaseoso muchísimo más grande que la Tierra.", "Su nombre empieza con J."),
        ExerciseQuestion("sci_3", SubjectArea.JUEGOS, "game_ciencia", "Misión científica", DifficultyLevel.AVANZADO, "¿Por qué el agua de lluvia regresa a las nubes?", listOf("Por la evaporación causada por el calor del sol.", "Porque los peces la empujan.", "Porque desaparece para siempre.", "Porque la luna la congela."), "Por la evaporación causada por el calor del sol.", "El Sol calienta ríos y mares, convirtiendo agua líquida en vapor que sube.", "Es parte del ciclo del agua.")
    )

    // Game 8: Rompecabezas de lógica
    val logicPuzzles: List<LogicPuzzleChallenge> = listOf(
        LogicPuzzleChallenge(
            id = "log_1",
            title = "Orden en la biblioteca",
            prompt = "Camila leyó más libros que Mateo. Mateo leyó más libros que Lucas. ¿Quién leyó menos libros?",
            options = listOf("Lucas", "Camila", "Mateo", "Todos igual"),
            answer = "Lucas",
            explanation = "Si Camila > Mateo y Mateo > Lucas, el orden de mayor a menor es Camila, Mateo, Lucas.",
            level = DifficultyLevel.FACIL
        ),
        LogicPuzzleChallenge(
            id = "log_2",
            title = "Las tres cajas de colores",
            prompt = "Hay una caja roja, una azul y una verde. El tesoro no está en la roja. Tampoco está en la que tiene el color del cielo. ¿Dónde está el tesoro?",
            options = listOf("En la caja verde", "En la caja roja", "En la caja azul", "En ninguna"),
            answer = "En la caja verde",
            explanation = "El cielo es azul, así que descartamos la azul y también la roja. Queda la caja verde.",
            level = DifficultyLevel.FACIL
        ),
        LogicPuzzleChallenge(
            id = "log_3",
            title = "El triángulo mágico",
            prompt = "Tres amigas tienen sombreros amarillo, turquesa y coral. Ana no usa amarillo. Sofía usa el color del sol. ¿Qué sombrero usa Lucía si Sofía usa amarillo y Ana no usa turquesa?",
            options = listOf("Turquesa", "Amarillo", "Coral", "Blanco"),
            answer = "Turquesa",
            explanation = "Sofía usa amarillo. Como Ana no usa amarillo ni turquesa, Ana usa coral. Por lo tanto Lucía usa turquesa.",
            level = DifficultyLevel.INTERMEDIO
        ),
        LogicPuzzleChallenge(
            id = "log_4",
            title = "Reloj de arena",
            prompt = "En una carrera, si adelantas a la persona que va en segundo lugar, ¿en qué lugar quedas tú?",
            options = listOf("En segundo lugar", "En primer lugar", "En tercer lugar", "En cuarto lugar"),
            answer = "En segundo lugar",
            explanation = "Si pasas a quien iba segundo, tomas su puesto: ¡ahora vas segundo!",
            level = DifficultyLevel.AVANZADO
        )
    )
}

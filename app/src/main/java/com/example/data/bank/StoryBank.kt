package com.example.data.bank

import com.example.data.model.DifficultyLevel
import com.example.data.model.StoryItem
import com.example.data.model.StoryQuestion

object StoryBank {
    private val coreStories: List<StoryItem> = listOf(
        StoryItem(
            id = "story_01",
            title = "El cuaderno perdido",
            category = "Amistad y honestidad",
            estimatedMinutes = 3,
            level = DifficultyLevel.FACIL,
            paragraphs = listOf(
                "Una mañana, Martina llegó temprano a la escuela. Mientras caminaba por el patio, encontró un cuaderno azul debajo de un banco. Lo recogió y vio que tenía varios dibujos y ejercicios de matemáticas.",
                "Martina pensó en llevárselo a casa, pero luego recordó que algún compañero podría estar preocupado por haberlo perdido. Entonces decidió entregárselo a su maestra.",
                "La maestra revisó la primera página y encontró el nombre de Lucas. Cuando él llegó al salón, estaba muy preocupado porque no encontraba su cuaderno. Al recuperarlo, sonrió y agradeció a Martina.",
                "Ese día, Martina comprendió que hacer lo correcto puede parecer pequeño, pero puede alegrarle el día a otra persona."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_01_q1",
                    prompt = "¿Qué encontró Martina debajo del banco?",
                    options = listOf("Un cuaderno azul.", "Una mochila roja.", "Un estuche de colores.", "Un libro de ciencias."),
                    correctAnswer = "Un cuaderno azul.",
                    explanation = "En el primer párrafo leemos que Martina caminaba por el patio y encontró un cuaderno azul debajo de un banco.",
                    relatedParagraphIndex = 0
                ),
                StoryQuestion(
                    id = "story_01_q2",
                    prompt = "¿Por qué decidió entregarlo?",
                    options = listOf(
                        "Porque quería ayudar a su dueño.",
                        "Porque no le gustaban los dibujos.",
                        "Porque el cuaderno estaba vacío.",
                        "Porque se lo pidió el director."
                    ),
                    correctAnswer = "Porque quería ayudar a su dueño.",
                    explanation = "Martina pensó que algún compañero estaría preocupado por perderlo y decidió ayudar entregándolo a su maestra.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_01_q3",
                    prompt = "¿Qué aprendió Martina al final de la historia?",
                    options = listOf(
                        "Que hacer lo correcto puede alegrarle el día a otra persona.",
                        "Que no hay que llevar cuadernos al patio.",
                        "Que las matemáticas son muy difíciles.",
                        "Que siempre hay que caminar rápido."
                    ),
                    correctAnswer = "Que hacer lo correcto puede alegrarle el día a otra persona.",
                    explanation = "El último párrafo explica que un gesto honesto y amable puede alegrarle el día a alguien más.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_02",
            title = "La semilla viajera",
            category = "Naturaleza",
            estimatedMinutes = 3,
            level = DifficultyLevel.FACIL,
            paragraphs = listOf(
                "Una pequeña semilla vivía dentro de una flor en un jardín. Un día, una fuerte brisa la desprendió y la llevó por encima de una cerca.",
                "Después de viajar un buen rato, cayó sobre un terreno lleno de tierra húmeda. Al principio estaba sola y no sabía qué sucedería. Pero llegaron la lluvia y los rayos del sol.",
                "Con el paso de los días, comenzó a salir una pequeña raíz. Luego apareció un tallo verde y, finalmente, unas hojas diminutas.",
                "Meses después, la semilla se había convertido en una hermosa planta. Un niño que pasaba por allí la cuidó y colocó un pequeño cartel que decía: «Toda gran historia comienza con algo pequeño». La semilla había encontrado un nuevo hogar."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_02_q1",
                    prompt = "¿Qué llevó a la semilla hasta otro terreno?",
                    options = listOf("Una brisa fuerte.", "Un pájaro carpintero.", "Un río caudaloso.", "Un jardinero."),
                    correctAnswer = "Una brisa fuerte.",
                    explanation = "Al inicio del cuento dice que una fuerte brisa desprendió a la semilla y la llevó por encima de la cerca.",
                    relatedParagraphIndex = 0
                ),
                StoryQuestion(
                    id = "story_02_q2",
                    prompt = "¿Qué necesitó para comenzar a crecer?",
                    options = listOf("Agua y luz del sol.", "Nieve y mucho viento.", "Piedras y arena seca.", "Oscuridad total."),
                    correctAnswer = "Agua y luz del sol.",
                    explanation = "En el segundo párrafo se cuenta que cayeron la lluvia y los rayos del sol sobre la tierra húmeda.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_02_q3",
                    prompt = "¿Qué parte salió primero cuando empezó a crecer?",
                    options = listOf("Una pequeña raíz.", "Las flores amarillas.", "Un cartel de madera.", "Las ramas más altas."),
                    correctAnswer = "Una pequeña raíz.",
                    explanation = "Primero salió una pequeña raíz, luego el tallo verde y después las hojas diminutas.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_03",
            title = "El puente de cartón",
            category = "Trabajo en equipo",
            estimatedMinutes = 3,
            level = DifficultyLevel.FACIL,
            paragraphs = listOf(
                "En la escuela, la profesora propuso un desafío: construir un puente que pudiera sostener varios libros utilizando solamente cartón y cinta adhesiva.",
                "Pedro quería hacerlo todo solo, porque estaba seguro de que su idea era la mejor. Sin embargo, el primer puente se dobló apenas colocaron un libro.",
                "Entonces, sus compañeros propusieron nuevas ideas. Ana sugirió doblar el cartón en forma de acordeón, mientras que Tomás recomendó colocar más soportes debajo.",
                "Entre todos construyeron un segundo puente. Esta vez, soportó varios libros sin romperse.",
                "Pedro se dio cuenta de que escuchar a los demás no significaba renunciar a sus propias ideas. Al contrario, podían conseguir mejores resultados trabajando juntos."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_03_q1",
                    prompt = "¿Con qué materiales debían construir el puente?",
                    options = listOf("Cartón y cinta adhesiva.", "Madera y clavos.", "Plástico y pegamento.", "Piedras y cuerda."),
                    correctAnswer = "Cartón y cinta adhesiva.",
                    explanation = "La profesora indicó que solo debían usar cartón y cinta adhesiva.",
                    relatedParagraphIndex = 0
                ),
                StoryQuestion(
                    id = "story_03_q2",
                    prompt = "¿Qué aprendió Pedro?",
                    options = listOf(
                        "Que escuchar y colaborar ayuda a conseguir mejores resultados.",
                        "Que es mejor trabajar siempre en silencio y solo.",
                        "Que los libros pesan demasiado para jugar.",
                        "Que el cartón nunca sirve para construir."
                    ),
                    correctAnswer = "Que escuchar y colaborar ayuda a conseguir mejores resultados.",
                    explanation = "Al trabajar con Ana y Tomás, Pedro vio que escuchar ideas y colaborar logra mejores resultados.",
                    relatedParagraphIndex = 4
                ),
                StoryQuestion(
                    id = "story_03_q3",
                    prompt = "¿Cómo sugirió Ana doblar el cartón?",
                    options = listOf("En forma de acordeón.", "En forma de pelota.", "Cortado en tiras muy finas.", "Sin ningún doblez."),
                    correctAnswer = "En forma de acordeón.",
                    explanation = "En el tercer párrafo Ana propuso doblar el cartón en forma de acordeón para darle más resistencia.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_04",
            title = "La biblioteca de los sábados",
            category = "Amor por la lectura",
            estimatedMinutes = 3,
            level = DifficultyLevel.FACIL,
            paragraphs = listOf(
                "Tomás pensaba que leer era aburrido. Prefería jugar con sus juguetes o mirar dibujos animados. Un sábado, su mamá lo invitó a visitar la biblioteca del barrio.",
                "Al principio, Tomás caminó entre los estantes sin mucho interés. Entonces, una bibliotecaria le preguntó qué cosas le gustaban. Él respondió que los dinosaurios, los misterios y las aventuras.",
                "La bibliotecaria le mostró un libro sobre un niño que encontraba huellas misteriosas en un bosque. Tomás comenzó a leer y quedó tan interesado que no quiso dejarlo hasta terminar el primer capítulo.",
                "Desde aquel día, cada sábado visitaba la biblioteca para descubrir una nueva historia. Comprendió que existían libros para todos los gustos."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_04_q1",
                    prompt = "¿Qué temas le gustaban a Tomás?",
                    options = listOf("Dinosaurios, misterios y aventuras.", "Cocina y jardinería.", "Solo deportes de invierno.", "Música clásica."),
                    correctAnswer = "Dinosaurios, misterios y aventuras.",
                    explanation = "Cuando la bibliotecaria le preguntó, Tomás respondió que le gustaban los dinosaurios, los misterios y las aventuras.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_04_q2",
                    prompt = "¿Qué hizo que comenzara a disfrutar de la lectura?",
                    options = listOf(
                        "Encontrar un libro relacionado con sus intereses.",
                        "Tener que hacer un resumen obligatorio.",
                        "Que cerraron todos los parques.",
                        "Un premio en dinero."
                    ),
                    correctAnswer = "Encontrar un libro relacionado con sus intereses.",
                    explanation = "Al recibir un libro de huellas misteriosas en un bosque, conectó con lo que le apasionaba.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_05",
            title = "La feria de ciencias",
            category = "Ciencia y curiosidad",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "Sara quería participar en la feria de ciencias de su escuela. Decidió investigar cómo influye la luz en el crecimiento de las plantas.",
                "Para hacerlo, preparó dos macetas con semillas iguales. Colocó una cerca de una ventana, donde recibía luz del sol, y la otra en un lugar con muy poca luz.",
                "Durante varias semanas, regó ambas plantas con la misma cantidad de agua y observó sus cambios. Después anotó sus observaciones en un cuaderno.",
                "Cuando llegó el día de la feria, explicó a sus compañeros lo que había descubierto y mostró sus resultados.",
                "Sara comprendió que investigar no consiste solamente en encontrar respuestas, sino también en observar, comparar y hacerse nuevas preguntas."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_05_q1",
                    prompt = "¿Qué quería investigar Sara?",
                    options = listOf(
                        "Cómo influye la luz en las plantas.",
                        "Cuánta agua cabe en un balde.",
                        "Qué insectos viven bajo la tierra.",
                        "De qué color son las macetas."
                    ),
                    correctAnswer = "Cómo influye la luz en las plantas.",
                    explanation = "El primer párrafo señala que Sara investigó cómo influye la luz en el crecimiento de las plantas.",
                    relatedParagraphIndex = 0
                ),
                StoryQuestion(
                    id = "story_05_q2",
                    prompt = "¿Por qué anotaba sus observaciones?",
                    options = listOf(
                        "Para recordar y comparar los cambios.",
                        "Para decorar su cuaderno con dibujos.",
                        "Para no tener que regar las plantas.",
                        "Para olvidar el experimento."
                    ),
                    correctAnswer = "Para recordar y comparar los cambios.",
                    explanation = "Anotar cada cambio le permitió comparar con precisión ambas plantas a lo largo de las semanas.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_05_q3",
                    prompt = "¿Por qué usó semillas iguales y la misma cantidad de agua?",
                    options = listOf(
                        "Para que la única diferencia fuera la luz.",
                        "Porque solo tenía una regadera.",
                        "Para gastar menos tierra.",
                        "Por pura casualidad."
                    ),
                    correctAnswer = "Para que la única diferencia fuera la luz.",
                    explanation = "En un experimento científico se mantienen iguales las demás condiciones para comprobar el efecto de una sola variable: la luz.",
                    relatedParagraphIndex = 1
                )
            )
        ),
        StoryItem(
            id = "story_06",
            title = "El perro de la esquina",
            category = "Empatía y responsabilidad",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "Una tarde, mientras regresaba de la escuela con su papá, Valentina vio un perro pequeño que caminaba solo por la vereda. Parecía estar buscando a alguien.",
                "Valentina quiso acercarse inmediatamente, pero su papá le recordó que primero debían observarlo con tranquilidad. Cerca de su collar había una pequeña placa con un número de teléfono.",
                "Su papá llamó al número y una señora contestó muy preocupada. Era la dueña del perro, que llevaba varias horas buscándolo.",
                "Poco después, la señora llegó y abrazó a su mascota con mucha alegría. Agradeció a Valentina y a su papá por haberla ayudado.",
                "Valentina comprendió que cuidar a los animales también significa actuar con responsabilidad y pedir ayuda a los adultos."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_06_q1",
                    prompt = "¿Qué tenía el perro en su collar?",
                    options = listOf(
                        "Una pequeña placa con un teléfono.",
                        "Un cascabel dorado.",
                        "Una cinta azul brillante.",
                        "Un hueso de juguete."
                    ),
                    correctAnswer = "Una pequeña placa con un teléfono.",
                    explanation = "En el segundo párrafo dice que cerca de su collar había una pequeña placa con un número de teléfono.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_06_q2",
                    prompt = "¿Qué enseñanza dejó la historia?",
                    options = listOf(
                        "Ayudar responsablemente y pedir apoyo a un adulto.",
                        "Correr detrás de cualquier perro desconocido.",
                        "Llevarse las mascotas sin avisar.",
                        "Caminar sola de noche."
                    ),
                    correctAnswer = "Ayudar responsablemente y pedir apoyo a un adulto.",
                    explanation = "Valentina aprendió a observar con calma, actuar con cuidado y apoyarse en un adulto para ayudar de forma segura.",
                    relatedParagraphIndex = 4
                )
            )
        ),
        StoryItem(
            id = "story_07",
            title = "El secreto de la playa limpia",
            category = "Medioambiente",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "La clase de Sofía realizó una visita a la playa. Cuando llegaron, encontraron botellas de plástico, bolsas y papeles cerca de la arena.",
                "La profesora les explicó que los residuos pueden contaminar el agua y perjudicar a los animales marinos. Por eso, organizaron una jornada de limpieza con ayuda de los adultos responsables.",
                "Al terminar, la playa estaba mucho más limpia. Los estudiantes también prepararon carteles para recordar a los visitantes que debían utilizar los recipientes de basura.",
                "Sofía entendió que cuidar el medioambiente no depende de una sola persona. Cada pequeño gesto ayuda a proteger los lugares que compartimos."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_07_q1",
                    prompt = "¿Qué encontraron los estudiantes en la playa?",
                    options = listOf(
                        "Botellas, bolsas y papeles.",
                        "Conchas gigantes y tesoros.",
                        "Barcos de madera.",
                        "Bicicletas abandonadas."
                    ),
                    correctAnswer = "Botellas, bolsas y papeles.",
                    explanation = "El primer párrafo cuenta que encontraron botellas de plástico, bolsas y papeles cerca de la arena.",
                    relatedParagraphIndex = 0
                ),
                StoryQuestion(
                    id = "story_07_q2",
                    prompt = "¿Cuál fue la enseñanza principal?",
                    options = listOf(
                        "Todos podemos ayudar a cuidar el medioambiente.",
                        "No se debe visitar la playa en verano.",
                        "Solo los profesores deben limpiar.",
                        "Los carteles no sirven para nada."
                    ),
                    correctAnswer = "Todos podemos ayudar a cuidar el medioambiente.",
                    explanation = "Sofía comprendió que el cuidado del planeta es tarea de todos y que cada gesto suma.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_08",
            title = "El reloj de la abuela",
            category = "Familia y paciencia",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "Lucía visitaba a su abuela todos los domingos. En la sala había un reloj antiguo que siempre llamaba su atención. Un día, le preguntó cómo podía saber la hora mirando sus agujas.",
                "La abuela le explicó que la aguja corta señalaba las horas y la aguja larga indicaba los minutos. Después le mostró varios ejemplos.",
                "Al principio, Lucía se confundía, pero no se rindió. Practicó mirando el reloj durante varios días y comenzó a reconocer las horas con mayor facilidad.",
                "Una mañana, sorprendió a su abuela diciendo correctamente que eran las ocho y media.",
                "La abuela sonrió y le recordó que aprender algo nuevo necesita tiempo y práctica."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_08_q1",
                    prompt = "¿Qué indicaba la aguja corta?",
                    options = listOf("Las horas.", "Los minutos.", "Los días de la semana.", "Los meses del año."),
                    correctAnswer = "Las horas.",
                    explanation = "La abuela le explicó a Lucía que la aguja corta señala las horas y la larga los minutos.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_08_q2",
                    prompt = "¿Por qué Lucía logró aprender a leer el reloj?",
                    options = listOf(
                        "Porque practicó durante varios días.",
                        "Porque cambió el reloj por uno digital.",
                        "Porque lo adivinó una sola vez.",
                        "Porque alguien le sopló la respuesta."
                    ),
                    correctAnswer = "Porque practicó durante varios días.",
                    explanation = "Aunque al principio se confundía, Lucía no se rindió y practicó varios días hasta lograrlo.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_09",
            title = "El mapa de las estrellas",
            category = "Universo y astronomía",
            estimatedMinutes = 4,
            level = DifficultyLevel.AVANZADO,
            paragraphs = listOf(
                "Diego sentía mucha curiosidad por el cielo nocturno. Una noche, su abuelo le regaló un mapa de estrellas para que pudiera aprender a reconocer algunas constelaciones.",
                "Salieron al patio, pero las nubes cubrían el cielo y no podían observar las estrellas. Diego se sintió un poco decepcionado.",
                "Su abuelo le propuso esperar otra noche despejada y, mientras tanto, le enseñó cómo estaba organizado el mapa. También le explicó que las constelaciones son figuras imaginarias que las personas reconocen al observar grupos de estrellas.",
                "Dos noches después, el cielo estaba despejado. Diego encontró algunas figuras y sintió una gran emoción.",
                "Había descubierto que aprender sobre el universo era una aventura que apenas comenzaba."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_09_q1",
                    prompt = "¿Qué le regaló el abuelo a Diego?",
                    options = listOf("Un mapa de estrellas.", "Un telescopio gigante.", "Una brújula de metal.", "Un casco espacial."),
                    correctAnswer = "Un mapa de estrellas.",
                    explanation = "Al principio de la historia el abuelo le regaló un mapa de estrellas.",
                    relatedParagraphIndex = 0
                ),
                StoryQuestion(
                    id = "story_09_q2",
                    prompt = "¿Por qué no pudieron observar las estrellas la primera noche?",
                    options = listOf(
                        "Porque las nubes cubrían el cielo.",
                        "Porque era mediodía.",
                        "Porque se apagó la linterna.",
                        "Porque perdieron el mapa."
                    ),
                    correctAnswer = "Porque las nubes cubrían el cielo.",
                    explanation = "En el segundo párrafo dice que las nubes cubrían el cielo esa noche.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_09_q3",
                    prompt = "Según el abuelo, ¿qué son las constelaciones?",
                    options = listOf(
                        "Figuras imaginarias formadas al unir grupos de estrellas.",
                        "Nubes brillantes que aparecen en invierno.",
                        "Planetas que giran alrededor de la Luna.",
                        "Cometas que caen cada semana."
                    ),
                    correctAnswer = "Figuras imaginarias formadas al unir grupos de estrellas.",
                    explanation = "El tercer párrafo define las constelaciones como figuras imaginarias reconocidas en grupos de estrellas.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_10",
            title = "Una receta en equipo",
            category = "Vida cotidiana y matemáticas",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "Un domingo, Camila y su hermano Mateo decidieron preparar una ensalada de frutas para compartir con su familia.",
                "Primero buscaron una receta. Necesitaban dos bananas, una manzana y una naranja. Camila leyó las instrucciones mientras Mateo lavaba las frutas con ayuda de un adulto.",
                "Después cortaron los ingredientes en trozos pequeños, los colocaron en un recipiente y mezclaron todo con cuidado.",
                "Cuando terminaron, sirvieron la ensalada en varios platos. Toda la familia disfrutó del postre y felicitó a los hermanos.",
                "Camila y Mateo descubrieron que seguir instrucciones, organizarse y colaborar hace que una tarea sea más sencilla y divertida."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_10_q1",
                    prompt = "¿Qué prepararon Camila y Mateo?",
                    options = listOf("Una ensalada de frutas.", "Una torta de chocolate.", "Un jugo de tomate.", "Galletas saladas."),
                    correctAnswer = "Una ensalada de frutas.",
                    explanation = "El primer párrafo cuenta que decidieron preparar una ensalada de frutas para la familia.",
                    relatedParagraphIndex = 0
                ),
                StoryQuestion(
                    id = "story_10_q2",
                    prompt = "¿Qué hicieron antes de cortar las frutas?",
                    options = listOf(
                        "Buscaron y leyeron una receta.",
                        "Sirvieron los platos vacíos.",
                        "Guardaron las frutas en el armario.",
                        "Mezclaron el azúcar."
                    ),
                    correctAnswer = "Buscaron y leyeron una receta.",
                    explanation = "Primero buscaron una receta, reunieron los ingredientes y los lavaron con ayuda de un adulto.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_10_q3",
                    prompt = "¿Cuántas frutas usaron en total según la receta?",
                    options = listOf("4 frutas (2 bananas, 1 manzana y 1 naranja).", "2 frutas.", "6 frutas.", "3 bananas."),
                    correctAnswer = "4 frutas (2 bananas, 1 manzana y 1 naranja).",
                    explanation = "Sumando 2 bananas + 1 manzana + 1 naranja obtenemos 4 frutas en total.",
                    relatedParagraphIndex = 1
                )
            )
        ),
        // Bonus gradual original stories
        StoryItem(
            id = "story_11",
            title = "El misterio del eco en la montaña",
            category = "Ciencia y curiosidad",
            estimatedMinutes = 5,
            level = DifficultyLevel.AVANZADO,
            isBonus = true,
            paragraphs = listOf(
                "Durante una excursión escolar por el valle, Elena gritó «¡Hola!» hacia una ladera rocosa y se sorprendió al escuchar su propia voz segundos después.",
                "Su profesor explicó que el sonido viaja en ondas invisibles por el aire. Cuando esas ondas chocan contra una superficie dura y amplia, como una pared de roca, rebotan y regresan hacia nuestros oídos.",
                "Elena probó hablar más bajito y luego aplaudir con ritmo. Notó que en lugares abiertos sin paredes cercanas casi no había eco, porque las ondas seguían su camino.",
                "Al regresar, anotó en su libreta de exploradora que la naturaleza siempre guarda explicaciones fascinantes para quien observa con atención."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_11_q1",
                    prompt = "¿Por qué se produce el eco según el profesor?",
                    options = listOf(
                        "Porque las ondas del sonido chocan contra una superficie dura y rebotan.",
                        "Porque el viento repite las palabras al azar.",
                        "Porque las rocas tienen micrófonos escondidos.",
                        "Porque el aire se congela en la montaña."
                    ),
                    correctAnswer = "Porque las ondas del sonido chocan contra una superficie dura y rebotan.",
                    explanation = "El segundo párrafo explica que las ondas sonoras rebotan en superficies duras y amplias.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_11_q2",
                    prompt = "¿Qué pasó cuando Elena probó en un lugar abierto sin paredes cercanas?",
                    options = listOf(
                        "Casi no hubo eco porque las ondas seguían su camino.",
                        "El eco sonó el triple de fuerte.",
                        "Su voz cambió de idioma.",
                        "No salió ningún sonido."
                    ),
                    correctAnswer = "Casi no hubo eco porque las ondas seguían su camino.",
                    explanation = "Sin obstáculos duros donde rebotar, las ondas continúan viajando y no regresan.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_12",
            title = "La brújula de papel",
            category = "Universo y astronomía",
            estimatedMinutes = 5,
            level = DifficultyLevel.EXPERTO,
            isBonus = true,
            paragraphs = listOf(
                "En el taller de ciencias, Julieta aprendió que la Tierra funciona como un enorme imán natural con un polo norte y un polo sur.",
                "Con ayuda de la profesora, frotó suavemente una aguja metálica con un imán en una sola dirección y la colocó sobre un pequeño disco de corcho flotando en un plato con agua.",
                "Poco a poco, el corcho giró hasta detenerse apuntando siempre hacia la misma dirección: el norte y el sur. Julieta comprobó el resultado girando el plato y viendo cómo la aguja volvía a orientarse.",
                "Así comprendió cómo los antiguos navegantes usaban las brújulas para cruzar océanos sin perder el rumbo."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_12_q1",
                    prompt = "¿Para qué colocaron la aguja sobre un corcho flotando en agua?",
                    options = listOf(
                        "Para que pudiera girar libremente y orientarse.",
                        "Para limpiarla antes de guardar el imán.",
                        "Para que el agua cambiara de color.",
                        "Para medir la temperatura del salón."
                    ),
                    correctAnswer = "Para que pudiera girar libremente y orientarse.",
                    explanation = "Flotando sobre el agua casi no hay fricción, por lo que la aguja imantada gira libremente hacia los polos.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_12_q2",
                    prompt = "¿Por qué la aguja apunta hacia el norte y el sur?",
                    options = listOf(
                        "Porque la Tierra actúa como un gran imán natural.",
                        "Porque el agua siempre corre hacia el norte.",
                        "Porque el corcho pesa más de un lado.",
                        "Porque el plato era redondo."
                    ),
                    correctAnswer = "Porque la Tierra actúa como un gran imán natural.",
                    explanation = "El primer párrafo señala que el campo magnético terrestre orienta la aguja imantada.",
                    relatedParagraphIndex = 0
                )
            )
        )
    )

    val stories: List<StoryItem> = coreStories + ExtraStoriesPart1.stories + ExtraStoriesPart2.stories

    val categories: List<String>
        get() = listOf("Todas") + stories.map { it.category }.distinct()
}

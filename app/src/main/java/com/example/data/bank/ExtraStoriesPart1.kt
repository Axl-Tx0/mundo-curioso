package com.example.data.bank

import com.example.data.model.DifficultyLevel
import com.example.data.model.StoryItem
import com.example.data.model.StoryQuestion

internal object ExtraStoriesPart1 {
    val stories: List<StoryItem> = listOf(
        StoryItem(
            id = "story_13",
            title = "El taller de papalotes",
            category = "Aventuras e imaginación",
            estimatedMinutes = 3,
            level = DifficultyLevel.FACIL,
            paragraphs = listOf(
                "Un sábado ventoso, Esperanza y su primo Mateo decidieron fabricar un papalote con papel de china violeta, varillas de madera liviana y cola de colores.",
                "Al primer intento en la plaza, el papalote dio dos vueltas rápidas y bajó directo al césped. Mateo revisó las varillas y notó que la cola era demasiado corta para darle equilibrio.",
                "Agregaron tres tiras largas de tela ligera en la punta inferior y volvieron a correr contra la brisa. Esta vez el papalote subió alto y dibujó curvas suaves en el cielo.",
                "Esperanza entendió que cuando algo no despega a la primera, ajustar un pequeño detalle puede hacerlo volar muy lejos."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_13_q1",
                    prompt = "¿Por qué cayó el papalote en el primer intento?",
                    options = listOf(
                        "Porque su cola era demasiado corta para darle equilibrio.",
                        "Porque se rompió el papel de china.",
                        "Porque empezó a llover fuerte.",
                        "Porque olvidaron atar el hilo."
                    ),
                    correctAnswer = "Porque su cola era demasiado corta para darle equilibrio.",
                    explanation = "En el segundo párrafo Mateo notó que la cola era demasiado corta para equilibrar el vuelo.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_13_q2",
                    prompt = "¿Qué hicieron para lograr que volara alto?",
                    options = listOf(
                        "Agregaron tres tiras largas de tela ligera en la punta inferior.",
                        "Cambiaron la madera por piedras.",
                        "Cortaron el hilo por la mitad.",
                        "Esperaron a que no hubiera nada de viento."
                    ),
                    correctAnswer = "Agregaron tres tiras largas de tela ligera en la punta inferior.",
                    explanation = "Al añadir tres tiras de tela ligera lograron el equilibrio necesario para elevarse.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_14",
            title = "La orquesta de la lluvia",
            category = "Arte y música",
            estimatedMinutes = 3,
            level = DifficultyLevel.FACIL,
            paragraphs = listOf(
                "Cuando la lluvia empezó a caer sobre el techo de lámina del patio, Clara dejó de protestar por no poder salir a patinar y se quedó escuchando con atención.",
                "Notó que las gotas gruesas sobre el balde metálico sonaban como un tambor grave, mientras que la llovizna en las hojas del limonero parecía un suave silbido.",
                "Buscó dos cucharas de madera, un frasco con arroz y una tapa plástica para acompañar el ritmo del aguacero desde el corredor.",
                "Cuando salió el sol, Clara había inventado una canción entera y descubrió que la música vive en todas partes si sabemos escuchar."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_14_q1",
                    prompt = "¿Qué sonido hacían las gotas gruesas sobre el balde metálico?",
                    options = listOf(
                        "Sonaban como un tambor grave.",
                        "Sonaban como una flauta aguda.",
                        "No hacían ningún ruido.",
                        "Sonaban como una campana de escuela."
                    ),
                    correctAnswer = "Sonaban como un tambor grave.",
                    explanation = "En el segundo párrafo Clara comparó las gotas sobre el balde metálico con un tambor grave.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_14_q2",
                    prompt = "¿Con qué acompañó Clara el ritmo de la lluvia?",
                    options = listOf(
                        "Con cucharas de madera, un frasco con arroz y una tapa plástica.",
                        "Con una guitarra eléctrica y un piano.",
                        "Con silbatos de metal.",
                        "Con ollas del comedor."
                    ),
                    correctAnswer = "Con cucharas de madera, un frasco con arroz y una tapa plástica.",
                    explanation = "Clara improvisó instrumentos caseros para acompañar el aguacero desde el corredor.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_15",
            title = "El viaje de la mariposa monarca",
            category = "Animales asombrosos",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "En el jardín de la escuela, Valentina observó una mariposa de alas anaranjadas con bordes negros descansando sobre una flor de algodoncillo.",
                "Su maestra le contó que era una mariposa monarca y que muchas de ellas recorren miles de kilómetros desde el norte del continente hasta los bosques templados de México para pasar el invierno.",
                "Para orientarse durante un viaje tan largo, utilizan la posición del Sol y señales naturales de la Tierra, además de descansar en árboles especiales llamados oyameles.",
                "Desde esa tarde, la clase cuidó las flores nativas del huerto escolar para ofrecer néctar a las pequeñas viajeras."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_15_q1",
                    prompt = "¿Para qué viajan las mariposas monarca hasta los bosques templados de México?",
                    options = listOf(
                        "Para pasar el invierno en un lugar más adecuado.",
                        "Para aprender a nadar en el océano.",
                        "Porque pierden el color de sus alas.",
                        "Para vivir dentro de cuevas oscuras."
                    ),
                    correctAnswer = "Para pasar el invierno en un lugar más adecuado.",
                    explanation = "El segundo párrafo explica que recorren miles de kilómetros hasta esos bosques para pasar el invierno.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_15_q2",
                    prompt = "¿Qué decidió hacer la clase para ayudar a estas mariposas?",
                    options = listOf(
                        "Cuidar las flores nativas del huerto para ofrecerles néctar.",
                        "Atraparlas en frascos de vidrio.",
                        "Cortar todos los árboles del patio.",
                        "Pintar las ventanas de color naranja."
                    ),
                    correctAnswer = "Cuidar las flores nativas del huerto para ofrecerles néctar.",
                    explanation = "Las flores nativas dan alimento y descanso a las mariposas durante su ruta migratoria.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_16",
            title = "Los números en la panadería",
            category = "Vida cotidiana y matemáticas",
            estimatedMinutes = 3,
            level = DifficultyLevel.FACIL,
            paragraphs = listOf(
                "Cada viernes por la tarde, Tomás ayudaba a su tío Bruno en la panadería del barrio a ordenar las bandejas recién horneadas.",
                "Su tío le pidió acomodar 24 bollos dulces en filas iguales sin que sobrara ninguno. Tomás probó hacer 4 filas con 6 bollos en cada una y comprobó que encajaban perfecto.",
                "Luego llegó una vecina buscando media docena de empanadas y dos cuartos de kilo de galletas. Tomás calculó rápido que media docena eran 6 empanadas y dos cuartos formaban medio kilo.",
                "Al cerrar la caja, descubrió que las matemáticas estaban en cada bandeja y hacían el trabajo mucho más ágil."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_16_q1",
                    prompt = "¿Cómo acomodó Tomás los 24 bollos en filas iguales?",
                    options = listOf(
                        "En 4 filas de 6 bollos cada una.",
                        "En 5 filas de 5 bollos.",
                        "En 2 filas de 10 bollos.",
                        "En 3 filas de 7 bollos."
                    ),
                    correctAnswer = "En 4 filas de 6 bollos cada una.",
                    explanation = "Porque 4 × 6 = 24, sin que sobre ningún bollo.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_16_q2",
                    prompt = "¿Cuánto suman dos cuartos de kilo de galletas?",
                    options = listOf(
                        "Medio kilo.",
                        "Dos kilos enteros.",
                        "Un tercio de kilo.",
                        "Cien gramos."
                    ),
                    correctAnswer = "Medio kilo.",
                    explanation = "Dos cuartos (2/4) equivalen exactamente a la mitad (1/2) de un kilo.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_17",
            title = "La carta de los quipus",
            category = "Historia y cultura",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "En el museo regional, Renzo y su hermana Sofía se detuvieron frente a una vitrina llena de cuerdas de colores con pequeños nudos.",
                "La guía explicó que eran quipus, un sistema usado en los Andes por los antiguos incas para llevar cuentas de cosechas, rebaños y mensajes importantes sin usar papel.",
                "Cada color representaba un tipo de información y la posición de los nudos indicaba unidades, decenas y centenas, casi como un ábaco tejido.",
                "Sofía salió fascinada y fabricó un quipu de lana en casa para contar cuántos libros leía durante el mes."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_17_q1",
                    prompt = "¿Para qué utilizaban los quipus los antiguos incas?",
                    options = listOf(
                        "Para llevar cuentas de cosechas, rebaños y mensajes.",
                        "Para pescar en ríos profundos.",
                        "Para tejer sombreros de lluvia.",
                        "Para medir la velocidad del viento."
                    ),
                    correctAnswer = "Para llevar cuentas de cosechas, rebaños y mensajes.",
                    explanation = "El segundo párrafo describe que los quipus servían para registrar cuentas e información importante.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_17_q2",
                    prompt = "¿Qué indicaba la posición de cada nudo?",
                    options = listOf(
                        "Unidades, decenas y centenas.",
                        "El nombre de la montaña más cercana.",
                        "La temperatura del día.",
                        "El precio de la lana."
                    ),
                    correctAnswer = "Unidades, decenas y centenas.",
                    explanation = "La ubicación de los nudos seguía un orden numérico decimal.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_18",
            title = "El misterio de la sombra larga",
            category = "Universo y astronomía",
            estimatedMinutes = 3,
            level = DifficultyLevel.FACIL,
            paragraphs = listOf(
                "A las nueve de la mañana, Luciana midió con tiza la sombra del árbol de su patio y notó que era muy larga y apuntaba hacia el oeste.",
                "Al mediodía volvió a mirar sorprendida: la sombra se había encogido muchísimo y casi quedaba debajo de las ramas.",
                "Su papá le explicó que la Tierra gira sobre su propio eje, por lo que la posición aparente del Sol cambia durante el día y hace variar el tamaño de las sombras.",
                "A las cinco de la tarde la sombra volvió a alargarse, pero hacia el lado contrario, confirmando el reloj natural del cielo."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_18_q1",
                    prompt = "¿Cómo era la sombra del árbol al mediodía?",
                    options = listOf(
                        "Corta y casi debajo de las ramas.",
                        "El doble de larga que en la mañana.",
                        "De color azul brillante.",
                        "Apuntando exactamente igual que a las cinco."
                    ),
                    correctAnswer = "Corta y casi debajo de las ramas.",
                    explanation = "Al mediodía el Sol está más alto sobre nuestras cabezas y proyecta sombras más cortas.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_18_q2",
                    prompt = "¿Por qué cambia la posición aparente del Sol durante el día?",
                    options = listOf(
                        "Porque la Tierra gira sobre su propio eje.",
                        "Porque los árboles caminan lentamente.",
                        "Porque las nubes empujan al Sol.",
                        "Porque la Luna apaga la luz al mediodía."
                    ),
                    correctAnswer = "Porque la Tierra gira sobre su propio eje.",
                    explanation = "El movimiento de rotación de la Tierra produce el cambio aparente del Sol en el cielo.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_19",
            title = "La promesa del huerto escolar",
            category = "Trabajo en equipo",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "Al iniciar el trimestre, quinto grado recibió un rincón abandonado detrás del salón para convertirlo en un huerto de tomates y albahaca.",
                "Al principio todos querían regar al mismo tiempo y las plantas recibían demasiada agua. La profesora sugirió repartir turnos semanales en un cartel visible.",
                "Un equipo quitaba las malezas, otro preparaba el abono con cáscaras de frutas y otro anotaba en un cuaderno cuántos centímetros crecía cada tallo.",
                "Dos meses después cosecharon tomates brillantes y organizaron una degustación para toda la escuela."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_19_q1",
                    prompt = "¿Qué problema tuvieron al principio en el huerto?",
                    options = listOf(
                        "Todos querían regar a la vez y daban demasiada agua.",
                        "Nadie encontraba las semillas de tomate.",
                        "Las macetas eran de metal.",
                        "No había luz solar en todo el patio."
                    ),
                    correctAnswer = "Todos querían regar a la vez y daban demasiada agua.",
                    explanation = "El exceso de riego ocurrió antes de organizarse con turnos semanales.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_19_q2",
                    prompt = "¿Cómo resolvieron el desorden?",
                    options = listOf(
                        "Repartieron turnos y tareas específicas entre equipos.",
                        "Cerraron el huerto durante todo el año.",
                        "Compraron tomates en el mercado.",
                        "Dejaron que lloviera sin cuidar las plantas."
                    ),
                    correctAnswer = "Repartieron turnos y tareas específicas entre equipos.",
                    explanation = "Al coordinarse por turnos, cada tarea se cumplió en el momento justo.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_20",
            title = "El delfín que hablaba con silbidos",
            category = "Animales asombrosos",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "Durante un paseo en lancha por la bahía, Julián vio un grupo de delfines saltando junto a la proa como si saludaran.",
                "La bióloga marina a bordo les explicó que los delfines no tienen cuerdas vocales como nosotros, pero producen chasquidos y silbidos únicos mediante sacos de aire cerca del espiráculo.",
                "Cada delfín desarrolla su propio silbido especial, parecido a un nombre propio, para llamar a su madre o avisar a su grupo cuando encuentra alimento.",
                "Julián guardó silencio para escuchar el agua y comprendió cuánto lenguaje existe bajo las olas."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_20_q1",
                    prompt = "¿Para qué le sirve a cada delfín su silbido especial?",
                    options = listOf(
                        "Funciona como un nombre propio para identificarse y comunicarse.",
                        "Para cambiar el color de sus aletas.",
                        "Para dormir sobre la arena.",
                        "Para asustar a las gaviotas del puerto."
                    ),
                    correctAnswer = "Funciona como un nombre propio para identificarse y comunicarse.",
                    explanation = "El tercer párrafo compara el silbido único de cada delfín con un nombre propio.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_20_q2",
                    prompt = "¿Cómo producen los sonidos si no tienen cuerdas vocales como los humanos?",
                    options = listOf(
                        "Mediante chasquidos y silbidos en sacos de aire cerca del espiráculo.",
                        "Golpeando piedras en el fondo marino.",
                        "Agitando las escamas de su espalda.",
                        "Soplando burbujas con la cola."
                    ),
                    correctAnswer = "Mediante chasquidos y silbidos en sacos de aire cerca del espiráculo.",
                    explanation = "La bióloga explicó que utilizan sacos de aire cercanos a su espiráculo.",
                    relatedParagraphIndex = 1
                )
            )
        ),
        StoryItem(
            id = "story_21",
            title = "La botella que volvió a nacer",
            category = "Medioambiente",
            estimatedMinutes = 3,
            level = DifficultyLevel.FACIL,
            paragraphs = listOf(
                "Después de un día de campo, Paula guardó las botellas plásticas limpias en una bolsa aparte mientras sus amigos las dejaban cerca de los restos de comida.",
                "Al llegar a la ciudad, las llevó al contenedor amarillo de reciclaje y preguntó a su mamá adónde iban después.",
                "Juntas vieron un video educativo que mostraba cómo el plástico limpio se tritura en pequeños trozos, se lava y se transforma en fibras para mochilas, bancas de parque o nuevas botellas.",
                "Desde entonces Paula separa siempre los envases limpios y secos para darles una segunda vida."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_21_q1",
                    prompt = "¿Por qué es importante guardar limpias y secas las botellas para reciclar?",
                    options = listOf(
                        "Porque facilita su transformación en nuevos objetos útiles.",
                        "Porque así pesan el triple.",
                        "Para poder usarlas como pelotas de tenis.",
                        "Para que cambien de color en la bolsa."
                    ),
                    correctAnswer = "Porque facilita su transformación en nuevos objetos útiles.",
                    explanation = "El plástico limpio y separado puede triturarse y reutilizarse en mochilas, bancas o nuevos envases.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_21_q2",
                    prompt = "¿En qué objeto mencionado en el cuento puede convertirse el plástico reciclado?",
                    options = listOf(
                        "En fibras para mochilas o bancas de parque.",
                        "En manzanas frescas.",
                        "En hojas de árboles reales.",
                        "En cuadernos de vidrio."
                    ),
                    correctAnswer = "En fibras para mochilas o bancas de parque.",
                    explanation = "El tercer párrafo menciona mochilas, bancas de parque y nuevas botellas.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_22",
            title = "El secreto de los volcanes dormidos",
            category = "Ciencia y curiosidad",
            estimatedMinutes = 4,
            level = DifficultyLevel.AVANZADO,
            paragraphs = listOf(
                "En una caminata con sus abuelos, Daniela vio a lo lejos una montaña con forma de cono casi perfecto cubierta de nieve en la cima.",
                "Su abuelo le contó que era un volcán inactivo desde hacía siglos y le explicó que bajo la corteza terrestre existe roca fundida llamada magma debido a las altas temperaturas del interior del planeta.",
                "Cuando el magma logra subir por grietas hasta la superficie se llama lava, y al enfriarse forma nuevas rocas y suelos muy fértiles para los cultivos.",
                "Daniela anotó en su cuaderno la diferencia entre magma y lava, admirando cómo la Tierra cambia lentamente con el paso del tiempo."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_22_q1",
                    prompt = "¿Cuál es la diferencia entre magma y lava?",
                    options = listOf(
                        "El magma está bajo la corteza terrestre y se llama lava cuando sale a la superficie.",
                        "El magma es agua fría y la lava es hielo.",
                        "La lava está en el espacio y el magma en los ríos.",
                        "No hay ninguna diferencia; son piedras de mármol."
                    ),
                    correctAnswer = "El magma está bajo la corteza terrestre y se llama lava cuando sale a la superficie.",
                    explanation = "En el segundo y tercer párrafo se distingue entre el magma subterráneo y la lava en la superficie.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_22_q2",
                    prompt = "¿Qué beneficio dejan las rocas volcánicas al enfriarse con los años?",
                    options = listOf(
                        "Forman suelos muy fértiles para los cultivos.",
                        "Hacen que llueva todo el invierno.",
                        "Impiden que crezcan los árboles.",
                        "Vuelven salada el agua dulce."
                    ),
                    correctAnswer = "Forman suelos muy fértiles para los cultivos.",
                    explanation = "Los minerales volcánicos enriquecen el suelo agrícola.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_23",
            title = "El préstamo del lápiz verde",
            category = "Amistad y honestidad",
            estimatedMinutes = 2,
            level = DifficultyLevel.FACIL,
            paragraphs = listOf(
                "Durante la clase de arte, Bruno se dio cuenta de que olvidó su lápiz verde justo cuando necesitaba pintar la copa de un árbol.",
                "Su compañera Inés le prestó el suyo sin dudarlo, pidiéndole únicamente que lo cuidara porque era de su caja nueva.",
                "Al terminar el dibujo, a Bruno se le rompió la punta sin querer. Aunque sintió un poco de vergüenza, le sacó punta con cuidado, pidió disculpas y se lo devolvió limpio.",
                "Inés sonrió tranquila, porque valoró más la sinceridad de Bruno que una punta perfecta."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_23_q1",
                    prompt = "¿Qué hizo Bruno cuando se rompió la punta del lápiz prestado?",
                    options = listOf(
                        "Le sacó punta con cuidado, pidió disculpas y lo devolvió.",
                        "Lo escondió debajo de la mochila.",
                        "Dijo que se había perdido en el recreo.",
                        "Pintó toda la hoja de negro."
                    ),
                    correctAnswer = "Le sacó punta con cuidado, pidió disculpas y lo devolvió.",
                    explanation = "Bruno asumió lo ocurrido con respeto y honestidad.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_23_q2",
                    prompt = "¿Cómo reaccionó Inés ante la sinceridad de Bruno?",
                    options = listOf(
                        "Sonrió tranquila y valoró su honestidad.",
                        "Se enojó durante toda la semana.",
                        "Tiró el dibujo a la basura.",
                        "Le prohibió volver a dibujar."
                    ),
                    correctAnswer = "Sonrió tranquila y valoró su honestidad.",
                    explanation = "El cuarto párrafo muestra que la sinceridad fortaleció la confianza entre amigos.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_24",
            title = "La bicicleta sin rueditas",
            category = "Familia y paciencia",
            estimatedMinutes = 3,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "A los nueve años, Emilia decidió que quería aprender a andar en bicicleta sin rueditas de apoyo antes de las vacaciones.",
                "El primer día avanzó apenas tres metros y apoyó los pies en el suelo por miedo a tambalear. Su hermano mayor la animó a mirar hacia adelante en lugar de mirar la rueda.",
                "Cada tarde practicaron quince minutos en la pista del parque, primero en línea recta y luego haciendo curvas amplias y suaves.",
                "Al quinto día, Emilia dio una vuelta completa sin soltar una sonrisa y entendió que la constancia vence cualquier tropiezo inicial."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_24_q1",
                    prompt = "¿Qué consejo útil le dio su hermano mayor?",
                    options = listOf(
                        "Mirar hacia adelante en lugar de mirar la rueda.",
                        "Cerrar los ojos para no sentir miedo.",
                        "Pedalear solo hacia atrás.",
                        "Bajar una colina empinada el primer día."
                    ),
                    correctAnswer = "Mirar hacia adelante en lugar de mirar la rueda.",
                    explanation = "Mirar hacia adelante ayuda a mantener el equilibrio al conducir.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_24_q2",
                    prompt = "¿Qué demostró la experiencia de Emilia?",
                    options = listOf(
                        "Que practicar con constancia cada día permite superar los miedos.",
                        "Que si no sale el primer día es mejor rendirse.",
                        "Que las bicicletas solo sirven en verano.",
                        "Que nadie necesita aprender a frenar."
                    ),
                    correctAnswer = "Que practicar con constancia cada día permite superar los miedos.",
                    explanation = "Con quince minutos diarios de práctica progresiva logró dar la vuelta completa.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_25",
            title = "El telescopio de la azotea",
            category = "Universo y astronomía",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "El club de astronomía del barrio invitó a las familias a observar la Luna creciente desde una azotea iluminada solo por linternas rojas.",
                "Al acercarse al ocular del telescopio, Esperanza vio por primera vez los cráteres redondos de la superficie lunar y sus largas sombras oscuras.",
                "La profesora explicó que las linternas rojas permiten ver dónde caminamos sin cerrar las pupilas de los ojos, conservando la visión nocturna.",
                "Antes de bajar, apuntaron hacia Júpiter y distinguieron cuatro puntitos alineados: sus lunas más grandes brillando como pequeñas perlas."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_25_q1",
                    prompt = "¿Por qué usaban linternas de luz roja en la azotea?",
                    options = listOf(
                        "Para no perder la visión nocturna mientras caminaban.",
                        "Porque se habían terminado las pilas blancas.",
                        "Para atraer luciérnagas al telescopio.",
                        "Para pintar la Luna de color rojo."
                    ),
                    correctAnswer = "Para no perder la visión nocturna mientras caminaban.",
                    explanation = "El tercer párrafo explica que la luz roja ayuda a conservar las pupilas adaptadas a la oscuridad.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_25_q2",
                    prompt = "¿Qué observaron alrededor de Júpiter?",
                    options = listOf(
                        "Cuatro puntitos alineados que eran sus lunas más grandes.",
                        "Un puente gigante de colores.",
                        "Tres cohetes estacionados.",
                        "Las nubes del planeta Marte."
                    ),
                    correctAnswer = "Cuatro puntitos alineados que eran sus lunas más grandes.",
                    explanation = "Esas cuatro lunas galileanas pueden verse alineadas con un telescopio pequeño.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_26",
            title = "Las hormigas arquitectas",
            category = "Animales asombrosos",
            estimatedMinutes = 3,
            level = DifficultyLevel.FACIL,
            paragraphs = listOf(
                "Sentada en el jardín, Valeria observó una larga fila de hormigas que cargaban pequeños pedacitos de hojas verdes muchas veces más grandes que su propio cuerpo.",
                "Todas seguían el mismo camino invisible alrededor de una piedra, sin chocar ni perder la dirección hacia la entrada del hormiguero.",
                "Su tía bióloga le contó que dejan rastros de olor llamados feromonas para guiar a sus compañeras hasta el alimento y que cultivan un hongo especial bajo tierra usando esas hojas.",
                "Valeria comprendió que incluso los animales diminutos organizan ciudades subterráneas sorprendentes."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_26_q1",
                    prompt = "¿Cómo logran las hormigas seguir el mismo camino sin perderse?",
                    options = listOf(
                        "Dejan rastros de olor llamados feromonas.",
                        "Usan mapas dibujados en hojas secas.",
                        "Siguen la luz de las farolas de la calle.",
                        "Escuchan campanas subterráneas."
                    ),
                    correctAnswer = "Dejan rastros de olor llamados feromonas.",
                    explanation = "En el tercer párrafo su tía explica que las feromonas guían a toda la fila.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_26_q2",
                    prompt = "¿Para qué llevan las hojas dentro del hormiguero?",
                    options = listOf(
                        "Para cultivar un hongo especial bajo tierra que les sirve de alimento.",
                        "Para hacerse paraguas cuando llueve.",
                        "Para pintar las paredes de verde.",
                        "Para construir barcos de hojas."
                    ),
                    correctAnswer = "Para cultivar un hongo especial bajo tierra que les sirve de alimento.",
                    explanation = "Las hormigas cortadoras de hojas cultivan hongos subterráneos con el material vegetal.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_27",
            title = "El mural de los sueños",
            category = "Arte y música",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "La pared gris de la biblioteca vecinal llevaba años manchada, hasta que un grupo de niñas, niños y artistas locales decidió transformarla en un mural comunitario.",
                "Primero limpiaron el muro, aplicaron pintura blanca de base y dibujaron con carbón un gran árbol cuyas ramas sostenían libros abiertos, planetas y pájaros.",
                "Cada participante eligió una zona para rellenar con brochas y colores alegres: turquesa para el cielo, amarillo cálido para las estrellas y violeta para los cerros.",
                "Al terminar la jornada, todos firmaron en una esquina y el lugar se convirtió en el rincón favorito del barrio para reunirse a leer."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_27_q1",
                    prompt = "¿Qué hicieron antes de pintar los colores del mural?",
                    options = listOf(
                        "Limpiaron el muro, aplicaron pintura blanca y dibujaron el boceto con carbón.",
                        "Pegaron carteles de papel periódico.",
                        "Pintaron directamente sobre el polvo.",
                        "Colocaron ladrillos nuevos."
                    ),
                    correctAnswer = "Limpiaron el muro, aplicaron pintura blanca y dibujaron el boceto con carbón.",
                    explanation = "El segundo párrafo describe la preparación ordenada del muro.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_27_q2",
                    prompt = "¿Qué sostenían las ramas del gran árbol dibujado?",
                    options = listOf(
                        "Libros abiertos, planetas y pájaros.",
                        "Carros y semáforos.",
                        "Relojes despertadores.",
                        "Sombrillas de playa."
                    ),
                    correctAnswer = "Libros abiertos, planetas y pájaros.",
                    explanation = "El diseño unió lectura, universo y naturaleza en una sola imagen.",
                    relatedParagraphIndex = 1
                )
            )
        ),
        StoryItem(
            id = "story_28",
            title = "La brújula del bosque de niebla",
            category = "Naturaleza",
            estimatedMinutes = 5,
            level = DifficultyLevel.AVANZADO,
            paragraphs = listOf(
                "Durante una caminata guiada por un bosque húmedo de montaña, la neblina bajó suavemente y cubrió las copas de los árboles.",
                "El guardaparque sacó un mapa topográfico y una brújula de mano, mostrando cómo alinear la flecha roja con el norte magnético para confirmar el sendero de regreso.",
                "También pidió a los visitantes observar el musgo en los troncos y respetar siempre las estacas señalizadas para no pisar helechos jóvenes.",
                "Al llegar al refugio, el grupo tomó chocolate caliente sabiendo que la preparación y el respeto al entorno hacen segura cualquier aventura."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_28_q1",
                    prompt = "¿Qué herramientas usó el guardaparque para confirmar el camino entre la niebla?",
                    options = listOf(
                        "Un mapa topográfico y una brújula de mano.",
                        "Una lupa y un silbato.",
                        "Un termómetro de cocina.",
                        "Unas gafas de buceo."
                    ),
                    correctAnswer = "Un mapa topográfico y una brújula de mano.",
                    explanation = "El segundo párrafo explica cómo alineó la brújula con el mapa.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_28_q2",
                    prompt = "¿Por qué pidió respetar las estacas señalizadas?",
                    options = listOf(
                        "Para no pisar helechos jóvenes y mantener el sendero seguro.",
                        "Para hacer una fogata en medio del camino.",
                        "Porque estaban pintadas con tinta fresca.",
                        "Para contar cuántos árboles había."
                    ),
                    correctAnswer = "Para no pisar helechos jóvenes y mantener el sendero seguro.",
                    explanation = "Caminar dentro del sendero protege la vegetación delicada del bosque.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_29",
            title = "El diccionario de la bisabuela",
            category = "Amor por la lectura",
            estimatedMinutes = 3,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "En un baúl de madera olorosa, Gabriel encontró un diccionario antiguo con cubiertas gastadas que perteneció a su bisabuela cuando iba a la escuela.",
                "Al abrirlo, vio pequeñas notas escritas a lápiz junto a palabras como «resiliencia», «alborada» y «solidaridad».",
                "Su mamá le contó que la bisabuela anotaba cada palabra nueva que aprendía y la usaba en una oración durante la cena familiar.",
                "Gabriel decidió abrir un cuaderno propio para coleccionar palabras hermosas y estrenar una cada día con su familia."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_29_q1",
                    prompt = "¿Qué hacía la bisabuela con cada palabra nueva que aprendía?",
                    options = listOf(
                        "La anotaba y la usaba en una oración durante la cena familiar.",
                        "La recortaba con tijeras del diccionario.",
                        "La guardaba en secreto sin decirla a nadie.",
                        "La traducía a diez idiomas."
                    ),
                    correctAnswer = "La anotaba y la usaba en una oración durante la cena familiar.",
                    explanation = "El tercer párrafo cuenta esta bonita costumbre familiar para ampliar el vocabulario.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_29_q2",
                    prompt = "¿Qué decidió hacer Gabriel al descubrir esa historia?",
                    options = listOf(
                        "Crear un cuaderno propio para coleccionar palabras nuevas.",
                        "Guardar el diccionario otra vez bajo llave.",
                        "Dejar de leer libros difíciles.",
                        "Vender el baúl de madera."
                    ),
                    correctAnswer = "Crear un cuaderno propio para coleccionar palabras nuevas.",
                    explanation = "Gabriel continuó la tradición de su bisabuela con un cuaderno personal.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_30",
            title = "La alcancía de los tres frascos",
            category = "Vida cotidiana y matemáticas",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "Cuando Esperanza recibió una propina por ayudar a ordenar libros en casa de su tía, quiso comprar inmediatamente un juego de marcadores brillantes.",
                "Su papá le propuso dividir el dinero en tres frascos transparentes: uno para ahorrar a largo plazo, otro para gustos cercanos y otro para compartir en un detalle solidario.",
                "Esperanza calculó que si repartía 30 monedas colocando 15 en ahorro, 10 en gustos y 5 en compartir, pronto alcanzaría unos marcadores mejores sin gastar todo de golpe.",
                "Dos meses después tenía el juego completo y también colaboró con cuadernos para una colecta escolar."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_30_q1",
                    prompt = "¿Cuáles eran los tres propósitos de los frascos?",
                    options = listOf(
                        "Ahorrar, gustos cercanos y compartir.",
                        "Comprar dulces, perder monedas y olvidar el resto.",
                        "Guardar botones, piedras y llaves.",
                        "Pagar boletos de avión."
                    ),
                    correctAnswer = "Ahorrar, gustos cercanos y compartir.",
                    explanation = "El segundo párrafo presenta los tres frascos de educación financiera sencilla.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_30_q2",
                    prompt = "Si colocó 15 en ahorro y 10 en gustos de 30 monedas, ¿cuántas dejó para compartir?",
                    options = listOf("5 monedas.", "10 monedas.", "20 monedas.", "2 monedas."),
                    correctAnswer = "5 monedas.",
                    explanation = "30 - 15 - 10 = 5 monedas destinadas al frasco de compartir.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_31",
            title = "El puente invisible de los puentes romanos",
            category = "Historia y cultura",
            estimatedMinutes = 4,
            level = DifficultyLevel.AVANZADO,
            paragraphs = listOf(
                "Al ver una fotografía de un puente de piedra con varios arcos semicirculares que sigue en pie después de casi dos mil años, Leo preguntó cómo resistía tanto peso.",
                "Su profesor dibujó un arco en el pizarrón y mostró cómo las piedras en forma de cuña empujan el peso hacia los lados y hacia las bases sólidas, en lugar de caer hacia abajo.",
                "Para comprobarlo, armaron un arco sencillo con bloques de madera sobre una mesa y notaron que al colocar la pieza central llamada piedra clave todo quedaba firme.",
                "Leo miró sus dibujos y comprendió que la geometría es la aliada secreta de los grandes constructores."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_31_q1",
                    prompt = "¿Cómo se llama la pieza central que asegura un arco de piedra?",
                    options = listOf("Piedra clave.", "Piedra voladora.", "Ladrillo blando.", "Viga de vidrio."),
                    correctAnswer = "Piedra clave.",
                    explanation = "El tercer párrafo explica que la piedra clave cierra el arco y distribuye las fuerzas.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_31_q2",
                    prompt = "¿Hacia dónde reparten el peso las piedras del arco?",
                    options = listOf(
                        "Hacia los lados y hacia las bases sólidas.",
                        "Hacia arriba, flotando en el aire.",
                        "Únicamente hacia el agua del río.",
                        "No soportan ningún peso."
                    ),
                    correctAnswer = "Hacia los lados y hacia las bases sólidas.",
                    explanation = "La forma de cuña transfiere las cargas lateralmente hacia los pilares.",
                    relatedParagraphIndex = 1
                )
            )
        ),
        StoryItem(
            id = "story_32",
            title = "Las nubes que traen mensajes",
            category = "Naturaleza",
            estimatedMinutes = 3,
            level = DifficultyLevel.FACIL,
            paragraphs = listOf(
                "Acostados sobre una manta en el pasto, Joaquín y su hermana miraban el cielo buscando figuras entre las nubes.",
                "Su mamá se acercó y les enseñó que cada tipo de nube da pistas del clima: las altas y delgadas como plumas se llaman cirros y suelen anunciar días tranquilos o cambios lejanos.",
                "Las blancas y esponjosas como algodón son los cúmulos, típicas de tardes soleadas; cuando crecen enormes y oscuras se transforman en cumulonimbos que traen lluvia y truenos.",
                "Desde esa tarde, observar el cielo antes de salir en bicicleta se volvió un juego científico para ambos."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_32_q1",
                    prompt = "¿Qué tipo de nube se ve blanca y esponjosa como algodón?",
                    options = listOf("Los cúmulos.", "Los cirros.", "La niebla marina.", "El granizo."),
                    correctAnswer = "Los cúmulos.",
                    explanation = "El tercer párrafo describe los cúmulos como nubes blancas y esponjosas.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_32_q2",
                    prompt = "¿Qué suelen traer los grandes cumulonimbos oscuros?",
                    options = listOf(
                        "Lluvia y truenos.",
                        "Calor seco sin viento.",
                        "Estrellas fugaces.",
                        "Nieve en el desierto solamente."
                    ),
                    correctAnswer = "Lluvia y truenos.",
                    explanation = "Los cumulonimbos son nubes de desarrollo vertical asociadas a tormentas y lluvia.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_33",
            title = "La receta de la levadura despierta",
            category = "Ciencia y curiosidad",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "Mientras amasaban pan casero un domingo, Andrés notó que la masa pequeña había duplicado su tamaño después de reposar cubierta con un paño.",
                "Su papá le mostró el sobrecito de levadura y le explicó que contiene microorganismos vivos diminutos llamados hongos microscópicos.",
                "Cuando la levadura se mezcla con agua tibia y un poco de azúcar o harina, se alimenta y libera burbujas de un gas llamado dióxido de carbono, que quedan atrapadas en la masa y la hacen esponjosa.",
                "Al sacar los panes dorados del horno, Andrés probó una rebanada y descubrió que la cocina también es un laboratorio delicioso."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_33_q1",
                    prompt = "¿Por qué creció el tamaño de la masa mientras reposaba?",
                    options = listOf(
                        "Porque la levadura liberó burbujas de gas que quedaron atrapadas dentro.",
                        "Porque agregaron diez litros de agua helada.",
                        "Porque el paño la estiró hacia arriba.",
                        "Porque el plato era mágico."
                    ),
                    correctAnswer = "Porque la levadura liberó burbujas de gas que quedaron atrapadas dentro.",
                    explanation = "La fermentación de la levadura produce dióxido de carbono que esponja la masa.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_33_q2",
                    prompt = "¿Qué tipo de seres vivos forman la levadura?",
                    options = listOf(
                        "Hongos microscópicos.",
                        "Insectos diminutos con alas.",
                        "Semillas de girasol molidas.",
                        "Cristales de sal marina."
                    ),
                    correctAnswer = "Hongos microscópicos.",
                    explanation = "El segundo párrafo explica que la levadura está formada por hongos microscópicos.",
                    relatedParagraphIndex = 1
                )
            )
        ),
        StoryItem(
            id = "story_34",
            title = "El turno en el columpio",
            category = "Empatía y responsabilidad",
            estimatedMinutes = 2,
            level = DifficultyLevel.FACIL,
            paragraphs = listOf(
                "En el parque solo quedaba un columpio libre y dos niñas pequeñas miraban con ilusión desde la fila mientras Nicolás se balanceaba alto.",
                "Nicolás recordó que llevaba casi diez minutos jugando y propuso contar veinte impulsos más para ceder su lugar con alegría.",
                "Al bajar, una de las niñas le dio las gracias y le invitó luego a jugar a las carreras alrededor de la fuente.",
                "Compartir el turno hizo que todos disfrutaran el parque sin discusiones ni caras largas."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_34_q1",
                    prompt = "¿Qué decidió hacer Nicolás al ver a las niñas esperando?",
                    options = listOf(
                        "Contó veinte impulsos más y cedió el columpio.",
                        "Se quedó sentado otra hora completa.",
                        "Se llevó el columpio a su casa.",
                        "Fingió no ver a nadie."
                    ),
                    correctAnswer = "Contó veinte impulsos más y cedió el columpio.",
                    explanation = "Nicolás puso un límite justo y compartió el juego amablemente.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_34_q2",
                    prompt = "¿Qué ocurrió después de compartir el turno?",
                    options = listOf(
                        "Jugaron juntos a las carreras y todos disfrutaron el parque.",
                        "Se apagaron las luces del parque.",
                        "Nadie volvió a columpiarse.",
                        "Empezaron a discutir."
                    ),
                    correctAnswer = "Jugaron juntos a las carreras y todos disfrutaron el parque.",
                    explanation = "El gesto amable abrió paso a un nuevo juego compartido.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_35",
            title = "La isla de los libros flotantes",
            category = "Aventuras e imaginación",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "Una noche de lluvia tranquila, Esperanza imaginó que su cama se transformaba en una balsa de madera navegando hacia una isla hecha de páginas y mapas antiguos.",
                "En la orilla la esperaba un búho con anteojos redondos que cuidaba una biblioteca al aire libre donde cada libro abría puertas a selvas, desiertos o estrellas.",
                "Para cruzar el puente hacia la biblioteca, debía responder un acertijo sencillo sobre respeto, curiosidad y gratitud.",
                "Al despertar por la mañana, corrió a escribir la aventura en su libreta para inventar nuevos capítulos después de clases."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_35_q1",
                    prompt = "¿Qué cuidaba el búho de anteojos redondos en la isla?",
                    options = listOf(
                        "Una biblioteca al aire libre.",
                        "Una estación de trenes.",
                        "Un faro de plástico.",
                        "Una tienda de zapatos."
                    ),
                    correctAnswer = "Una biblioteca al aire libre.",
                    explanation = "En el segundo párrafo el búho cuidaba una biblioteca mágica al aire libre.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_35_q2",
                    prompt = "¿Qué hizo Esperanza al despertar por la mañana?",
                    options = listOf(
                        "Escribió la aventura en su libreta para continuarla.",
                        "Olvidó por completo el sueño.",
                        "Guardó su libreta debajo del colchón.",
                        "Salió a buscar un barco de verdad."
                    ),
                    correctAnswer = "Escribió la aventura en su libreta para continuarla.",
                    explanation = "El cuarto párrafo muestra cómo convirtió su imaginación en escritura creativa.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_36",
            title = "El sonido de las Ballenas",
            category = "Animales asombrosos",
            estimatedMinutes = 4,
            level = DifficultyLevel.AVANZADO,
            paragraphs = listOf(
                "En una exposición sobre océanos, Valeria escuchó con auriculares una grabación real de cantos de ballenas jorobadas.",
                "Le sorprendió descubrir que esos sonidos graves y melodiosos viajan muchísimos kilómetros bajo el mar porque el sonido se desplaza más rápido y más lejos en el agua que en el aire.",
                "Los científicos estudiaron estos cantos y notaron que los grupos de ballenas comparten melodías que cambian poco a poco cada temporada.",
                "Valeria comprendió la importancia de mantener los mares silenciosos y limpios para no interrumpir la comunicación de estos gigantes amables."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_36_q1",
                    prompt = "¿Por qué el canto de las ballenas llega tan lejos en el océano?",
                    options = listOf(
                        "Porque el sonido viaja más rápido y más lejos en el agua que en el aire.",
                        "Porque las ballenas usan megáfonos de metal.",
                        "Porque el agua no deja pasar ningún eco.",
                        "Porque cantan solo cuando salen a la playa."
                    ),
                    correctAnswer = "Porque el sonido viaja más rápido y más lejos en el agua que en el aire.",
                    explanation = "El segundo párrafo explica esa propiedad física del sonido en medios líquidos.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_36_q2",
                    prompt = "¿Por qué debemos evitar la contaminación sonora y plástica en los mares?",
                    options = listOf(
                        "Para no interrumpir la comunicación y la vida de los animales marinos.",
                        "Para que los barcos vayan más lento.",
                        "Para que el agua cambie a color morado.",
                        "Porque las ballenas prefieren los ríos."
                    ),
                    correctAnswer = "Para no interrumpir la comunicación y la vida de los animales marinos.",
                    explanation = "Proteger el océano permite a las especies marinas orientarse y comunicarse.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_37",
            title = "La caja de herramientas de mamá",
            category = "Familia y paciencia",
            estimatedMinutes = 3,
            level = DifficultyLevel.FACIL,
            paragraphs = listOf(
                "Cuando una bisagra de la puerta del mueble empezó a rechinar y a aflojarse, la mamá de Camila abrió su caja azul de herramientas.",
                "Le pidió a Camila que le pasara el destornillador de estrella y un poco de aceite para bisagras, explicándole el nombre y el uso de cada pieza.",
                "Con dos vueltas suaves del tornillo y una gotita de aceite, la puerta volvió a abrirse sin ningún ruido.",
                "Camila se sintió muy orgullosa de aprender a reparar objetos en casa en vez de tirarlos cuando se aflojan."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_37_q1",
                    prompt = "¿Qué herramientas usaron para arreglar la puerta del mueble?",
                    options = listOf(
                        "Un destornillador de estrella y una gotita de aceite.",
                        "Un martillo gigante y pintura roja.",
                        "Tijeras escolares y cinta adhesiva.",
                        "Una regla de plástico y goma de borrar."
                    ),
                    correctAnswer = "Un destornillador de estrella y una gotita de aceite.",
                    explanation = "El segundo párrafo menciona el destornillador de estrella y el aceite para bisagras.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_37_q2",
                    prompt = "¿Qué aprendió Camila con esta experiencia?",
                    options = listOf(
                        "Que reparar las cosas en casa es útil y evita desperdicios.",
                        "Que solo los carpinteros pueden apretar un tornillo.",
                        "Que los muebles viejos deben tirarse de inmediato.",
                        "Que el aceite sirve para pintar paredes."
                    ),
                    correctAnswer = "Que reparar las cosas en casa es útil y evita desperdicios.",
                    explanation = "Aprender reparaciones sencillas fomenta la autonomía y el cuidado de las cosas.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_38",
            title = "El jardín de los girasoles matemáticos",
            category = "Naturaleza",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "En el jardín botánico, la guía mostró a un grupo de estudiantes el centro de un girasol grande repleto de semillas ordenadas en espirales perfectas.",
                "Les pidió contar cuántas espirales giraban hacia la derecha y cuántas hacia la izquierda, y todos se asombraron al ver números repetidos en muchas plantas: 21, 34 o 55.",
                "Ese orden natural permite que cada semilla reciba el máximo espacio y luz posible sin aplastarse con las vecinas.",
                "Al volver a la escuela, todos miraron piñas de pino y margaritas buscando las mismas espirales escondidas en la naturaleza."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_38_q1",
                    prompt = "¿Por qué crecen en espirales las semillas del girasol?",
                    options = listOf(
                        "Para aprovechar mejor el espacio y recibir más luz sin amontonarse.",
                        "Para confundir a las abejas.",
                        "Porque el viento las empuja en círculos.",
                        "Porque el tallo gira como un reloj."
                    ),
                    correctAnswer = "Para aprovechar mejor el espacio y recibir más luz sin amontonarse.",
                    explanation = "El tercer párrafo explica la ventaja de esa distribución geométrica.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_38_q2",
                    prompt = "¿En qué otros elementos naturales buscaron espirales al regresar?",
                    options = listOf(
                        "En piñas de pino y margaritas.",
                        "En piedras planas del río.",
                        "En nubes de lluvia.",
                        "En cuadernos cuadriculados."
                    ),
                    correctAnswer = "En piñas de pino y margaritas.",
                    explanation = "La sucesión natural de espirales también aparece en piñas y otras flores.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_39",
            title = "El festival de la guitarra criolla",
            category = "Arte y música",
            estimatedMinutes = 3,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "Sebastián llevaba tres meses practicando tres acordes sencillos en la guitarra de su tío, pero le daba pena tocar delante del público en la peña escolar.",
                "El día de la presentación le temblaron un poco los dedos al subir al escenario. Su profesora se sentó a su lado y marcó el compás con palmas suaves.",
                "Al terminar la primera estrofa, varios compañeros acompañaron cantando el estribillo, y Sebastián sintió que el miedo se convertía en alegría.",
                "Comprendió que equivocarse en una nota no arruina la música cuando se toca con corazón."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_39_q1",
                    prompt = "¿Quién ayudó a Sebastián a tomar confianza en el escenario?",
                    options = listOf(
                        "Su profesora marcando el compás y sus compañeros cantando.",
                        "Un micrófono que cantaba solo.",
                        "El conserje apagando las luces.",
                        "Nadie lo escuchó ese día."
                    ),
                    correctAnswer = "Su profesora marcando el compás y sus compañeros cantando.",
                    explanation = "El apoyo del grupo transformó los nervios en alegría.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_39_q2",
                    prompt = "¿Qué comprendió Sebastián después de tocar?",
                    options = listOf(
                        "Que una pequeña falla no arruina la música si se toca con entusiasmo.",
                        "Que solo los adultos pueden subir a un escenario.",
                        "Que hay que tocar sin ensayar antes.",
                        "Que las guitarras solo tienen tres cuerdas."
                    ),
                    correctAnswer = "Que una pequeña falla no arruina la música si se toca con entusiasmo.",
                    explanation = "El cuarto párrafo resume esa lección de confianza.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_40",
            title = "El misterio del agua que desaparece",
            category = "Ciencia y curiosidad",
            estimatedMinutes = 3,
            level = DifficultyLevel.FACIL,
            paragraphs = listOf(
                "Al mediodía, Renata dibujó con un pincel mojado una estrella gigante de agua sobre las baldosas tibias del patio.",
                "Entró cinco minutos a buscar a su hermano para enseñársela, pero al regresar la estrella casi había desaparecido sin dejar rastro.",
                "Su hermano le explicó que el calor del sol y la baldosa tibia habían transformado el agua líquida en vapor invisible que subió al aire mediante la evaporación.",
                "Luego probaron pintar otra estrella a la sombra y comprobaron que tardaba mucho más en desaparecer."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_40_q1",
                    prompt = "¿Cómo se llama el proceso por el que el agua líquida se vuelve vapor invisible?",
                    options = listOf("Evaporación.", "Congelación.", "Fusión.", "Granizo."),
                    correctAnswer = "Evaporación.",
                    explanation = "El calor del sol aceleró la evaporación del agua en las baldosas.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_40_q2",
                    prompt = "¿Qué pasó cuando pintaron la segunda estrella a la sombra?",
                    options = listOf(
                        "Tardó mucho más tiempo en desaparecer.",
                        "Se convirtió en hielo azul al instante.",
                        "Desapareció más rápido que al sol.",
                        "Cambió de forma a un círculo."
                    ),
                    correctAnswer = "Tardó mucho más tiempo en desaparecer.",
                    explanation = "Con menos calor en la sombra, la evaporación ocurre más lentamente.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_41",
            title = "La ruta del cacao antiguo",
            category = "Historia y cultura",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "En la feria cultural de su colegio, Mariana preparó un puesto sobre el cacao, un árbol originario de América tropical cuyos frutos crecen pegados al tronco.",
                "Explicó a los visitantes que hace cientos de años los pueblos mayas y aztecas apreciaban tanto sus semillas que hasta las usaban como moneda de intercambio.",
                "Con ellas preparaban una bebida espumosa sin azúcar, mezclada a veces con vainilla y especias, reservada para celebraciones especiales.",
                "Al final repartió pequeños cuadritos de chocolate amargo mientras recordaba cuánto saber guardan las plantas de nuestra tierra."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_41_q1",
                    prompt = "¿Cómo usaban las semillas de cacao algunos pueblos antiguos de América?",
                    options = listOf(
                        "Como moneda de intercambio y para preparar bebidas especiales.",
                        "Para fabricar ruedas de piedra.",
                        "Para pintar techos de casas.",
                        "Únicamente como alimento para peces."
                    ),
                    correctAnswer = "Como moneda de intercambio y para preparar bebidas especiales.",
                    explanation = "El segundo y tercer párrafo describen su valor económico y culinario.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_41_q2",
                    prompt = "¿En qué parte del árbol crecen los frutos del cacao?",
                    options = listOf(
                        "Pegados al tronco.",
                        "Debajo de la tierra como papas.",
                        "Únicamente en la punta más alta.",
                        "Flotando sobre el agua."
                    ),
                    correctAnswer = "Pegados al tronco.",
                    explanation = "El primer párrafo destaca esa característica curiosa del árbol del cacao.",
                    relatedParagraphIndex = 0
                )
            )
        ),
        StoryItem(
            id = "story_42",
            title = "El cuaderno de bocetos de Luna",
            category = "Arte y música",
            estimatedMinutes = 3,
            level = DifficultyLevel.FACIL,
            paragraphs = listOf(
                "Luna quería dibujar un caballo corriendo, pero al comparar su primer dibujo con una foto sintió que las patas parecían palitos rígidos.",
                "Su tío ilustrador le enseñó un truco sencillo: antes de dibujar detalles, buscar las formas geométricas básicas como óvalos y cilindros que forman el cuerpo.",
                "Luna practicó dibujando solo siluetas rápidas de gatos, pájaros y árboles usando círculos y líneas suaves con lápiz claro.",
                "Una semana después, sus dibujos tenían movimiento y comprendió que todo artista empieza con trazos simples."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_42_q1",
                    prompt = "¿Qué consejo le dio su tío ilustrador a Luna?",
                    options = listOf(
                        "Comenzar buscando formas geométricas básicas como óvalos y cilindros.",
                        "Calcar todos los libros sin mirar.",
                        "Usar únicamente marcadores negros permanentes.",
                        "Dibujar con los ojos cerrados."
                    ),
                    correctAnswer = "Comenzar buscando formas geométricas básicas como óvalos y cilindros.",
                    explanation = "Construir primero la estructura geométrica facilita las proporciones y el movimiento.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_42_q2",
                    prompt = "¿Qué logró Luna tras una semana practicando siluetas simples?",
                    options = listOf(
                        "Sus dibujos adquirieron movimiento y naturalidad.",
                        "Dejó de usar lápiz para siempre.",
                        "Rompió su cuaderno de bocetos.",
                        "Solo dibujó cuadrados."
                    ),
                    correctAnswer = "Sus dibujos adquirieron movimiento y naturalidad.",
                    explanation = "La práctica constante con trazos sencillos dio soltura a su mano.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_43",
            title = "El rescate del árbol del patio",
            category = "Medioambiente",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "Un viejo jacarandá en la plaza del barrio había perdido casi todas sus hojas porque la tierra alrededor de su tronco estaba aplastada y cubierta de envoltorios.",
                "Un grupo de vecinos, entre ellos Esperanza y su abuelo, organizó una mañana de cuidado con permiso del municipio.",
                "Aflojaron con cuidado la capa superficial del suelo sin lastimar las raíces, retiraron la basura y colocaron un cerco bajo de madera con hojas secas para conservar la humedad.",
                "En primavera el árbol volvió a cubrirse de flores violetas que alegraron toda la cuadra."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_43_q1",
                    prompt = "¿Por qué se estaba debilitando el jacarandá?",
                    options = listOf(
                        "Porque la tierra alrededor estaba muy compactada y cubierta de basura.",
                        "Porque tenía demasiadas flores violetas.",
                        "Porque un viento suave movió sus ramas.",
                        "Porque era invierno en la playa."
                    ),
                    correctAnswer = "Porque la tierra alrededor estaba muy compactada y cubierta de basura.",
                    explanation = "El suelo aplastado impide que entre agua y aire hacia las raíces.",
                    relatedParagraphIndex = 0
                ),
                StoryQuestion(
                    id = "story_43_q2",
                    prompt = "¿Para qué pusieron hojas secas dentro del cerco de madera?",
                    options = listOf(
                        "Para ayudar a conservar la humedad de la tierra.",
                        "Para encender una fogata.",
                        "Para esconder juguetes antiguos.",
                        "Para pintar el tronco de marrón."
                    ),
                    correctAnswer = "Para ayudar a conservar la humedad de la tierra.",
                    explanation = "El acolchado natural de hojas secas protege el suelo y retiene el agua.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_44",
            title = "El campeonato de ajedrez silencioso",
            category = "Trabajo en equipo",
            estimatedMinutes = 4,
            level = DifficultyLevel.AVANZADO,
            paragraphs = listOf(
                "En el taller escolar de ajedrez, Lucía siempre perdía rápido porque movía sus piezas sin observar qué amenazaba su oponente.",
                "Su compañero David le propuso jugar partidas de práctica donde ambos explicaran en voz alta por qué hacían cada movimiento.",
                "Al escucharse, Lucía empezó a notar casillas desprotegidas y aprendió a planear dos jugadas por adelantado.",
                "En el torneo amistoso del viernes no ganó la copa, pero felicitó a su rival con un apretón de manos y celebró haber jugado su mejor partida hasta entonces."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_44_q1",
                    prompt = "¿Por qué perdía rápido Lucía al inicio?",
                    options = listOf(
                        "Porque movía sin observar qué piezas amenazaba su oponente.",
                        "Porque el tablero tenía menos casillas.",
                        "Porque olvidaba las reglas del caballo siempre.",
                        "Porque jugaba con los ojos vendados."
                    ),
                    correctAnswer = "Porque movía sin observar qué piezas amenazaba su oponente.",
                    explanation = "En el primer párrafo vemos que actuaba con prisa sin analizar el tablero.",
                    relatedParagraphIndex = 0
                ),
                StoryQuestion(
                    id = "story_44_q2",
                    prompt = "¿Cómo practicaron Lucía y David para mejorar?",
                    options = listOf(
                        "Explicando en voz alta la razón de cada jugada.",
                        "Escondiendo las torres debajo de la mesa.",
                        "Jugando sin reyes ni peones.",
                        "Corriendo alrededor del tablero."
                    ),
                    correctAnswer = "Explicando en voz alta la razón de cada jugada.",
                    explanation = "Razonar en voz alta ayudó a Lucía a prever amenazas y planear.",
                    relatedParagraphIndex = 1
                )
            )
        ),
        StoryItem(
            id = "story_45",
            title = "La aventura de los arrecifes de coral",
            category = "Animales asombrosos",
            estimatedMinutes = 5,
            level = DifficultyLevel.AVANZADO,
            paragraphs = listOf(
                "Al ver un documental sobre mares tropicales, Mateo descubrió que los arrecifes de coral parecen rocas coloridas o plantas, pero en realidad están formados por millones de animales diminutos llamados pólipos.",
                "Esos pequeños organismos construyen esqueletos calcáreos que, con el paso de cientos de años, crean verdaderas ciudades submarinas donde se refugian miles de especies de peces.",
                "Sin embargo, los corales son muy sensibles al aumento de temperatura del océano y a la contaminación, por lo que necesitan aguas limpias y protegidas.",
                "Mateo preparó una lámina para su clase mostrando cómo cuidar las costas desde casa ahorrando agua y evitando plásticos de un solo uso."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_45_q1",
                    prompt = "¿Qué son realmente los corales de un arrecife?",
                    options = listOf(
                        "Animales diminutos llamados pólipos que construyen esqueletos calcáreos.",
                        "Piedras pintadas por buzos.",
                        "Algas gigantes de agua dulce.",
                        "Conchas vacías traídas por los barcos."
                    ),
                    correctAnswer = "Animales diminutos llamados pólipos que construyen esqueletos calcáreos.",
                    explanation = "El primer y segundo párrafo aclaran que los corales son colonias de animales marinos.",
                    relatedParagraphIndex = 0
                ),
                StoryQuestion(
                    id = "story_45_q2",
                    prompt = "¿Por qué son importantes los arrecifes en el océano?",
                    options = listOf(
                        "Porque sirven de hogar y refugio a miles de especies de peces.",
                        "Porque producen hielo en verano.",
                        "Porque detienen las nubes del cielo.",
                        "Porque convierten el mar en arena."
                    ),
                    correctAnswer = "Porque sirven de hogar y refugio a miles de especies de peces.",
                    explanation = "Funcionan como verdaderas ciudades marinas llenas de biodiversidad.",
                    relatedParagraphIndex = 1
                )
            )
        ),
        StoryItem(
            id = "story_46",
            title = "El reloj de arena de la biblioteca",
            category = "Amor por la lectura",
            estimatedMinutes = 3,
            level = DifficultyLevel.FACIL,
            paragraphs = listOf(
                "En la mesa de lectura de la escuela había un pequeño reloj de arena de madera que duraba exactamente cinco minutos.",
                "La bibliotecaria proponía a quienes llegaban agitados del recreo girar el reloj y leer en calma hasta que cayera el último granito.",
                "Al principio cinco minutos parecían eternos para Diego, pero al sumergirse en un libro sobre barcos piratas ni siquiera notó cuando se vació la ampolla superior.",
                "Pidió diez minutos más de silencio y descubrió que cinco minutos de lectura tranquila bastan para viajar a otro mundo."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_46_q1",
                    prompt = "¿Cuánto tiempo medía el reloj de arena de la biblioteca?",
                    options = listOf("Cinco minutos.", "Una hora exacta.", "Treinta segundos.", "Dos días."),
                    correctAnswer = "Cinco minutos.",
                    explanation = "El primer párrafo señala que medía exactamente cinco minutos.",
                    relatedParagraphIndex = 0
                ),
                StoryQuestion(
                    id = "story_46_q2",
                    prompt = "¿Qué ocurrió cuando Diego empezó a leer sobre barcos piratas?",
                    options = listOf(
                        "Se concentró tanto que pidió diez minutos más.",
                        "Se quedó dormido al instante.",
                        "Rompió el reloj de madera.",
                        "Salió corriendo al patio."
                    ),
                    correctAnswer = "Se concentró tanto que pidió diez minutos más.",
                    explanation = "El interés por la historia hizo que el tiempo pasara sin notarlo.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_47",
            title = "El enigma de la llave oxidada",
            category = "Aventuras e imaginación",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "Ordenando el ático con su abuelo, Sofía encontró una llave antigua de bronce guardada en una cajita de latón con una nota que decía: «Abre lo que guarda recuerdos».",
                "Probaron la llave en la puerta del jardín, en el armario de herramientas y en el escritorio, pero no giraba en ninguna cerradura.",
                "Entonces el abuelo sonrió al ver un viejo baúl de fotografías cubierto por una manta azul. La llave encajó suave con un clic metálico.",
                "Dentro había álbumes en blanco y negro de cuando el abuelo tenía diez años, y pasaron toda la tarde escuchando anécdotas de su infancia."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_47_q1",
                    prompt = "¿Qué abrió finalmente la llave antigua de bronce?",
                    options = listOf(
                        "Un viejo baúl con álbumes de fotografías.",
                        "La puerta principal de la calle.",
                        "El armario de herramientas.",
                        "Una maleta vacía."
                    ),
                    correctAnswer = "Un viejo baúl con álbumes de fotografías.",
                    explanation = "El baúl guardaba recuerdos familiares en fotografías antiguas.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_47_q2",
                    prompt = "¿Qué hicieron Sofía y su abuelo después de abrir el baúl?",
                    options = listOf(
                        "Pasaron la tarde viendo fotos y compartiendo anécdotas.",
                        "Tiraron las fotografías al sótano.",
                        "Volvieron a cerrar el baúl sin mirarlo.",
                        "Pintaron la caja de color verde."
                    ),
                    correctAnswer = "Pasaron la tarde viendo fotos y compartiendo anécdotas.",
                    explanation = "El descubrimiento fortaleció la conexión familiar entre generaciones.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_48",
            title = "Las fracciones de la pizza de verduras",
            category = "Vida cotidiana y matemáticas",
            estimatedMinutes = 3,
            level = DifficultyLevel.FACIL,
            paragraphs = listOf(
                "El viernes por la noche la familia de Marcos preparó una pizza casera de queso y espinaca cortada en 8 porciones iguales.",
                "Marcos comió 2 porciones, su hermana comió 2 y sus padres comieron 3 entre los dos, dejando 1 porción intacta en la fuente.",
                "Su mamá le preguntó qué fracción de la pizza había quedado para el desayuno y Marcos respondió rápido: un octavo.",
                "Luego contó que entre su hermana y él habían comido cuatro octavos, es decir, exactamente la mitad de toda la pizza."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_48_q1",
                    prompt = "¿Qué fracción de la pizza sobró al final de la cena?",
                    options = listOf("Un octavo (1/8).", "Un medio (1/2).", "Tres cuartos (3/4).", "Dos quintos (2/5)."),
                    correctAnswer = "Un octavo (1/8).",
                    explanation = "Quedó 1 porción de las 8 totales: 1/8.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_48_q2",
                    prompt = "¿Cuánta pizza comieron Marcos y su hermana juntos?",
                    options = listOf(
                        "La mitad de la pizza (4/8).",
                        "Toda la pizza entera.",
                        "Una sola porción.",
                        "Tres cuartos de la pizza."
                    ),
                    correctAnswer = "La mitad de la pizza (4/8).",
                    explanation = "2 + 2 = 4 porciones de 8, lo cual equivale a la mitad (1/2).",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_49",
            title = "La cometa de las cuatro estaciones",
            category = "Universo y astronomía",
            estimatedMinutes = 4,
            level = DifficultyLevel.AVANZADO,
            paragraphs = listOf(
                "A Elena le costaba entender por qué cuando en el sur hace calor de verano, al mismo tiempo en el norte hace frío de invierno.",
                "Su profesora colocó una lámpara encendida en el centro de la mesa para representar al Sol y giró un globo terráqueo ligeramente inclinado.",
                "Mostró que la Tierra no gira derecha como un trompo vertical, sino inclinada, haciendo que en ciertos meses un hemisferio reciba los rayos solares de frente mientras el otro los recibe más inclinados.",
                "Cuando dio media vuelta alrededor de la lámpara, las estaciones se invirtieron y el misterio quedó resuelto frente a toda la clase."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_49_q1",
                    prompt = "¿Cuál es la causa principal de las estaciones del año en la Tierra?",
                    options = listOf(
                        "La inclinación del eje terrestre mientras gira alrededor del Sol.",
                        "Que el Sol se apaga durante el invierno.",
                        "Que las nubes tapan un hemisferio entero.",
                        "Que la Luna empuja los océanos en enero."
                    ),
                    correctAnswer = "La inclinación del eje terrestre mientras gira alrededor del Sol.",
                    explanation = "La inclinación hace que cada hemisferio reciba distinta intensidad de luz solar durante la órbita.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_49_q2",
                    prompt = "¿Qué representaba la lámpara encendida en el experimento escolar?",
                    options = listOf("Al Sol.", "A la Luna llena.", "A un cometa.", "Al polo sur."),
                    correctAnswer = "Al Sol.",
                    explanation = "La lámpara iluminaba el globo terráqueo como fuente central de luz.",
                    relatedParagraphIndex = 1
                )
            )
        ),
        StoryItem(
            id = "story_50",
            title = "El secreto de la biblioteca ambulante",
            category = "Amor por la lectura",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "Cada segundo miércoles del mes llegaba a la vereda de la aldea una camioneta pintada de turquesa con estanterías llenas de cuentos, enciclopedias y cómics.",
                "Se llamaba el Bibliomóvil y acercaba lecturas gratuitas a comunidades alejadas donde no había librerías ni bibliotecas grandes.",
                "Esperanza devolvía dos libros que había leído con su familia y elegía otros dos nuevos para prestar durante treinta días.",
                "La conductora le mostró un mapa donde anotaban cada pueblo visitado y Esperanza sintió que los libros viajaban en ruedas repartiendo aventuras."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_50_q1",
                    prompt = "¿Qué función cumple el Bibliomóvil en la historia?",
                    options = listOf(
                        "Llevar libros gratuitos en préstamo a comunidades sin biblioteca cercana.",
                        "Vender helados en la playa.",
                        "Reparar semáforos de la ciudad.",
                        "Transportar frutas al mercado."
                    ),
                    correctAnswer = "Llevar libros gratuitos en préstamo a comunidades sin biblioteca cercana.",
                    explanation = "El segundo párrafo explica la misión educativa de la biblioteca móvil.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_50_q2",
                    prompt = "¿Por cuánto tiempo podía quedarse los libros prestados?",
                    options = listOf("Durante treinta días.", "Por una sola tarde.", "Por cinco años.", "Solo diez minutos."),
                    correctAnswer = "Durante treinta días.",
                    explanation = "En el tercer párrafo leemos que los prestaba por treinta días.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_51",
            title = "El mensaje en la botella de papel reciclado",
            category = "Trabajo en equipo",
            estimatedMinutes = 3,
            level = DifficultyLevel.FACIL,
            paragraphs = listOf(
                "Para el Día de la Tierra, los alumnos de cuarto y quinto grado reunieron hojas usadas por un solo lado que iban a desecharse.",
                "Con ayuda de una licuadora, agua y un bastidor de malla metálica, trituraron los trozos de papel remojado para formar una pulpa suave.",
                "Prensaron la pulpa con una esponja, dejaron secar las láminas al sol y agregaron pétalos secos antes del secado final.",
                "Obtuvieron tarjetas artesanales preciosas donde escribieron mensajes de agradecimiento a las personas que cuidan el parque."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_51_q1",
                    prompt = "¿Qué material reutilizaron los estudiantes para hacer tarjetas?",
                    options = listOf(
                        "Hojas de papel usadas por un solo lado.",
                        "Latas de refresco.",
                        "Madera de pupitres rotos.",
                        "Plástico de botellas negras."
                    ),
                    correctAnswer = "Hojas de papel usadas por un solo lado.",
                    explanation = "El primer párrafo cuenta que aprovecharon hojas usadas en lugar de desecharlas.",
                    relatedParagraphIndex = 0
                ),
                StoryQuestion(
                    id = "story_51_q2",
                    prompt = "¿Para qué sirvió el bastidor de malla metálica?",
                    options = listOf(
                        "Para escurrir el agua y dar forma de lámina a la pulpa de papel.",
                        "Para colar jugo de naranja.",
                        "Para cazar mariposas en el patio.",
                        "Para guardar los lápices de cera."
                    ),
                    correctAnswer = "Para escurrir el agua y dar forma de lámina a la pulpa de papel.",
                    explanation = "El bastidor es la herramienta esencial para fabricar papel artesanal.",
                    relatedParagraphIndex = 1
                )
            )
        ),
        StoryItem(
            id = "story_52",
            title = "La carrera de los caracoles pacientes",
            category = "Naturaleza",
            estimatedMinutes = 3,
            level = DifficultyLevel.FACIL,
            paragraphs = listOf(
                "Después de la lluvia, dos caracoles aparecieron junto al macetero de menta dejando un rastro brillante sobre la piedra húmeda.",
                "Mateo quiso tocar el caparazón de uno para hacerlo ir más rápido, pero su abuela le pidió observar sin molestarlos.",
                "Le explicó que el rastro brillante es una baba protectora que reduce el roce y evita que el cuerpo blando del caracol se lastime al desplazarse.",
                "Aunque avanzaban despacio, al cabo de media hora ambos habían cruzado todo el borde hasta una hoja fresca para cenar."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_52_q1",
                    prompt = "¿Para qué le sirve al caracol el rastro brillante que deja?",
                    options = listOf(
                        "Reduce el roce y protege su cuerpo blando mientras avanza.",
                        "Para iluminar el jardín por la noche.",
                        "Para atrapar pájaros grandes.",
                        "Para pintar líneas rectas en la escuela."
                    ),
                    correctAnswer = "Reduce el roce y protege su cuerpo blando mientras avanza.",
                    explanation = "El tercer párrafo explica la función protectora de esa sustancia.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_52_q2",
                    prompt = "¿Qué recomendó la abuela a Mateo?",
                    options = listOf(
                        "Observar a los caracoles con respeto sin molestarlos.",
                        "Llevarlos adentro de su bolsillo.",
                        "Echar sal sobre la piedra.",
                        "Lavar el caparazón con jabón fuerte."
                    ),
                    correctAnswer = "Observar a los caracoles con respeto sin molestarlos.",
                    explanation = "Cuidar la fauna pequeña empieza por observar sin dañar.",
                    relatedParagraphIndex = 1
                )
            )
        ),
        StoryItem(
            id = "story_53",
            title = "El inventor del telar de cintas",
            category = "Historia y cultura",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "En una visita a un pueblo de montaña, Camila vio a doña Rosa tejiendo una faja multicolor en un telar de cintura sujeto a un árbol firme.",
                "Con movimientos rítmicos cruzaba hilos verticales de urdimbre y pasaba la trama horizontal formando figuras de montañas y rombos.",
                "Doña Rosa le explicó que cada dibujo tiene un significado transmitido de madres a hijas y que requiere contar los hilos con mucha precisión.",
                "Camila probó pasar dos vueltas con un pequeño telar de cartón y comprendió cuánto arte y matemática hay en cada tejido tradicional."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_53_q1",
                    prompt = "¿Qué habilidades se combinan en el tejido tradicional de fajas?",
                    options = listOf(
                        "Arte, memoria cultural y conteo matemático preciso de hilos.",
                        "Natación y buceo en ríos.",
                        "Velocidad para correr maratones.",
                        "Carpintería con metales pesados."
                    ),
                    correctAnswer = "Arte, memoria cultural y conteo matemático preciso de hilos.",
                    explanation = "Los patrones geométricos requieren contar hilos con exactitud además de conservar tradiciones.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_53_q2",
                    prompt = "¿Qué figuras aparecían en la faja que tejía doña Rosa?",
                    options = listOf("Montañas y rombos.", "Automóviles modernos.", "Letras digitales.", "Números romanos."),
                    correctAnswer = "Montañas y rombos.",
                    explanation = "El segundo párrafo menciona las figuras geométricas y naturales de montañas y rombos.",
                    relatedParagraphIndex = 1
                )
            )
        ),
        StoryItem(
            id = "story_54",
            title = "El día que se fue la luz",
            category = "Familia y paciencia",
            estimatedMinutes = 3,
            level = DifficultyLevel.FACIL,
            paragraphs = listOf(
                "Una noche de viento fuerte se cortó la electricidad en todo el vecindario justo cuando Sofía quería ver su serie favorita.",
                "Al principio suspiró aburrida, pero su mamá sacó dos linternas y propuso hacer teatro de sombras chinas contra la pared del comedor.",
                "Con las manos crearon conejos que movían las orejas, pájaros volando y dragones divertidos mientras inventaban diálogos chistosos.",
                "Cuando volvió la luz una hora después, Sofía pidió apagar la lámpara diez minutos más para terminar el último acto de su historia."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_54_q1",
                    prompt = "¿Qué actividad inventaron cuando se fue la electricidad?",
                    options = listOf(
                        "Teatro de sombras chinas con las manos y linternas.",
                        "Ver televisión con pilas.",
                        "Salir a caminar bajo la tormenta.",
                        "Limpiar toda la calle."
                    ),
                    correctAnswer = "Teatro de sombras chinas con las manos y linternas.",
                    explanation = "La creatividad convirtió un corte de luz en una función teatral en familia.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_54_q2",
                    prompt = "¿Qué pidió Sofía cuando regresó la luz?",
                    options = listOf(
                        "Apagarla diez minutos más para terminar la historia de sombras.",
                        "Encender todas las pantallas de la casa.",
                        "Irse a dormir sin cenar.",
                        "Guardar las linternas para siempre."
                    ),
                    correctAnswer = "Apagarla diez minutos más para terminar la historia de sombras.",
                    explanation = "Se divirtió tanto con las sombras que quiso concluir el cuento.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_55",
            title = "Los murciélagos jardineros de la noche",
            category = "Animales asombrosos",
            estimatedMinutes = 4,
            level = DifficultyLevel.AVANZADO,
            paragraphs = listOf(
                "Al caer la tarde, Alejandro vio sombras veloces cruzando cerca de los cactus floridos y pensó al principio que los murciélagos eran peligrosos.",
                "Su primo veterinario lo tranquilizó explicándole que muchas especies de murciélagos comen insectos dañinos para los cultivos, mientras otras se alimentan de néctar y polinizan flores nocturnas.",
                "Gracias a ellos nacen frutos como el agave, el mango silvestre y varias especies de cactáceas del desierto.",
                "Además, usan ecolocalización emitiendo sonidos agudos cuyo eco les indica la distancia exacta de cada rama en la oscuridad."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_55_q1",
                    prompt = "¿Qué beneficio importante aportan muchos murciélagos a la naturaleza?",
                    options = listOf(
                        "Controlan insectos y polinizan flores nocturnas.",
                        "Destruyen todos los bosques verdes.",
                        "Vuelan solo de día para secar la lluvia.",
                        "Enfrían el agua del mar."
                    ),
                    correctAnswer = "Controlan insectos y polinizan flores nocturnas.",
                    explanation = "El segundo y tercer párrafo destacan su papel clave como controladores de plagas y polinizadores.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_55_q2",
                    prompt = "¿Cómo se orientan los murciélagos en la oscuridad?",
                    options = listOf(
                        "Mediante ecolocalización con sonidos y ecos.",
                        "Leyendo carteles fosforescentes.",
                        "Con linternas en las alas.",
                        "Siguiendo el olor del hielo."
                    ),
                    correctAnswer = "Mediante ecolocalización con sonidos y ecos.",
                    explanation = "Escuchan el rebote de sus propios sonidos para ubicar objetos.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_56",
            title = "La máquina de hacer preguntas",
            category = "Ciencia y curiosidad",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "Esperanza notó que siempre preguntaba «¿por qué?» frente a todo: por qué flota un barco pesado, por qué suena un trueno después del relámpago o por qué las hojas cambian en otoño.",
                "Su maestra de ciencias le regaló un pequeño separador de libros con una frase inspiradora: «Una buena pregunta es la llave de un gran descubrimiento».",
                "Le propuso anotar tres preguntas curiosas cada semana en una caja especial del salón para investigar una entre todos los viernes.",
                "Gracias a esa caja descubrieron que la luz viaja muchísimo más rápido que el sonido y que las hojas cambian de color cuando disminuye la clorofila."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_56_q1",
                    prompt = "¿Para qué crearon la caja de preguntas en el salón?",
                    options = listOf(
                        "Para guardar dudas curiosas e investigar una cada viernes entre todos.",
                        "Para esconder tareas sin hacer.",
                        "Para guardar borradores perdidos.",
                        "Para votar canciones de recreo."
                    ),
                    correctAnswer = "Para guardar dudas curiosas e investigar una cada viernes entre todos.",
                    explanation = "El tercer párrafo muestra cómo canalizaron la curiosidad en investigaciones grupales.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_56_q2",
                    prompt = "¿Por qué vemos el relámpago antes de escuchar el trueno?",
                    options = listOf(
                        "Porque la luz viaja muchísimo más rápido que el sonido.",
                        "Porque los truenos salen al día siguiente.",
                        "Porque la lluvia apaga los ojos.",
                        "Porque el sonido viene de otro planeta."
                    ),
                    correctAnswer = "Porque la luz viaja muchísimo más rápido que el sonido.",
                    explanation = "El cuarto párrafo recuerda esa diferencia física entre la velocidad de la luz y la del sonido.",
                    relatedParagraphIndex = 3
                )
            )
        )
    )
}

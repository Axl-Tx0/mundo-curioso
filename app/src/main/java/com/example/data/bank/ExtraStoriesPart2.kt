package com.example.data.bank

import com.example.data.model.DifficultyLevel
import com.example.data.model.StoryItem
import com.example.data.model.StoryQuestion

internal object ExtraStoriesPart2 {
    val stories: List<StoryItem> = listOf(
        StoryItem(
            id = "story_57",
            title = "El mapa del tesoro en la despensa",
            category = "Vida cotidiana y matemáticas",
            estimatedMinutes = 3,
            level = DifficultyLevel.FACIL,
            paragraphs = listOf(
                "El sábado por la mañana, la mamá de Lucía dibujó un mapa de la cocina con cuatro pistas numéricas para preparar juntos un desayuno sorpresa.",
                "La primera pista decía: «Toma el doble de 3 fresas». Lucía contó 6 fresas rojas y las lavó en un colador.",
                "La segunda pista pedía: «Sirve la mitad de 400 mililitros de yogur en cada tazón». Midió 200 mililitros exactos con la jarra medidora.",
                "Al resolver las cuatro pistas armaron dos tazones nutritivos y descubrieron lo divertido que es calcular mientras cocinan."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_57_q1",
                    prompt = "¿Cuántas fresas lavó Lucía en la primera pista?",
                    options = listOf("6 fresas.", "3 fresas.", "9 fresas.", "12 fresas."),
                    correctAnswer = "6 fresas.",
                    explanation = "El doble de 3 es 6 fresas.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_57_q2",
                    prompt = "¿Cuántos mililitros de yogur midió para cada tazón?",
                    options = listOf("200 mililitros.", "400 mililitros.", "100 mililitros.", "50 mililitros."),
                    correctAnswer = "200 mililitros.",
                    explanation = "La mitad de 400 mililitros son 200 mililitros.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_58",
            title = "La canción de la marimba",
            category = "Arte y música",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "Durante un viaje en familia, Tomás escuchó por primera vez una marimba de madera sonando en una plaza alegre bajo los árboles.",
                "El músico le mostró que cada tecla estaba hecha de madera fina de hormiguillo y tenía debajo un tubo resonador que amplifica la vibración.",
                "También notó que las teclas más largas producían notas graves y profundas, mientras que las teclas más cortas sonaban agudas como campanas tibias.",
                "Al regresar a casa, Tomás alineó vasos con distintas cantidades de agua para probar cómo cambia el tono según el tamaño de lo que vibra."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_58_q1",
                    prompt = "¿Qué tipo de sonido producen las teclas más largas de la marimba?",
                    options = listOf("Notas graves y profundas.", "Notas muy agudas.", "Silencio absoluto.", "Sonido metálico de sirena."),
                    correctAnswer = "Notas graves y profundas.",
                    explanation = "El tercer párrafo explica que las teclas largas suenan graves y las cortas agudas.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_58_q2",
                    prompt = "¿Para qué sirven los tubos colocados debajo de las teclas?",
                    options = listOf(
                        "Para amplificar la vibración del sonido.",
                        "Para guardar las baquetas.",
                        "Para recoger agua de lluvia.",
                        "Para sostener partituras."
                    ),
                    correctAnswer = "Para amplificar la vibración del sonido.",
                    explanation = "Actúan como resonadores acústicos debajo de cada lámina de madera.",
                    relatedParagraphIndex = 1
                )
            )
        ),
        StoryItem(
            id = "story_59",
            title = "El secreto de los pingüinos emperador",
            category = "Animales asombrosos",
            estimatedMinutes = 4,
            level = DifficultyLevel.AVANZADO,
            paragraphs = listOf(
                "Viendo un atlas ilustrado de la Antártida, Esperanza se preguntó cómo soportan los pingüinos emperador vientos helados por debajo de cero grados.",
                "Leyó que además de tener plumas muy densas y una capa de grasa aislante, forman grandes círculos apretados donde todos se turnan para estar en el centro tibio.",
                "Cuando los de afuera sienten demasiado frío, caminan suavemente hacia el interior del grupo mientras los que ya se calentaron pasan al borde.",
                "Esa cooperación perfecta demostró a Esperanza que el trabajo en equipo salva vidas incluso en los rincones más fríos del planeta."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_59_q1",
                    prompt = "¿Cómo se turnan los pingüinos para mantenerse calientes en grupo?",
                    options = listOf(
                        "Rotan sus lugares entre el borde frío y el centro tibio del círculo.",
                        "Construyen iglús de nieve cada noche.",
                        "Vuelan hacia el desierto en invierno.",
                        "Duermen dentro de cuevas con fuego."
                    ),
                    correctAnswer = "Rotan sus lugares entre el borde frío y el centro tibio del círculo.",
                    explanation = "El segundo y tercer párrafo describen esa rotación cooperativa.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_59_q2",
                    prompt = "¿Qué protección corporal tienen los pingüinos contra el frío?",
                    options = listOf(
                        "Plumas muy densas y una capa de grasa aislante.",
                        "Abrigos de lana gruesa.",
                        "Escamas secas de lagarto.",
                        "Caparazones de piedra."
                    ),
                    correctAnswer = "Plumas muy densas y una capa de grasa aislante.",
                    explanation = "Su plumaje compacto y su grasa corporal actúan como abrigo natural.",
                    relatedParagraphIndex = 1
                )
            )
        ),
        StoryItem(
            id = "story_60",
            title = "La promesa del sendero limpio",
            category = "Medioambiente",
            estimatedMinutes = 3,
            level = DifficultyLevel.FACIL,
            paragraphs = listOf(
                "Al preparar su mochila para una caminata familiar al mirador, Diego metió una bolsa de tela vacía aparte de su cantimplora y sus sándwiches.",
                "Durante la subida disfrutaron del aroma a pino, vieron ardillas grises y escucharon pájaros carpinteros.",
                "Al almorzar en la cima, guardaron todas las cáscaras, servilletas y envoltorios en la bolsa de tela porque en la montaña no había botes de basura ni camiones recolectores.",
                "De bajada encontraron dos botellitas tiradas por descuido y también las recogieron, dejando el camino más limpio que como lo hallaron."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_60_q1",
                    prompt = "¿Por qué guardaron sus propios residuos en una bolsa de tela?",
                    options = listOf(
                        "Porque en la montaña no había recolección y querían dejar el entorno limpio.",
                        "Porque las servilletas servían para dibujar.",
                        "Para hacer peso en la mochila.",
                        "Porque querían coleccionar basura."
                    ),
                    correctAnswer = "Porque en la montaña no había recolección y querían dejar el entorno limpio.",
                    explanation = "Quien lleva algo a la naturaleza debe traer sus residuos de regreso.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_60_q2",
                    prompt = "¿Qué hicieron cuando vieron dos botellitas tiradas en el camino?",
                    options = listOf(
                        "Las recogieron para dejar el sendero más limpio.",
                        "Las patearon hacia el barranco.",
                        "Las dejaron allí porque no eran suyas.",
                        "Las enterraron bajo un pino."
                    ),
                    correctAnswer = "Las recogieron para dejar el sendero más limpio.",
                    explanation = "El cuarto párrafo resalta ese gesto responsable hacia la naturaleza.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_61",
            title = "La luna de miel de las abejas",
            category = "Naturaleza",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "Mientras observaba un campo de lavanda lleno de abejas zumbando con calma, Valentina preguntó cómo avisan a su colmena dónde hay flores ricas en néctar.",
                "El apicultor les explicó que cuando una abeja exploradora regresa a la colmena realiza una danza especial en forma de ocho.",
                "La inclinación y la rapidez de esa danza indican a sus hermanas tanto la dirección respecto al Sol como la distancia aproximada hacia el jardín.",
                "Valentina quedó asombrada al descubrir que las abejas usan matemáticas y baile para cuidar su colmena y polinizar las plantas."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_61_q1",
                    prompt = "¿Cómo indica la abeja exploradora dónde hay flores con néctar?",
                    options = listOf(
                        "Mediante una danza especial en forma de ocho.",
                        "Escribiendo señales en las hojas.",
                        "Lanzando gotas de miel al aire.",
                        "Tocando las flores con piedritas."
                    ),
                    correctAnswer = "Mediante una danza especial en forma de ocho.",
                    explanation = "El segundo párrafo explica la famosa danza del ocho de las abejas.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_61_q2",
                    prompt = "¿Qué información transmite la rapidez e inclinación de esa danza?",
                    options = listOf(
                        "La dirección respecto al Sol y la distancia aproximada.",
                        "El color exacto de los zapatos del apicultor.",
                        "La hora en que saldrá la Luna.",
                        "El nombre de cada flor."
                    ),
                    correctAnswer = "La dirección respecto al Sol y la distancia aproximada.",
                    explanation = "Con esos dos datos las demás abejas vuelan directo al alimento.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_62",
            title = "El primer poema de Mateo",
            category = "Amor por la lectura",
            estimatedMinutes = 3,
            level = DifficultyLevel.FACIL,
            paragraphs = listOf(
                "Mateo creía que escribir poesía era muy difícil porque pensaba que todas las palabras debían rimar a la fuerza y sonar rebuscadas.",
                "Su maestra de lengua le mostró poemas breves sobre cosas cotidianas: una taza humeante, un perro dormido o el olor a tierra mojada.",
                "Le propuso elegir algo que le gustara mucho y describirlo con los cinco sentidos, sin preocuparse al principio por la rima.",
                "Mateo escribió ocho versos sobre la bicicleta de su abuelo y descubrió que la poesía consiste en mirar lo diario con ojos curiosos."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_62_q1",
                    prompt = "¿Qué consejo le dio la maestra para comenzar su poema?",
                    options = listOf(
                        "Elegir algo que le gustara y describirlo usando los sentidos.",
                        "Copiar versos largos de un libro antiguo.",
                        "Buscar veinte palabras que rimaran antes de pensar el tema.",
                        "Escribir solo sobre castillos lejanos."
                    ),
                    correctAnswer = "Elegir algo que le gustara y describirlo usando los sentidos.",
                    explanation = "El tercer párrafo muestra una forma cercana y creativa de escribir poesía.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_62_q2",
                    prompt = "¿Sobre qué escribió Mateo sus ocho versos?",
                    options = listOf(
                        "Sobre la bicicleta de su abuelo.",
                        "Sobre un avión supersónico.",
                        "Sobre una tormenta en el mar.",
                        "Sobre un examen de historia."
                    ),
                    correctAnswer = "Sobre la bicicleta de su abuelo.",
                    explanation = "El cuarto párrafo menciona su poema sobre la bicicleta del abuelo.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_63",
            title = "El reloj solar del jardín",
            category = "Universo y astronomía",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "Con un plato de cartón, un lápiz y plastilina, Esperanza armó un reloj de sol en la terraza para comprobar cómo medían el tiempo en la antigüedad.",
                "Clavó el lápiz inclinado en el centro y, cada hora en punto desde las nueve de la mañana hasta las cuatro de la tarde, trazó una rayita donde caía la sombra.",
                "Al día siguiente salió al mediodía y la sombra del lápiz coincidió justo con la marca de las doce que había dibujado la víspera.",
                "Comprendió que antes de los relojes digitales, el cielo y la luz ya ofrecían una guía ordenada para la vida diaria."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_63_q1",
                    prompt = "¿Qué material usó Esperanza para proyectar la sombra en su reloj solar?",
                    options = listOf("Un lápiz clavado en el centro del plato.", "Una vela encendida.", "Un espejo redondo.", "Una regla de metal flotando."),
                    correctAnswer = "Un lápiz clavado en el centro del plato.",
                    explanation = "El lápiz cumplió la función de gnomon o varilla que proyecta la sombra.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_63_q2",
                    prompt = "¿Qué comprobó al día siguiente al mirar su reloj?",
                    options = listOf(
                        "Que la sombra coincidía con la marca de las doce.",
                        "Que el plato había desaparecido.",
                        "Que la sombra no se movía nunca.",
                        "Que marcaba las horas durante la noche."
                    ),
                    correctAnswer = "Que la sombra coincidía con la marca de las doce.",
                    explanation = "La regularidad de la rotación terrestre hace que la sombra repita su posición.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_64",
            title = "La disculpa sincera de Lucas",
            category = "Amistad y honestidad",
            estimatedMinutes = 3,
            level = DifficultyLevel.FACIL,
            paragraphs = listOf(
                "Durante un partido rápido de básquetbol en el patio, Lucas empujó sin querer a su amigo Samuel al intentar atrapar un rebote.",
                "Al ver que Samuel caía al piso raspándose la rodilla, Lucas sintió susto y estuvo a punto de decir «yo no fui», pero respiró hondo.",
                "Se agachó rápido a ayudarle a levantarse, le preguntó si estaba bien y lo acompañó a la enfermería a lavar el raspón.",
                "Samuel agradeció la ayuda y al recreo siguiente ya estaban pasando el balón otra vez como grandes amigos."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_64_q1",
                    prompt = "¿Qué hizo Lucas justo después de que Samuel cayó al piso?",
                    options = listOf(
                        "Le ayudó a levantarse, preguntó cómo estaba y lo acompañó a curarse.",
                        "Siguió jugando sin mirar atrás.",
                        "Culpó a otro compañero del equipo.",
                        "Se escondió detrás de la portería."
                    ),
                    correctAnswer = "Le ayudó a levantarse, preguntó cómo estaba y lo acompañó a curarse.",
                    explanation = "Lucas actuó con empatía y responsabilidad frente al accidente.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_64_q2",
                    prompt = "¿Qué ocurrió al recreo siguiente?",
                    options = listOf(
                        "Volvieron a jugar juntos como grandes amigos.",
                        "Se dejaron de hablar todo el año.",
                        "Prohibieron los balones en el patio.",
                        "Lucas se mudó de escuela."
                    ),
                    correctAnswer = "Volvieron a jugar juntos como grandes amigos.",
                    explanation = "Pedir disculpas y acompañar cuida la amistad.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_65",
            title = "Las estrellas de mar y su paciencia",
            category = "Animales asombrosos",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "En una poza de marea baja junto a las rocas, Julieta observó dos estrellas de mar naranjas adheridas suavemente al fondo.",
                "El guía costero pidió a todos mirarlas sin sacarlas del agua, explicando que respiran bajo el mar y que sacarlas al aire las lastima.",
                "También contó un dato asombroso: muchas estrellas de mar pueden regenerar un brazo perdido lentamente gracias a células especiales en su disco central.",
                "Julieta tomó notas en su cuaderno marino y prometió contar a sus amigos que los animales de la orilla se cuidan observándolos en su hogar."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_65_q1",
                    prompt = "¿Por qué pidió el guía no sacar las estrellas de mar del agua?",
                    options = listOf(
                        "Porque respiran bajo el agua y sacarlas al aire las lastima.",
                        "Porque pesan más que una roca.",
                        "Porque brillan solo de noche.",
                        "Porque muerden muy fuerte."
                    ),
                    correctAnswer = "Porque respiran bajo el agua y sacarlas al aire las lastima.",
                    explanation = "El segundo párrafo explica la importancia de respetar su hábitat acuático.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_65_q2",
                    prompt = "¿Qué capacidad especial tienen muchas estrellas de mar?",
                    options = listOf(
                        "Pueden regenerar lentamente un brazo perdido.",
                        "Pueden volar sobre las olas.",
                        "Cambian a color invisible en tierra.",
                        "Fabrican perlas cuadradas."
                    ),
                    correctAnswer = "Pueden regenerar lentamente un brazo perdido.",
                    explanation = "El tercer párrafo describe la regeneración a partir de su disco central.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_66",
            title = "La ciudad de papel y cartulina",
            category = "Aventuras e imaginación",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "Con cajas de cereal vacías, tubos de cartón y tapas de frascos, Esperanza y sus amigos diseñaron una maqueta de ciudad ecológica en la mesa del taller.",
                "Incluyeron ciclovías pintadas de turquesa, parques con árboles de papel arrugado, paneles solares en los techos y una biblioteca en la plaza central.",
                "Cada participante explicó por qué su edificio ayudaba a las personas a vivir mejor: rampas de acceso, veredas sombreadas y fuentes limpias.",
                "Su maestra expuso la maqueta en la entrada de la escuela para inspirar ideas reales de cómo mejorar el vecindario."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_66_q1",
                    prompt = "¿Qué materiales reutilizaron para construir la maqueta?",
                    options = listOf(
                        "Cajas de cereal, tubos de cartón y tapas de frascos.",
                        "Bloques de cemento y hierro.",
                        "Botellas de vidrio rotas.",
                        "Madera recién cortada de un bosque."
                    ),
                    correctAnswer = "Cajas de cereal, tubos de cartón y tapas de frascos.",
                    explanation = "El primer párrafo muestra el uso creativo de materiales reciclados.",
                    relatedParagraphIndex = 0
                ),
                StoryQuestion(
                    id = "story_66_q2",
                    prompt = "¿Qué detalles incluyeron pensando en el bienestar de las personas?",
                    options = listOf(
                        "Ciclovías, parques, rampas de acceso y paneles solares.",
                        "Autopistas gigantes sin árboles.",
                        "Torres sin ventanas.",
                        "Fábricas llenas de humo."
                    ),
                    correctAnswer = "Ciclovías, parques, rampas de acceso y paneles solares.",
                    explanation = "Diseñaron una ciudad accesible, verde y sustentable.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_67",
            title = "El secreto de los antiguos molinos de viento",
            category = "Historia y cultura",
            estimatedMinutes = 4,
            level = DifficultyLevel.AVANZADO,
            paragraphs = listOf(
                "Al ver una ilustración de un viejo molino de viento con grandes aspas de madera, Andrés quiso saber qué ocurría dentro de la torre.",
                "Su tío ingeniero le explicó que el viento empuja las aspas inclinadas, haciendo girar un eje central conectado a engranajes de madera.",
                "Esos engranajes hacían girar dos pesadas piedras redondas llamadas muelas que trituraban granos de trigo o maíz para convertirlos en harina.",
                "Hoy en día, aunque usamos electricidad, las turbinas eólicas modernas aplican el mismo principio de aprovechar la fuerza limpia del viento."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_67_q1",
                    prompt = "¿Para qué servían principalmente las piedras llamadas muelas dentro del molino?",
                    options = listOf(
                        "Para triturar granos de trigo o maíz y obtener harina.",
                        "Para enfriar el aire de la tarde.",
                        "Para fabricar vidrio transparente.",
                        "Para medir la lluvia del mes."
                    ),
                    correctAnswer = "Para triturar granos de trigo o maíz y obtener harina.",
                    explanation = "El tercer párrafo explica la molienda de granos.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_67_q2",
                    prompt = "¿Qué invento actual aprovecha el mismo principio del viento?",
                    options = listOf(
                        "Las turbinas eólicas modernas que generan electricidad.",
                        "Los hornos de carbón.",
                        "Los submarinos a pedal.",
                        "Las linternas de pilas."
                    ),
                    correctAnswer = "Las turbinas eólicas modernas que generan electricidad.",
                    explanation = "El cuarto párrafo conecta los molinos históricos con la energía eólica actual.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_68",
            title = "El arcoíris dentro de un vaso",
            category = "Ciencia y curiosidad",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "En una tarde soleada frente a la ventana, Sofía colocó un vaso transparente lleno de agua sobre una hoja blanca de papel.",
                "Al moverlo suavemente para que lo atravesara un rayo de sol directo, apareció en la hoja una pequeña banda de colores brillantes.",
                "Su mamá le explicó que la luz blanca del Sol contiene todos los colores mezclados; al pasar del aire al agua, la luz se dobla ligeramente —un fenómeno llamado refracción— y cada color se separa.",
                "Sofía dibujó los colores en el mismo orden en que aparecieron: rojo, naranja, amarillo, verde, azul y violeta."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_68_q1",
                    prompt = "¿Cómo se llama el fenómeno por el que la luz cambia de dirección al entrar en el agua?",
                    options = listOf("Refracción.", "Evaporación.", "Magnetismo.", "Gravedad."),
                    correctAnswer = "Refracción.",
                    explanation = "El tercer párrafo nombra la refracción como la responsable de separar los colores.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_68_q2",
                    prompt = "¿Qué demostró el experimento sobre la luz blanca del Sol?",
                    options = listOf(
                        "Que contiene todos los colores mezclados.",
                        "Que solo tiene color amarillo.",
                        "Que no puede atravesar el vidrio.",
                        "Que pesa más que el agua."
                    ),
                    correctAnswer = "Que contiene todos los colores mezclados.",
                    explanation = "Al refractarse se separan las distintas longitudes de onda visibles.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_69",
            title = "El coro de los viernes",
            category = "Trabajo en equipo",
            estimatedMinutes = 3,
            level = DifficultyLevel.FACIL,
            paragraphs = listOf(
                "En el coro escolar había treinta voces distintas: algunas agudas y suaves, otras más graves y potentes.",
                "Al principio cada estudiante cantaba a su propio volumen, intentando destacar sobre el resto, y la canción sonaba desordenada.",
                "La directora propuso un juego de escucha: cantar bajito prestando atención a la voz del compañero de al lado para respirar y terminar las frases al mismo tiempo.",
                "Cuando lo lograron, todo el salón sonó como un solo instrumento cálido y armonioso."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_69_q1",
                    prompt = "¿Por qué sonaba desordenada la canción al principio?",
                    options = listOf(
                        "Porque cada estudiante cantaba tratando de sobresalir sin escuchar al grupo.",
                        "Porque no tenían letra para cantar.",
                        "Porque cantaban canciones diferentes a propósito.",
                        "Porque faltaba el piano."
                    ),
                    correctAnswer = "Porque cada estudiante cantaba tratando de sobresalir sin escuchar al grupo.",
                    explanation = "El segundo párrafo muestra la falta de coordinación inicial.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_69_q2",
                    prompt = "¿Qué cambió cuando empezaron a escucharse mutuamente?",
                    options = listOf(
                        "Respiraron y cantaron juntos formando un sonido armonioso.",
                        "Se quedaron mudos todo el ensayo.",
                        "Salieron del aula antes de tiempo.",
                        "Cambiaron la canción por un baile."
                    ),
                    correctAnswer = "Respiraron y cantaron juntos formando un sonido armonioso.",
                    explanation = "Escucharse convirtió treinta voces separadas en un verdadero coro.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_70",
            title = "La carta para el abuelo lejano",
            category = "Familia y paciencia",
            estimatedMinutes = 3,
            level = DifficultyLevel.FACIL,
            paragraphs = listOf(
                "Aunque hablaba con su abuelo por videollamada los domingos, Esperanza quiso sorprenderlo enviando una carta escrita a mano por correo postal.",
                "Eligió un papel bonito, contó sus avances en matemáticas, dibujó a Mimo en una esquina y explicó qué cuento estaba leyendo esa semana.",
                "Fue con su mamá a la oficina postal para pegar la estampilla correcta y echar el sobre en el buzón rojo.",
                "Diez días después el abuelo mostró la carta frente a la cámara con lágrimas de alegría y la guardó en su mesita de noche."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_70_q1",
                    prompt = "¿Qué incluyó Esperanza dentro de su carta para el abuelo?",
                    options = listOf(
                        "Sus avances, un dibujo de Mimo y el cuento que estaba leyendo.",
                        "Una lista de compras del mercado.",
                        "Hojas en blanco sin texto.",
                        "Fotografías de carros antiguos."
                    ),
                    correctAnswer = "Sus avances, un dibujo de Mimo y el cuento que estaba leyendo.",
                    explanation = "El segundo párrafo detalla el contenido cariñoso de la carta.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_70_q2",
                    prompt = "¿Cómo reaccionó el abuelo al recibir el sobre?",
                    options = listOf(
                        "Se emocionó mucho y la guardó en su mesita de noche.",
                        "La devolvió sin abrirla.",
                        "Pidió que no le escribieran más.",
                        "La usó para envolver libros."
                    ),
                    correctAnswer = "Se emocionó mucho y la guardó en su mesita de noche.",
                    explanation = "Un detalle escrito a mano llevó alegría especial al abuelo.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_71",
            title = "El guardián de las semillas nativas",
            category = "Naturaleza",
            estimatedMinutes = 5,
            level = DifficultyLevel.AVANZADO,
            paragraphs = listOf(
                "En una granja agroecológica, don Aurelio mostró a los visitantes un estante lleno de frascos etiquetados con maíces morados, amarillos, rojos y blancos.",
                "Explicó que cada variedad estaba adaptada a distintos climas: unas resistían mejor las sequías y otras crecían rápido en zonas altas y frías.",
                "Guardar semillas variadas protege la alimentación frente a plagas o cambios del clima, como tener muchas llaves distintas para abrir diferentes problemas.",
                "Al despedirse regaló a cada niño diez semillas de maíz azul para sembrarlas en una maceta grande y observar su crecimiento."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_71_q1",
                    prompt = "¿Por qué es valioso conservar muchas variedades distintas de semillas?",
                    options = listOf(
                        "Porque distintas variedades resisten mejor sequías, fríos o plagas.",
                        "Para hacer collares de colores solamente.",
                        "Porque todas saben exactamente igual.",
                        "Para que no crezcan flores cerca."
                    ),
                    correctAnswer = "Porque distintas variedades resisten mejor sequías, fríos o plagas.",
                    explanation = "La diversidad agrícola da seguridad frente a cambios del clima.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_71_q2",
                    prompt = "¿Qué regaló don Aurelio a los niños al final de la visita?",
                    options = listOf(
                        "Diez semillas de maíz azul para sembrar y observar.",
                        "Un frasco de mermelada.",
                        "Un tractor de juguete.",
                        "Un diccionario de astronomía."
                    ),
                    correctAnswer = "Diez semillas de maíz azul para sembrar y observar.",
                    explanation = "El cuarto párrafo cuenta ese obsequio educativo.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_72",
            title = "Los anillos de los árboles",
            category = "Ciencia y curiosidad",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "En el parque nacional vieron el tronco caído de un viejo roble que había sido cortado años atrás por seguridad tras una tormenta.",
                "El guardabosques invitó a contar los círculos concéntricos dibujados en la madera, explicando que cada anillo claro y oscuro representa aproximadamente un año de vida.",
                "Además señaló que los anillos más anchos muestran años con mucha lluvia y buen clima, mientras que los anchos muy delgados revelan veranos secos.",
                "Contaron cincuenta y ocho anillos en total, descubriendo que un tronco guarda la historia climática de todo un bosque."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_72_q1",
                    prompt = "¿Qué indica cada anillo completo en el tronco de un árbol?",
                    options = listOf(
                        "Aproximadamente un año de vida del árbol.",
                        "Cuántos pájaros hicieron nido allí.",
                        "La cantidad de hojas que cayeron en un día.",
                        "Los kilómetros que caminó el guardabosques."
                    ),
                    correctAnswer = "Aproximadamente un año de vida del árbol.",
                    explanation = "La dendrocronología estudia los anillos anuales de crecimiento.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_72_q2",
                    prompt = "¿Qué revelan los anillos más anchos en comparación con los delgados?",
                    options = listOf(
                        "Años con lluvias abundantes y buenas condiciones para crecer.",
                        "Años sin nada de sol.",
                        "Que el árbol tuvo frío extremo todo el año.",
                        "Que alguien lo pintó con pincel."
                    ),
                    correctAnswer = "Años con lluvias abundantes y buenas condiciones para crecer.",
                    explanation = "Cuando hay buena agua y nutrientes, el tronco crece más rápido ese año.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_73",
            title = "La estación de las cometas nocturnas",
            category = "Universo y astronomía",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "Al escuchar que pasaría un cometa brillante visible con binoculares, Camila y su papá madrugaron antes del amanecer mirando hacia el horizonte este.",
                "Camila pensaba que un cometa pasaba veloz en un segundo como una estrella fugaz, pero al mirarlo notó que permanecía quieto entre las estrellas con una colita difusa.",
                "Su papá le explicó la diferencia: las estrellas fugaces son granos de polvo quemándose en segundos al entrar en nuestra atmósfera, mientras los cometas son bolas de hielo y polvo que orbitan lejos del Sol durante semanas visibles.",
                "Tomaron un dibujo rápido de su forma y anotaron la fecha exacta en su cuaderno astronómico."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_73_q1",
                    prompt = "¿En qué se diferencia un cometa de una estrella fugaz?",
                    options = listOf(
                        "El cometa orbita lejos y se ve por días o semanas; la estrella fugaz dura segundos en la atmósfera.",
                        "La estrella fugaz está hecha de hielo gigante que dura meses.",
                        "El cometa vive dentro del océano.",
                        "No tienen ninguna diferencia."
                    ),
                    correctAnswer = "El cometa orbita lejos y se ve por días o semanas; la estrella fugaz dura segundos en la atmósfera.",
                    explanation = "El tercer párrafo explica con claridad ambos fenómenos celestes.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_73_q2",
                    prompt = "¿De qué está hecho principalmente un cometa?",
                    options = listOf("De hielo, gases congelados y polvo espacial.", "De plástico y vidrio.", "De madera de pino.", "De hierro líquido."),
                    correctAnswer = "De hielo, gases congelados y polvo espacial.",
                    explanation = "Al acercarse al Sol el hielo se sublima formando su cola característica.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_74",
            title = "El club del intercambio de cuentos",
            category = "Amor por la lectura",
            estimatedMinutes = 3,
            level = DifficultyLevel.FACIL,
            paragraphs = listOf(
                "Cinco amigas de quinto grado habían terminado de leer casi todos los libros que tenían en casa, así que idearon una solución ingeniosa.",
                "Cada primer lunes del mes se reunían en el recreo con un libro envuelto en papel periódico y tres pistas escritas sobre de qué trataba sin decir el título.",
                "Se intercambiaban los paquetes al azar para descubrir lecturas nuevas que quizás nunca habrían elegido por su portada.",
                "Al finalizar el mes comentaban sus partes favoritas y el libro regresaba sano y salvo a su dueña original."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_74_q1",
                    prompt = "¿Cómo elegían qué libro prestar y recibir en el club?",
                    options = listOf(
                        "Envolvían cada libro con tres pistas escritas sin revelar el título.",
                        "Compraban diez libros nuevos cada lunes.",
                        "Miraban únicamente el grosor del libro.",
                        "Tiraban monedas para elegir páginas."
                    ),
                    correctAnswer = "Envolvían cada libro con tres pistas escritas sin revelar el título.",
                    explanation = "Las pistas misteriosas despertaban curiosidad por temas nuevos.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_74_q2",
                    prompt = "¿Qué hacían con el libro al terminar el mes?",
                    options = listOf(
                        "Comentaban sus partes favoritas y lo devolvían en buen estado.",
                        "Lo regalaban en otra ciudad.",
                        "Lo guardaban en un sótano.",
                        "Lo intercambiaban por dulces."
                    ),
                    correctAnswer = "Comentaban sus partes favoritas y lo devolvían en buen estado.",
                    explanation = "El cuarto párrafo muestra el respeto por los libros compartidos.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_75",
            title = "El misterio del pulpo camuflado",
            category = "Animales asombrosos",
            estimatedMinutes = 4,
            level = DifficultyLevel.AVANZADO,
            paragraphs = listOf(
                "En el acuario marino, Bruno miró un estanque rocoso durante dos minutos pensando que estaba vacío, hasta que una roca parda parpadeó y extendió ocho brazos flexibles.",
                "Era un pulpo común que había copiado exactamente el color y hasta la textura rugosa de la piedra donde descansaba.",
                "El letrero explicaba que los pulpos poseen miles de células especiales en la piel llamadas cromatóforos, que se expanden o contraen en menos de un segundo.",
                "Además tienen tres corazones y un cerebro muy desarrollado capaz de resolver acertijos para abrir frascos con alimento."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_75_q1",
                    prompt = "¿Cómo se llaman las células que permiten al pulpo cambiar de color al instante?",
                    options = listOf("Cromatóforos.", "Clorofilas.", "Neuronas solares.", "Escamas vítreas."),
                    correctAnswer = "Cromatóforos.",
                    explanation = "El tercer párrafo nombra los cromatóforos responsables del camuflaje rápido.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_75_q2",
                    prompt = "¿Qué otro dato curioso se menciona sobre los pulpos?",
                    options = listOf(
                        "Tienen tres corazones y gran inteligencia para resolver acertijos.",
                        "Respiran aire caliente en el desierto.",
                        "Tienen huesos muy duros en cada brazo.",
                        "Duermen colgados de árboles."
                    ),
                    correctAnswer = "Tienen tres corazones y gran inteligencia para resolver acertijos.",
                    explanation = "El cuarto párrafo destaca su anatomía y capacidad cognitiva.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_76",
            title = "La regla rota y la solución exacta",
            category = "Vida cotidiana y matemáticas",
            estimatedMinutes = 3,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "Durante una práctica de geometría, la regla de plástico de Elena se partió justo en la marca del 2 y se quedó solamente con el tramo que va del 3 al 20.",
                "Casi pide otra prestada, hasta que su compañera le preguntó: «¿Seguro que no puedes medir 7 centímetros con ella?».",
                "Elena pensó unos segundos, apoyó la marca del 3 en el inicio de su línea y trazó hasta el 10, porque 10 menos 3 es igual a 7.",
                "Descubrió que medir consiste en calcular la diferencia entre el punto final y el inicial, sin importar si se empieza desde cero."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_76_q1",
                    prompt = "¿Cómo logró Elena trazar una línea de 7 centímetros empezando en el número 3?",
                    options = listOf(
                        "Trazando desde el 3 hasta el número 10.",
                        "Trazando desde el 3 hasta el 7.",
                        "Trazando desde el 0 hasta el 10.",
                        "Midió con un lápiz al azar."
                    ),
                    correctAnswer = "Trazando desde el 3 hasta el número 10.",
                    explanation = "La distancia entre 3 y 10 es 10 - 3 = 7 centímetros.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_76_q2",
                    prompt = "¿Qué principio matemático descubrió Elena?",
                    options = listOf(
                        "Que la medida es la diferencia entre la marca final y la inicial.",
                        "Que el cero no existe en geometría.",
                        "Que solo se puede medir con reglas nuevas.",
                        "Que todas las líneas miden 20 centímetros."
                    ),
                    correctAnswer = "Que la medida es la diferencia entre la marca final y la inicial.",
                    explanation = "El cuarto párrafo resume la idea de intervalo o diferencia.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_77",
            title = "Las máscaras del carnaval andino",
            category = "Historia y cultura",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "En el taller de artesanías de su comunidad, Joaquín vio cómo un maestro artesano moldeaba máscaras festivas usando capas de papel reciclado y engrudo natural de harina.",
                "Cuando secaban al sol, las pintaban con colores vivos y pegaban hilos brillantes que representaban aves de montaña, soles dorados y ríos alegres.",
                "El maestro contó que esas danzas reúnen al pueblo una vez al año para agradecer las cosechas y mantener vivas las músicas heredadas de los abuelos.",
                "Joaquín ayudó a pintar las alas de una máscara de cóndor y aprendió a respetar cada detalle del arte popular."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_77_q1",
                    prompt = "¿Con qué materiales base moldeaban las máscaras festivas?",
                    options = listOf(
                        "Capas de papel reciclado y engrudo natural de harina.",
                        "Láminas pesadas de acero.",
                        "Plástico derretido.",
                        "Bloques de hielo."
                    ),
                    correctAnswer = "Capas de papel reciclado y engrudo natural de harina.",
                    explanation = "La técnica de cartapesta permite máscaras livianas y resistentes.",
                    relatedParagraphIndex = 0
                ),
                StoryQuestion(
                    id = "story_77_q2",
                    prompt = "¿Qué propósito cultural tienen esas celebraciones según el maestro?",
                    options = listOf(
                        "Reunir al pueblo para agradecer las cosechas y conservar la música tradicional.",
                        "Competir por quién grita más alto.",
                        "Vender máscaras en otro planeta.",
                        "Evitar que los niños estudien."
                    ),
                    correctAnswer = "Reunir al pueblo para agradecer las cosechas y conservar la música tradicional.",
                    explanation = "El tercer párrafo destaca el valor comunitario y cultural de la festividad.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_78",
            title = "La brisa de los molinos de papel",
            category = "Aventuras e imaginación",
            estimatedMinutes = 3,
            level = DifficultyLevel.FACIL,
            paragraphs = listOf(
                "Esperanza recortó un cuadrado de cartulina turquesa, hizo cuatro cortes diagonales hacia el centro sin llegar al medio y dobló las puntas alternadas.",
                "Con un alfiler de cabeza redonda sujeto por un adulto, fijó su molinillo al extremo de una varita de madera.",
                "Al soplar suave de frente vio que giraba despacio, pero al colocarlo inclinado junto a la ventana abierta comenzó a dar vueltas veloces como un ventilador diminuto.",
                "Preparó cinco molinillos de colores distintos para adornar las macetas del balcón y medir cuándo soplaba la brisa de la tarde."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_78_q1",
                    prompt = "¿Qué hizo girar más rápido al molinillo de papel?",
                    options = listOf(
                        "La corriente de aire que entraba por la ventana abierta.",
                        "Ponerle gotas de pegamento seco.",
                        "Guardarlo dentro de un cajón cerrado.",
                        "Pintarlo de color gris."
                    ),
                    correctAnswer = "La corriente de aire que entraba por la ventana abierta.",
                    explanation = "El viento que entra por la ventana impulsa las aspas de cartulina.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_78_q2",
                    prompt = "¿Para qué colocó cinco molinillos en las macetas del balcón?",
                    options = listOf(
                        "Para decorar y observar cuándo soplaba la brisa de la tarde.",
                        "Para asustar a las plantas.",
                        "Para tapar toda la luz del sol.",
                        "Para medir la altura de la mesa."
                    ),
                    correctAnswer = "Para decorar y observar cuándo soplaba la brisa de la tarde.",
                    explanation = "Los molinillos sirvieron como adorno y señal visual del viento.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_79",
            title = "El amigo nuevo de cuarto grado",
            category = "Amistad y honestidad",
            estimatedMinutes = 3,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "A mitad del semestre llegó al salón Gabriel, un niño recién mudado de otra ciudad que no conocía a nadie y almorzaba callado en una esquina del patio.",
                "Camila recordó lo nerviosa que ella se había sentido el año anterior en su primera clase de natación, cuando nadie la invitó a nadar en su carril.",
                "Se acercó con su lonchera y le preguntó si quería probar un juego de cartas educativas junto con tres compañeros más.",
                "Al poco tiempo Gabriel reía contando curiosidades de su ciudad natal y el patio se volvió un lugar cálido para él."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_79_q1",
                    prompt = "¿Qué motivó a Camila a acercarse a Gabriel?",
                    options = listOf(
                        "Recordó lo nerviosa que ella se sintió cuando fue nueva en natación.",
                        "Quería que le regalara su lonchera.",
                        "Le tocó hacerlo por castigo.",
                        "Pensó que era su primo lejano."
                    ),
                    correctAnswer = "Recordó lo nerviosa que ella se sintió cuando fue nueva en natación.",
                    explanation = "La empatía surge al ponerse en el lugar de otra persona.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_79_q2",
                    prompt = "¿Qué logró la invitación amable de Camila?",
                    options = listOf(
                        "Que Gabriel se integrara y se sintiera cómodo en su nueva escuela.",
                        "Que terminara el recreo antes de tiempo.",
                        "Que perdieran las cartas de juego.",
                        "Que nadie más hablara en el patio."
                    ),
                    correctAnswer = "Que Gabriel se integrara y se sintiera cómodo en su nueva escuela.",
                    explanation = "Un simple saludo e invitación pueden transformar el día de alguien nuevo.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_80",
            title = "La sinfonía de los pájaros madrugadores",
            category = "Naturaleza",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "Despertando temprano durante las vacaciones en el campo, Sofía notó que cada especie de ave cantaba con un ritmo distinto apenas despuntaba el alba.",
                "Su tío observador de aves le prestó unos binoculares y una pequeña guía ilustrada para distinguir al zorzal, al chingolo y al benteveo.",
                "Aprendió que las aves cantan al amanecer tanto para saludar y delimitar su territorio como para comunicarse con su pareja entre las ramas aún tranquilas.",
                "Sofía dibujó tres pájaros en su diario de campo y anotó la frase «bi-cho-feo» para recordar el canto del benteveo."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_80_q1",
                    prompt = "¿Para qué cantan muchas aves especialmente al amanecer?",
                    options = listOf(
                        "Para delimitar territorio y comunicarse con su pareja.",
                        "Para despertar a los autos de la carretera.",
                        "Porque tienen frío en las alas.",
                        "Para pedir alimento a las personas."
                    ),
                    correctAnswer = "Para delimitar territorio y comunicarse con su pareja.",
                    explanation = "El tercer párrafo explica las funciones biológicas del canto matutino.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_80_q2",
                    prompt = "¿Qué frase anotó Sofía para recordar el canto del benteveo?",
                    options = listOf("«bi-cho-feo».", "«cu-cu-rú».", "«pío-largo».", "«din-don»."),
                    correctAnswer = "«bi-cho-feo».",
                    explanation = "Es la onomatopeya tradicional con que se recuerda su canto en Sudamérica.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_81",
            title = "El laboratorio del hielo salado",
            category = "Ciencia y curiosidad",
            estimatedMinutes = 4,
            level = DifficultyLevel.AVANZADO,
            paragraphs = listOf(
                "Para hacer helado artesanal rápido en una bolsita sellada, el profesor de ciencias pidió colocar cubos de hielo y dos cucharadas de sal gruesa en una bolsa más grande.",
                "Los estudiantes preguntaron por qué agregaban sal si el helado era dulce de vainilla.",
                "El profesor explicó que la sal baja el punto de congelación del agua, haciendo que el hielo se derrita absorbiendo calor rápidamente de la mezcla de leche, que así se congela en minutos.",
                "Tras agitar cinco minutos con guantes de tela, abrieron la bolsa pequeña y probaron un helado cremoso mientras celebraban la ciencia cotidiana."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_81_q1",
                    prompt = "¿Qué efecto tiene la sal sobre el hielo en este experimento?",
                    options = listOf(
                        "Baja el punto de congelación y hace que el hielo absorba calor rápido de la leche.",
                        "Calienta la leche hasta hervirla.",
                        "Endulza la crema a través de la bolsa.",
                        "Vuelve el hielo completamente seco."
                    ),
                    correctAnswer = "Baja el punto de congelación y hace que el hielo absorba calor rápido de la leche.",
                    explanation = "El descenso crioscópico enfría la mezcla interior por debajo de 0 °C.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_81_q2",
                    prompt = "¿Por qué usaron guantes de tela al agitar la bolsa?",
                    options = listOf(
                        "Para proteger las manos del frío intenso de la mezcla con hielo y sal.",
                        "Para no ensuciarse con vainilla.",
                        "Porque la bolsa estaba hirviendo.",
                        "Para escuchar mejor la música."
                    ),
                    correctAnswer = "Para proteger las manos del frío intenso de la mezcla con hielo y sal.",
                    explanation = "La mezcla salada alcanza temperaturas bajo cero que enfrían mucho las manos.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_82",
            title = "La bicicleta compartida del campamento",
            category = "Empatía y responsabilidad",
            estimatedMinutes = 3,
            level = DifficultyLevel.FACIL,
            paragraphs = listOf(
                "En el campamento de fin de curso había diez bicicletas para un grupo de quince estudiantes que querían recorrer el sendero del lago.",
                "En vez de correr para agarrar una primero, organizaron dos turnos de veinte minutos cada uno mientras el primer grupo hacía primero la caminata fotográfica.",
                "Todos cuidaron los cascos, ajustaron los frenos antes de salir y dejaron las bicicletas limpias en el soporte para el segundo grupo.",
                "Al atardecer todos habían paseado en bicicleta y tomado fotos del lago sin apuros ni peleas."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_82_q1",
                    prompt = "¿Cómo resolvieron que hubiera menos bicicletas que estudiantes?",
                    options = listOf(
                        "Organizaron dos turnos justos alternando con la caminata fotográfica.",
                        "Solo anduvieron en bicicleta los diez más rápidos.",
                        "Dejaron las bicicletas guardadas sin usarlas.",
                        "Subieron dos personas sin casco en cada bici."
                    ),
                    correctAnswer = "Organizaron dos turnos justos alternando con la caminata fotográfica.",
                    explanation = "Turnarse permitió que los quince disfrutaran de ambas actividades.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_82_q2",
                    prompt = "¿Qué hicieron por seguridad antes de empezar el paseo?",
                    options = listOf(
                        "Usaron cascos y ajustaron los frenos.",
                        "Quitaron los pedales.",
                        "Corrieron de noche sin linterna.",
                        "Desinflaron las llantas."
                    ),
                    correctAnswer = "Usaron cascos y ajustaron los frenos.",
                    explanation = "El tercer párrafo muestra la responsabilidad al cuidar el equipo y su seguridad.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_83",
            title = "El secreto de los huertos verticales",
            category = "Medioambiente",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "Aunque el departamento de Valentina no tenía patio ni jardín, ella deseaba cultivar lechugas, perejil y fresas frescas junto a la ventana soleada.",
                "Con ayuda de su papá instaló un panel de madera en la pared del balcón con macetas escalonadas una encima de otra, aprovechando la altura.",
                "Además colocaron platitos debajo para recoger el agua sobrante de riego y reutilizarla en las macetas inferiores sin desperdiciar ni una gota.",
                "Un mes después cortaban hojas frescas para su ensalada, comprobando que el ingenio multiplica el espacio verde en la ciudad."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_83_q1",
                    prompt = "¿Cómo lograron cultivar plantas sin tener un patio en el departamento?",
                    options = listOf(
                        "Creando un huerto vertical con macetas escalonadas en la pared del balcón.",
                        "Sembrando en el pasillo del edificio.",
                        "Comprando plantas artificiales de plástico.",
                        "Plantando semillas sobre la alfombra."
                    ),
                    correctAnswer = "Creando un huerto vertical con macetas escalonadas en la pared del balcón.",
                    explanation = "Aprovechar el espacio vertical permite cultivar en balcones pequeños.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_83_q2",
                    prompt = "¿Para qué pusieron platitos debajo de las macetas?",
                    options = listOf(
                        "Para recoger el agua sobrante y aprovecharla sin desperdiciar.",
                        "Para servir las fresas directamente allí.",
                        "Para atraer hormigas al balcón.",
                        "Para ocultar las hojas verdes."
                    ),
                    correctAnswer = "Para recoger el agua sobrante y aprovecharla sin desperdiciar.",
                    explanation = "El tercer párrafo destaca el aprovechamiento eficiente del agua.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_84",
            title = "Los mensajes en código de las luciérnagas",
            category = "Animales asombrosos",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "En una noche tibia de verano, Esperanza vio cientos de puntitos amarillo verdosos parpadeando sobre los pastizales como estrellas caídas del cielo.",
                "Su abuela le explicó que las luciérnagas no producen calor con su luz; crean una luz fría mediante una reacción química natural llamada bioluminiscencia.",
                "Cada especie tiene su propio ritmo de destellos cortos o largos para reconocerse entre sí y encontrar pareja en la oscuridad.",
                "Apagaron un momento las luces del porche para no encandilarlas y admiraron en silencio aquel espectáculo luminoso."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_84_q1",
                    prompt = "¿Cómo se llama la capacidad de las luciérnagas para producir luz natural?",
                    options = listOf("Bioluminiscencia.", "Fotosíntesis.", "Condensación.", "Reflexión solar."),
                    correctAnswer = "Bioluminiscencia.",
                    explanation = "El segundo párrafo explica que es una luz fría producto de una reacción química.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_84_q2",
                    prompt = "¿Por qué apagaron la luz artificial del porche?",
                    options = listOf(
                        "Para no encandilar a las luciérnagas y ver mejor sus destellos.",
                        "Porque se fundió el foco.",
                        "Para asustar a los grillos.",
                        "Para irse a dormir temprano."
                    ),
                    correctAnswer = "Para no encandilar a las luciérnagas y ver mejor sus destellos.",
                    explanation = "La contaminación lumínica dificulta que las luciérnagas reconozcan sus señales.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_85",
            title = "La regla de oro del teatro de títeres",
            category = "Arte y música",
            estimatedMinutes = 3,
            level = DifficultyLevel.FACIL,
            paragraphs = listOf(
                "Para celebrar el día de la familia, cuatro primos fabricaron títeres con medias limpias, botones cosidos y lana de colores para el cabello.",
                "Cuando ensayaron detrás del sofá, todos hablaban al mismo tiempo y los personajes miraban hacia el techo en vez de mirar al público.",
                "Su tía les dio dos consejos de oro: mover solo al títere que está hablando e inclinarlo ligeramente hacia abajo para que mire a los espectadores.",
                "En la función de la tarde todos rieron con las ocurrencias de los personajes y aplaudieron el ingenio de los pequeños titiriteros."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_85_q1",
                    prompt = "¿Qué dos consejos ayudaron a mejorar la función de títeres?",
                    options = listOf(
                        "Mover solo al títere que habla e inclinarlo hacia el público.",
                        "Gritar todos juntos y esconder los títeres.",
                        "Apagar todas las luces del comedor.",
                        "Usar únicamente títeres de cartón duro."
                    ),
                    correctAnswer = "Mover solo al títere que habla e inclinarlo hacia el público.",
                    explanation = "El tercer párrafo explica esos trucos clásicos del teatro de títeres.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_85_q2",
                    prompt = "¿Con qué materiales armaron los títeres?",
                    options = listOf(
                        "Medias limpias, botones y lana de colores.",
                        "Platos de porcelana.",
                        "Latas vacías y alambre.",
                        "Hojas de árboles."
                    ),
                    correctAnswer = "Medias limpias, botones y lana de colores.",
                    explanation = "El primer párrafo describe su fabricación casera.",
                    relatedParagraphIndex = 0
                )
            )
        ),
        StoryItem(
            id = "story_86",
            title = "La aventura de los exploradores de fósiles",
            category = "Historia y cultura",
            estimatedMinutes = 5,
            level = DifficultyLevel.AVANZADO,
            paragraphs = listOf(
                "En el museo de historia natural, Diego se quedó fascinado frente a la huella petrificada de un helecho de hace millones de años atrapada dentro de una roca.",
                "La paleontóloga explicó que los fósiles se forman muy rara vez cuando restos o huellas quedan cubiertos rápidamente por lodo o arena y, tras muchísimo tiempo, los minerales reemplazan el material original.",
                "Por eso los fósiles funcionan como páginas de piedra que permiten reconstruir cómo eran los climas, mares y seres vivos antiguos de la Tierra.",
                "Al salir del taller, Diego modeló una réplica en arcilla con una concha marina para mostrar en casa cómo queda grabada una impresión."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_86_q1",
                    prompt = "¿Cómo se forma normalmente un fósil en la naturaleza?",
                    options = listOf(
                        "Restos o huellas quedan cubiertos por sedimentos y los minerales los reemplazan con el tiempo.",
                        "Las plantas se congelan en el refrigerador por un mes.",
                        "Los animales dibujan sus siluetas sobre rocas.",
                        "La lluvia disuelve las piedras en horas."
                    ),
                    correctAnswer = "Restos o huellas quedan cubiertos por sedimentos y los minerales los reemplazan con el tiempo.",
                    explanation = "El segundo párrafo describe el proceso lento de fosilización.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_86_q2",
                    prompt = "¿Por qué llaman a los fósiles «páginas de piedra»?",
                    options = listOf(
                        "Porque nos permiten conocer cómo eran los seres vivos y climas del pasado remoto.",
                        "Porque sirven para escribir tareas escolares.",
                        "Porque flotan sobre los ríos.",
                        "Porque están hechos de papel antiguo."
                    ),
                    correctAnswer = "Porque nos permiten conocer cómo eran los seres vivos y climas del pasado remoto.",
                    explanation = "Son testimonios directos de la historia biológica de nuestro planeta.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_87",
            title = "El puente de los números primos",
            category = "Vida cotidiana y matemáticas",
            estimatedMinutes = 4,
            level = DifficultyLevel.AVANZADO,
            paragraphs = listOf(
                "Esperanza jugaba en el patio saltando baldosas numeradas del 1 al 20 siguiendo una regla secreta inventada por su maestra.",
                "Solo podía pisar números mayores que 1 que únicamente pueden dividirse de manera exacta entre 1 y entre ellos mismos: 2, 3, 5, 7, 11, 13, 17 y 19.",
                "Cuando estuvo a punto de pisar el 9, se detuvo justo a tiempo al recordar que 9 = 3 × 3, así que no era un número primo sino compuesto.",
                "Al llegar al 19 de un salto alegre, entendió que los números primos son los ladrillos básicos con los que se construyen todos los demás números."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_87_q1",
                    prompt = "¿Por qué no pisó Esperanza la baldosa con el número 9?",
                    options = listOf(
                        "Porque 9 se puede dividir por 3 (3 × 3 = 9), así que no es primo.",
                        "Porque era un número mayor que 20.",
                        "Porque la baldosa estaba pintada de rojo.",
                        "Porque el 9 es menor que 1."
                    ),
                    correctAnswer = "Porque 9 se puede dividir por 3 (3 × 3 = 9), así que no es primo.",
                    explanation = "Los números primos tienen exactamente dos divisores: el 1 y sí mismos.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_87_q2",
                    prompt = "¿Cuál de los siguientes números SÍ pertenece a los que pisó Esperanza?",
                    options = listOf("13.", "12.", "15.", "18."),
                    correctAnswer = "13.",
                    explanation = "13 solo es divisible de forma exacta entre 1 y 13.",
                    relatedParagraphIndex = 1
                )
            )
        ),
        StoryItem(
            id = "story_88",
            title = "La brújula de la amistad a distancia",
            category = "Amistad y honestidad",
            estimatedMinutes = 3,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "Cuando su mejor amiga Lucía se mudó a otra provincia al terminar cuarto grado, Valentina temió que la distancia enfriara su amistad.",
                "Antes de despedirse armaron juntas un «calendario de cartas y dibujos» para enviarse noticias divertidas cada quince días.",
                "En el primer envío, Valentina mandó tres chistes cortos y una semilla de girasol; dos semanas después recibió una postal de montañas y un marcador de libros pintado.",
                "Comprendió que aunque ya no se sentaran en el mismo banco escolar, las buenas amistades cruzan kilómetros cuando se cuidan con cariño."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_88_q1",
                    prompt = "¿Qué plan crearon Valentina y Lucía para seguir en contacto?",
                    options = listOf(
                        "Un calendario para enviarse cartas y dibujos cada quince días.",
                        "Prometer no volver a escribirse.",
                        "Cambiar de nombres cada mes.",
                        "Guardar sus fotos en una caja cerrada."
                    ),
                    correctAnswer = "Un calendario para enviarse cartas y dibujos cada quince días.",
                    explanation = "El segundo párrafo cuenta cómo organizaron mantener viva su amistad.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_88_q2",
                    prompt = "¿Qué aprendió Valentina con este intercambio?",
                    options = listOf(
                        "Que las buenas amistades continúan fuertes a pesar de la distancia si se cuidan.",
                        "Que solo puedes ser amiga de quien vive en tu cuadra.",
                        "Que las postales no llegan por correo.",
                        "Que los girasoles crecen en sobres."
                    ),
                    correctAnswer = "Que las buenas amistades continúan fuertes a pesar de la distancia si se cuidan.",
                    explanation = "El cuarto párrafo transmite este mensaje cálido sobre la amistad.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_89",
            title = "El planeta rojo visto de cerca",
            category = "Universo y astronomía",
            estimatedMinutes = 4,
            level = DifficultyLevel.AVANZADO,
            paragraphs = listOf(
                "Mirando imágenes enviadas por los vehículos exploradores en Marte, Tomás preguntó por qué ese planeta vecino tiene un color rojizo tan llamativo en el cielo nocturno.",
                "Su profesor explicó que el suelo de Marte contiene mucho hierro mezclado con oxígeno, parecido al óxido rojizo que aparece cuando un metal se deja a la intemperie.",
                "Además le contó que Marte tiene el volcán más alto conocido del sistema solar, el Monte Olimpo, que mide cerca de tres veces la altura del Everest.",
                "Tomás imaginó cómo sería conducir un robot científico por esos valles polvorientos buscando huellas de antiguos ríos marcianos."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_89_q1",
                    prompt = "¿Por qué tiene Marte su característico color rojizo?",
                    options = listOf(
                        "Porque su suelo contiene mucho hierro oxidado.",
                        "Porque está cubierto de tomates gigantes.",
                        "Porque arde en fuego todo el año.",
                        "Porque refleja el color de los océanos."
                    ),
                    correctAnswer = "Porque su suelo contiene mucho hierro oxidado.",
                    explanation = "El óxido de hierro en el polvo superficial le da ese tono rojizo.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_89_q2",
                    prompt = "¿Qué destaca el cuento sobre el Monte Olimpo en Marte?",
                    options = listOf(
                        "Es el volcán más alto conocido del sistema solar, unas tres veces el Everest.",
                        "Es un lago congelado de agua dulce.",
                        "Es más bajo que una colina escolar.",
                        "Está hecho completamente de nubes."
                    ),
                    correctAnswer = "Es el volcán más alto conocido del sistema solar, unas tres veces el Everest.",
                    explanation = "El tercer párrafo compara su gigantesca altura con el Everest terrestre.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_90",
            title = "El recetario ilustrado de la abuela",
            category = "Familia y paciencia",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "Los cuadernos de cocina de la abuela de Esperanza tenían hojas amarillentas con manchas de vainilla y medidas curiosas como «una pizca de cariño» o «un puñado de pasas».",
                "Para que no se borraran con el tiempo, Esperanza propuso pasarlas en limpio a un álbum nuevo con dibujos de cada ingrediente y medidas exactas en cucharadas y gramos.",
                "Cada sábado cocinaban una receta distinta, pesaban los ingredientes en la balanza y anotaban paso a paso las instrucciones claras.",
                "Al cabo de diez sábados tenían un recetario familiar precioso que conservaba los sabores y las historias de tres generaciones."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_90_q1",
                    prompt = "¿Por qué quiso Esperanza pasar en limpio las recetas de su abuela?",
                    options = listOf(
                        "Para conservarlas antes de que se borraran y agregar medidas exactas e ilustraciones.",
                        "Para tirar los cuadernos viejos de inmediato.",
                        "Para vender comida en el recreo.",
                        "Porque no le gustaba el sabor de la vainilla."
                    ),
                    correctAnswer = "Para conservarlas antes de que se borraran y agregar medidas exactas e ilustraciones.",
                    explanation = "El segundo párrafo muestra su cuidado por preservar la memoria familiar.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_90_q2",
                    prompt = "¿Qué herramienta usaron para volver exactas las medidas?",
                    options = listOf("Una balanza y cucharadas.", "Una regla de madera.", "Un cronómetro de carreras.", "Un termómetro ambiental."),
                    correctAnswer = "Una balanza y cucharadas.",
                    explanation = "Tradujeron «puñados» a gramos y cucharadas medibles.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_91",
            title = "Los castores ingenieros del río",
            category = "Animales asombrosos",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "En una reserva natural del sur, Mateo observó un dique ordenado hecho de ramas entrelazadas, piedras y barro que formaba una laguna tranquila.",
                "La guardaparque contó que lo había construido una familia de castores trabajando durante varias noches con sus fuertes dientes delanteros y patas palmeadas.",
                "Esa laguna calma protege la entrada submarina de su madriguera frente a depredadores y además crea un humedal donde viven ranas, libélulas y aves acuáticas.",
                "Mateo admiró cómo una especie constructora puede transformar un arroyo rápido en un oasis lleno de vida."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_91_q1",
                    prompt = "¿Para qué construyen diques los castores en los arroyos?",
                    options = listOf(
                        "Para formar una laguna tranquila que proteja la entrada submarina de su madriguera.",
                        "Para secar el río por completo.",
                        "Para cruzar hacia otro continente.",
                        "Para jugar carreras de barcos."
                    ),
                    correctAnswer = "Para formar una laguna tranquila que proteja la entrada submarina de su madriguera.",
                    explanation = "El tercer párrafo explica la función protectora y ecológica de los diques.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_91_q2",
                    prompt = "¿Qué otros seres vivos se benefician del humedal creado por los castores?",
                    options = listOf("Ranas, libélulas y aves acuáticas.", "Camellos y cactus.", "Osos polares y focas.", "Tiburones blancos."),
                    correctAnswer = "Ranas, libélulas y aves acuáticas.",
                    explanation = "El agua quieta favorece la biodiversidad de humedal.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_92",
            title = "El concurso de cuentos breves",
            category = "Amor por la lectura",
            estimatedMinutes = 3,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "La biblioteca municipal convocó un concurso donde el reto no era escribir el relato más largo, sino contar una historia completa en menos de cien palabras.",
                "Sofía escribió primero un borrador de ciento ochenta palabras lleno de repeticiones innecesarias.",
                "Luego leyó su texto en voz alta, quitó palabras repetidas y eligió verbos precisos hasta dejar ochenta y cuatro palabras llenas de emoción.",
                "Comprendió que revisar y pulir lo que escribimos vuelve cada frase más clara y poderosa."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_92_q1",
                    prompt = "¿Cuál era la regla principal del concurso de cuentos?",
                    options = listOf(
                        "Contar una historia completa en menos de cien palabras.",
                        "Escribir un libro de quinientas páginas.",
                        "Usar únicamente palabras de tres letras.",
                        "No usar ningún signo de puntuación."
                    ),
                    correctAnswer = "Contar una historia completa en menos de cien palabras.",
                    explanation = "El microrrelato exigía brevedad y claridad.",
                    relatedParagraphIndex = 0
                ),
                StoryQuestion(
                    id = "story_92_q2",
                    prompt = "¿Qué estrategia usó Sofía para reducir su borrador a 84 palabras?",
                    options = listOf(
                        "Leyó en voz alta, eliminó repeticiones y eligió verbos más precisos.",
                        "Borró el final de la historia.",
                        "Quitó todos los espacios entre palabras.",
                        "Copió la mitad de otra historia."
                    ),
                    correctAnswer = "Leyó en voz alta, eliminó repeticiones y eligió verbos más precisos.",
                    explanation = "La edición atenta mejora mucho la calidad de un texto.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_93",
            title = "La danza de las placas de arena",
            category = "Ciencia y curiosidad",
            estimatedMinutes = 4,
            level = DifficultyLevel.AVANZADO,
            isBonus = true,
            paragraphs = listOf(
                "En la feria de física juvenil, un estudiante espolvoreó sal fina sobre una placa delgada de metal sostenida en el centro y deslizó un arco de violín por el borde.",
                "Apenas sonó la nota musical, los granitos de sal saltaron y se ordenaron solos formando estrellas geométricas simétricas.",
                "La guía explicó que las vibraciones del sonido crean zonas donde la placa sube y baja mucho y otras líneas quietas donde se acumula la sal.",
                "Esperanza miró asombrada cómo algo invisible como el sonido podía dibujar figuras matemáticas precisas ante sus ojos."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_93_q1",
                    prompt = "¿Qué hizo que los granos de sal formaran figuras simétricas sobre el metal?",
                    options = listOf(
                        "Las vibraciones del sonido crearon zonas móviles y líneas quietas en la placa.",
                        "Un imán escondido debajo de la mesa.",
                        "Un ventilador soplando desde el techo.",
                        "El pegamento puesto en forma de estrella."
                    ),
                    correctAnswer = "Las vibraciones del sonido crearon zonas móviles y líneas quietas en la placa.",
                    explanation = "Las figuras de Chladni hacen visibles las ondas estacionarias del sonido.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_93_q2",
                    prompt = "¿Con qué hicieron vibrar el borde de la placa metálica?",
                    options = listOf("Con un arco de violín.", "Con una cuchara de plástico.", "Con una pluma de ave.", "Con un martillo pesado."),
                    correctAnswer = "Con un arco de violín.",
                    explanation = "El primer párrafo señala el uso de un arco de violín para producir una nota constante.",
                    relatedParagraphIndex = 0
                )
            )
        ),
        StoryItem(
            id = "story_94",
            title = "El mural de las constelaciones en el techo",
            category = "Aventuras e imaginación",
            estimatedMinutes = 3,
            level = DifficultyLevel.FACIL,
            paragraphs = listOf(
                "Con autorización de su mamá, Esperanza recortó pequeñas estrellas de cartulina amarilla fosforescente y consultó un mapa real del cielo del hemisferio sur y norte.",
                "Midió las distancias aproximadas entre las estrellas de Orión, la Osa Mayor y la Cruz del Sur para ubicarlas con cinta removible en el techo de su cuarto.",
                "Cuando apagó la lámpara antes de dormir, las constelaciones brillaron suavemente sobre su cabeza como un planetario casero.",
                "Cada noche practicaba señalar tres estrellas principales antes de cerrar los ojos para descansar."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_94_q1",
                    prompt = "¿Qué consultó Esperanza antes de pegar las estrellas en el techo?",
                    options = listOf(
                        "Un mapa real del cielo para ubicar constelaciones verdaderas.",
                        "Un libro de recetas de cocina.",
                        "Un catálogo de juguetes.",
                        "Un diccionario de inglés."
                    ),
                    correctAnswer = "Un mapa real del cielo para ubicar constelaciones verdaderas.",
                    explanation = "El primer y segundo párrafo muestran cómo unió creatividad y astronomía.",
                    relatedParagraphIndex = 0
                ),
                StoryQuestion(
                    id = "story_94_q2",
                    prompt = "¿Por qué usó cinta removible para pegar las cartulinas?",
                    options = listOf(
                        "Para cuidar la pintura del techo y poder despegarlas después sin dañarlo.",
                        "Porque era la única cinta verde.",
                        "Para que pesaran diez kilos.",
                        "Para tapar las grietas del piso."
                    ),
                    correctAnswer = "Para cuidar la pintura del techo y poder despegarlas después sin dañarlo.",
                    explanation = "Un detalle cuidadoso evita maltratar las superficies del hogar.",
                    relatedParagraphIndex = 1
                )
            )
        ),
        StoryItem(
            id = "story_95",
            title = "El ahorro de agua en diez pasos",
            category = "Medioambiente",
            estimatedMinutes = 3,
            level = DifficultyLevel.FACIL,
            paragraphs = listOf(
                "Al notar que una llave del patio goteaba «ploc, ploc» cada dos segundos, Bruno colocó debajo una taza medidora para comprobar cuánta agua se perdía.",
                "En apenas una hora la taza se llenó casi por completo, lo que en un día entero habría desperdiciado varios baldes de agua limpia.",
                "Avisó a su papá, quien cambió el empaque de goma gastado en diez minutos, deteniendo por completo el goteo.",
                "Además pegaron en casa un recordatorio simpático de cerrar la llave mientras se cepillan los dientes y regar las plantas al caer el sol."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_95_q1",
                    prompt = "¿Por qué midió Bruno el goteo de la llave con una taza?",
                    options = listOf(
                        "Para comprobar cuánta agua limpia se desperdiciaba aunque pareciera poco.",
                        "Para preparar té con agua del patio.",
                        "Para contar los segundos de un minuto.",
                        "Para lavar sus pinceles."
                    ),
                    correctAnswer = "Para comprobar cuánta agua limpia se desperdiciaba aunque pareciera poco.",
                    explanation = "Medir el problema hizo visible cuánto se perdía en un día.",
                    relatedParagraphIndex = 0
                ),
                StoryQuestion(
                    id = "story_95_q2",
                    prompt = "¿Por qué conviene regar las plantas al caer el sol?",
                    options = listOf(
                        "Porque hace menos calor y el agua se evapora menos, aprovechándose mejor.",
                        "Porque las raíces duermen de día.",
                        "Porque las mangueras solo funcionan de noche.",
                        "Para que el suelo se vuelva duro."
                    ),
                    correctAnswer = "Porque hace menos calor y el agua se evapora menos, aprovechándose mejor.",
                    explanation = "Regar al atardecer reduce pérdidas por evaporación solar.",
                    relatedParagraphIndex = 3
                )
            )
        ),
        StoryItem(
            id = "story_96",
            title = "La historia de los mapas antiguos",
            category = "Historia y cultura",
            estimatedMinutes = 4,
            level = DifficultyLevel.AVANZADO,
            paragraphs = listOf(
                "Hace siglos, antes de los satélites y las fotografías aéreas, los cartógrafos dibujaban mapas recorriendo costas en barco y midiendo ángulos con instrumentos sencillos como el astrolabio.",
                "En las zonas inexploradas solían dibujar olas grandes o animales marinos imaginarios indicando que más allá nadie había medido aún el terreno.",
                "Con cada nuevo viaje compartido, los mapas se volvían más exactos, corrigiendo errores antiguos y uniendo continentes enteros en el papel.",
                "Esperanza miró un globo terráqueo moderno y agradeció el esfuerzo paciente de miles de exploradores y científicos que trazaron nuestro hogar común."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_96_q1",
                    prompt = "¿Qué instrumento antiguo menciona el cuento que ayudaba a medir ángulos?",
                    options = listOf("El astrolabio.", "El microondas.", "La cámara digital.", "El sonar láser."),
                    correctAnswer = "El astrolabio.",
                    explanation = "El primer párrafo menciona el astrolabio utilizado en antiguas travesías.",
                    relatedParagraphIndex = 0
                ),
                StoryQuestion(
                    id = "story_96_q2",
                    prompt = "¿Qué dibujaban a veces los cartógrafos antiguos en las zonas aún desconocidas?",
                    options = listOf(
                        "Olas grandes o animales marinos imaginarios.",
                        "Satélites modernos.",
                        "Carreteras asfaltadas.",
                        "Estadios de fútbol."
                    ),
                    correctAnswer = "Olas grandes o animales marinos imaginarios.",
                    explanation = "Así señalaban límites inexplorados en los mapas antiguos.",
                    relatedParagraphIndex = 1
                )
            )
        ),
        StoryItem(
            id = "story_97",
            title = "El concierto de las ollas y cucharas",
            category = "Trabajo en equipo",
            estimatedMinutes = 3,
            level = DifficultyLevel.FACIL,
            paragraphs = listOf(
                "Para el festival de reciclaje sonoro de la escuela, cuatro amigos armaron una banda usando baldes plásticos, botellas rellenas con semillas y tubos de cartón.",
                "Al empezar a tocar todos a toda velocidad parecía un ruido caótico, así que eligieron a Nicolás para marcar un pulso estable de cuatro tiempos.",
                "Cada integrante entraba por turnos sumando su ritmo, dejando espacios de silencio para escuchar a los demás.",
                "Cuando presentaron su pieza en el patio, todo el público aplaudió al compás sorprendido de tanta música nacida de objetos sencillos."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_97_q1",
                    prompt = "¿Qué solucionó el ruido caótico del primer ensayo?",
                    options = listOf(
                        "Marcar un pulso estable, entrar por turnos y respetar espacios de silencio.",
                        "Tocar aún más fuerte y rápido.",
                        "Romper los tubos de cartón.",
                        "Cantar sin instrumentos."
                    ),
                    correctAnswer = "Marcar un pulso estable, entrar por turnos y respetar espacios de silencio.",
                    explanation = "El orden y el silencio también forman parte de la música en equipo.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_97_q2",
                    prompt = "¿Con qué objetos construyeron sus instrumentos?",
                    options = listOf(
                        "Baldes plásticos, botellas con semillas y tubos de cartón.",
                        "Violines de cristal.",
                        "Pianos de cola.",
                        "Trompetas de oro."
                    ),
                    correctAnswer = "Baldes plásticos, botellas con semillas y tubos de cartón.",
                    explanation = "Reutilizaron objetos cotidianos para crear percusión creativa.",
                    relatedParagraphIndex = 0
                )
            )
        ),
        StoryItem(
            id = "story_98",
            title = "La tienda de trueque del barrio",
            category = "Vida cotidiana y matemáticas",
            estimatedMinutes = 4,
            level = DifficultyLevel.INTERMEDIO,
            paragraphs = listOf(
                "Un domingo de primavera, los vecinos organizaron una feria de trueque en la plaza para intercambiar libros leídos, rompecabezas completos y juguetes cuidados sin usar dinero.",
                "Esperanza llevó tres cuentos que ya había leído dos veces y un rompecabezas de cien piezas con todas sus piezas completas en la caja.",
                "Cambió dos cuentos por una novela de aventuras y el rompecabezas por un juego de memoria de animales del mundo, verificando antes que estuviera completo.",
                "Volvió feliz a casa con lecturas y juegos nuevos, aprendiendo que compartir lo que cuidamos alarga la alegría de cada objeto."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_98_q1",
                    prompt = "¿En qué consistía la feria de trueque?",
                    options = listOf(
                        "En intercambiar libros y juegos en buen estado sin usar dinero.",
                        "En subastar bicicletas caras.",
                        "En tirar juguetes viejos.",
                        "En comprar útiles nuevos solamente."
                    ),
                    correctAnswer = "En intercambiar libros y juegos en buen estado sin usar dinero.",
                    explanation = "El trueque permite circular objetos útiles entre personas.",
                    relatedParagraphIndex = 0
                ),
                StoryQuestion(
                    id = "story_98_q2",
                    prompt = "Si llevó 3 cuentos y cambió 2, ¿cuántos cuentos propios le quedaron de regreso?",
                    options = listOf("1 cuento propio.", "5 cuentos propios.", "Ninguno.", "3 cuentos propios."),
                    correctAnswer = "1 cuento propio.",
                    explanation = "3 - 2 = 1 cuento que mantuvo consigo además de la nueva novela.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_99",
            title = "El telescopio imaginario de Galileo",
            category = "Universo y astronomía",
            estimatedMinutes = 5,
            level = DifficultyLevel.EXPERTO,
            isBonus = true,
            paragraphs = listOf(
                "En clase de historia de la ciencia, Esperanza conoció cómo en 1609 el científico italiano Galileo Galilei perfeccionó un anteojo con lentes de vidrio para mirar el cielo.",
                "Hasta entonces muchos pensaban que la Luna era una esfera completamente lisa, pero al mirarla con aumento vio valles, montañas y cráteres con sombras largas.",
                "También observó las fases de Venus y cuatro lunas girando alrededor de Júpiter, demostrando con pruebas observables que no todo en el cosmos gira alrededor de la Tierra.",
                "Anotó sus dibujos con paciencia, enseñando al mundo que observar con instrumentos y mente abierta cambia nuestra forma de entender el universo."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_99_q1",
                    prompt = "¿Qué descubrió Galileo al observar la Luna con su telescopio?",
                    options = listOf(
                        "Que tenía montañas, valles y cráteres, y no era una esfera lisa.",
                        "Que estaba hecha de queso blanco.",
                        "Que tenía bosques verdes y ríos azules.",
                        "Que era más grande que el Sol."
                    ),
                    correctAnswer = "Que tenía montañas, valles y cráteres, y no era una esfera lisa.",
                    explanation = "El segundo párrafo describe el hallazgo de relieves lunares mediante sombras.",
                    relatedParagraphIndex = 1
                ),
                StoryQuestion(
                    id = "story_99_q2",
                    prompt = "¿Qué demostraron las cuatro lunas girando alrededor de Júpiter?",
                    options = listOf(
                        "Que no todos los astros del universo giran alrededor de la Tierra.",
                        "Que Júpiter está más cerca que nuestra Luna.",
                        "Que las estrellas son lámparas fijas.",
                        "Que la Tierra no se mueve nunca."
                    ),
                    correctAnswer = "Que no todos los astros del universo giran alrededor de la Tierra.",
                    explanation = "Ese hallazgo apoyó el modelo heliocéntrico basado en observación.",
                    relatedParagraphIndex = 2
                )
            )
        ),
        StoryItem(
            id = "story_100",
            title = "El centésimo cuento de Esperanza",
            category = "Aventuras e imaginación",
            estimatedMinutes = 5,
            level = DifficultyLevel.EXPERTO,
            isBonus = true,
            paragraphs = listOf(
                "Al llegar al cuento número cien de su gran cuaderno estrellado, Esperanza se sentó junto a Mimo el búho en el escritorio tibio para celebrar todo el camino recorrido.",
                "Recordó sumas difíciles que al fin dominó, palabras nuevas que estrenó en la cena, experimentos de cocina, estrellas en la azotea y canciones bajo la lluvia.",
                "Mimo batió suavemente sus alas y le recordó que cada historia leída había encendido una pequeña linterna de curiosidad para mirar el mundo con valentía y amabilidad.",
                "Esperanza cerró el libro número cien solo para abrir una página en blanco, lista para escribir mañana la historia siguiente."
            ),
            questions = listOf(
                StoryQuestion(
                    id = "story_100_q1",
                    prompt = "¿Qué representa cada historia leída según las palabras de Mimo?",
                    options = listOf(
                        "Una linterna de curiosidad para mirar el mundo con valentía y amabilidad.",
                        "Una tarea obligatoria para terminar rápido.",
                        "Un secreto que no debe compartirse.",
                        "Un número que se olvida pronto."
                    ),
                    correctAnswer = "Una linterna de curiosidad para mirar el mundo con valentía y amabilidad.",
                    explanation = "El tercer párrafo resume el espíritu positivo de aprender leyendo.",
                    relatedParagraphIndex = 2
                ),
                StoryQuestion(
                    id = "story_100_q2",
                    prompt = "¿Qué hizo Esperanza al terminar su cuento número cien?",
                    options = listOf(
                        "Abrió una página en blanco para empezar su próxima historia.",
                        "Dejó de leer libros para siempre.",
                        "Guardó todos sus cuadernos en el ático.",
                        "Borró las páginas anteriores."
                    ),
                    correctAnswer = "Abrió una página en blanco para empezar su próxima historia.",
                    explanation = "Aprender es una aventura continua que siempre abre nuevas historias.",
                    relatedParagraphIndex = 3
                )
            )
        )
    )
}

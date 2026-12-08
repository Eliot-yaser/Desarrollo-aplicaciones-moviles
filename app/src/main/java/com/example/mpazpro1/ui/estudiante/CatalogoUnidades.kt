package com.example.mpazpro1.ui.estudiante

/**
 * Catálogo didáctico ficticio de demostración para 1.º Básico.
 *
 * La aplicación utiliza tres unidades por asignatura. Los objetivos, códigos,
 * explicaciones, ejemplos y actividades son material de demostración creado
 * para esta aplicación. No corresponden a una planificación oficial ni a
 * objetivos OA validados por el Mineduc.
 */

data class ObjetivoUnidad(
    val codigo: String,
    val descripcion: String
)

data class PreguntaUnidad(
    val enunciado: String,
    val alternativas: List<String>,
    val indiceCorrecto: Int,
    val explicacion: String
)

data class UnidadAprendizaje(
    val asignaturaId: Int,
    val numero: Int,
    val titulo: String,
    val resumen: String,
    val objetivoGeneral: String,
    val objetivos: List<ObjetivoUnidad>,
    val contenido: String,
    val ejemplo: String,
    val apoyoVisual: String,
    val descripcionVisual: String,
    val actividad: PreguntaUnidad,
    val desafios: List<PreguntaUnidad>,
    val pruebaFinal: List<PreguntaUnidad>
)

private fun oa(codigo: String, descripcion: String) =
    ObjetivoUnidad(codigo, descripcion)

private fun pregunta(
    enunciado: String,
    alternativas: List<String>,
    indiceCorrecto: Int,
    explicacion: String
) = PreguntaUnidad(enunciado, alternativas, indiceCorrecto, explicacion)

object CatalogoUnidades {

    const val CANTIDAD_ASIGNATURAS = 4
    const val CANTIDAD_UNIDADES = 3

    val todas: List<UnidadAprendizaje> = listOf(

        // ============================================================
        // ASIGNATURA 1: LENGUAJE Y COMUNICACIÓN
        // ============================================================

        UnidadAprendizaje(
            asignaturaId = 1,
            numero = 1,
            titulo = "Descubro los sonidos, las letras y las palabras",
            resumen = "Reconocer sonidos del habla, vocales, consonantes y palabras para comenzar a leer y escribir.",
            objetivoGeneral = "Comprender que lo escrito comunica mensajes y avanzar en la relación entre sonidos y letras.",
            objetivos = listOf(
                oa("DEMO-001", "Reconocer que los textos escritos transmiten mensajes y tienen un propósito."),
                oa("DEMO-002", "Reconocer que las palabras son unidades separadas por espacios."),
                oa("DEMO-003", "Identificar, separar y combinar sonidos y sílabas de palabras."),
                oa("DEMO-004", "Leer palabras relacionando letras y sonidos."),
                oa("DEMO-005", "Leer textos breves en voz alta con precisión inicial."),
                oa("DEMO-006", "Experimentar con la escritura para comunicar ideas y sentimientos.")
            ),
            contenido = """
                Cuando hablamos usamos sonidos para formar palabras. Las palabras se pueden representar con letras y, al juntarlas, podemos escribir mensajes.

                Las vocales son A, E, I, O y U. Las consonantes se combinan con las vocales para formar sílabas, como MA, PE, LI, SO y TU.

                Al leer, miramos las letras de izquierda a derecha y unimos sus sonidos. En una oración escrita, las palabras se separan mediante espacios.

                Los textos tienen un propósito: pueden contar una historia, entregar información, dar instrucciones o comunicar un mensaje.
            """.trimIndent(),
            ejemplo = "M + A forma MA. Si unimos MA + NO, leemos MANO. En la oración «Mi mano saluda», cada palabra está separada por un espacio.",
            apoyoVisual = "A  E  I  O  U\nMA  ME  MI  MO  MU\nPA  PE  PI  PO  PU",
            descripcionVisual = "Vocales y ejemplos de sílabas formadas al combinar consonantes y vocales.",
            actividad = pregunta(
                "¿Qué usamos para separar una palabra de otra al escribir una oración?",
                listOf("Un espacio", "Un número", "Un dibujo"),
                0,
                "Correcto. Los espacios permiten reconocer dónde termina una palabra y comienza la siguiente."
            ),
            desafios = listOf(
                pregunta(
                    "¿Cuál de estas letras es una vocal?",
                    listOf("M", "A", "P"),
                    1,
                    "La A es una vocal. Las cinco vocales son A, E, I, O y U."
                ),
                pregunta(
                    "¿Qué palabra comienza con la sílaba PA?",
                    listOf("Pato", "Mesa", "Luna"),
                    0,
                    "Pato comienza con PA."
                )
            ),
            pruebaFinal = listOf(
                pregunta(
                    "¿Cuál es el propósito principal de un texto escrito?",
                    listOf("Transmitir un mensaje", "Solo decorar una hoja", "Reemplazar los números"),
                    0,
                    "Los textos escritos transmiten mensajes y cumplen distintos propósitos."
                ),
                pregunta(
                    "¿Cuántas vocales tiene el español?",
                    listOf("Tres", "Cinco", "Siete"),
                    1,
                    "Las cinco vocales son A, E, I, O y U."
                ),
                pregunta(
                    "¿Qué se forma al unir sonidos y sílabas?",
                    listOf("Palabras", "Calendarios", "Figuras"),
                    0,
                    "Al combinar sonidos y sílabas podemos formar palabras."
                )
            )
        ),

        UnidadAprendizaje(
            asignaturaId = 1,
            numero = 2,
            titulo = "Leo cuentos y comprendo mensajes",
            resumen = "Leer textos sencillos, reconocer personajes, lugares e información importante y escribir oraciones.",
            objetivoGeneral = "Comprender narraciones y textos breves, relacionarlos con experiencias y comunicar ideas por escrito y oralmente.",
            objetivos = listOf(
                oa("DEMO-007", "Demostrar comprensión de narraciones familiares y responder preguntas sobre ellas."),
                oa("DEMO-008", "Leer y comprender textos no literarios con oraciones simples."),
                oa("DEMO-009", "Escribir oraciones completas para transmitir mensajes."),
                oa("DEMO-010", "Comprender textos orales y formular preguntas sobre lo escuchado."),
                oa("DEMO-011", "Expresarse oralmente de manera coherente sobre temas de interés.")
            ),
            contenido = """
                Un cuento es una narración que presenta personajes, un lugar y hechos que ocurren. Para comprenderlo podemos preguntarnos: ¿quién participa?, ¿dónde ocurre?, ¿qué sucedió? y ¿cómo termina?

                También existen textos que entregan información o instrucciones, como una nota, una receta o un cartel. Para comprenderlos debemos identificar qué información entregan y para qué sirven.

                Después de leer, podemos contar con nuestras palabras lo que entendimos, expresar una opinión y relacionar la historia con algo que nos haya ocurrido.

                Una oración completa comunica una idea. Comienza con mayúscula y puede terminar con punto.
            """.trimIndent(),
            ejemplo = "«Ana tiene un gato llamado Sol. Cada tarde juegan en el patio». Personaje: Ana y Sol. Lugar: el patio. ¿Qué hacen?: juegan.",
            apoyoVisual = "📖 → 👧 🐈 → 🌳\n¿Quién?  ¿Qué hace?  ¿Dónde?",
            descripcionVisual = "Secuencia de lectura: observar el texto, identificar personajes y reconocer el lugar donde ocurre la historia.",
            actividad = pregunta(
                "Lee: «Tomás lleva su mochila a la escuela». ¿A dónde va Tomás?",
                listOf("A la playa", "A la escuela", "Al hospital"),
                1,
                "Tomás va a la escuela. La respuesta aparece directamente en la oración."
            ),
            desafios = listOf(
                pregunta(
                    "En un cuento, ¿quiénes realizan las acciones?",
                    listOf("Los personajes", "Los signos", "Los espacios"),
                    0,
                    "Los personajes son quienes participan en la historia."
                ),
                pregunta(
                    "¿Cuál de estos textos entrega instrucciones?",
                    listOf("Una receta", "Un retrato", "Una fotografía sin texto"),
                    0,
                    "Una receta indica los pasos para preparar algo."
                )
            ),
            pruebaFinal = listOf(
                pregunta(
                    "¿Qué pregunta ayuda a reconocer el lugar de una historia?",
                    listOf("¿Dónde ocurre?", "¿Cuánto cuesta?", "¿Qué número sigue?"),
                    0,
                    "Preguntar dónde ocurre permite identificar el lugar de la narración."
                ),
                pregunta(
                    "¿Qué debe comunicar una oración completa?",
                    listOf("Una idea", "Solo una letra", "Un sonido sin sentido"),
                    0,
                    "Una oración completa transmite una idea o mensaje."
                ),
                pregunta(
                    "¿Qué hacemos para demostrar que comprendimos un cuento?",
                    listOf("Contamos lo que ocurrió", "Cerramos el libro sin leer", "Contamos sus páginas solamente"),
                    0,
                    "Relatar los hechos y responder preguntas demuestra comprensión."
                )
            )
        ),

        UnidadAprendizaje(
            asignaturaId = 1,
            numero = 3,
            titulo = "Leo con fluidez, escribo y comparto mis ideas",
            resumen = "Practicar la lectura en voz alta, comprender poemas e historias y comunicar ideas mediante textos y conversaciones.",
            objetivoGeneral = "Fortalecer la comprensión lectora, la escritura de mensajes y la expresión oral.",
            objetivos = listOf(
                oa("DEMO-012", "Leer palabras aplicando la relación entre letras y sonidos, incluidas combinaciones y dígrafos."),
                oa("DEMO-013", "Leer textos breves en voz alta con precisión y respetando la puntuación."),
                oa("DEMO-014", "Usar estrategias sencillas para comprender textos."),
                oa("DEMO-015", "Leer literatura apropiada para ampliar la imaginación."),
                oa("DEMO-016", "Leer y disfrutar poemas adecuados a la edad."),
                oa("DEMO-017", "Disfrutar obras de teatro infantiles y representaciones."),
                oa("DEMO-018", "Desempeñar roles para desarrollar el lenguaje y trabajar en equipo.")
            ),
            contenido = """
                Leer con fluidez significa reconocer las palabras con precisión, respetar los puntos y hacer pausas cuando corresponde.

                Para comprender un texto podemos imaginar lo que describe, relacionarlo con nuestras experiencias y volver a leer una parte si tenemos dudas.

                Los poemas usan palabras, ritmo y sonidos para expresar ideas y emociones. Los cuentos y las historias breves desarrollan nuestra imaginación.

                También podemos escribir mensajes y representar historias. Al conversar, escuchamos a los demás, esperamos nuestro turno y expresamos nuestras ideas con respeto.
            """.trimIndent(),
            ejemplo = "Al leer «El perro corre. Luego descansa», hacemos una pausa en el punto. Podemos explicar qué hizo primero el perro y qué hizo después.",
            apoyoVisual = "📚 → 👀 → 💭 → ✍️\nLeer → Comprender → Pensar → Escribir",
            descripcionVisual = "Secuencia de lectura comprensiva que termina con la escritura de una idea propia.",
            actividad = pregunta(
                "Cuando encontramos un punto al leer en voz alta, ¿qué debemos hacer?",
                listOf("Hacer una pausa", "Leer sin detenernos", "Cambiar todas las palabras"),
                0,
                "El punto indica el cierre de una oración y nos ayuda a hacer una pausa."
            ),
            desafios = listOf(
                pregunta(
                    "¿Qué podemos hacer si no comprendemos una parte del texto?",
                    listOf("Volver a leerla", "Dejar de leer para siempre", "Cambiar el final"),
                    0,
                    "Volver a leer ayuda a aclarar la información."
                ),
                pregunta(
                    "¿Qué debemos hacer durante una conversación grupal?",
                    listOf("Respetar los turnos", "Hablar todos al mismo tiempo", "Interrumpir siempre"),
                    0,
                    "Respetar los turnos permite que todos puedan participar."
                )
            ),
            pruebaFinal = listOf(
                pregunta(
                    "¿Qué nos ayuda a comprender un texto?",
                    listOf("Relacionarlo con nuestras experiencias", "Ignorar su contenido", "Leer solo el título"),
                    0,
                    "Relacionar lo leído con lo que sabemos facilita la comprensión."
                ),
                pregunta(
                    "¿Qué característica tiene un poema?",
                    listOf("Puede tener ritmo y expresar emociones", "Siempre entrega una receta", "Solo contiene números"),
                    0,
                    "Los poemas juegan con las palabras, el ritmo y las emociones."
                ),
                pregunta(
                    "¿Cómo demostramos respeto al escuchar a un compañero?",
                    listOf("Esperamos nuestro turno", "Lo interrumpimos", "Gritamos más fuerte"),
                    0,
                    "Escuchar y esperar el turno favorece una buena conversación."
                )
            )
        ),

        // ============================================================
        // ASIGNATURA 2: MATEMÁTICA
        // ============================================================

        UnidadAprendizaje(
            asignaturaId = 2,
            numero = 1,
            titulo = "Conozco los números y descubro patrones",
            resumen = "Contar, leer, comparar, ordenar y representar números; reconocer secuencias y patrones.",
            objetivoGeneral = "Desarrollar el sentido numérico y reconocer regularidades en secuencias.",
            objetivos = listOf(
                oa("DEMO-019", "Contar números hasta 100 hacia adelante y hacia atrás, usando distintas agrupaciones."),
                oa("DEMO-020", "Identificar posiciones ordinales hasta el décimo lugar."),
                oa("DEMO-021", "Leer y representar números del 0 al 20."),
                oa("DEMO-022", "Comparar y ordenar números del 0 al 20."),
                oa("DEMO-023", "Componer y descomponer números del 0 al 20."),
                oa("DEMO-024", "Reconocer, crear y continuar patrones repetitivos y numéricos.")
            ),
            contenido = """
                Los números nos ayudan a contar y comunicar cantidades. Podemos contar objetos uno a uno o formar grupos de 2, 5 o 10.

                Los números del 0 al 20 se pueden representar con objetos, dibujos y símbolos. Por ejemplo, el número 5 puede mostrarse con cinco fichas.

                Comparar números permite saber cuál es mayor, menor o si tienen la misma cantidad. También podemos ordenar una serie de menor a mayor.

                Un número se puede formar de distintas maneras: 5 puede ser 2 + 3 o 4 + 1. Los patrones son secuencias que siguen una regla, como rojo, azul, rojo, azul.
            """.trimIndent(),
            ejemplo = "En la secuencia 2, 4, 6, 8, cada número aumenta en 2. El número que sigue es 10.",
            apoyoVisual = "● ● | ● ● | ● ●\n2  -  4  -  6  -  8",
            descripcionVisual = "Grupos de dos elementos y una secuencia numérica que aumenta de dos en dos.",
            actividad = pregunta(
                "¿Qué número sigue en esta secuencia? 1, 2, 3, 4, __",
                listOf("5", "7", "2"),
                0,
                "Después del 4 viene el 5. La secuencia aumenta de uno en uno."
            ),
            desafios = listOf(
                pregunta(
                    "¿Cuál es mayor?",
                    listOf("8", "5", "3"),
                    0,
                    "El 8 es mayor que 5 y que 3."
                ),
                pregunta(
                    "Si tienes 2 fichas y agregas 3, ¿cuántas tienes?",
                    listOf("4", "5", "6"),
                    1,
                    "Dos fichas más tres fichas forman cinco."
                )
            ),
            pruebaFinal = listOf(
                pregunta(
                    "¿Qué número viene antes del 10?",
                    listOf("9", "11", "8"),
                    0,
                    "El número anterior al 10 es 9."
                ),
                pregunta(
                    "¿Cuál es una forma de formar el número 6?",
                    listOf("3 + 3", "2 + 1", "5 + 2"),
                    0,
                    "Tres más tres es igual a seis."
                ),
                pregunta(
                    "¿Qué número sigue en 5, 10, 15, __?",
                    listOf("16", "20", "25"),
                    1,
                    "La secuencia aumenta de cinco en cinco: sigue el 20."
                )
            )
        ),

        UnidadAprendizaje(
            asignaturaId = 2,
            numero = 2,
            titulo = "Exploro figuras, posiciones y medidas",
            resumen = "Reconocer figuras planas y cuerpos geométricos, ubicar objetos y comparar longitudes y cantidades.",
            objetivoGeneral = "Describir formas y posiciones del entorno y utilizar comparaciones y estimaciones sencillas.",
            objetivos = listOf(
                oa("DEMO-025", "Estimar cantidades hasta 20 usando referentes."),
                oa("DEMO-026", "Reconocer unidades y decenas en números hasta 20."),
                oa("DEMO-027", "Describir posiciones usando expresiones como derecha e izquierda."),
                oa("DEMO-028", "Identificar figuras 2D y cuerpos 3D en el entorno."),
                oa("DEMO-029", "Identificar y dibujar líneas rectas y curvas."),
                oa("DEMO-030", "Comparar longitudes usando palabras como largo y corto.")
            ),
            contenido = """
                Las figuras 2D son planas. Entre ellas encontramos círculos, cuadrados, triángulos y rectángulos. Los cuerpos 3D tienen volumen, como cubos, esferas y cilindros.

                Para describir dónde está un objeto usamos palabras como arriba, abajo, delante, detrás, derecha e izquierda.

                Podemos comparar objetos según su longitud: uno puede ser más largo o más corto que otro. También podemos estimar cantidades antes de contarlas.

                En los números hasta 20 podemos formar una decena agrupando diez unidades. Por ejemplo, 14 tiene una decena y cuatro unidades.
            """.trimIndent(),
            ejemplo = "Una pelota se parece a una esfera. Una caja puede parecerse a un cubo. Si una cinta mide más que otra, decimos que es más larga.",
            apoyoVisual = "△  □  ○\n🔵 Esfera   🧊 Cubo\n10 unidades = 1 decena",
            descripcionVisual = "Figuras planas, cuerpos geométricos y representación de una decena con diez unidades.",
            actividad = pregunta(
                "¿Cuál de estas figuras tiene tres lados?",
                listOf("Círculo", "Triángulo", "Cuadrado"),
                1,
                "El triángulo tiene tres lados."
            ),
            desafios = listOf(
                pregunta(
                    "¿Qué palabra indica que un objeto tiene mayor longitud?",
                    listOf("Más corto", "Más largo", "Más pequeño"),
                    1,
                    "Más largo indica que su longitud supera la del otro objeto."
                ),
                pregunta(
                    "¿Cuántas unidades forman una decena?",
                    listOf("5", "10", "20"),
                    1,
                    "Una decena está formada por diez unidades."
                )
            ),
            pruebaFinal = listOf(
                pregunta(
                    "¿Cuál de estos objetos se parece a una esfera?",
                    listOf("Una pelota", "Una regla", "Un cuaderno"),
                    0,
                    "Una pelota tiene forma similar a una esfera."
                ),
                pregunta(
                    "Si el lápiz está a tu derecha, ¿dónde se encuentra?",
                    listOf("Al lado derecho", "Al lado izquierdo", "Debajo del suelo"),
                    0,
                    "Derecha indica el lado derecho de nuestro cuerpo o referencia."
                ),
                pregunta(
                    "¿Qué figura tiene cuatro lados iguales?",
                    listOf("Triángulo", "Cuadrado", "Círculo"),
                    1,
                    "El cuadrado tiene cuatro lados de igual longitud."
                )
            )
        ),

        UnidadAprendizaje(
            asignaturaId = 2,
            numero = 3,
            titulo = "Sumo, resto y organizo información",
            resumen = "Resolver sumas y restas hasta 20, reconocer igualdades y representar datos con tablas y pictogramas.",
            objetivoGeneral = "Aplicar estrategias de cálculo y comunicar información usando representaciones sencillas.",
            objetivos = listOf(
                oa("DEMO-031", "Aplicar estrategias de cálculo mental para sumas y restas hasta 20."),
                oa("DEMO-032", "Comprender la adición y sustracción de números hasta 20."),
                oa("DEMO-033", "Reconocer la adición y sustracción como operaciones inversas."),
                oa("DEMO-034", "Representar igualdades y desigualdades como equilibrio y desequilibrio."),
                oa("DEMO-035", "Recolectar y registrar datos usando bloques y tablas de conteo."),
                oa("DEMO-036", "Construir, leer e interpretar pictogramas.")
            ),
            contenido = """
                Sumar significa juntar cantidades. Restar significa quitar una cantidad o descubrir cuánto queda.

                Podemos resolver sumas y restas usando objetos, dibujos o números. Por ejemplo, si tenemos 7 lápices y agregamos 2, contamos 9 lápices.

                La suma y la resta se relacionan: si 5 + 3 = 8, entonces 8 - 3 = 5.

                Una igualdad muestra que dos cantidades tienen el mismo valor. Para organizar información podemos usar tablas de conteo y pictogramas, donde los dibujos representan cantidades.
            """.trimIndent(),
            ejemplo = "Si tienes 9 manzanas y regalas 4, haces 9 - 4 = 5. Si después juntas esas 4 con las 5 que quedaron, vuelves a tener 9.",
            apoyoVisual = "🍎🍎🍎🍎🍎 + 🍎🍎 = 7\n9 - 4 = 5\n5 + 3 = 8",
            descripcionVisual = "Ejemplo de juntar cantidades y una operación de resta representada con números.",
            actividad = pregunta(
                "¿Cuánto es 6 + 3?",
                listOf("8", "9", "10"),
                1,
                "Seis más tres es igual a nueve."
            ),
            desafios = listOf(
                pregunta(
                    "Si tienes 10 globos y se vuelan 2, ¿cuántos quedan?",
                    listOf("7", "8", "9"),
                    1,
                    "Diez menos dos es igual a ocho."
                ),
                pregunta(
                    "¿Qué operación permite saber cuánto queda después de quitar?",
                    listOf("Resta", "Suma", "Conteo de meses"),
                    0,
                    "La resta permite quitar o comparar cantidades."
                )
            ),
            pruebaFinal = listOf(
                pregunta(
                    "¿Cuánto es 8 + 5?",
                    listOf("12", "13", "14"),
                    1,
                    "Ocho más cinco es trece."
                ),
                pregunta(
                    "¿Cuánto es 15 - 5?",
                    listOf("9", "10", "11"),
                    1,
                    "Quince menos cinco es diez."
                ),
                pregunta(
                    "¿Para qué sirve un pictograma?",
                    listOf("Para representar datos con dibujos", "Para medir la temperatura", "Para escribir cuentos"),
                    0,
                    "Un pictograma utiliza dibujos o símbolos para representar cantidades."
                )
            )
        ),

        // ============================================================
        // ASIGNATURA 3: CIENCIAS NATURALES
        // ============================================================

        UnidadAprendizaje(
            asignaturaId = 3,
            numero = 1,
            titulo = "Descubro los seres vivos y la naturaleza",
            resumen = "Reconocer seres vivos, observar animales y plantas y aprender a cuidar la naturaleza.",
            objetivoGeneral = "Observar y comparar seres vivos y elementos no vivos, identificando sus características y necesidades.",
            objetivos = listOf(
                oa("DEMO-037", "Reconocer características y necesidades de los seres vivos."),
                oa("DEMO-038", "Comparar animales según características observables y hábitat."),
                oa("DEMO-039", "Identificar hojas, flores, tallos y raíces de las plantas."),
                oa("DEMO-040", "Clasificar semillas, frutos, flores y tallos según sus características."),
                oa("DEMO-041", "Reconocer plantas y animales de Chile y proponer medidas para cuidarlos.")
            ),
            contenido = """
                Los seres vivos nacen, crecen, responden a cambios del ambiente y necesitan condiciones para vivir. Los animales necesitan agua, alimento y aire. Las plantas también necesitan agua, aire y luz.

                Los animales pueden tener distintas cubiertas corporales, como pelo, plumas o escamas. También se desplazan de diferentes maneras y viven en distintos hábitats.

                Las plantas tienen partes que cumplen funciones: las raíces absorben agua, el tallo sostiene la planta y transporta sustancias, y las hojas ayudan a fabricar su alimento. Algunas plantas también tienen flores y frutos.

                Podemos cuidar la naturaleza respetando a los animales, protegiendo las plantas y evitando contaminar los lugares donde viven.
            """.trimIndent(),
            ejemplo = "Un árbol es un ser vivo: crece y necesita agua y luz. Una piedra no es un ser vivo porque no crece ni necesita alimentarse.",
            apoyoVisual = "🌱 Raíz · Tallo · Hojas · Flor\n🐟 Agua   🐦 Aire   🐕 Alimento",
            descripcionVisual = "Partes principales de una planta y necesidades básicas de los animales.",
            actividad = pregunta(
                "¿Cuál de estos elementos es un ser vivo?",
                listOf("Una piedra", "Una planta", "Una silla"),
                1,
                "La planta es un ser vivo: crece y necesita agua, aire y luz."
            ),
            desafios = listOf(
                pregunta(
                    "¿Qué parte de la planta absorbe agua desde el suelo?",
                    listOf("La raíz", "La flor", "El fruto"),
                    0,
                    "Las raíces absorben agua y ayudan a fijar la planta al suelo."
                ),
                pregunta(
                    "¿Qué cubierta corporal tienen las aves?",
                    listOf("Plumas", "Escamas de pez", "Pelo"),
                    0,
                    "Las aves tienen plumas."
                )
            ),
            pruebaFinal = listOf(
                pregunta(
                    "¿Qué necesitan los seres vivos para vivir?",
                    listOf("Agua, aire y alimento según el ser vivo", "Juguetes", "Teléfonos"),
                    0,
                    "Los seres vivos necesitan condiciones y recursos para mantenerse con vida."
                ),
                pregunta(
                    "¿Qué parte de la planta sostiene sus hojas?",
                    listOf("El tallo", "La semilla", "La raíz solamente"),
                    0,
                    "El tallo sostiene las partes aéreas de la planta."
                ),
                pregunta(
                    "¿Qué acción ayuda a cuidar la naturaleza?",
                    listOf("Botar basura al río", "Cortar todas las flores", "No dejar residuos en el entorno"),
                    2,
                    "Evitar dejar residuos ayuda a proteger los hábitats."
                )
            )
        ),

        UnidadAprendizaje(
            asignaturaId = 3,
            numero = 2,
            titulo = "Conozco mi cuerpo y cuido mi salud",
            resumen = "Identificar los cinco sentidos y practicar hábitos de higiene, alimentación y actividad física.",
            objetivoGeneral = "Reconocer funciones de los sentidos y practicar hábitos que ayudan a mantener el cuerpo sano.",
            objetivos = listOf(
                oa("DEMO-042", "Identificar los sentidos, sus funciones y medidas para protegerlos."),
                oa("DEMO-043", "Practicar hábitos saludables para cuidar el cuerpo y prevenir enfermedades.")
            ),
            contenido = """
                Nuestro cuerpo nos permite conocer el entorno. Los ojos nos ayudan a ver, los oídos a escuchar, la nariz a oler, la lengua a reconocer sabores y la piel a sentir texturas y temperaturas.

                Debemos proteger nuestros sentidos. Por ejemplo, no mirar directamente al Sol, evitar sonidos demasiado fuertes y no acercar objetos peligrosos a los ojos o los oídos.

                Para cuidar nuestra salud es importante lavarnos las manos, mantener nuestro cuerpo limpio, lavar los alimentos, comer de manera variada, tomar agua y realizar actividad física.

                Dormir y descansar también ayudan al cuerpo a crecer y funcionar bien.
            """.trimIndent(),
            ejemplo = "Antes de comer, nos lavamos las manos con agua y jabón. Así ayudamos a eliminar la suciedad y prevenir enfermedades.",
            apoyoVisual = "👀 Vista  👂 Audición  👃 Olfato\n👅 Gusto  ✋ Tacto\n🧼 + 💧 = Higiene",
            descripcionVisual = "Los cinco sentidos y el lavado de manos como hábito de higiene.",
            actividad = pregunta(
                "¿Qué sentido usamos principalmente para escuchar una canción?",
                listOf("Vista", "Audición", "Gusto"),
                1,
                "Usamos el sentido de la audición, gracias a nuestros oídos."
            ),
            desafios = listOf(
                pregunta(
                    "¿Qué hábito ayuda a prevenir enfermedades?",
                    listOf("Lavarse las manos", "No bañarse", "Comer alimentos sin lavar"),
                    0,
                    "Lavarse las manos ayuda a eliminar suciedad y microorganismos."
                ),
                pregunta(
                    "¿Qué debemos hacer para proteger nuestros ojos?",
                    listOf("Mirar directamente al Sol", "No mirar directamente al Sol", "Frotarlos con objetos"),
                    1,
                    "No debemos mirar directamente al Sol porque puede dañar nuestros ojos."
                )
            ),
            pruebaFinal = listOf(
                pregunta(
                    "¿Qué órgano usamos para reconocer olores?",
                    listOf("La nariz", "La mano", "El oído"),
                    0,
                    "La nariz participa en el sentido del olfato."
                ),
                pregunta(
                    "¿Cuál es un hábito saludable?",
                    listOf("Realizar actividad física", "No dormir", "No tomar agua"),
                    0,
                    "La actividad física, el descanso y una alimentación variada ayudan a cuidar la salud."
                ),
                pregunta(
                    "¿Con qué sentido reconocemos si algo es suave o áspero?",
                    listOf("Tacto", "Audición", "Olfato"),
                    0,
                    "El tacto nos permite reconocer texturas mediante la piel."
                )
            )
        ),

        UnidadAprendizaje(
            asignaturaId = 3,
            numero = 3,
            titulo = "Exploro el cielo, las estaciones y los materiales",
            resumen = "Observar el día y la noche, reconocer estaciones y explorar propiedades y cambios de materiales.",
            objetivoGeneral = "Describir fenómenos del entorno y relacionar las propiedades de los materiales con sus usos.",
            objetivos = listOf(
                oa("DEMO-044", "Explorar materiales y clasificarlos según sus propiedades y usos."),
                oa("DEMO-045", "Observar cambios en materiales al aplicar fuerza, luz, calor y agua."),
                oa("DEMO-046", "Diseñar instrumentos simples usando materiales y sus propiedades."),
                oa("DEMO-047", "Describir el ciclo diario y las diferencias entre día y noche."),
                oa("DEMO-048", "Describir las estaciones y sus efectos en los seres vivos y el ambiente.")
            ),
            contenido = """
                Durante el día vemos luz solar y, durante la noche, el cielo se oscurece y podemos observar la Luna y las estrellas cuando las condiciones lo permiten. Los cambios de luz influyen en las actividades de las personas y otros seres vivos.

                En Chile reconocemos cuatro estaciones: verano, otoño, invierno y primavera. En cada una pueden cambiar la temperatura, las lluvias, la ropa que usamos y algunas actividades.

                Los objetos están hechos de materiales con distintas propiedades. Algunos son flexibles, rígidos, transparentes, impermeables o absorbentes. Elegimos materiales según el uso que necesitamos.

                El agua, la luz, el calor y las fuerzas pueden producir cambios en los materiales. Podemos observarlos con experiencias sencillas y seguras.
            """.trimIndent(),
            ejemplo = "Un paraguas suele fabricarse con un material impermeable para evitar que el agua lo atraviese. Una regla rígida sirve para trazar líneas rectas.",
            apoyoVisual = "☀️ Día  →  🌙 Noche\n🌸 Primavera · ☀️ Verano\n🍂 Otoño · ❄️ Invierno\nMaterial: flexible / rígido / impermeable",
            descripcionVisual = "Ciclo de día y noche, estaciones del año y ejemplos de propiedades de los materiales.",
            actividad = pregunta(
                "¿Qué astro ilumina la Tierra durante el día?",
                listOf("La Luna", "El Sol", "Una estrella fugaz"),
                1,
                "El Sol es la estrella que ilumina la Tierra durante el día."
            ),
            desafios = listOf(
                pregunta(
                    "¿Qué material es adecuado para fabricar un paraguas?",
                    listOf("Uno impermeable", "Uno que absorba toda el agua", "Uno que se deshaga con el agua"),
                    0,
                    "Un material impermeable ayuda a impedir el paso del agua."
                ),
                pregunta(
                    "¿Qué estación viene después del verano en Chile?",
                    listOf("Otoño", "Primavera", "Invierno"),
                    0,
                    "En la secuencia de estaciones, después del verano viene el otoño."
                )
            ),
            pruebaFinal = listOf(
                pregunta(
                    "¿Qué podemos observar en el cielo durante la noche?",
                    listOf("La Luna y las estrellas", "El Sol al mediodía", "Solo nubes de colores"),
                    0,
                    "Durante la noche podemos observar la Luna y las estrellas si el cielo está despejado."
                ),
                pregunta(
                    "¿Qué propiedad tiene un material que no deja pasar fácilmente el agua?",
                    listOf("Impermeable", "Comestible", "Sonoro"),
                    0,
                    "Un material impermeable dificulta o impide el paso del agua."
                ),
                pregunta(
                    "¿Cuál es el orden correcto de las estaciones en Chile?",
                    listOf("Primavera, verano, otoño, invierno", "Invierno, verano, primavera, otoño", "Verano, primavera, invierno, otoño"),
                    0,
                    "El ciclo anual sigue primavera, verano, otoño e invierno."
                )
            )
        ),

        // ============================================================
        // ASIGNATURA 4: HISTORIA, GEOGRAFÍA Y CIENCIAS SOCIALES
        // ============================================================

        UnidadAprendizaje(
            asignaturaId = 4,
            numero = 1,
            titulo = "Conozco mi historia, mi identidad y el tiempo",
            resumen = "Reconocer características personales, ordenar acontecimientos y utilizar calendarios y normas de convivencia.",
            objetivoGeneral = "Reconocer la propia identidad y comprender secuencias temporales en la vida cotidiana.",
            objetivos = listOf(
                oa("DEMO-049", "Nombrar y ordenar días y meses usando calendarios."),
                oa("DEMO-050", "Ordenar acontecimientos usando antes, después, ayer, hoy y mañana."),
                oa("DEMO-051", "Registrar y comunicar información de la identidad personal."),
                oa("DEMO-052", "Practicar respeto, empatía y responsabilidad en el entorno cercano."),
                oa("DEMO-053", "Aplicar normas de convivencia, seguridad y autocuidado.")
            ),
            contenido = """
                Cada persona tiene una historia y características propias. Nuestro nombre, gustos, intereses, lugar de procedencia y experiencias forman parte de nuestra identidad.

                El tiempo nos ayuda a ordenar acontecimientos. Podemos usar palabras como antes, después, ayer, hoy y mañana. También podemos utilizar calendarios para reconocer los días de la semana y los meses del año.

                En la familia y en la escuela compartimos con otras personas. Para convivir bien debemos escuchar, respetar, ayudar y cumplir nuestras responsabilidades.

                Las normas de seguridad y autocuidado nos orientan para actuar de manera segura en la casa, la escuela y la vía pública.
            """.trimIndent(),
            ejemplo = "Ayer fui a la escuela, hoy estoy aprendiendo y mañana visitaré a mi familia. Los acontecimientos están ordenados en el tiempo.",
            apoyoVisual = "AYER → HOY → MAÑANA\n👧 Nombre · Gustos · Historia\n🤝 Respeto · Empatía · Responsabilidad",
            descripcionVisual = "Secuencia temporal y características que forman parte de la identidad personal.",
            actividad = pregunta(
                "¿Qué palabra indica el día que vivimos ahora?",
                listOf("Ayer", "Hoy", "Mañana"),
                1,
                "Hoy es el día que estamos viviendo en este momento."
            ),
            desafios = listOf(
                pregunta(
                    "¿Qué utilizamos para organizar los días y meses?",
                    listOf("Un calendario", "Una calculadora", "Una regla"),
                    0,
                    "El calendario permite identificar y ordenar días y meses."
                ),
                pregunta(
                    "¿Cuál es una acción que demuestra empatía?",
                    listOf("Ayudar a quien lo necesita", "Burlarse de otra persona", "Ignorar a un compañero"),
                    0,
                    "La empatía nos ayuda a comprender y apoyar a otras personas."
                )
            ),
            pruebaFinal = listOf(
                pregunta(
                    "¿Cuál de estos elementos forma parte de nuestra identidad?",
                    listOf("Nuestros gustos e intereses", "El número de una calle solamente", "El color de una mesa"),
                    0,
                    "Nuestros gustos, intereses y experiencias forman parte de nuestra identidad."
                ),
                pregunta(
                    "¿Qué día viene después del lunes?",
                    listOf("Domingo", "Martes", "Viernes"),
                    1,
                    "Después del lunes viene el martes."
                ),
                pregunta(
                    "¿Qué debemos hacer antes de cruzar una calle?",
                    listOf("Mirar y seguir las normas de seguridad", "Correr sin mirar", "Jugar en la calzada"),
                    0,
                    "Debemos cruzar con precaución y respetar las señales y normas de tránsito."
                )
            )
        ),

        UnidadAprendizaje(
            asignaturaId = 4,
            numero = 2,
            titulo = "Mi familia y las personas de mi comunidad",
            resumen = "Conocer historias familiares, valorar los trabajos e identificar instituciones que ayudan a la comunidad.",
            objetivoGeneral = "Reconocer que las familias y las instituciones participan en la vida de la comunidad.",
            objetivos = listOf(
                oa("DEMO-054", "Obtener y comunicar aspectos de la historia y costumbres familiares."),
                oa("DEMO-055", "Identificar trabajos y productos de la familia y localidad."),
                oa("DEMO-056", "Reconocer instituciones que benefician a la comunidad."),
                oa("DEMO-057", "Practicar respeto, empatía y responsabilidad."),
                oa("DEMO-058", "Aplicar normas de convivencia y autocuidado.")
            ),
            contenido = """
                Las familias pueden tener distintas costumbres, tradiciones, celebraciones y formas de organizarse. Cada integrante puede cumplir diferentes roles y aportar al bienestar del grupo.

                En nuestra localidad existen trabajos y actividades que permiten producir bienes y entregar servicios. Todos los trabajos son importantes, tanto los remunerados como los que se realizan sin recibir un pago.

                También existen instituciones que ayudan a las personas. La escuela apoya el aprendizaje, el hospital y la posta cuidan la salud, y la municipalidad participa en la organización de la comuna.

                Conocer a las personas que trabajan en estas instituciones nos ayuda a comprender cómo funciona nuestra comunidad.
            """.trimIndent(),
            ejemplo = "Una profesora trabaja en la escuela para apoyar el aprendizaje. El personal de salud atiende a las personas en un hospital o una posta.",
            apoyoVisual = "👨‍👩‍👧 Familia\n🏫 Escuela   🏥 Hospital\n🏛️ Municipalidad",
            descripcionVisual = "Familia y ejemplos de instituciones que prestan servicios a la comunidad.",
            actividad = pregunta(
                "¿En qué institución podemos recibir atención de salud?",
                listOf("Hospital o posta", "Biblioteca solamente", "Estadio"),
                0,
                "El hospital y la posta entregan atención de salud a la comunidad."
            ),
            desafios = listOf(
                pregunta(
                    "¿Por qué son importantes los trabajos de la comunidad?",
                    listOf("Porque aportan bienes y servicios", "Porque todos son iguales", "Porque no ayudan a nadie"),
                    0,
                    "Los trabajos aportan productos y servicios que necesitamos en la vida diaria."
                ),
                pregunta(
                    "¿Qué institución participa en la administración de la comuna?",
                    listOf("La municipalidad", "El supermercado", "El cine"),
                    0,
                    "La municipalidad cumple funciones para la comunidad de una comuna."
                )
            ),
            pruebaFinal = listOf(
                pregunta(
                    "¿Qué podemos conocer al conversar con personas de nuestra familia?",
                    listOf("Historias y tradiciones familiares", "La ubicación de todos los planetas", "El resultado de una operación"),
                    0,
                    "Las conversaciones familiares permiten conocer recuerdos, costumbres y tradiciones."
                ),
                pregunta(
                    "¿Qué servicio entrega principalmente una escuela?",
                    listOf("Educación", "Atención de urgencias médicas", "Venta de alimentos"),
                    0,
                    "La escuela es una institución dedicada a la educación."
                ),
                pregunta(
                    "¿Cómo debemos valorar los trabajos de las personas?",
                    listOf("Respetando su importancia y dignidad", "Burlándonos de algunos trabajos", "Considerando que solo uno importa"),
                    0,
                    "Todos los trabajos aportan a la vida de las personas y merecen respeto."
                )
            )
        ),

        UnidadAprendizaje(
            asignaturaId = 4,
            numero = 3,
            titulo = "Descubro Chile, sus paisajes y tradiciones",
            resumen = "Reconocer símbolos de Chile, ubicarse en mapas, describir paisajes y valorar expresiones culturales.",
            objetivoGeneral = "Desarrollar identidad y pertenencia, reconocer lugares y valorar la diversidad cultural.",
            objetivos = listOf(
                oa("DEMO-059", "Reconocer símbolos representativos de Chile y conmemoraciones nacionales."),
                oa("DEMO-060", "Conocer expresiones culturales y tradiciones locales y nacionales."),
                oa("DEMO-061", "Conocer personas que han contribuido a la sociedad chilena."),
                oa("DEMO-062", "Reconocer mapas y planos como representaciones de lugares."),
                oa("DEMO-063", "Identificar Chile, la cordillera de los Andes, el océano Pacífico y lugares del país."),
                oa("DEMO-064", "Describir paisajes usando vocabulario geográfico."),
                oa("DEMO-065", "Comparar formas de vida de niños de distintas partes del mundo.")
            ),
            contenido = """
                Chile tiene símbolos que representan al país, como la bandera, el escudo y el himno nacional. También existen celebraciones y tradiciones que forman parte de nuestra identidad.

                Los mapas y planos representan lugares. En un mapa podemos ubicar Chile, reconocer la cordillera de los Andes y el océano Pacífico, y localizar nuestra región y localidad.

                Los paisajes pueden tener mar, montañas, ríos, vegetación, caminos y construcciones. Para describirlos usamos palabras como cerca, lejos, delante, detrás, derecha e izquierda.

                En Chile y en otros países viven niños y niñas con distintas costumbres, comidas, idiomas y celebraciones. Conocer esas diferencias nos ayuda a respetar a todas las personas.
            """.trimIndent(),
            ejemplo = "En un mapa de Chile podemos observar que el océano Pacífico se encuentra al oeste y la cordillera de los Andes se extiende por el este del país.",
            apoyoVisual = "🇨🇱 Bandera · Escudo · Himno\n🌊 Océano Pacífico\n🏔️ Cordillera de los Andes\n🗺️ Mapa → Lugar",
            descripcionVisual = "Símbolos de Chile y elementos geográficos importantes para ubicar el país.",
            actividad = pregunta(
                "¿Cuál de estos es un símbolo representativo de Chile?",
                listOf("La bandera", "Una pelota", "Un semáforo"),
                0,
                "La bandera es uno de los símbolos representativos de Chile."
            ),
            desafios = listOf(
                pregunta(
                    "¿Qué representa un mapa?",
                    listOf("Un lugar o territorio", "Una canción", "Una operación matemática"),
                    0,
                    "Los mapas representan lugares y ayudan a ubicarnos."
                ),
                pregunta(
                    "¿Qué elemento geográfico se encuentra al oeste de Chile?",
                    listOf("Océano Pacífico", "Cordillera de los Andes", "Desierto del Sahara"),
                    0,
                    "El océano Pacífico se encuentra al oeste de Chile."
                )
            ),
            pruebaFinal = listOf(
                pregunta(
                    "¿Cuál es una tradición o expresión cultural?",
                    listOf("Una celebración local", "Una señal de tránsito solamente", "Una operación de suma"),
                    0,
                    "Las celebraciones, comidas, música y juegos pueden ser expresiones culturales."
                ),
                pregunta(
                    "¿Para qué sirve un plano?",
                    listOf("Representar un lugar visto desde arriba", "Medir el peso de una persona", "Contar los días del mes"),
                    0,
                    "Un plano representa un espacio y permite ubicar elementos."
                ),
                pregunta(
                    "¿Cómo debemos tratar a personas con costumbres diferentes?",
                    listOf("Con respeto", "Con burlas", "Evitando escucharlas"),
                    0,
                    "Respetar la diversidad permite convivir y aprender de otras personas."
                )
            )
        )
    )

    fun porAsignatura(asignaturaId: Int): List<UnidadAprendizaje> =
        todas.filter { it.asignaturaId == asignaturaId }
            .sortedBy { it.numero }

    fun obtener(asignaturaId: Int, numeroUnidad: Int): UnidadAprendizaje? =
        todas.firstOrNull {
            it.asignaturaId == asignaturaId && it.numero == numeroUnidad
        }

    fun validarCatalogo(): Boolean {
        if (todas.size != CANTIDAD_ASIGNATURAS * CANTIDAD_UNIDADES) return false

        return (1..CANTIDAD_ASIGNATURAS).all { asignaturaId ->
            val unidades = porAsignatura(asignaturaId)
            unidades.size == CANTIDAD_UNIDADES &&
                    unidades.map { it.numero }.toSet() == setOf(1, 2, 3) &&
                    unidades.all {
                        it.objetivos.isNotEmpty() &&
                                it.desafios.size == 2 &&
                                it.pruebaFinal.size == 3 &&
                                it.actividad.alternativas.isNotEmpty()
                    }
        }
    }
}

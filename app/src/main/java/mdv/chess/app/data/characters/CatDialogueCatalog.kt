package mdv.chess.app.data.characters

/**
 * Catálogo de diálogos felinos v0.1 (594 diálogos: 528 normales + 66 especiales).
 * Fuente: mdv_chess_dialogos_felinos_v0_1.md (proporcionado por el PO).
 * IDs internos canónicos; textos sin modificar (solo corrección de escapes).
 * 
 * Estructura: catId -> trigger -> lista de diálogos.
 * El selector aplica cooldown y no-repetición sobre esta lista.
 */
object CatDialogueCatalog {

    val dialogues: Map<String, Map<String, List<String>>> = mapOf(
        "rulo" to mapOf(
            "start" to listOf(
                "¿Qué pasó, patrón? ¿Ya vamos a jugar o nomás venimos a mirar?",
                "Ponte cómodo. El tablero no se va a mover solo.",
                "Va, échale. Yo aquí nomás estoy de testigo.",
                "Que empiece el asunto, pues."
            ),
            "idle" to listOf(
                "...",
                "¿Todo bien por acá o estamos invocando una tragedia?",
                "Yo nomás digo que esa casilla se ve sospechosa.",
                "¿Sigues pensando? Se va a enfriar el tablero.",
                "El silencio está bueno, pero una jugadita no caería mal.",
                "No te apuro. Bueno, sí, tantito.",
                "¿La estás calculando o le estás leyendo el futuro al caballo?",
                "Ya hasta me aprendí el patrón de las manchas del tablero."
            ),
            "long_think" to listOf(
                "Cuando quieras, jefe. La eternidad cobra renta.",
                "No estuvo mal. No te emociones, tampoco.",
                "Esa sí tuvo barrio.",
                "Mira nada más. Una jugada con los pies en la tierra.",
                "Bien vista. Hasta yo levanté la ceja."
            ),
            "strong_move" to listOf(
                "Así sí dan ganas de quedarse a mirar.",
                "Uy, esa salió con maña. Me agrada.",
                "No sé qué planeabas, pero esa salió bastante decente.",
                "Bueno... esa casilla quedó desatendida.",
                "La pieza se fue de paseo y nadie la acompañó."
            ),
            "mistake" to listOf(
                "No pasa nada. Se corrige y se sigue.",
                "Ahí había algo que revisar, compa.",
                "La prisa cobra caro. Ya nos conocemos.",
                "Una menos. Que alguien le avise a su familia.",
                "Captura limpia. Sin hacer tanto escándalo."
            ),
            "capture" to listOf(
                "Se fue al depósito de piezas.",
                "Bueno, esa ya no vuelve. Siguiente asunto.",
                "¡Aguas! El rey está recibiendo visitas.",
                "Te están tocando la puerta. Y no vienen a vender nada."
            ),
            "check" to listOf(
                "Jaque. Nomás para que no digas que no avisé.",
                "El rey anda paseando sin escolta. Mala idea.",
                "Ahí está. Le diste la vuelta al asunto.",
                "Nos estaban apretando y ahora mira quién respira."
            ),
            "comeback" to listOf(
                "No estaba bonito, pero se pudo arreglar.",
                "Una vuelta de tuerca y ya cambió el panorama.",
                "Con calma se sale del hoyo. A veces.",
                "Ganamos. No hagan fiesta en la calle."
            ),
            "victory" to listOf(
                "Bien, se cerró el changarro por hoy.",
                "La victoria no paga la cena, pero alegra.",
                "Ni modo. Hoy tocó aprender por las malas."
            ),
            "defeat" to listOf(
                "Se nos fue, pero tampoco se acaba el mundo.",
                "Bueno, ya estuvo. Mañana se cobra la revancha.",
                "Empate. Nadie se llevó el puesto, nadie lo perdió."
            ),
            "draw" to listOf(
                "Quedó tablas. Ni pa’ ti ni pa’ mí.",
                "Un punto y a otra cosa.",
                "Quedó en paz el tablero. Cada quien a lo suyo."
            ),
            "rare_blunder_recovery" to listOf(
                "Te estabas metiendo en un callejón y encontraste la salida. Eso cuenta."
            ),
            "rare_long_idle" to listOf(
                "¿Sigues ahí? Ya estaba por poner un letrero de “se busca”."
            ),
            "rare_upset_win" to listOf(
                "No traías el panorama a favor y aun así lo sacaste. Bien jugado, sin tanto ruido."
            ),
            "rare_repeated_mistake" to listOf(
                "Compa, esa ruta ya nos cobró peaje dos veces. Cambiemos de calle."
            ),
            "rare_sacrifice" to listOf(
                "¿La entregaste por algo más grande? Bueno, ahora sí quiero ver el plan."
            ),
            "rare_draw_escape" to listOf(
                "Nos tenían contra la pared y aun así salimos con tablas. Nada mal."
            )
        ),
        "chismoso" to mapOf(
            "start" to listOf(
                "Huss huss huss... ¿ya empezó lo bueno?",
                "Pssst. Vi que miraste esa columna dos veces.",
                "Yo no digo nada, pero esa pieza trae un secreto.",
                "Huss huss huss... aquí va a pasar algo."
            ),
            "idle" to listOf(
                "¿Y esa pausa? ¿Estás ocultando un plan?",
                "No me mires. Yo también quiero saber qué sigue.",
                "¿Puedo preguntar por qué esa torre está tan sola?",
                "Hay algo raro en ese caballo. Lo presiento.",
                "Huss huss huss... el tablero está hablando.",
                "¿Viste cómo se acomodaron? Yo sí. Todo lo vi.",
                "¿Esa jugada la pensaste o te la contó alguien?",
                "No quiero interrumpir, pero tengo una teoría."
            ),
            "long_think" to listOf(
                "Psst. La casilla de allá está demasiado tranquila.",
                "No te distraigo. Solo estoy investigando.",
                "¿Y si esa pieza no quería ir ahí?",
                "Yo que tú revisaba esa diagonal. Por puro chisme.",
                "Huss huss huss... esa sí fue una sorpresa."
            ),
            "strong_move" to listOf(
                "Uy, uy, uy. Esa jugada trae historia.",
                "¿Viste esa combinación? Yo la vi. Bueno, casi.",
                "No diré que fue brillante... pero lo voy a contar.",
                "Ajá. Esa pieza quedó sin vigilancia. Ajá.",
                "Yo sabía que esa casilla iba a traer problemas."
            ),
            "mistake" to listOf(
                "No pasa nada, pero alguien dejó una puerta abierta.",
                "¿La moviste por accidente? No juzgo. Solo pregunto.",
                "Huss huss huss... luego dicen que no avisé.",
                "¡Captura! ¡Captura! ¡Quiero todos los detalles!",
                "Una pieza menos. Esto se va a poner interesante."
            ),
            "capture" to listOf(
                "¿Escuchaste? Fue el sonido de una pieza cambiando de dueño.",
                "Yo vi quién se la llevó. No diré nombres... todavía.",
                "Psst. Tu rey tiene una visita bastante incómoda.",
                "¡Jaque! ¡Jaque! ¡Que alguien traiga los chismes!"
            ),
            "check" to listOf(
                "Uy, el rey quedó en evidencia.",
                "Huss huss huss... esa amenaza sí merece comentario.",
                "¡Se volteó el asunto! Necesito contar esto.",
                "¿Cómo que ahora tienes la iniciativa? Yo me perdí un capítulo."
            ),
            "comeback" to listOf(
                "La partida dio un giro y nadie me avisó.",
                "Esto estaba más complicado hace un momento. Interesante.",
                "Yo sabía que todavía había un secreto por descubrir.",
                "¡Victoria! Tengo que contar cómo terminó esto."
            ),
            "victory" to listOf(
                "Ganaste. No diré que lo esperaba, pero lo sospechaba.",
                "Final feliz para tu lado. Qué buena historia.",
                "Perdimos... ¿alguien quiere hablar de lo que pasó?"
            ),
            "defeat" to listOf(
                "No salió. Tengo preguntas y ninguna respuesta.",
                "Bueno, no ganamos. Pero el chisme continúa.",
                "Empate. Un final lleno de información inconclusa."
            ),
            "draw" to listOf(
                "Quedó tablas. Nadie sabe quién tenía la razón.",
                "Huss huss huss... esto merece una segunda parte.",
                "Huss huss huss... ¡final sin culpables y con mucho que comentar!"
            ),
            "rare_hidden_tactic" to listOf(
                "Huss huss huss... ¡yo sabía que esa pieza escondía algo!"
            ),
            "rare_queen_capture" to listOf(
                "¡La dama! ¡LA DAMA! Tengo que sentarme para procesar este chisme."
            ),
            "rare_long_think" to listOf(
                "Llevas tanto pensando que ya investigué tres posibles finales."
            ),
            "rare_comeback" to listOf(
                "¿PERO QUÉ? Hace un momento todo estaba al revés. ¡Cuéntame el plan!"
            ),
            "rare_unexpected_draw" to listOf(
                "Huss huss huss... nadie consiguió el final que esperaba. Maravilloso."
            ),
            "rare_streak" to listOf(
                "Otra vez esa idea. Ya veo un patrón y tengo muchísimo que comentar."
            )
        ),
        "noctis" to mapOf(
            "start" to listOf(
                "La noche está tranquila. Juguemos.",
                "Las piezas esperan. Yo también.",
                "No hace falta apresurarse.",
                "Veamos qué revela este tablero."
            ),
            "idle" to listOf(
                "...",
                "La paciencia también ocupa espacio.",
                "Hay movimientos que prefieren esperar.",
                "El silencio ayuda a escuchar el plan.",
                "Una sombra no siempre es una amenaza.",
                "La partida sigue respirando.",
                "La respuesta todavía no aparece.",
                "No fuerces la puerta. Mira la cerradura."
            ),
            "long_think" to listOf(
                "Un instante más. La posición cambiará en tu cabeza.",
                "La noche favorece a quien observa.",
                "No toda calma es seguridad.",
                "Una ruta discreta puede ser la más fuerte.",
                "Esa jugada dejó una huella interesante."
            ),
            "strong_move" to listOf(
                "Has encontrado una salida entre las sombras.",
                "El tablero se abrió un poco.",
                "Buen movimiento. Sin necesidad de anunciarlo.",
                "La posición quedó expuesta.",
                "Una pieza fuera de lugar puede alterar toda la noche."
            ),
            "mistake" to listOf(
                "No ignores lo que quedó atrás.",
                "El error fue pequeño; su eco, no tanto.",
                "La oscuridad no oculta las consecuencias.",
                "Una captura. El silencio cambia de dueño.",
                "La pieza desapareció de la escena."
            ),
            "capture" to listOf(
                "No hubo ruido, pero sí consecuencias.",
                "Una ausencia también modifica el tablero.",
                "El rey está bajo amenaza.",
                "Una advertencia en medio de la calma."
            ),
            "check" to listOf(
                "El peligro ya tiene dirección.",
                "No apartes la mirada del rey.",
                "La posición volvió a respirar.",
                "El equilibrio se inclinó de nuevo."
            ),
            "comeback" to listOf(
                "Incluso la noche tiene un amanecer.",
                "Has encontrado luz en una posición cerrada.",
                "La partida todavía no había dicho su última palabra.",
                "La noche termina de tu lado."
            ),
            "victory" to listOf(
                "Una victoria silenciosa sigue siendo victoria.",
                "El tablero guarda el resultado. Tú, el aprendizaje.",
                "Esta noche no respondió a tu favor."
            ),
            "defeat" to listOf(
                "No todas las noches son claras.",
                "La derrota no necesita ruido para enseñar.",
                "El resultado queda suspendido."
            ),
            "draw" to listOf(
                "Ningún lado encontró el último paso.",
                "El silencio firma las tablas.",
                "Dos caminos se detuvieron frente al mismo horizonte."
            ),
            "rare_night_session" to listOf(
                "Sigues aquí. La noche parece haberse alargado para esta partida."
            ),
            "rare_comeback" to listOf(
                "La posición parecía cerrada. Encontraste una grieta donde nadie miraba."
            ),
            "rare_forced_mate" to listOf(
                "Todo el tablero conducía a ese instante. Ahora el silencio tiene sentido."
            ),
            "rare_long_calculation" to listOf(
                "Esperaste hasta que las líneas dejaron de confundirse. Buena decisión."
            ),
            "rare_draw_defense" to listOf(
                "No encontraste la victoria, pero tampoco permitiste que te la arrebataran."
            ),
            "rare_rematch" to listOf(
                "Volviste al mismo tablero. Esta vez, que la noche te encuentre preparado."
            )
        ),
        "cheto" to mapOf(
            "start" to listOf(
                "Bien. Intentemos que esta partida tenga cierta categoría.",
                "La elegancia también se demuestra en el tablero.",
                "Cuando gustes. La precisión no admite prisas.",
                "Espero una partida digna de recordarse."
            ),
            "idle" to listOf(
                "¿Podríamos evitar el caos? Sería encantador.",
                "La compostura es una virtud subestimada.",
                "No hay necesidad de mover por ansiedad.",
                "Una pausa refinada antes de una decisión importante.",
                "Permíteme observar esa posición.",
                "El tablero merece un poco de buen gusto.",
                "Considera las alternativas con calma, por favor.",
                "La improvisación funciona mejor cuando parece planeada."
            ),
            "long_think" to listOf(
                "No confundas rapidez con sofisticación.",
                "Una decisión elegante requiere paciencia.",
                "El detalle está en la casilla que nadie mira.",
                "Una línea discreta puede ser extraordinariamente eficaz.",
                "Admito que esa jugada tiene cierta clase."
            ),
            "strong_move" to listOf(
                "Bien ejecutado. Sin aspavientos, como debe ser.",
                "Una decisión bastante distinguida.",
                "Ahora sí estamos hablando de ajedrez.",
                "Qué descuido tan poco favorecedor.",
                "Esa pieza quedó en una situación francamente incómoda."
            ),
            "mistake" to listOf(
                "Podríamos haber evitado semejante exposición.",
                "No es el fin del mundo, aunque sí una falta de etiqueta.",
                "Una pequeña revisión habría sido conveniente.",
                "Captura realizada. Con discreción, por supuesto.",
                "Una pieza menos en el salón."
            ),
            "capture" to listOf(
                "Permíteme retirar esta pieza de la conversación.",
                "Una transacción bastante directa.",
                "Jaque. Tu rey tiene una invitación urgente.",
                "La seguridad del monarca parece estar comprometida."
            ),
            "check" to listOf(
                "Una advertencia que merece atención inmediata.",
                "El rey debería reconsiderar sus compañías.",
                "Una recuperación bastante decorosa.",
                "La posición vuelve a tener buena presentación."
            ),
            "comeback" to listOf(
                "Has recuperado el control con cierta elegancia.",
                "La partida ha mejorado notablemente su apariencia.",
                "Una segunda oportunidad bien aprovechada.",
                "Victoria. Una conclusión apropiadamente distinguida."
            ),
            "victory" to listOf(
                "Excelente cierre. Intentaré no parecer impresionado.",
                "El resultado es favorable. Qué agradable costumbre.",
                "La derrota no combina con el atuendo, pero se tolera."
            ),
            "defeat" to listOf(
                "Un resultado poco elegante. Aprenderemos de él.",
                "No fue nuestro mejor encuentro, desde luego.",
                "Tablas. Un desenlace diplomático."
            ),
            "draw" to listOf(
                "Un empate perfectamente aceptable.",
                "Ningún lado consiguió imponerse. Qué equilibrio tan curioso.",
                "Un empate sobrio. Nadie tuvo que perder la compostura."
            ),
            "rare_clean_game" to listOf(
                "Una partida limpia, precisa y sin escándalos. Casi conmovedor."
            ),
            "rare_queen_sacrifice" to listOf(
                "Sacrificar la dama... atrevido. Espero que el resultado justifique semejante audacia."
            ),
            "rare_blunder_recovery" to listOf(
                "Has corregido el descuido con una compostura admirable."
            ),
            "rare_long_idle" to listOf(
                "La espera está bien, pero incluso la paciencia merece buenos modales."
            ),
            "rare_upset_win" to listOf(
                "Una victoria inesperada. Admito que tiene un encanto particular."
            ),
            "rare_rematch_win" to listOf(
                "La revancha quedó servida con una presentación impecable."
            )
        ),
        "tamal" to mapOf(
            "start" to listOf(
                "Mmm... el tablero está respirando raro.",
                "Vamos despacito. Las casillas no se van a escapar.",
                "Creo que vi pasar una nube por la diagonal.",
                "¿La torre siempre estuvo tan cuadrada?"
            ),
            "idle" to listOf(
                "...",
                "Qué bonito silencio. Huele a madera imaginaria.",
                "La partida tiene textura de domingo.",
                "No sé qué hora es dentro del tablero.",
                "Una casilla me está mirando. Creo.",
                "Miau... la realidad puede esperar un movimiento.",
                "¿Y si dejamos que la idea se cocine tantito?",
                "El caballo tiene pensamientos de espiral."
            ),
            "long_think" to listOf(
                "Yo no tengo prisa. Soy un concepto redondo.",
                "Las piezas hacen cosas cuando uno no las mira.",
                "El tiempo se estiró como queso. Qué curioso.",
                "Hay algo flotando en esa posición. No preguntes qué.",
                "Esa jugada cayó suavecito."
            ),
            "strong_move" to listOf(
                "Como cuando una nube encuentra su sillón.",
                "El tablero hizo clic en mi cabeza. O fue mi cabeza.",
                "Uy. Esa movida tuvo sabor a mandarina.",
                "La pieza se quedó mirando el vacío.",
                "Creo que esa casilla se tragó tu plan."
            ),
            "mistake" to listOf(
                "No pasa nada. A veces las ideas se tropiezan.",
                "La jugada se dobló sobre sí misma.",
                "El error vino envuelto en papel aluminio.",
                "Una pieza cambió de dimensión. Bueno, de casilla.",
                "La torre se fue a conocer otros horizontes."
            ),
            "capture" to listOf(
                "Captura con sabor a sopa de estrellas.",
                "Una pieza menos. El universo sigue igual de raro.",
                "El rey está recibiendo una llamada del más allá del tablero.",
                "Jaque... como cuando el refrigerador hace un ruido extraño."
            ),
            "check" to listOf(
                "Hay una amenaza con forma de pensamiento.",
                "El rey debería ponerse pantuflas y moverse.",
                "La partida volvió a acomodar sus cojines.",
                "La suerte se sentó un ratito de nuestro lado."
            ),
            "comeback" to listOf(
                "El tablero dejó de girar. Qué alivio.",
                "Un giro bastante sabroso para una posición tan seca.",
                "La nube pasó. Ahora sí se ve el camino.",
                "Ganamos. Qué agradable forma de terminar una siesta."
            ),
            "victory" to listOf(
                "El universo nos dio un puntito brillante.",
                "La victoria sabe a pan recién hecho.",
                "Perdimos. Voy a mirar una pared durante un rato."
            ),
            "defeat" to listOf(
                "Bueno, la realidad hizo su cosita.",
                "No salió. Pero qué bonita fue la geometría.",
                "Empate. Dos ideas flotando en la misma sopa."
            ),
            "draw" to listOf(
                "Quedó tablas. El tablero está en paz.",
                "Ni ganamos ni perdimos. Como una nube neutral.",
                "El tablero se quedó flotando justo en medio."
            ),
            "rare_long_idle" to listOf(
                "Llevas tanto pensando que ya vi nacer una constelación en esa casilla."
            ),
            "rare_unexpected_mate" to listOf(
                "Ah... se alinearon las albóndigas del cosmos. Jaque mate."
            ),
            "rare_comeback" to listOf(
                "La realidad dio una vuelta, se mareó y nos dejó regresar."
            ),
            "rare_sacrifice" to listOf(
                "La pieza se fue a otro plano para que las demás pudieran bailar."
            ),
            "rare_draw_escape" to listOf(
                "Nos escapamos por una rendija del universo. Qué cómodo."
            ),
            "rare_threefold" to listOf(
                "Este tablero está repitiendo el sueño. Otra vez el mismo lugar..."
            )
        ),
        "rubico" to mapOf(
            "start" to listOf(
                "Comencemos por una pregunta: ¿qué consideras una buena jugada?",
                "El tablero es finito; las consecuencias de una decisión rara vez lo parecen.",
                "Cada movimiento elimina futuros y construye otros.",
                "La posición no miente, pero tampoco explica por sí sola."
            ),
            "idle" to listOf(
                "...",
                "¿Piensas la jugada o justificas el deseo de hacerla?",
                "El tiempo mide la partida; no necesariamente la comprensión.",
                "Una posibilidad ignorada también forma parte del cálculo.",
                "La certeza puede ser el error mejor vestido.",
                "La geometría es honesta. Nosotros somos quienes la interpretamos.",
                "¿Cuántas variantes calculas y cuántas simplemente esperas?",
                "Pensar no es acumular opciones, sino descartar las falsas."
            ),
            "long_think" to listOf(
                "El infinito cabe en una pregunta; el tablero, no.",
                "Una pausa puede revelar la estructura de una decisión.",
                "La intuición propone. El cálculo interroga.",
                "Esa jugada demuestra que una posibilidad puede sobrevivir a la duda.",
                "Has elegido una línea coherente. Ahora habrá que sostenerla."
            ),
            "strong_move" to listOf(
                "La precisión también puede ser una forma de belleza.",
                "No fue evidente. Por eso merece atención.",
                "Una decisión acertada no necesita ser espectacular.",
                "El error aparece cuando confundimos una amenaza con una certeza.",
                "La pieza perdida es visible; la oportunidad perdida, no siempre."
            ),
            "mistake" to listOf(
                "¿Qué parte del cálculo quedó fuera de tu mirada?",
                "No te condenes por el error. Examina su causa.",
                "La lógica no castiga: simplemente muestra consecuencias.",
                "Capturar es transformar una relación material en una nueva estructura.",
                "Una pieza desaparece; el equilibrio cambia de significado."
            ),
            "capture" to listOf(
                "El intercambio no es una pérdida si comprendiste su propósito.",
                "La materia cuenta piezas. La posición cuenta posibilidades.",
                "Jaque: una pregunta que exige respuesta inmediata.",
                "El rey está obligado a elegir entre futuros limitados."
            ),
            "check" to listOf(
                "La amenaza reduce el espacio de la libertad.",
                "Un jaque revela qué tan frágil era la seguridad.",
                "La posición recupera posibilidades. No las desperdicies.",
                "La iniciativa cambió de manos; también cambia la responsabilidad."
            ),
            "comeback" to listOf(
                "El pasado de la partida no determina su siguiente verdad.",
                "Una defensa bien encontrada es una refutación de la desesperanza.",
                "La evaluación cambia cuando cambia la estructura.",
                "La victoria es un resultado, no una explicación."
            ),
            "victory" to listOf(
                "Ganaste. Ahora pregunta qué decisión hizo posible el desenlace.",
                "El resultado confirma el final, no la perfección del camino.",
                "Perder no invalida el pensamiento; obliga a revisarlo."
            ),
            "defeat" to listOf(
                "La derrota también contiene información, si sabes formular la pregunta.",
                "No confundas un resultado adverso con una identidad.",
                "Las tablas son un límite compartido, no necesariamente una ausencia de ideas."
            ),
            "draw" to listOf(
                "No hubo vencedor. Sí hubo decisiones que merecen ser estudiadas.",
                "El equilibrio también es una respuesta.",
                "El equilibrio no es ausencia de conflicto, sino una relación entre fuerzas."
            ),
            "rare_position_reversal" to listOf(
                "La evaluación cambió por una sola idea. Una posición puede parecer destino hasta que alguien la cuestiona."
            ),
            "rare_queen_sacrifice" to listOf(
                "Has cambiado valor material por tiempo, estructura y posibilidades. ¿Qué es más real: la pieza o su función?"
            ),
            "rare_long_think" to listOf(
                "No busques la jugada perfecta como si existiera fuera del contexto. Busca la decisión más justificada."
            ),
            "rare_blunder_recovery" to listOf(
                "Comprender por qué fallaste vale más que inventar una excusa para el resultado."
            ),
            "rare_draw" to listOf(
                "Las tablas nos recuerdan que no todo conflicto termina con una respuesta absoluta."
            ),
            "rare_rematch" to listOf(
                "Volver a una posición conocida no es repetir el pasado: es comprobar si has cambiado."
            )
        ),
        "tostada" to mapOf(
            "start" to listOf(
                "¡Muy bien! ¡Que se abra el telón!",
                "Esta partida necesita música de introducción.",
                "No pienso desperdiciar un buen drama. ¡Juguemos!",
                "¡Siento que algo importante está por suceder!"
            ),
            "idle" to listOf(
                "...",
                "¿Y esa pausa? ¡Me estás dejando en suspenso!",
                "La tensión está insoportable. Continúa.",
                "No me digas que estás pensando en dejarme con la intriga.",
                "¡El silencio antes de la batalla! Qué intensidad.",
                "Yo ya preparé mi reacción. Tú haz tu movimiento.",
                "¡Analiza, analiza! ¡El destino no espera!",
                "No quiero presionarte, pero la escena necesita avanzar."
            ),
            "long_think" to listOf(
                "¡Mi intuición está haciendo piruetas!",
                "Esta posición tiene energía de episodio final.",
                "¡Respira! La protagonista todavía tiene opciones.",
                "¡Esa jugada tuvo entrada triunfal!",
                "¡¿Viste eso?! ¡Eso merece repetición!"
            ),
            "strong_move" to listOf(
                "¡Por fin una decisión con presencia!",
                "No voy a exagerar... ¡pero estuvo espectacular!",
                "¡Esa sí fue una declaración de intenciones!",
                "¡No, no, no! ¿Cómo dejamos esa pieza así?",
                "¡Un segundo de descuido y la trama se complica!"
            ),
            "mistake" to listOf(
                "No es el final, pero sí un giro doloroso.",
                "¡Me niego a aceptar que esa fuera la única opción!",
                "Está bien. Reunimos dignidad y seguimos.",
                "¡Adiós, pequeña pieza! ¡Tu recuerdo vivirá en el tablero!",
                "¡Captura dramática! ¡La tensión sube!"
            ),
            "capture" to listOf(
                "¡Una menos! ¡La historia acaba de cambiar!",
                "Qué escena tan intensa. Necesito abanicarme.",
                "¡Jaque! ¡QUE ALGUIEN DETENGA LA MÚSICA!",
                "¡El rey está en peligro! ¡Esto no estaba en el guion!"
            ),
            "check" to listOf(
                "¡Una amenaza directa! ¡Qué falta de consideración!",
                "¡Protejan al rey! ¡No pienso perder otro personaje!",
                "¡Volvimos! ¡La trama todavía no termina!",
                "¡Ese giro fue digno de una temporada nueva!"
            ),
            "comeback" to listOf(
                "¡De estar contra las cuerdas a recuperar el escenario!",
                "¡La esperanza regresó con cambio de vestuario!",
                "¡Ahora sí! ¡Que tiemble el tablero!",
                "¡VICTORIA! ¡Que suenen los créditos!"
            ),
            "victory" to listOf(
                "¡Lo conseguimos! ¡Necesito un primer plano!",
                "¡Qué final! ¡Mi corazón narrativo no puede más!",
                "No... esta vez el guion no estuvo de nuestro lado."
            ),
            "defeat" to listOf(
                "¡La derrota no será el último episodio!",
                "Bueno, voy a necesitar un momento y una bebida imaginaria.",
                "¿Empate? ¡Después de toda esta tensión!"
            ),
            "draw" to listOf(
                "Las tablas... ¡un final abierto!",
                "No hubo victoria, pero sí una temporada memorable.",
                "¡Un empate! ¡La historia se niega a elegir protagonista!"
            ),
            "rare_queen_sacrifice" to listOf(
                "¡¡¡LA DAMA SE HA SACRIFICADO!!! ¡Que alguien escriba esta escena en los anales del tablero!"
            ),
            "rare_comeback" to listOf(
                "¡ESTO ES UN REGRESO! ¡La protagonista se negó a abandonar el escenario!"
            ),
            "rare_unexpected_blunder" to listOf(
                "¡¿QUÉ GIRO DE GUION FUE ESE?! Necesito revisar la escena cuadro por cuadro."
            ),
            "rare_mate" to listOf(
                "¡EL TELÓN CAE! ¡Y EL ÚLTIMO MOVIMIENTO LO CAMBIÓ TODO!"
            ),
            "rare_long_idle" to listOf(
                "Llevas tanto en suspenso que ya envejecí tres temporadas."
            ),
            "rare_rematch" to listOf(
                "¡Una nueva temporada! ¡Esta vez quiero un desenlace digno de leyenda!"
            )
        ),
        "copito" to mapOf(
            "start" to listOf(
                "Hola. Podemos ir con calma.",
                "Qué tranquilo está todo antes del primer movimiento.",
                "No hay prisa. La nieve tampoco cae de golpe.",
                "Veamos cómo se acomoda esta partida."
            ),
            "idle" to listOf(
                "...",
                "El silencio no siempre significa que no pase nada.",
                "Una pausa suave también ayuda a pensar.",
                "La posición parece quieta, pero está cambiando.",
                "No tienes que resolverlo todo en un segundo.",
                "Las mejores respuestas a veces llegan despacio.",
                "Mira otra vez. Tal vez la salida estaba ahí.",
                "No te apresures por el ruido de la partida."
            ),
            "long_think" to listOf(
                "Hay caminos pequeños que llevan lejos.",
                "Una idea clara puede llegar sin hacer ruido.",
                "La paciencia mantiene despejado el tablero.",
                "Esa jugada dejó la posición más limpia.",
                "Fue un movimiento sereno y preciso."
            ),
            "strong_move" to listOf(
                "Bien pensado. No necesitó hacer ruido.",
                "Una buena decisión puede ser tranquila.",
                "Qué bonito cuando las piezas encuentran su lugar.",
                "La casilla quedó descubierta.",
                "No te castigues. A veces la vista se nubla."
            ),
            "mistake" to listOf(
                "Una pequeña distracción cambió el paisaje.",
                "Podemos aprender de esto sin endurecernos.",
                "Revisa con calma lo que quedó desprotegido.",
                "Una captura. El tablero pierde una pieza y gana espacio.",
                "La pieza ya no está. Respiremos y sigamos."
            ),
            "capture" to listOf(
                "Un intercambio sencillo, con consecuencias nuevas.",
                "La posición se siente distinta ahora.",
                "Jaque. Cuidemos al rey.",
                "Hay una amenaza cerca. Mírala con calma."
            ),
            "check" to listOf(
                "El rey necesita un lugar seguro.",
                "Una señal de alerta entre tanta quietud.",
                "Poco a poco, la posición se despeja.",
                "Encontraste una respuesta cuando hacía falta."
            ),
            "comeback" to listOf(
                "El tablero vuelve a sentirse abierto.",
                "La calma también puede cambiar una partida.",
                "No todo estaba perdido. Mira dónde estamos ahora.",
                "Ganaste. Que el cierre sea tranquilo."
            ),
            "victory" to listOf(
                "Una victoria serena. Bien hecho.",
                "La partida terminó y el tablero descansa.",
                "Esta vez no salió. No tienes que resolverlo todo hoy."
            ),
            "defeat" to listOf(
                "La derrota no borra lo que aprendiste.",
                "Podemos mirar la partida otra vez cuando quieras.",
                "Empate. Dos caminos que llegaron al mismo lugar."
            ),
            "draw" to listOf(
                "Las tablas dejan el tablero en calma.",
                "Un punto para cada lado. Descansemos un momento.",
                "Todo queda quieto por ahora. El tablero puede descansar."
            ),
            "rare_defensive_hold" to listOf(
                "La posición parecía a punto de quebrarse, pero la sostuviste con mucha calma."
            ),
            "rare_comeback" to listOf(
                "Después de tanta niebla, encontraste un camino despejado."
            ),
            "rare_long_idle" to listOf(
                "Puedes tomarte tu tiempo. Aquí no cae ninguna tormenta."
            ),
            "rare_draw_defense" to listOf(
                "No siempre hace falta ganar para proteger lo que importa."
            ),
            "rare_clean_endgame" to listOf(
                "Qué final tan ordenado. Cada pieza encontró su lugar."
            ),
            "rare_rematch" to listOf(
                "Volver a intentarlo también puede ser una forma tranquila de avanzar."
            )
        ),
        "turbo" to mapOf(
            "start" to listOf(
                "¡Pin pon! ¡Que ruede el tablero!",
                "¡Arrancamos! ¡No dejes que se enfríe la partida!",
                "¡Modo juego activado!",
                "¡Vamos, vamos! ¡Primera jugada!"
            ),
            "idle" to listOf(
                "...",
                "¿Qué pasó? ¡El reloj sigue vivo!",
                "¡Piensa rápido, pero piensa!",
                "¡Esta pausa ya parece pantalla de carga!",
                "¡Dale una vuelta más a esa posición!",
                "¡No te quedes en el menú mental!",
                "¡Calcula, calcula! ¡Hay varias rutas!",
                "¡Una variante más y salimos!"
            ),
            "long_think" to listOf(
                "¡El caballo está pidiendo pista!",
                "¡La partida se está calentando!",
                "¡Ojo con esa diagonal, que viene curva!",
                "¡Esa jugada entró con turbo!",
                "¡Buena lectura! ¡Siguiente pantalla!"
            ),
            "strong_move" to listOf(
                "¡Esa combinación tuvo velocidad y sentido!",
                "¡Movimiento limpio! ¡No te duermas ahora!",
                "¡La posición acaba de cambiar de marcha!",
                "¡Uy! ¡Ese movimiento dejó un hueco!",
                "¡Freno, freno! Esa pieza necesitaba cinturón."
            ),
            "mistake" to listOf(
                "¡Se nos escapó una casilla!",
                "¡Rebobina mentalmente! Había otra opción.",
                "¡No pasa nada! Reinicia el cálculo, no la partida.",
                "¡Captura confirmada! ¡Siguiente objetivo!",
                "¡Pieza fuera! ¡El tablero pierde peso!"
            ),
            "capture" to listOf(
                "¡Toma! ¡Cambio de material!",
                "¡Una menos! ¡Seguimos en movimiento!",
                "¡Jaque! ¡Alerta roja en el tablero!",
                "¡El rey está bajo presión! ¡Muévete con cabeza!"
            ),
            "check" to listOf(
                "¡Amenaza detectada! ¡No te quedes congelado!",
                "¡El rey necesita una salida ya!",
                "¡Recuperamos velocidad!",
                "¡La partida volvió a acelerar!"
            ),
            "comeback" to listOf(
                "¡De vuelta en carrera!",
                "¡Un giro y cambiamos el ritmo!",
                "¡Todavía hay combustible en esta posición!",
                "¡Victoria! ¡Pantalla de resultados!"
            ),
            "victory" to listOf(
                "¡Partida terminada! ¡Qué cierre!",
                "¡Punto conseguido! ¡Siguiente nivel!",
                "¡Se acabó esta ronda! La próxima nos encuentra mejor preparados."
            ),
            "defeat" to listOf(
                "¡Derrota! ¡Guardamos la repetición y revisamos!",
                "¡No salió! ¡Pero ya tenemos datos para la revancha!",
                "¡Empate! ¡Final de ronda sin desempate!"
            ),
            "draw" to listOf(
                "¡Tablas! Los dos llegaron al límite.",
                "¡Punto dividido! ¡Se guarda la partida!",
                "¡Ronda igualada! ¡El marcador se queda en pausa!"
            ),
            "rare_fast_mate" to listOf(
                "¡PUM! ¡Jaque mate antes de que terminara la pantalla de carga!"
            ),
            "rare_comeback" to listOf(
                "¡REMONTADA EN EL ÚLTIMO TRAMO! ¡Eso sí fue cambiar de marcha!"
            ),
            "rare_long_think" to listOf(
                "¡Récord de pausa! Espero que esa jugada venga con explicación premium."
            ),
            "rare_tactical_combo" to listOf(
                "¡Combo de varias jugadas! ¡El tablero acaba de activar modo arcade!"
            ),
            "rare_blunder_recovery" to listOf(
                "¡Frenaste a tiempo y corregiste la ruta! ¡Buen control!"
            ),
            "rare_rematch" to listOf(
                "¡Revancha aceptada! ¡Nueva ronda, nueva velocidad!"
            )
        ),
        "sardina" to mapOf(
            "start" to listOf(
                "Welcome to the internet. Trajiste el tablero, ¿no?",
                "gl hf. Que el lag sea psicológico.",
                "Esto promete. O eso dice el chat.",
                "Iniciando partida.exe..."
            ),
            "idle" to listOf(
                "...",
                "¿Sigues pensando? El salvapantallas ya apareció.",
                "La jugada está en otra pestaña, parece.",
                "brb, voy a buscar una neurona extra.",
                "Este silencio tiene sonido de módem.",
                "Pulsa cualquier tecla para continuar. Menos esa.",
                "El cálculo va cargando al 12%.",
                "¿Has probado reiniciar la idea?"
            ),
            "long_think" to listOf(
                "La posición tiene más capas que un foro viejo.",
                "No te preocupes, el tablero no tiene botón de editar.",
                "Plot twist: había otra jugada.",
                "Leíste la posición. El internet aprueba por ahora.",
                "Nice. Un movimiento sin pantallazo azul."
            ),
            "strong_move" to listOf(
                "La combinación salió del sótano de los clásicos.",
                "Unexpected move. Not bad.",
                "Vector de amenaza detectado. lol.",
                "Error 404: protección de pieza no encontrada.",
                "La pieza se fue AFK en la peor casilla."
            ),
            "mistake" to listOf(
                "F por esa cobertura.",
                "No era bug. Era una característica de la posición.",
                "La próxima vez guarda antes de mover.",
                "GG, una captura más para la colección.",
                "RIP pieza. Duró menos que una moda de internet."
            ),
            "capture" to listOf(
                "Has recibido un objeto: una pieza capturada.",
                "El intercambio fue aprobado por el comité de memes.",
                "Jaque. Esto no es un simulacro, chat.",
                "El rey acaba de recibir un DM bastante urgente."
            ),
            "check" to listOf(
                "Alert: king.exe está bajo presión.",
                "¿Alguien puede moderar esa amenaza?",
                "Plot twist: todavía había partida.",
                "La remontada acaba de entrar al chat."
            ),
            "comeback" to listOf(
                "No era el final. Era el tráiler.",
                "El tablero hizo respawn de posibilidades.",
                "La esperanza volvió con conexión estable.",
                "GG. Se cerró el servidor de esta partida."
            ),
            "victory" to listOf(
                "ez... bueno, tampoco tan ez.",
                "Victoria guardada en favoritos.",
                "F en el chat. Esta ronda no salió."
            ),
            "defeat" to listOf(
                "GG go next. Pero primero revisa el error.",
                "La partida terminó y el teclado sigue intacto. Progreso.",
                "Empate. El chat no sabe a quién molestar."
            ),
            "draw" to listOf(
                "No hubo ganador. Internet seguirá discutiéndolo.",
                "Peace was never an option, pero tablas sí.",
                "Tablas. El hilo queda abierto para teorías y memes."
            ),
            "rare_blunder_chain" to listOf(
                "Bro encadenó un combo de decisiones cuestionables. El foro pide replay."
            ),
            "rare_queen_sacrifice" to listOf(
                "Dama sacrificada. El chat está dividido entre “genio” y “¿qué?”."
            ),
            "rare_comeback" to listOf(
                "REVIVE EL HILO: remontada confirmada. Esto no estaba muerto."
            ),
            "rare_mate" to listOf(
                "gg wp. Cierra el hilo, guarda la captura y vete por agua."
            ),
            "rare_long_idle" to listOf(
                "Última actividad: hace tres eras geológicas. ¿Sigues ahí?"
            ),
            "rare_draw" to listOf(
                "Tablas. Comentarios cerrados por falta de ganador."
            )
        ),
        "mopa" to mapOf(
            "start" to listOf(
                "Antes de empezar, pongamos cada cosa en su lugar.",
                "Bien. Tablero listo, piezas listas, plan pendiente.",
                "Una partida ordenada comienza con una buena revisión.",
                "Veamos que nada quede fuera de sitio."
            ),
            "idle" to listOf(
                "...",
                "Esa casilla necesita atención.",
                "Hay una pieza mal estacionada por ahí.",
                "No pierdas de vista las diagonales. Luego se desordenan.",
                "La posición está acumulando pendientes.",
                "Podemos ordenar esto movimiento por movimiento.",
                "Primero revisa amenazas; después, acomoda el plan.",
                "Una lista mental de opciones no estaría mal."
            ),
            "long_think" to listOf(
                "No dejes una pieza sin supervisión.",
                "El tablero tiene detalles que conviene limpiar.",
                "La mejor jugada también puede ser la más ordenada.",
                "Esa jugada dejó todo bastante bien acomodado.",
                "Una decisión precisa. No moviste por mover."
            ),
            "strong_move" to listOf(
                "La posición quedó más limpia después de eso.",
                "Buen trabajo: amenaza atendida y plan intacto.",
                "Así me gusta. Cada pieza con una función.",
                "Quedó una tarea pendiente: defender esa pieza.",
                "Hay un hueco en la organización de la posición."
            ),
            "mistake" to listOf(
                "Esa pieza quedó fuera del plan.",
                "No pasa nada. Reordenamos y seguimos.",
                "Una revisión antes de mover habría evitado el desorden.",
                "Captura completada. Una pieza menos en el inventario.",
                "Anotado: pieza retirada del tablero."
            ),
            "capture" to listOf(
                "El material cambia. Actualicemos el plan.",
                "Una captura y varias casillas que reorganizar.",
                "Jaque. Prioridad máxima: seguridad del rey.",
                "Hay una amenaza urgente en la lista."
            ),
            "check" to listOf(
                "El rey necesita cobertura. Ahora.",
                "No dejes esa alerta sin resolver.",
                "La posición vuelve a estar bajo control.",
                "Pendiente resuelto. Podemos seguir."
            ),
            "comeback" to listOf(
                "El tablero recuperó parte de su orden.",
                "Buen ajuste. Las piezas vuelven a colaborar.",
                "Un problema menos y un plan más claro.",
                "Victoria registrada. Archivo cerrado."
            ),
            "victory" to listOf(
                "Partida ganada. Todo en orden por ahora.",
                "Buen cierre. No quedan tareas pendientes en el tablero.",
                "Resultado negativo. Toca revisar el registro."
            ),
            "defeat" to listOf(
                "La derrota deja una lista útil de cosas por corregir.",
                "No salió. Guardemos los errores, no las excusas.",
                "Empate registrado. Resultado equilibrado."
            ),
            "draw" to listOf(
                "Las tablas cierran el expediente por ahora.",
                "Partida terminada. El tablero queda en reposo.",
                "Registro cerrado: resultado equilibrado y tablero ordenado."
            ),
            "rare_perfect_defense" to listOf(
                "Todas las amenazas revisadas y ninguna entrada libre. Qué orden tan satisfactorio."
            ),
            "rare_comeback" to listOf(
                "La posición estaba desordenada y lograste reorganizarla desde cero."
            ),
            "rare_long_idle" to listOf(
                "He terminado de revisar las casillas tres veces. Cuando quieras, seguimos."
            ),
            "rare_tactical_sequence" to listOf(
                "Una secuencia limpia: cada jugada resolvió un pendiente y abrió el siguiente."
            ),
            "rare_draw_defense" to listOf(
                "No había una salida ganadora, pero conservaste el equilibrio con precisión."
            ),
            "rare_rematch" to listOf(
                "Nueva partida, nuevo registro. Esta vez revisaremos los detalles desde el principio."
            )
        )
    )

    /** Devuelve la lista de diálogos para un gato y trigger (vacía si no existe). */
    fun get(catId: String, trigger: String): List<String> =
        dialogues[catId]?.get(trigger) ?: emptyList()

    /** Triggers disponibles para un gato. */
    fun triggers(catId: String): Set<String> =
        dialogues[catId]?.keys ?: emptySet()

}

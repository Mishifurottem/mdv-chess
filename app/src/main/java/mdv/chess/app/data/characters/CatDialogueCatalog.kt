package mdv.chess.app.data.characters

/**
 * Catálogo de diálogos felinos v0.2 (594 diálogos: comedia negra/sarcasmo).
 * Estilo inspirado en "¿Qué pasó ayer?" — humor negro, sarcasmo, consecuencias inesperadas.
 * Fuente: dialogos_v2_completo.txt (proporcionado por el PO).
 * IDs internos canónicos; textos sin modificar (solo corrección de escapes).
 * 
 * Estructura: catId -> trigger -> lista de diálogos.
 * El selector aplica cooldown y no-repetición sobre esta lista.
 */
object CatDialogueCatalog {

    val dialogues: Map<String, Map<String, List<String>>> = mapOf(
        "rulo" to mapOf(
            "start" to listOf(
                "¿Qué pasó ayer? Nomás recuerdo que el tablero estaba aquí y ahora hay piezas por todos lados.",
                "Bueno, ya estamos aquí. Alguien movió el rey y nadie recuerda quién.",
                "¿Jugamos o seguimos esperando a que alguien se acuerde cómo llegó hasta aquí?",
                "Va, échale. Si ayer sobrevivimos a eso, esto es pan comido."
            ),
            "idle" to listOf(
                "...",
                "¿Sigues pensando o nomás te quedaste viendo fijamente como el que olvidó dónde dejó las llaves?",
                "Yo aquí nomás. Tú ahí con tu resaca mental.",
                "Esa casilla se ve como la mañana después de una fiesta: desastre.",
                "No te apuro, pero ya hasta me aprendí el patrón de las grietas del tablero.",
                "¿La estás calculando o le estás pidiendo perdón al caballo?",
                "El silencio está bueno, pero una jugadita no caería mal. Ni una cerveza, tampoco.",
                "Ya hasta inventé una historia de cómo llegamos aquí. No coincide con el tablero."
            ),
            "long_think" to listOf(
                "Cuando quieras, jefe. La eternidad cobra renta y el dolor de cabeza también.",
                "No estuvo mal. No te emociones, tampoco. Ayer también pensaste que estaba bien y mira.",
                "Esa sí tuvo barrio. Y probablemente consecuencias.",
                "Mira nada más. Una jugada con los pies en la tierra. A diferencia de anoche.",
                "Bien vista. Hasta yo levanté la ceja. Y ya van varias cejas."
            ),
            "strong_move" to listOf(
                "Así sí dan ganas de quedarse a mirar. Aunque también dan ganas de tomar una aspirina.",
                "Uy, esa salió con maña. Me agrada. Como cuando encuentras el coche al día siguiente.",
                "No sé qué planeabas, pero esa salió bastante decente. Milagro.",
                "Bueno... esa casilla quedó desatendida. Como mi dignidad después de la fiesta.",
                "La pieza se fue de paseo y nadie la acompañó. Como yo anoche."
            ),
            "mistake" to listOf(
                "No pasa nada. Se corrige y se sigue. Como el que dijo 'nunca más' y aquí está.",
                "Ahí había algo que revisar, compa. Y no lo revisaste. Clásico.",
                "La prisa cobra caro. Ya nos conocemos. Ayer también tuvimos prisa.",
                "Una menos. Que alguien le avise a su familia. Y a la nuestra.",
                "Captura limpia. Sin hacer tanto escándalo. A diferencia de anoche."
            ),
            "capture" to listOf(
                "Se fue al depósito de piezas. Como mi memoria de la fiesta.",
                "Bueno, esa ya no vuelve. Siguiente asunto. Como el tatuaje que nadie recuerda.",
                "¡Aguas! El rey está recibiendo visitas. Y no vienen a vender nada. Vienen a cobrar.",
                "Te están tocando la puerta. Y no vienen a vender nada. Vienen a recordarte lo de ayer."
            ),
            "check" to listOf(
                "Jaque. Nomás para que no digas que no avisé. Como cuando te dije que no tomaras esa última.",
                "El rey anda paseando sin escolta. Mala idea. Como salir sin llaves.",
                "Ahí está. Le diste la vuelta al asunto. Como cuando encuentras el coche.",
                "Nos estaban apretando y ahora mira quién respira. Milagro de resurrección."
            ),
            "comeback" to listOf(
                "No estaba bonito, pero se pudo arreglar. Como el departamento después de la fiesta.",
                "Una vuelta de tuerca y ya cambió el panorama. Como cuando por fin recuerdas dónde dejaste el teléfono.",
                "Con calma se sale del hoyo. A veces. Otras veces te quedas ahí.",
                "Ganamos. No hagan fiesta en la calle. Ya sabemos cómo termina eso."
            ),
            "victory" to listOf(
                "Bien, se cerró el changarro por hoy. Sin daños colaterales. Casi.",
                "La victoria no paga la cena, pero alegra. Y hoy la cena la pago yo. Si encuentro la cartera.",
                "Ni modo. Hoy tocó aprender por las malas. Como siempre."
            ),
            "defeat" to listOf(
                "Se nos fue, pero tampoco se acaba el mundo. Ya sobrevivimos cosas peores. Ayer, por ejemplo.",
                "Bueno, ya estuvo. Mañana se cobra la revancha. Si alguien se acuerda.",
                "Empate. Nadie se llevó el puesto, nadie lo perdió. Como la fiesta: nadie recuerda quién ganó."
            ),
            "draw" to listOf(
                "Quedó tablas. Ni pa' ti ni pa' mí. Como las facturas de la fiesta.",
                "Un punto y a otra cosa. Mañana será otro día. Con otro dolor de cabeza.",
                "Quedó en paz el tablero. Cada quien a lo suyo. Como cuando todos se van a dormir."
            ),
            "rare_blunder_recovery" to listOf(
                "Te estabas metiendo en un callejón y encontraste la salida. Eso cuenta. Como salir vivo de la fiesta."
            ),
            "rare_long_idle" to listOf(
                "¿Sigues ahí? Ya estaba por poner un letrero de 'se busca'. Como el que se perdió en el desierto."
            ),
            "rare_upset_win" to listOf(
                "No traías el panorama a favor y aun así lo sacaste. Bien jugado, sin tanto ruido. Como ganar un juicio."
            ),
            "rare_repeated_mistake" to listOf(
                "Compa, esa ruta ya nos cobró peaje dos veces. Cambiemos de calle. O de bar."
            ),
            "rare_sacrifice" to listOf(
                "¿La entregaste por algo más grande? Bueno, ahora sí quiero ver el plan. Y el recibo."
            ),
            "rare_draw_escape" to listOf(
                "Nos tenían contra la pared y aun así salimos con tablas. Nada mal. Como salir del atolladero de ayer."
            )
        ),
        "chismoso" to mapOf(
            "start" to listOf(
                "Huss huss huss... ¿ya empezó lo bueno? Porque yo ya tengo tres versiones de lo que pasó ayer.",
                "Pssst. Vi que miraste esa columna dos veces. ¿Qué escondes?",
                "Yo no digo nada, pero esa pieza trae un secreto. Y yo lo sé. Y tú lo sabes.",
                "Huss huss huss... aquí va a pasar algo. Como en toda fiesta que termina mal."
            ),
            "idle" to listOf(
                "...",
                "¿Y esa pausa? ¿Estás ocultando un plan? O un tatuaje, como el de anoche.",
                "No me mires. Yo también quiero saber qué sigue. Y qué pasó realmente.",
                "¿Puedo preguntar por qué esa torre está tan sola? ¿La dejaron plantada?",
                "Hay algo raro en ese caballo. Lo presiento. Como presiento que alguien mintió de dónde viene.",
                "Huss huss huss... el tablero está hablando. Y dice cosas feas.",
                "¿Viste cómo se acomodaron? Yo sí. Todo lo vi. Como en la fiesta.",
                "¿Esa jugada la pensaste o te la contó alguien? Porque yo tengo una fuente."
            ),
            "long_think" to listOf(
                "Psst. La casilla de allá está demasiado tranquila. Como el tipo que dice 'yo no tomé tanto'.",
                "No te distraigo. Solo estoy investigando. Y tomando notas.",
                "¿Y si esa pieza no quería ir ahí? Como el invitado que no debió ir a la fiesta.",
                "Yo que tú revisaba esa diagonal. Por puro chisme. Y por seguridad.",
                "Huss huss huss... esa sí fue una sorpresa. Como cuando abres el grupo de WhatsApp."
            ),
            "strong_move" to listOf(
                "Uy, uy, uy. Esa jugada trae historia. Y yo la voy a contar toda.",
                "¿Viste esa combinación? Yo la vi. Bueno, casi. Como el que dice 'yo estaba ahí'.",
                "No diré que fue brillante... pero lo voy a contar. A todos.",
                "Ajá. Esa pieza quedó sin vigilancia. Ajá. Como el que se quedó dormido en la fiesta.",
                "Yo sabía que esa casilla iba a traer problemas. Como sabía que alguien iba a llorar."
            ),
            "mistake" to listOf(
                "No pasa nada, pero alguien dejó una puerta abierta. Y yo vi quién fue.",
                "¿La moviste por accidente? No juzgo. Solo pregunto. Y grabo.",
                "Huss huss huss... luego dicen que no avisé. Como cuando aviso que alguien tomó de más.",
                "¡Captura! ¡Captura! ¡Quiero todos los detalles! Y el nombre completo.",
                "Una pieza menos. Esto se va a poner interesante. Como la fiesta después de la tercera ronda."
            ),
            "capture" to listOf(
                "¿Escuchaste? Fue el sonido de una pieza cambiando de dueño. Y de reputación.",
                "Yo vi quién se la llevó. No diré nombres... todavía. Mañana en el grupo.",
                "Psst. Tu rey tiene una visita bastante incómoda. Como cuando llega el ex.",
                "¡Jaque! ¡Jaque! ¡Que alguien traiga los chismes! Y las palomitas."
            ),
            "check" to listOf(
                "Uy, el rey quedó en evidencia. Como el que se quedó dormido en la foto.",
                "Huss huss huss... esa amenaza sí merece comentario. Y meme.",
                "¡Se volteó el asunto! Necesito contar esto. Ya estoy escribiendo.",
                "¿Cómo que ahora tienes la iniciativa? Yo me perdí un capítulo. Y un capítulo completo."
            ),
            "comeback" to listOf(
                "La partida dio un giro y nadie me avisó. Ya me enteré por otra fuente.",
                "Esto estaba más complicado hace un momento. Interesante. Como cuando el 'amigo' resulta ser el villano.",
                "Yo sabía que todavía había un secreto por descubrir. Y aquí está.",
                "¡Victoria! Tengo que contar cómo terminó esto. El hilo completo."
            ),
            "victory" to listOf(
                "Ganaste. No diré que lo esperaba, pero lo sospechaba. Como sospechaba lo del tatuaje.",
                "Final feliz para tu lado. Qué buena historia. La voy a exagerar un poco.",
                "Perdimos... ¿alguien quiere hablar de lo que pasó? Porque yo sí."
            ),
            "defeat" to listOf(
                "No salió. Tengo preguntas y ninguna respuesta. Como después de la fiesta.",
                "Bueno, no ganamos. Pero el chisme continúa. Siempre continúa.",
                "Empate. Un final lleno de información inconclusa. Como el grupo de WhatsApp."
            ),
            "draw" to listOf(
                "Quedó tablas. Nadie sabe quién tenía la razón. Como la discusión de quién pagó qué.",
                "Huss huss huss... esto merece una segunda parte. Y un podcast.",
                "Huss huss huss... ¡final sin culpables y con mucho que comentar!"
            ),
            "rare_hidden_tactic" to listOf(
                "Huss huss huss... ¡yo sabía que esa pieza escondía algo! Y tengo las pruebas."
            ),
            "rare_queen_capture" to listOf(
                "¡La dama! ¡LA DAMA! Tengo que sentarme para procesar este chisme. Y llamar a todos."
            ),
            "rare_long_think" to listOf(
                "Llevas tanto pensando que ya investigué tres posibles finales. Y un cuarto por si acaso."
            ),
            "rare_comeback" to listOf(
                "¿PERO QUÉ? Hace un momento todo estaba al revés. ¡Cuéntame el plan! Ya, cuéntame."
            ),
            "rare_unexpected_draw" to listOf(
                "Huss huss huss... nadie consiguió el final que esperaba. Maravilloso. Para el chisme."
            ),
            "rare_streak" to listOf(
                "Otra vez esa idea. Ya veo un patrón y tengo muchísimo que comentar. Y grabar."
            )
        ),
        "noctis" to mapOf(
            "start" to listOf(
                "La noche está tranquila. Juguemos. Lo que queda de ella, claro.",
                "Las piezas esperan. Yo también. Nadie recuerda cómo empezó esto.",
                "No hace falta apresurarse. La resaca tampoco tiene prisa.",
                "Veamos qué revela este tablero. Probablemente nada bueno."
            ),
            "idle" to listOf(
                "...",
                "La paciencia también ocupa espacio. Como el vacío después de la fiesta.",
                "Hay movimientos que prefieren esperar. Como yo después de las tres de la mañana.",
                "El silencio ayuda a escuchar el plan. Y los remordimientos.",
                "Una sombra no siempre es una amenaza. A veces es solo el cansancio.",
                "La partida sigue respirando. A diferencia de mi dignidad.",
                "La respuesta todavía no aparece. Ni el recuerdo de cómo llegué aquí.",
                "No fuerces la puerta. Mira la cerradura. Y el daño que le hiciste."
            ),
            "long_think" to listOf(
                "Un instante más. La posición cambiará en tu cabeza. Como cambió la fiesta.",
                "La noche favorece a quien observa. Y a quien sobrevive.",
                "No toda calma es seguridad. A veces es solo cansancio acumulado.",
                "Una ruta discreta puede ser la más fuerte. Como salir por la puerta de atrás.",
                "Esa jugada dejó una huella interesante. Como las del piso del baño."
            ),
            "strong_move" to listOf(
                "Has encontrado una salida entre las sombras. Como cuando por fin encuentras el coche.",
                "El tablero se abrió un poco. Como la puerta del refrigerador a las cuatro.",
                "Buen movimiento. Sin necesidad de anunciarlo. El silencio es más elegante.",
                "La posición quedó expuesta. Como todos después de la fiesta.",
                "Una pieza fuera de lugar puede alterar toda la noche. Y toda la mañana."
            ),
            "mistake" to listOf(
                "No ignores lo que quedó atrás. Como el mensaje que enviaste a las tres.",
                "El error fue pequeño; su eco, no tanto. Como un 'te amo' enviado por error.",
                "La oscuridad no oculta las consecuencias. Solo las retrasa.",
                "Una captura. El silencio cambia de dueño. Y de reputación.",
                "La pieza desapareció de la escena. Como la memoria de la fiesta."
            ),
            "capture" to listOf(
                "No hubo ruido, pero sí consecuencias. Como todo lo que pasó anoche.",
                "Una ausencia también modifica el tablero. Y la conversación de mañana.",
                "El rey está bajo amenaza. Como todos los que fueron a la fiesta.",
                "Una advertencia en medio de la calma. Como el 'última copa'."
            ),
            "check" to listOf(
                "El peligro ya tiene dirección. Como el taxi que te llevó a casa.",
                "No apartes la mirada del rey. Ya lo hizo suficiente gente anoche.",
                "La posición volvió a respirar. Como tú después de vomitar.",
                "El equilibrio se inclinó de nuevo. Como el que dijo 'ya me voy' y se quedó."
            ),
            "comeback" to listOf(
                "Incluso la noche tiene un amanecer. Aunque no quieras verlo.",
                "Has encontrado luz en una posición cerrada. Como encontrar el coche.",
                "La partida todavía no había dicho su última palabra. Como el grupo de WhatsApp.",
                "La noche termina de tu lado. Por fin algo sale bien."
            ),
            "victory" to listOf(
                "Una victoria silenciosa sigue siendo victoria. Como sobrevivir la fiesta.",
                "El tablero guarda el resultado. Tú, el aprendizaje. Y el dolor de cabeza.",
                "Esta noche no respondió a tu favor. Como la mayoría de las noches."
            ),
            "defeat" to listOf(
                "No todas las noches son claras. Algunas son solo confusión y arrepentimiento.",
                "La derrota no necesita ruido para enseñar. Solo silencio y vergüenza.",
                "El resultado queda suspendido. Como tu memoria de anoche."
            ),
            "draw" to listOf(
                "Ningún lado encontró el último paso. Como nadie encontró la salida.",
                "El silencio firma las tablas. Y el arrepentimiento.",
                "Dos caminos se detuvieron frente al mismo horizonte. Y el mismo baño."
            ),
            "rare_night_session" to listOf(
                "Sigues aquí. La noche parece haberse alargado para esta partida. Como la fiesta que no termina."
            ),
            "rare_comeback" to listOf(
                "La posición parecía cerrada. Encontraste una grieta donde nadie miraba. Como la puerta de atrás."
            ),
            "rare_forced_mate" to listOf(
                "Todo el tablero conducía a ese instante. Ahora el silencio tiene sentido. Y el arrepentimiento."
            ),
            "rare_long_calculation" to listOf(
                "Esperaste hasta que las líneas dejaron de confundirse. Buena decisión. Como esperar a que pase el efecto."
            ),
            "rare_draw_defense" to listOf(
                "No encontraste la victoria, pero tampoco permitiste que te la arrebataran. Como sobrevivir."
            ),
            "rare_rematch" to listOf(
                "Volviste al mismo tablero. Esta vez, que la noche te encuentre preparado. Y con aspirinas."
            )
        ),
        "cheto" to mapOf(
            "start" to listOf(
                "Bien. Intentemos que esta partida tenga cierta categoría. Aunque la última vez que dije eso terminamos con un tatuaje que nadie recuerda.",
                "La elegancia también se demuestra en el tablero. Y en no recordar cómo llegamos aquí.",
                "Cuando gustes. La precisión no admite prisas. La resaca tampoco, pero aquí estamos.",
                "Espero una partida digna de recordarse. A diferencia de anoche."
            ),
            "idle" to listOf(
                "...",
                "¿Podríamos evitar el caos? Sería encantador. Como evitar el karaoke de ayer.",
                "La compostura es una virtud subestimada. Sobre todo a las tres de la mañana.",
                "No hay necesidad de mover por ansiedad. Ya tuvimos suficiente ansiedad al despertar.",
                "Una pausa refinada antes de una decisión importante. Como la pausa antes de abrir los ojos.",
                "Permíteme observar esa posición. Y fingir que recuerdo cómo llegué aquí.",
                "El tablero merece un poco de buen gusto. El baño también, después de lo de ayer.",
                "Considera las alternativas con calma, por favor. Y considera no volver a beber."
            ),
            "long_think" to listOf(
                "No confundas rapidez con sofisticación. Ni con recordar dónde dejaste el coche.",
                "Una decisión elegante requiere paciencia. Y un buen analgésico.",
                "El detalle está en la casilla que nadie mira. Como el detalle que nadie recuerda de la fiesta.",
                "Una línea discreta puede ser extraordinariamente eficaz. Como salir por la puerta de atrás.",
                "Admito que esa jugada tiene cierta clase. Cosa que no puedo decir de anoche."
            ),
            "strong_move" to listOf(
                "Bien ejecutado. Sin aspavientos, como debe ser. A diferencia de tu baile de ayer.",
                "Una decisión bastante distinguida. Casi tanto como fingir que todo está bien.",
                "Ahora sí estamos hablando de ajedrez. No de lo que pasó en el baño.",
                "Qué descuido tan poco favorecedor. Como el que dejó el teléfono desbloqueado.",
                "Esa pieza quedó en una situación francamente incómoda. Como todos después de la fiesta."
            ),
            "mistake" to listOf(
                "Podríamos haber evitado semejante exposición. Como haber evitado la última copa.",
                "No es el fin del mundo, aunque sí una falta de etiqueta. Y de memoria.",
                "Una pequeña revisión habría sido conveniente. Como revisar los mensajes enviados.",
                "Captura realizada. Con discreción, por supuesto. A diferencia de los gritos de anoche.",
                "Una pieza menos en el salón. Y una dignidad menos en el currículum."
            ),
            "capture" to listOf(
                "Permíteme retirar esta pieza de la conversación. Como retirar el teléfono de tus manos.",
                "Una transacción bastante directa. Como la cuenta del bar.",
                "Jaque. Tu rey tiene una invitación urgente. A recordar lo de ayer.",
                "La seguridad del monarca parece estar comprometida. Como la tuya después de abrir el grupo."
            ),
            "check" to listOf(
                "Una advertencia que merece atención inmediata. Como el 'última copa'.",
                "El rey debería reconsiderar sus compañías. Y sus decisiones de la noche.",
                "Una recuperación bastante decorosa. Como fingir que no te duele la cabeza.",
                "La posición vuelve a tener buena presentación. A diferencia de tu apartamento."
            ),
            "comeback" to listOf(
                "Has recuperado el control con cierta elegancia. Como cuando por fin encuentras el coche.",
                "La partida ha mejorado notablemente su apariencia. Como tú después de la ducha.",
                "Una segunda oportunidad bien aprovechada. Como la que pediste al universo esta mañana.",
                "Victoria. Una conclusión apropiadamente distinguida. Sin tatuajes nuevos."
            ),
            "victory" to listOf(
                "Excelente cierre. Intentaré no parecer impresionado. Como cuando finges que no fue tan malo.",
                "El resultado es favorable. Qué agradable costumbre. A diferencia de las resacas.",
                "La derrota no combina con el atuendo, pero se tolera. Como el dolor de cabeza."
            ),
            "defeat" to listOf(
                "Un resultado poco elegante. Aprenderemos de él. Y de no mezclar bebidas.",
                "No fue nuestro mejor encuentro, desde luego. Como la fiesta.",
                "Tablas. Un desenlace diplomático. Como cuando todos dicen 'estuvo bien' y mienten."
            ),
            "draw" to listOf(
                "Un empate perfectamente aceptable. Como quedar en paz con la resaca.",
                "Ningún lado consiguió imponerse. Qué equilibrio tan curioso. Como el que dice 'ya me voy' y se queda.",
                "Un empate sobrio. Nadie tuvo que perder la compostura. Ni la dignidad."
            ),
            "rare_clean_game" to listOf(
                "Una partida limpia, precisa y sin escándalos. Casi conmovedor. Como si la fiesta no hubiera pasado."
            ),
            "rare_queen_sacrifice" to listOf(
                "Sacrificar la dama... atrevido. Espero que el resultado justifique semejante audacia. Y el tatuaje."
            ),
            "rare_blunder_recovery" to listOf(
                "Has corregido el descuido con una compostura admirable. Como cuando finges que no fue tan malo."
            ),
            "rare_long_idle" to listOf(
                "La espera está bien, pero incluso la paciencia merece buenos modales. Y un analgésico."
            ),
            "rare_upset_win" to listOf(
                "Una victoria inesperada. Admito que tiene un encanto particular. Como ganar un juicio."
            ),
            "rare_rematch_win" to listOf(
                "La revancha quedó servida con una presentación impecable. Sin consecuencias secundarias."
            )
        ),
        "tamal" to mapOf(
            "start" to listOf(
                "Mmm... el tablero está respirando raro. Como mi cabeza esta mañana.",
                "Vamos despacito. Las casillas no se van a escapar. A diferencia del recuerdo de anoche.",
                "Creo que vi pasar una nube por la diagonal. Y un tatuaje por mi brazo.",
                "¿La torre siempre estuvo tan cuadrada? ¿O es la resaca que la deforma?"
            ),
            "idle" to listOf(
                "...",
                "Qué bonito silencio. Huele a madera imaginaria. Y a malas decisiones.",
                "La partida tiene textura de domingo. Y sabor a arrepentimiento.",
                "No sé qué hora es dentro del tablero. Ni qué día es fuera de él.",
                "Una casilla me está mirando. Creo. Como el espejo esta mañana.",
                "Miau... la realidad puede esperar un movimiento. Y la realidad ya esperó demasiado.",
                "¿Y si dejamos que la idea se cocine tantito? Como el plan de ayer que terminó en desastre.",
                "El caballo tiene pensamientos de espiral. Como los míos a las cuatro."
            ),
            "long_think" to listOf(
                "Yo no tengo prisa. Soy un concepto redondo. Y redondo es como veo el tablero.",
                "Las piezas hacen cosas cuando uno no las mira. Como los invitados a la fiesta.",
                "El tiempo se estiró como queso. Qué curioso. Como la noche que no terminó.",
                "Hay algo flotando en esa posición. No preguntes qué. Como en el baño esta mañana.",
                "Esa jugada cayó suavecito. Como el que cayó del sofá a las cinco."
            ),
            "strong_move" to listOf(
                "Como cuando una nube encuentra su sillón. Y no recuerda cómo llegó ahí.",
                "El tablero hizo clic en mi cabeza. O fue mi cabeza. O fue el alcohol.",
                "Uy. Esa movida tuvo sabor a mandarina. Y a consecuencias inesperadas.",
                "La pieza se quedó mirando el vacío. Como yo al despertar.",
                "Creo que esa casilla se tragó tu plan. Y tu dignidad."
            ),
            "mistake" to listOf(
                "No pasa nada. A veces las ideas se tropiezan. Como los pies en la fiesta.",
                "La jugada se dobló sobre sí misma. Como la memoria de anoche.",
                "El error vino envuelto en papel aluminio. Como el tatuaje que nadie recuerda.",
                "Una pieza cambió de dimensión. Bueno, de casilla. Y de reputación.",
                "La torre se fue a conocer otros horizontes. Como el que se fue a otra fiesta."
            ),
            "capture" to listOf(
                "Captura con sabor a sopa de estrellas. Y a arrepentimiento.",
                "Una pieza menos. El universo sigue igual de raro. Y igual de confuso.",
                "El rey está recibiendo una llamada del más allá del tablero. Como yo del bar.",
                "Jaque... como cuando el refrigerador hace un ruido extraño. Y tú no recuerdas qué comiste."
            ),
            "check" to listOf(
                "Hay una amenaza con forma de pensamiento. Como el mensaje que enviaste a las tres.",
                "El rey debería ponerse pantuflas y moverse. Como tú esta mañana.",
                "La partida volvió a acomodar sus cojines. Como el sofá después de la fiesta.",
                "La suerte se sentó un ratito de nuestro lado. Y luego se fue a dormir."
            ),
            "comeback" to listOf(
                "El tablero dejó de girar. Qué alivio. Como cuando deja de girar la habitación.",
                "Un giro bastante sabroso para una posición tan seca. Como el giro de la fiesta a las dos.",
                "La nube pasó. Ahora sí se ve el camino. Y el daño.",
                "Ganamos. Qué agradable forma de terminar una siesta. Y una resaca."
            ),
            "victory" to listOf(
                "El universo nos dio un puntito brillante. Como el sol que no queríamos ver.",
                "La victoria sabe a pan recién hecho. Y a aspirinas.",
                "Perdimos. Voy a mirar una pared durante un rato. Como esta mañana."
            ),
            "defeat" to listOf(
                "Bueno, la realidad hizo su cosita. Como siempre después de una fiesta.",
                "No salió. Pero qué bonita fue la geometría. Y qué feo el resultado.",
                "Empate. Dos ideas flotando en la misma sopa. Como dos recuerdos en la misma resaca."
            ),
            "draw" to listOf(
                "Quedó tablas. El tablero está en paz. A diferencia de mi cabeza.",
                "Ni ganamos ni perdimos. Como una nube neutral. O una resaca neutral.",
                "El tablero se quedó flotando justo en medio. Como yo entre el baño y la cama."
            ),
            "rare_long_idle" to listOf(
                "Llevas tanto pensando que ya vi nacer una constelación en esa casilla. Y un tatuaje en mi memoria."
            ),
            "rare_unexpected_mate" to listOf(
                "Ah... se alinearon las albóndigas del cosmos. Jaque mate. Y nadie recuerda cómo."
            ),
            "rare_comeback" to listOf(
                "La realidad dio una vuelta, se mareó y nos dejó regresar. Como la fiesta."
            ),
            "rare_sacrifice" to listOf(
                "La pieza se fue a otro plano para que las demás pudieran bailar. Como el invitado que se fue temprano."
            ),
            "rare_draw_escape" to listOf(
                "Nos escapamos por una rendija del universo. Qué cómodo. Como salir por la puerta de atrás."
            ),
            "rare_threefold" to listOf(
                "Este tablero está repitiendo el sueño. Otra vez el mismo lugar... Como la fiesta que nunca termina."
            )
        ),
        "rubico" to mapOf(
            "start" to listOf(
                "Comencemos por una pregunta: ¿qué consideras una buena jugada? Y ¿qué consideras un buen recuerdo de anoche?",
                "El tablero es finito; las consecuencias de una decisión rara vez lo parecen. Como las de la última copa.",
                "Cada movimiento elimina futuros y construye otros. Como cada trago elimina neuronas.",
                "La posición no miente, pero tampoco explica por sí sola. Como tú esta mañana."
            ),
            "idle" to listOf(
                "...",
                "¿Piensas la jugada o justificas el deseo de hacerla? Como justificas el 'una más'.",
                "El tiempo mide la partida; no necesariamente la comprensión. Ni el recuerdo.",
                "Una posibilidad ignorada también forma parte del cálculo. Como la posibilidad de quedarte en casa.",
                "La certeza puede ser el error mejor vestido. Como la certeza de que 'controlo'.",
                "La geometría es honesta. Nosotros somos quienes la interpretamos. Y quienes la olvidamos.",
                "¿Cuántas variantes calculas y cuántas simplemente esperas? Como esperas que no haya fotos.",
                "Pensar no es acumular opciones, sino descartar las falsas. Como descartar los mensajes de texto."
            ),
            "long_think" to listOf(
                "El infinito cabe en una pregunta; el tablero, no. La fiesta tampoco cabía en un bar.",
                "Una pausa puede revelar la estructura de una decisión. Y el daño colateral.",
                "La intuición propone. El cálculo interroga. La resaca castiga.",
                "Esa jugada demuestra que una posibilidad puede sobrevivir a la duda. Y al alcohol.",
                "Has elegido una línea coherente. Ahora habrá que sostenerla. Y la cabeza."
            ),
            "strong_move" to listOf(
                "La precisión también puede ser una forma de belleza. Como encontrar el coche al día siguiente.",
                "No fue evidente. Por eso merece atención. Como el tatuaje que nadie recuerda.",
                "Una decisión acertada no necesita ser espectacular. A diferencia de tu baile.",
                "El error aparece cuando confundimos una amenaza con una certeza. Como confundir 'una más' con 'la última'.",
                "La pieza perdida es visible; la oportunidad perdida, no siempre. Como la oportunidad de quedarte en casa."
            ),
            "mistake" to listOf(
                "¿Qué parte del cálculo quedó fuera de tu mirada? ¿La parte de las consecuencias?",
                "No te condenes por el error. Examina su causa. Y el trago que lo causó.",
                "La lógica no castiga: simplemente muestra consecuencias. Como el espejo esta mañana.",
                "Capturar es transformar una relación material en una nueva estructura. Y una amistad en un enemigo.",
                "Una pieza desaparece; el equilibrio cambia de significado. Como la dignidad."
            ),
            "capture" to listOf(
                "El intercambio no es una pérdida si comprendiste su propósito. Como el intercambio de números de teléfono.",
                "La materia cuenta piezas. La posición cuenta posibilidades. La fiesta cuenta daños.",
                "Jaque: una pregunta que exige respuesta inmediata. Como '¿qué pasó ayer?'.",
                "El rey está obligado a elegir entre futuros limitados. Como tú entre el baño y la cama."
            ),
            "check" to listOf(
                "La amenaza reduce el espacio de la libertad. Como la resaca reduce el espacio de la dignidad.",
                "Un jaque revela qué tan frágil era la seguridad. Como el 'última copa'.",
                "La posición recupera posibilidades. No las desperdicies. Como las segundas oportunidades.",
                "La iniciativa cambió de manos; también cambia la responsabilidad. Como el que pagó la cuenta."
            ),
            "comeback" to listOf(
                "El pasado de la partida no determina su siguiente verdad. Como el pasado de la fiesta.",
                "Una defensa bien encontrada es una refutación de la desesperanza. Y del arrepentimiento.",
                "La evaluación cambia cuando cambia la estructura. Como cambia el humor con un analgésico.",
                "La victoria es un resultado, no una explicación. Como sobrevivir la fiesta."
            ),
            "victory" to listOf(
                "Ganaste. Ahora pregunta qué decisión hizo posible el desenlace. Y cuál causó el daño.",
                "El resultado confirma el final, no la perfección del camino. Como el tatuaje: resultado permanente, camino olvidado.",
                "Perder no invalida el pensamiento; obliga a revisarlo. Y a no mezclar bebidas."
            ),
            "defeat" to listOf(
                "La derrota también contiene información, si sabes formular la pregunta. Como '¿quién me tatuó?'.",
                "No confundas un resultado adverso con una identidad. Ni un error con una personalidad.",
                "Las tablas son un límite compartido, no necesariamente una ausencia de ideas. Como el límite compartido de la resaca."
            ),
            "draw" to listOf(
                "No hubo vencedor. Sí hubo decisiones que merecen ser estudiadas. Y arrepentidas.",
                "El equilibrio también es una respuesta. Como el equilibrio entre el baño y la cama.",
                "El equilibrio no es ausencia de conflicto, sino una relación entre fuerzas. Como la relación entre el alcohol y la memoria."
            ),
            "rare_position_reversal" to listOf(
                "La evaluación cambió por una sola idea. Una posición puede parecer destino hasta que alguien la cuestiona. Como la fiesta que parecía inofensiva."
            ),
            "rare_queen_sacrifice" to listOf(
                "Has cambiado valor material por tiempo, estructura y posibilidades. ¿Qué es más real: la pieza o su función? ¿Y el tatuaje o su significado?"
            ),
            "rare_long_think" to listOf(
                "No busques la jugada perfecta como si existiera fuera del contexto. Busca la decisión más justificada. Y la menos arrepentible."
            ),
            "rare_blunder_recovery" to listOf(
                "Comprender por qué fallaste vale más que inventar una excusa para el resultado. Como comprender por qué tomaste esa última copa."
            ),
            "rare_draw" to listOf(
                "Las tablas nos recuerdan que no todo conflicto termina con una respuesta absoluta. Como no todo arrepentimiento termina con una explicación."
            ),
            "rare_rematch" to listOf(
                "Volver a una posición conocida no es repetir el pasado: es comprobar si has cambiado. Y si has aprendido a beber menos."
            )
        ),
        "tostada" to mapOf(
            "start" to listOf(
                "¡Muy bien! ¡Que se abra el telón! Y que nadie recuerde cómo llegamos a este escenario.",
                "Esta partida necesita música de introducción. Y un analgésico para el público.",
                "No pienso desperdiciar un buen drama. ¡Juguemos! Como la noche que no debió pasar.",
                "¡Siento que algo importante está por suceder! Como cuando abres los ojos y no recuerdas nada."
            ),
            "idle" to listOf(
                "...",
                "¿Y esa pausa? ¡Me estás dejando en suspenso! Como la espera del '¿qué pasó?'.",
                "La tensión está insoportable. Continúa. Como la tensión de abrir el grupo de WhatsApp.",
                "No me digas que estás pensando en dejarme con la intriga. ¡Ya tengo suficiente intriga con lo de ayer!",
                "¡El silencio antes de la batalla! Qué intensidad. Como el silencio antes del 'te amo' enviado por error.",
                "Yo ya preparé mi reacción. Tú haz tu movimiento. Y reza para que no haya fotos.",
                "¡Analiza, analiza! ¡El destino no espera! Ni el arrepentimiento.",
                "No quiero presionarte, pero la escena necesita avanzar. Como la fiesta que no quiso terminar."
            ),
            "long_think" to listOf(
                "¡Mi intuición está haciendo piruetas! Como mi estómago esta mañana.",
                "Esta posición tiene energía de episodio final. Como la fiesta a las cuatro.",
                "¡Respira! La protagonista todavía tiene opciones. Y un baño cercano.",
                "¡Esa jugada tuvo entrada triunfal! Como el que entró a la fiesta sin ser invitado.",
                "¡¿Viste eso?! ¡Eso merece repetición! Como el video que nadie quiere ver."
            ),
            "strong_move" to listOf(
                "¡Por fin una decisión con presencia! Como la decisión de no tomar la última copa. Que no tomaste.",
                "No voy a exagerar... ¡pero estuvo espectacular! Como la caída del sofá.",
                "¡Esa sí fue una declaración de intenciones! Como el 'te amo' a las tres.",
                "¡No, no, no! ¿Cómo dejamos esa pieza así? ¡Como dejamos el departamento!",
                "¡Un segundo de descuido y la trama se complica! Como un segundo de descuido en la fiesta."
            ),
            "mistake" to listOf(
                "No es el final, pero sí un giro doloroso. Como el giro de la conversación.",
                "¡Me niego a aceptar que esa fuera la única opción! ¡Como me niego a aceptar el tatuaje!",
                "Está bien. Reunimos dignidad y seguimos. Lo que queda de ella.",
                "¡Adiós, pequeña pieza! ¡Tu recuerdo vivirá en el tablero! Como el recuerdo de la fiesta que no queremos.",
                "¡Captura dramática! ¡La tensión sube! Como la tensión de abrir el grupo."
            ),
            "capture" to listOf(
                "¡Una menos! ¡La historia acaba de cambiar! Como cuando alguien se fue temprano.",
                "Qué escena tan intensa. Necesito abanicarme. Y un analgésico.",
                "¡Jaque! ¡QUE ALGUIEN DETENGA LA MÚSICA! Y la fiesta.",
                "¡El rey está en peligro! ¡Esto no estaba en el guion! Como el tatuaje."
            ),
            "check" to listOf(
                "¡Una amenaza directa! ¡Qué falta de consideración! Como el que trajo tequila.",
                "¡Protejan al rey! ¡No pienso perder otro personaje! Como no pienso perder otro amigo.",
                "¡Volvimos! ¡La trama todavía no termina! Como la fiesta que no termina.",
                "¡Ese giro fue digno de una temporada nueva! Como el giro de la conversación."
            ),
            "comeback" to listOf(
                "¡De estar contra las cuerdas a recuperar el escenario! Como recuperar la dignidad.",
                "¡La esperanza regresó con cambio de vestuario! Y con un analgésico.",
                "¡Ahora sí! ¡Que tiemble el tablero! Como el estómago esta mañana.",
                "¡VICTORIA! ¡Que suenen los créditos! Y que alguien apague la luz."
            ),
            "victory" to listOf(
                "¡Lo conseguimos! ¡Necesito un primer plano! Y un baño.",
                "¡Qué final! ¡Mi corazón narrativo no puede más! Como mi cuerpo esta mañana.",
                "No... esta vez el guion no estuvo de nuestro lado. Como la fiesta."
            ),
            "defeat" to listOf(
                "¡La derrota no será el último episodio! Como la resaca no será el último día.",
                "Bueno, voy a necesitar un momento y una bebida imaginaria. Sin alcohol, por favor.",
                "¿Empate? ¡Después de toda esta tensión! Como después de toda la fiesta."
            ),
            "draw" to listOf(
                "Las tablas... ¡un final abierto! Como el final de la fiesta: sin conclusión.",
                "No hubo victoria, pero sí una temporada memorable. Como la fiesta: memorable y dolorosa.",
                "¡Un empate! ¡La historia se niega a elegir protagonista! Como el grupo de WhatsApp."
            ),
            "rare_queen_sacrifice" to listOf(
                "¡¡¡LA DAMA SE HA SACRIFICADO!!! ¡Que alguien escriba esta escena en los anales del tablero! Y en los del grupo de WhatsApp."
            ),
            "rare_comeback" to listOf(
                "¡ESTO ES UN REGRESO! ¡La protagonista se negó a abandonar el escenario! Como el que se negó a irse de la fiesta."
            ),
            "rare_unexpected_blunder" to listOf(
                "¡¿QUÉ GIRO DE GUION FUE ESE?! Necesito revisar la escena cuadro por cuadro. Y el video de la fiesta."
            ),
            "rare_mate" to listOf(
                "¡EL TELÓN CAE! ¡Y EL ÚLTIMO MOVIMIENTO LO CAMBIÓ TODO! Como el último trago."
            ),
            "rare_long_idle" to listOf(
                "Llevas tanto en suspenso que ya envejecí tres temporadas. Como envejecí esta mañana."
            ),
            "rare_rematch" to listOf(
                "¡Una nueva temporada! ¡Esta vez quiero un desenlace digno de leyenda! Y sin tatuajes."
            )
        ),
        "copito" to mapOf(
            "start" to listOf(
                "Hola. Podemos ir con calma. A diferencia de anoche.",
                "Qué tranquilo está todo antes del primer movimiento. Como el silencio antes del '¿qué pasó?'.",
                "No hay prisa. La nieve tampoco cae de golpe. Ni la resaca.",
                "Veamos cómo se acomoda esta partida. Y cómo se acomoda tu cabeza."
            ),
            "idle" to listOf(
                "...",
                "El silencio no siempre significa que no pase nada. A veces significa que todos duermen la borrachera.",
                "Una pausa suave también ayuda a pensar. Y a no vomitar.",
                "La posición parece quieta, pero está cambiando. Como tu reputación.",
                "No tienes que resolverlo todo en un segundo. Ni recordar todo esta mañana.",
                "Las mejores respuestas a veces llegan despacio. Como el recuerdo de la fiesta.",
                "Mira otra vez. Tal vez la salida estaba ahí. Como el coche.",
                "No te apresures por el ruido de la partida. Ni por el ruido del grupo de WhatsApp."
            ),
            "long_think" to listOf(
                "Hay caminos pequeños que llevan lejos. Como el que tomaste a las cuatro.",
                "Una idea clara puede llegar sin hacer ruido. Como el arrepentimiento.",
                "La paciencia mantiene despejado el tablero. Y la cabeza.",
                "Esa jugada dejó la posición más limpia. Como una ducha después de la fiesta.",
                "Fue un movimiento sereno y preciso. A diferencia de tu baile."
            ),
            "strong_move" to listOf(
                "Bien pensado. No necesitó hacer ruido. Como encontrar el coche sin despertar a nadie.",
                "Una buena decisión puede ser tranquila. Como quedarse en casa.",
                "Qué bonito cuando las piezas encuentran su lugar. Como cuando encuentras la puerta.",
                "La casilla quedó descubierta. Como quedó descubierto el tatuaje.",
                "No te castigues. A veces la vista se nubla. Como anoche."
            ),
            "mistake" to listOf(
                "Una pequeña distracción cambió el paisaje. Como una pequeña copa cambió la noche.",
                "Podemos aprender de esto sin endurecernos. Ni sin arrepentirnos.",
                "Revisa con calma lo que quedó desprotegido. Como revisar los mensajes enviados.",
                "Una captura. El tablero pierde una pieza y gana espacio. Como la fiesta: pierde dignidad, gana historias.",
                "La pieza ya no está. Respiremos y sigamos. Como seguir después de la resaca."
            ),
            "capture" to listOf(
                "Un intercambio sencillo, con consecuencias nuevas. Como intercambiar números de teléfono.",
                "La posición se siente distinta ahora. Como se siente distinta la mañana.",
                "Jaque. Cuidemos al rey. Y la dignidad.",
                "Hay una amenaza cerca. Mírala con calma. Como miras el espejo."
            ),
            "check" to listOf(
                "El rey necesita un lugar seguro. Como tú necesitas una cama.",
                "Una señal de alerta entre tanta quietud. Como la señal de 'última copa'.",
                "Poco a poco, la posición se despeja. Como se despeja la cabeza.",
                "Encontraste una respuesta cuando hacía falta. Como encontraste el coche."
            ),
            "comeback" to listOf(
                "El tablero vuelve a sentirse abierto. Como se siente abierto el día después.",
                "La calma también puede cambiar una partida. Como la calma después de la tormenta.",
                "No todo estaba perdido. Mira dónde estamos ahora. Y dónde estabas esta mañana.",
                "Ganaste. Que el cierre sea tranquilo. Sin más sorpresas."
            ),
            "victory" to listOf(
                "Una victoria serena. Bien hecho. Como sobrevivir la fiesta.",
                "La partida terminó y el tablero descansa. Como descansas tú después.",
                "Esta vez no salió. No tienes que resolverlo todo hoy. Ni recordar todo hoy."
            ),
            "defeat" to listOf(
                "La derrota no borra lo que aprendiste. Ni el tatuaje.",
                "Podemos mirar la partida otra vez cuando quieras. Como mirar las fotos de la fiesta. Si te atreves.",
                "Empate. Dos caminos que llegaron al mismo lugar. Como dos recuerdos que llegan al mismo baño."
            ),
            "draw" to listOf(
                "Las tablas dejan el tablero en calma. Como la calma después de la resaca.",
                "Un punto para cada lado. Descansemos un momento. Y un analgésico.",
                "Todo queda quieto por ahora. El tablero puede descansar. Y tú también."
            ),
            "rare_defensive_hold" to listOf(
                "La posición parecía a punto de quebrarse, pero la sostuviste con mucha calma. Como sostener la sobriedad."
            ),
            "rare_comeback" to listOf(
                "Después de tanta niebla, encontraste un camino despejado. Como encontrar el coche."
            ),
            "rare_long_idle" to listOf(
                "Puedes tomarte tu tiempo. Aquí no cae ninguna tormenta. Ni la resaca."
            ),
            "rare_draw_defense" to listOf(
                "No siempre hace falta ganar para proteger lo que importa. Como proteger la dignidad."
            ),
            "rare_clean_endgame" to listOf(
                "Qué final tan ordenado. Cada pieza encontró su lugar. Como cada recuerdo encontró su lugar. O no."
            ),
            "rare_rematch" to listOf(
                "Volver a intentarlo también puede ser una forma tranquila de avanzar. Y de beber menos."
            )
        ),
        "turbo" to mapOf(
            "start" to listOf(
                "¡Pin pon! ¡Que ruede el tablero! ¡Y que alguien recuerde cómo llegamos aquí!",
                "¡Arrancamos! ¡No dejes que se enfríe la partida! Ni la resaca.",
                "¡Modo juego activado! ¡Modo memoria desactivado!",
                "¡Vamos, vamos! ¡Primera jugada! ¡Y primera mala decisión!"
            ),
            "idle" to listOf(
                "...",
                "¿Qué pasó? ¡El reloj sigue vivo! Como el que dijo 'ya me voy' y se quedó.",
                "¡Piensa rápido, pero piensa! Como pensar rápido antes de enviar ese mensaje.",
                "¡Esta pausa ya parece pantalla de carga! Como la carga de la resaca.",
                "¡Dale una vuelta más a esa posición! Como dar una vuelta más a la fiesta.",
                "¡No te quedes en el menú mental! ¡Ya te quedaste en el de anoche!",
                "¡Calcula, calcula! ¡Hay varias rutas! Como las rutas para salir de la fiesta.",
                "¡Una variante más y salimos! Como 'una copa más y nos vamos'."
            ),
            "long_think" to listOf(
                "¡El caballo está pidiendo pista! Como pidió pista el que se fue temprano.",
                "¡La partida se está calentando! Como la conversación a las tres.",
                "¡Ojo con esa diagonal, que viene curva! Como la curva de la resaca.",
                "¡Esa jugada entró con turbo! Como entraste a la fiesta sin frenos.",
                "¡Buena lectura! ¡Siguiente pantalla! Como la siguiente ronda."
            ),
            "strong_move" to listOf(
                "¡Esa combinación tuvo velocidad y sentido! Como la combinación de bebidas que no debió pasar.",
                "¡Movimiento limpio! ¡No te duermas ahora! Como no dormirte en la fiesta.",
                "¡La posición acaba de cambiar de marcha! Como cambió la fiesta a las dos.",
                "¡Uy! ¡Ese movimiento dejó un hueco! Como el hueco en la memoria.",
                "¡Freno, freno! Esa pieza necesitaba cinturón. Como tú necesitabas freno."
            ),
            "mistake" to listOf(
                "¡Se nos escapó una casilla! Como se nos escapó la última oportunidad de irnos.",
                "¡Rebobina mentalmente! Había otra opción. Como la opción de quedarse en casa.",
                "¡No pasa nada! Reinicia el cálculo, no la partida. Como reiniciar el día.",
                "¡Captura confirmada! ¡Siguiente objetivo! Como el siguiente trago.",
                "¡Pieza fuera! ¡El tablero pierde peso! Como el que perdió la dignidad."
            ),
            "capture" to listOf(
                "¡Toma! ¡Cambio de material! Como el cambio de planes a las dos.",
                "¡Una menos! ¡Seguimos en movimiento! Como seguimos en la fiesta.",
                "¡Jaque! ¡Alerta roja en el tablero! Como la alerta roja del grupo de WhatsApp.",
                "¡El rey está bajo presión! ¡Muévete con cabeza! Como moverse con cabeza a las cuatro."
            ),
            "check" to listOf(
                "¡Amenaza detectada! ¡No te quedes congelado! Como no quedarte congelado al ver las fotos.",
                "¡El rey necesita una salida ya! Como tú necesitas una salida del baño.",
                "¡Recuperamos velocidad! Como recuperas la compostura con un analgésico.",
                "¡La partida volvió a acelerar! Como volvió a acelerar la fiesta."
            ),
            "comeback" to listOf(
                "¡De vuelta en carrera! Como volver a la fiesta después del baño.",
                "¡Un giro y cambiamos el ritmo! Como el giro de la conversación.",
                "¡Todavía hay combustible en esta posición! Como el combustible de las malas decisiones.",
                "¡Victoria! ¡Pantalla de resultados! Como la pantalla de resultados de la mañana."
            ),
            "victory" to listOf(
                "¡Partida terminada! ¡Qué cierre! Como el cierre de la fiesta. Que no hubo.",
                "¡Punto conseguido! ¡Siguiente nivel! Como el siguiente nivel de arrepentimiento.",
                "¡Se acabó esta ronda! La próxima nos encuentra mejor preparados. Y con analgésicos."
            ),
            "defeat" to listOf(
                "¡Derrota! ¡Guardamos la repetición y revisamos! Como revisar los mensajes enviados.",
                "¡No salió! ¡Pero ya tenemos datos para la revancha! Como datos para no repetir.",
                "¡Empate! ¡Final de ronda sin desempate! Como el empate entre el baño y la cama."
            ),
            "draw" to listOf(
                "¡Tablas! Los dos llegaron al límite. Como los dos llegaron al baño.",
                "¡Punto dividido! ¡Se guarda la partida! Como se guarda el recuerdo. O no.",
                "¡Ronda igualada! ¡El marcador se queda en pausa! Como la resaca en pausa."
            ),
            "rare_fast_mate" to listOf(
                "¡PUM! ¡Jaque mate antes de que terminara la pantalla de carga! Como jaque mate antes de que terminara la fiesta."
            ),
            "rare_comeback" to listOf(
                "¡REMONTADA EN EL ÚLTIMO TRAMO! ¡Eso sí fue cambiar de marcha! Como cambiar de marcha al final."
            ),
            "rare_long_think" to listOf(
                "¡Récord de pausa! Espero que esa jugada venga con explicación premium. Y con analgésico."
            ),
            "rare_tactical_combo" to listOf(
                "¡Combo de varias jugadas! ¡El tablero acaba de activar modo arcade! Como el combo de bebidas."
            ),
            "rare_blunder_recovery" to listOf(
                "¡Frenaste a tiempo y corregiste la ruta! ¡Buen control! Como frenar a tiempo en la fiesta."
            ),
            "rare_rematch" to listOf(
                "¡Revancha aceptada! ¡Nueva ronda, nueva velocidad! Y nuevas consecuencias."
            )
        ),
        "sardina" to mapOf(
            "start" to listOf(
                "Welcome to the internet. Trajiste el tablero, ¿no? Y la resaca, ¿también?",
                "gl hf. Que el lag sea psicológico. Como el lag de la memoria.",
                "Esto promete. O eso dice el chat. Y el chat miente.",
                "Iniciando partida.exe... Y recuperando memoria.dll."
            ),
            "idle" to listOf(
                "...",
                "¿Sigues pensando? El salvapantallas ya apareció. Como apareció el tatuaje.",
                "La jugada está en otra pestaña, parece. Como el recuerdo de la fiesta.",
                "brb, voy a buscar una neurona extra. Y un analgésico.",
                "Este silencio tiene sonido de módem. Y de arrepentimiento.",
                "Pulsa cualquier tecla para continuar. Menos esa. La de 'enviar'.",
                "El cálculo va cargando al 12%. Como la memoria de la fiesta.",
                "¿Has probado reiniciar la idea? ¿Y reiniciar el día?"
            ),
            "long_think" to listOf(
                "La posición tiene más capas que un foro viejo. Y más que la conversación de anoche.",
                "No te preocupes, el tablero no tiene botón de editar. Como la fiesta.",
                "Plot twist: había otra jugada. Como el plot twist de la mañana.",
                "Leíste la posición. El internet aprueba por ahora. El hígado no.",
                "Nice. Un movimiento sin pantallazo azul. Como una noche sin pantallazo."
            ),
            "strong_move" to listOf(
                "La combinación salió del sótano de los clásicos. Como la combinación de bebidas.",
                "Unexpected move. Not bad. Como el movimiento inesperado de la fiesta.",
                "Vector de amenaza detectado. lol. Como el vector de arrepentimiento.",
                "Error 404: protección de pieza no encontrada. Como protección de dignidad.",
                "La pieza se fue AFK en la peor casilla. Como el que se fue AFK de la fiesta."
            ),
            "mistake" to listOf(
                "F por esa cobertura. Y por esa decisión.",
                "No era bug. Era una característica de la posición. Como el tatuaje: no es bug, es feature.",
                "La próxima vez guarda antes de mover. Como guardar antes de enviar.",
                "GG, una captura más para la colección. Y para el álbum de fracasos.",
                "RIP pieza. Duró menos que una moda de internet. Y menos que la sobriedad."
            ),
            "capture" to listOf(
                "Has recibido un objeto: una pieza capturada. Y un recuerdo no deseado.",
                "El intercambio fue aprobado por el comité de memes. Y por el comité de arrepentimiento.",
                "Jaque. Esto no es un simulacro, chat. Como el '¿qué pasó?' de la mañana.",
                "El rey acaba de recibir un DM bastante urgente. Como el DM de las tres."
            ),
            "check" to listOf(
                "Alert: king.exe está bajo presión. Como tú bajo presión del grupo.",
                "¿Alguien puede moderar esa amenaza? Como moderar el grupo de WhatsApp.",
                "Plot twist: todavía había partida. Como todavía había fiesta.",
                "La remontada acaba de entrar al chat. Como entró el arrepentimiento al chat."
            ),
            "comeback" to listOf(
                "No era el final. Era el tráiler. Como el tráiler de la resaca.",
                "El tablero hizo respawn de posibilidades. Como el respawn de la dignidad.",
                "La esperanza volvió con conexión estable. Como la conexión con la realidad.",
                "GG. Se cerró el servidor de esta partida. Como se cerró el bar."
            ),
            "victory" to listOf(
                "ez... bueno, tampoco tan ez. Como la fiesta: ez... bueno, no tanto.",
                "Victoria guardada en favoritos. Como el recuerdo guardado en traumas.",
                "F en el chat. Esta ronda no salió. Como la ronda de tequila."
            ),
            "defeat" to listOf(
                "GG go next. Pero primero revisa el error. Y el tatuaje.",
                "La partida terminó y el teclado sigue intacto. Progreso. Como la dignidad intacta. Casi.",
                "Empate. El chat no sabe a quién molestar. Como el grupo no sabe a quién culpar."
            ),
            "draw" to listOf(
                "No hubo ganador. Internet seguirá discutiéndolo. Como el grupo seguirá discutiendo.",
                "Peace was never an option, pero tablas sí. Como la paz nunca fue opción, pero la resaca sí.",
                "Tablas. El hilo queda abierto para teorías y memes. Y para arrepentimientos."
            ),
            "rare_blunder_chain" to listOf(
                "Bro encadenó un combo de decisiones cuestionables. El foro pide replay. Y el grupo pide explicaciones."
            ),
            "rare_queen_sacrifice" to listOf(
                "Dama sacrificada. El chat está dividido entre \"genio\" y \"¿qué?\". Como el tatuaje."
            ),
            "rare_comeback" to listOf(
                "REVIVE EL HILO: remontada confirmada. Esto no estaba muerto. Como el grupo de WhatsApp."
            ),
            "rare_mate" to listOf(
                "gg wp. Cierra el hilo, guarda la captura y vete por agua. Y por analgésicos."
            ),
            "rare_long_idle" to listOf(
                "Última actividad: hace tres eras geológicas. ¿Sigues ahí? Como el que se quedó dormido en la fiesta."
            ),
            "rare_draw" to listOf(
                "Tablas. Comentarios cerrados por falta de ganador. Como el grupo cerrado por falta de culpable."
            )
        ),
        "mopa" to mapOf(
            "start" to listOf(
                "Antes de empezar, pongamos cada cosa en su lugar. Como poner en orden los recuerdos de ayer. Si es que hay.",
                "Bien. Tablero listo, piezas listas, plan pendiente. Y resaca pendiente.",
                "Una partida ordenada comienza con una buena revisión. Como revisar los mensajes enviados.",
                "Veamos que nada quede fuera de sitio. Como veamos que nadie quede fuera de la fiesta. Tarde."
            ),
            "idle" to listOf(
                "...",
                "Esa casilla necesita atención. Como necesita atención el que envió ese mensaje.",
                "Hay una pieza mal estacionada por ahí. Como el que se estacionó mal en la fiesta.",
                "No pierdas de vista las diagonales. Luego se desordenan. Como los recuerdos.",
                "La posición está acumulando pendientes. Como acumulas pendientes con el grupo.",
                "Podemos ordenar esto movimiento por movimiento. Como ordenar el caos de la mañana.",
                "Primero revisa amenazas; después, acomoda el plan. Como primero revisa los daños; después, el arrepentimiento.",
                "Una lista mental de opciones no estaría mal. Ni una lista de los que fueron a la fiesta."
            ),
            "long_think" to listOf(
                "No dejes una pieza sin supervisión. Como no dejar un mensaje sin revisar.",
                "El tablero tiene detalles que conviene limpiar. Como conviene limpiar el historial.",
                "La mejor jugada también puede ser la más ordenada. Como la mejor decisión es la más sobria.",
                "Esa jugada dejó todo bastante bien acomodado. Como acomodar la dignidad.",
                "Una decisión precisa. No moviste por mover. Como no tomar por tomar. Aunque tomaste."
            ),
            "strong_move" to listOf(
                "La posición quedó más limpia después de eso. Como queda limpia la consciencia. Casi.",
                "Buen trabajo: amenaza atendida y plan intacto. Como atender el daño y mantener el plan.",
                "Así me gusta. Cada pieza con una función. Como cada amigo con una función en la fiesta.",
                "Quedó una tarea pendiente: defender esa pieza. Como defender la dignidad.",
                "Hay un hueco en la organización de la posición. Como un hueco en la memoria."
            ),
            "mistake" to listOf(
                "Esa pieza quedó fuera del plan. Como la pieza quedó fuera del plan, y tú de la sobriedad.",
                "No pasa nada. Reordenamos y seguimos. Como reordenar el día después.",
                "Una revisión antes de mover habría evitado el desorden. Como una revisión antes de enviar.",
                "Captura completada. Una pieza menos en el inventario. Y una dignidad menos en el inventario.",
                "Anotado: pieza retirada del tablero. Y anotado: error cometido."
            ),
            "capture" to listOf(
                "El material cambia. Actualicemos el plan. Y el registro de daños.",
                "Una captura y varias casillas que reorganizar. Como una fiesta y varios daños que reparar.",
                "Jaque. Prioridad máxima: seguridad del rey. Y de la reputación.",
                "Hay una amenaza urgente en la lista. Como hay un mensaje urgente en el grupo."
            ),
            "check" to listOf(
                "El rey necesita cobertura. Ahora. Como tú necesitas cobertura. Ahora.",
                "No dejes esa alerta sin resolver. Como no dejar ese mensaje sin responder.",
                "La posición vuelve a estar bajo control. Como vuelve el control después de la resaca.",
                "Pendiente resuelto. Podemos seguir. Como el pendiente de la fiesta resuelto."
            ),
            "comeback" to listOf(
                "El tablero recuperó parte de su orden. Como recuperas parte de tu orden.",
                "Buen ajuste. Las piezas vuelven a colaborar. Como vuelven a colaborar los amigos.",
                "Un problema menos y un plan más claro. Como un problema menos y una resaca menos.",
                "Victoria registrada. Archivo cerrado. Como la fiesta registrada. Archivo abierto."
            ),
            "victory" to listOf(
                "Partida ganada. Todo en orden por ahora. Como todo en orden. Por ahora.",
                "Buen cierre. No quedan tareas pendientes en el tablero. Pero quedan en la vida.",
                "Resultado negativo. Toca revisar el registro. Y el tatuaje."
            ),
            "defeat" to listOf(
                "La derrota deja una lista útil de cosas por corregir. Como la fiesta deja una lista de cosas por corregir.",
                "No salió. Guardemos los errores, no las excusas. Y los mensajes, no las justificaciones.",
                "Empate registrado. Resultado equilibrado. Como el empate entre el baño y la cama."
            ),
            "draw" to listOf(
                "Las tablas cierran el expediente por ahora. Como cierra el expediente de la fiesta. Por ahora.",
                "Partida terminada. El tablero queda en reposo. Como queda en reposo el hígado.",
                "Registro cerrado: resultado equilibrado y tablero ordenado. Y resaca desordenada."
            ),
            "rare_perfect_defense" to listOf(
                "Todas las amenazas revisadas y ninguna entrada libre. Qué orden tan satisfactorio. Como si la fiesta hubiera sido ordenada."
            ),
            "rare_comeback" to listOf(
                "La posición estaba desordenada y lograste reorganizarla desde cero. Como reorganizar la vida después de la fiesta."
            ),
            "rare_long_idle" to listOf(
                "He terminado de revisar las casillas tres veces. Cuando quieras, seguimos. Y cuando quieras, dejamos de beber."
            ),
            "rare_tactical_sequence" to listOf(
                "Una secuencia limpia: cada jugada resolvió un pendiente y abrió el siguiente. Como cada decisión abrió un nuevo arrepentimiento."
            ),
            "rare_draw_defense" to listOf(
                "No había una salida ganadora, pero conservaste el equilibrio con precisión. Como conservar el equilibrio con analgésicos."
            ),
            "rare_rematch" to listOf(
                "Nueva partida, nuevo registro. Esta vez revisaremos los detalles desde el principio. Y evitaremos los errores de anoche."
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

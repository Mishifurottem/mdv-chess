# ORDEN MAESTRA · REWORK BOTÁNICO DE MDV CHESS / MDVchess

**Recibida:** 2026-12-21 · **Rama:** `feat/ecosystem-v4` · **Estado:** vigente.
**Procesamiento:** [`PLAN.md`](PLAN.md) (auditoría, fases y gates).
Texto del usuario reproducido íntegro a continuación; no se interpreta ni se
recorta en este archivo.

---

ORDEN MAESTRA: MDV CHESS

REWORK BOTÁNICO, SISTEMA VISUAL, ANIMACIONES NATIVAS Y ECOSISTEMA FELINO

0. MISIÓN

Actúa como agente orquestador principal de MDV Chess.

Tu misión es dirigir una evolución profunda de la aplicación existente, centrándote especialmente en:

1. Rediseño integral de la interfaz botánica.
2. Sistema visual oscuro y blanco, con identidad permanente.
3. Animaciones fluidas, naturales e interactivas.
4. Integración profunda del ecosistema felino.
5. Mejora de experiencia de usuario.
6. Coherencia visual entre todas las secciones.
7. Optimización del rendimiento Android.

No quiero una aplicación genérica de ajedrez con plantas y gatos encima.

Quiero una experiencia visual propia, donde la botánica, la tecnología y los personajes felinos formen parte de un mismo lenguaje de diseño.

Tu trabajo es investigar, planificar, delegar, implementar y verificar.

No te limites a proponer ideas: lleva las mejoras técnicamente viables hasta su implementación.

1. AUDITORÍA INICIAL OBLIGATORIA

Antes de modificar archivos:

- Inspecciona la arquitectura existente.
- Examina todas las pantallas.
- Identifica componentes reutilizables.
- Analiza navegación y jerarquía visual.
- Identifica inconsistencias entre pantallas.
- Examina el sistema de temas actual.
- Revisa las animaciones existentes.
- Identifica cómo están implementados los personajes.
- Comprueba qué recursos gráficos existen.
- Revisa dependencias y rendimiento.

Utiliza el vídeo de referencia proporcionado como material de inspección visual.

No debes copiar ciegamente su interfaz. Debes identificar sus elementos útiles y determinar cómo evolucionarlos hacia una identidad botánica más sofisticada.

No inventes funcionalidades existentes.

Documenta qué está implementado, qué funciona y qué necesita reconstrucción parcial.

2. NUEVA IDENTIDAD VISUAL: BOTÁNICA TECNOLÓGICA

La botánica debe convertirse en el lenguaje visual principal de MDV Chess.

No debe sentirse como una aplicación blanca con hojas decorativas.

Debe existir una integración real entre naturaleza, cristal, profundidad, iluminación, tecnología, interacción y personajes.

Dirección artística: jardín botánico contemporáneo, arquitectura minimalista, cristales translúcidos, materiales naturales, superficies oscuras, vegetación elegante, iluminación ambiental, interfaces de aspecto orgánico.

La interfaz debe transmitir sofisticación, calma, profundidad y personalidad.

Evita: diseños genéricos de Material Design sin personalización, tarjetas repetitivas, exceso de bordes redondeados, decoración vegetal aleatoria, gradientes sin propósito, saturación de elementos, apariencia de plantilla prediseñada.

La botánica debe estar presente en la composición, los detalles, las transiciones y la identidad general.

3. SISTEMA VISUAL OSCURO Y BLANCO

Implementa dos modos permanentes:

DARK BOTANICAL: negro profundo, grafito, verde botánico oscuro, tonalidades vegetales discretas, cristales y superficies translúcidas, contrastes cuidadosamente controlados.

WHITE BOTANICAL: blanco cálido, marfil, verde salvia, verde musgo, tonalidades naturales, superficies claras con profundidad y sombras suaves.

Reglas: ambos temas comparten identidad y estructura; no deben parecer dos aplicaciones distintas; todos los componentes deben tener equivalentes en ambos; colores centralizados en tokens; sin colores arbitrarios por componente; contraste y legibilidad; el tema seleccionado persiste entre reinicios; sin cambios automáticos que contradigan la selección del usuario.

El tema debe ser coherente en navegación, botones, diálogos, menús, tableros, paneles, estadísticas, biblioteca, perfil, ajustes, entrenamiento y análisis. No dejes pantallas con componentes de otro tema.

4. SISTEMA DE ANIMACIONES NATIVAS

PRIORIDAD CENTRAL. La app debe sentirse viva, sin vídeos incrustados ni GIF indiscriminados.

PROHIBIDO: vídeos en bucle como fondos, clips MP4 para simular animaciones interactivas, vídeos como sustitutos de componentes reales, animaciones pesadas que bloqueen la interacción, efectos que solo se reproduzcan sin responder al usuario.

Prioriza animaciones reales y controlables. En Compose investiga y usa cuando corresponda: Animatable, AnimatedVisibility, AnimatedContent, updateTransition, animateFloatAsState, graphicsLayer, Canvas, InfiniteTransition, animaciones basadas en gestos, transiciones compartidas cuando sean compatibles. Evalúa Lottie, Rive y otros solo si aportan ventajas reales y sus dependencias están justificadas.

Animaciones ambientales: hojas que oscilan, vegetación que reacciona, partículas, iluminación, elementos botánicos orgánicos, transiciones de profundidad, apariciones progresivas.

Microinteracciones en botones, interruptores, pestañas, tarjetas, seleccionables, menús, navegación y acciones de ajedrez. Ejemplos: respuesta física al presionar, cambio de sección fluido, panel con transición natural, desbloqueo con animación especial, selección clara. No animar todo indiscriminadamente: cada animación con propósito.

5. VEGETACIÓN COMO SISTEMA VISUAL

No limitar las plantas a imágenes estáticas en las esquinas. Investigar: ilustraciones vectoriales, elementos 2D animados, modelos 3D cuando aporten, capas de profundidad, sombras dinámicas, animaciones procedurales, elementos dibujados con Canvas.

Diferentes comportamientos por sección: Biblioteca (vegetación tranquila, crecimiento lento); Entrenamiento (crecimiento y aprendizaje); Análisis (composición oscura, precisa y tecnológica); Perfil (progreso); Ajustes (limpia, sin decoración que interfiera).

Evitar sobrecargar pantallas pequeñas.

6. REWORK DEL ECOSISTEMA FELINO

Integrar los doce personajes: Rulo, Chismoso, Noctis, Cheto, Tamal, Rúbico, Tostada, Copito, Turbo, Sardina, Mopa y Bola de Pelos del Apocalipsis.

Cada personaje conserva identidad y personalidad. No usar una animación genérica para todos.

Sistema de animación individual: respiración, parpadeo, orejas, cola, posturas, gestos, desplazamientos, descanso, reacciones contextuales.

Estados emocionales: aburrido, erizado, ronroneando, a la defensiva, zoomies, ignorándote, cada uno con representación visual coherente.

Integración con la interfaz: descansar sobre superficies, asomarse detrás de paneles, observar, reaccionar, participar en transiciones, aparecer según personalidad. No obstaculizar botones ni información. No tener a todos en pantalla permanentemente. Apariciones contextuales con frecuencia controlada. Memorias individuales aisladas. Mopa conserva su comportamiento espejo especificado anteriormente. Bola de Pelos del Apocalipsis mantiene su condición de personaje extraordinario.

7. REWORK DE COMPONENTES Y NAVEGACIÓN

Auditar todas las secciones y determinar qué componentes necesitan rediseño. Crear un lenguaje visual coherente para Inicio, Partidas, Entrenamiento, Puzzles, Análisis, Biblioteca, Perfil, Estadísticas, Ajustes y Sistema de personajes.

Investigar jerarquía visual, distribución de información, espaciado, tipografía, iconografía, navegación, estados vacíos, mensajes de error, confirmaciones y transiciones. No eliminar funcionalidades para simplificar visualmente: mejorar la presentación sin perjudicar la funcionalidad.

8. SISTEMA TÉCNICO Y RENDIMIENTO

Respetar la arquitectura existente. Prioridades: Android API 26–36, Kotlin, Jetpack Compose cuando corresponda, compatibilidad con dispositivos modestos, memoria eficiente, evitar recomposiciones y trabajo pesado en el hilo principal, control de recursos gráficos, ciclo de vida, animaciones interrumpibles.

Implementar reducción de efectos cuando el rendimiento lo requiera. No introducir dependencias externas sin revisar licencia, tamaño, compatibilidad, mantenimiento y rendimiento. La app sigue siendo local: sin telemetría, servicios remotos ni publicidad.

9. DIRECCIÓN Y ORQUESTACIÓN DEL TRABAJO

No ejecutes todo simultáneamente. Divide en fases independientes con responsabilidades especializadas: A) Auditoría y arquitectura; B) Dirección artística y UI/UX; C) Sistema de temas; D) Animaciones y motion design; E) Ecosistema felino; F) Recursos gráficos; G) Integración Android; H) QA y regresión.

Todos con contratos claros. Antes de implementar: revisar el plan, identificar dependencias, definir archivos afectados y criterios de aceptación. QA revisa planes e implementaciones. No aprobar solo porque compile: la validación visual también es obligatoria.

10. CONTROL VISUAL Y EVIDENCIAS

Comparación antes/después por pantalla: 1) capturar original, 2) implementar, 3) capturar resultado, 4) comparar composición y jerarquía, 5) verificar navegación, 6) ambos temas, 7) animaciones, 8) superposiciones y errores. Cuando sea posible, emulador y pruebas automatizadas. Informe visual con capturas, cambios, problemas encontrados, pendientes y resultado de QA.

11. ORDEN DE IMPLEMENTACIÓN

FASE 1: auditoría integral y documentación de la interfaz existente.
FASE 2: diseño del nuevo sistema visual botánico y tokens.
FASE 3: implementación del sistema oscuro y blanco.
FASE 4: rediseño de componentes y navegación.
FASE 5: animaciones nativas y microinteracciones.
FASE 6: integración visual y funcional de los gatos.
FASE 7: ambientación botánica dinámica.
FASE 8: optimización, pruebas y corrección de regresiones.
FASE 9: auditoría visual final y documentación.

Las fases pueden tener tareas paralelas sin dependencia. No saltar fases por resultados rápidos.

12. CRITERIOS DE ACEPTACIÓN

Identidad botánica consistente; tema oscuro y blanco completos; persistencia del tema; navegación coherente; animaciones fluidas y controlables; sin vídeos decorativos; microinteracciones funcionales; gatos diferenciados con animaciones individuales; sin obstáculos visuales; rendimiento aceptable; sin regresiones funcionales importantes; compilación satisfactoria; pruebas documentadas; QA independiente aprobado.

13. RESULTADO ESPERADO

MDV Chess debe sentirse como un ecosistema digital vivo: naturaleza da identidad, tecnología da profundidad, los gatos dan personalidad. No una interfaz llena de adornos, sino una donde cada elemento tenga intención, cada movimiento sentido y cada sección parezca del mismo universo.

No entregues solo un documento de propuestas. Investiga, planifica, ejecuta, valida y documenta las mejoras hasta donde permitan las condiciones reales del repositorio. Calidad visual y técnica deben avanzar juntas.

--- FIN DE LA ORDEN MAESTRA ---

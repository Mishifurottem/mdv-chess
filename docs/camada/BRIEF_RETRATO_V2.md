# Brief de retrato felino v2 · La camada

**Estado:** borrador v0.1 · pendiente de QA de plan
**Autor:** Orquestador (dirección creativa)
**Destino:** sesión del prototipo Compose de La camada
**Fecha:** 2026-12-21

## 0. Problema

El retrato actual es un vector plano reconocible pero genérico: cabeza redonda,
rasgos mínimos, sin pelaje, sin sombra, sin volumen. A 112 dp se lee como un
icono, no como un personaje. El Product Owner pide **mejorar los gatos y
cambiar todo lo visual**, no solo animarlos.

## 1. Objetivo

Un **retrato de personaje**, no un icono: anatomía felina creíble, pelaje por
capas, marcas propias por gato y una luz consistente, legible a 64 dp, 112 dp y
pantalla completa. Estilo: **tinta + acuarela botánica sobre papel**, coherente
con la identidad MDVchess.

## 2. Principios

1. **Silueta primero**: cada gato se reconoce por contorno y postura, incluso en
   negro puro.
2. **Tres valores**: tinta, tono medio y luz. Nada de gradientes baratos.
3. **Una sola luz**, desde arriba a la izquierda.
4. **Detalle a 112 dp, no a 1000**: se exageran los rasgos que sobreviven a
   tamaño pequeño.
5. **Cada gato tiene una marca distintiva** (rayas, máscara, parche, calicó).
6. **Cero assets binarios**: todo `Path`/`draw*` con objetos memorizados.

## 3. Anatomía y orden de dibujo

```
1  cola (detrás, con mechones)
2  orejas exteriores + interior sombreado
3  cuerpo / cuello / pecho
4  cabeza: mejillas, mentón, hocico
5  marcas
6  ojos: esclerótica, iris, pupila, brillo, párpado
7  nariz, boca, raíces de bigotes
8  pelaje: mechones de contorno, fluff de mejillas, ruff del pecho
9  sombra bajo el mentón y oclusión suave
10 rim light
```

## 4. Pelaje

- Silueta con mechones irregulares: nunca un círculo perfecto.
- 2–3 capas de tono: base, sombra y luz.
- Mechones grandes y legibles a 112 dp (mínimo ~2 px): no pelusa microscópica.
- Zonas: mejillas, pecho, base de orejas, cola.

## 5. Ojos

- Iris de dos tonos, pupila vertical con dilatación, brillo especular y párpado
  con peso.
- Tres estados: abierto, entrecerrado y cerrado.
- La pupila dilata al revelarse; el primer parpadeo es slow blink.

## 6. Marcas por gato

| Gato | Pelaje base | Marca distintiva | Ojos |
|---|---|---|---|
| Hyper | jengibre cálido | rayas de tigre | verde oliva |
| Michis Moso | gris humo | atigrado | ámbar |
| Chucho | pizarra nocturna | máscara | azul pálido |
| Cheto | crema | parche de ojo | amarillo |
| Mr. Albóndiga | beige durazno | liso, moteado suave | negro redondo |
| Pi Signo | blanco tiza | parche grafito | hielo |
| Melocotón | durazno | atigrado suave | avellana |
| Nieves | plata | liso | azul cielo |
| Pin Pon | naranja | rayas | verde |
| El Babas | arena | moteado | turquesa |
| Copi | carey gris/crema | calicó | ámbar |

Las marcas siguen la forma del cuerpo (no pegatinas planas) y cada gato tiene
una forma de marca concreta y distinta.

## 7. Posturas por arquetipo

- `ENERGETIC`: erguido, orejas altas, cola tensa.
- `CURIOUS`: cabeza ladeada, un ojo más abierto.
- `CALM`: relajado, párpados pesados, cola en curva.
- `SLEEPY`: acurrucado, ojos estirados.

La postura define la silueta; no es solo una cara distinta.

## 8. Profundidad

2–3 planos dentro del retrato (orejas detrás, cabeza, pecho delante) con
parallax mínimo al respirar. Sin capas costosas: mismas transformaciones del rig.

## 9. Calidad por tamaño

Gates visuales:

- **64 dp** (grilla): se reconoce gato + marca + postura; sin manchas.
- **112 dp** (héroe): ojos y pelaje legibles.
- **Pantalla completa**: no se rompe ni se pixela.

Previews obligatorios en los tres tamaños, normal y movimiento reducido.

## 10. Presupuesto

- Sin bitmaps: paths precalculados por gato.
- Límite de paths por retrato (p. ej. ≤ 40) y sin allocaciones por frame.
- El tier LOW conserva el retrato completo; lo que se degrada son las partículas
  y los eventos, nunca la identidad del gato.

## 11. Criterios de aceptación

- [ ] Los 11 retratos son distinguibles por silueta + marca + postura.
- [ ] Legibles a 64 dp, 112 dp y pantalla completa.
- [ ] Sin assets binarios ni dependencias nuevas.
- [ ] Movimiento reducido conserva el retrato estático.
- [ ] Comparativa antes/después en previews, mismo tiempo y tamaño.
- [ ] Sin allocaciones por frame en el dibujo.

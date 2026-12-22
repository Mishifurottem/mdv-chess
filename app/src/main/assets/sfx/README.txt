Sonidos originales de ZYVRAX / MDV Chess.

Los 24 WAV de esta carpeta son trabajo propio: síntesis procedural con numpy
(armónicos, ruido filtrado, envolventes ADSR y reverb corta). No hay samples de
terceros. Formato: mono, 44.1 kHz, PCM 16 bits.

Se regeneran con:
  python3 tools/generate_sfx.py

Catálogo completo (uso, duración y síntesis): docs/sonido/CATALOGO.md

La app los reproduce desde assets con SoundPool (Sounds.kt) y, los de arranque,
con MediaPlayer/SoundPool en MainActivity. Si falta un archivo, no suena.

# Reglas de R8/ProGuard para MDV Chess.

# El JAR del núcleo referencia una anotación de metadata renombrada
# (kotlin.MetadatX). Es solo una anotación: no se resuelve en runtime.
-dontwarn kotlin.MetadatX

# Rockola Ubuntu — Sistema de Diseño (MASTER)

Generado siguiendo `ui-ux-pro-max` y la arquitectura de tokens de 3 capas (`Primitive → Semantic → Component`).

## 1. Dirección Visual (Modern + 3D Depth + Vintage)
- **Producto**: Rockola / Jukebox Comercial y Doméstico para Ubuntu / WSLg (JavaFX 21 + SQLite).
- **Estética**: Fusión **Vintage Rockola + Moderno con profundidad 3D**:
  - Superficies oscuras tipo gabinete de club nocturno (`#090C14` / `#131826`) con bordes biselados y sombras de elevación 3D (`dropshadow`).
  - Acentos **Latón / Oro Vintage** (`#F59E0B` / `#FBBF24`) combinados con **Neón Cian** (`#38BDF8`) y **Esmeralda** (`#10B981`) para créditos activos.
  - **Disco de Vinilo 3D animado** en el reproductor integrado que gira continuamente durante la reproducción de audio.
- **Idioma de la interfaz**: Español (`es`).

## 2. Accesibilidad y Ergonomía (WCAG 2.1 AA)
- **Contraste de texto**: Texto primario `#F8FAFC` (>17:1 sobre `#090C14`), texto secundario `#CBD5E1` / `#94A3B8` (>6.0:1).
- **Foco visible**: Anillo de foco de `2px` en `#38BDF8` en botones, tarjetas, listas, campos y controles deslizantes.
- **Objetivos táctiles**: Todos los botones principales y de transporte cumplen `min-width: 44px; min-height: 44px` con separación `>= 8px`.
- **Iconografía**: Vectores `SVGPath` (`24x24`), cero emojis estructurales.
- **Sin botones decorativos**: Cada botón y control ejecuta una acción real.

## 3. Animaciones Dominantes
- **Disco de vinilo giratorio** (`RotateTransition` continuo al reproducir audio, se pausa al pausar).
- **Pulso de moneda/crédito** (`ScaleTransition` al insertar moneda).
- **Entrada escalonada de tarjetas** (`FadeTransition` + `TranslateTransition` al cargar carpetas).
- **Micro-interacciones en tarjetas** (`ScaleTransition` suave al pasar el cursor / presionar).

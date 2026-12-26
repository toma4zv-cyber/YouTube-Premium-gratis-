package com.example.data.catalog

import com.example.data.model.VideoCategory
import com.example.data.model.VideoItem
import com.example.data.model.VideoSource

/**
 * Catálogo inicial con IDs reales y públicos de YouTube verificados para inserción oficial.
 */
object CuratedCatalog {
    val featuredVideoId: String = "WhWc3b3KhnY"

    val videos: List<VideoItem> = listOf(
        VideoItem(
            id = "WhWc3b3KhnY",
            title = "Spring - Cortometraje de Animación 4K",
            channelName = "Blender Studio",
            category = VideoCategory.ANIMATION,
            durationText = "7:44",
            viewsText = "16 M vistas",
            publishedText = "Película abierta",
            description = "Spring cuenta la historia de una joven pastora y su perro, quienes se enfrentan a espíritus ancestrales para continuar el ciclo de las estaciones. Producido por Blender Studio bajo licencia abierta.",
            source = VideoSource.CURATED
        ),
        VideoItem(
            id = "aqz-KE-bpKQ",
            title = "Big Buck Bunny (4K Ultra HD 60fps)",
            channelName = "Blender Foundation",
            category = VideoCategory.ANIMATION,
            durationText = "10:35",
            viewsText = "21 M vistas",
            publishedText = "Clásico abierto",
            description = "El icónico cortometraje cómico en 4K de Blender Foundation. Un conejo gigante y pacífico decide responder a tres roedores traviesos en un bosque lleno de color.",
            source = VideoSource.CURATED
        ),
        VideoItem(
            id = "Z2USiCwtans",
            title = "NASA ICESat-2 · Chill Lofi Beats",
            channelName = "Lofi & NASA",
            category = VideoCategory.MUSIC,
            durationText = "Música",
            viewsText = "1.2 M vistas",
            publishedText = "Playlist oficial",
            description = "Sesión de música Lofi instrumental inspirada en la misión espacial ICESat-2 de la NASA, creada en colaboración con estudiantes de arte y ciencia para concentrarte o relajarte.",
            source = VideoSource.CURATED
        ),
        VideoItem(
            id = "1wuyI5LSo-s",
            title = "La Tierra vista desde el espacio en 4K (1 hora)",
            channelName = "ESA · ISS",
            category = VideoCategory.SCIENCE,
            durationText = "1:00:00",
            viewsText = "4.8 M vistas",
            publishedText = "Archivo espacial",
            description = "Una hora de vistas impresionantes de nuestro planeta en ultra alta definición grabadas desde la Estación Espacial Internacional por astronautas de la ESA.",
            source = VideoSource.CURATED
        ),
        VideoItem(
            id = "a2rQXK-FOLE",
            title = "Costa Rica 4K · Naturaleza y paisajes",
            channelName = "Scenic 4K",
            category = VideoCategory.NATURE,
            durationText = "4K HDR",
            viewsText = "9.5 M vistas",
            publishedText = "Relajación",
            description = "Recorrido visual en 4K por selvas tropicales, volcanes, fauna y costas de Costa Rica acompañado de música instrumental tranquila.",
            source = VideoSource.CURATED
        ),
        VideoItem(
            id = "UXqq0ZvbOnk",
            title = "Charge - Ciencia ficción en tiempo real",
            channelName = "Blender Studio",
            category = VideoCategory.CINEMA,
            durationText = "4:29",
            viewsText = "6.1 M vistas",
            publishedText = "Cortometraje",
            description = "Un anciano sin recursos irrumpe en una fábrica de baterías custodiada por un robot en un futuro distópico de energía escasa.",
            source = VideoSource.CURATED
        ),
        VideoItem(
            id = "eRsGyueVLvQ",
            title = "Sintel - Fantasía y aventura (Oficial)",
            channelName = "Blender Foundation",
            category = VideoCategory.CINEMA,
            durationText = "14:48",
            viewsText = "24 M vistas",
            publishedText = "Película abierta",
            description = "Una joven emprende un peligroso viaje a través de desiertos y montañas heladas en busca de un pequeño dragón con el que formó una amistad inseparable.",
            source = VideoSource.CURATED
        ),
        VideoItem(
            id = "lFiOZqyymUY",
            title = "Viaje cósmico con James Webb",
            channelName = "ESA · Hubble & Webb",
            category = VideoCategory.SCIENCE,
            durationText = "Especial",
            viewsText = "2.3 M vistas",
            publishedText = "Telescopio JWST",
            description = "Explora nebulosas profundas y galaxias lejanas capturadas por el telescopio espacial James Webb en acercamientos de alta resolución.",
            source = VideoSource.CURATED
        ),
        VideoItem(
            id = "iG9CE55wbtY",
            title = "¿Las escuelas matan la creatividad? · Sir Ken Robinson",
            channelName = "TED",
            category = VideoCategory.TALKS,
            durationText = "20:03",
            viewsText = "76 M vistas",
            publishedText = "Charla clásica",
            description = "Una de las charlas TED más vistas de la historia. Sir Ken Robinson reflexiona con humor sobre cómo fomentar la creatividad en la educación.",
            source = VideoSource.CURATED
        ),
        VideoItem(
            id = "_cMxraX_5RE",
            title = "Sprite Fright - Comedia de terror animada",
            channelName = "Blender Studio",
            category = VideoCategory.ANIMATION,
            durationText = "10:30",
            viewsText = "14 M vistas",
            publishedText = "Película abierta",
            description = "En plenos años 80, un grupo de adolescentes entra a un bosque aparentemente tranquilo y despierta a unas criaturas inesperadas.",
            source = VideoSource.CURATED
        ),
        VideoItem(
            id = "R6MlUcmOul8",
            title = "Tears of Steel - Sci-Fi VFX",
            channelName = "Blender Foundation",
            category = VideoCategory.CINEMA,
            durationText = "12:14",
            viewsText = "18 M vistas",
            publishedText = "Live action + VFX",
            description = "Rodado en Ámsterdam, este cortometraje combina acción real con efectos visuales generados completamente con herramientas abiertas.",
            source = VideoSource.CURATED
        ),
        VideoItem(
            id = "y7Vu9ZERMKc",
            title = "Nueva Zelanda desde la ISS en 4K",
            channelName = "NASA · ISS",
            category = VideoCategory.NATURE,
            durationText = "4K",
            viewsText = "3.4 M vistas",
            publishedText = "Órbita baja",
            description = "Secuencia real de fotografías de astronautas ensambladas en 4K mostrando las islas, montañas y costas de Nueva Zelanda desde el espacio.",
            source = VideoSource.CURATED
        ),
        VideoItem(
            id = "iCvmsMzlF7o",
            title = "El poder de la vulnerabilidad · Brené Brown",
            channelName = "TED",
            category = VideoCategory.TALKS,
            durationText = "20:50",
            viewsText = "65 M vistas",
            publishedText = "Charla destacada",
            description = "Brené Brown investiga la conexión humana y explica por qué la vulnerabilidad es una fuente clave de empatía, valor y creatividad.",
            source = VideoSource.CURATED
        ),
        VideoItem(
            id = "mN0zPOpADL4",
            title = "Agent 327: Operación Barbería",
            channelName = "Blender Studio",
            category = VideoCategory.ANIMATION,
            durationText = "3:51",
            viewsText = "29 M vistas",
            publishedText = "Acción animada",
            description = "El agente secreto Hendrik IJzerbroot investiga una pista en una barbería de Ámsterdam sin imaginar lo que se esconde detrás.",
            source = VideoSource.CURATED
        ),
        VideoItem(
            id = "Y-rmzh0PI3c",
            title = "Cosmos Laundromat · Primer episodio",
            channelName = "Blender Studio",
            category = VideoCategory.CINEMA,
            durationText = "12:10",
            viewsText = "8.7 M vistas",
            publishedText = "Película abierta",
            description = "En una isla desierta, una oveja solitaria recibe la oferta inesperada de un misterioso vendedor: vivir múltiples vidas en otros mundos.",
            source = VideoSource.CURATED
        ),
        VideoItem(
            id = "nbDQEo0uA0Q",
            title = "Descubrimientos del James Webb en 4K",
            channelName = "Espacio & Ciencia",
            category = VideoCategory.SCIENCE,
            durationText = "Documental",
            viewsText = "1.9 M vistas",
            publishedText = "Astronomía",
            description = "Un repaso visual por los hallazgos más sorprendentes del telescopio James Webb durante su primer año explorando el universo.",
            source = VideoSource.CURATED
        ),
        VideoItem(
            id = "TLkA0RELQ1g",
            title = "Elephants Dream - Cortometraje pionero",
            channelName = "Blender Foundation",
            category = VideoCategory.ANIMATION,
            durationText = "10:54",
            viewsText = "11 M vistas",
            publishedText = "Archivo 2006",
            description = "La primera película abierta del proyecto Orange, un viaje surrealista por el interior de una máquina colosal.",
            source = VideoSource.CURATED
        )
    )
}

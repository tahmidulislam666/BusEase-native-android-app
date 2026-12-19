package com.example.busease.data.util

/**
 * Coordinate model representing a geospatial or normalized route point.
 */
data class LatLng(val latitude: Double, val longitude: Double)

object DhakaTransitCoordinates {

    // Known precise coordinates for all 300+ Dhaka bus stops and major hubs
    private val KNOWN_STOPS: Map<String, LatLng> = mapOf(
        "- ray saheb bazar" to LatLng(23.713, 90.412),
        "300 feet" to LatLng(23.822, 90.435),
        "abdulla" to LatLng(23.882, 90.3995),
        "abdullahpur" to LatLng(23.882, 90.3995),
        "adabor" to LatLng(23.771, 90.356),
        "adabor shyamoli" to LatLng(23.772, 90.36),
        "adamjee college" to LatLng(23.811, 90.4),
        "adamjee school" to LatLng(23.8115, 90.3995),
        "agargaon" to LatLng(23.7745, 90.378),
        "airport" to LatLng(23.851, 90.4078),
        "airport jashimuddin (uttara)" to LatLng(23.853, 90.405),
        "amin bazar" to LatLng(23.786, 90.334),
        "ansar camp" to LatLng(23.788, 90.3535),
        "arambagh" to LatLng(23.7315, 90.421),
        "arambagh kingdom" to LatLng(23.7315, 90.421),
        "arambagh notre dame college" to LatLng(23.731, 90.4215),
        "asad gate" to LatLng(23.76, 90.3715),
        "ashulia" to LatLng(23.905, 90.32),
        "ashulia bazar" to LatLng(23.908, 90.323),
        "azampur" to LatLng(23.8682, 90.4011),
        "azimpur" to LatLng(23.7285, 90.385),
        "babubazar" to LatLng(23.714, 90.407),
        "badda" to LatLng(23.782, 90.424),
        "badda link road" to LatLng(23.781, 90.422),
        "baipayl" to LatLng(23.952, 90.272),
        "baitul mukarram" to LatLng(23.728, 90.4135),
        "bakshi bazar" to LatLng(23.722, 90.393),
        "balughat" to LatLng(23.826, 90.405),
        "banani" to LatLng(23.7937, 90.4066),
        "banasree" to LatLng(23.761, 90.435),
        "bangla college" to LatLng(23.791, 90.352),
        "bangla motor" to LatLng(23.746, 90.3955),
        "bangla motor shahbag" to LatLng(23.742, 90.3956),
        "bangladesh bank" to LatLng(23.732, 90.42),
        "baromi" to LatLng(24.18, 90.52),
        "bashabo" to LatLng(23.742, 90.432),
        "bashtola" to LatLng(23.791, 90.425),
        "bashtola -" to LatLng(23.791, 90.425),
        "bashundhara" to LatLng(23.815, 90.426),
        "bashundhara (300 feet gate)" to LatLng(23.823, 90.431),
        "bata signal" to LatLng(23.74, 90.387),
        "cantonment signal" to LatLng(23.820, 90.404),
        "signal" to LatLng(23.820, 90.404),
        "beribadh" to LatLng(23.865, 90.342),
        "mirpur beribadh" to LatLng(23.845, 90.345),
        "beribadh tin rastar moor" to LatLng(23.752, 90.344),
        "bijoy sarani" to LatLng(23.766, 90.386),
        "birulia" to LatLng(23.845, 90.325),
        "board bazar" to LatLng(23.945, 90.398),
        "bosila" to LatLng(23.748, 90.342),
        "bot tola" to LatLng(23.765, 90.398),
        "cantonment" to LatLng(23.818, 90.398),
        "chairman bari" to LatLng(23.782, 90.403),
        "chandra" to LatLng(24.038, 90.272),
        "chankhar pul" to LatLng(23.722, 90.398),
        "chashara" to LatLng(23.623, 90.498),
        "chawkbazar" to LatLng(23.718, 90.398),
        "chiriyakhana" to LatLng(23.812, 90.345),
        "chittagong road" to LatLng(23.688, 90.52),
        "city college" to LatLng(23.7405, 90.382),
        "cmh" to LatLng(23.813, 90.402),
        "college gate" to LatLng(23.764, 90.368),
        "dainik bangla moor" to LatLng(23.729, 90.416),
        "darussalam" to LatLng(23.783, 90.3545),
        "dayaganj" to LatLng(23.711, 90.424),
        "demra" to LatLng(23.714, 90.499),
        "demra staff quarter" to LatLng(23.714, 90.499),
        "dhaka medical" to LatLng(23.725, 90.397),
        "dhakeshwari" to LatLng(23.724, 90.39),
        "dhalpur" to LatLng(23.715, 90.432),
        "dhamra" to LatLng(23.92, 90.215),
        "dhamrai" to LatLng(23.92, 90.215),
        "dhanmondi" to LatLng(23.7495, 90.3760),
        "dhanmondi 15" to LatLng(23.747, 90.372),
        "dhanmondi 27" to LatLng(23.754, 90.374),
        "dhanmondi 32" to LatLng(23.7505, 90.378),
        "dhanmondi 32 kalabagan" to LatLng(23.7495, 90.3795),
        "dholairpar" to LatLng(23.703, 90.432),
        "dhour" to LatLng(23.895, 90.345),
        "dhupkhola" to LatLng(23.708, 90.422),
        "dia bari" to LatLng(23.878, 90.366),
        "diabari" to LatLng(23.878, 90.366),
        "dillu road" to LatLng(23.744, 90.402),
        "duaripara" to LatLng(23.828, 90.36),
        "ecb square" to LatLng(23.823, 90.393),
        "eden college" to LatLng(23.73, 90.384),
        "epz" to LatLng(23.948, 90.271),
        "fakirapul" to LatLng(23.733, 90.417),
        "fantasy kingdom" to LatLng(23.931, 90.295),
        "farmgate" to LatLng(23.757, 90.3888),
        "farmgate bijoy sarani" to LatLng(23.7615, 90.3874),
        "fulbaria" to LatLng(23.7215, 90.409),
        "gabtoli" to LatLng(23.7825, 90.3475),
        "gandaria" to LatLng(23.705, 90.426),
        "garrison (cantonment)" to LatLng(23.815, 90.4),
        "gazipur" to LatLng(23.9985, 90.4203),
        "gazipur bypass" to LatLng(23.991, 90.415),
        "gazipur chourasta" to LatLng(23.9985, 90.4203),
        "gazipur chowrasta" to LatLng(23.9985, 90.4203),
        "ghatar char" to LatLng(23.738, 90.33),
        "golap shah mazar" to LatLng(23.724, 90.4105),
        "golapbag chourasta" to LatLng(23.716, 90.433),
        "gpo" to LatLng(23.7275, 90.412),
        "gulistan" to LatLng(23.725, 90.413),
        "gulshan" to LatLng(23.7850, 90.4158),
        "gulshan 1" to LatLng(23.778, 90.416),
        "gulshan 2" to LatLng(23.7925, 90.4155),
        "gulshan link road" to LatLng(23.777, 90.412),
        "hasnabad" to LatLng(23.685, 90.425),
        "hazaribag" to LatLng(23.735, 90.368),
        "hazipara" to LatLng(23.757, 90.421),
        "hemayetpur" to LatLng(23.792, 90.273),
        "high court" to LatLng(23.731, 90.404),
        "house building" to LatLng(23.8735, 90.3982),
        "idb" to LatLng(23.771, 90.381),
        "itfaq moor" to LatLng(23.726, 90.423),
        "ittefaq moor" to LatLng(23.726, 90.423),
        "ittefaq moor sayedabad" to LatLng(23.722, 90.4255),
        "jahangir gate" to LatLng(23.771, 90.39),
        "jakir hossen road" to LatLng(23.765, 90.36),
        "jalkuri" to LatLng(23.665, 90.505),
        "jamgora" to LatLng(23.932, 90.301),
        "jamuna future park" to LatLng(23.813, 90.424),
        "janapath" to LatLng(23.713, 90.431),
        "janapath moor" to LatLng(23.713, 90.431),
        "japan garden city" to LatLng(23.765, 90.355),
        "jarun" to LatLng(23.97, 90.35),
        "jashimuddin" to LatLng(23.8562, 90.4023),
        "jashimuddin (uttara)" to LatLng(23.8562, 90.4023),
        "jatrabari" to LatLng(23.712, 90.436),
        "jatrabari -" to LatLng(23.712, 90.436),
        "jigatola" to LatLng(23.742, 90.373),
        "joydebpur" to LatLng(24.0005, 90.425),
        "jurain" to LatLng(23.695, 90.436),
        "kachukhet" to LatLng(23.797, 90.391),
        "kadamtali" to LatLng(23.698, 90.43),
        "kajipara" to LatLng(23.798, 90.3725),
        "kakali" to LatLng(23.7925, 90.4035),
        "kakrail" to LatLng(23.738, 90.41),
        "kalabagan" to LatLng(23.7485, 90.381),
        "kalabagan city college" to LatLng(23.7445, 90.3815),
        "kalampur" to LatLng(23.93, 90.15),
        "kallyanpur" to LatLng(23.777, 90.36),
        "kalshi" to LatLng(23.821, 90.378),
        "kalshi pallabi" to LatLng(23.822, 90.372),
        "kamalapur" to LatLng(23.731, 90.426),
        "kamarpara" to LatLng(23.889, 90.388),
        "kamlapur" to LatLng(23.731, 90.426),
        "kamrangirchar" to LatLng(23.712, 90.37),
        "kanchan bridge" to LatLng(23.84, 90.525),
        "kanchpur" to LatLng(23.695, 90.528),
        "karwan bazar" to LatLng(23.7515, 90.393),
        "kashimpur" to LatLng(23.96, 90.32),
        "katabon" to LatLng(23.739, 90.389),
        "kawla" to LatLng(23.841, 90.413),
        "kawran bazar" to LatLng(23.7515, 90.393),
        "kazipara" to LatLng(23.798, 90.3725),
        "kazipara shewrapara" to LatLng(23.794, 90.3735),
        "kazla" to LatLng(23.708, 90.442),
        "keraniganj" to LatLng(23.708, 90.398),
        "khamar bari" to LatLng(23.759, 90.384),
        "khamar bari -" to LatLng(23.759, 90.384),
        "khamar bari farmgate" to LatLng(23.758, 90.3864),
        "khamarbari" to LatLng(23.759, 90.384),
        "khilgaon" to LatLng(23.751, 90.428),
        "khilgaon flyover" to LatLng(23.748, 90.425),
        "khilgaon khidma hospital" to LatLng(23.752, 90.427),
        "khilkhet" to LatLng(23.8298, 90.4215),
        "kolabagan" to LatLng(23.7485, 90.381),
        "konabari" to LatLng(24.015, 90.315),
        "kuchimura" to LatLng(23.585, 90.345),
        "kuril" to LatLng(23.8188, 90.4188),
        "kuril  bishwa road" to LatLng(23.8188, 90.4188),
        "kuril bishwa road" to LatLng(23.8188, 90.4188),
        "kuril bissho road" to LatLng(23.8188, 90.4188),
        "kuril chourasta" to LatLng(23.819, 90.42),
        "kuril flyover" to LatLng(23.818, 90.419),
        "lalbagh" to LatLng(23.719, 90.388),
        "madanpur" to LatLng(23.692, 90.55),
        "madhya badda" to LatLng(23.777, 90.4245),
        "malibagh" to LatLng(23.748, 90.416),
        "malibagh moor" to LatLng(23.747, 90.415),
        "malibagh railgate" to LatLng(23.754, 90.42),
        "manik mia avenue" to LatLng(23.758, 90.379),
        "manik nagar" to LatLng(23.731, 90.433),
        "manikganj" to LatLng(23.86, 90.0),
        "maowa" to LatLng(23.475, 90.295),
        "matsya bhaban" to LatLng(23.7325, 90.403),
        "matuail" to LatLng(23.7, 90.465),
        "mazar road" to LatLng(23.786, 90.349),
        "meghna ghat" to LatLng(23.605, 90.62),
        "merul" to LatLng(23.768, 90.421),
        "mes" to LatLng(23.8015, 90.4105),
        "metro hall" to LatLng(23.621, 90.502),
        "mill gate" to LatLng(23.898, 90.405),
        "mirpur 1" to LatLng(23.795, 90.354),
        "mirpur 10" to LatLng(23.807, 90.3685),
        "mirpur 11" to LatLng(23.815, 90.365),
        "mirpur 11.5" to LatLng(23.818, 90.366),
        "mirpur 12" to LatLng(23.8235, 90.364),
        "mirpur 13" to LatLng(23.803, 90.377),
        "mirpur 14" to LatLng(23.799, 90.382),
        "mirpur 2" to LatLng(23.802, 90.357),
        "mirpur 2 mirpur 10" to LatLng(23.8045, 90.363),
        "mirpur dohs" to LatLng(23.834, 90.37),
        "mirpur sony cinema hall" to LatLng(23.799, 90.356),
        "mitford ghat" to LatLng(23.713, 90.402),
        "mogbazar" to LatLng(23.749, 90.404),
        "mogbazar mohakhali" to LatLng(23.76, 90.403),
        "moghbazar" to LatLng(23.749, 90.404),
        "mohakhali" to LatLng(23.778, 90.4005),
        "mohammadpur" to LatLng(23.7575, 90.361),
        "mohammadpur bus stand" to LatLng(23.756, 90.36),
        "motijheel" to LatLng(23.729, 90.418),
        "motsho bhaban" to LatLng(23.7325, 90.403),
        "mouchak" to LatLng(23.7485, 90.414),
        "mugdapara" to LatLng(23.736, 90.434),
        "nabisco" to LatLng(23.77, 90.404),
        "nadda" to LatLng(23.805, 90.423),
        "nandan park" to LatLng(23.985, 90.28),
        "narshinghapur" to LatLng(23.94, 90.285),
        "nawabganj" to LatLng(23.722, 90.377),
        "naya bazar" to LatLng(23.717, 90.411),
        "new market" to LatLng(23.7345, 90.3835),
        "new market nilkhet" to LatLng(23.7338, 90.3848),
        "nila market" to LatLng(23.835, 90.49),
        "nilkhet" to LatLng(23.733, 90.386),
        "nimtola" to LatLng(23.535, 90.315),
        "nobinagar" to LatLng(23.918, 90.274),
        "nobinagar baipayl" to LatLng(23.935, 90.273),
        "nobinagar chandra" to LatLng(23.95, 90.273),
        "notun bazar" to LatLng(23.798, 90.423),
        "old airport" to LatLng(23.768, 90.388),
        "palashi" to LatLng(23.7265, 90.389),
        "pallabi" to LatLng(23.822, 90.365),
        "palli bidyut" to LatLng(23.941, 90.27),
        "paltan" to LatLng(23.731, 90.4125),
        "panthapath" to LatLng(23.751, 90.386),
        "panthopoth" to LatLng(23.751, 90.386),
        "paribagh" to LatLng(23.742, 90.3955),
        "paturia" to LatLng(23.89, 89.85),
        "police plaza" to LatLng(23.773, 90.416),
        "postagola" to LatLng(23.696, 90.433),
        "postogola" to LatLng(23.696, 90.433),
        "press club" to LatLng(23.728, 90.407),
        "press club  paltan" to LatLng(23.7295, 90.4095),
        "proshika moor" to LatLng(23.805, 90.358),
        "purobi" to LatLng(23.812, 90.366),
        "purobi pallabi" to LatLng(23.816, 90.3655),
        "rajarbag" to LatLng(23.737, 90.418),
        "rajdhani market" to LatLng(23.721, 90.423),
        "rajendrapur" to LatLng(24.12, 90.45),
        "rajlakshmi" to LatLng(23.8617, 90.4016),
        "rajlakshmi house building" to LatLng(23.867, 90.3995),
        "rampura" to LatLng(23.7635, 90.423),
        "rampura bazar" to LatLng(23.76, 90.4225),
        "rampura bridge" to LatLng(23.7635, 90.423),
        "ray saheb bazar" to LatLng(23.713, 90.412),
        "ray shaheb bazar" to LatLng(23.713, 90.412),
        "rayer bazar" to LatLng(23.745, 90.365),
        "rayerbag" to LatLng(23.702, 90.45),
        "ring road" to LatLng(23.768, 90.358),
        "rupnagar" to LatLng(23.825, 90.355),
        "rupnagar abashik" to LatLng(23.826, 90.354),
        "sadarghat" to LatLng(23.7085, 90.4135),
        "sainik club" to LatLng(23.7885, 90.4045),
        "salimullah road" to LatLng(23.76, 90.362),
        "sanarpar" to LatLng(23.685, 90.505),
        "sat rasta" to LatLng(23.762, 90.4),
        "satrasta" to LatLng(23.762, 90.4),
        "saudi colony" to LatLng(23.778, 90.392),
        "savar" to LatLng(23.844, 90.26),
        "savar cantonment" to LatLng(23.905, 90.268),
        "sayedabad" to LatLng(23.718, 90.428),
        "science lab" to LatLng(23.741, 90.383),
        "shahbag" to LatLng(23.738, 90.3957),
        "shahjadpur" to LatLng(23.79, 90.425),
        "shanir akhra" to LatLng(23.704, 90.446),
        "shankar" to LatLng(23.751, 90.369),
        "shantinagar" to LatLng(23.741, 90.413),
        "shewra" to LatLng(23.808, 90.414),
        "shewrapara" to LatLng(23.79, 90.3745),
        "shia mosque" to LatLng(23.762, 90.358),
        "shib bari" to LatLng(23.995, 90.422),
        "shibu market" to LatLng(23.645, 90.5),
        "shimultola" to LatLng(23.929, 90.268),
        "shishu mela" to LatLng(23.7705, 90.367),
        "shiyal bari" to LatLng(23.822, 90.352),
        "shonbari sreenagar" to LatLng(23.54, 90.29),
        "shonir akhra" to LatLng(23.704, 90.446),
        "shooting club" to LatLng(23.775, 90.412),
        "showari ghat" to LatLng(23.714, 90.4),
        "shukrabad" to LatLng(23.752, 90.38),
        "shyamoli" to LatLng(23.7725, 90.3645),
        "sign board" to LatLng(23.688, 90.49),
        "sikder medical college" to LatLng(23.74, 90.355),
        "sony cenema hall" to LatLng(23.799, 90.356),
        "sony cinema hall" to LatLng(23.799, 90.356),
        "sony cinema hall mirpur 1" to LatLng(23.797, 90.355),
        "south banasree" to LatLng(23.755, 90.438),
        "sreepur" to LatLng(24.195, 90.47),
        "staff road" to LatLng(23.794, 90.407),
        "star kabab" to LatLng(23.753, 90.372),
        "station road" to LatLng(23.894, 90.402),
        "sura bari" to LatLng(23.955, 90.305),
        "tajmahal road" to LatLng(23.762, 90.363),
        "agargaon taltola" to LatLng(23.775, 90.378),
        "khilgaon taltola" to LatLng(23.7555, 90.42),
        "taltola" to LatLng(23.775, 90.378),
        "tarabo" to LatLng(23.718, 90.525),
        "technical" to LatLng(23.781, 90.353),
        "technical -" to LatLng(23.781, 90.353),
        "tikatuli" to LatLng(23.722, 90.424),
        "tivoli" to LatLng(23.767, 90.402),
        "tolarbag" to LatLng(23.789, 90.358),
        "tongi" to LatLng(23.890, 90.401),
        "town hall" to LatLng(23.761, 90.364),
        "tt para" to LatLng(23.727, 90.427),
        "uttar badda" to LatLng(23.7885, 90.426),
        "uttara" to LatLng(23.8682, 90.4011),
        "vashantek" to LatLng(23.805, 90.39),
        "victoria park" to LatLng(23.7095, 90.414),
        "vulta" to LatLng(23.795, 90.585),
        "wireless" to LatLng(23.777, 90.408),
        "workshop" to LatLng(23.785, 90.392),
        "zia uddyan" to LatLng(23.772, 90.382),
        "zirabo" to LatLng(23.921, 90.308),
        "zirani bazar" to LatLng(23.975, 90.265),
    )

    private val KNOWN_STOP_KEYS_DESC: List<String> by lazy {
        KNOWN_STOPS.keys.sortedByDescending { it.length }
    }

    /**
     * Resolves coordinates for a stop name.
     * Uses exact normalized match first, then sanitized prefix/suffix lookup and Bangla fallback.
     */
    fun getStopCoordinate(name: String): LatLng? {
        val clean = java.text.Normalizer.normalize(name, java.text.Normalizer.Form.NFC)
            .lowercase().trim()
            .removePrefix("- ")
            .removeSuffix(" -")
            .trim()
        if (clean.isEmpty()) return null

        // 1. Direct exact lookup
        KNOWN_STOPS[clean]?.let { return it }

        // 2. If bilingual "Bangla - English", check the English segment first
        if (clean.contains(" - ")) {
            val parts = clean.split(" - ")
            for (part in parts.reversed()) {
                val p = part.trim()
                KNOWN_STOPS[p]?.let { return it }
            }
        }

        // 3. Lookup without trailing punctuation or qualifiers
        val baseClean = clean.replace(Regex("""\s*\([^)]*\)"""), "").trim()
        KNOWN_STOPS[baseClean]?.let { return it }

        // 4. Exact word boundary or prefix match (prefer longer/specific keys)
        for (key in KNOWN_STOP_KEYS_DESC) {
            if (clean == key) return KNOWN_STOPS[key]
            if (key.length >= 4) {
                if (clean.startsWith(key) || clean.endsWith(key) || clean.contains(" $key ") || clean.startsWith("$key ") || clean.endsWith(" $key")) {
                    return KNOWN_STOPS[key]
                }
            }
        }

        // 5. If input is in Bangla, resolve via BanglaTransitHelper to canonical English stop key
        if (BanglaTransitHelper.isBangla(clean)) {
            val resolvedEnglish = BanglaTransitHelper.resolveCanonicalEnglishStop(clean, KNOWN_STOP_KEYS_DESC)
            if (resolvedEnglish != null) {
                KNOWN_STOPS[resolvedEnglish]?.let { return it }
            }
        }

        return null
    }

    /**
     * Given a list of stop names on a bus route, produces an ordered polyline
     * of coordinates with context-aware resolution, anchor interpolation, and
     * stop-order smoothing to remove erroneous zig-zags from misordered stops.
     */
    fun resolveRoutePolyline(stops: List<String>): List<Pair<String, LatLng>> {
        if (stops.isEmpty()) return emptyList()

        val allStopsLower = stops.map { it.lowercase() }

        // 1. Resolve coordinates with context awareness for ambiguous names
        val resolved = mutableListOf<Pair<String, LatLng?>>()
        for (stop in stops) {
            val sLower = stop.lowercase().trim().removePrefix("- ").removeSuffix(" -").trim()
            val coord = when {
                sLower == "konabari" -> {
                    if (allStopsLower.any { it.contains("mirpur") || it.contains("mazar") || it.contains("rupnagar") || it.contains("beribadh") || it.contains("gabtoli") }) {
                        LatLng(23.805, 90.345)
                    } else {
                        LatLng(24.015, 90.315)
                    }
                }
                sLower == "rajendrapur" -> {
                    if (allStopsLower.any { it.contains("gazipur") || it.contains("sreepur") || it.contains("bhaluka") }) {
                        LatLng(24.12, 90.45)
                    } else {
                        LatLng(23.655, 90.385)
                    }
                }
                sLower == "mes" -> {
                    if (allStopsLower.any { it.contains("kalshi") || it.contains("ecb") || it.contains("kuril") || it.contains("shewra") }) {
                        LatLng(23.818, 90.410)
                    } else {
                        LatLng(23.8015, 90.4105)
                    }
                }
                sLower == "bot tola" -> {
                    if (allStopsLower.any { it.contains("kawran") || it.contains("nabisco") || it.contains("tejgaon") || it.contains("panthapath") }) {
                        LatLng(23.765, 90.398)
                    } else {
                        LatLng(23.765, 90.365)
                    }
                }
                else -> getStopCoordinate(stop)
            }
            resolved.add(stop to coord)
        }

        // Check if we have at least one known coordinate
        val firstKnownIdx = resolved.indexOfFirst { it.second != null }
        if (firstKnownIdx == -1) {
            return stops.mapIndexed { idx, stop ->
                val ratio = if (stops.size > 1) idx.toDouble() / (stops.size - 1) else 0.5
                val lat = 23.8200 - ratio * 0.1000
                val lng = 90.3600 + ratio * 0.0600
                stop to LatLng(lat, lng)
            }
        }

        // Interpolate missing coordinates between known anchors
        val points = mutableListOf<Pair<String, LatLng>>()
        var lastKnown = resolved[firstKnownIdx].second!!
        var lastKnownIdx = firstKnownIdx

        // Fill pre-first-known points with slight offset
        for (i in 0 until firstKnownIdx) {
            val dist = (firstKnownIdx - i).toDouble()
            points.add(resolved[i].first to LatLng(lastKnown.latitude + dist * 0.003, lastKnown.longitude - dist * 0.002))
        }

        // Main pass with linear interpolation between anchors
        var i = firstKnownIdx
        while (i < resolved.size) {
            val currentCoord = resolved[i].second
            if (currentCoord != null) {
                points.add(resolved[i].first to currentCoord)
                lastKnown = currentCoord
                lastKnownIdx = i
                i++
            } else {
                val nextKnownIdx = (i + 1 until resolved.size).firstOrNull { resolved[it].second != null }
                if (nextKnownIdx != null) {
                    val nextKnownCoord = resolved[nextKnownIdx].second!!
                    val totalGap = (nextKnownIdx - lastKnownIdx).toDouble()
                    while (i < nextKnownIdx) {
                        val frac = (i - lastKnownIdx) / totalGap
                        val interLat = lastKnown.latitude + frac * (nextKnownCoord.latitude - lastKnown.latitude)
                        val interLng = lastKnown.longitude + frac * (nextKnownCoord.longitude - lastKnown.longitude)
                        points.add(resolved[i].first to LatLng(interLat, interLng))
                        i++
                    }
                } else {
                    val step = (i - lastKnownIdx).toDouble()
                    val latOffset = if (lastKnown.latitude > 23.74) -0.004 * step else 0.004 * step
                    val lngOffset = 0.002 * step
                    points.add(resolved[i].first to LatLng(lastKnown.latitude + latOffset, lastKnown.longitude + lngOffset))
                    i++
                }
            }
        }

        // Stop inversion / swap smoothing:
        // Frequently in local bus datasets, two adjacent stops along a straight corridor are listed out of order
        // (e.g. Mirpur 11 before Purobi, or Bashtola before Uttar Badda).
        // If swapping stop[k] and stop[k+1] significantly reduces path distance and eliminates a sharp hairpin, swap them.
        var pass = 0
        while (pass < 2) {
            var swappedAny = false
            for (k in 1 until points.size - 2) {
                val p0 = points[k - 1].second
                val p1 = points[k].second
                val p2 = points[k + 1].second
                val p3 = points[k + 2].second

                val currentDist = calculateDistanceMeters(p0.latitude, p0.longitude, p1.latitude, p1.longitude) +
                        calculateDistanceMeters(p1.latitude, p1.longitude, p2.latitude, p2.longitude) +
                        calculateDistanceMeters(p2.latitude, p2.longitude, p3.latitude, p3.longitude)

                val swappedDist = calculateDistanceMeters(p0.latitude, p0.longitude, p2.latitude, p2.longitude) +
                        calculateDistanceMeters(p2.latitude, p2.longitude, p1.latitude, p1.longitude) +
                        calculateDistanceMeters(p1.latitude, p1.longitude, p3.latitude, p3.longitude)

                if (swappedDist < currentDist - 250.0) {
                    val temp = points[k]
                    points[k] = points[k + 1]
                    points[k + 1] = temp
                    swappedAny = true
                }
            }
            if (!swappedAny) break
            pass++
        }

        return points
    }

    /**
     * Produces high-fidelity polyline coordinates by inserting real transit corridor
     * waypoints between wide gaps so the route follows actual highways and road curves.
     */
    fun resolveDetailedPolyline(orderedStops: List<Pair<String, LatLng>>): List<LatLng> {
        if (orderedStops.size < 2) return orderedStops.map { it.second }

        val detailed = mutableListOf<LatLng>()
        for (idx in 0 until orderedStops.size) {
            val current = orderedStops[idx]
            detailed.add(current.second)

            if (idx < orderedStops.size - 1) {
                val next = orderedStops[idx + 1]
                val cName = current.first.lowercase()
                val nName = next.first.lowercase()

                // Banasree <-> Demra Staff Quarter (Demra Highway via Meradia, Trimohoni, Amulia)
                if ((cName.contains("banasree") && nName.contains("demra")) || (cName.contains("demra") && nName.contains("banasree"))) {
                    val curve = listOf(
                        LatLng(23.756, 90.439), // Meradia Bazar
                        LatLng(23.750, 90.452), // Trimohoni
                        LatLng(23.738, 90.470), // Amulia Model Town
                        LatLng(23.722, 90.488)  // Staff Quarter Link
                    )
                    if (cName.contains("banasree")) detailed.addAll(curve) else detailed.addAll(curve.reversed())
                }

                // Savar <-> Hemayetpur (Dhaka-Aricha Highway curve)
                if ((cName.contains("savar") && nName.contains("hemayetpur")) || (cName.contains("hemayetpur") && nName.contains("savar"))) {
                    val curve = listOf(
                        LatLng(23.818, 90.266),
                        LatLng(23.805, 90.268)
                    )
                    if (cName.contains("savar")) detailed.addAll(curve) else detailed.addAll(curve.reversed())
                }

                // Hemayetpur <-> Amin Bazar (Baliarpur highway link)
                if ((cName.contains("hemayetpur") && nName.contains("amin bazar")) || (cName.contains("amin bazar") && nName.contains("hemayetpur"))) {
                    val curve = listOf(
                        LatLng(23.788, 90.298),
                        LatLng(23.787, 90.318)
                    )
                    if (cName.contains("hemayetpur")) detailed.addAll(curve) else detailed.addAll(curve.reversed())
                }

                // Amin Bazar <-> Gabtoli (Amin Bazar Bridge over Turag River)
                if ((cName.contains("amin bazar") && nName.contains("gabtoli")) || (cName.contains("gabtoli") && nName.contains("amin bazar"))) {
                    val curve = listOf(
                        LatLng(23.784, 90.341)
                    )
                    if (cName.contains("amin bazar")) detailed.addAll(curve) else detailed.addAll(curve.reversed())
                }

                // Mohakhali <-> Gulshan 1 (Wireless / Gulshan Link Road curve)
                if ((cName.contains("mohakhali") && nName.contains("gulshan 1")) || (cName.contains("gulshan 1") && nName.contains("mohakhali"))) {
                    val curve = listOf(
                        LatLng(23.778, 90.408)
                    )
                    if (cName.contains("mohakhali")) detailed.addAll(curve) else detailed.addAll(curve.reversed())
                }
            }
        }
        return detailed
    }

    /**
     * Calculates distance in meters between two coordinates using the Haversine formula.
     */
    fun calculateDistanceMeters(
        lat1: Double, lon1: Double,
        lat2: Double, lon2: Double
    ): Double {
        val r = 6371000.0 // Earth radius in meters
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return r * c
    }

    /**
     * Returns all known stops situated within the given radius (in meters) of the user's location.
     * Returns pairs of stop name and distance in meters, sorted ascending by distance.
     */
    fun getStopsWithinRadius(
        userLat: Double,
        userLon: Double,
        radiusMeters: Double = 1000.0
    ): List<Pair<String, Double>> {
        val matchingStops = mutableListOf<Pair<String, Double>>()
        for ((stopName, coord) in KNOWN_STOPS) {
            val dist = calculateDistanceMeters(userLat, userLon, coord.latitude, coord.longitude)
            if (dist <= radiusMeters) {
                matchingStops.add(stopName to dist)
            }
        }
        return matchingStops.sortedBy { it.second }
    }
}

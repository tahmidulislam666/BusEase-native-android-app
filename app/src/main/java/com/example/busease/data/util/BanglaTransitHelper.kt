package com.example.busease.data.util

import com.example.busease.data.AppLanguage

/**
 * Utility for bidirectional stop translation, transliteration matching, and bilingual route search.
 * Supports searching Dhaka transit stops in both Bangla (বাংলা) and English.
 */
object BanglaTransitHelper {

    private val PAREN_REGEX = Regex("""\([^)]*\)""")
    private val NON_ALPHANUM_REGEX = Regex("""[^a-z0-9\u0980-\u09ff]""")
    private val WHITESPACE_REGEX = Regex("""\s+""")
    private val DIGITS_ONLY_REGEX = Regex("""[^0-9]""")
    private val DOUBLE_REGEX = Regex("""\d+(?:\.\d+)?""")
    private val PUNCT_REGEX = Regex("""[.,/#!$%\^&\*;:{}=\-_`~()'"\?]""")

    // Direct mapping from English normalized stop names to accurate Bangla names
    private val EN_TO_BN_MAP: Map<String, String> = mapOf(
        "- ray saheb bazar" to "রায়সাহেব বাজার",
        "300 feet" to "৩০০ ফিট",
        "abdulla" to "আব্দুল্লাহপুর",
        "abdullahpur" to "আব্দুল্লাহপুর",
        "adabor" to "আদাবর",
        "adabor shyamoli" to "আদাবর শ্যামলী",
        "adamjee college" to "আদমজী কলেজ",
        "adamjee school" to "আদমজী স্কুল",
        "agargaon" to "আগারগাঁও",
        "airport" to "বিমানবন্দর / এয়ারপোর্ট",
        "airport jashimuddin (uttara)" to "এয়ারপোর্ট জসীমউদ্দীন",
        "amin bazar" to "আমিনবাজার",
        "ansar camp" to "আনসার ক্যাম্প",
        "arambagh" to "আরামবাগ",
        "arambagh kingdom" to "আরামবাগ কিংডম",
        "arambagh notre dame college" to "আরামবাগ নটরডেম কলেজ",
        "asad gate" to "আসাদগেট",
        "ashirbad" to "আশীর্বাদ",
        "ashulia" to "আশুলিয়া",
        "ashulia bazar" to "আশুলিয়া বাজার",
        "azampur" to "আজমপুর",
        "azimpur" to "আজিমপুর",
        "babubazar" to "বাবুবাজার",
        "badda" to "বাড্ডা",
        "badda link road" to "বাড্ডা লিংক রোড",
        "baipayl" to "বাইপাইল",
        "baitul mukarram" to "বায়তুল মোকাররম",
        "bakshi bazar" to "বকশীবাজার",
        "balaka" to "বলাকা",
        "balughat" to "বালুঘাট",
        "banani" to "বনানী",
        "banasree" to "বনশ্রী",
        "bangla college" to "বাংলা কলেজ",
        "bangla motor" to "বাংলামোটর",
        "bangla motor shahbag" to "বাংলামোটর শাহবাগ",
        "bangladesh bank" to "বাংলাদেশ ব্যাংক",
        "baromi" to "বারমী",
        "bashabo" to "বাসাবো",
        "bashtola" to "বাঁশতলা",
        "bashtola -" to "বাঁশতলা",
        "bashundhara" to "বসুন্ধরা",
        "bashundhara (300 feet gate)" to "বসুন্ধরা ৩০০ ফিট গেট",
        "bata signal" to "বাটা সিগন্যাল",
        "beribadh" to "বেড়িবাঁধ",
        "beribadh tin rastar moor" to "বেড়িবাঁধ তিন রাস্তার মোড়",
        "bijoy sarani" to "বিজয় সরণি",
        "birulia" to "বিরুলিয়া",
        "board bazar" to "বোর্ড বাজার",
        "bosila" to "বসিলা",
        "bot tola" to "বটতলা",
        "cantonment" to "সেনানিবাস / ক্যান্টনমেন্ট",
        "chairman bari" to "চেয়ারম্যান বাড়ি",
        "chandra" to "চন্দ্রা",
        "chankhar pul" to "চাঁনখারপুল",
        "chashara" to "চাষাড়া",
        "chawkbazar" to "চকবাজার",
        "chiriyakhana" to "চিড়িয়াখানা",
        "chittagong road" to "চট্টগ্রাম রোড",
        "city college" to "সিটি কলেজ",
        "cmh" to "সিএমএইচ (CMH)",
        "college gate" to "কলেজ গেট",
        "dainik bangla moor" to "দৈনিক বাংলা মোড়",
        "darussalam" to "দারুসসালাম",
        "dayaganj" to "দয়াগঞ্জ",
        "demra" to "ডেমরা",
        "demra staff quarter" to "ডেমরা স্টাফ কোয়ার্টার",
        "dhakeshwari" to "ঢাকেশ্বরী",
        "dhaka medical" to "ঢাকা মেডিকেল",
        "dhamra" to "ধামরাই",
        "dhamrai" to "ধামরাই",
        "dhanmondi" to "ধানমন্ডি",
        "dhanmondi 15" to "ধানমন্ডি ১৫",
        "dhanmondi 27" to "ধানমন্ডি ২৭",
        "dhanmondi 32" to "ধানমন্ডি ৩২",
        "dhanmondi 32 kalabagan" to "ধানমন্ডি ৩২ কলাবাগান",
        "dhalpur" to "ধলপুর",
        "dholairpar" to "ধোলাইরপাড়",
        "dhour" to "ধউর",
        "dhupkhola" to "ধূপখোলা",
        "dia bari" to "দিয়াবাড়ী",
        "diabari" to "দিয়াবাড়ী",
        "dillu road" to "দিলু রোড",
        "duaripara" to "দুয়ারীপাড়া",
        "ecb square" to "ইসিবি চত্বর",
        "eden college" to "ইডেন কলেজ",
        "epz" to "ইপিজেড (EPZ)",
        "fakirapul" to "ফকিরাপুল",
        "fantasy kingdom" to "ফ্যান্টাসি কিংডম",
        "farmgate" to "ফার্মগেট",
        "farmgate bijoy sarani" to "ফার্মগেট বিজয় সরণি",
        "fulbaria" to "ফুলবাড়িয়া",
        "gabtoli" to "গাবতলী",
        "gandaria" to "গেন্ডারিয়া",
        "garrison (cantonment)" to "গ্যারিসন ক্যান্টনমেন্ট",
        "gazipur" to "গাজীপুর",
        "gazipur bypass" to "গাজীপুর বাইপাস",
        "gazipur chourasta" to "গাজীপুর চৌরাস্তা",
        "gazipur chowrasta" to "গাজীপুর চৌরাস্তা",
        "ghatar char" to "ঘাটারচর",
        "golap shah mazar" to "গোলাপ শাহ মাজার",
        "golapbag chourasta" to "গোলাপবাগ চৌরাস্তা",
        "gpo" to "জিপিও (GPO)",
        "gulistan" to "গুলিস্তান",
        "gulshan" to "গুলশান",
        "gulshan 1" to "গুলশান ১",
        "gulshan 2" to "গুলশান ২",
        "gulshan link road" to "গুলশান লিংক রোড",
        "hasnabad" to "হাসনাবাদ",
        "hazaribag" to "হাজারীবাগ",
        "hazipara" to "হাজী পাড়া",
        "hemayetpur" to "হেমায়েতপুর",
        "high court" to "হাইকোর্ট",
        "house building" to "হাউস বিল্ডিং",
        "idb" to "আইডিবি (IDB)",
        "itfaq moor" to "ইত্তেফাক মোড়",
        "ittefaq moor" to "ইত্তেফাক মোড়",
        "ittefaq moor sayedabad" to "ইত্তেফাক মোড় সায়েদাবাদ",
        "jahangir gate" to "জাহাঙ্গীর গেট",
        "jakir hossen road" to "জাকির হোসেন রোড",
        "jalkuri" to "জালকুড়ি",
        "jamgora" to "জামগড়া",
        "jamuna future park" to "যমুনা ফিউচার পার্ক",
        "janapath" to "জনপথ",
        "janapath moor" to "জনপথ মোড়",
        "japan garden city" to "জাপান গার্ডেন সিটি",
        "jarun" to "জারুন",
        "jashimuddin" to "জসীমউদ্দীন",
        "jashimuddin (uttara)" to "জসীমউদ্দীন উত্তরা",
        "jatrabari" to "যাত্রাবাড়ী",
        "jatrabari -" to "যাত্রাবাড়ী",
        "jigatola" to "জিগাতলা",
        "joydebpur" to "জয়দেবপুর",
        "jurain" to "জুরাইন",
        "kachukhet" to "কচুক্ষেত",
        "kadamtali" to "কদমতলী",
        "kajipara" to "কাজীপাড়া",
        "kakali" to "কাকলী",
        "kakrail" to "কাকরাইল",
        "kalabagan" to "কলাবাগান",
        "kalabagan city college" to "কলাবাগান সিটি কলেজ",
        "kalampur" to "কালামপুর",
        "kalshi" to "কালশী",
        "kalshi pallabi" to "কালশী পল্লবী",
        "kallyanpur" to "কল্যাণপুর",
        "kamalapur" to "কমলাপুর",
        "kamlapur" to "কমলাপুর",
        "kamarpara" to "কামারপাড়া",
        "kamrangirchar" to "কামরাঙ্গীরচর",
        "kanchan bridge" to "কাঞ্চন ব্রিজ",
        "kanchpur" to "কাঁচপুর",
        "karwan bazar" to "কারওয়ান বাজার",
        "kashimpur" to "কাশিমপুর",
        "katabon" to "কাটাবন",
        "kawla" to "কাওলা",
        "kawran bazar" to "কারওয়ান বাজার",
        "kazipara" to "কাজীপাড়া",
        "kazipara shewrapara" to "কাজীপাড়া শেওড়াপাড়া",
        "kazla" to "কাজলা",
        "keraniganj" to "কেরানীগঞ্জ",
        "khamar bari" to "খামারবাড়ি",
        "khamar bari -" to "খামারবাড়ি",
        "khamar bari farmgate" to "খামারবাড়ি ফার্মগেট",
        "khamarbari" to "খামারবাড়ি",
        "khilgaon" to "খিলগাঁও",
        "khilgaon flyover" to "খিলগাঁও ফ্লাইওভার",
        "khilgaon khidma hospital" to "খিলগাঁও খিদমাহ হাসপাতাল",
        "khilkhet" to "খিলক্ষেত",
        "kolabagan" to "কলাবাগান",
        "konabari" to "কোনাবাড়ী",
        "kuchimura" to "কুচিমুড়া",
        "kuril" to "কুড়িল",
        "kuril  bishwa road" to "কুড়িল বিশ্বরোড",
        "kuril bishwa road" to "কুড়িল বিশ্বরোড",
        "kuril bissho road" to "কুড়িল বিশ্বরোড",
        "kuril chourasta" to "কুড়িল চৌরাস্তা",
        "kuril flyover" to "কুড়িল ফ্লাইওভার",
        "lalbagh" to "লালবাগ",
        "madanpur" to "মদনপুর",
        "madhya badda" to "মধ্য বাড্ডা",
        "malibagh" to "মালিবাগ",
        "malibagh moor" to "মালিবাগ মোড়",
        "malibagh railgate" to "মালিবাগ রেলগেট",
        "manik mia avenue" to "মানিক মিয়া এভিনিউ",
        "manik nagar" to "মানিকনগর",
        "manikganj" to "মানিকগঞ্জ",
        "maowa" to "মাওয়া",
        "matsya bhaban" to "মৎস্য ভবন",
        "matuail" to "মাতুয়াইল",
        "mazar road" to "মাজার রোড",
        "meghna ghat" to "মেঘনা ঘাট",
        "merul" to "মেরুল বাড্ডা",
        "mes" to "এমইএস (MES)",
        "metro hall" to "মেট্রো হল",
        "mill gate" to "মিল গেট",
        "mirpur 1" to "মিরপুর ১",
        "mirpur 10" to "মিরপুর ১০",
        "mirpur 11" to "মিরপুর ১১",
        "mirpur 11.5" to "মিরপুর ১১.৫",
        "mirpur 12" to "মিরপুর ১২",
        "mirpur 13" to "মিরপুর ১৩",
        "mirpur 14" to "মিরপুর ১৪",
        "mirpur 2" to "মিরপুর ২",
        "mirpur 2 mirpur 10" to "মিরপুর ২ - মিরপুর ১০",
        "mirpur dohs" to "মিরপুর ডিওএইচএস (DOHS)",
        "mirpur sony cinema hall" to "মিরপুর সনি সিনেমা হল",
        "mitford ghat" to "মিটফোর্ড ঘাট",
        "mogbazar" to "মগবাজার",
        "mogbazar mohakhali" to "মগবাজার মহাখালী",
        "moghbazar" to "মগবাজার",
        "mohakhali" to "মহাখালী",
        "mohammadpur" to "মোহাম্মদপুর",
        "mohammadpur bus stand" to "মোহাম্মদপুর বাস স্ট্যান্ড",
        "motijheel" to "মতিঝিল",
        "motsho bhaban" to "মৎস্য ভবন",
        "mouchak" to "মৌচাক",
        "mugdapara" to "মুগদাপাড়া",
        "nabisco" to "নাবিস্কো",
        "nadda" to "নদ্দা",
        "nandan park" to "নন্দন পার্ক",
        "narshinghapur" to "নরসিংহপুর",
        "nawabganj" to "নবাবগঞ্জ",
        "naya bazar" to "নয়াবাজার",
        "new market" to "নিউ মার্কেট",
        "new market nilkhet" to "নিউ মার্কেট নীলক্ষেত",
        "nila market" to "নীলা মার্কেট",
        "nilkhet" to "নীলক্ষেত",
        "nimtola" to "নিমতলী",
        "nobinagar" to "নবীনগর",
        "nobinagar baipayl" to "নবীনগর বাইপাইল",
        "nobinagar chandra" to "নবীনগর চন্দ্রা",
        "notun bazar" to "নতুন বাজার",
        "old airport" to "পুরাতন বিমানবন্দর",
        "palashi" to "পলাশী",
        "palli bidyut" to "পল্লী বিদ্যুৎ",
        "pallabi" to "পল্লবী",
        "paltan" to "পল্টন",
        "panthapath" to "পান্থপথ",
        "panthopoth" to "পান্থপথ",
        "paribagh" to "পরিবাগ",
        "paturia" to "পাটুরিয়া",
        "police plaza" to "পুলিশ প্লাজা",
        "postagola" to "পোস্তগোলা",
        "postogola" to "পোস্তগোলা",
        "press club" to "প্রেস ক্লাব",
        "press club  paltan" to "প্রেস ক্লাব পল্টন",
        "proshika moor" to "প্রশিকা মোড়",
        "purobi" to "পুরবী",
        "purobi pallabi" to "পুরবী পল্লবী",
        "rajarbag" to "রাজারবাগ",
        "rajdhani market" to "রাজধানী মার্কেট",
        "rajendrapur" to "রাজেন্দ্রপুর",
        "rajlakshmi" to "রাজলক্ষ্মী",
        "rajlakshmi house building" to "রাজলক্ষ্মী হাউস বিল্ডিং",
        "rampura" to "রামপুরা",
        "rampura bazar" to "রামপুরা বাজার",
        "rampura bridge" to "রামপুরা ব্রিজ",
        "ray saheb bazar" to "রায়সাহেব বাজার",
        "ray shaheb bazar" to "রায়সাহেব বাজার",
        "rayer bazar" to "রায়েরবাজার",
        "rayerbag" to "রায়েরবাগ",
        "ring road" to "রিং রোড",
        "rupnagar" to "রূপনগর",
        "rupnagar abashik" to "রূপনগর আবাসিক",
        "sadarghat" to "সদরঘাট",
        "sainik club" to "সৈনিক ক্লাব",
        "salimullah road" to "সলিমুল্লাহ রোড",
        "sanarpar" to "সানারপাড়",
        "sat rasta" to "সাতরাস্তা",
        "satrasta" to "সাতরাস্তা",
        "saudi colony" to "সৌদি কলোনি",
        "savar" to "সাভার",
        "savar cantonment" to "সাভার সেনানিবাস",
        "sayedabad" to "সায়েদাবাদ",
        "science lab" to "সায়েন্স ল্যাব",
        "shahbag" to "শাহবাগ",
        "shahjadpur" to "শাহজাদপুর",
        "shankar" to "শংকর",
        "shantinagar" to "শান্তিনগর",
        "shewra" to "শেওড়া",
        "shewrapara" to "শেওড়াপাড়া",
        "shia mosque" to "শিয়া মসজিদ",
        "shib bari" to "শিব বাড়ি",
        "shibu market" to "শিবু মার্কেট",
        "shimultola" to "শিমুলতলা",
        "shishu mela" to "শিশু মেলা",
        "shiyal bari" to "শিয়ালবাড়ী",
        "shonbari sreenagar" to "শনবাড়ি শ্রীনগর",
        "shonir akhra" to "শনির আখড়া",
        "shanir akhra" to "শনির আখড়া",
        "shooting club" to "শুটিং ক্লাব",
        "showari ghat" to "সোয়ারীঘাট",
        "shukrabad" to "শুক্রাবাদ",
        "shyamoli" to "শ্যামলী",
        "sikder medical college" to "সিকদার মেডিকেল কলেজ",
        "signal" to "সিগন্যাল",
        "sign board" to "সাইনবোর্ড",
        "sony cenema hall" to "সনি সিনেমা হল",
        "sony cinema hall" to "সনি সিনেমা হল",
        "sony cinema hall mirpur 1" to "সনি সিনেমা হল মিরপুর ১",
        "south banasree" to "দক্ষিণ বনশ্রী",
        "sreepur" to "শ্রীপুর",
        "staff road" to "স্টাফ রোড",
        "star kabab" to "স্টার কাবাব ধানমন্ডি",
        "station road" to "স্টেশন রোড",
        "sura bari" to "সুরাবাড়ি",
        "tajmahal road" to "তাজমহল রোড",
        "taltola" to "তালতলা",
        "tarabo" to "তারাবো",
        "technical" to "টেকনিক্যাল",
        "technical -" to "টেকনিক্যাল",
        "tikatuli" to "টিকাটুলি",
        "tivoli" to "টিভোলি",
        "tolarbag" to "টোলারবাগ",
        "tongi" to "টঙ্গী",
        "town hall" to "টাউন হল",
        "tt para" to "টিটি পাড়া",
        "uttar badda" to "উত্তর বাড্ডা",
        "uttara" to "উত্তরা",
        "vashantek" to "ভাসানটেক",
        "victoria park" to "ভিক্টোরিয়া পার্ক",
        "vulta" to "ভুলতা",
        "wireless" to "ওয়ারলেস গেট",
        "workshop" to "ওয়ার্কশপ",
        "zia uddyan" to "জিয়া উদ্যান",
        "zirabo" to "জিরাবো",
        "zirani bazar" to "জিরানী বাজার"
    )

    // Reverse lookup for matching Bangla search query back to English bus dataset stop
    private val BN_TO_EN_MAP: Map<String, String> by lazy {
        val map = mutableMapOf<String, String>()
        for ((en, bn) in EN_TO_BN_MAP) {
            val cleanBn = normalizeBangla(bn)
            map[cleanBn] = en
            // Also map tokens if composite (e.g. "বিমানবন্দর" -> "airport")
            bn.split('/', '(', ')', '-').forEach { part ->
                val p = normalizeBangla(part)
                if (p.length >= 3) {
                    map[p] = en
                }
            }
        }
        map
    }

    /**
     * Checks if a string contains any Bengali characters (Unicode range \u0980-\u09FF).
     */
    fun isBangla(text: String): Boolean {
        return text.any { it in '\u0980'..'\u09FF' }
    }

    /**
     * Converts Bangla numerals (০-৯) in a string to standard ASCII digits (0-9).
     */
    fun banglaToEnglishDigits(input: String): String {
        val sb = java.lang.StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                '০' -> sb.append('0')
                '১' -> sb.append('1')
                '২' -> sb.append('2')
                '৩' -> sb.append('3')
                '৪' -> sb.append('4')
                '৫' -> sb.append('5')
                '৬' -> sb.append('6')
                '৭' -> sb.append('7')
                '৮' -> sb.append('8')
                '৯' -> sb.append('9')
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private val stopTokenCache = java.util.concurrent.ConcurrentHashMap<String, Set<String>>()

    /**
     * Extracts and parses the first integer from a string containing Bangla or English digits.
     * E.g. "২২ টাকা" -> 22, "১০ টাকা" -> 10, "15 BDT" -> 15.
     */
    fun parseBanglaInt(text: String): Int? {
        val en = banglaToEnglishDigits(text)
        val digits = en.replace(DIGITS_ONLY_REGEX, "")
        return digits.toIntOrNull()
    }

    /**
     * Extracts and parses distance in kilometers from a string containing Bangla or English digits.
     * E.g. "৫.৪ কিঃমিঃ" -> 5.4, "১১.১ কিঃমিঃ" -> 11.1, "৫ কিঃমিঃ" -> 5.0.
     */
    fun parseBanglaDouble(text: String): Double? {
        val en = banglaToEnglishDigits(text)
        val match = DOUBLE_REGEX.find(en)
        return match?.value?.toDoubleOrNull()
    }

    /**
     * Tokenizes a stop name for accurate matching without punctuation or numeral mismatches.
     * E.g. "মিরপুর-১১ - Mirpur-11" -> {"মিরপুর", "11", "mirpur"}
     */
    fun tokenizeStop(text: String): Set<String> {
        return stopTokenCache.computeIfAbsent(text) { key ->
            val nfc = java.text.Normalizer.normalize(key, java.text.Normalizer.Form.NFC)
            val s = banglaToEnglishDigits(nfc).lowercase()
                .replace(PAREN_REGEX, " ")
                .replace(NON_ALPHANUM_REGEX, " ")
            s.split(WHITESPACE_REGEX).filter { it.isNotBlank() }.toSet()
        }
    }

    /**
     * Normalizes Bengali text by removing punctuation, extra whitespaces, and standardizing Unicode composition.
     */
    fun normalizeBangla(text: String): String {
        return java.text.Normalizer.normalize(text, java.text.Normalizer.Form.NFC)
            .trim()
            .replace(PUNCT_REGEX, " ")
            .replace(WHITESPACE_REGEX, " ")
            .trim()
    }

    /**
     * Converts an English stop name to its Bangla name. If not mapped, returns the original name.
     */
    fun getBanglaStopName(englishStopName: String): String {
        val clean = englishStopName.lowercase().trim()
            .removePrefix("- ")
            .removeSuffix(" -")
            .trim()
        return EN_TO_BN_MAP[clean] ?: englishStopName
    }

    /**
     * Formats a stop name nicely based on the current application language.
     * In Bangla mode: returns "ফার্মগেট (Farmgate)" or just "ফার্মগেট"
     */
    fun formatBilingualStop(englishStopName: String, lang: AppLanguage, showBoth: Boolean = false): String {
        val bangla = getBanglaStopName(englishStopName)
        if (lang == AppLanguage.BANGLA) {
            return if (showBoth && bangla != englishStopName) "$bangla ($englishStopName)" else bangla
        }
        return englishStopName
    }

    /**
     * Checks if a bus stop matches a user search query or autocomplete typing.
     * Supports prefix matching, substring matching, bilingual Bangla/English mapping,
     * and numeral conversion from the very first character typed.
     */
    fun doesStopMatchQuery(stopName: String, query: String): Boolean {
        val q = java.text.Normalizer.normalize(query.trim(), java.text.Normalizer.Form.NFC)
        if (q.isEmpty()) return true

        // Handle bilingual formatted inputs like "উত্তরা - Uttara" or "ফার্মগেট - Farmgate"
        if (q.contains(" - ")) {
            val parts = q.split(" - ").map { it.trim() }.filter { it.isNotEmpty() }
            if (parts.any { part -> doesSingleQueryMatchStop(stopName, part) }) {
                return true
            }
        }

        return doesSingleQueryMatchStop(stopName, q)
    }

    private fun doesSingleQueryMatchStop(stopName: String, q: String): Boolean {
        val qLower = q.lowercase()
        val stopNfc = java.text.Normalizer.normalize(stopName, java.text.Normalizer.Form.NFC)
        val stopLower = stopNfc.lowercase()

        // 1. Direct case-insensitive substring match (fastest and handles typing from 1+ chars)
        if (stopLower.contains(qLower)) return true

        // 2. Normalized digit match (e.g. '১০' <-> '10', '১' <-> '1')
        val qNormDigits = banglaToEnglishDigits(qLower)
        val stopNormDigits = banglaToEnglishDigits(stopLower)
        if (stopNormDigits.contains(qNormDigits)) return true

        // 3. Token prefix matching (e.g. typing "far" matches "farmgate", "mir" matches "mirpur")
        val qTokens = tokenizeStop(q)
        val stopTokens = tokenizeStop(stopNfc)
        if (qTokens.isNotEmpty() && stopTokens.isNotEmpty()) {
            val allTokensMatch = qTokens.all { qTok ->
                stopTokens.any { sTok -> sTok.startsWith(qTok) || sTok.contains(qTok) }
            }
            if (allTokensMatch) return true
        }

        // 4. If query is in English, check Bangla translated equivalent
        val qBangla = getBanglaStopName(q)
        if (qBangla != q && stopNfc.contains(qBangla)) return true

        // 5. If stopName has a mapped Bangla name, check against query
        val stopBangla = getBanglaStopName(stopNfc)
        if (stopBangla != stopNfc) {
            val stopBnLower = java.text.Normalizer.normalize(stopBangla, java.text.Normalizer.Form.NFC).lowercase()
            if (stopBnLower.contains(qLower)) return true
            val stopBnNormDigits = banglaToEnglishDigits(stopBnLower)
            if (stopBnNormDigits.contains(qNormDigits)) return true
        }

        // 6. If query is in Bangla, check reverse English mapping
        if (isBangla(q)) {
            val normQ = normalizeBangla(q)
            val normStop = normalizeBangla(stopNfc)
            if (normStop.contains(normQ)) return true

            for ((bnKey, enVal) in BN_TO_EN_MAP) {
                if (bnKey.startsWith(normQ) || bnKey.contains(normQ) || normQ.startsWith(bnKey)) {
                    if (stopLower.contains(enVal.lowercase())) return true
                }
            }
        }

        return false
    }

    /**
     * Given any search query (Bangla or English), attempts to resolve it
     * into the best matching canonical English stop name present in the dataset.
     */
    fun resolveCanonicalEnglishStop(query: String, allStops: List<String>): String? {
        val q = query.trim()
        if (q.isEmpty()) return null

        // 1. Direct exact or substring match in allStops
        allStops.firstOrNull { it.equals(q, ignoreCase = true) }?.let { return it }
        allStops.firstOrNull { it.contains(q, ignoreCase = true) }?.let { return it }

        // 2. If Bangla query, search via translation map
        if (isBangla(q)) {
            val normQ = normalizeBangla(q)
            for (stop in allStops) {
                val bn = getBanglaStopName(stop)
                val normBn = normalizeBangla(bn)
                if (normBn == normQ || normBn.contains(normQ) || normQ.contains(normBn)) {
                    return stop
                }
            }
        }

        return null
    }
}

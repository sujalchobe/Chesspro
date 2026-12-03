package com.example.ui.theme

data class AcasLocaleBundle(
    val code: String,
    val nativeName: String,
    val liveTab: String,
    val boardTab: String,
    val enginesTab: String,
    val toolsTab: String,
    val ghostMode: String,
    val coachReady: String,
    val bestMove: String,
    val humanReply: String,
    val floatingHud: String
)

object AcasI18n {
    val supportedLocales: List<AcasLocaleBundle> = listOf(
        AcasLocaleBundle("en", "English", "Live", "Board", "Engines", "Tools", "Ghost", "Coach Ready", "Best Move", "Maia Reply", "Overlay"),
        AcasLocaleBundle("es", "Español", "En Vivo", "Tablero", "Motores", "Herram.", "Fantasma", "Entrenador", "Mejor Jugada", "Respuesta Maia", "Flotante"),
        AcasLocaleBundle("fr", "Français", "Direct", "Échiquier", "Moteurs", "Outils", "Fantôme", "Coach Prêt", "Meilleur Coup", "Réponse Maia", "Superp."),
        AcasLocaleBundle("de", "Deutsch", "Live", "Brett", "Engines", "Tools", "Geist", "Coach Bereit", "Bester Zug", "Maia Zug", "Overlay"),
        AcasLocaleBundle("pt", "Português", "Ao Vivo", "Tabuleiro", "Motores", "Ferram.", "Fantasma", "Treinador", "Melhor Lance", "Lance Maia", "Flutuante"),
        AcasLocaleBundle("ru", "Русский", "Эфир", "Доска", "Движки", "Инстр.", "Призрак", "Тренер", "Лучший ход", "Ход Maia", "Оверлей"),
        AcasLocaleBundle("zh", "中文", "实时", "棋盘", "引擎", "工具", "隐身", "教练就绪", "最佳走法", "人类预测", "悬浮窗"),
        AcasLocaleBundle("ja", "日本語", "ライブ", "盤面", "エンジン", "ツール", "ゴースト", "コーチ待機", "最善手", "Maia予測", "オーバーレイ"),
        AcasLocaleBundle("ko", "한국어", "라이브", "체스판", "엔진", "도구", "고스트", "코치 준비", "최선의 수", "Maia 예측", "오버레이"),
        AcasLocaleBundle("hi", "हिन्दी", "लाइव", "बोर्ड", "इंजन", "टूल्स", "घोस्ट", "कोच तैयार", "सर्वश्रेष्ठ चाल", "Maia उत्तर", "ओवरले"),
        AcasLocaleBundle("ar", "العربية", "مباشر", "الرقعة", "المحركات", "الأدوات", "شبح", "المدرب جاهز", "أفضل نقلة", "توقع Maia", "نافذة"),
        AcasLocaleBundle("tr", "Türkçe", "Canlı", "Tahta", "Motorlar", "Araçlar", "Hayalet", "Koç Hazır", "En İyi Hamle", "Maia Tahmini", "Katman"),
        AcasLocaleBundle("pl", "Polski", "Na żywo", "Szachown.", "Silniki", "Narzędzia", "Duch", "Trener", "Najlepszy", "Ruch Maia", "Nakładka"),
        AcasLocaleBundle("it", "Italiano", "Live", "Scacch.", "Motori", "Strumenti", "Fantasma", "Coach", "Mossa Migl.", "Risposta Maia", "Overlay"),
        AcasLocaleBundle("nl", "Nederlands", "Live", "Bord", "Engines", "Tools", "Spook", "Coach", "Beste Zet", "Maia Zet", "Overlay"),
        AcasLocaleBundle("uk", "Українська", "Наживо", "Дошка", "Рушії", "Інстр.", "Привид", "Тренер", "Кращий хід", "Хід Maia", "Оверлей"),
        AcasLocaleBundle("vi", "Tiếng Việt", "Trực tiếp", "Bàn cờ", "Engine", "Công cụ", "Ẩn", "Huấn luyện", "Nước hay", "Dự đoán", "Nổi"),
        AcasLocaleBundle("id", "Bahasa Indonesia", "Langsung", "Papan", "Mesin", "Alat", "Hantu", "Pelatih", "Langkah Terbaik", "Prediksi Maia", "Overlay"),
        AcasLocaleBundle("th", "ไทย", "สด", "กระดาน", "เอ็นจิน", "เครื่องมือ", "ซ่อน", "โค้ชพร้อม", "ตาเดินดีสุด", "คาดการณ์", "ลอย"),
        AcasLocaleBundle("sv", "Svenska", "Live", "Bräde", "Motorer", "Verktyg", "Spöke", "Coach", "Bästa Drag", "Maia Svar", "Överlag"),
        AcasLocaleBundle("cs", "Čeština", "Živě", "Šachov.", "Motory", "Nástroje", "Duch", "Trenér", "Nejlepší tah", "Tah Maia", "Překryv"),
        AcasLocaleBundle("ro", "Română", "Live", "Tablă", "Motoare", "Unelte", "Fantomă", "Antrenor", "Cea mai bună", "Răspuns Maia", "Suprap."),
        AcasLocaleBundle("hu", "Magyar", "Élő", "Tábla", "Motorok", "Eszközök", "Szellem", "Edző", "Legjobb lépés", "Maia tipp", "Átfedés"),
        AcasLocaleBundle("el", "Ελληνικά", "Ζωντανά", "Σκακιέρα", "Μηχανές", "Εργαλεία", "Φάντασμα", "Προπονητής", "Καλύτερη", "Πρόβλεψη", "Επικάλ."),
        AcasLocaleBundle("fi", "Suomi", "Live", "Lauta", "Moottorit", "Työkalut", "Haamu", "Valmentaja", "Paras siirto", "Maia-arvio", "Päälle"),
        AcasLocaleBundle("da", "Dansk", "Live", "Bræt", "Motorer", "Værktøj", "Spøgelse", "Træner", "Bedste træk", "Maia svar", "Overlay"),
        AcasLocaleBundle("no", "Norsk", "Live", "Brett", "Motorer", "Verktøy", "Spøkelse", "Trener", "Beste trekk", "Maia svar", "Overlegg"),
        AcasLocaleBundle("he", "עברית", "חי", "לוח", "מנועים", "כלים", "רוח", "מאמן", "מהלך מיטבי", "תחזית", "שכבה"),
        AcasLocaleBundle("fa", "فارسی", "زنده", "صفحه", "موتورها", "ابزارها", "شبح", "مربی", "بهترین حرکت", "پیش‌بینی", "شناور"),
        AcasLocaleBundle("bn", "বাংলা", "লাইভ", "বোর্ড", "ইঞ্জিন", "টুলস", "ঘোস্ট", "কোচ", "সেরা চাল", "Maia চাল", "ওভারলে"),
        AcasLocaleBundle("fil", "Filipino", "Live", "Board", "Engines", "Tools", "Ghost", "Coach", "Best Move", "Maia Reply", "Overlay")
    )

    fun bundleFor(code: String): AcasLocaleBundle =
        supportedLocales.firstOrNull { it.code == code } ?: supportedLocales.first()
}

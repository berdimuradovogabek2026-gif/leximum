package uz.leximum.app.data

/**
 * Namunaviy (boshlang'ich) kontent. To'liq baza keyinchalik administrator orqali qo'shiladi.
 * Savollar va izohlarni rasmiy manba (lex.uz) bilan tekshirib borish tavsiya etiladi.
 */
object SeedData {

    val categories = listOf(
        Category("konst", "Konstitutsiya"),
        Category("qonun", "Qonunlar"),
        Category("fan", "Huquqiy fanlar"),
        Category("saylov", "Saylov huquqi"),
        Category("organ", "Davlat organlari"),
        Category("fuqaro", "Fuqarolik huquqi"),
        Category("jinoyat", "Jinoyat huquqi"),
        Category("mamuriy", "Ma'muriy huquq"),
        Category("boshqa", "Boshqa huquqiy yo'nalishlar")
    )

    private fun q(
        id: String, cat: String, topic: String, level: Level,
        text: String, options: List<String>, correct: Int, expl: String
    ) = Question(id, cat, topic, level, text, options, correct, expl)

    val questions: List<Question> = listOf(
        q("k1", "konst", "Konstitutsiya tarixi", Level.EASY,
            "O'zbekiston Respublikasining amaldagi Konstitutsiyasi dastlab qachon qabul qilingan?",
            listOf("1991 yil 31 avgustda", "1992 yil 8 dekabrda", "1993 yil 1 sentyabrda", "1995 yil 2 martda"), 1,
            "Konstitutsiya 1992 yil 8 dekabrda qabul qilingan. Shu sababli 8 dekabr — Konstitutsiya kuni."),
        q("k2", "konst", "Davlat tili", Level.EASY,
            "Konstitutsiyaga ko'ra O'zbekiston Respublikasining davlat tili qaysi?",
            listOf("Rus tili", "O'zbek tili", "Ingliz tili", "Qoraqalpoq tili"), 1,
            "Davlat tili — o'zbek tili. Shu bilan birga davlat respublika hududida yashovchi barcha millat va elatlarning tillarini hurmat qiladi."),
        q("k3", "konst", "Prezident", Level.MEDIUM,
            "Konstitutsiyaning 2023 yilgi yangi tahririga ko'ra Prezident necha yil muddatga saylanadi?",
            listOf("4 yil", "5 yil", "6 yil", "7 yil"), 3,
            "2023 yil 30 aprelda referendum orqali qabul qilingan yangi tahrirda Prezident 7 yil muddatga saylanadi va ketma-ket ikki muddatdan ortiq saylanishi mumkin emas."),
        q("k4", "konst", "Qoraqalpog'iston", Level.MEDIUM,
            "Qoraqalpog'iston Respublikasi Konstitutsiyada qanday maqomga ega?",
            listOf("Avtonom viloyat", "O'zbekiston tarkibidagi suveren respublika", "Mustaqil davlat", "Maxsus iqtisodiy hudud"), 1,
            "Qoraqalpog'iston Respublikasi O'zbekiston Respublikasi tarkibidagi suveren respublikadir."),

        q("q1", "qonun", "Yuridik kuch", Level.EASY,
            "Normativ-huquqiy hujjatlar ichida eng oliy yuridik kuchga ega bo'lgan hujjat qaysi?",
            listOf("Prezident farmoni", "Vazirlar Mahkamasi qarori", "Konstitutsiya", "Kodeks"), 2,
            "Konstitutsiya eng oliy yuridik kuchga ega. Boshqa barcha hujjatlar unga zid bo'lmasligi shart."),

        q("o1", "organ", "Hokimiyat bo'linishi", Level.EASY,
            "Davlat hokimiyati qaysi prinsip asosida tashkil etiladi?",
            listOf("Hokimiyatlarning bir markazga jamlanishi",
                "Qonun chiqaruvchi, ijro etuvchi va sud hokimiyatlariga bo'linishi",
                "Faqat ijro hokimiyatining ustuvorligi",
                "Hokimiyatlarni birlashtirish"), 1,
            "Davlat hokimiyati qonun chiqaruvchi, ijro etuvchi va sud hokimiyatlariga bo'linish prinsipiga asoslanadi."),
        q("o2", "organ", "Oliy Majlis", Level.EASY,
            "Oliy Majlis qanday palatalardan iborat?",
            listOf("Qonunchilik palatasi va Senat", "Quyi va yuqori kengash", "Xalq kengashi va Vazirlar Mahkamasi", "Faqat bitta palata"), 0,
            "Oliy Majlis ikki palatadan — Qonunchilik palatasi va Senatdan iborat."),
        q("o3", "organ", "Qonunchilik palatasi", Level.MEDIUM,
            "Qonunchilik palatasi nechta deputatdan iborat?",
            listOf("100", "120", "150", "200"), 2,
            "Qonunchilik palatasi 150 nafar deputatdan iborat."),
        q("o4", "organ", "Senat", Level.MEDIUM,
            "Senat nechta a'zodan iborat?",
            listOf("50", "84", "100", "150"), 2,
            "Senat 100 nafar a'zodan iborat: 84 nafari hududiy vakillik organlari tomonidan saylanadi, 16 nafari Prezident tomonidan tayinlanadi."),
        q("o5", "organ", "Konstitutsiyaviy sud", Level.MEDIUM,
            "Konstitutsiyaviy sudning asosiy vazifasi nima?",
            listOf("Jinoyat ishlarini ko'rish", "Qonun va boshqa hujjatlarning Konstitutsiyaga muvofiqligini aniqlash",
                "Qonun loyihalarini tayyorlash", "Saylovlarni o'tkazish"), 1,
            "Konstitutsiyaviy sud qonunlar va boshqa normativ hujjatlarning Konstitutsiyaga muvofiqligini aniqlaydi."),

        q("s1", "saylov", "Saylov huquqi", Level.EASY,
            "O'zbekiston Respublikasi fuqarolari saylov huquqiga necha yoshdan ega bo'ladi?",
            listOf("16", "18", "21", "25"), 1,
            "Saylov huquqi 18 yoshga to'lgan fuqarolarga tegishli. Qonunda ko'rsatilgan istisnolar mavjud."),
        q("s2", "saylov", "Saylov tamoyillari", Level.EASY,
            "Saylovlar qanday tamoyillar asosida o'tkaziladi?",
            listOf("Umumiy, teng, to'g'ridan-to'g'ri saylov huquqi asosida yashirin ovoz berish yo'li bilan",
                "Faqat ochiq ovoz berish bilan",
                "Vakillar orqali, ochiq ovoz berish bilan",
                "Faqat bitta ro'yxat asosida"), 0,
            "Saylovlar umumiy, teng va to'g'ridan-to'g'ri saylov huquqi asosida, yashirin ovoz berish yo'li bilan o'tkaziladi."),
        q("s3", "saylov", "Prezidentlikka nomzod", Level.MEDIUM,
            "Prezidentlikka nomzodga qo'yiladigan eng kam yosh talabi qanday?",
            listOf("25 yosh", "30 yosh", "35 yosh", "45 yosh"), 2,
            "Prezidentlikka nomzod kamida 35 yoshda bo'lishi kerak. Qolgan shartlar (davlat tilini bilish, doimiy yashash muddati) Konstitutsiya va Saylov kodeksida belgilangan."),

        q("f1", "fuqaro", "Muomala layoqati", Level.EASY,
            "Fuqarolik muomala layoqati to'liq hajmda qaysi yoshdan boshlanadi?",
            listOf("14 yoshdan", "16 yoshdan", "18 yoshdan", "21 yoshdan"), 2,
            "Muomala layoqati to'liq hajmda 18 yoshdan vujudga keladi. Qonunda alohida istisnolar mavjud."),
        q("f2", "fuqaro", "Mulk huquqi", Level.EASY,
            "Mulk huquqi qanday vakolatlarni o'z ichiga oladi?",
            listOf("Faqat egalik qilish", "Egalik qilish, foydalanish va tasarruf etish", "Faqat tasarruf etish", "Faqat foydalanish"), 1,
            "Mulk huquqi egalik qilish, foydalanish va tasarruf etish vakolatlaridan iborat."),
        q("f3", "fuqaro", "Fuqarolik huquqi subyektlari", Level.MEDIUM,
            "Fuqarolik huquqi munosabatlarining subyektlari kimlar?",
            listOf("Faqat jismoniy shaxslar", "Faqat yuridik shaxslar", "Jismoniy va yuridik shaxslar hamda davlat", "Faqat davlat organlari"), 2,
            "Fuqarolik munosabatlarida jismoniy va yuridik shaxslar, shuningdek davlat ishtirok etadi."),
        q("f4", "fuqaro", "Da'vo muddati", Level.HARD,
            "Fuqarolik kodeksiga ko'ra da'vo muddatining umumiy muddati qancha?",
            listOf("1 yil", "3 yil", "5 yil", "10 yil"), 1,
            "Umumiy da'vo muddati 3 yil. Ayrim hollar uchun qisqaroq yoki uzoqroq muddatlar belgilanishi mumkin. Amaldagi matnni lex.uz'da tekshiring."),

        q("j1", "jinoyat", "Jinoiy javobgarlik yoshi", Level.EASY,
            "Jinoiy javobgarlik umumiy qoidaga ko'ra necha yoshdan boshlanadi?",
            listOf("14 yoshdan", "16 yoshdan", "18 yoshdan", "21 yoshdan"), 1,
            "Umumiy qoida bo'yicha jinoiy javobgarlik 16 yoshdan boshlanadi. Ayrim og'ir jinoyatlar uchun qonunda boshqacha yosh nazarda tutilgan."),
        q("j2", "jinoyat", "Aybsizlik prezumpsiyasi", Level.MEDIUM,
            "Aybsizlik prezumpsiyasiga ko'ra shaxs qachon aybdor deb topiladi?",
            listOf("Gumon qilingan paytdan", "Hibsga olinganda", "Sud hukmi qonuniy kuchga kirgandan so'ng", "Ayblov e'lon qilinganda"), 2,
            "Shaxsning aybi sudning qonuniy kuchga kirgan hukmi bilan belgilanadi. Shu paytgacha u aybsiz hisoblanadi."),
        q("j3", "jinoyat", "Qonunning orqaga qaytish kuchi", Level.MEDIUM,
            "Jinoyat qonunining orqaga qaytish kuchi haqidagi umumiy qoida qaysi?",
            listOf("Javobgarlikni og'irlashtiruvchi qonun orqaga qaytish kuchiga ega",
                "Javobgarlikni yengillashtiruvchi qonun orqaga qaytish kuchiga ega",
                "Har qanday qonun orqaga qaytish kuchiga ega",
                "Hech qanday qonun orqaga qaytish kuchiga ega emas"), 1,
            "Jinoyatni yo'qqa chiqaruvchi yoki jazoni yengillashtiruvchi qonun orqaga qaytish kuchiga ega; og'irlashtiruvchi qonun esa ega emas."),

        q("m1", "mamuriy", "Ma'muriy javobgarlik yoshi", Level.EASY,
            "Ma'muriy javobgarlikka tortish uchun umumiy yosh necha?",
            listOf("14 yosh", "16 yosh", "18 yosh", "21 yosh"), 1,
            "Ma'muriy javobgarlikka umumiy qoida bo'yicha 16 yoshga to'lgan shaxslar tortiladi."),
        q("m2", "mamuriy", "Huquqbuzarlik turlari", Level.EASY,
            "Ma'muriy huquqbuzarlik jinoyatdan nimasi bilan farq qiladi?",
            listOf("Jamoat uchun xavfliligi darajasining pastligi bilan", "Umuman farq qilmaydi",
                "Faqat yuridik shaxslar tomonidan sodir etilishi bilan", "Faqat og'zaki ogohlantirish bilan jazolanishi bilan"), 0,
            "Ma'muriy huquqbuzarlikning jamoat uchun xavfliligi jinoyatnikidan past bo'ladi."),
        q("m3", "mamuriy", "Asosiy kodeks", Level.EASY,
            "Ma'muriy huquqbuzarliklar uchun javobgarlikni belgilovchi asosiy kodeks qaysi?",
            listOf("Jinoyat kodeksi", "Fuqarolik kodeksi", "Ma'muriy javobgarlik to'g'risidagi kodeks", "Mehnat kodeksi"), 2,
            "Ma'muriy huquqbuzarliklar va ular uchun javobgarlik Ma'muriy javobgarlik to'g'risidagi kodeksda belgilanadi."),

        q("h1", "fan", "Huquq normasi", Level.EASY,
            "Huquq normasining klassik tuzilishi qaysi elementlardan iborat?",
            listOf("Gipoteza, dispozitsiya, sanksiya", "Maqsad, vosita, natija", "Subyekt, obyekt, jazo", "Kirish, asosiy qism, xulosa"), 0,
            "Gipoteza — shart, dispozitsiya — xulq-atvor qoidasi, sanksiya — qoida buzilganda keladigan oqibat."),
        q("h2", "fan", "Huquqbuzarlik tarkibi", Level.MEDIUM,
            "Huquqbuzarlik tarkibi qaysi elementlardan tashkil topadi?",
            listOf("Obyekt, obyektiv tomon, subyekt, subyektiv tomon", "Gipoteza, dispozitsiya, sanksiya",
                "Qonun, qaror, farmon", "Da'vo, javob, hukm"), 0,
            "Tarkib to'rt elementdan iborat: obyekt, obyektiv tomon, subyekt va subyektiv tomon."),
        q("h3", "fan", "Rasmiy e'lon qilish", Level.EASY,
            "Normativ-huquqiy hujjatlarni rasmiy e'lon qilishning ahamiyati nimada?",
            listOf("Ular keng jamoatchilikka ma'lum bo'ladi va qo'llanilishi uchun asos yaratiladi", "Faqat arxivda saqlash uchun",
                "Faqat sudyalarga ma'lum qilish uchun", "Hech qanday ahamiyati yo'q"), 0,
            "Rasmiy e'lon qilish hujjat mazmunini hamma uchun ochiq qiladi va uni qo'llash uchun asos bo'ladi.")
    )

    val lessons: List<Lesson> = listOf(
        Lesson("l1", "konst", "Konstitutsiya nima va nega muhim?",
            "Konstitutsiya — davlatning asosiy qonuni. U davlat tuzilishi, hokimiyat organlari faoliyatining asoslari hamda inson va fuqaro huquq va erkinliklarini belgilaydi.\n\nBoshqa barcha qonun hujjatlari Konstitutsiyaga zid bo'lmasligi kerak. Amaldagi Konstitutsiya 1992 yil 8 dekabrda qabul qilingan, 2023 yil 30 aprelda referendum orqali yangi tahrirda qabul qilingan."),
        Lesson("l2", "organ", "Hokimiyatlar bo'linishi",
            "Davlat hokimiyati uch tarmoqqa bo'linadi: qonun chiqaruvchi (Oliy Majlis), ijro etuvchi va sud hokimiyati.\n\nMaqsad — hokimiyat bir joyda to'planib qolishining oldini olish va tarmoqlar bir-birini nazorat qilishini ta'minlash."),
        Lesson("l3", "fan", "Huquq normasining tuzilishi",
            "Har bir huquq normasi odatda uch qismdan iborat bo'ladi.\n\nGipoteza — norma qaysi sharoitda amal qilishini ko'rsatadi. Dispozitsiya — qanday harakat qilish kerakligini belgilaydi. Sanksiya — qoida buzilganda qanday oqibat kelib chiqishini ko'rsatadi.\n\nBarcha normalarda uchala qism ham aniq yozilmasligi mumkin, ba'zilari mazmundan kelib chiqadi."),
        Lesson("l4", "fuqaro", "Fuqarolik huquqi asoslari",
            "Fuqarolik huquqi mulkiy va shaxsiy nomulkiy munosabatlarni tartibga soladi.\n\nUning asosiy subyektlari — jismoniy va yuridik shaxslar. Muomala layoqati — shaxsning o'z harakatlari bilan huquq olish va majburiyat yuklash qobiliyati; to'liq hajmda 18 yoshdan boshlanadi. Mulk huquqi egalik qilish, foydalanish va tasarruf etish vakolatlarini o'z ichiga oladi."),
        Lesson("l5", "jinoyat", "Jinoyat va ma'muriy huquqbuzarlik",
            "Ikkalasi ham huquqqa xilof harakat, ammo farqi jamoat uchun xavfliligi darajasida.\n\nJinoyat uchun javobgarlik Jinoyat kodeksida, ma'muriy huquqbuzarlik uchun Ma'muriy javobgarlik to'g'risidagi kodeksda belgilanadi. Ikkalasida ham javobgarlik faqat qonunda nazarda tutilgan hollarda va tartibda yuzaga keladi."),
        Lesson("l6", "saylov", "Saylov huquqi asoslari",
            "Saylov huquqining ikki tomoni bor: saylash huquqi (ovoz berish) va saylanish huquqi (nomzod bo'lish).\n\nSaylovlar umumiy, teng va to'g'ridan-to'g'ri saylov huquqi asosida, yashirin ovoz berish yo'li bilan o'tkaziladi. Batafsil qoidalar Saylov kodeksida belgilangan.")
    )

    val documents: List<LawDoc> = listOf(
        LawDoc("d1", "Konstitutsiya", "O'zbekiston Respublikasi Konstitutsiyasi",
            "Davlatning asosiy qonuni: davlat tuzilishi, hokimiyat organlari va inson huquqlari asoslari.", "https://lex.uz"),
        LawDoc("d2", "Kodeks", "Fuqarolik kodeksi",
            "Mulkiy va shaxsiy nomulkiy munosabatlarni, shartnomalar va majburiyatlarni tartibga soladi.", "https://lex.uz"),
        LawDoc("d3", "Kodeks", "Jinoyat kodeksi",
            "Qaysi qilmishlar jinoyat ekanligi va ular uchun jazolarni belgilaydi.", "https://lex.uz"),
        LawDoc("d4", "Kodeks", "Ma'muriy javobgarlik to'g'risidagi kodeks",
            "Ma'muriy huquqbuzarliklar, ular uchun javobgarlik va ish yuritish tartibini belgilaydi.", "https://lex.uz"),
        LawDoc("d5", "Kodeks", "Saylov kodeksi",
            "Saylovlarni tayyorlash va o'tkazish tartibini belgilaydi.", "https://lex.uz"),
        LawDoc("d6", "Kodeks", "Mehnat kodeksi",
            "Mehnat munosabatlari, ishchi va ish beruvchining huquq va majburiyatlarini tartibga soladi.", "https://lex.uz")
    )

    val videos: List<MediaItem> = listOf(
        MediaItem("v1", "Konstitutsiya", "Konstitutsiya asoslari (namunaviy dars)", "—"),
        MediaItem("v2", "Huquqiy fanlar", "Huquq normasi tuzilishi (namunaviy dars)", "—"),
        MediaItem("v3", "Fuqarolik huquqi", "Fuqarolik huquqiga kirish (namunaviy dars)", "—")
    )

    val audios: List<MediaItem> = listOf(
        MediaItem("a1", "Konstitutsiya", "Konstitutsiya: asosiy tushunchalar (namunaviy audio)", "—"),
        MediaItem("a2", "Jinoyat huquqi", "Jinoyat va ma'muriy huquqbuzarlik (namunaviy audio)", "—"),
        MediaItem("a3", "Saylov huquqi", "Saylov tamoyillari (namunaviy audio)", "—")
    )
}

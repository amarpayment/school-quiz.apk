package com.example.data.model

enum class AppLanguage(val code: String, val displayName: String) {
    BANGLA("bn", "বাংলা 🇧🇩"),
    ENGLISH("en", "English 🇬🇧")
}

enum class ClassLevel(val grade: Int, val displayNameBn: String, val displayNameEn: String) {
    CLASS_1(1, "১ম শ্রেণি (Class 1)", "Class 1"),
    CLASS_2(2, "২য় শ্রেণি (Class 2)", "Class 2"),
    CLASS_3(3, "৩য় শ্রেণি (Class 3)", "Class 3"),
    CLASS_4(4, "৪র্থ শ্রেণি (Class 4)", "Class 4"),
    CLASS_5(5, "৫ম শ্রেণি (Class 5)", "Class 5"),
    CLASS_6(6, "৬ষ্ঠ শ্রেণি (Class 6)", "Class 6"),
    CLASS_7(7, "৭ম শ্রেণি (Class 7)", "Class 7"),
    CLASS_8(8, "৮ম শ্রেণি (Class 8)", "Class 8"),
    CLASS_9(9, "৯ম শ্রেণি (Class 9)", "Class 9"),
    CLASS_10(10, "১০ম শ্রেণি (Class 10)", "Class 10");

    companion object {
        fun fromGrade(grade: Int): ClassLevel = entries.find { it.grade == grade } ?: CLASS_3
    }
}

enum class StudentGroup(val id: String, val titleBn: String, val titleEn: String, val icon: String) {
    GENERAL("general", "সাধারণ", "General", "📚"),
    SCIENCE("science", "বিজ্ঞান (Science)", "Science", "🔬"),
    COMMERCE("commerce", "ব্যবসায় শিক্ষা (Commerce)", "Commerce", "💼"),
    ARTS("arts", "মানবিক (Arts / Humanities)", "Arts / Humanities", "🎨");

    companion object {
        fun fromId(id: String): StudentGroup = entries.find { it.id.equals(id, ignoreCase = true) } ?: GENERAL
    }
}

enum class PuzzleCategory(val id: String, val titleBn: String, val titleEn: String, val icon: String) {
    MULTIPLE_CHOICE("mcq", "বহুনির্বাচনী পাজল", "Multiple Choice", "🧩"),
    MATH_PUZZLE("math", "গণিত পাজল", "Math Puzzle", "🔢"),
    WORD_PUZZLE("word", "শব্দ সাজানো ও ধাঁধা", "Word Puzzle", "🔤"),
    LOGIC_PUZZLE("logic", "যুক্তি ও প্যাটার্ন", "Logic & Pattern", "🧠"),
    IMAGE_PUZZLE("image", "ছবি ও দৃশ্য পাজল", "Visual & Emoji", "🖼️"),
    MATCHING_PUZZLE("matching", "জোড়া মিলানো", "Pair Matching", "🔗"),
    NUMBER_PUZZLE("number", "সংখ্যা ধাঁধা", "Number Sequence", "🔢"),
    MEMORY_GAME("memory", "স্মৃতি খেলা (Memory)", "Memory Game", "🧠"),
    WORD_MATCHING("word_matching", "শব্দার্থ ও অনুবাদ", "Word Meaning", "🔤"),
    DRAG_DROP("drag_drop", "সাজানো ও স্থান নির্ধারণ", "Ordering & Slots", "🎯")
}

enum class Subject(val id: String, val nameBn: String, val nameEn: String, val icon: String) {
    BANGLA("bangla", "বাংলা", "Bangla", "🇧🇩"),
    ENGLISH("english", "English", "English", "🔤"),
    MATH("math", "গণিত", "Mathematics", "📐"),
    SCIENCE("science", "বিজ্ঞান", "Science", "🔬"),
    GENERAL_KNOWLEDGE("gk", "সাধারণ জ্ঞান", "General Knowledge", "🌍"),
    ENVIRONMENT("environment", "পরিবেশ ও প্রকৃতি", "Environment", "🌱"),
    ICT("ict", "তথ্য ও যোগাযোগ প্রযুক্তি (ICT)", "ICT & Tech", "💻"),
    LOGIC_BRAIN("logic_brain", "যুক্তি ও ব্রেন টেস্ট", "Logic & Brain", "🧠"),
    HISTORY("history", "ইতিহাস ও ঐতিহ্য", "History", "📜"),
    GEOGRAPHY("geography", "ভূগোল ও মানচিত্র", "Geography", "🗺️"),
    PHYSICS("physics", "পদার্থবিজ্ঞান", "Physics", "⚡"),
    CHEMISTRY("chemistry", "রসায়ন", "Chemistry", "🧪"),
    BIOLOGY("biology", "জীববিজ্ঞান", "Biology", "🧬"),
    HIGHER_MATH("higher_math", "উচ্চতর গণিত", "Higher Math", "📊"),
    ACCOUNTING("accounting", "হিসাববিজ্ঞান", "Accounting", "🧾"),
    FINANCE("finance", "ফিন্যান্স ও ব্যাংকিং", "Finance & Banking", "🏦"),
    BUSINESS("business", "ব্যবসায় উদ্যোগ", "Business Studies", "💼"),
    ECONOMICS("economics", "অর্থনীতি", "Economics", "📈"),
    CIVICS("civics", "পৌরনীতি ও নাগরিকতা", "Civics & Citizenship", "🏛️")
}

enum class DifficultyLevel(val id: String, val nameBn: String, val nameEn: String, val baseXP: Int, val timeSeconds: Int, val colorHex: Long) {
    EASY("easy", "সহজ (Easy)", "Easy", 10, 45, 0xFF4CAF50),
    MEDIUM("medium", "মাঝারি (Medium)", "Medium", 20, 30, 0xFFFFA000),
    HARD("hard", "কঠিন (Hard)", "Hard", 35, 20, 0xFFFF5722),
    ADVANCED("advanced", "উন্নত (Advanced)", "Advanced", 50, 15, 0xFFE91E63)
}

enum class GameMode(val id: String, val titleBn: String, val titleEn: String, val icon: String, val descriptionBn: String, val descriptionEn: String) {
    PRACTICE("practice", "অনুশীলন (Practice)", "Practice Mode", "📚", "কোনো সময়ের চাপ নেই, ইচ্ছেমতো শিখো!", "No timer pressure, learn at your own pace!"),
    DAILY_CHALLENGE("daily", "আজকের চ্যালেঞ্জ", "Daily Challenge", "🎯", "আজকের ১০টি বিশেষ পাজল সমাধান করে বোনাস নাও!", "Solve 10 daily puzzles and claim bonus XP & coins!"),
    QUICK_QUIZ("quick_quiz", "কুইক কুইজ (৬০ সেকেন্ড)", "Quick Quiz (60s)", "⚡", "৬০ সেকেন্ডে যত পারো সঠিক উত্তর দাও!", "Score maximum points within 60 seconds!"),
    BRAIN_TEST("brain_test", "ব্রেন চ্যালেঞ্জ", "Brain Challenge", "🧠", "যুক্তি ও মেমোরি ক্ষমতা পরীক্ষার বিশেষ মোড", "Special mode to test your logic & memory skills"),
    SURVIVAL("survival", "সারভাইভাল মোড", "Survival Mode", "🔥", "১টি ভুল হলেই খেলা শেষ! কতো দূর যাবে?", "1 mistake = Game Over! How high can you score?"),
    EXAM("exam", "মিনি এক্সাম (২০ প্রশ্ন)", "Class Mini Exam", "📝", "শ্রেণির ২০টি প্রশ্নে পরীক্ষা দাও এবং গ্রেড দেখো!", "Take a 20-question test & get your report card!"),
    ENDLESS("endless", "আনলিমিটেড পাজল", "Endless Puzzles", "♾️", "অবিরাম পাজল খেলো ও সর্বোচ্চ স্কোর করো!", "Endless random puzzles to test your endurance!"),
    CHALLENGE("challenge", "লাইভ চ্যালেঞ্জ", "Live Challenge", "🏆", "গুগল সার্চ ও স্পেশাল লাইভ পাজল", "Google Search Grounded & Live Challenges")
}

data class AppThemeOption(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val icon: String,
    val primaryColor: Long,
    val secondaryColor: Long,
    val backgroundStart: Long,
    val backgroundEnd: Long,
    val unlockLevel: Int = 1
)

val AppThemes = listOf(
    AppThemeOption("rainbow", "রংধনু (Rainbow)", "Rainbow", "🌈", 0xFF6200EE, 0xFFFF4081, 0xFFF3E5F5, 0xFFE1F5FE, 1),
    AppThemeOption("nature", "প্রকৃতি (Nature)", "Nature", "🌳", 0xFF2E7D32, 0xFF8BC34A, 0xFFE8F5E9, 0xFFF1F8E9, 3),
    AppThemeOption("space", "মহাকাশ (Space)", "Space", "🚀", 0xFF311B92, 0xFF00E5FF, 0xFFEDE7F6, 0xFFE0F7FA, 5),
    AppThemeOption("animals", "প্রাণীজগত (Animals)", "Animals", "🐯", 0xFFE65100, 0xFFFFB300, 0xFFFFF3E0, 0xFFFFF8E1, 8),
    AppThemeOption("science", "বিজ্ঞান ল্যাব (Science)", "Science Lab", "🧪", 0xFF00838F, 0xFF00E676, 0xFFE0F7FA, 0xFFE8F5E9, 12)
)

data class AvatarOption(
    val id: String,
    val emoji: String,
    val nameBn: String,
    val nameEn: String,
    val coinCost: Int = 0,
    val unlockLevel: Int = 1
)

val AvatarList = listOf(
    AvatarOption("student_boy_1", "👦", "স্মার্ট বয়", "Smart Boy", 0, 1),
    AvatarOption("student_girl_1", "👧", "স্মার্ট গার্ল", "Smart Girl", 0, 1),
    AvatarOption("graduate", "🧑‍🎓", "তরুণ বিজ্ঞানী", "Young Scholar", 50, 2),
    AvatarOption("superhero", "🦸", "সুপার ব্রেন", "Super Brain", 100, 4),
    AvatarOption("astronaut", "👨‍🚀", "স্পেস ট্রাভেলার", "Space Cadet", 150, 7),
    AvatarOption("detective", "🕵️", "পাজল গোয়েন্দা", "Puzzle Detective", 200, 10),
    AvatarOption("wizard", "🧙", "নলেজ উইজার্ড", "Knowledge Wizard", 300, 15),
    AvatarOption("king_crown", "👑", "পাজল কিং/কুইন", "Puzzle Royal", 500, 20)
)

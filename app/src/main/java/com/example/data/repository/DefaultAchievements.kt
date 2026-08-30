package com.example.data.repository

import com.example.data.model.*

object DefaultAchievements {
    fun getAll(): List<AchievementItem> = listOf(
        AchievementItem("first_puzzle", "প্রথম পাজল", "First Puzzle", "প্রথম যেকোনো ১টি পাজল সঠিকভাবে সমাধান করো!", "Solve your very first puzzle correctly!", "🏅", 20, 20, 1),
        AchievementItem("ten_correct", "পাজল এক্সপ্লোরার", "10 Correct Puzzles", "১০টি পাজলে সঠিক উত্তর দাও!", "Answer 10 puzzles correctly!", "⭐", 50, 50, 10),
        AchievementItem("fifty_correct", "পাজল মাস্টার", "50 Correct Puzzles", "৫০টি পাজলে সঠিক উত্তর দাও!", "Answer 50 puzzles correctly!", "🏆", 150, 100, 50),
        AchievementItem("math_champ", "গণিত জাদুকর", "Math Champion", "গণিতের ১০টি পাজল সমাধান করো!", "Solve 10 Mathematics puzzles!", "🔢", 80, 60, 10),
        AchievementItem("science_star", "বিজ্ঞানী মন", "Science Star", "বিজ্ঞানের ১০টি পাজল সঠিক করো!", "Solve 10 Science puzzles!", "🔬", 80, 60, 10),
        AchievementItem("logic_hero", "লজিক জিনিয়াস", "Logic Hero", "যুক্তি ও ব্রেন টেস্টের ১০টি পাজল সমাধান করো!", "Solve 10 Logic & Brain puzzles!", "🧠", 100, 70, 10),
        AchievementItem("streak_3", "৩ দিনের স্ট্রিক", "3 Days Streak", "টানা ৩ দিন ছোট্ট পাজল অ্যাপ ব্যবহার করো!", "Maintain a 3-day daily streak!", "🔥", 60, 40, 3),
        AchievementItem("streak_7", "সপ্তাহের চ্যাম্পিয়ন", "7 Days Streak", "টানা ৭ দিন খেলা ও শেখা চালিয়ে যাও!", "Maintain a 7-day daily streak!", "👑", 200, 150, 7),
        AchievementItem("exam_ace", "পরীক্ষায় সেরা", "Exam Ace", "মিনি এক্সামে ৮০% এর বেশি নম্বর পাও!", "Score over 80% in the Class Mini Exam!", "📝", 150, 120, 1)
    )
}

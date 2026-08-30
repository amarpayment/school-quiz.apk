package com.example.data.repository

import com.example.data.model.*

object TextbookRepository {

    fun getTextbooksForClass(grade: Int): List<Textbook> {
        return allTextbooks.filter { it.classGrade == grade }
    }

    fun getTextbook(grade: Int, subject: Subject): Textbook? {
        return allTextbooks.find { it.classGrade == grade && it.subject == subject }
            ?: allTextbooks.find { it.classGrade == grade }
    }

    val allTextbooks = listOf(
        // ================= CLASS 1 =================
        Textbook(
            classGrade = 1,
            subject = Subject.BANGLA,
            titleBn = "আমার বাংলা বই (১ম শ্রেণি)",
            titleEn = "Amar Bangla Boi (Class 1)",
            authorOrBoardBn = "জাতীয় শিক্ষাক্রম ও পাঠ্যপুস্তক বোর্ড (NCTB)",
            authorOrBoardEn = "National Curriculum and Textbook Board",
            totalPages = 120,
            chapters = listOf(
                TextbookChapter(1, "অধ্যায় ১: স্বরবর্ণ (অ-ঔ)", "Chapter 1: Vowels", 1, 25, "স্বরবর্ণ পরিচিতি ও শব্দ গঠন।", "Introduction to vowels and word building.", listOf("পৃষ্ঠা ১-১০: অ, আ, ই, ঈ দিয়ে শব্দ গঠন।", "পৃষ্ঠা ১১-২৫: উ থেকে ঔ পর্যন্ত বর্ণচর্চা।"), listOf("Page 1-10: Vowels A to Ii.", "Page 11-25: Vowels U to Ou.")),
                TextbookChapter(2, "অধ্যায় ২: ব্যঞ্জনবর্ণ (ক-ম)", "Chapter 2: Consonants Ka to Ma", 26, 60, "ক থেকে ম পর্যন্ত ব্যঞ্জনবর্ণ ও শব্দ।", "Consonants practice.", listOf("পৃষ্ঠা ২৬-৪৫: ক থেকে ঙ পর্যন্ত।", "পৃষ্ঠা ৪৬-৬০: চ থেকে ম পর্যন্ত বর্ণমালা।"), listOf("Page 26-45: Consonants Ka to Nga.", "Page 46-60: Consonants Cha to Ma.")),
                TextbookChapter(3, "অধ্যায় ৩: মজার ছড়া ও কবিতা", "Chapter 3: Fun Rhymes", 61, 100, "ভোর হলো এবং অন্যান্য শিশুতোষ ছড়া।", "Children rhymes and poems.", listOf("পৃষ্ঠা ৬১-৮০: ভোর হলো দৌড় হলো কবিতা।", "পৃষ্ঠা ৮১-১০০: ছবি দেখে গল্প ও নৈতিক শিক্ষা।"), listOf("Page 61-80: Morning poem.", "Page 81-100: Storytelling."))
            )
        ),
        Textbook(
            classGrade = 1,
            subject = Subject.MATH,
            titleBn = "গণিত (১ম শ্রেণি)",
            titleEn = "Mathematics (Class 1)",
            authorOrBoardBn = "NCTB", authorOrBoardEn = "NCTB", totalPages = 100,
            chapters = listOf(
                TextbookChapter(1, "অধ্যায় ১: সংখ্যা (১ থেকে ১০)", "Chapter 1: Numbers 1 to 10", 1, 40, "বস্তু গুনে সংখ্যা গণনা ও লেখা।", "Counting objects.", listOf("পৃষ্ঠা ১-২০: ১ থেকে ৫ গণনা।", "পৃষ্ঠা ২১-৪০: ৬ থেকে ১০ পর্যন্ত সংখ্যা।"), listOf("Page 1-20: Count 1-5.", "Page 21-40: Count 6-10.")),
                TextbookChapter(2, "অধ্যায় ২: যোগ ও বিয়োগ", "Chapter 2: Addition & Subtraction", 41, 90, "প্রাথমিক যোগ ও বিয়োগের ধারণা।", "Basic addition & subtraction.", listOf("পৃষ্ঠা ৪১-৬৫: ছবি দিয়ে যোগ করা।", "পৃষ্ঠা ৬৬-৯০: বিয়োগ বা বাদ দেওয়ার হিসাব।"), listOf("Page 41-65: Addition.", "Page 66-90: Subtraction."))
            )
        ),
        Textbook(
            classGrade = 1,
            subject = Subject.ENGLISH,
            titleBn = "English For Today (Class 1)",
            titleEn = "English For Today (Class 1)",
            authorOrBoardBn = "NCTB", authorOrBoardEn = "NCTB", totalPages = 90,
            chapters = listOf(
                TextbookChapter(1, "Chapter 1: Greetings & Alphabet", "Chapter 1: Greetings", 1, 40, "Hello, names and A-Z alphabet.", "Greetings and alphabet.", listOf("Page 1-20: Hello! What is your name?", "Page 21-40: Alphabet tracing A to M."), listOf("Page 1-20: Greetings.", "Page 21-40: Alphabet."))
            )
        ),

        // ================= CLASS 2 =================
        Textbook(
            classGrade = 2,
            subject = Subject.BANGLA,
            titleBn = "আমার বাংলা বই (২য় শ্রেণি)",
            titleEn = "Amar Bangla Boi (Class 2)",
            authorOrBoardBn = "NCTB", authorOrBoardEn = "NCTB", totalPages = 130,
            chapters = listOf(
                TextbookChapter(1, "অধ্যায় ১: আমাদের দেশ", "Chapter 1: Our Country", 1, 30, "বাংলাদেশের প্রকৃতি ও রূপ নিয়ে গল্প।", "Story about Bangladesh nature.", listOf("পৃষ্ঠা ১-১৫: নদীমাতৃক বাংলাদেশ।", "পৃষ্ঠা ১৬-৩০: ছয় ঋতুর বৈচিত্র্য।"), listOf("Page 1-15: Riverine Bangladesh.", "Page 16-30: Six seasons."))
            )
        ),
        Textbook(
            classGrade = 2,
            subject = Subject.MATH,
            titleBn = "গণিত (২য় শ্রেণি)",
            titleEn = "Mathematics (Class 2)",
            authorOrBoardBn = "NCTB", authorOrBoardEn = "NCTB", totalPages = 120,
            chapters = listOf(
                TextbookChapter(1, "অধ্যায় ১: সংখ্যা (১ থেকে ১০০)", "Chapter 1: Numbers 1 to 100", 1, 50, "১ থেকে ১০০ পর্যন্ত সংখ্যা গণনা ও স্থানীয় মান।", "Numbers up to 100 and place value.", listOf("পৃষ্ঠা ১-২৫: ৫০ পর্যন্ত সংখ্যা।", "পৃষ্ঠা ২৬-৫০: ১০০ পর্যন্ত গণনা ও স্থানীয় মান।"), listOf("Page 1-25: Up to 50.", "Page 26-50: Up to 100."))
            )
        ),

        // ================= CLASS 3 =================
        Textbook(
            classGrade = 3,
            subject = Subject.SCIENCE,
            titleBn = "প্রাথমিক বিজ্ঞান (৩য় শ্রেণি)",
            titleEn = "Elementary Science (Class 3)",
            authorOrBoardBn = "NCTB", authorOrBoardEn = "NCTB", totalPages = 130,
            chapters = listOf(
                TextbookChapter(1, "অধ্যায় ১: উদ্ভিদ ও প্রাণী", "Chapter 1: Plants and Animals", 1, 35, "পরিবেশের উদ্ভিদ ও প্রাণীর জীবনচক্র।", "Plant and animal life cycle.", listOf("পৃষ্ঠা ১-২০: জীব ও জড়ের পার্থক্য।", "পৃষ্ঠা ২১-৩৫: উদ্ভিদের প্রয়োজনীয়তা।"), listOf("Page 1-20: Living vs non-living.", "Page 21-35: Plants importance."))
            )
        ),
        Textbook(
            classGrade = 3,
            subject = Subject.MATH,
            titleBn = "গণিত (৩য় শ্রেণি)",
            titleEn = "Mathematics (Class 3)",
            authorOrBoardBn = "NCTB", authorOrBoardEn = "NCTB", totalPages = 140,
            chapters = listOf(
                TextbookChapter(1, "অধ্যায় ১: গুণ ও ভাগ", "Chapter 1: Multiplication & Division", 1, 50, "নামতা ও গুণের নিয়ম।", "Multiplication tables and rules.", listOf("পৃষ্ঠা ১-২৫: ১ থেকে ১০ এর নামতা।", "পৃষ্ঠা ২৬-৫০: গুণের সাহায্যে সমস্যা সমাধান।"), listOf("Page 1-25: Tables.", "Page 26-50: Multiplication."))
            )
        ),

        // ================= CLASS 4 =================
        Textbook(
            classGrade = 4,
            subject = Subject.SCIENCE,
            titleBn = "প্রাথমিক বিজ্ঞান (৪র্থ শ্রেণি)",
            titleEn = "Elementary Science (Class 4)",
            authorOrBoardBn = "NCTB", authorOrBoardEn = "NCTB", totalPages = 140,
            chapters = listOf(
                TextbookChapter(1, "অধ্যায় ১: পরিবেশের জীব", "Chapter 1: Organisms in Environment", 1, 40, "জীব বেঁচে থাকার জন্য কীভাবে পরিবেশের ওপর নির্ভর করে।", "How organisms depend on environment.", listOf("পৃষ্ঠা ১-২০: খাদ্যের জন্য প্রাণীর নির্ভরতা।", "পৃষ্ঠা ২১-৪০: আবাসস্থল ও উদ্ভিদ।"), listOf("Page 1-20: Dependence for food.", "Page 21-40: Habitats."))
            )
        ),
        Textbook(
            classGrade = 4,
            subject = Subject.BANGLA,
            titleBn = "আমার বাংলা বই (৪র্থ শ্রেণি)",
            titleEn = "Amar Bangla Boi (Class 4)",
            authorOrBoardBn = "NCTB", authorOrBoardEn = "NCTB", totalPages = 150,
            chapters = listOf(
                TextbookChapter(1, "অধ্যায় ১: বাংলাদেশের প্রকৃতি", "Chapter 1: Nature of Bangladesh", 1, 35, "আমাদের দেশের রূপ ও সৌন্দর্য।", "Beauty of our country.", listOf("পৃষ্ঠা ১-২০: কবি ও কবিতার লাইন।", "পৃষ্ঠা ২১-৩৫: শব্দার্থ ও প্রশ্নোত্তর।"), listOf("Page 1-20: Poems.", "Page 21-35: Q&A."))
            )
        ),

        // ================= CLASS 5 =================
        Textbook(
            classGrade = 5,
            subject = Subject.SCIENCE,
            titleBn = "প্রাথমিক বিজ্ঞান (৫ম শ্রেণি)",
            titleEn = "Elementary Science (Class 5)",
            authorOrBoardBn = "NCTB", authorOrBoardEn = "NCTB", totalPages = 150,
            chapters = listOf(
                TextbookChapter(1, "অধ্যায় ১: পরিবেশ", "Chapter 1: Environment", 1, 20, "জীব ও জড়ের পারস্পরিক সম্পর্ক এবং খাদ্য শৃঙ্খল।", "Interdependence and food chain.", listOf("পৃষ্ঠা ১-১০: জীব ও জড় পরিবেশ।", "পৃষ্ঠা ১১-২০: খাদ্য শৃঙ্খল ও খাদ্য জাল।"), listOf("Page 1-10: Environment.", "Page 11-20: Food Chain.")),
                TextbookChapter(2, "অধ্যায় ২: পরিবেশ দূষণ", "Chapter 2: Pollution", 21, 45, "বায়ু, পানি ও মাটি দূষণের কারণ ও প্রতিকার।", "Causes and prevention of pollution.", listOf("পৃষ্ঠা ২১-৩৫: দূষণের প্রকারভেদ।", "পৃষ্ঠা ৩৬-৪৫: দূষণ রোধে করণীয়।"), listOf("Page 21-35: Types.", "Page 36-45: Prevention."))
            )
        ),
        Textbook(
            classGrade = 5,
            subject = Subject.MATH,
            titleBn = "গণিত (৫ম শ্রেণি)",
            titleEn = "Mathematics (Class 5)",
            authorOrBoardBn = "NCTB", authorOrBoardEn = "NCTB", totalPages = 160,
            chapters = listOf(
                TextbookChapter(1, "অধ্যায় ১: গুণ ও ভাগ (বড় সংখ্যা)", "Chapter 1: Large Number Math", 1, 35, "বড় সংখ্যার গুণ, ভাগ ও বন্ধনীর ব্যবহার।", "Large number operations & brackets.", listOf("পৃষ্ঠা ১-২০: বড় সংখ্যার গুণ।", "পৃষ্ঠা ২১-৩৫: গাণিতিক প্রতীক ও নিয়ম।"), listOf("Page 1-20: Multiplication.", "Page 21-35: Brackets."))
            )
        ),

        // ================= CLASS 6 =================
        Textbook(
            classGrade = 6,
            subject = Subject.SCIENCE,
            titleBn = "বিজ্ঞান (৬ষ্ঠ শ্রেণি)",
            titleEn = "Science (Class 6)",
            authorOrBoardBn = "NCTB", authorOrBoardEn = "NCTB", totalPages = 170,
            chapters = listOf(
                TextbookChapter(1, "অধ্যায় ১: বৈজ্ঞানিক প্রক্রিয়া ও পরিমাপ", "Chapter 1: Scientific Process", 1, 30, "বিজ্ঞানের পদ্ধতি এবং দৈর্ঘ্য, ভর, সময়ের পরিমাপ।", "Scientific method and measurement.", listOf("পৃষ্ঠা ১-১৫: বৈজ্ঞানিক অনুসন্ধান।", "পৃষ্ঠা ১৬-৩০: এসআই একক ও পরিমাপ।"), listOf("Page 1-15: Scientific inquiry.", "Page 16-30: SI units."))
            )
        ),
        Textbook(
            classGrade = 6,
            subject = Subject.BANGLA,
            titleBn = "বাংলা সপ্তবর্ণা (৬ষ্ঠ শ্রেণি)",
            titleEn = "Bangla Saptabarna (Class 6)",
            authorOrBoardBn = "NCTB", authorOrBoardEn = "NCTB", totalPages = 160,
            chapters = listOf(
                TextbookChapter(1, "অধ্যায় ১: জন্মভূমি (কবিতা)", "Chapter 1: Janmabhumi", 1, 25, "রবীন্দ্রনাথ ঠাকুরের বিখ্যাত দেশপ্রেমমূলক কবিতা।", "Rabindranath Tagore patriotic poem.", listOf("পৃষ্ঠা ১-১০: কবিতার আবৃত্তি ও মূলভাব।", "পৃষ্ঠা ১১-২৫: শব্দার্থ ও সৃজনশীল প্রশ্ন।"), listOf("Page 1-10: Poem recitation.", "Page 11-25: Q&A."))
            )
        ),

        // ================= CLASS 7 =================
        Textbook(
            classGrade = 7,
            subject = Subject.SCIENCE,
            titleBn = "বিজ্ঞান (৭ম শ্রেণি)",
            titleEn = "Science (Class 7)",
            authorOrBoardBn = "NCTB", authorOrBoardEn = "NCTB", totalPages = 180,
            chapters = listOf(
                TextbookChapter(1, "অধ্যায় ১: নিম্নশ্রেণির জীব", "Chapter 1: Lower Order Organisms", 1, 30, "ব্যাকটেরিয়া, ভাইরাস, অ্যামিবা ও ছত্রাক।", "Bacteria, virus, amoeba and fungi.", listOf("পৃষ্ঠা ১-১৫: ভাইরাস ও ব্যাকটেরিয়ার বৈশিষ্ট্য।", "পৃষ্ঠা ১৬-৩০: উপকারী ও অপকারী জীবাণু।"), listOf("Page 1-15: Virus & bacteria.", "Page 16-30: Germs."))
            )
        ),
        Textbook(
            classGrade = 7,
            subject = Subject.MATH,
            titleBn = "গণিত (৭ম শ্রেণি)",
            titleEn = "Mathematics (Class 7)",
            authorOrBoardBn = "NCTB", authorOrBoardEn = "NCTB", totalPages = 190,
            chapters = listOf(
                TextbookChapter(1, "অধ্যায় ১: মূলদ ও অমূলদ সংখ্যা", "Chapter 1: Rational & Irrational Numbers", 1, 40, "বর্গমূল ও ঘনমূল নির্ণয়ের পদ্ধতি।", "Square roots and cube roots.", listOf("পৃষ্ঠা ১-২০: বর্গমূল নির্ণয়।", "পৃষ্ঠা ২১-৪০: বাস্তব সমস্যার সমাধান।"), listOf("Page 1-20: Square roots.", "Page 21-40: Word problems."))
            )
        ),

        // ================= CLASS 8 =================
        Textbook(
            classGrade = 8,
            subject = Subject.SCIENCE,
            titleBn = "বিজ্ঞান (৮ম শ্রেণি)",
            titleEn = "Science (Class 8)",
            authorOrBoardBn = "NCTB", authorOrBoardEn = "NCTB", totalPages = 180,
            chapters = listOf(
                TextbookChapter(1, "অধ্যায় ১: প্রাণীর জগৎ", "Chapter 1: Animal Kingdom", 1, 35, "মেরুদণ্ডী ও অমেরুদণ্ডী প্রাণীর শ্রেণীবিন্যাস।", "Vertebrates and invertebrates classification.", listOf("পৃষ্ঠা ১-১৮: মেরুদণ্ডী প্রাণীর বৈশিষ্ট্য।", "পৃষ্ঠা ১৯-৩৫: অমেরুদণ্ডী প্রাণী।"), listOf("Page 1-18: Vertebrates.", "Page 19-35: Invertebrates."))
            )
        ),
        Textbook(
            classGrade = 8,
            subject = Subject.ICT,
            titleBn = "তথ্য ও যোগাযোগ প্রযুক্তি (৮ম শ্রেণি)",
            titleEn = "ICT (Class 8)",
            authorOrBoardBn = "NCTB", authorOrBoardEn = "NCTB", totalPages = 110,
            chapters = listOf(
                TextbookChapter(1, "অধ্যায় ১: তথ্য ও যোগাযোগ প্রযুক্তির গুরুত্ব", "Chapter 1: Importance of ICT", 1, 25, "ব্যক্তিগত ও সামাজিক জীবনে আইসিটির ব্যবহার।", "ICT in personal and social life.", listOf("পৃষ্ঠা ১-১২: কর্মসংস্থান ও শিক্ষা।", "পৃষ্ঠা ১৩-২৫: গ্লোবাল ভিলেজ।"), listOf("Page 1-12: Employment.", "Page 13-25: Global Village."))
            )
        ),

        // ================= CLASS 9 =================
        Textbook(
            classGrade = 9,
            subject = Subject.PHYSICS,
            titleBn = "পদার্থবিজ্ঞান (৯ম শ্রেণি)",
            titleEn = "Physics (Class 9)",
            authorOrBoardBn = "NCTB", authorOrBoardEn = "NCTB", totalPages = 200,
            chapters = listOf(
                TextbookChapter(1, "অধ্যায় ১: ভৌত রাশি ও পরিমাপ", "Chapter 1: Physical Quantities", 1, 30, "এসআই একক, ভার্নিয়ার ক্যালিপার্স ও স্ক্রু গেজ।", "SI units, Vernier and Screw gauge.", listOf("পৃষ্ঠা ১-১৫: মৌলিক ও লব্ধ রাশি।", "পৃষ্ঠা ১৬-৩০: ত্রুটি পরিমাপ।"), listOf("Page 1-15: Quantities.", "Page 16-30: Errors."))
            )
        ),
        Textbook(
            classGrade = 9,
            subject = Subject.CHEMISTRY,
            titleBn = "রসায়ন (৯ম শ্রেণি)",
            titleEn = "Chemistry (Class 9)",
            authorOrBoardBn = "NCTB", authorOrBoardEn = "NCTB", totalPages = 190,
            chapters = listOf(
                TextbookChapter(1, "অধ্যায় ১: রসায়নের ধারণা", "Chapter 1: Concepts of Chemistry", 1, 30, "ল্যাব নিরাপত্তা, প্রতীক ও সংকেত।", "Lab safety and chemical symbols.", listOf("পৃষ্ঠা ১-১৫: ল্যাবরেটরি নিরাপদ ব্যবহার।", "পৃষ্ঠা ১৬-৩০: প্রতীক ও যোজনী।"), listOf("Page 1-15: Lab safety.", "Page 16-30: Symbols."))
            )
        ),

        // ================= CLASS 10 =================
        Textbook(
            classGrade = 10,
            subject = Subject.PHYSICS,
            titleBn = "পদার্থবিজ্ঞান (১০ম শ্রেণি)",
            titleEn = "Physics (Class 10)",
            authorOrBoardBn = "NCTB", authorOrBoardEn = "NCTB", totalPages = 350,
            chapters = listOf(
                TextbookChapter(1, "অধ্যায় ২: গতি (Motion)", "Chapter 2: Motion", 1, 45, "সরণ, বেগ, ত্বরণ এবং গতির সমীকরণ।", "Displacement, velocity, acceleration.", listOf("পৃষ্ঠা ১-২৫: বেগ ও ত্বরণের সমীকরণ।", "পৃষ্ঠা ২৬-৪৫: গ্রাফ ও গাণিতিক সমস্যা।"), listOf("Page 1-25: Equations.", "Page 26-45: Graphs."))
            )
        ),
        Textbook(
            classGrade = 10,
            subject = Subject.MATH,
            titleBn = "সাধারণ গণিত (১০ম শ্রেণি)",
            titleEn = "General Math (Class 10)",
            authorOrBoardBn = "NCTB", authorOrBoardEn = "NCTB", totalPages = 400,
            chapters = listOf(
                TextbookChapter(1, "অধ্যায় ২: সেট ও ফাংশন", "Chapter 2: Sets and Functions", 1, 50, "সেট গঠন, ইন্টারসেকশন, ভেনচিত্র ও ফাংশন।", "Sets, Venn diagrams, functions.", listOf("পৃষ্ঠা ১-২৫: সেট ও এর অপারেশন।", "পৃষ্ঠা ২৬-৫০: ফাংশন ও ডোমেন।"), listOf("Page 1-25: Sets.", "Page 26-50: Functions."))
            )
        )
    )
}

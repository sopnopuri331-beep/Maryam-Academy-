package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AquaCyan
import com.example.ui.theme.BlossomPink
import com.example.ui.theme.BrightGreen
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SkyRoyalBlue
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.VibrantRed

data class QuranCourse(
  val id: String,
  val title: String,
  val titleBn: String,
  val category: String,
  val level: String,
  val duration: String,
  val schedule: String,
  val monthlyFee: String,
  val teacherName: String,
  val seatsLabel: String,
  val shortDescription: String,
  val syllabusTopics: List<String>,
  val gradientStart: Color,
  val gradientEnd: Color,
  val badgeColor: Color,
)

data class AcademyNotice(
  val id: String,
  val title: String,
  val message: String,
  val timeAgo: String,
  val category: String,
  val accentColor: Color,
  val isUnread: Boolean = true,
)

data class ResultSummaryItem(
  val id: String,
  val subject: String,
  val teacher: String,
  val scorePercent: Int,
  val grade: String,
  val remarks: String,
  val accentColor: Color,
)

data class ChatThreadPreview(
  val id: String,
  val senderName: String,
  val senderRole: String,
  val lastMessage: String,
  val timeLabel: String,
  val unreadCount: Int,
  val accentColor: Color,
)

object AcademyUiCatalog {
  val courses: List<QuranCourse> =
    listOf(
      QuranCourse(
        id = "noorani_qaida",
        title = "Noorani Qaida & Makhraj",
        titleBn = "নূরানী কায়দা ও মাখরাজ",
        category = "Qaida",
        level = "Beginner",
        duration = "4 Months",
        schedule = "Sat - Wed • 4:00 PM",
        monthlyFee = "৳ 800 / mo",
        teacherName = "Ustadha Maryam Siddiqua",
        seatsLabel = "Batch 14 Open",
        shortDescription =
          "Foundational Arabic alphabet, accurate Makhraj articulation, and Harakat mastery for young learners and beginners.",
        syllabusTopics =
          listOf(
            "Arabic letters & articulation points (Makhraj)",
            "Harakat, Tanween, Sukoon & Madd recognition",
            "Joining letters into complete Quranic words",
            "Short Surah fluency with guided oral drills",
          ),
        gradientStart = BrightGreen,
        gradientEnd = AquaCyan,
        badgeColor = SunnyYellow,
      ),
      QuranCourse(
        id = "nazera_quran",
        title = "Nazera Quran Fluency",
        titleBn = "নাযেরা কুরআন শিক্ষা",
        category = "Nazera",
        level = "Intermediate",
        duration = "12 Months",
        schedule = "Daily • 5:30 PM",
        monthlyFee = "৳ 1,000 / mo",
        teacherName = "Qari Abdullah Al-Mamun",
        seatsLabel = "Live 1-on-1 & Group",
        shortDescription =
          "Complete 30-Juz recitation fluency from the Mushaf with daily correction, smooth rhythm, and Waqf rules.",
        syllabusTopics =
          listOf(
            "Amma Para to Juz 15 guided Mushaf recitation",
            "Rules of stopping (Waqf) & breath control",
            "Eliminating common pronunciation mistakes",
            "Weekly oral fluency checkups",
          ),
        gradientStart = SkyRoyalBlue,
        gradientEnd = RoyalPurple,
        badgeColor = AquaCyan,
      ),
      QuranCourse(
        id = "hifzul_quran",
        title = "Hifzul Quran Track",
        titleBn = "হিফজুল কুরআন বিভাগ",
        category = "Hifz",
        level = "Dedicated",
        duration = "24–36 Months",
        schedule = "Morning & Evening",
        monthlyFee = "৳ 1,500 / mo",
        teacherName = "Hafiz Maulana Zubayer",
        seatsLabel = "Morning Batch",
        shortDescription =
          "Structured Sabaq, Sabqi, and Manzil memorization plan with daily Muraja'ah logs and guardian progress updates.",
        syllabusTopics =
          listOf(
            "Daily Sabaq memorization with Tajweed precision",
            "Sabqi (last 7 days) & Manzil revision cycles",
            "Mutashabihat (similar verses) mastery sheets",
            "Monthly Juz assessment & certification",
          ),
        gradientStart = BlossomPink,
        gradientEnd = ElectricViolet,
        badgeColor = SunsetOrange,
      ),
      QuranCourse(
        id = "tajweed_tarteel",
        title = "Advanced Tajweed & Tarteel",
        titleBn = "তাজবীদ ও তারতীল কোর্স",
        category = "Tajweed",
        level = "All Ages",
        duration = "6 Months",
        schedule = "Fri & Sat • 8:00 PM",
        monthlyFee = "৳ 1,200 / mo",
        teacherName = "Qariyah Fatema Tuz Zohra",
        seatsLabel = "Weekend Friendly",
        shortDescription =
          "Deep dive into Noon & Meem Sakinah, Idgham, Ikhfa, Tafkheem, Tarqeeq, and melodious Tarteel recitation.",
        syllabusTopics =
          listOf(
            "Sifaat-ul-Huroof (characteristics of letters)",
            "Ahkam of Noon Sakinah, Meem Sakinah & Raa",
            "Madd varieties & rhythmic Tarteel practice",
            "Practical Surah Yaseen & Surah Rahman workshop",
          ),
        gradientStart = SunsetOrange,
        gradientEnd = VibrantRed,
        badgeColor = SunnyYellow,
      ),
      QuranCourse(
        id = "tafheem_duas",
        title = "Daily Duas, Salah & Adab",
        titleBn = "মাসআলা, দুআ ও আদব",
        category = "Tafsir",
        level = "Kids & Teens",
        duration = "6 Months",
        schedule = "Thu & Fri • 3:30 PM",
        monthlyFee = "৳ 700 / mo",
        teacherName = "Ustadha Ayesha Rahman",
        seatsLabel = "Kids Favorite",
        shortDescription =
          "Essential Masnoon Duas, practical Wudu & Salah demonstration, Prophetic manners, and short Tafsir stories.",
        syllabusTopics =
          listOf(
            "40 Masnoon Duas with Bengali & English meaning",
            "Step-by-step Wudu & 5 daily Salah etiquette",
            "Stories of the Prophets & Islamic character",
            "Short Surah Tafsir & reflection journal",
          ),
        gradientStart = AquaCyan,
        gradientEnd = SkyRoyalBlue,
        badgeColor = BrightGreen,
      ),
    )

  val notices: List<AcademyNotice> =
    listOf(
      AcademyNotice(
        id = "n1",
        title = "Ramadan & Special Tajweed Workshop",
        message =
          "Join our interactive Friday Tajweed & Surah Kahf recitation circle at 8:00 PM BST.",
        timeAgo = "20m ago",
        category = "Classes",
        accentColor = BrightGreen,
        isUnread = true,
      ),
      AcademyNotice(
        id = "n2",
        title = "Monthly Juz Assessment Schedule",
        message =
          "Oral evaluations for Noorani Qaida & Hifz Track will begin next Saturday morning.",
        timeAgo = "2h ago",
        category = "Exams",
        accentColor = SunsetOrange,
        isUnread = true,
      ),
      AcademyNotice(
        id = "n3",
        title = "Admission Open — New Morning Batch",
        message =
          "Applications are now open for girls and boys ages 5–16 in our morning Nazera batch.",
        timeAgo = "Yesterday",
        category = "Admissions",
        accentColor = BlossomPink,
        isUnread = false,
      ),
      AcademyNotice(
        id = "n4",
        title = "Holiday & Eid Preparation Notice",
        message =
          "Please review the updated academic calendar and Sabaq revision targets for this week.",
        timeAgo = "3d ago",
        category = "Notices",
        accentColor = RoyalPurple,
        isUnread = false,
      ),
    )

  val results: List<ResultSummaryItem> =
    listOf(
      ResultSummaryItem(
        id = "r1",
        subject = "Tajweed & Makhraj",
        teacher = "Qari Abdullah Al-Mamun",
        scorePercent = 94,
        grade = "Mumtaz (A+)",
        remarks = "Clear articulation on Throat letters & Madd.",
        accentColor = BrightGreen,
      ),
      ResultSummaryItem(
        id = "r2",
        subject = "Hifz Sabaq & Manzil",
        teacher = "Hafiz Maulana Zubayer",
        scorePercent = 91,
        grade = "Jayyid Jiddan",
        remarks = "Strong retention across Juz 30 & Surah Mulk.",
        accentColor = SkyRoyalBlue,
      ),
      ResultSummaryItem(
        id = "r3",
        subject = "Nazera Fluency",
        teacher = "Ustadha Maryam Siddiqua",
        scorePercent = 88,
        grade = "Jayyid (A)",
        remarks = "Great pace; practice Waqf symbols on long Ayahs.",
        accentColor = BlossomPink,
      ),
      ResultSummaryItem(
        id = "r4",
        subject = "Masnoon Duas & Adab",
        teacher = "Ustadha Ayesha Rahman",
        scorePercent = 96,
        grade = "Mumtaz (A+)",
        remarks = "Memorized all 18 unit Duas with meanings.",
        accentColor = SunsetOrange,
      ),
    )

  val chats: List<ChatThreadPreview> =
    listOf(
      ChatThreadPreview(
        id = "c1",
        senderName = "Ustadha Maryam Siddiqua",
        senderRole = "Lead Instructor",
        lastMessage = "Assalamu Alaikum! Today's Sabaq is Surah Al-Mulk Ayah 1–10.",
        timeLabel = "10:15 AM",
        unreadCount = 2,
        accentColor = BrightGreen,
      ),
      ChatThreadPreview(
        id = "c2",
        senderName = "Hifz Morning Circle",
        senderRole = "Class Group • 18 Students",
        lastMessage = "Manzil revision checklist posted for Thursday.",
        timeLabel = "Yesterday",
        unreadCount = 1,
        accentColor = SkyRoyalBlue,
      ),
      ChatThreadPreview(
        id = "c3",
        senderName = "Academy Help Desk",
        senderRole = "Administration",
        lastMessage = "Batch timings & class routine updated for this month.",
        timeLabel = "Mon",
        unreadCount = 0,
        accentColor = BlossomPink,
      ),
      ChatThreadPreview(
        id = "c4",
        senderName = "Qari Abdullah Al-Mamun",
        senderRole = "Tajweed Mentor",
        lastMessage = "MashaAllah, your Ghunnah recording improved a lot!",
        timeLabel = "Sun",
        unreadCount = 0,
        accentColor = SunsetOrange,
      ),
    )
}

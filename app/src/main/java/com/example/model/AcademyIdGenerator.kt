package com.example.model

import java.security.SecureRandom
import java.util.concurrent.atomic.AtomicInteger

/**
 * Generates unique, collision-resistant Academy identifiers for applications,
 * student registrations, and student IDs without exposing predictable sequential secrets.
 */
object AcademyIdGenerator {
  private const val ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
  private val random = SecureRandom()
  private val counter = AtomicInteger(100)

  private fun nextSuffix(): String {
    val seq = counter.getAndIncrement() % 900 + 100
    val randChars =
      (1..4)
        .map { ALPHABET[random.nextInt(ALPHABET.length)] }
        .joinToString("")
    return "$seq$randChars"
  }

  fun generateApplicationNumber(academicYear: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR): String {
    val safeYear =
      if (AcademicYearCatalog.isSupportedYear(academicYear)) academicYear
      else AcademicYearCatalog.MIN_ACADEMIC_YEAR
    return "MAA-APP-$safeYear-${nextSuffix()}"
  }

  fun generateRegistrationNumber(academicYear: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR): String {
    val safeYear =
      if (AcademicYearCatalog.isSupportedYear(academicYear)) academicYear
      else AcademicYearCatalog.MIN_ACADEMIC_YEAR
    return "MAA-REG-$safeYear-${nextSuffix()}"
  }

  fun generateStudentId(academicYear: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR): String {
    val safeYear =
      if (AcademicYearCatalog.isSupportedYear(academicYear)) academicYear
      else AcademicYearCatalog.MIN_ACADEMIC_YEAR
    return "MAA-STU-$safeYear-${nextSuffix()}"
  }

  fun generateTeacherCode(academicYear: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR): String {
    val safeYear =
      if (AcademicYearCatalog.isSupportedYear(academicYear)) academicYear
      else AcademicYearCatalog.MIN_ACADEMIC_YEAR
    return "MAA-UST-$safeYear-${nextSuffix()}"
  }

  fun generateBatchCode(academicYear: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR): String {
    val safeYear =
      if (AcademicYearCatalog.isSupportedYear(academicYear)) academicYear
      else AcademicYearCatalog.MIN_ACADEMIC_YEAR
    return "MAA-BAT-$safeYear-${nextSuffix()}"
  }

  fun generateCertificateNumber(academicYear: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR): String {
    val safeYear =
      if (AcademicYearCatalog.isSupportedYear(academicYear)) academicYear
      else AcademicYearCatalog.MIN_ACADEMIC_YEAR
    return "MAA-CERT-$safeYear-${nextSuffix()}"
  }

  fun generateVerificationCode(): String = "MAA-VER-${nextSuffix()}"
}

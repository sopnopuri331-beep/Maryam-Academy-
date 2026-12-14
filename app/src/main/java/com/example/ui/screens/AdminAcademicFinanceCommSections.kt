package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ConversationThread
import com.example.model.CourseTrackType
import com.example.model.FeeVerificationStatus
import com.example.model.HomeworkSubmissionStatus
import com.example.model.MobileBankingSubmission
import com.example.model.NewsFeedPost
import com.example.model.StudentProfile
import com.example.ui.components.ColorfulGradientButton
import com.example.ui.components.FloralBorderCard
import com.example.ui.components.PortalSectionStateBox
import com.example.ui.theme.AquaCyan
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BlossomPink
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.BrightGreen
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SkyRoyalBlue
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.VibrantRed
import com.example.ui.viewmodel.AdminPortalUiState
import kotlin.math.roundToInt

@Composable
fun AdminAcademicsReviewSection(uiState: AdminPortalUiState) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    FloralBorderCard(
      modifier = Modifier.fillMaxWidth(),
      borderColors = listOf(AquaCyan, BrightGreen),
    ) {
      Text(
        text = "Attendance & Academic Review (${uiState.selectedAcademicYear})",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = InkPrimary,
      )
      Text(
        text = "উপস্থিতি হার: ${uiState.attendancePresentPercentage.roundToInt()}% • মোট রেকর্ড: ${uiState.attendanceLog.size}",
        fontFamily = BengaliFontFamily,
        fontSize = 12.sp,
        color = BrightGreen,
        fontWeight = FontWeight.Bold,
      )
      Spacer(modifier = Modifier.height(8.dp))
      PortalSectionStateBox(
        isLoading = uiState.isLoading && uiState.attendanceLog.isEmpty(),
        errorMessage = uiState.sectionErrors["attendance"],
        isEmpty = uiState.attendanceLog.isEmpty(),
        emptyTitleEn = "No attendance records logged for this academic year yet.",
        emptyTitleBn = "এই শিক্ষাবর্ষে এখনও কোনো উপস্থিতির তথ্য সংরক্ষিত হয়নি।",
        accentColor = AquaCyan,
      )
      uiState.attendanceLog.take(6).forEach { rec ->
        Spacer(modifier = Modifier.height(6.dp))
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = AquaCyan.copy(alpha = 0.08f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(rec.studentName, fontWeight = FontWeight.Bold, color = InkPrimary)
              Text("${rec.dateKey} • ${rec.batchId}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
            }
            Text(
              rec.resolvedStatus().labelEn,
              color = BrightGreen,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }
    }

    FloralBorderCard(
      modifier = Modifier.fillMaxWidth(),
      borderColors = listOf(SkyRoyalBlue, ElectricViolet),
    ) {
      Text(
        text = "Quran Progress & Homework Audit (${uiState.quranProgressLog.size} / ${uiState.homeworkSubmissions.size})",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = InkPrimary,
      )
      Spacer(modifier = Modifier.height(8.dp))
      PortalSectionStateBox(
        isLoading = false,
        errorMessage = uiState.sectionErrors["quran_progress"] ?: uiState.sectionErrors["homework"],
        isEmpty = uiState.quranProgressLog.isEmpty() && uiState.homeworkSubmissions.isEmpty(),
        emptyTitleEn = "No Quran progress or audio homework logs available yet.",
        emptyTitleBn = "এখনও কোনো কুরআন অগ্রগতি বা অডিও হোমওয়ার্ক জমা হয়নি।",
        accentColor = SkyRoyalBlue,
      )
      uiState.quranProgressLog.take(5).forEach { prog ->
        Spacer(modifier = Modifier.height(6.dp))
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = BrightGreen.copy(alpha = 0.08f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Text(
              text = "${prog.surahNameEn} (${prog.surahNameBn}) • Juz ${prog.juzNumber}",
              fontWeight = FontWeight.Bold,
              color = InkPrimary,
            )
            Text(
              text = "Ayah ${prog.ayahFrom}–${prog.ayahTo} • Rating: ${prog.fluencyRating}/5 • ${prog.tajweedNotesEn}",
              style = MaterialTheme.typography.bodySmall,
              color = InkSecondary,
            )
          }
        }
      }
      uiState.homeworkSubmissions.take(5).forEach { sub ->
        val statusLabel = HomeworkSubmissionStatus.fromKey(sub.status)?.labelEn ?: sub.status
        Spacer(modifier = Modifier.height(6.dp))
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = ElectricViolet.copy(alpha = 0.08f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Text("${sub.studentName} • $statusLabel", fontWeight = FontWeight.Bold, color = InkPrimary)
            Text(
              text = "Teacher Note: ${sub.teacherFeedbackEn.ifBlank { "Awaiting review" }}",
              style = MaterialTheme.typography.bodySmall,
              color = InkSecondary,
            )
          }
        }
      }
    }
  }
}

@Composable
fun AdminFinanceSection(
  uiState: AdminPortalUiState,
  onSelectStudent: (StudentProfile) -> Unit,
  onCreateInvoice: (StudentProfile?, Int, Int) -> Unit,
  onVerifyPayment: (MobileBankingSubmission, FeeVerificationStatus, String) -> Unit,
  onDismissReceipt: () -> Unit,
) {
  val selectedStudent = uiState.selectedStudent
  var billingMonth by remember { mutableStateOf("1") }
  var amountBdt by remember { mutableStateOf("800") }
  var verificationNotes by remember { mutableStateOf("") }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    uiState.latestVerifiedReceipt?.let { receipt ->
      FloralBorderCard(
        modifier = Modifier.fillMaxWidth().testTag("admin_verified_receipt_card"),
        borderColors = listOf(BrightGreen, AquaCyan),
      ) {
        Text(
          text = "Verified Fee Receipt Issued",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.ExtraBold,
          color = BrightGreen,
        )
        Text("Receipt: ${receipt.receiptNumber}", fontWeight = FontWeight.Bold, color = InkPrimary)
        Text("Student: ${receipt.studentName}", style = MaterialTheme.typography.bodySmall, color = InkPrimary)
        Text("${receipt.paymentMethod} TxID: ${receipt.transactionId} • ${receipt.amountBdt} BDT", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
        Text("Month ${receipt.billingMonth}/${receipt.academicYear} • Remarks: ${receipt.remarks}", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
        Spacer(modifier = Modifier.height(8.dp))
        ColorfulGradientButton(
          text = "Dismiss Receipt",
          onClick = onDismissReceipt,
          testTag = "admin_dismiss_receipt_button",
          gradientColors = listOf(BrightGreen, SkyRoyalBlue),
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }

    FloralBorderCard(
      modifier = Modifier.fillMaxWidth(),
      borderColors = listOf(BrightGreen, SkyRoyalBlue),
    ) {
      Text(
        text = "Generate Monthly Fee Invoice",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = InkPrimary,
      )
      Text(
        text = "মাসিক ফি ইনভয়েস তৈরি করুন (${uiState.invoices.size} total)",
        fontFamily = BengaliFontFamily,
        fontSize = 11.5.sp,
        color = InkSecondary,
      )
      Spacer(modifier = Modifier.height(6.dp))
      if (uiState.students.isNotEmpty()) {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          uiState.students.take(10).forEach { s ->
            FilterPill(s.fullName, selectedStudent?.uid == s.uid, BrightGreen) { onSelectStudent(s) }
          }
        }
        Spacer(modifier = Modifier.height(8.dp))
      }
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = billingMonth,
          onValueChange = { billingMonth = it },
          label = { Text("Month (1-12)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = amountBdt,
          onValueChange = { amountBdt = it },
          label = { Text("Amount (BDT)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier.weight(1f),
        )
      }
      Spacer(modifier = Modifier.height(8.dp))
      ColorfulGradientButton(
        text = "Create Monthly Fee Invoice",
        onClick = { onCreateInvoice(selectedStudent, billingMonth.toIntOrNull() ?: 1, amountBdt.toIntOrNull() ?: 800) },
        enabled = !uiState.isSubmitting,
        testTag = "admin_create_invoice_button",
        gradientColors = listOf(BrightGreen, AquaCyan),
        modifier = Modifier.fillMaxWidth(),
      )
    }

    FloralBorderCard(
      modifier = Modifier.fillMaxWidth(),
      borderColors = listOf(SunsetOrange, VibrantRed, BlossomPink),
    ) {
      Text(
        text = "Manual bKash / Nagad Payment Verification",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = InkPrimary,
      )
      Text(
        text = "বিকাশ ও নগদ পেমেন্ট ম্যানুয়াল যাচাই (স্বয়ংক্রিয় অনুমোদন নিষিদ্ধ)",
        fontFamily = BengaliFontFamily,
        fontSize = 11.5.sp,
        color = VibrantRed,
      )
      Spacer(modifier = Modifier.height(8.dp))
      OutlinedTextField(
        value = verificationNotes,
        onValueChange = { verificationNotes = it },
        label = { Text("Admin Verification Notes (required before verify/reject)") },
        modifier = Modifier.fillMaxWidth().testTag("admin_payment_remarks_input"),
      )
      Spacer(modifier = Modifier.height(8.dp))
      PortalSectionStateBox(
        isLoading = uiState.isLoading && uiState.paymentSubmissions.isEmpty(),
        errorMessage = uiState.sectionErrors["payments"] ?: uiState.sectionErrors["finance"],
        isEmpty = uiState.paymentSubmissions.isEmpty(),
        emptyTitleEn = "No bKash/Nagad payment submissions awaiting verification.",
        emptyTitleBn = "যাচাইয়ের জন্য কোনো বিকাশ/নগদ পেমেন্ট জমা নেই।",
        accentColor = SunsetOrange,
      )
      uiState.paymentSubmissions.forEach { sub ->
        val status = sub.resolvedStatus()
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = SunsetOrange.copy(alpha = 0.08f),
          border = BorderStroke(1.dp, SunsetOrange.copy(alpha = 0.35f)),
          modifier = Modifier.fillMaxWidth().testTag("admin_payment_card_${sub.id}"),
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("${sub.studentName} • ${sub.paymentMethod.uppercase()}", fontWeight = FontWeight.Bold, color = InkPrimary)
              Text(status.labelEn, color = ElectricViolet, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold)
            }
            Text("TxID: ${sub.transactionId} • Sender: ****${sub.senderLastFourDigits} • ${sub.amountBdt} BDT", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
            if (status == FeeVerificationStatus.SUBMITTED || status == FeeVerificationStatus.UNPAID) {
              Spacer(modifier = Modifier.height(8.dp))
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ColorfulGradientButton(
                  text = "Verify",
                  onClick = { onVerifyPayment(sub, FeeVerificationStatus.VERIFIED, verificationNotes) },
                  enabled = !uiState.isSubmitting,
                  testTag = "admin_verify_payment_${sub.id}",
                  gradientColors = listOf(BrightGreen, AquaCyan),
                  modifier = Modifier.weight(1f),
                )
                ColorfulGradientButton(
                  text = "Reject",
                  onClick = { onVerifyPayment(sub, FeeVerificationStatus.REJECTED, verificationNotes) },
                  enabled = !uiState.isSubmitting,
                  testTag = "admin_reject_payment_${sub.id}",
                  gradientColors = listOf(VibrantRed, SunsetOrange),
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun AdminExamsAndCertificatesSection(
  uiState: AdminPortalUiState,
  onSelectStudent: (StudentProfile) -> Unit,
  onSaveExam: (String, String, String, String, Int, Int, Boolean) -> Unit,
  onPublishResult: (String, String, StudentProfile?, Int, Int, String) -> Unit,
  onIssueCertificate: (StudentProfile?, String, String, String, String) -> Unit,
) {
  var examTitleEn by remember { mutableStateOf("Half-Yearly Tajweed Evaluation") }
  var examTitleBn by remember { mutableStateOf("অর্ধবার্ষিক তাজবীদ মূল্যায়ন") }
  var selectedTrack by remember { mutableStateOf(CourseTrackType.QURAN_WITH_TAJWEED) }
  var examBatchId by remember { mutableStateOf("batch_morning_a") }
  var totalMarks by remember { mutableStateOf("100") }
  var passMarks by remember { mutableStateOf("40") }
  var isPublished by remember { mutableStateOf(true) }

  var marksObtained by remember { mutableStateOf("88") }
  var resultRemarks by remember { mutableStateOf("Clear Makharij and consistent fluency.") }
  var certGradeEn by remember { mutableStateOf("Mumtaz (Distinction)") }
  var certGradeBn by remember { mutableStateOf("মুমতাজ (বিশেষ কৃতিত্ব)") }
  val selectedStudent = uiState.selectedStudent

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    FloralBorderCard(
      modifier = Modifier.fillMaxWidth(),
      borderColors = listOf(RoyalPurple, ElectricViolet),
    ) {
      Text(
        text = "Create Examination & Publish Marks",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = InkPrimary,
      )
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(value = examTitleEn, onValueChange = { examTitleEn = it }, label = { Text("Exam Title (EN)") }, modifier = Modifier.fillMaxWidth())
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(value = examTitleBn, onValueChange = { examTitleBn = it }, label = { Text("পরীক্ষার শিরোনাম (বাংলা)") }, modifier = Modifier.fillMaxWidth())
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(value = examBatchId, onValueChange = { examBatchId = it }, label = { Text("Batch ID") }, modifier = Modifier.fillMaxWidth())
      Spacer(modifier = Modifier.height(6.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = totalMarks,
          onValueChange = { totalMarks = it },
          label = { Text("Total Marks") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = passMarks,
          onValueChange = { passMarks = it },
          label = { Text("Pass Marks") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier.weight(1f),
        )
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Publish Exam Immediately", fontWeight = FontWeight.SemiBold, color = InkPrimary)
        Switch(checked = isPublished, onCheckedChange = { isPublished = it })
      }
      ColorfulGradientButton(
        text = "Save Examination Schedule",
        onClick = {
          onSaveExam(
            examTitleEn,
            examTitleBn,
            selectedTrack.firestoreKey,
            examBatchId,
            totalMarks.toIntOrNull() ?: 100,
            passMarks.toIntOrNull() ?: 40,
            isPublished,
          )
        },
        enabled = !uiState.isSubmitting,
        testTag = "admin_save_exam_button",
        gradientColors = listOf(RoyalPurple, ElectricViolet),
        modifier = Modifier.fillMaxWidth(),
      )

      Spacer(modifier = Modifier.height(10.dp))
      if (uiState.students.isNotEmpty()) {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          uiState.students.take(10).forEach { s ->
            FilterPill(s.fullName, selectedStudent?.uid == s.uid, SkyRoyalBlue) { onSelectStudent(s) }
          }
        }
        Spacer(modifier = Modifier.height(6.dp))
      }
      OutlinedTextField(
        value = marksObtained,
        onValueChange = { marksObtained = it },
        label = { Text("Student Marks Obtained") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(value = resultRemarks, onValueChange = { resultRemarks = it }, label = { Text("Examiner Remarks") }, modifier = Modifier.fillMaxWidth())
      Spacer(modifier = Modifier.height(8.dp))
      ColorfulGradientButton(
        text = "Publish Student Exam Result",
        onClick = {
          onPublishResult(
            examTitleEn,
            examTitleBn,
            selectedStudent,
            marksObtained.toIntOrNull() ?: 0,
            totalMarks.toIntOrNull() ?: 100,
            resultRemarks,
          )
        },
        enabled = !uiState.isSubmitting,
        testTag = "admin_publish_result_button",
        gradientColors = listOf(SkyRoyalBlue, BrightGreen),
        modifier = Modifier.fillMaxWidth(),
      )
    }

    FloralBorderCard(
      modifier = Modifier.fillMaxWidth(),
      borderColors = listOf(BrightGreen, AquaCyan, BlossomPink),
    ) {
      val eligible = selectedStudent != null && uiState.isStudentEligibleForCertificate(selectedStudent.uid)
      Text(
        text = "Official Certificates (${uiState.certificates.size} issued)",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = InkPrimary,
      )
      if (selectedStudent != null) {
        Text(
          text =
            if (eligible) "Eligible: ${selectedStudent.fullName} (Verified academic standing)"
            else "Not eligible yet: ${selectedStudent.fullName} requires >=55% score or Quran progress",
          style = MaterialTheme.typography.bodySmall,
          color = if (eligible) BrightGreen else SunsetOrange,
          fontWeight = FontWeight.Bold,
        )
      }
      Spacer(modifier = Modifier.height(8.dp))
      OutlinedTextField(value = certGradeEn, onValueChange = { certGradeEn = it }, label = { Text("Final Certificate Grade (EN)") }, modifier = Modifier.fillMaxWidth())
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(value = certGradeBn, onValueChange = { certGradeBn = it }, label = { Text("চূড়ান্ত গ্রেড (বাংলা)") }, modifier = Modifier.fillMaxWidth())
      Spacer(modifier = Modifier.height(8.dp))
      ColorfulGradientButton(
        text = "Issue Official Certificate (MAA-CERT)",
        onClick = {
          onIssueCertificate(
            selectedStudent,
            selectedStudent?.enrolledCourseTitle ?: selectedTrack.titleEn,
            selectedTrack.titleBn,
            certGradeEn,
            certGradeBn,
          )
        },
        enabled = !uiState.isSubmitting && eligible,
        testTag = "admin_issue_certificate_button",
        gradientColors = listOf(BrightGreen, AquaCyan),
        modifier = Modifier.fillMaxWidth(),
      )
      uiState.certificates.take(5).forEach { cert ->
        Spacer(modifier = Modifier.height(6.dp))
        Surface(shape = RoundedCornerShape(12.dp), color = BrightGreen.copy(alpha = 0.08f), modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(10.dp)) {
            Text("${cert.certificateNumber} • ${cert.studentNameEn}", fontWeight = FontWeight.Bold, color = InkPrimary)
            Text("${cert.courseTitleEn} • ${cert.finalGradeEn} • Code: ${cert.verificationCode}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
          }
        }
      }
    }
  }
}

@Composable
fun AdminCommunicationSection(
  uiState: AdminPortalUiState,
  onPublishNotice: (String, String, String, String, String) -> Unit,
  onPublishNewsPost: (String, String, String, String) -> Unit,
  onSelectPost: (NewsFeedPost) -> Unit,
  onDeleteComment: (String, String) -> Unit,
  onSelectThread: (ConversationThread) -> Unit,
  onSendThreadReply: (String) -> Unit,
  onSendNotification: (String, String, String, String) -> Unit,
) {
  var noticeTitleEn by remember { mutableStateOf("") }
  var noticeTitleBn by remember { mutableStateOf("") }
  var noticeMsgEn by remember { mutableStateOf("") }
  var noticeMsgBn by remember { mutableStateOf("") }
  var audience by remember { mutableStateOf("all") }

  var postTitleEn by remember { mutableStateOf("") }
  var postBodyEn by remember { mutableStateOf("") }
  var replyText by remember { mutableStateOf("") }
  var notifRecipientUid by remember { mutableStateOf("all_students") }
  var notifTitle by remember { mutableStateOf("") }
  var notifBody by remember { mutableStateOf("") }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    FloralBorderCard(
      modifier = Modifier.fillMaxWidth(),
      borderColors = listOf(BlossomPink, SunsetOrange),
    ) {
      Text(
        text = "Publish Academy Notice",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = InkPrimary,
      )
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterPill("All", audience == "all", BrightGreen) { audience = "all" }
        FilterPill("Students", audience == "student", SkyRoyalBlue) { audience = "student" }
        FilterPill("Teachers", audience == "female_teacher", BlossomPink) { audience = "female_teacher" }
      }
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(value = noticeTitleEn, onValueChange = { noticeTitleEn = it }, label = { Text("Notice Title (EN)") }, modifier = Modifier.fillMaxWidth())
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(value = noticeTitleBn, onValueChange = { noticeTitleBn = it }, label = { Text("নোটিশ শিরোনাম (বাংলা)") }, modifier = Modifier.fillMaxWidth())
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(value = noticeMsgEn, onValueChange = { noticeMsgEn = it }, label = { Text("Message (EN)") }, modifier = Modifier.fillMaxWidth())
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(value = noticeMsgBn, onValueChange = { noticeMsgBn = it }, label = { Text("বার্তা (বাংলা)") }, modifier = Modifier.fillMaxWidth())
      Spacer(modifier = Modifier.height(8.dp))
      ColorfulGradientButton(
        text = "Publish Notice",
        onClick = { onPublishNotice(noticeTitleEn, noticeTitleBn, noticeMsgEn, noticeMsgBn, audience) },
        enabled = !uiState.isSubmitting,
        testTag = "admin_publish_notice_button",
        gradientColors = listOf(SunsetOrange, BlossomPink),
        modifier = Modifier.fillMaxWidth(),
      )
    }

    FloralBorderCard(
      modifier = Modifier.fillMaxWidth(),
      borderColors = listOf(ElectricViolet, SkyRoyalBlue),
    ) {
      Text(
        text = "News Feed & Comment Moderation (${uiState.newsFeedPosts.size} posts)",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = InkPrimary,
      )
      OutlinedTextField(value = postTitleEn, onValueChange = { postTitleEn = it }, label = { Text("News Feed Headline (EN)") }, modifier = Modifier.fillMaxWidth())
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(value = postBodyEn, onValueChange = { postBodyEn = it }, label = { Text("News Feed Body (EN)") }, modifier = Modifier.fillMaxWidth())
      Spacer(modifier = Modifier.height(8.dp))
      ColorfulGradientButton(
        text = "Publish News Post",
        onClick = { onPublishNewsPost(postTitleEn, postTitleEn, postBodyEn, postBodyEn) },
        enabled = !uiState.isSubmitting,
        testTag = "admin_publish_news_button",
        gradientColors = listOf(ElectricViolet, SkyRoyalBlue),
        modifier = Modifier.fillMaxWidth(),
      )

      if (uiState.newsFeedPosts.isNotEmpty()) {
        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          uiState.newsFeedPosts.take(6).forEach { post ->
            FilterPill(post.titleEn.take(22), uiState.selectedPostForModeration?.id == post.id, RoyalPurple) {
              onSelectPost(post)
            }
          }
        }
      }
      uiState.postComments.forEach { comment ->
        Spacer(modifier = Modifier.height(6.dp))
        Surface(shape = RoundedCornerShape(12.dp), color = VibrantRed.copy(alpha = 0.08f), modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(comment.authorName, fontWeight = FontWeight.Bold, color = InkPrimary)
              Text(comment.text, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
            }
            Surface(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(10.dp))
                  .clickable { onDeleteComment(comment.postId, comment.id) },
              color = VibrantRed,
            ) {
              Text(
                text = "Delete",
                color = PureWhite,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              )
            }
          }
        }
      }
    }

    FloralBorderCard(
      modifier = Modifier.fillMaxWidth(),
      borderColors = listOf(BrightGreen, AquaCyan),
    ) {
      Text(
        text = "Authorized Threads (${uiState.conversationThreads.size}) & Alerts",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = InkPrimary,
      )
      if (uiState.conversationThreads.isNotEmpty()) {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          uiState.conversationThreads.take(8).forEach { th ->
            FilterPill(th.studentName.ifBlank { th.id.take(10) }, uiState.selectedThread?.id == th.id, BrightGreen) {
              onSelectThread(th)
            }
          }
        }
        uiState.threadMessages.takeLast(4).forEach { msg ->
          Spacer(modifier = Modifier.height(4.dp))
          Text("${msg.senderName} (${msg.senderRole}): ${msg.body}", style = MaterialTheme.typography.bodySmall, color = InkPrimary)
        }
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(value = replyText, onValueChange = { replyText = it }, label = { Text("Admin Reply to Selected Thread") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(6.dp))
        ColorfulGradientButton(
          text = "Send Thread Reply",
          onClick = { onSendThreadReply(replyText); replyText = "" },
          enabled = !uiState.isSubmitting,
          testTag = "admin_send_thread_reply_button",
          gradientColors = listOf(BrightGreen, AquaCyan),
          modifier = Modifier.fillMaxWidth(),
        )
      }
      Spacer(modifier = Modifier.height(10.dp))
      OutlinedTextField(value = notifRecipientUid, onValueChange = { notifRecipientUid = it }, label = { Text("Notification Target UID (or all_students)") }, modifier = Modifier.fillMaxWidth())
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(value = notifTitle, onValueChange = { notifTitle = it }, label = { Text("Notification Title") }, modifier = Modifier.fillMaxWidth())
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(value = notifBody, onValueChange = { notifBody = it }, label = { Text("Notification Message (EN/BN)") }, modifier = Modifier.fillMaxWidth())
      Spacer(modifier = Modifier.height(6.dp))
      ColorfulGradientButton(
        text = "Send Notification",
        onClick = { onSendNotification(notifRecipientUid, notifTitle, notifBody, notifBody) },
        enabled = !uiState.isSubmitting,
        testTag = "admin_send_notification_button",
        gradientColors = listOf(SkyRoyalBlue, RoyalPurple),
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}

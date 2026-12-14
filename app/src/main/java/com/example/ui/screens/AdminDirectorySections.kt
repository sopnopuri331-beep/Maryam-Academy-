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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CourseTrackType
import com.example.model.FemaleTeacherProfile
import com.example.model.GenderPolicy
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

@Composable
fun AdminStudentsManagementSection(
  uiState: AdminPortalUiState,
  onUpdateSearch: (String) -> Unit,
  onUpdateActiveFilter: (Boolean?) -> Unit,
  onSetPage: (Int) -> Unit,
  onSelectStudent: (StudentProfile) -> Unit,
  onSaveStudent: (StudentProfile, String, String, String, String, String, FemaleTeacherProfile?, Boolean) -> Unit,
) {
  val selected = uiState.selectedStudent
  var genderInput by remember(selected?.uid) { mutableStateOf(selected?.gender ?: GenderPolicy.FEMALE_KEY) }
  var selectedTrack by remember(selected?.uid) {
    mutableStateOf(CourseTrackType.fromKey(selected?.enrolledCourseId) ?: CourseTrackType.NOORANI_QAIDA)
  }
  var batchId by remember(selected?.uid) { mutableStateOf(selected?.batchId ?: "batch_morning") }
  var batchName by remember(selected?.uid) { mutableStateOf(selected?.batchName ?: "Morning Batch") }
  var selectedTeacherUid by remember(uiState.femaleTeachers, selected?.uid) {
    mutableStateOf(uiState.femaleTeachers.firstOrNull()?.uid.orEmpty())
  }
  var isActive by remember(selected?.uid) { mutableStateOf(selected?.isActive ?: true) }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    FloralBorderCard(
      modifier = Modifier.fillMaxWidth(),
      borderColors = listOf(SkyRoyalBlue, BrightGreen, AquaCyan),
    ) {
      Text(
        text = "Female Student Directory (${uiState.filteredStudents.size})",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = InkPrimary,
      )
      Text(
        text = "ছাত্রী অনুসন্ধান, ফিল্টার ও পৃষ্ঠা নিয়ন্ত্রণ",
        fontFamily = BengaliFontFamily,
        fontSize = 11.5.sp,
        color = InkSecondary,
      )
      Spacer(modifier = Modifier.height(8.dp))

      OutlinedTextField(
        value = uiState.studentSearchQuery,
        onValueChange = onUpdateSearch,
        label = { Text("Search name, ID, email, course or batch") },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = SkyRoyalBlue) },
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SkyRoyalBlue, unfocusedBorderColor = BorderSoft),
        modifier = Modifier.fillMaxWidth().testTag("admin_student_search_input"),
      )

      Spacer(modifier = Modifier.height(8.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterPill("All", uiState.studentActiveFilter == null, SkyRoyalBlue) { onUpdateActiveFilter(null) }
        FilterPill("Active", uiState.studentActiveFilter == true, BrightGreen) { onUpdateActiveFilter(true) }
        FilterPill("Inactive", uiState.studentActiveFilter == false, VibrantRed) { onUpdateActiveFilter(false) }
      }

      Spacer(modifier = Modifier.height(10.dp))
      PortalSectionStateBox(
        isLoading = uiState.isLoading && uiState.students.isEmpty(),
        errorMessage = uiState.sectionErrors["students"],
        isEmpty = uiState.pagedStudents.isEmpty(),
        emptyTitleEn = "No female student records matched this filter.",
        emptyTitleBn = "এই ফিল্টারে কোনো ছাত্রীর তথ্য পাওয়া যায়নি।",
        accentColor = SkyRoyalBlue,
      )

      uiState.pagedStudents.forEach { stu ->
        val isSel = selected?.uid == stu.uid
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
          modifier =
            Modifier.fillMaxWidth()
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(14.dp))
              .clickable { onSelectStudent(stu) }
              .testTag("admin_student_row_${stu.uid}"),
          shape = RoundedCornerShape(14.dp),
          color = if (isSel) SkyRoyalBlue.copy(alpha = 0.14f) else PureWhite,
          border = BorderStroke(1.2.dp, if (isSel) SkyRoyalBlue else BorderSoft),
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(
                text = "${stu.fullName} (${stu.studentCode.ifBlank { stu.uid.take(8) }})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = InkPrimary,
              )
              Text(
                text = if (stu.isActive) "Active" else "Inactive",
                color = if (stu.isActive) BrightGreen else VibrantRed,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
              )
            }
            Text(
              text = "${stu.enrolledCourseTitle.ifBlank { "No Course" }} • Batch: ${stu.batchId.ifBlank { "Unassigned" }}",
              style = MaterialTheme.typography.bodySmall,
              color = InkSecondary,
            )
            Text(
              text = "Guardian: ${stu.guardianName.ifBlank { "—" }} • ${stu.phone}",
              style = MaterialTheme.typography.labelSmall,
              color = InkSecondary,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        FilterPill("Prev", uiState.studentPage > 0, ElectricViolet) {
          onSetPage(uiState.studentPage - 1)
        }
        Text(
          text = "Page ${uiState.studentPage + 1} / ${uiState.totalStudentPages}",
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = InkPrimary,
        )
        FilterPill("Next", uiState.studentPage + 1 < uiState.totalStudentPages, ElectricViolet) {
          onSetPage(uiState.studentPage + 1)
        }
      }
    }

    if (selected != null) {
      val stuAttendanceCount = uiState.attendanceLog.count { it.studentUid == selected.uid }
      val stuProgressCount = uiState.quranProgressLog.count { it.studentUid == selected.uid }
      val chosenTeacher = uiState.femaleTeachers.firstOrNull { it.uid == selectedTeacherUid }

      FloralBorderCard(
        modifier = Modifier.fillMaxWidth().testTag("admin_student_editor_card"),
        borderColors = listOf(ElectricViolet, BlossomPink),
      ) {
        Text(
          text = "Assign Course, Batch & Female Teacher",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = InkPrimary,
        )
        Text(
          text = "${selected.fullName} • Attendance: $stuAttendanceCount • Quran Logs: $stuProgressCount",
          style = MaterialTheme.typography.bodySmall,
          color = SkyRoyalBlue,
          fontWeight = FontWeight.SemiBold,
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
          value = genderInput,
          onValueChange = { genderInput = it },
          label = { Text("Gender Policy Check (female only)") },
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(8.dp))
        Text("Select Quran Course Track:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          CourseTrackType.entries.forEach { track ->
            FilterPill(track.titleEn, selectedTrack == track, BrightGreen) { selectedTrack = track }
          }
        }

        Spacer(modifier = Modifier.height(8.dp))
        if (uiState.femaleTeachers.isNotEmpty()) {
          Text("Assign Female Teacher (Ustadha):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            uiState.femaleTeachers.forEach { teacher ->
              FilterPill(teacher.fullName, selectedTeacherUid == teacher.uid, BlossomPink) {
                selectedTeacherUid = teacher.uid
              }
            }
          }
          Spacer(modifier = Modifier.height(8.dp))
        }

        OutlinedTextField(
          value = batchId,
          onValueChange = { batchId = it },
          label = { Text("Batch ID (e.g. batch_morning_a)") },
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
          value = batchName,
          onValueChange = { batchName = it },
          label = { Text("Batch Display Name") },
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Student Enrollment Active", fontWeight = FontWeight.SemiBold, color = InkPrimary)
          Switch(
            checked = isActive,
            onCheckedChange = { isActive = it },
            colors = SwitchDefaults.colors(checkedTrackColor = BrightGreen),
          )
        }

        Spacer(modifier = Modifier.height(10.dp))
        ColorfulGradientButton(
          text = "Save Student Assignment & Status",
          onClick = {
            onSaveStudent(
              selected,
              genderInput,
              selectedTrack.firestoreKey,
              selectedTrack.titleEn,
              batchId,
              batchName,
              chosenTeacher,
              isActive,
            )
          },
          enabled = !uiState.isSubmitting,
          testTag = "admin_save_student_button",
          gradientColors = listOf(ElectricViolet, BlossomPink),
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }
  }
}

@Composable
fun AdminTeachersManagementSection(
  uiState: AdminPortalUiState,
  onSaveTeacher: (String, String, String, String, String, String, String, CourseTrackType, String, Boolean) -> Unit,
) {
  var uid by remember { mutableStateOf("") }
  var fullName by remember { mutableStateOf("") }
  var fullNameBn by remember { mutableStateOf("") }
  var email by remember { mutableStateOf("") }
  var phone by remember { mutableStateOf("") }
  var gender by remember { mutableStateOf(GenderPolicy.FEMALE_KEY) }
  var qualification by remember { mutableStateOf("Ijazah & Tajweed Alimah") }
  var selectedTrack by remember { mutableStateOf(CourseTrackType.QURAN_WITH_TAJWEED) }
  var batchesCsv by remember { mutableStateOf("batch_morning_a") }
  var isActive by remember { mutableStateOf(true) }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    FloralBorderCard(
      modifier = Modifier.fillMaxWidth(),
      borderColors = listOf(BlossomPink, ElectricViolet, SkyRoyalBlue),
    ) {
      Text(
        text = "Female Teachers (${uiState.femaleTeachers.size})",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = InkPrimary,
      )
      Text(
        text = "শুধুমাত্র মহিলা শিক্ষিকা (উস্তাযা) প্রোফাইল ও কর্মভার",
        fontFamily = BengaliFontFamily,
        fontSize = 11.5.sp,
        color = InkSecondary,
      )
      Spacer(modifier = Modifier.height(8.dp))
      PortalSectionStateBox(
        isLoading = uiState.isLoading && uiState.femaleTeachers.isEmpty(),
        errorMessage = uiState.sectionErrors["teachers"],
        isEmpty = uiState.femaleTeachers.isEmpty(),
        emptyTitleEn = "No female teachers registered yet.",
        emptyTitleBn = "এখনও কোনো মহিলা শিক্ষিকা যুক্ত করা হয়নি।",
        accentColor = BlossomPink,
      )

      uiState.femaleTeachers.forEach { t ->
        val assignedStudentsCount = uiState.students.count { it.batchId in t.assignedBatchIds }
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
          modifier =
            Modifier.fillMaxWidth()
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(14.dp))
              .clickable {
                uid = t.uid
                fullName = t.fullName
                fullNameBn = t.fullNameBn
                email = t.email
                phone = t.phone
                gender = t.gender
                qualification = t.qualificationEn
                batchesCsv = t.assignedBatchIds.joinToString(", ")
                isActive = t.isActive
              },
          shape = RoundedCornerShape(14.dp),
          color = BlossomPink.copy(alpha = 0.08f),
          border = BorderStroke(1.dp, BlossomPink.copy(alpha = 0.3f)),
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(t.fullName, fontWeight = FontWeight.Bold, color = InkPrimary)
              Text(
                if (t.isActive) "Active" else "Inactive",
                color = if (t.isActive) BrightGreen else VibrantRed,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
              )
            }
            Text(
              text = "${t.qualificationEn} • Batches: ${t.assignedBatchIds.joinToString(", ").ifBlank { "None" }}",
              style = MaterialTheme.typography.bodySmall,
              color = InkSecondary,
            )
            Text(
              text = "Estimated batch students: $assignedStudentsCount • ${t.email}",
              style = MaterialTheme.typography.labelSmall,
              color = ElectricViolet,
            )
          }
        }
      }
    }

    FloralBorderCard(
      modifier = Modifier.fillMaxWidth(),
      borderColors = listOf(BrightGreen, BlossomPink),
    ) {
      Text(
        text = "Add or Update Female Teacher Profile",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = InkPrimary,
      )
      Spacer(modifier = Modifier.height(8.dp))
      OutlinedTextField(value = uid, onValueChange = { uid = it }, label = { Text("Teacher Auth UID") }, modifier = Modifier.fillMaxWidth())
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Teacher Full Name (EN)") }, modifier = Modifier.fillMaxWidth())
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(value = fullNameBn, onValueChange = { fullNameBn = it }, label = { Text("শিক্ষিকার নাম (বাংলা)") }, modifier = Modifier.fillMaxWidth())
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email Address") }, modifier = Modifier.fillMaxWidth())
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Mobile (01XXXXXXXXX)") }, modifier = Modifier.fillMaxWidth())
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(value = gender, onValueChange = { gender = it }, label = { Text("Gender (female only)") }, modifier = Modifier.fillMaxWidth())
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(value = qualification, onValueChange = { qualification = it }, label = { Text("Qualification / Sanad") }, modifier = Modifier.fillMaxWidth())
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(value = batchesCsv, onValueChange = { batchesCsv = it }, label = { Text("Assigned Batches (comma-separated)") }, modifier = Modifier.fillMaxWidth())
      Spacer(modifier = Modifier.height(8.dp))
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        CourseTrackType.entries.forEach { track ->
          FilterPill(track.titleEn, selectedTrack == track, SkyRoyalBlue) { selectedTrack = track }
        }
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Teacher Account Active", fontWeight = FontWeight.SemiBold, color = InkPrimary)
        Switch(checked = isActive, onCheckedChange = { isActive = it }, colors = SwitchDefaults.colors(checkedTrackColor = BrightGreen))
      }
      Spacer(modifier = Modifier.height(8.dp))
      ColorfulGradientButton(
        text = "Save Female Teacher",
        onClick = {
          onSaveTeacher(uid, fullName, fullNameBn, email, phone, gender, qualification, selectedTrack, batchesCsv, isActive)
        },
        enabled = !uiState.isSubmitting,
        testTag = "admin_save_teacher_button",
        gradientColors = listOf(BlossomPink, ElectricViolet),
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}

@Composable
fun AdminCoursesAndBatchesSection(
  uiState: AdminPortalUiState,
  onSaveCourse: (CourseTrackType, String, String, Int, Int, FemaleTeacherProfile?, String, Boolean) -> Unit,
  onSaveBatch: (String, String, String, CourseTrackType, FemaleTeacherProfile?, String, String, Int, Boolean) -> Unit,
  onSaveSchedule: (String, String, String, String, FemaleTeacherProfile?, String, String, String, String) -> Unit,
) {
  var selectedTrack by remember { mutableStateOf(CourseTrackType.NOORANI_QAIDA) }
  var courseTitleEn by remember(selectedTrack) { mutableStateOf(selectedTrack.titleEn) }
  var courseTitleBn by remember(selectedTrack) { mutableStateOf(selectedTrack.titleBn) }
  var durationMonths by remember { mutableStateOf("6") }
  var monthlyFee by remember { mutableStateOf("800") }
  var courseScheduleText by remember { mutableStateOf("Sat, Mon, Wed • 04:00 PM") }
  var courseActive by remember { mutableStateOf(true) }

  var batchId by remember { mutableStateOf("batch_morning_a") }
  var batchName by remember { mutableStateOf("Morning Sister Batch A") }
  var batchNameBn by remember { mutableStateOf("সকালের ব্যাচ ক") }
  var batchCapacity by remember { mutableStateOf("25") }
  var meetingUrl by remember { mutableStateOf("https://meet.google.com/academy-live") }
  var daysCsv by remember { mutableStateOf("Sat, Mon, Wed") }
  var startTime by remember { mutableStateOf("04:00 PM") }
  var endTime by remember { mutableStateOf("05:00 PM") }
  var teacherUid by remember(uiState.femaleTeachers) {
    mutableStateOf(uiState.femaleTeachers.firstOrNull()?.uid.orEmpty())
  }
  val teacher = uiState.femaleTeachers.firstOrNull { it.uid == teacherUid }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    FloralBorderCard(
      modifier = Modifier.fillMaxWidth(),
      borderColors = listOf(RoyalPurple, SkyRoyalBlue),
    ) {
      Text(
        text = "Quran Courses (${uiState.courses.size}) & Batches (${uiState.batches.size})",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = InkPrimary,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        CourseTrackType.entries.forEach { track ->
          FilterPill(track.titleEn, selectedTrack == track, RoyalPurple) { selectedTrack = track }
        }
      }
      if (uiState.femaleTeachers.isNotEmpty()) {
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          uiState.femaleTeachers.forEach { t ->
            FilterPill(t.fullName, teacherUid == t.uid, BlossomPink) { teacherUid = t.uid }
          }
        }
      }
      Spacer(modifier = Modifier.height(8.dp))
      OutlinedTextField(value = courseTitleEn, onValueChange = { courseTitleEn = it }, label = { Text("Course Title (EN)") }, modifier = Modifier.fillMaxWidth())
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(value = courseTitleBn, onValueChange = { courseTitleBn = it }, label = { Text("কোর্সের নাম (বাংলা)") }, modifier = Modifier.fillMaxWidth())
      Spacer(modifier = Modifier.height(6.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = durationMonths,
          onValueChange = { durationMonths = it },
          label = { Text("Months") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = monthlyFee,
          onValueChange = { monthlyFee = it },
          label = { Text("Fee (BDT)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier.weight(1f),
        )
      }
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(value = courseScheduleText, onValueChange = { courseScheduleText = it }, label = { Text("Schedule Text") }, modifier = Modifier.fillMaxWidth())
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Course Active", fontWeight = FontWeight.SemiBold, color = InkPrimary)
        Switch(checked = courseActive, onCheckedChange = { courseActive = it })
      }
      ColorfulGradientButton(
        text = "Save Quran Course",
        onClick = {
          onSaveCourse(
            selectedTrack,
            courseTitleEn,
            courseTitleBn,
            durationMonths.toIntOrNull() ?: 6,
            monthlyFee.toIntOrNull() ?: 800,
            teacher,
            courseScheduleText,
            courseActive,
          )
        },
        enabled = !uiState.isSubmitting,
        testTag = "admin_save_course_button",
        gradientColors = listOf(SkyRoyalBlue, RoyalPurple),
        modifier = Modifier.fillMaxWidth(),
      )
    }

    FloralBorderCard(
      modifier = Modifier.fillMaxWidth(),
      borderColors = listOf(AquaCyan, BrightGreen),
    ) {
      Text(
        text = "Create Batch & Publish HTTPS Class Schedule",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = InkPrimary,
      )
      Spacer(modifier = Modifier.height(8.dp))
      OutlinedTextField(value = batchId, onValueChange = { batchId = it }, label = { Text("Batch ID") }, modifier = Modifier.fillMaxWidth())
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(value = batchName, onValueChange = { batchName = it }, label = { Text("Batch Name (EN)") }, modifier = Modifier.fillMaxWidth())
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(value = batchNameBn, onValueChange = { batchNameBn = it }, label = { Text("ব্যাচের নাম (বাংলা)") }, modifier = Modifier.fillMaxWidth())
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(
        value = batchCapacity,
        onValueChange = { batchCapacity = it },
        label = { Text("Max Student Capacity") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(value = daysCsv, onValueChange = { daysCsv = it }, label = { Text("Class Days (e.g. Sat, Mon, Wed)") }, modifier = Modifier.fillMaxWidth())
      Spacer(modifier = Modifier.height(6.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = startTime, onValueChange = { startTime = it }, label = { Text("Start") }, modifier = Modifier.weight(1f))
        OutlinedTextField(value = endTime, onValueChange = { endTime = it }, label = { Text("End") }, modifier = Modifier.weight(1f))
      }
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(value = meetingUrl, onValueChange = { meetingUrl = it }, label = { Text("HTTPS Class Meeting Link") }, modifier = Modifier.fillMaxWidth())
      Spacer(modifier = Modifier.height(10.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ColorfulGradientButton(
          text = "Save Batch",
          onClick = {
            onSaveBatch(
              batchId,
              batchName,
              batchNameBn,
              selectedTrack,
              teacher,
              "$daysCsv • $startTime - $endTime",
              meetingUrl,
              batchCapacity.toIntOrNull() ?: 25,
              true,
            )
          },
          enabled = !uiState.isSubmitting,
          testTag = "admin_save_batch_button",
          gradientColors = listOf(BrightGreen, AquaCyan),
          modifier = Modifier.weight(1f),
        )
        ColorfulGradientButton(
          text = "Save Schedule",
          onClick = {
            onSaveSchedule(
              selectedTrack.firestoreKey,
              selectedTrack.titleEn,
              batchId,
              batchName,
              teacher,
              daysCsv,
              startTime,
              endTime,
              meetingUrl,
            )
          },
          enabled = !uiState.isSubmitting,
          testTag = "admin_save_schedule_button",
          gradientColors = listOf(ElectricViolet, SkyRoyalBlue),
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
internal fun FilterPill(
  text: String,
  selected: Boolean,
  accent: Color,
  onClick: () -> Unit,
) {
  Surface(
    modifier =
      Modifier.minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(50))
        .clickable(onClick = onClick),
    shape = RoundedCornerShape(50),
    color = if (selected) accent else PureWhite,
    border = BorderStroke(1.1.dp, if (selected) accent else BorderSoft),
  ) {
    Text(
      text = text,
      color = if (selected) PureWhite else InkPrimary,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.Bold,
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
    )
  }
}

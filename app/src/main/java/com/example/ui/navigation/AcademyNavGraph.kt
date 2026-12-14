package com.example.ui.navigation

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.model.AcademyUiCatalog
import com.example.ui.components.AcademyBottomTab
import com.example.ui.components.FloatingBottomNavBar
import com.example.model.AuthUiState
import com.example.model.UserRole
import com.example.ui.screens.AdminAdmissionScreen
import com.example.ui.screens.AdminPortalScreen
import com.example.ui.screens.AdmissionScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.CourseDetailsScreen
import com.example.ui.screens.CourseListingScreen
import com.example.ui.screens.FirebaseDiagnosticsScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PublicHomeScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.ResultsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StudentDashboardScreen
import com.example.ui.screens.StudentProfileScreen
import com.example.ui.screens.SuperAdminPortalScreen
import com.example.ui.screens.TeacherPortalScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.viewmodel.AcademyAuthViewModel
import com.example.ui.viewmodel.AdminPortalViewModel
import com.example.ui.viewmodel.AdmissionViewModel
import com.example.ui.viewmodel.StudentPortalViewModel
import com.example.ui.viewmodel.SuperAdminPortalViewModel
import com.example.ui.viewmodel.TeacherPortalViewModel

object AcademyRoutes {
  const val SPLASH = "splash"
  const val WELCOME = "welcome"
  const val PUBLIC_HOME = "public_home"
  const val COURSES = "courses"
  const val COURSE_DETAILS = "course_details/{courseId}"
  const val ADMISSION = "admission?course={course}"
  const val LOGIN = "login"
  const val REGISTER = "register"
  const val STUDENT_DASHBOARD = "student_dashboard"
  const val TEACHER_PORTAL = "teacher_portal"
  const val ADMIN_PORTAL = "admin_portal"
  const val SUPER_ADMIN_PORTAL = "super_admin_portal"
  const val STUDENT_PROFILE = "student_profile"
  const val ADMIN_ADMISSIONS = "admin_admissions"
  const val RESULTS = "results"
  const val CHAT = "chat"
  const val NOTIFICATIONS = "notifications"
  const val FIREBASE_DIAGNOSTICS = "firebase_diagnostics"

  fun courseDetails(courseId: String): String = "course_details/${Uri.encode(courseId)}"

  fun admission(courseTitle: String? = null): String =
    if (courseTitle.isNullOrBlank()) "admission"
    else "admission?course=${Uri.encode(courseTitle)}"
}

@Composable
fun MaryamAcademyApp(
  authViewModel: AcademyAuthViewModel = viewModel(),
  admissionViewModel: AdmissionViewModel = viewModel(),
  studentPortalViewModel: StudentPortalViewModel = viewModel(),
  teacherPortalViewModel: TeacherPortalViewModel = viewModel(),
  adminPortalViewModel: AdminPortalViewModel = viewModel(),
  superAdminPortalViewModel: SuperAdminPortalViewModel = viewModel(),
) {
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route

  val connectionState by authViewModel.connectionState.collectAsStateWithLifecycle()
  val authState by authViewModel.authState.collectAsStateWithLifecycle()
  val isAuthBusy by authViewModel.isBusy.collectAsStateWithLifecycle()
  val authActionMessage by authViewModel.actionMessage.collectAsStateWithLifecycle()

  val admissionDraft by admissionViewModel.draftApplication.collectAsStateWithLifecycle()
  val studentApplications by admissionViewModel.studentApplications.collectAsStateWithLifecycle()
  val filteredAdminAdmissions by
    admissionViewModel.filteredAdminApplications.collectAsStateWithLifecycle()
  val adminSummaryStats by admissionViewModel.adminSummaryStats.collectAsStateWithLifecycle()
  val adminSearchQuery by admissionViewModel.adminSearchQuery.collectAsStateWithLifecycle()
  val adminStatusFilter by admissionViewModel.adminStatusFilter.collectAsStateWithLifecycle()
  val isAdmissionBusy by admissionViewModel.isBusy.collectAsStateWithLifecycle()
  val admissionFeedback by admissionViewModel.feedback.collectAsStateWithLifecycle()
  val lastActivation by admissionViewModel.lastActivation.collectAsStateWithLifecycle()

  val studentPortalState by studentPortalViewModel.uiState.collectAsStateWithLifecycle()
  val teacherPortalState by teacherPortalViewModel.uiState.collectAsStateWithLifecycle()
  val adminPortalState by adminPortalViewModel.uiState.collectAsStateWithLifecycle()
  val superAdminPortalState by superAdminPortalViewModel.uiState.collectAsStateWithLifecycle()

  val currentUserRole = (authState as? AuthUiState.Authenticated)?.profile?.resolvedRole()

  LaunchedEffect(authState) {
    admissionViewModel.syncWithAuthState(authState)
    teacherPortalViewModel.syncWithAuthState(authState)
    adminPortalViewModel.syncWithAuthState(authState)
    superAdminPortalViewModel.syncWithAuthState(authState)
  }

  LaunchedEffect(authState, studentApplications) {
    studentPortalViewModel.syncWithAuthAndAdmissions(authState, studentApplications)
  }

  var notices by remember { mutableStateOf(AcademyUiCatalog.notices) }
  val unreadCount =
    remember(notices, studentPortalState.isSignedIn, studentPortalState.notifications) {
      if (studentPortalState.isSignedIn) studentPortalState.notifications.count { !it.isRead }
      else notices.count { it.isUnread }
    }

  val bottomNavRoutes =
    remember {
      setOf(
        AcademyBottomTab.HOME.route,
        AcademyBottomTab.COURSES.route,
        AcademyBottomTab.RESULTS.route,
        AcademyBottomTab.CHAT.route,
        AcademyBottomTab.PROFILE.route,
      )
    }

  val showFloatingBottomBar = currentRoute in bottomNavRoutes

  fun navigateToBottomTab(route: String) {
    navController.navigate(route) {
      popUpTo(AcademyRoutes.PUBLIC_HOME) {
        saveState = true
      }
      launchSingleTop = true
      restoreState = true
    }
  }

  Box(modifier = Modifier.fillMaxSize()) {
    NavHost(
      navController = navController,
      startDestination = AcademyRoutes.SPLASH,
      enterTransition = { fadeIn(animationSpec = tween(240)) },
      exitTransition = { fadeOut(animationSpec = tween(200)) },
      modifier = Modifier.fillMaxSize(),
    ) {
      composable(AcademyRoutes.SPLASH) {
        SplashScreen(
          onContinueToWelcome = {
            navController.navigate(AcademyRoutes.WELCOME) {
              popUpTo(AcademyRoutes.SPLASH) { inclusive = true }
              launchSingleTop = true
            }
          }
        )
      }

      composable(AcademyRoutes.WELCOME) {
        WelcomeScreen(
          onExplorePublicHome = {
            navController.navigate(AcademyRoutes.PUBLIC_HOME) {
              popUpTo(navController.graph.findStartDestination().id) { inclusive = false }
              launchSingleTop = true
            }
          },
          onOpenAdmission = { navController.navigate(AcademyRoutes.admission()) },
          onOpenLogin = { navController.navigate(AcademyRoutes.LOGIN) },
          onOpenRegister = { navController.navigate(AcademyRoutes.REGISTER) },
        )
      }

      composable(AcademyRoutes.PUBLIC_HOME) {
        PublicHomeScreen(
          unreadNotifications = unreadCount,
          userRole = currentUserRole,
          onOpenCourses = { navigateToBottomTab(AcademyRoutes.COURSES) },
          onOpenCourseDetails = { courseId ->
            navController.navigate(AcademyRoutes.courseDetails(courseId))
          },
          onOpenAdmission = { navController.navigate(AcademyRoutes.admission()) },
          onOpenDashboard = { navController.navigate(AcademyRoutes.STUDENT_DASHBOARD) },
          onOpenTeacherPortal = { navController.navigate(AcademyRoutes.TEACHER_PORTAL) },
          onOpenAdminPortal = { navController.navigate(AcademyRoutes.ADMIN_PORTAL) },
          onOpenSuperAdminPortal = { navController.navigate(AcademyRoutes.SUPER_ADMIN_PORTAL) },
          onOpenLogin = { navController.navigate(AcademyRoutes.LOGIN) },
          onOpenNotifications = { navController.navigate(AcademyRoutes.NOTIFICATIONS) },
        )
      }

      composable(AcademyRoutes.COURSES) {
        CourseListingScreen(
          unreadNotifications = unreadCount,
          onOpenCourseDetails = { courseId ->
            navController.navigate(AcademyRoutes.courseDetails(courseId))
          },
          onOpenNotifications = { navController.navigate(AcademyRoutes.NOTIFICATIONS) },
        )
      }

      composable(
        route = AcademyRoutes.COURSE_DETAILS,
        arguments = listOf(navArgument("courseId") { type = NavType.StringType }),
      ) { entry ->
        val courseId = entry.arguments?.getString("courseId").orEmpty()
        CourseDetailsScreen(
          courseId = courseId,
          onBackClick = { navController.popBackStack() },
          onApplyAdmission = { courseTitle ->
            navController.navigate(AcademyRoutes.admission(courseTitle))
          },
        )
      }

      composable(
        route = AcademyRoutes.ADMISSION,
        arguments =
          listOf(
            navArgument("course") {
              type = NavType.StringType
              nullable = true
              defaultValue = null
            }
          ),
      ) { entry ->
        val preselectedCourse = entry.arguments?.getString("course")
        AdmissionScreen(
          preselectedCourseTitle = preselectedCourse,
          connectionState = connectionState,
          authState = authState,
          existingDraft = admissionDraft,
          studentApplications = studentApplications,
          isSubmitting = isAdmissionBusy,
          feedback = admissionFeedback,
          onSaveDraft = {
              studentName,
              fatherName,
              dateOfBirth,
              permanentAddress,
              presentAddress,
              mobileNumber,
              email,
              selectedCourse,
              selectedBatch,
              guardianName,
              guardianPhone,
              consentAccepted,
              academicYear,
            ->
            admissionViewModel.saveDraft(
              studentName = studentName,
              fatherName = fatherName,
              dateOfBirth = dateOfBirth,
              permanentAddress = permanentAddress,
              presentAddress = presentAddress,
              mobileNumber = mobileNumber,
              email = email,
              selectedCourse = selectedCourse,
              selectedBatch = selectedBatch,
              guardianName = guardianName,
              guardianPhone = guardianPhone,
              consentAccepted = consentAccepted,
              academicYear = academicYear,
            )
          },
          onSubmitAdmission = {
              authProfile,
              studentName,
              fatherName,
              dateOfBirth,
              permanentAddress,
              presentAddress,
              mobileNumber,
              email,
              selectedCourse,
              selectedBatch,
              guardianName,
              guardianPhone,
              genderSelection,
              consentAccepted,
              academicYear,
            ->
            admissionViewModel.submitAdmission(
              authProfile = authProfile,
              studentName = studentName,
              fatherName = fatherName,
              dateOfBirth = dateOfBirth,
              permanentAddress = permanentAddress,
              presentAddress = presentAddress,
              mobileNumber = mobileNumber,
              email = email,
              selectedCourse = selectedCourse,
              selectedBatch = selectedBatch,
              guardianName = guardianName,
              guardianPhone = guardianPhone,
              genderSelection = genderSelection,
              consentAccepted = consentAccepted,
              academicYear = academicYear,
            )
          },
          onClearFeedback = { admissionViewModel.clearFeedback() },
          onOpenLogin = { navController.navigate(AcademyRoutes.LOGIN) },
          onBackClick = { navController.popBackStack() },
          onOpenCourses = { navigateToBottomTab(AcademyRoutes.COURSES) },
        )
      }

      composable(AcademyRoutes.LOGIN) {
        LoginScreen(
          connectionState = connectionState,
          authState = authState,
          isBusy = isAuthBusy,
          actionMessage = authActionMessage,
          onSignInEmail = { email, password, role ->
            authViewModel.signInWithEmail(email, password, role)
          },
          onSendPasswordReset = { email -> authViewModel.sendPasswordReset(email) },
          onClearMessage = { authViewModel.clearMessage() },
          onBackClick = { navController.popBackStack() },
          onAuthenticatedSuccess = {
            val destination =
              when (currentUserRole) {
                UserRole.SUPER_ADMIN -> AcademyRoutes.SUPER_ADMIN_PORTAL
                UserRole.ADMIN -> AcademyRoutes.ADMIN_PORTAL
                UserRole.FEMALE_TEACHER -> AcademyRoutes.TEACHER_PORTAL
                else -> AcademyRoutes.STUDENT_DASHBOARD
              }
            navController.navigate(destination) {
              launchSingleTop = true
            }
          },
          onPreviewDashboardUi = {
            navController.navigate(AcademyRoutes.STUDENT_DASHBOARD) {
              launchSingleTop = true
            }
          },
          onNavigateToRegister = {
            navController.navigate(AcademyRoutes.REGISTER) {
              launchSingleTop = true
            }
          },
          onOpenDiagnostics = {
            navController.navigate(AcademyRoutes.FIREBASE_DIAGNOSTICS)
          },
        )
      }

      composable(AcademyRoutes.REGISTER) {
        RegisterScreen(
          connectionState = connectionState,
          authState = authState,
          isBusy = isAuthBusy,
          actionMessage = authActionMessage,
          onRegisterStudent = { fullName, email, phone, password ->
            authViewModel.registerStudent(fullName, email, phone, password)
          },
          onClearMessage = { authViewModel.clearMessage() },
          onBackClick = { navController.popBackStack() },
          onAuthenticatedSuccess = {
            navController.navigate(AcademyRoutes.STUDENT_DASHBOARD) {
              launchSingleTop = true
            }
          },
          onPreviewDashboardUi = {
            navController.navigate(AcademyRoutes.STUDENT_DASHBOARD) {
              launchSingleTop = true
            }
          },
          onNavigateToLogin = {
            navController.navigate(AcademyRoutes.LOGIN) {
              launchSingleTop = true
            }
          },
          onOpenDiagnostics = {
            navController.navigate(AcademyRoutes.FIREBASE_DIAGNOSTICS)
          },
        )
      }

      composable(AcademyRoutes.STUDENT_DASHBOARD) {
        StudentDashboardScreen(
          unreadNotifications = unreadCount,
          authState = authState,
          studentApplications = studentApplications,
          portalState = studentPortalState,
          onSelectAcademicYear = { studentPortalViewModel.selectAcademicYear(it) },
          onSubmitHomeworkRecitation = { assignmentId, note, audioUrl, pickedName ->
            studentPortalViewModel.submitHomeworkRecitation(assignmentId, note, audioUrl, pickedName)
          },
          onSubmitFeePayment = { invoiceId, method, txId, last4, amount, month ->
            studentPortalViewModel.submitFeePayment(invoiceId, method, txId, last4, amount, month)
          },
          onDismissBanner = { studentPortalViewModel.clearActionBanner() },
          onBackClick = { navController.popBackStack() },
          onOpenNotifications = { navController.navigate(AcademyRoutes.NOTIFICATIONS) },
          onOpenCourses = { navigateToBottomTab(AcademyRoutes.COURSES) },
          onOpenResults = { navigateToBottomTab(AcademyRoutes.RESULTS) },
          onOpenChat = { navigateToBottomTab(AcademyRoutes.CHAT) },
          onOpenProfile = { navigateToBottomTab(AcademyRoutes.STUDENT_PROFILE) },
          onOpenAdmission = { navController.navigate(AcademyRoutes.admission()) },
          onOpenAdminAdmissions = { navController.navigate(AcademyRoutes.ADMIN_ADMISSIONS) },
          onOpenTeacherPortal = { navController.navigate(AcademyRoutes.TEACHER_PORTAL) },
          onOpenAdminPortal = { navController.navigate(AcademyRoutes.ADMIN_PORTAL) },
          onOpenSuperAdminPortal = { navController.navigate(AcademyRoutes.SUPER_ADMIN_PORTAL) },
        )
      }

      composable(AcademyRoutes.TEACHER_PORTAL) {
        TeacherPortalScreen(
          uiState = teacherPortalState,
          onSelectAcademicYear = { teacherPortalViewModel.selectAcademicYear(it) },
          onSelectStudent = { teacherPortalViewModel.selectStudent(it) },
          onSaveClassSchedule = { cId, cTitle, bId, bName, days, start, end, platform, url ->
            teacherPortalViewModel.saveClassSchedule(cId, cTitle, bId, bName, days, start, end, platform, url)
          },
          onRecordAttendance = { sUid, sName, schedId, cId, bId, dateKey, status, note ->
            teacherPortalViewModel.recordStudentAttendance(sUid, sName, schedId, cId, bId, dateKey, status, note)
          },
          onCreateHomework = { cId, bId, tEn, tBn, iEn, iBn, reqAudio, maxScore ->
            teacherPortalViewModel.createHomeworkAssignment(cId, bId, tEn, tBn, iEn, iBn, reqAudio, maxScore)
          },
          onSelectAssignmentForReview = { teacherPortalViewModel.selectAssignmentForReview(it) },
          onReviewAudioSubmission = { sub, score, maxScore, fbEn, fbBn, status ->
            teacherPortalViewModel.reviewAudioSubmission(sub, score, maxScore, fbEn, fbBn, status)
          },
          onLogQuranProgress = { sUid, cId, juz, surahNo, sEn, sBn, aFrom, aTo, cat, rate, tEn, tBn ->
            teacherPortalViewModel.logStudentQuranProgress(sUid, cId, juz, surahNo, sEn, sBn, aFrom, aTo, cat, rate, tEn, tBn)
          },
          onPublishExamResult = { exId, exEn, exBn, sUid, sName, cId, marks, total, remEn, remBn ->
            teacherPortalViewModel.publishStudentExamResult(exId, exEn, exBn, sUid, sName, cId, marks, total, remEn, remBn)
          },
          onPublishClassPost = { tEn, tBn, bEn, bBn, cat ->
            teacherPortalViewModel.publishTeacherClassPost(tEn, tBn, bEn, bBn, cat)
          },
          onSelectThread = { teacherPortalViewModel.selectThread(it) },
          onSendDirectMessage = { teacherPortalViewModel.sendDirectMessage(it) },
          onMarkNotificationRead = { teacherPortalViewModel.markNotificationRead(it) },
          onUpdateTeacherSettings = { name, phone ->
            teacherPortalViewModel.updateTeacherSettings(name, phone)
          },
          onDismissBanner = { teacherPortalViewModel.clearActionBanner() },
          onOpenLogin = { navController.navigate(AcademyRoutes.LOGIN) },
          onBackClick = { navController.popBackStack() },
        )
      }

      composable(AcademyRoutes.RESULTS) {
        ResultsScreen(
          unreadNotifications = unreadCount,
          portalState = studentPortalState,
          onOpenStudentDashboard = { navController.navigate(AcademyRoutes.STUDENT_DASHBOARD) },
          onOpenNotifications = { navController.navigate(AcademyRoutes.NOTIFICATIONS) },
        )
      }

      composable(AcademyRoutes.CHAT) {
        ChatScreen(
          unreadNotifications = unreadCount,
          portalState = studentPortalState,
          onSelectThread = { studentPortalViewModel.selectThread(it) },
          onSendDirectMessage = { studentPortalViewModel.sendDirectMessage(it) },
          onDismissBanner = { studentPortalViewModel.clearActionBanner() },
          onOpenNotifications = { navController.navigate(AcademyRoutes.NOTIFICATIONS) },
        )
      }

      composable(AcademyRoutes.STUDENT_PROFILE) {
        StudentProfileScreen(
          unreadNotifications = unreadCount,
          authState = authState,
          studentApplications = studentApplications,
          portalState = studentPortalState,
          onUpdateOwnProfile = { name, phone ->
            studentPortalViewModel.updateOwnContactPhone(name, phone)
          },
          onDismissBanner = { studentPortalViewModel.clearActionBanner() },
          onSignOut = { authViewModel.signOut() },
          onOpenDashboard = { navController.navigate(AcademyRoutes.STUDENT_DASHBOARD) },
          onOpenNotifications = { navController.navigate(AcademyRoutes.NOTIFICATIONS) },
          onOpenLogin = { navController.navigate(AcademyRoutes.LOGIN) },
          onOpenRegister = { navController.navigate(AcademyRoutes.REGISTER) },
          onOpenAdmission = { navController.navigate(AcademyRoutes.admission()) },
          onOpenAdminAdmissions = { navController.navigate(AcademyRoutes.ADMIN_ADMISSIONS) },
          onOpenTeacherPortal = { navController.navigate(AcademyRoutes.TEACHER_PORTAL) },
          onOpenAdminPortal = { navController.navigate(AcademyRoutes.ADMIN_PORTAL) },
          onOpenSuperAdminPortal = { navController.navigate(AcademyRoutes.SUPER_ADMIN_PORTAL) },
          onOpenDiagnostics = {
            navController.navigate(AcademyRoutes.FIREBASE_DIAGNOSTICS)
          },
        )
      }

      composable(AcademyRoutes.ADMIN_ADMISSIONS) {
        AdminAdmissionScreen(
          authState = authState,
          stats = adminSummaryStats,
          applications = filteredAdminAdmissions,
          searchQuery = adminSearchQuery,
          selectedStatusFilter = adminStatusFilter,
          isBusy = isAdmissionBusy,
          feedback = admissionFeedback,
          lastActivation = lastActivation,
          onSearchQueryChange = { admissionViewModel.updateAdminSearchQuery(it) },
          onStatusFilterChange = { admissionViewModel.updateAdminStatusFilter(it) },
          onMarkUnderReview = { reviewer, app, note ->
            admissionViewModel.markApplicationUnderReview(reviewer, app, note)
          },
          onApprove = { reviewer, app, note ->
            admissionViewModel.approveApplication(reviewer, app, note)
          },
          onReject = { reviewer, app, note ->
            admissionViewModel.rejectApplication(reviewer, app, note)
          },
          onClearFeedback = { admissionViewModel.clearFeedback() },
          onDismissActivationDialog = { admissionViewModel.clearActivationDialog() },
          onBackClick = { navController.popBackStack() },
        )
      }

      composable(AcademyRoutes.ADMIN_PORTAL) {
        AdminPortalScreen(
          uiState = adminPortalState,
          admissionStats = adminSummaryStats,
          onSelectAcademicYear = { adminPortalViewModel.selectAcademicYear(it) },
          onUpdateStudentSearch = { adminPortalViewModel.updateStudentSearchQuery(it) },
          onUpdateStudentActiveFilter = { adminPortalViewModel.updateStudentActiveFilter(it) },
          onSetStudentPage = { adminPortalViewModel.setStudentPage(it) },
          onSelectStudent = { adminPortalViewModel.selectStudent(it) },
          onUpdateStudentAssignment = { s, g, cId, cT, bId, bN, t, act ->
            adminPortalViewModel.updateStudentAssignmentAndStatus(s, g, cId, cT, bId, bN, t, act)
          },
          onSaveFemaleTeacher = { uid, n, nBn, em, ph, gen, qual, tr, bat, act ->
            adminPortalViewModel.saveFemaleTeacher(uid, n, nBn, em, ph, gen, qual, tr, bat, act)
          },
          onSaveCourseProgram = { tr, tEn, tBn, dur, fee, teach, sched, act ->
            adminPortalViewModel.saveCourseProgram(tr, tEn, tBn, dur, fee, teach, sched, act)
          },
          onSaveCourseBatch = { bId, bN, bBn, tr, teach, sched, url, cap, act ->
            adminPortalViewModel.saveCourseBatch(bId, bN, bBn, tr, teach, sched, url, cap, act)
          },
          onSaveClassSchedule = { cId, cT, bId, bN, teach, days, st, en, url ->
            adminPortalViewModel.saveClassSchedule(cId, cT, bId, bN, teach, days, st, en, url)
          },
          onCreateMonthlyInvoice = { stu, m, amt ->
            adminPortalViewModel.createMonthlyInvoice(stu, m, amt)
          },
          onVerifyManualPayment = { sub, dec, rem ->
            adminPortalViewModel.verifyManualPayment(sub, dec, rem)
          },
          onDismissVerifiedReceipt = { adminPortalViewModel.dismissVerifiedReceipt() },
          onSaveExaminationSchedule = { tEn, tBn, cId, bId, tot, pass, pub ->
            adminPortalViewModel.saveExaminationSchedule(tEn, tBn, cId, bId, tot, pass, pub)
          },
          onPublishExamResult = { exEn, exBn, stu, marks, tot, rem ->
            adminPortalViewModel.publishStudentExamResult(exEn, exBn, stu, marks, tot, rem)
          },
          onIssueCertificate = { stu, cEn, cBn, gEn, gBn ->
            adminPortalViewModel.issueOfficialCertificate(stu, cEn, cBn, gEn, gBn)
          },
          onPublishNotice = { tEn, tBn, mEn, mBn, aud ->
            adminPortalViewModel.publishNotice(tEn, tBn, mEn, mBn, aud)
          },
          onPublishNewsPost = { tEn, tBn, bEn, bBn ->
            adminPortalViewModel.publishNewsFeedPost(tEn, tBn, bEn, bBn)
          },
          onSelectPostForModeration = { adminPortalViewModel.selectPostForModeration(it) },
          onDeleteFeedComment = { pId, cId -> adminPortalViewModel.moderateDeleteComment(pId, cId) },
          onSelectThread = { adminPortalViewModel.selectThread(it) },
          onSendThreadReply = { adminPortalViewModel.sendMessageToSelectedThread(it) },
          onSendNotification = { rUid, t, bEn, bBn ->
            adminPortalViewModel.sendTargetedNotification(rUid, t, bEn, bBn)
          },
          onOpenAdminAdmissions = { navController.navigate(AcademyRoutes.ADMIN_ADMISSIONS) },
          onOpenSuperAdminPortal = { navController.navigate(AcademyRoutes.SUPER_ADMIN_PORTAL) },
          onOpenLogin = { navController.navigate(AcademyRoutes.LOGIN) },
          onDismissBanner = { adminPortalViewModel.clearActionBanner() },
          onBackClick = { navController.popBackStack() },
        )
      }

      composable(AcademyRoutes.SUPER_ADMIN_PORTAL) {
        SuperAdminPortalScreen(
          uiState = superAdminPortalState,
          onSelectAcademicYear = { superAdminPortalViewModel.selectAcademicYear(it) },
          onSetAuditSecurityFilter = { superAdminPortalViewModel.setAuditSecurityFilter(it) },
          onSaveAdminAccount = { uid, n, nBn, em, role, perms, st ->
            superAdminPortalViewModel.saveAdminAccount(uid, n, nBn, em, role, perms, st)
          },
          onUpdateAdminStatus = { target, st ->
            superAdminPortalViewModel.updateAdminAccountStatus(target, st)
          },
          onSaveAcademySettings = { nEn, nBn, actY, sY, eY, bk, ng, pEn, pBn, fem, adm, lock ->
            superAdminPortalViewModel.saveAcademySettings(nEn, nBn, actY, sY, eY, bk, ng, pEn, pBn, fem, adm, lock)
          },
          onBuildBackupJson = { superAdminPortalViewModel.buildSanitizedBackupExportJson() },
          onNotifyBackupSaved = { superAdminPortalViewModel.notifyBackupExportSaved(it) },
          onOpenAdminPortal = { navController.navigate(AcademyRoutes.ADMIN_PORTAL) },
          onOpenLogin = { navController.navigate(AcademyRoutes.LOGIN) },
          onDismissBanner = { superAdminPortalViewModel.clearActionBanner() },
          onBackClick = { navController.popBackStack() },
        )
      }

      composable(AcademyRoutes.NOTIFICATIONS) {
        NotificationsScreen(
          notices = notices,
          liveNotifications = studentPortalState.notifications,
          isSignedIn = studentPortalState.isSignedIn,
          notificationError = studentPortalState.sectionErrors["notifications"],
          onMarkLiveNotificationRead = { studentPortalViewModel.markNotificationRead(it) },
          onMarkAllRead = { notices = notices.map { it.copy(isUnread = false) } },
          onToggleNoticeRead = { id ->
            notices =
              notices.map { item ->
                if (item.id == id) item.copy(isUnread = !item.isUnread) else item
              }
          },
          onBackClick = { navController.popBackStack() },
        )
      }

      composable(AcademyRoutes.FIREBASE_DIAGNOSTICS) {
        FirebaseDiagnosticsScreen(
          connectionState = connectionState,
          onRefreshStatus = { authViewModel.refreshConnectionStatus() },
          onBackClick = { navController.popBackStack() },
        )
      }
    }

    AnimatedVisibility(
      visible = showFloatingBottomBar,
      enter = slideInVertically(tween(240)) { it } + fadeIn(tween(220)),
      exit = slideOutVertically(tween(180)) { it } + fadeOut(tween(160)),
      modifier = Modifier.align(Alignment.BottomCenter),
    ) {
      FloatingBottomNavBar(
        currentRoute = currentRoute,
        onTabSelected = { tab -> navigateToBottomTab(tab.route) },
      )
    }
  }
}

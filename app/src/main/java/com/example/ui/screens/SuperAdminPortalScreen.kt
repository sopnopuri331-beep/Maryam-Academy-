package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AdminAccountStatus
import com.example.model.AdminPermission
import com.example.model.AdminRoleProfile
import com.example.model.AuditSeverity
import com.example.model.UserRole
import com.example.ui.components.AcademicYearSelectorRow
import com.example.ui.components.AcademyTopHeader
import com.example.ui.components.ColorfulGradientButton
import com.example.ui.components.FloralBorderCard
import com.example.ui.components.IslamicFloralBackdrop
import com.example.ui.components.PortalFeedbackBannerCard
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
import com.example.ui.viewmodel.SuperAdminUiState

@Composable
fun SuperAdminPortalScreen(
  uiState: SuperAdminUiState,
  onSelectAcademicYear: (Int) -> Unit,
  onSetAuditSecurityFilter: (Boolean) -> Unit,
  onSaveAdminAccount: (String, String, String, String, UserRole, List<String>, AdminAccountStatus) -> Unit,
  onUpdateAdminStatus: (AdminRoleProfile, AdminAccountStatus) -> Unit,
  onSaveAcademySettings: (String, String, Int, Int, Int, String, String, String, String, Boolean, Boolean, Boolean) -> Unit,
  onBuildBackupJson: () -> String?,
  onNotifyBackupSaved: (Boolean) -> Unit,
  onOpenAdminPortal: () -> Unit,
  onOpenLogin: () -> Unit,
  onDismissBanner: () -> Unit,
  onBackClick: () -> Unit,
) {
  var selectedTab by remember { mutableIntStateOf(0) }
  var pendingExportJson by remember { mutableStateOf<String?>(null) }
  val context = LocalContext.current

  val exportLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
      val payload = pendingExportJson
      pendingExportJson = null
      if (uri == null || payload == null) {
        onNotifyBackupSaved(false)
        return@rememberLauncherForActivityResult
      }
      val wrote =
        runCatching {
          context.contentResolver.openOutputStream(uri)?.use { stream ->
            stream.write(payload.toByteArray(Charsets.UTF_8))
          }
          true
        }.getOrDefault(false)
      onNotifyBackupSaved(wrote)
    }

  val tabs =
    listOf(
      "Overview" to "সংক্ষিপ্ত",
      "Admins & Roles" to "অ্যাডমিন ও রোল",
      "Settings & 2026–50" to "সেটিংস ও শিক্ষাবর্ষ",
      "Audit & Security" to "অডিট ও নিরাপত্তা",
      "Backup & Export" to "ব্যাকআপ ও এক্সপোর্ট",
    )

  IslamicFloralBackdrop(showFloralFrame = true) {
    Column(modifier = Modifier.fillMaxSize()) {
      AcademyTopHeader(
        title = "Super Admin Console",
        subtitle = "সুপার অ্যাডমিন নিয়ন্ত্রণ কক্ষ • Root Governance",
        onBackClick = onBackClick,
        gradientColors = listOf(VibrantRed, ElectricViolet, SkyRoyalBlue),
      )

      Column(
        modifier =
          Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        if (!uiState.isAuthorizedSuperAdmin) {
          FloralBorderCard(
            modifier = Modifier.fillMaxWidth().testTag("super_admin_access_denied"),
            borderColors = listOf(VibrantRed, ElectricViolet),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Rounded.Lock, contentDescription = null, tint = VibrantRed)
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Super Admin Clearance Required",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = VibrantRed,
              )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text =
                uiState.authDeniedReason
                  ?: "Only the verified Super Admin account can manage Admin accounts, academy-wide settings, audit logs, and backups.",
              style = MaterialTheme.typography.bodyMedium,
              color = InkPrimary,
            )
            Text(
              text = "শুধুমাত্র অনুমোদিত সুপার অ্যাডমিন অ্যাকাউন্ট থেকে এই প্যানেল ব্যবহারযোগ্য।",
              fontFamily = BengaliFontFamily,
              fontSize = 12.sp,
              color = InkSecondary,
            )
            Spacer(modifier = Modifier.height(12.dp))
            ColorfulGradientButton(
              text = "Sign In As Super Admin",
              onClick = onOpenLogin,
              testTag = "super_admin_login_button",
              gradientColors = listOf(VibrantRed, ElectricViolet),
              modifier = Modifier.fillMaxWidth(),
            )
          }
          return@Column
        }

        PortalFeedbackBannerCard(
          banner = uiState.actionBanner,
          onDismiss = onDismissBanner,
        )

        ColorfulGradientButton(
          text = "Open Admin Management Portal",
          onClick = onOpenAdminPortal,
          testTag = "super_admin_open_admin_portal",
          gradientColors = listOf(SkyRoyalBlue, ElectricViolet),
          leadingIcon = { Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = PureWhite) },
          modifier = Modifier.fillMaxWidth(),
        )

        AcademicYearSelectorRow(
          selectedYear = uiState.selectedAcademicYear,
          onYearSelected = onSelectAcademicYear,
        )

        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          val palette = listOf(VibrantRed, ElectricViolet, BrightGreen, SkyRoyalBlue, SunsetOrange)
          tabs.forEachIndexed { idx, (labelEn, labelBn) ->
            val accent = palette[idx % palette.size]
            val selected = selectedTab == idx
            Surface(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(18.dp))
                  .clickable { selectedTab = idx }
                  .testTag("super_admin_tab_$idx"),
              shape = RoundedCornerShape(18.dp),
              color = if (selected) accent else PureWhite,
              border = BorderStroke(1.2.dp, if (selected) accent else BorderSoft),
            ) {
              Column(
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Text(
                  text = labelEn,
                  color = if (selected) PureWhite else InkPrimary,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = labelBn,
                  fontFamily = BengaliFontFamily,
                  fontSize = 10.5.sp,
                  color = if (selected) PureWhite.copy(alpha = 0.9f) else InkSecondary,
                )
              }
            }
          }
        }

        when (selectedTab) {
          0 -> SuperAdminOverviewSection(uiState = uiState)
          1 ->
            SuperAdminAccountsSection(
              uiState = uiState,
              onSaveAdminAccount = onSaveAdminAccount,
              onUpdateAdminStatus = onUpdateAdminStatus,
            )
          2 ->
            SuperAdminSettingsSection(
              uiState = uiState,
              onSaveAcademySettings = onSaveAcademySettings,
            )
          3 ->
            SuperAdminAuditSection(
              uiState = uiState,
              onSetSecurityFilter = onSetAuditSecurityFilter,
            )
          4 ->
            SuperAdminBackupSection(
              uiState = uiState,
              onTriggerExport = {
                val json = onBuildBackupJson()
                if (json != null) {
                  pendingExportJson = json
                  exportLauncher.launch("maryam_academy_backup_${uiState.selectedAcademicYear}.json")
                }
              },
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
      }
    }
  }
}

@Composable
private fun SuperAdminOverviewSection(uiState: SuperAdminUiState) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    FloralBorderCard(
      modifier = Modifier.fillMaxWidth().testTag("super_admin_overview_card"),
      borderColors = listOf(VibrantRed, ElectricViolet, SkyRoyalBlue),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.Security, contentDescription = null, tint = VibrantRed)
        Spacer(modifier = Modifier.width(8.dp))
        Column {
          Text(
            text = "Academy-Wide Governance (${uiState.selectedAcademicYear})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
          )
          Text(
            text = "সুপার অ্যাডমিন নিয়ন্ত্রণ ও নিরাপত্তা সুরক্ষা",
            fontFamily = BengaliFontFamily,
            fontSize = 11.5.sp,
            color = InkSecondary,
          )
        }
      }
      Spacer(modifier = Modifier.height(10.dp))
      Text("• Female Students: ${uiState.students.size} | Female Teachers: ${uiState.teachers.size}", style = MaterialTheme.typography.bodySmall, color = InkPrimary)
      Text("• Admins Active: ${uiState.activeAdminCount} | Suspended: ${uiState.suspendedAdminCount}", style = MaterialTheme.typography.bodySmall, color = InkPrimary)
      Text("• Courses: ${uiState.courses.size} | Batches: ${uiState.batches.size} | Certificates: ${uiState.certificates.size}", style = MaterialTheme.typography.bodySmall, color = InkPrimary)
      Text("• Invoices: ${uiState.invoices.size} | bKash/Nagad Queue: ${uiState.payments.size}", style = MaterialTheme.typography.bodySmall, color = InkPrimary)
      Text("• Audit Events: ${uiState.auditLogs.size} | Super Admin Lock: ${if (uiState.academySettings.superAdminLockEnabled) "Enabled" else "Off"}", style = MaterialTheme.typography.bodySmall, color = BrightGreen, fontWeight = FontWeight.Bold)
    }
    PortalSectionStateBox(
      isLoading = uiState.isLoading && uiState.adminAccounts.isEmpty(),
      errorMessage = uiState.sectionErrors["admins"] ?: uiState.sectionErrors["settings"],
      isEmpty = false,
      emptyTitleEn = "",
      emptyTitleBn = "",
    )
  }
}

@Composable
private fun SuperAdminAccountsSection(
  uiState: SuperAdminUiState,
  onSaveAdminAccount: (String, String, String, String, UserRole, List<String>, AdminAccountStatus) -> Unit,
  onUpdateAdminStatus: (AdminRoleProfile, AdminAccountStatus) -> Unit,
) {
  var targetUid by remember { mutableStateOf("") }
  var fullName by remember { mutableStateOf("") }
  var fullNameBn by remember { mutableStateOf("") }
  var email by remember { mutableStateOf("") }
  var targetRole by remember { mutableStateOf(UserRole.ADMIN) }
  var status by remember { mutableStateOf(AdminAccountStatus.ACTIVE) }
  var selectedPermissions by remember { mutableStateOf(AdminPermission.defaultAdminPermissions.toSet()) }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    FloralBorderCard(
      modifier = Modifier.fillMaxWidth(),
      borderColors = listOf(ElectricViolet, VibrantRed),
    ) {
      Text(
        text = "Create or Update Admin Role & Permissions",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = InkPrimary,
      )
      Text(
        text = "শুধুমাত্র সুপার অ্যাডমিন অ্যাডমিন অ্যাকাউন্ট তৈরি/স্থগিত/অধিকার পরিবর্তন করতে পারবেন।",
        fontFamily = BengaliFontFamily,
        fontSize = 11.5.sp,
        color = VibrantRed,
      )
      Spacer(modifier = Modifier.height(8.dp))
      OutlinedTextField(value = targetUid, onValueChange = { targetUid = it }, label = { Text("Target Firebase Auth UID") }, modifier = Modifier.fillMaxWidth().testTag("super_admin_target_uid_input"))
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Admin Name (EN)") }, modifier = Modifier.fillMaxWidth())
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(value = fullNameBn, onValueChange = { fullNameBn = it }, label = { Text("অ্যাডমিনের নাম (বাংলা)") }, modifier = Modifier.fillMaxWidth())
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Official Email") }, modifier = Modifier.fillMaxWidth())

      Spacer(modifier = Modifier.height(8.dp))
      Text("Assigned Role:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterPill("Admin", targetRole == UserRole.ADMIN, SkyRoyalBlue) { targetRole = UserRole.ADMIN }
        FilterPill("Super Admin", targetRole == UserRole.SUPER_ADMIN, VibrantRed) { targetRole = UserRole.SUPER_ADMIN }
      }

      Spacer(modifier = Modifier.height(8.dp))
      Text("Account Status:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AdminAccountStatus.entries.forEach { st ->
          FilterPill(st.labelEn, status == st, BrightGreen) { status = st }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))
      Text("Granular Admin Permissions:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        AdminPermission.entries.forEach { perm ->
          val enabled = perm.key in selectedPermissions
          FilterPill(perm.labelEn, enabled, ElectricViolet) {
            selectedPermissions =
              if (enabled) selectedPermissions - perm.key
              else selectedPermissions + perm.key
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))
      ColorfulGradientButton(
        text = "Save Admin Role & Permissions",
        onClick = {
          onSaveAdminAccount(
            targetUid,
            fullName,
            fullNameBn,
            email,
            targetRole,
            selectedPermissions.toList(),
            status,
          )
        },
        enabled = !uiState.isSubmitting,
        testTag = "super_admin_save_admin_button",
        gradientColors = listOf(ElectricViolet, VibrantRed),
        modifier = Modifier.fillMaxWidth(),
      )
    }

    FloralBorderCard(
      modifier = Modifier.fillMaxWidth(),
      borderColors = listOf(SkyRoyalBlue, RoyalPurple),
    ) {
      Text(
        text = "Registered Admin Accounts (${uiState.adminAccounts.size})",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = InkPrimary,
      )
      Spacer(modifier = Modifier.height(8.dp))
      PortalSectionStateBox(
        isLoading = uiState.isLoading && uiState.adminAccounts.isEmpty(),
        errorMessage = uiState.sectionErrors["admins"],
        isEmpty = uiState.adminAccounts.isEmpty(),
        emptyTitleEn = "No admin role records loaded from Firestore yet.",
        emptyTitleBn = "এখনও কোনো অ্যাডমিন অ্যাকাউন্ট লোড হয়নি।",
        accentColor = SkyRoyalBlue,
      )
      uiState.adminAccounts.forEach { admin ->
        val st = admin.resolvedAccountStatus()
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = ElectricViolet.copy(alpha = 0.08f),
          border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.3f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("${admin.fullName} (${admin.role})", fontWeight = FontWeight.Bold, color = InkPrimary)
              Text(st.labelEn, color = if (st == AdminAccountStatus.ACTIVE) BrightGreen else VibrantRed, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
            }
            Text("${admin.email} • Permissions: ${admin.permissionsScope.size}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              FilterPill("Load", false, SkyRoyalBlue) {
                targetUid = admin.uid
                fullName = admin.fullName
                fullNameBn = admin.fullNameBn
                email = admin.email
                targetRole = admin.resolvedAdminRole() ?: UserRole.ADMIN
                status = st
                selectedPermissions = admin.permissionsScope.toSet()
              }
              FilterPill("Activate", st == AdminAccountStatus.ACTIVE, BrightGreen) {
                onUpdateAdminStatus(admin, AdminAccountStatus.ACTIVE)
              }
              FilterPill("Suspend", st == AdminAccountStatus.SUSPENDED, SunsetOrange) {
                onUpdateAdminStatus(admin, AdminAccountStatus.SUSPENDED)
              }
              FilterPill("Deactivate", st == AdminAccountStatus.DEACTIVATED, VibrantRed) {
                onUpdateAdminStatus(admin, AdminAccountStatus.DEACTIVATED)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SuperAdminSettingsSection(
  uiState: SuperAdminUiState,
  onSaveAcademySettings: (String, String, Int, Int, Int, String, String, String, String, Boolean, Boolean, Boolean) -> Unit,
) {
  val s = uiState.academySettings
  var nameEn by remember(s.academyNameEn) { mutableStateOf(s.academyNameEn) }
  var nameBn by remember(s.academyNameBn) { mutableStateOf(s.academyNameBn) }
  var activeYear by remember(s.activeAcademicYear) { mutableStateOf(s.activeAcademicYear.toString()) }
  var startYear by remember(s.enabledAcademicYears) {
    mutableStateOf((s.enabledAcademicYears.minOrNull() ?: 2026).toString())
  }
  var endYear by remember(s.enabledAcademicYears) {
    mutableStateOf((s.enabledAcademicYears.maxOrNull() ?: 2050).toString())
  }
  var bkashNumber by remember(s.bkashMerchantNumber) { mutableStateOf(s.bkashMerchantNumber) }
  var nagadNumber by remember(s.nagadMerchantNumber) { mutableStateOf(s.nagadMerchantNumber) }
  var payInstEn by remember(s.paymentInstructionsEn) { mutableStateOf(s.paymentInstructionsEn) }
  var payInstBn by remember(s.paymentInstructionsBn) { mutableStateOf(s.paymentInstructionsBn) }
  var femaleOnly by remember(s.femaleOnlyPolicyEnforced) { mutableStateOf(s.femaleOnlyPolicyEnforced) }
  var admissionsOpen by remember(s.admissionsOpen) { mutableStateOf(s.admissionsOpen) }
  var superAdminLock by remember(s.superAdminLockEnabled) { mutableStateOf(s.superAdminLockEnabled) }

  FloralBorderCard(
    modifier = Modifier.fillMaxWidth(),
    borderColors = listOf(BrightGreen, AquaCyan, SkyRoyalBlue),
  ) {
    Text(
      text = "Academy-Wide Settings, bKash/Nagad & 2026–2050 Years",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = InkPrimary,
    )
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(value = nameEn, onValueChange = { nameEn = it }, label = { Text("Academy Name (EN)") }, modifier = Modifier.fillMaxWidth())
    Spacer(modifier = Modifier.height(6.dp))
    OutlinedTextField(value = nameBn, onValueChange = { nameBn = it }, label = { Text("একাডেমির নাম (বাংলা)") }, modifier = Modifier.fillMaxWidth())
    Spacer(modifier = Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      OutlinedTextField(
        value = activeYear,
        onValueChange = { activeYear = it },
        label = { Text("Active Year") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.weight(1f),
      )
      OutlinedTextField(
        value = startYear,
        onValueChange = { startYear = it },
        label = { Text("Start (2026)") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.weight(1f),
      )
      OutlinedTextField(
        value = endYear,
        onValueChange = { endYear = it },
        label = { Text("End (2050)") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.weight(1f),
      )
    }
    Spacer(modifier = Modifier.height(6.dp))
    OutlinedTextField(
      value = bkashNumber,
      onValueChange = { bkashNumber = it },
      label = { Text("Official bKash Number (01XXXXXXXXX)") },
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
      modifier = Modifier.fillMaxWidth().testTag("super_admin_bkash_input"),
    )
    Spacer(modifier = Modifier.height(6.dp))
    OutlinedTextField(
      value = nagadNumber,
      onValueChange = { nagadNumber = it },
      label = { Text("Official Nagad Number (01XXXXXXXXX)") },
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
      modifier = Modifier.fillMaxWidth().testTag("super_admin_nagad_input"),
    )
    Spacer(modifier = Modifier.height(6.dp))
    OutlinedTextField(value = payInstEn, onValueChange = { payInstEn = it }, label = { Text("Payment Instructions (EN)") }, modifier = Modifier.fillMaxWidth())
    Spacer(modifier = Modifier.height(6.dp))
    OutlinedTextField(value = payInstBn, onValueChange = { payInstBn = it }, label = { Text("পেমেন্ট নির্দেশনা (বাংলা)") }, modifier = Modifier.fillMaxWidth())

    Spacer(modifier = Modifier.height(8.dp))
    SettingToggleRow("Enforce Female-Only Student & Teacher Policy", femaleOnly) { femaleOnly = it }
    SettingToggleRow("Online Admissions Open", admissionsOpen) { admissionsOpen = it }
    SettingToggleRow("Super Admin Account Protection Lock", superAdminLock) { superAdminLock = it }

    Spacer(modifier = Modifier.height(10.dp))
    ColorfulGradientButton(
      text = "Save Global Academy Settings",
      onClick = {
        onSaveAcademySettings(
          nameEn,
          nameBn,
          activeYear.toIntOrNull() ?: 2026,
          startYear.toIntOrNull() ?: 2026,
          endYear.toIntOrNull() ?: 2050,
          bkashNumber,
          nagadNumber,
          payInstEn,
          payInstBn,
          femaleOnly,
          admissionsOpen,
          superAdminLock,
        )
      },
      enabled = !uiState.isSubmitting,
      testTag = "super_admin_save_settings_button",
      gradientColors = listOf(BrightGreen, SkyRoyalBlue),
      modifier = Modifier.fillMaxWidth(),
    )
  }
}

@Composable
private fun SuperAdminAuditSection(
  uiState: SuperAdminUiState,
  onSetSecurityFilter: (Boolean) -> Unit,
) {
  FloralBorderCard(
    modifier = Modifier.fillMaxWidth(),
    borderColors = listOf(SkyRoyalBlue, VibrantRed),
  ) {
    Text(
      text = "System Audit Logs (${uiState.visibleAuditLogs.size})",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = InkPrimary,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      FilterPill("All Logs", !uiState.showSecurityEventsOnly, SkyRoyalBlue) { onSetSecurityFilter(false) }
      FilterPill("Security Events", uiState.showSecurityEventsOnly, VibrantRed) { onSetSecurityFilter(true) }
    }
    Spacer(modifier = Modifier.height(8.dp))
    PortalSectionStateBox(
      isLoading = uiState.isLoading && uiState.visibleAuditLogs.isEmpty(),
      errorMessage = uiState.sectionErrors["audit"],
      isEmpty = uiState.visibleAuditLogs.isEmpty(),
      emptyTitleEn = "No audit logs recorded for this filter.",
      emptyTitleBn = "এই ফিল্টারে কোনো অডিট লগ পাওয়া যায়নি।",
      accentColor = SkyRoyalBlue,
    )
    uiState.visibleAuditLogs.take(30).forEach { log ->
      val color =
        when (log.resolvedSeverity()) {
          AuditSeverity.SECURITY -> VibrantRed
          AuditSeverity.WARNING -> SunsetOrange
          AuditSeverity.INFO -> SkyRoyalBlue
        }
      Spacer(modifier = Modifier.height(8.dp))
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = color.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(10.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("${log.actionType} • ${log.targetCollection}", fontWeight = FontWeight.ExtraBold, color = color, style = MaterialTheme.typography.labelSmall)
            Text(log.actorRole, style = MaterialTheme.typography.labelSmall, color = InkSecondary)
          }
          Text(log.summaryEn, style = MaterialTheme.typography.bodySmall, color = InkPrimary)
          if (log.summaryBn.isNotBlank()) {
            Text(log.summaryBn, fontFamily = BengaliFontFamily, fontSize = 11.sp, color = InkSecondary)
          }
        }
      }
    }
  }
}

@Composable
private fun SuperAdminBackupSection(
  uiState: SuperAdminUiState,
  onTriggerExport: () -> Unit,
) {
  FloralBorderCard(
    modifier = Modifier.fillMaxWidth(),
    borderColors = listOf(SunsetOrange, BlossomPink, ElectricViolet),
  ) {
    Text(
      text = "Sanitized Academy Backup & Export",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = InkPrimary,
    )
    Text(
      text = "নিরাপদ JSON ব্যাকআপ এক্সপোর্ট (পাসওয়ার্ড বা গোপন কী অন্তর্ভুক্ত নয়)",
      fontFamily = BengaliFontFamily,
      fontSize = 11.5.sp,
      color = InkSecondary,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = "Snapshot includes currently authorized data for ${uiState.selectedAcademicYear}: ${uiState.students.size} students, ${uiState.teachers.size} female teachers, ${uiState.adminAccounts.size} admins, ${uiState.certificates.size} certificates.",
      style = MaterialTheme.typography.bodySmall,
      color = InkPrimary,
    )
    uiState.lastBackupSummary?.let { summary ->
      Spacer(modifier = Modifier.height(6.dp))
      Text(summary, color = BrightGreen, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
    }
    Spacer(modifier = Modifier.height(10.dp))
    ColorfulGradientButton(
      text = "Export Sanitized JSON Backup",
      onClick = onTriggerExport,
      testTag = "super_admin_export_backup_button",
      gradientColors = listOf(SunsetOrange, VibrantRed),
      leadingIcon = { Icon(Icons.Rounded.Download, contentDescription = null, tint = PureWhite) },
      modifier = Modifier.fillMaxWidth(),
    )
  }
}

@Composable
private fun SettingToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = InkPrimary, modifier = Modifier.weight(1f))
    Switch(checked = checked, onCheckedChange = onCheckedChange, colors = SwitchDefaults.colors(checkedTrackColor = BrightGreen))
  }
}

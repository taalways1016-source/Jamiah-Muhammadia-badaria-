package com.example.ui.screens.welcome

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.auth.AuthManager
import com.example.data.model.InstituteSettings
import com.example.data.model.Student
import com.example.ui.components.DrawerBrandHeader
import com.example.ui.components.DrawerSectionLabel
import com.example.ui.components.DrawerThemeToggleRow
import com.example.ui.components.ErrorNoticeCard
import com.example.ui.components.GoogleSignInActionButton
import com.example.ui.components.InstituteHeroBanner
import com.example.ui.components.OfficialInstituteLogo
import com.example.ui.components.OutlineBlueButton
import com.example.ui.components.PrimaryBlueButton
import com.example.ui.components.SectionCard
import com.example.ui.components.StatusPill
import com.example.ui.components.ThemeToggleIconButton
import com.example.ui.theme.BlueSemantic
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.StatusAbsent
import com.example.ui.theme.StatusAbsentBg
import com.example.ui.theme.StatusPresent
import com.example.ui.theme.StatusPresentBg
import com.example.ui.viewmodel.PortalLoginMode
import kotlinx.coroutines.launch

@Composable
fun SplashScreen() {
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OfficialInstituteLogo(
                    size = 180.dp,
                    cornerRadius = 28.dp,
                    showBorder = true,
                    modifier = Modifier.testTag("splash_institute_logo")
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Jamiah Muhammadia Badaria",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Ilm • Amal • Islah",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))
                CircularProgressIndicator(
                    modifier = Modifier.size(28.dp),
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = 2.5.dp
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WelcomeScreen(
    settings: InstituteSettings,
    onOpenPublicResultPortal: () -> Unit,
    onAuthSuccess: () -> Unit,
    portalLoginMode: PortalLoginMode = PortalLoginMode.STUDENT,
    onSelectLoginMode: (PortalLoginMode) -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    var authError by remember { mutableStateOf<String?>(null) }
    var selectedPortalTab by rememberSaveable {
        mutableIntStateOf(if (portalLoginMode == PortalLoginMode.ADMIN) 1 else 0)
    }

    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    val instituteTitle = settings.instituteName.ifBlank { "Jamiah Muhammadia Badaria" }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface,
                windowInsets = WindowInsets.safeDrawing
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 16.dp)
                ) {
                    DrawerBrandHeader(
                        title = instituteTitle,
                        subtitle = settings.tagline.ifBlank { "Center for Islamic & Modern Academic Excellence" },
                        roleBadge = "Institute Portal"
                    )
                    Spacer(Modifier.height(8.dp))
                    DrawerSectionLabel("Portals & Navigation")
                    NavigationDrawerItem(
                        label = { Text("Student Portal Login") },
                        selected = selectedPortalTab == 0,
                        onClick = {
                            selectedPortalTab = 0
                            authError = null
                            onSelectLoginMode(PortalLoginMode.STUDENT)
                            scope.launch { drawerState.close() }
                        },
                        icon = { Icon(Icons.Default.School, contentDescription = null) },
                        modifier = Modifier
                            .padding(NavigationDrawerItemDefaults.ItemPadding)
                            .testTag("welcome_drawer_student_login")
                    )
                    NavigationDrawerItem(
                        label = { Text("Administrator Login") },
                        selected = selectedPortalTab == 1,
                        onClick = {
                            selectedPortalTab = 1
                            authError = null
                            onSelectLoginMode(PortalLoginMode.ADMIN)
                            scope.launch { drawerState.close() }
                        },
                        icon = { Icon(Icons.Default.AdminPanelSettings, contentDescription = null) },
                        modifier = Modifier
                            .padding(NavigationDrawerItemDefaults.ItemPadding)
                            .testTag("welcome_drawer_admin_login")
                    )
                    NavigationDrawerItem(
                        label = { Text("Public Online Result Portal") },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onOpenPublicResultPortal()
                        },
                        icon = { Icon(Icons.Default.Public, contentDescription = null) },
                        modifier = Modifier
                            .padding(NavigationDrawerItemDefaults.ItemPadding)
                            .testTag("welcome_drawer_public_portal")
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    DrawerSectionLabel("Appearance")
                    DrawerThemeToggleRow()
                }
            }
        }
    ) {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OfficialInstituteLogo(size = 32.dp, cornerRadius = 8.dp)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = instituteTitle,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = { scope.launch { drawerState.open() } },
                            modifier = Modifier.testTag("welcome_hamburger_menu_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Open navigation menu"
                            )
                        }
                    },
                    actions = {
                        ThemeToggleIconButton(testTag = "welcome_theme_toggle_button")
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                InstituteHeroBanner(
                    title = settings.instituteName.ifBlank { "Jamiah Muhammadia Badaria" },
                    subtitle = settings.tagline.ifBlank { "Center for Islamic & Modern Academic Excellence" },
                    badgeText = "Academic Year ${settings.academicYear.ifBlank { "2026-2027" }}",
                    trailingContent = {
                        OfficialInstituteLogo(
                            size = 54.dp,
                            cornerRadius = 14.dp,
                            modifier = Modifier.testTag("welcome_hero_logo")
                        )
                    }
                )

                // Sign-In Portal Card with Student & Admin Login modes
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OfficialInstituteLogo(
                            size = 56.dp,
                            cornerRadius = 14.dp,
                            modifier = Modifier.testTag("welcome_portal_logo")
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (selectedPortalTab == 0) "Student Portal Login" else "Administrator Login",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "Connected automatically to Institute Cloud",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    TabRow(
                        selectedTabIndex = selectedPortalTab,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        contentColor = MaterialTheme.colorScheme.primary,
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedPortalTab]),
                                color = PrimaryBlue
                            )
                        },
                        modifier = Modifier.clip(RoundedCornerShape(12.dp))
                    ) {
                        Tab(
                            selected = selectedPortalTab == 0,
                            onClick = {
                                selectedPortalTab = 0
                                authError = null
                                onSelectLoginMode(PortalLoginMode.STUDENT)
                            },
                            modifier = Modifier.testTag("welcome_student_tab"),
                            text = { Text("Student Login") },
                            icon = { Icon(Icons.Default.School, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                        Tab(
                            selected = selectedPortalTab == 1,
                            onClick = {
                                selectedPortalTab = 1
                                authError = null
                                onSelectLoginMode(PortalLoginMode.ADMIN)
                            },
                            modifier = Modifier.testTag("welcome_admin_tab"),
                            text = { Text("Admin Login") },
                            icon = { Icon(Icons.Default.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    if (selectedPortalTab == 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PortalFeatureChip(
                                icon = Icons.Default.VerifiedUser,
                                title = "Private Profile",
                                desc = "Your records only",
                                modifier = Modifier.weight(1f)
                            )
                            PortalFeatureChip(
                                icon = Icons.Default.School,
                                title = "Live Sync",
                                desc = "Attendance, Fees & Marks",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PortalFeatureChip(
                                icon = Icons.Default.AdminPanelSettings,
                                title = "Server Verified",
                                desc = "Strict Firebase RBAC",
                                modifier = Modifier.weight(1f)
                            )
                            PortalFeatureChip(
                                icon = Icons.Default.Lock,
                                title = "Protected Access",
                                desc = "Authorized Admin Only",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    if (authError != null) {
                        ErrorNoticeCard(message = authError!!)
                        Spacer(Modifier.height(12.dp))
                    }

                    if (selectedPortalTab == 0) {
                        GoogleSignInActionButton(
                            label = "Student Sign in with Google",
                            testTag = "student_google_sign_in_button",
                            onAuthSuccess = {
                                onSelectLoginMode(PortalLoginMode.STUDENT)
                                authError = null
                                onAuthSuccess()
                            },
                            onAuthError = { err ->
                                authError = err
                            }
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Sign in with Google, then enter your assigned Username, Roll Number, and Access Code to link your personal student portal.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        GoogleSignInActionButton(
                            label = "Administrator Sign in with Google",
                            testTag = "admin_google_sign_in_button",
                            onAuthSuccess = {
                                onSelectLoginMode(PortalLoginMode.ADMIN)
                                authError = null
                                onAuthSuccess()
                            },
                            onAuthError = { err ->
                                authError = err
                            }
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Administrator permissions are verified securely on Firebase servers. Unauthorized Google accounts cannot access administrative controls.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Public Online Result Portal Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BlueSemantic.border)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AssignmentTurnedIn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "Public Online Result Portal",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            StatusPill(
                                text = if (settings.isResultPortalOpen) "OPEN" else "CLOSED",
                                containerColor = if (settings.isResultPortalOpen) StatusPresentBg else StatusAbsentBg,
                                contentColor = if (settings.isResultPortalOpen) StatusPresent else StatusAbsent
                            )
                        }

                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Check published examination marksheets by Roll Number and download official PDF certificates without signing in.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                        Spacer(Modifier.height(14.dp))
                        PrimaryBlueButton(
                            text = "Search Examination Results",
                            onClick = onOpenPublicResultPortal,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("open_public_result_portal_button")
                        )
                    }
                }

                if (settings.address.isNotBlank() || settings.phone.isNotBlank()) {
                    Text(
                        text = listOf(settings.address, settings.phone, settings.email)
                            .filter { it.isNotBlank() }
                            .joinToString("  •  "),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    )
                }
            }
        }
    }
    }
}

@Composable
private fun PortalFeatureChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    desc: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.height(6.dp))
        Text(text = title, style = MaterialTheme.typography.labelLarge)
        Text(
            text = desc,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentAccountClaimScreen(
    email: String,
    displayName: String,
    isLoading: Boolean,
    errorMessage: String?,
    onClaim: (username: String, rollNumber: String, accessCode: String) -> Unit,
    onOpenPublicPortal: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var username by remember { mutableStateOf("") }
    var rollNumber by remember { mutableStateOf("") }
    var accessCode by remember { mutableStateOf("") }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Student Account Verification", style = MaterialTheme.typography.titleMedium) },
                actions = { ThemeToggleIconButton(testTag = "claim_theme_toggle_button") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OfficialInstituteLogo(size = 56.dp, cornerRadius = 14.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Link Your Student Account",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "Signed in as $displayName ($email)",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Enter the Username, Roll Number, and Access Code assigned by the Jamiah Muhammadia Badaria administration to link your student portal.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(16.dp))

                    if (errorMessage != null) {
                        ErrorNoticeCard(message = errorMessage)
                        Spacer(Modifier.height(12.dp))
                    }

                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Student Username") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("claim_username_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = rollNumber,
                        onValueChange = { rollNumber = it },
                        label = { Text("Roll Number (e.g. JMB-101)") },
                        leadingIcon = { Icon(Icons.Default.Link, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("claim_roll_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = accessCode,
                        onValueChange = { accessCode = it },
                        label = { Text("Access Code / Initial Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("claim_code_input")
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { onClaim(username, rollNumber, accessCode) },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("claim_submit_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        Text("Link Student Portal")
                    }
                }

                OutlinedButton(
                    onClick = onOpenPublicPortal,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("claim_public_portal_button")
                ) {
                    Text("Open Public Online Result Portal")
                }

                OutlinedButton(
                    onClick = {
                        AuthManager.signOut(credentialManager, scope)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("claim_sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Sign Out & Switch Google Account")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentDeactivatedScreen(student: Student) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Jamiah Muhammadia Badaria", style = MaterialTheme.typography.titleMedium) },
                actions = { ThemeToggleIconButton(testTag = "deactivated_theme_toggle_button") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            SectionCard(modifier = Modifier.widthIn(max = 500.dp)) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OfficialInstituteLogo(size = 76.dp, cornerRadius = 18.dp)
                    Spacer(Modifier.height(14.dp))
                    Icon(
                        imageVector = Icons.Default.Block,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Account Deactivated",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "${student.name} (Roll: ${student.rollNumber}), your portal access has been temporarily deactivated by the administration.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(18.dp))
                    OutlinedButton(
                        onClick = { AuthManager.signOut(credentialManager, scope) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("deactivated_sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Sign Out")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminAccessDeniedScreen(
    email: String,
    message: String,
    onSwitchToStudentPortal: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Administrator Access", style = MaterialTheme.typography.titleMedium) },
                actions = { ThemeToggleIconButton(testTag = "admin_denied_theme_toggle_button") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            SectionCard(modifier = Modifier.widthIn(max = 520.dp)) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OfficialInstituteLogo(size = 84.dp, cornerRadius = 20.dp)
                    Spacer(Modifier.height(16.dp))
                    Icon(
                        imageVector = Icons.Default.Block,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Administrator Access Denied",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    if (email.isNotBlank()) {
                        Text(
                            text = "Signed in as $email",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(6.dp))
                    }
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(18.dp))
                    Button(
                        onClick = onSwitchToStudentPortal,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("switch_to_student_portal_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.School, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Continue to Student Portal")
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { AuthManager.signOut(credentialManager, scope) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_denied_sign_out_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Sign Out & Switch Account")
                    }
                }
            }
        }
    }
}

@Composable
fun SessionResolvingScreen(message: String = "Loading Jamiah Muhammadia Badaria...") {
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(24.dp)
            ) {
                OfficialInstituteLogo(size = 112.dp, cornerRadius = 24.dp)
                Spacer(Modifier.height(18.dp))
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(14.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

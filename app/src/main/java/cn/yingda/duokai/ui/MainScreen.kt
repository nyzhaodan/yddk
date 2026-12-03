@file:OptIn(ExperimentalMaterial3Api::class)

package cn.yingda.duokai.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.yingda.duokai.CloneItem
import cn.yingda.duokai.InstalledAppItem
import cn.yingda.duokai.R
import cn.yingda.duokai.SupportInfo

private val LightColors = lightColorScheme(
    primary = Color(0xFF4F52A5),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE2E3FF),
    onPrimaryContainer = Color(0xFF151759),
    secondaryContainer = Color(0xFFECECF8),
    onSecondaryContainer = Color(0xFF29283D),
    background = Color(0xFFFAF9FD),
    onBackground = Color(0xFF1B1B21),
    surface = Color.White,
    onSurface = Color(0xFF1B1B21),
    surfaceVariant = Color(0xFFE8E7F0),
    onSurfaceVariant = Color(0xFF49454F),
    outlineVariant = Color(0xFFCAC7D4),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFBEC1FF),
    onPrimary = Color(0xFF262A71),
    primaryContainer = Color(0xFF383B82),
    onPrimaryContainer = Color(0xFFE2E3FF),
    secondaryContainer = Color(0xFF30303F),
    onSecondaryContainer = Color(0xFFE5E1F2),
    background = Color(0xFF111116),
    onBackground = Color(0xFFE6E1E9),
    surface = Color(0xFF1A191F),
    onSurface = Color(0xFFE6E1E9),
    surfaceVariant = Color(0xFF34333D),
    onSurfaceVariant = Color(0xFFC9C4D0),
    outlineVariant = Color(0xFF48454F),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
)

private val YingdaTypography = androidx.compose.material3.Typography(
    displaySmall = TextStyle(fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold),
    headlineSmall = TextStyle(fontSize = 19.sp, lineHeight = 25.sp, fontWeight = FontWeight.SemiBold),
    titleLarge = TextStyle(fontSize = 16.5.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
    titleSmall = TextStyle(fontSize = 12.5.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(fontSize = 13.sp, lineHeight = 19.sp),
    bodyMedium = TextStyle(fontSize = 12.sp, lineHeight = 18.sp),
    bodySmall = TextStyle(fontSize = 11.sp, lineHeight = 15.sp),
    labelLarge = TextStyle(fontSize = 11.5.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
    labelMedium = TextStyle(fontSize = 11.sp, lineHeight = 15.sp),
    labelSmall = TextStyle(fontSize = 10.sp, lineHeight = 13.sp),
)

const val FONT_SCALE_SMALL = 0.9f
const val FONT_SCALE_NORMAL = 1.0f
const val FONT_SCALE_LARGE = 1.15f

private enum class DestructiveAction {
    CLEAR_DATA,
    DELETE_CLONE,
}

private data class PendingDestructiveAction(
    val clone: CloneItem,
    val action: DestructiveAction,
)

@Composable
fun YingdaApp(
    clones: List<CloneItem>,
    apps: List<InstalledAppItem>,
    globalAutoRestore: Boolean,
    isWorking: Boolean,
    isRefreshingApps: Boolean,
    operationMessage: String?,
    deviceCode: String,
    isPro: Boolean,
    fontScale: Float,
    onFontScaleChange: (Float) -> Unit,
    batteryUnrestricted: Boolean,
    notificationsEnabled: Boolean,
    permissionWizardVisible: Boolean,
    permissionWizardStep: Int,
    onPermissionWizardVisibleChange: (Boolean) -> Unit,
    onPermissionWizardStepChange: (Int) -> Unit,
    onOpenAppSettings: () -> Unit,
    onRequestBatteryExemption: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenAutostartSettings: () -> Unit,
    onMessageShown: () -> Unit,
    onRefreshApps: () -> Unit,
    onCreateClone: (InstalledAppItem) -> Unit,
    onOpenClone: (CloneItem) -> Unit,
    onStopClone: (CloneItem) -> Unit,
    onPinShortcut: (CloneItem) -> Unit,
    onRenameClone: (CloneItem, String) -> Unit,
    onPickCloneIcon: (CloneItem) -> Unit,
    onResetCloneIcon: (CloneItem) -> Unit,
    onClearClone: (CloneItem) -> Unit,
    onDeleteClone: (CloneItem) -> Unit,
    onToggleClone: (CloneItem, Boolean) -> Unit,
    onGlobalAutoRestoreChange: (Boolean) -> Unit,
    onRestartAll: () -> Unit,
    onOpenPermissionGuide: () -> Unit,
    onActivate: (String) -> Boolean,
    onDeviceCodeCopied: () -> Unit,
    updateChecking: Boolean = false,
    updateCheckedOnce: Boolean = false,
    updateVersionName: String? = null,
    updateDialogVisible: Boolean = false,
    updateNotes: String = "",
    updateDownloading: Boolean = false,
    updateProgress: Int = 0,
    onCheckUpdate: () -> Unit = {},
    onDownloadUpdate: () -> Unit = {},
    onDismissUpdateDialog: () -> Unit = {},
) {
    val colors = if (androidx.compose.foundation.isSystemInDarkTheme()) DarkColors else LightColors
    val baseDensity = LocalDensity.current

    CompositionLocalProvider(
        LocalDensity provides Density(
            density = baseDensity.density,
            fontScale = fontScale,
        ),
    ) {
    MaterialTheme(colorScheme = colors, typography = YingdaTypography) {
        var selectedTab by rememberSaveable { mutableStateOf(0) }
        var showAddSheet by rememberSaveable { mutableStateOf(false) }
        var showRestartConfirmation by remember { mutableStateOf(false) }
        var customizingClone by remember { mutableStateOf<CloneItem?>(null) }
        var pendingDestructiveAction by remember {
            mutableStateOf<PendingDestructiveAction?>(null)
        }
        val snackbarHostState = remember { SnackbarHostState() }
        LaunchedEffect(operationMessage) {
            val message = operationMessage ?: return@LaunchedEffect
            snackbarHostState.showSnackbar(message)
            onMessageShown()
        }

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                when (selectedTab) {
                    0 -> HomeTopBar(isWorking = isWorking)
                    1 -> SettingsTopBar(isWorking = isWorking)
                    else -> SupportTopBar(isWorking = isWorking, isPro = isPro)
                }
            },
            bottomBar = {
                YingdaNavigationBar(
                    selectedTab = selectedTab,
                    onTabSelected = { selectedTab = it },
                )
            },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {},
        ) { innerPadding ->
            when (selectedTab) {
                0 -> CloneHome(
                    clones = clones,
                    globalAutoRestore = globalAutoRestore,
                    isPro = isPro,
                    batteryUnrestricted = batteryUnrestricted,
                    isWorking = isWorking,
                    onAddClone = { if (!isWorking) showAddSheet = true },
                    onOpenPermissionGuide = { onPermissionWizardVisibleChange(true) },
                    onOpenClone = onOpenClone,
                    onStopClone = onStopClone,
                    onPinShortcut = onPinShortcut,
                    onCustomize = { customizingClone = it },
                    onToggleClone = onToggleClone,
                    onClearClone = {
                        pendingDestructiveAction = PendingDestructiveAction(
                            clone = it,
                            action = DestructiveAction.CLEAR_DATA,
                        )
                    },
                    onDeleteClone = {
                        pendingDestructiveAction = PendingDestructiveAction(
                            clone = it,
                            action = DestructiveAction.DELETE_CLONE,
                        )
                    },
                    modifier = Modifier.padding(innerPadding),
                )

                1 -> SettingsScreen(
                    globalAutoRestore = globalAutoRestore,
                    cloneCount = clones.size,
                    fontScale = fontScale,
                    isWorking = isWorking,
                    batteryUnrestricted = batteryUnrestricted,
                    notificationsEnabled = notificationsEnabled,
                    onFontScaleChange = onFontScaleChange,
                    onGlobalAutoRestoreChange = onGlobalAutoRestoreChange,
                    onOpenPermissionGuide = { onPermissionWizardVisibleChange(true) },
                    onRequestBatteryExemption = onRequestBatteryExemption,
                    onOpenNotificationSettings = onOpenNotificationSettings,
                    onOpenAutostartSettings = onOpenAutostartSettings,
                    onOpenAppSettings = onOpenAppSettings,
                    onRestartAll = { showRestartConfirmation = true },
                    onOpenSupport = { selectedTab = 2 },
                    updateChecking = updateChecking,
                    updateCheckedOnce = updateCheckedOnce,
                    updateVersionName = updateVersionName,
                    updateDownloading = updateDownloading,
                    onCheckUpdate = onCheckUpdate,
                    modifier = Modifier.padding(innerPadding),
                )

                else -> SupportScreen(
                    deviceCode = deviceCode,
                    isPro = isPro,
                    cloneCount = clones.size,
                    isWorking = isWorking,
                    onCopyDeviceCode = onDeviceCodeCopied,
                    onActivate = onActivate,
                    modifier = Modifier.padding(innerPadding),
                )
            }
        }

        if (permissionWizardVisible) {
            PermissionWizardDialog(
                batteryUnrestricted = batteryUnrestricted,
                notificationsEnabled = notificationsEnabled,
                step = permissionWizardStep,
                onStepChange = onPermissionWizardStepChange,
                onDismiss = { onPermissionWizardVisibleChange(false) },
                onRequestBatteryExemption = onRequestBatteryExemption,
                onOpenNotificationSettings = onOpenNotificationSettings,
                onOpenAutostartSettings = onOpenAutostartSettings,
                onOpenAppSettings = onOpenAppSettings,
            )
        }

        if (updateDialogVisible && updateVersionName != null) {
            UpdateDialog(
                versionName = updateVersionName,
                notes = updateNotes,
                downloading = updateDownloading,
                progress = updateProgress,
                onDownload = onDownloadUpdate,
                onDismiss = onDismissUpdateDialog,
            )
        }

        if (showAddSheet) {
            AddCloneSheet(
                apps = apps,
                isWorking = isWorking,
                isRefreshingApps = isRefreshingApps,
                onRefreshApps = onRefreshApps,
                onDismiss = { showAddSheet = false },
                onAdd = { app ->
                    showAddSheet = false
                    onCreateClone(app)
                },
            )
        }

        customizingClone?.let { clone ->
            CustomizeCloneDialog(
                clone = clone,
                isWorking = isWorking,
                onDismiss = { customizingClone = null },
                onSaveName = { name ->
                    customizingClone = null
                    onRenameClone(clone, name)
                },
                onPickIcon = {
                    customizingClone = null
                    onPickCloneIcon(clone)
                },
                onResetIcon = {
                    customizingClone = null
                    onResetCloneIcon(clone)
                },
            )
        }

        pendingDestructiveAction?.let { pending ->
            DestructiveConfirmationDialog(
                pending = pending,
                isWorking = isWorking,
                onDismiss = { pendingDestructiveAction = null },
                onConfirm = {
                    pendingDestructiveAction = null
                    when (pending.action) {
                        DestructiveAction.CLEAR_DATA -> onClearClone(pending.clone)
                        DestructiveAction.DELETE_CLONE -> onDeleteClone(pending.clone)
                    }
                },
            )
        }

        if (showRestartConfirmation) {
            AlertDialog(
                onDismissRequest = {
                    if (!isWorking) showRestartConfirmation = false
                },
                icon = { Icon(Icons.Rounded.Refresh, contentDescription = null) },
                title = { Text("关闭全部分身？") },
                text = {
                    Text("将关闭 ${clones.size} 个分身的后台进程，正在使用的账号会断开。已登录的数据不会丢失，再次打开可继续使用。")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showRestartConfirmation = false
                            onRestartAll()
                        },
                        enabled = !isWorking,
                    ) {
                        Text("确认关闭")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showRestartConfirmation = false },
                        enabled = !isWorking,
                    ) {
                        Text("取消")
                    }
                },
                shape = RoundedCornerShape(20.dp),
            )
        }
    }
    }
}

@Composable
private fun HomeTopBar(isWorking: Boolean) {
    Column {
        TopAppBar(
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BrandMark()
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "英达分身",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "v${appVersion().substringBefore(' ')}",
                                modifier = Modifier.padding(bottom = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = "门店账号，独立运行",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background,
            ),
        )
        if (isWorking) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp),
            )
        }
    }
}

@Composable
private fun SettingsTopBar(isWorking: Boolean) {
    Column {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = "设置",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "运行保障与使用说明",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background,
            ),
        )
        if (isWorking) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp),
            )
        }
    }
}

@Composable
private fun BrandMark(modifier: Modifier = Modifier) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(20.dp)
                .offset(x = (-2).dp, y = (-2).dp)
                .border(
                    width = 1.5.dp,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(6.dp),
                ),
        )
        Box(
            Modifier
                .size(12.dp)
                .offset(x = 5.dp, y = 5.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(MaterialTheme.colorScheme.onPrimary),
        )
    }
}

@Composable
private fun YingdaNavigationBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
    ) {
        NavigationBarItem(
            selected = selectedTab == 0,
            onClick = { onTabSelected(0) },
            icon = { Icon(Icons.Rounded.Apps, contentDescription = null) },
            label = { Text("分身") },
            colors = yingdaNavigationItemColors(),
        )
        NavigationBarItem(
            selected = selectedTab == 1,
            onClick = { onTabSelected(1) },
            icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
            label = { Text("设置") },
            colors = yingdaNavigationItemColors(),
        )
        NavigationBarItem(
            selected = selectedTab == 2,
            onClick = { onTabSelected(2) },
            icon = { Icon(Icons.Rounded.Favorite, contentDescription = null) },
            label = { Text("支持") },
            colors = yingdaNavigationItemColors(),
        )
    }
}

@Composable
private fun yingdaNavigationItemColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
    selectedTextColor = MaterialTheme.colorScheme.primary,
    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
)

@Composable
private fun CloneHome(
    clones: List<CloneItem>,
    globalAutoRestore: Boolean,
    isPro: Boolean,
    batteryUnrestricted: Boolean,
    isWorking: Boolean,
    onAddClone: () -> Unit,
    onOpenClone: (CloneItem) -> Unit,
    onStopClone: (CloneItem) -> Unit,
    onPinShortcut: (CloneItem) -> Unit,
    onCustomize: (CloneItem) -> Unit,
    onToggleClone: (CloneItem, Boolean) -> Unit,
    onClearClone: (CloneItem) -> Unit,
    onDeleteClone: (CloneItem) -> Unit,
    onOpenPermissionGuide: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (!batteryUnrestricted) {
            item {
                PermissionWarningBanner(onOpenPermissionGuide)
            }
        }
        if (!isPro) {
            item {
                FreeLimitBanner(appCount = clones.size)
            }
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "我的分身",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${clones.size} 个",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.width(6.dp))
                FilledTonalButton(
                    onClick = onAddClone,
                    enabled = !isWorking,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text("添加分身")
                }
            }
        }
        if (clones.isEmpty()) {
            item {
                EmptyCloneState(
                    isWorking = isWorking,
                    onAddClone = onAddClone,
                )
            }
        } else {
            itemsIndexed(clones, key = { _, clone -> clone.id }) { index, clone ->
                CloneCard(
                    clone = clone,
                    number = index + 1,
                    isWorking = isWorking,
                    onOpen = { onOpenClone(clone) },
                    onStop = { onStopClone(clone) },
                    onToggle = { enabled -> onToggleClone(clone, enabled) },
                    onPin = { onPinShortcut(clone) },
                    onCustomize = { onCustomize(clone) },
                    onClear = { onClearClone(clone) },
                    onDelete = { onDeleteClone(clone) },
                )
            }
        }
    }
}

@Composable
private fun GlobalRestoreStatus(enabled: Boolean) {
    val containerColor = if (enabled) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val contentColor = if (enabled) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (enabled) Icons.Rounded.CheckCircle else Icons.Rounded.Info,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = contentColor,
            )
            Spacer(Modifier.width(9.dp))
            Text(
                text = if (enabled) {
                    "新分身默认开启保活 · 可在单个分身中调整"
                } else {
                    "新分身默认不保活 · 可在单个分身中调整"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PermissionWarningBanner(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.errorContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.onErrorContainer,
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "后台权限没开，分身可能被系统杀掉",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "去开启",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
        }
    }
}

@Composable
private fun FreeLimitBanner(appCount: Int) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (appCount >= SupportInfo.FREE_MAX_CLONES) {
                    "免费额度已满 $appCount/${SupportInfo.FREE_MAX_CLONES}"
                } else {
                    "免费版 $appCount/${SupportInfo.FREE_MAX_CLONES}"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "捐赠 20 元解锁无限",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun EmptyCloneState(
    isWorking: Boolean,
    onAddClone: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 52.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Apps,
                contentDescription = null,
                modifier = Modifier.size(34.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = "还没有分身",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "从本机应用创建分身，点“打开分身”即可使用，也可以添加到桌面。",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(22.dp))
        Button(
            onClick = onAddClone,
            enabled = !isWorking,
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                modifier = Modifier.size(19.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text("添加第一个分身")
        }
    }
}

@Composable
private fun CloneCard(
    clone: CloneItem,
    number: Int,
    isWorking: Boolean,
    onOpen: () -> Unit,
    onStop: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onPin: () -> Unit,
    onCustomize: () -> Unit,
    onClear: () -> Unit,
    onDelete: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppIcon(
                    packageName = clone.packageName,
                    contentDescription = null,
                    iconPath = clone.iconPath,
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = clone.label,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = clone.packageName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Text(
                            text = "分身 $number",
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        enabled = !isWorking,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "${clone.label}更多操作",
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text("名称与图标") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Edit, contentDescription = null)
                            },
                            enabled = !isWorking,
                            onClick = {
                                menuExpanded = false
                                onCustomize()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("添加 / 修复桌面入口") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Home, contentDescription = null)
                            },
                            enabled = !isWorking,
                            onClick = {
                                menuExpanded = false
                                onPin()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("关闭分身（退出后台进程）") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Close, contentDescription = null)
                            },
                            enabled = !isWorking,
                            onClick = {
                                menuExpanded = false
                                onStop()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("清除数据") },
                            leadingIcon = {
                                Icon(Icons.Rounded.DeleteSweep, contentDescription = null)
                            },
                            enabled = !isWorking,
                            onClick = {
                                menuExpanded = false
                                onClear()
                            },
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    "删除分身",
                                    color = MaterialTheme.colorScheme.error,
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.Delete,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                )
                            },
                            enabled = !isWorking,
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            },
                        )
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = onOpen,
                    enabled = !isWorking,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text("打开分身")
                }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(
                    onClick = onPin,
                    enabled = !isWorking,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Home,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text("桌面入口")
                }
            }

            Spacer(Modifier.height(2.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "保活 · 退出后仍在后台",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Switch(
                    checked = clone.autoRestore,
                    onCheckedChange = onToggle,
                    enabled = !isWorking,
                    modifier = Modifier.semantics {
                        contentDescription = "${clone.label}保活开关"
                    },
                )
            }
        }
    }
}

@Composable
private fun CustomizeCloneDialog(
    clone: CloneItem,
    isWorking: Boolean,
    onDismiss: () -> Unit,
    onSaveName: (String) -> Unit,
    onPickIcon: () -> Unit,
    onResetIcon: () -> Unit,
) {
    var name by remember(clone.id, clone.label) { mutableStateOf(clone.label) }
    AlertDialog(
        onDismissRequest = { if (!isWorking) onDismiss() },
        icon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
        title = { Text("名称与图标") },
        text = {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppIcon(
                        packageName = clone.packageName,
                        contentDescription = "当前分身图标",
                        iconPath = clone.iconPath,
                        size = 64.dp,
                        cornerRadius = 16.dp,
                    )
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "桌面入口预览",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = name.ifBlank { "未命名分身" },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 40) name = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("自定义名称") },
                    placeholder = { Text("例如：携程·人民路店") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                )
                Spacer(Modifier.height(12.dp))
                TextButton(
                    onClick = onPickIcon,
                    enabled = !isWorking,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("从相册选择任意图片作为图标")
                }
                if (clone.iconPath != null) {
                    TextButton(
                        onClick = onResetIcon,
                        enabled = !isWorking,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(19.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("恢复原应用图标")
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "保存后会停用旧快捷方式，并请求生成使用新名称和图标的桌面入口。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSaveName(name) },
                enabled = name.isNotBlank() && !isWorking,
            ) {
                Text("保存并重建入口")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isWorking) {
                Text("取消")
            }
        },
        shape = RoundedCornerShape(24.dp),
    )
}

@Composable
private fun DestructiveConfirmationDialog(
    pending: PendingDestructiveAction,
    isWorking: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val clearing = pending.action == DestructiveAction.CLEAR_DATA
    AlertDialog(
        onDismissRequest = { if (!isWorking) onDismiss() },
        icon = {
            Icon(
                imageVector = if (clearing) Icons.Rounded.DeleteSweep else Icons.Rounded.Delete,
                contentDescription = null,
            )
        },
        title = { Text(if (clearing) "清除分身数据？" else "删除分身？") },
        text = {
            Text(
                if (clearing) {
                    "将清除“${pending.clone.label}”分身内的账号登录状态与应用数据。此操作无法撤销，请确认重要信息已备份。"
                } else {
                    "将删除“${pending.clone.label}”分身及其应用数据，对应桌面快捷方式也会失效。此操作无法撤销。"
                },
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = !isWorking,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
            ) {
                Text(if (clearing) "确认清除" else "确认删除")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isWorking) {
                Text("取消")
            }
        },
        shape = RoundedCornerShape(24.dp),
    )
}

@Composable
private fun AddCloneSheet(
    apps: List<InstalledAppItem>,
    isWorking: Boolean,
    isRefreshingApps: Boolean,
    onRefreshApps: () -> Unit,
    onDismiss: () -> Unit,
    onAdd: (InstalledAppItem) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by rememberSaveable { mutableStateOf("") }
    var requestedPackage by remember { mutableStateOf<String?>(null) }
    val filteredApps = remember(apps, query) {
        apps
            .filter {
                query.isBlank() ||
                    it.label.contains(query.trim(), ignoreCase = true) ||
                    it.packageName.contains(query.trim(), ignoreCase = true)
            }
            .sortedBy { it.label.lowercase() }
    }
    val creationBlocked = isWorking || requestedPackage != null

    ModalBottomSheet(
        onDismissRequest = { if (!isWorking) onDismiss() },
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.94f)
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "添加分身",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "选本机应用建分身，建好后在列表里点“打开分身”即可",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onRefreshApps,
                    enabled = !isWorking && !isRefreshingApps,
                ) {
                    if (isRefreshingApps) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Icon(Icons.Rounded.Refresh, contentDescription = "刷新本机应用列表")
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    enabled = !isWorking,
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "关闭添加分身")
                }
            }

            Spacer(Modifier.height(18.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("搜索应用名称或包名") },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "清空搜索")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            )

            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (query.isBlank()) "本机应用" else "搜索结果",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = if (isWorking) "正在处理，请稍候" else "${filteredApps.size} 个应用",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (filteredApps.isEmpty()) {
                    item {
                        EmptySearchState(hasQuery = query.isNotBlank())
                    }
                } else {
                    items(filteredApps, key = { it.packageName }) { app ->
                        InstallableAppRow(
                            app = app,
                            blocked = creationBlocked,
                            requested = requestedPackage == app.packageName,
                            onAdd = {
                                if (!creationBlocked) {
                                    requestedPackage = app.packageName
                                    onAdd(app)
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InstallableAppRow(
    app: InstalledAppItem,
    blocked: Boolean,
    requested: Boolean,
    onAdd: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppIcon(
                packageName = app.packageName,
                contentDescription = null,
                size = 48.dp,
                cornerRadius = 13.dp,
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(10.dp))
            Button(
                onClick = onAdd,
                enabled = !blocked,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
                modifier = Modifier.semantics {
                    contentDescription = "添加${app.label}分身"
                },
            ) {
                if (requested) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(17.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp),
                    )
                }
                Spacer(Modifier.width(5.dp))
                Text(if (requested) "添加中" else "添加")
            }
        }
    }
}

@Composable
private fun EmptySearchState(hasQuery: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = if (hasQuery) Icons.Rounded.Search else Icons.Rounded.Apps,
            contentDescription = null,
            modifier = Modifier.size(36.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = if (hasQuery) "未找到相关应用" else "暂无本机应用",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (hasQuery) "请尝试其他应用名称或完整包名" else "请先安装需要创建分身的应用",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun SettingsScreen(
    globalAutoRestore: Boolean,
    cloneCount: Int,
    fontScale: Float,
    isWorking: Boolean,
    batteryUnrestricted: Boolean,
    notificationsEnabled: Boolean,
    onFontScaleChange: (Float) -> Unit,
    onGlobalAutoRestoreChange: (Boolean) -> Unit,
    onOpenPermissionGuide: () -> Unit,
    onRequestBatteryExemption: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenAutostartSettings: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onRestartAll: () -> Unit,
    onOpenSupport: () -> Unit,
    updateChecking: Boolean,
    updateCheckedOnce: Boolean,
    updateVersionName: String?,
    updateDownloading: Boolean,
    onCheckUpdate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item { SettingsSectionTitle("外观") }
        item {
            SettingsCard {
                FontScaleRow(
                    fontScale = fontScale,
                    enabled = !isWorking,
                    onSelect = onFontScaleChange,
                )
            }
        }

        item { SettingsSectionTitle("权限检查") }
        item {
            SettingsCard {
                PermissionRow(
                    title = "电池优化",
                    subtitle = if (batteryUnrestricted) {
                        "已设为不受限制，后台不容易被系统关掉"
                    } else {
                        "未设置，分身可能被系统清掉，必须开"
                    },
                    statusOk = batteryUnrestricted,
                    onClick = onRequestBatteryExemption,
                )
                SettingsDivider()
                PermissionRow(
                    title = "通知权限",
                    subtitle = if (notificationsEnabled) {
                        "已开启，分身里的微信等应用才能推消息"
                    } else {
                        "未开启，分身里的应用收不到消息提醒"
                    },
                    statusOk = notificationsEnabled,
                    onClick = onOpenNotificationSettings,
                )
                SettingsDivider()
                PermissionRow(
                    title = "自启动",
                    subtitle = "部分手机需要手动允许，建议开启",
                    statusOk = null,
                    onClick = onOpenAutostartSettings,
                )
                SettingsDivider()
                PermissionRow(
                    title = "桌面快捷方式",
                    subtitle = "要往桌面加分身入口，必须允许这一项",
                    statusOk = null,
                    onClick = onOpenAppSettings,
                )
                SettingsDivider()
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "按步骤一次设置完",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "不知道怎么开就点这里，跟着提示一步步点",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Button(
                        onClick = onOpenPermissionGuide,
                        enabled = !isWorking,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 7.dp),
                    ) {
                        Text("开始")
                    }
                }
            }
        }

        item { SettingsSectionTitle("运行保障") }
        item {
            SettingsCard {
                GlobalRestoreRow(
                    checked = globalAutoRestore,
                    enabled = !isWorking,
                    onCheckedChange = onGlobalAutoRestoreChange,
                )
                SettingsDivider()
                SettingsActionRow(
                    icon = { Icon(Icons.Rounded.Refresh, contentDescription = null) },
                    title = "关闭全部分身",
                    subtitle = if (cloneCount == 0) {
                        "创建分身后可统一关闭后台进程"
                    } else {
                        "结束 $cloneCount 个分身的后台进程，数据保留"
                    },
                    enabled = !isWorking && cloneCount > 0,
                    onClick = onRestartAll,
                )
            }
        }

        item { Spacer(Modifier.height(4.dp)) }
        item { SettingsSectionTitle("关于") }
        item {
            SettingsCard {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BrandMark()
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "英达分身",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "酒店民宿门店自用 · 简洁无广告",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "版本 ${appVersion()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                SettingsDivider()
                SettingsActionRow(
                    icon = { Icon(Icons.Rounded.Favorite, contentDescription = null) },
                    title = "支持与捐赠",
                    subtitle = "捐赠二维码、设备码与解锁码",
                    enabled = !isWorking,
                    onClick = onOpenSupport,
                )
                SettingsDivider()
                SettingsActionRow(
                    icon = { Icon(Icons.Rounded.Refresh, contentDescription = null) },
                    title = "检查更新",
                    subtitle = when {
                        updateChecking -> "正在检查最新版本…"
                        updateVersionName != null -> "发现新版本 v$updateVersionName，点这里下载安装"
                        updateCheckedOnce -> "当前已是最新版本 v${appVersion()}"
                        else -> "当前版本 v${appVersion()}，点一下检查有没有新版"
                    },
                    enabled = !isWorking && !updateChecking && !updateDownloading,
                    onClick = onCheckUpdate,
                )
                SettingsDivider()
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        modifier = Modifier.size(21.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "使用与免责声明",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(7.dp))
                        Text(
                            text = "请仅管理本人或门店已获授权的账号，并遵守相关应用规则与法律法规。清除数据或删除分身后，分身内数据可能无法恢复，请提前备份重要信息。",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionTitle(title: String) {
    Text(
        text = title,
        modifier = Modifier.padding(start = 4.dp, top = 4.dp),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(content = content)
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 62.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
    )
}

@Composable
private fun GlobalRestoreRow(
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val titleColor = if (enabled) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .padding(horizontal = 18.dp, vertical = 17.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SettingsLeadingIcon(enabled = enabled) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null)
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "全局保活",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = titleColor,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "新建分身时默认打开保活开关",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = null,
            enabled = enabled,
        )
    }
}

@Composable
private fun FontScaleRow(
    fontScale: Float,
    enabled: Boolean,
    onSelect: (Float) -> Unit,
) {
    val options = listOf(
        "小" to FONT_SCALE_SMALL,
        "标准" to FONT_SCALE_NORMAL,
        "大" to FONT_SCALE_LARGE,
    )
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
        Text(
            text = "字体大小",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "只影响分身管理界面的文字，不影响分身里运行的应用",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { (label, value) ->
                val selected = kotlin.math.abs(fontScale - value) < 0.01f
                Surface(
                    onClick = { if (enabled) onSelect(value) },
                    enabled = enabled,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                ) {
                    Text(
                        text = label,
                        modifier = Modifier.padding(vertical = 9.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun UpdateDialog(
    versionName: String,
    notes: String,
    downloading: Boolean,
    progress: Int,
    onDownload: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = { if (!downloading) onDismiss() },
        icon = { Icon(Icons.Rounded.Refresh, contentDescription = null) },
        title = { Text("发现新版本 v$versionName") },
        text = {
            Column {
                Text(
                    text = notes.ifBlank { "本次更新优化了分身启动与桌面入口的稳定性。" },
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (downloading) {
                    Spacer(Modifier.height(14.dp))
                    LinearProgressIndicator(
                        progress = { progress / 100f },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "正在下载… $progress%",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onDownload, enabled = !downloading) {
                Text(if (downloading) "下载中…" else "下载并安装")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !downloading) { Text("稍后") }
        },
    )
}

@Composable
private fun PermissionRow(
    title: String,
    subtitle: String,
    statusOk: Boolean?,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.width(8.dp))
                val statusText = when (statusOk) {
                    true -> "已设置"
                    false -> "未设置"
                    null -> "需手动"
                }
                val statusColor = when (statusOk) {
                    true -> MaterialTheme.colorScheme.primaryContainer
                    false -> MaterialTheme.colorScheme.errorContainer
                    null -> MaterialTheme.colorScheme.surfaceVariant
                }
                val statusTextColor = when (statusOk) {
                    true -> MaterialTheme.colorScheme.onPrimaryContainer
                    false -> MaterialTheme.colorScheme.onErrorContainer
                    null -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Surface(shape = RoundedCornerShape(6.dp), color = statusColor) {
                    Text(
                        text = statusText,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = statusTextColor,
                    )
                }
            }
            Spacer(Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(8.dp))
        Icon(
            imageVector = Icons.Rounded.KeyboardArrowRight,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PermissionWizardDialog(
    batteryUnrestricted: Boolean,
    notificationsEnabled: Boolean,
    step: Int,
    onStepChange: (Int) -> Unit,
    onDismiss: () -> Unit,
    onRequestBatteryExemption: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenAutostartSettings: () -> Unit,
    onOpenAppSettings: () -> Unit,
) {
    val total = 4
    val title = when (step) {
        0 -> "1/4 电池优化"
        1 -> "2/4 通知权限"
        2 -> "3/4 自启动"
        else -> "4/4 桌面快捷方式"
    }
    val body = when (step) {
        0 -> "点下面的按钮，系统会弹一个“是否允许后台运行”的对话框，选「允许」。\n\n" +
            "如果没弹窗，就到应用信息里把「耗电管理 / 电池优化」改成「不受限制」。\n\n" +
            "这一步不做，分身很容易被系统杀掉，微信收不到消息。"
        1 -> "点下面的按钮进入通知设置，把「允许通知」打开，顺便把「消息通知」里的开关全开。\n\n" +
            "不开的话，分身里微信、携程的消息不会提醒。"
        2 -> "点下面的按钮，会跳到手机的「自启动管理」。\n\n" +
            "小米 / 红米：设置 → 应用设置 → 应用管理 → 英达分身 → 自启动，打开；\n" +
            "华为 / 荣耀：手机管家 → 应用启动管理 → 英达分身，改为手动管理并全开；\n" +
            "OPPO / vivo：手机管家 → 权限隐私 → 自启动管理，允许英达分身。"
        else -> "点下面的按钮进入应用信息页，找到「权限」里的「桌面快捷方式」，选「允许」。\n\n" +
            "不开这一项，卡片上的「桌面入口」点了也不会有反应。"
    }
    val actionLabel = when (step) {
        0 -> "打开电池设置"
        1 -> "打开通知设置"
        2 -> "打开自启动设置"
        else -> "打开应用设置"
    }
    val done = when (step) {
        0 -> batteryUnrestricted
        1 -> notificationsEnabled
        else -> null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
        title = { Text(title) },
        text = {
            Column {
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (done != null) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (done) "当前状态：已设置 ✓" else "当前状态：未设置",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (done) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.error
                        },
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when (step) {
                        0 -> onRequestBatteryExemption()
                        1 -> onOpenNotificationSettings()
                        2 -> onOpenAutostartSettings()
                        else -> onOpenAppSettings()
                    }
                    if (step < total - 1) onStepChange(step + 1) else onDismiss()
                },
            ) {
                Text(actionLabel)
            }
        },
        dismissButton = {
            Row {
                if (step > 0) {
                    TextButton(onClick = { onStepChange(step - 1) }) { Text("上一步") }
                }
                TextButton(onClick = onDismiss) { Text("以后再说") }
            }
        },
    )
}

@Composable
private fun SettingsActionRow(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    val titleColor = if (enabled) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 17.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SettingsLeadingIcon(enabled = enabled, content = icon)
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = titleColor,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(8.dp))
        Icon(
            imageVector = Icons.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                alpha = if (enabled) 1f else 0.4f,
            ),
        )
    }
}

@Composable
private fun SettingsLeadingIcon(
    enabled: Boolean,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier.size(20.dp),
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.material3.LocalContentColor provides if (enabled) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                },
                content = content,
            )
        }
    }
}

@Composable
private fun appVersion(): String {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            val code = if (android.os.Build.VERSION.SDK_INT >= 28) {
                info.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                info.versionCode.toLong()
            }
            "${info.versionName ?: "?"} ($code)"
        }.getOrDefault("?")
    }
}

@Composable
private fun SupportTopBar(isWorking: Boolean, isPro: Boolean) {
    Column {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = "支持开发者",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (isPro) "已解锁 · 感谢支持" else "免费使用 · 自愿捐赠",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background,
            ),
        )
        if (isWorking) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp),
            )
        }
    }
}
@Composable
private fun SupportScreen(
    deviceCode: String,
    isPro: Boolean,
    cloneCount: Int,
    isWorking: Boolean,
    onCopyDeviceCode: () -> Unit,
    onActivate: (String) -> Boolean,
    modifier: Modifier = Modifier,
) {
    val clipboard = LocalClipboardManager.current
    var codeInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (!isPro) {
            item { SettingsSectionTitle("扫码捐赠") }
            item {
                SettingsCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White,
                        ) {
                            Image(
                                painter = painterResource(R.drawable.donate_qr),
                                contentDescription = "微信赞赏码",
                                modifier = Modifier
                                    .padding(10.dp)
                                    .size(160.dp),
                                contentScale = ContentScale.Fit,
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "微信扫码，赞赏 20 元",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "收款方为“火星刺猬”，金额不影响功能",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            item { SettingsSectionTitle("获取解锁码") }
            item {
                SettingsCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "设备码",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = deviceCode.ifBlank { "读取失败" },
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            enabled = deviceCode.isNotBlank(),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            onClick = {
                                clipboard.setText(AnnotatedString(deviceCode))
                                onCopyDeviceCode()
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("复制设备码")
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "把设备码发给开发者，连同赞赏截图一起换取解锁码。设备码不含手机号与 IMEI。",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item { SettingsSectionTitle("激活") }
            item {
                SettingsCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        OutlinedTextField(
                            value = codeInput,
                            onValueChange = { if (it.length <= 40) codeInput = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("解锁码") },
                            placeholder = { Text("YDP-XXXX-XXXX-XXXX") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            enabled = !isWorking,
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Button(
                                enabled = !isWorking && codeInput.isNotBlank(),
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                                onClick = {
                                    if (onActivate(codeInput)) codeInput = ""
                                },
                            ) {
                                Text("激活")
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "解锁码与设备码一一对应",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        item { SettingsSectionTitle(if (isPro) "联系开发者" else "加我微信") }
        item {
            SettingsCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White,
                    ) {
                        Image(
                            painter = painterResource(R.drawable.wechat_qr),
                            contentDescription = "微信二维码",
                            modifier = Modifier
                                .padding(10.dp)
                                .size(160.dp),
                            contentScale = ContentScale.Fit,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "微信扫码加“火星刺猬”",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        item {
            Text(
                text = "解锁状态只保存在本机，清除应用数据或换机会失效。应用不联网，也不收集任何个人信息。",
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

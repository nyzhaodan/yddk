package cn.yingda.duokai

import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.mutableStateOf
import cn.yingda.duokai.ui.YingdaApp
import top.niunaijun.blackbox.BlackBoxCore
import java.io.File
import java.util.UUID
import java.util.concurrent.Executors

class MainActivity : ComponentActivity() {
    private val worker = Executors.newSingleThreadExecutor()
    private lateinit var store: CloneStore
    private val clones = mutableStateOf<List<CloneItem>>(emptyList())
    private val apps = mutableStateOf<List<InstalledAppItem>>(emptyList())
    private val globalAutoRestore = mutableStateOf(true)
    private val isWorking = mutableStateOf(false)
    private val isRefreshingApps = mutableStateOf(false)
    private val operationMessage = mutableStateOf<String?>(null)
    private val deviceCode = mutableStateOf("")
    private val isPro = mutableStateOf(false)
    private val fontScale = mutableStateOf(1.0f)
    private val batteryUnrestricted = mutableStateOf(false)
    private val notificationsEnabled = mutableStateOf(false)
    private val permissionWizardVisible = mutableStateOf(false)
    private val permissionWizardStep = mutableStateOf(0)
    private val updateChecking = mutableStateOf(false)
    private val updateCheckedOnce = mutableStateOf(false)
    private val updateDialogVisible = mutableStateOf(false)
    private val updateDownloading = mutableStateOf(false)
    private val updateProgress = mutableStateOf(0)
    private val updateInfo = mutableStateOf<UpdateManager.UpdateInfo?>(null)

    /** 下载完但还没交给安装器的包，从系统页面回来后自动接着装。 */
    private var pendingApk: java.io.File? = null

    private fun setWizardVisible(visible: Boolean, step: Int = permissionWizardStep.value) {
        permissionWizardVisible.value = visible
        permissionWizardStep.value = step
        getSharedPreferences("settings", MODE_PRIVATE).edit()
            .putBoolean("wizardActive", visible)
            .putInt("wizardStep", step)
            .apply()
    }
    private var uiShown = false
    private var iconTargetCloneId: String? = null
    private val iconPicker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val cloneId = iconTargetCloneId
        iconTargetCloneId = null
        if (uri == null || cloneId == null) return@registerForActivityResult
        val clone = store.list().firstOrNull { it.id == cloneId } ?: return@registerForActivityResult
        isWorking.value = true
        worker.execute {
            try {
                val iconPath = CloneIconImporter.import(this, uri, clone.id)
                runOnUiThread {
                    isWorking.value = false
                    updateClonePresentation(clone, clone.label, iconPath)
                }
            } catch (error: Throwable) {
                showError("图标设置失败", error)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = CloneStore(this)
        clones.value = store.list()
        refreshSupportInfo()
        refreshPermissionState()
        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        // 电池优化没关就每次启动都弹一次引导，不想看的人点「以后再说」即可
        // 步骤存下来，这样中途去系统设置再回来还停在原来那一步
        val savedStep = prefs.getInt("wizardStep", 0)
        if (!batteryUnrestricted.value) {
            setWizardVisible(true, if (prefs.getBoolean("wizardActive", false)) savedStep else 0)
        }
        if (!handleDesktopLaunch(intent)) {
            showManagementUi()
        }
    }

    override fun onResume() {
        super.onResume()
        refreshPermissionState()
        retryPendingInstall()
    }

    /** 装包前跳了系统页面，用户回来就自动再装一次，不用重新下载。 */
    private fun retryPendingInstall() {
        val apk = pendingApk ?: return
        if (!apk.exists()) {
            pendingApk = null
            return
        }
        val started = UpdateManager.install(this, apk)
        if (started) pendingApk = null
    }

    /** 启动后自动查一次新版本，有新版就直接弹下载提示。 */
    private fun checkUpdate(userTriggered: Boolean) {
        if (updateChecking.value || updateDownloading.value) return
        updateChecking.value = true
        worker.execute {
            val result = runCatching { UpdateManager.check(this) }
            runOnUiThread {
                updateChecking.value = false
                updateCheckedOnce.value = true
                val info = result.getOrNull()
                updateInfo.value = info
                val error = result.exceptionOrNull()
                when {
                    info != null -> updateDialogVisible.value = true
                    userTriggered && error != null ->
                        operationMessage.value = "检查更新失败：${safeMessage(error)}"
                    userTriggered ->
                        operationMessage.value = "已经是最新版本 v${UpdateManager.currentVersionName(this)}"
                    else -> Unit
                }
            }
        }
    }

    private fun downloadUpdate() {
        val info = updateInfo.value ?: return
        if (updateDownloading.value) return
        updateDownloading.value = true
        updateProgress.value = 0
        worker.execute {
            try {
                val apk = UpdateManager.download(this, info) { percent ->
                    runOnUiThread { updateProgress.value = percent }
                }
                runOnUiThread {
                    updateDownloading.value = false
                    updateDialogVisible.value = false
                    val started = UpdateManager.install(this, apk)
                    if (started) {
                        pendingApk = null
                    } else {
                        pendingApk = apk
                        operationMessage.value =
                            "把「允许安装应用」打开，返回后会自动继续安装"
                    }
                }
            } catch (error: Throwable) {
                runOnUiThread {
                    updateDownloading.value = false
                    operationMessage.value = "下载失败：${safeMessage(error)}"
                }
            }
        }
    }

    private fun refreshPermissionState() {
        val power = getSystemService(PowerManager::class.java)
        batteryUnrestricted.value =
            power?.isIgnoringBatteryOptimizations(packageName) == true
        notificationsEnabled.value =
            androidx.core.app.NotificationManagerCompat.from(this).areNotificationsEnabled()
    }

    private fun refreshSupportInfo() {
        deviceCode.value = runCatching { SupportInfo.deviceCode(this) }.getOrDefault("")
        isPro.value = SupportInfo.isPro(this)
        fontScale.value = getSharedPreferences("settings", MODE_PRIVATE)
            .getFloat("fontScale", 1.0f)
    }

    private fun updateFontScale(value: Float) {
        fontScale.value = value
        getSharedPreferences("settings", MODE_PRIVATE).edit()
            .putFloat("fontScale", value)
            .apply()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (!handleDesktopLaunch(intent)) {
            showManagementUi()
        }
    }

    private fun showManagementUi() {
        if (uiShown) return
        uiShown = true
        isWorking.value = false
        loadInstalledApps()
        if (!updateCheckedOnce.value) checkUpdate(userTriggered = false)
        setContent {
            YingdaApp(
                clones = clones.value,
                apps = apps.value,
                globalAutoRestore = globalAutoRestore.value,
                isWorking = isWorking.value,
                isRefreshingApps = isRefreshingApps.value,
                operationMessage = operationMessage.value,
                deviceCode = deviceCode.value,
                isPro = isPro.value,
                fontScale = fontScale.value,
                onFontScaleChange = ::updateFontScale,
                batteryUnrestricted = batteryUnrestricted.value,
                notificationsEnabled = notificationsEnabled.value,
                permissionWizardVisible = permissionWizardVisible.value,
                permissionWizardStep = permissionWizardStep.value,
                onPermissionWizardVisibleChange = { visible ->
                    setWizardVisible(visible, if (visible) 0 else permissionWizardStep.value)
                },
                onPermissionWizardStepChange = { setWizardVisible(true, it) },
                updateChecking = updateChecking.value,
                updateCheckedOnce = updateCheckedOnce.value,
                updateVersionName = updateInfo.value?.versionName,
                updateDialogVisible = updateDialogVisible.value,
                updateNotes = updateInfo.value?.notes.orEmpty(),
                updateDownloading = updateDownloading.value,
                updateProgress = updateProgress.value,
                onCheckUpdate = { checkUpdate(userTriggered = true) },
                onDownloadUpdate = ::downloadUpdate,
                onDismissUpdateDialog = { updateDialogVisible.value = false },
                onOpenAppSettings = ::openAppSettings,
                onRequestBatteryExemption = ::requestBatteryExemption,
                onOpenNotificationSettings = ::openNotificationSettings,
                onOpenAutostartSettings = ::openAutostartSettings,
                onMessageShown = { operationMessage.value = null },
                onRefreshApps = { loadInstalledApps(notify = true) },
                onCreateClone = ::createClone,
                onOpenClone = ::openClone,
                onStopClone = ::stopClone,
                onPinShortcut = ::pinClone,
                onRenameClone = ::renameClone,
                onPickCloneIcon = ::pickCloneIcon,
                onResetCloneIcon = ::resetCloneIcon,
                onClearClone = ::clearClone,
                onDeleteClone = ::deleteClone,
                onToggleClone = ::toggleClone,
                onGlobalAutoRestoreChange = ::updateGlobalAutoRestore,
                onRestartAll = ::restartAll,
                onOpenPermissionGuide = ::openPermissionGuide,
                onActivate = ::activatePro,
                onDeviceCodeCopied = {
                    operationMessage.value = "设备码已复制，可直接发给开发者"
                },
            )
        }
    }

    private fun loadInstalledApps(notify: Boolean = false) {
        if (isRefreshingApps.value) return
        isRefreshingApps.value = true
        worker.execute {
            val pm = packageManager
            val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            val result = pm.queryIntentActivities(query, 0)
                .asSequence()
                .mapNotNull { it.activityInfo }
                .filter { it.packageName != packageName }
                .distinctBy { it.packageName }
                .mapNotNull { activity ->
                    try {
                        val info: ApplicationInfo = pm.getApplicationInfo(activity.packageName, 0)
                        InstalledAppItem(info.packageName, info.loadLabel(pm).toString())
                    } catch (_: PackageManager.NameNotFoundException) {
                        null
                    }
                }
                .sortedBy { it.label.lowercase() }
                .toList()
            runOnUiThread {
                apps.value = result
                isRefreshingApps.value = false
                if (notify) operationMessage.value = "应用列表已刷新，共 ${result.size} 个应用"
            }
        }
    }

    private fun activatePro(code: String): Boolean {
        val ok = runCatching { SupportInfo.activate(this, code) }.getOrDefault(false)
        if (ok) {
            isPro.value = true
            operationMessage.value = "已解锁完整功能：分身数量不再限制"
        } else {
            operationMessage.value = "解锁码不正确，请核对设备码后重新获取"
        }
        return ok
    }

    private fun createClone(app: InstalledAppItem) {
        if (isWorking.value) return
        if (!SupportInfo.isPro(this)) {
            val current = clones.value
            if (current.size >= SupportInfo.FREE_MAX_CLONES) {
                operationMessage.value =
                    "免费版最多 ${SupportInfo.FREE_MAX_CLONES} 个分身，捐赠 20 元后可无限创建（见“支持”页）"
                return
            }
            if (current.count { it.packageName == app.packageName } >= SupportInfo.FREE_MAX_PER_APP) {
                operationMessage.value =
                    "免费版同一应用最多 ${SupportInfo.FREE_MAX_PER_APP} 个分身，捐赠 20 元后可继续添加"
                return
            }
        }
        isWorking.value = true
        worker.execute {
            var userId = -1
            try {
                userId = store.nextUserId()
                val core = BlackBoxCore.get()
                core.createUser(userId)
                val result = core.installPackageAsUser(app.packageName, userId)
                if (!result.success) throw IllegalStateException(result.msg ?: "引擎安装失败")
                val number = store.list().count { it.packageName == app.packageName } + 1
                val clone = CloneItem(
                    id = UUID.randomUUID().toString(),
                    packageName = app.packageName,
                    label = "${app.label} 分身$number",
                    engineUserId = userId,
                    autoRestore = globalAutoRestore.value,
                    createdAt = System.currentTimeMillis(),
                )
                store.add(clone)
                runOnUiThread {
                    clones.value = store.list()
                    isWorking.value = false
                    val shortcut = CloneShortcutManager.addToHome(this, clone)
                    operationMessage.value = when (shortcut) {
                        CloneShortcutManager.Result.DIALOG ->
                            "分身创建成功，请在系统弹窗中确认“添加到桌面”"
                        CloneShortcutManager.Result.INSTALLED ->
                            "分身创建成功，已向桌面发送添加入口"
                        CloneShortcutManager.Result.FAILED ->
                            "分身创建成功，但桌面入口没加上"
                    }
                    if (shortcut == CloneShortcutManager.Result.FAILED) {
                        showShortcutGuideDialog()
                    }
                }
            } catch (error: Throwable) {
                if (userId >= 0) {
                    runCatching {
                        BlackBoxCore.get().uninstallPackageAsUser(app.packageName, userId)
                        BlackBoxCore.get().deleteUser(userId)
                    }
                }
                showError("创建失败", error)
            }
        }
    }

    private fun pinClone(clone: CloneItem) {
        when (CloneShortcutManager.addToHome(this, clone)) {
            CloneShortcutManager.Result.DIALOG ->
                operationMessage.value = "请在系统弹窗中确认“添加到桌面”"
            CloneShortcutManager.Result.INSTALLED ->
                operationMessage.value = "已向桌面发送添加请求；若桌面没出现，说明「桌面快捷方式」权限没允许，请到 设置-应用管理-英达分身-权限 里打开"
            CloneShortcutManager.Result.FAILED -> {
                operationMessage.value = "桌面入口没加上"
                showShortcutGuideDialog()
            }
        }
    }

    private fun showShortcutGuideDialog() {
        android.app.AlertDialog.Builder(this)
            .setTitle("桌面入口没加上")
            .setMessage(
                "手机系统或桌面限制了「创建桌面快捷方式」。\n\n" +
                    "小米 / 红米 / POCO：设置 → 应用设置 → 应用管理 → 英达分身 → 权限管理 → 桌面快捷方式，选「允许」；\n" +
                    "其他机型：设置 → 应用 → 英达分身 → 权限，找到桌面快捷方式相关开关打开。\n\n" +
                    "开完权限后，回到应用点卡片上的「桌面入口」再试一次。"
            )
            .setPositiveButton("去应用设置") { _, _ -> openAppSettings() }
            .setNegativeButton("知道了", null)
            .show()
    }

    private fun openAppSettings() {
        runCatching {
            startActivity(
                Intent(
                    android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    android.net.Uri.parse("package:$packageName"),
                ),
            )
        }
    }

    private fun renameClone(clone: CloneItem, newName: String) {
        val label = newName.trim()
        if (label.isEmpty()) {
            operationMessage.value = "分身名称不能为空"
            return
        }
        if (label.length > 40) {
            operationMessage.value = "分身名称最多 40 个字符"
            return
        }
        updateClonePresentation(clone, label, clone.iconPath)
    }

    private fun pickCloneIcon(clone: CloneItem) {
        if (isWorking.value) return
        iconTargetCloneId = clone.id
        iconPicker.launch(arrayOf("image/*"))
    }

    private fun resetCloneIcon(clone: CloneItem) {
        updateClonePresentation(clone, clone.label, null)
    }

    private fun updateClonePresentation(clone: CloneItem, label: String, iconPath: String?) {
        val updated = clone.copy(
            label = label,
            iconPath = iconPath,
            shortcutId = UUID.randomUUID().toString(),
        )
        CloneShortcutManager.disable(this, clone.shortcutId, "入口已更新，请使用新的桌面快捷方式")
        store.update(updated)
        clones.value = store.list()
        operationMessage.value = when (CloneShortcutManager.addToHome(this, updated)) {
            CloneShortcutManager.Result.DIALOG -> "名称和图标已保存，请确认添加新的桌面入口"
            CloneShortcutManager.Result.INSTALLED -> "名称和图标已保存，已尝试更新桌面入口"
            CloneShortcutManager.Result.FAILED -> "名称和图标已保存；桌面入口没加上"
        }
    }

    private fun clearClone(clone: CloneItem) {
        if (isWorking.value) return
        isWorking.value = true
        worker.execute {
            try {
                BlackBoxCore.get().clearPackage(clone.packageName, clone.engineUserId)
                runOnUiThread {
                    isWorking.value = false
                    operationMessage.value = "已清除 ${clone.label} 的数据"
                }
            } catch (error: Throwable) {
                showError("清数据失败", error)
            }
        }
    }

    private fun deleteClone(clone: CloneItem) {
        if (isWorking.value) return
        isWorking.value = true
        worker.execute {
            try {
                BlackBoxCore.get().uninstallPackageAsUser(clone.packageName, clone.engineUserId)
                BlackBoxCore.get().deleteUser(clone.engineUserId)
                store.remove(clone.id)
                CloneShortcutManager.disable(this, clone.shortcutId)
                CloneShortcutManager.removeLegacyShortcut(this, clone)
                CloneIconImporter.delete(this, clone.id)
                runOnUiThread {
                    clones.value = store.list()
                    isWorking.value = false
                    operationMessage.value = "已删除 ${clone.label}"
                }
            } catch (error: Throwable) {
                showError("删除失败", error)
            }
        }
    }

    private fun toggleClone(clone: CloneItem, enabled: Boolean) {
        store.update(clone.copy(autoRestore = enabled))
        clones.value = store.list()
    }

    private fun updateGlobalAutoRestore(enabled: Boolean) {
        globalAutoRestore.value = enabled
        getSharedPreferences("settings", MODE_PRIVATE).edit().putBoolean("globalAutoRestore", enabled).apply()
        operationMessage.value = if (enabled) "新建分身将默认开启保活" else "新建分身将默认不保活"
    }

    private fun restartAll() {
        if (clones.value.isEmpty()) {
            operationMessage.value = "暂无需要关闭的分身"
            return
        }
        if (isWorking.value) return
        isWorking.value = true
        worker.execute {
            val killed = killCloneProcesses(clones.value.map { it.packageName }.toSet())
            runOnUiThread {
                isWorking.value = false
                operationMessage.value = if (killed == 0) {
                    "全部分身当前未在运行"
                } else {
                    "已关闭全部后台分身（清理 $killed 个进程），再次打开即可重新启动"
                }
            }
        }
    }

    private fun openPermissionGuide() {
        requestBatteryExemption()
    }

    /** 申请「不受电池优化限制」，没有系统弹窗时退回应用信息页。 */
    private fun requestBatteryExemption() {
        val power = getSystemService(PowerManager::class.java)
        if (power != null && power.isIgnoringBatteryOptimizations(packageName)) {
            operationMessage.value = "电池优化已经是「不受限制」，不用再设"
            return
        }
        val request = Intent(
            Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
            Uri.parse("package:$packageName"),
        )
        val opened = tryOpen(request)
        if (opened) {
            operationMessage.value = "在弹窗里点「允许」，电池优化就关掉了"
            return
        }
        openAppSettings()
        operationMessage.value = "在这页把「耗电管理 / 电池优化」改成不受限制"
    }

    /** 只有系统真的能接收这个页面时才跳转，跳不动就返回 false，避免「点了没反应」。 */
    private fun tryOpen(intent: Intent): Boolean {
        val canOpen = runCatching {
            intent.resolveActivity(packageManager) != null
        }.getOrDefault(false)
        if (!canOpen) return false
        return runCatching { startActivity(intent) }.isSuccess
    }

    private fun openNotificationSettings() {
        val direct = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
            putExtra("android.provider.extra.APP_UID", applicationInfo.uid)
        }
        if (tryOpen(direct)) {
            operationMessage.value = "把「允许通知」打开"
            return
        }
        // 华为等机型不认这个页面，退回应用信息页，通知开关就在那一页
        openAppSettings()
        operationMessage.value = "在这页找到「通知」并允许；没有的话到手机管家里给英达分身开通知"
    }


    /** 自启动各家入口都不一样，先按品牌猜，猜不到就回退到应用信息页。 */
    private fun openAutostartSettings() {
        val candidates = listOf(
            // 小米 / 红米
            Intent().setComponent(
                android.content.ComponentName(
                    "com.miui.securitycenter",
                    "com.miui.permcenter.autostart.AutoStartManagementActivity",
                ),
            ),
            // 华为 / 荣耀
            Intent().setComponent(
                android.content.ComponentName(
                    "com.huawei.systemmanager",
                    "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity",
                ),
            ),
            // OPPO / 一加
            Intent().setComponent(
                android.content.ComponentName(
                    "com.coloros.safecenter",
                    "com.coloros.safecenter.permission.startup.StartupAppListActivity",
                ),
            ),
            // vivo
            Intent().setComponent(
                android.content.ComponentName(
                    "com.vivo.permissionmanager",
                    "com.vivo.permissionmanager.activity.BgStartUpManagerActivity",
                ),
            ),
        )
        for (intent in candidates) {
            if (tryOpen(intent)) {
                operationMessage.value = "在列表里找到「英达分身」，把自启动 / 关联启动打开"
                return
            }
        }
        openAppSettings()
        operationMessage.value = "这台手机的自启动入口没找到，请在应用信息或手机管家里手动允许自启动"
    }

    private fun openClone(clone: CloneItem) {
        if (isWorking.value) return
        isWorking.value = true
        worker.execute {
            val launched = runCatching {
                BlackBoxCore.get().launchApk(clone.packageName, clone.engineUserId)
            }.getOrDefault(false)
            runOnUiThread {
                isWorking.value = false
                if (launched) {
                    finish()
                } else {
                    operationMessage.value = "${clone.label} 启动失败，请先关闭该分身再重新打开"
                }
            }
        }
    }

    private fun stopClone(clone: CloneItem) {
        if (isWorking.value) return
        isWorking.value = true
        worker.execute {
            val killed = killCloneProcesses(setOf(clone.packageName))
            runOnUiThread {
                isWorking.value = false
                operationMessage.value = if (killed == 0) {
                    "${clone.label} 当前未在运行"
                } else {
                    "已关闭 ${clone.label}"
                }
            }
        }
    }


    /**
     * 只结束同一 uid 下、命令行属于目标包的虚拟进程，不触碰本机已原生安装的同一款应用。
     */
    private fun killCloneProcesses(packages: Set<String>): Int {
        if (packages.isEmpty()) return 0
        val myUid = android.os.Process.myUid()
        val myPid = android.os.Process.myPid()
        var killed = 0
        File("/proc").listFiles()?.forEach { dir ->
            val pid = dir.name.toIntOrNull() ?: return@forEach
            if (pid == myPid) return@forEach
            val ownerUid = runCatching {
                android.system.Os.stat(dir.absolutePath).st_uid
            }.getOrDefault(-1)
            if (ownerUid != myUid) return@forEach
            val cmdline = runCatching {
                File(dir, "cmdline").readText().trim('\u0000', '\n')
            }.getOrNull().orEmpty()
            if (cmdline.isEmpty() || cmdline.startsWith(packageName)) return@forEach
            val matched = packages.any { pkg ->
                cmdline == pkg || cmdline.startsWith("$pkg:")
            }
            if (!matched) return@forEach
            if (runCatching {
                    android.os.Process.sendSignal(pid, android.os.Process.SIGNAL_KILL)
                }.isSuccess
            ) {
                killed++
            }
        }
        return killed
    }

    private fun handleDesktopLaunch(intent: Intent): Boolean {
        if (intent.action != CloneLaunchContract.ACTION_LAUNCH) return false
        val id = intent.getStringExtra(CloneLaunchContract.EXTRA_CLONE_ID)
        val clone = store.list().firstOrNull { it.id == id }
        if (clone == null) {
            Toast.makeText(this, "此桌面入口对应的分身已删除", Toast.LENGTH_LONG).show()
            finish()
            return true
        }
        worker.execute {
            try {
                val launched = BlackBoxCore.get().launchApk(clone.packageName, clone.engineUserId)
                runOnUiThread {
                    if (launched) {
                        finish()
                    } else {
                        Toast.makeText(this, "分身启动失败，请稍后重试", Toast.LENGTH_LONG).show()
                        showManagementUi()
                    }
                }
            } catch (error: Throwable) {
                runOnUiThread {
                    Toast.makeText(this, "启动失败：${safeMessage(error)}", Toast.LENGTH_LONG).show()
                    showManagementUi()
                }
            }
        }
        return true
    }

    private fun showError(prefix: String, error: Throwable) {
        runOnUiThread {
            isWorking.value = false
            clones.value = store.list()
            operationMessage.value = "$prefix：${safeMessage(error)}"
        }
    }

    private fun safeMessage(error: Throwable): String =
        (error.message ?: error.javaClass.simpleName).replace(Regex("[0-9a-fA-F]{32,}"), "<已脱敏>")

    override fun onStart() {
        super.onStart()
        if (::store.isInitialized) {
            globalAutoRestore.value = getSharedPreferences("settings", MODE_PRIVATE)
                .getBoolean("globalAutoRestore", true)
        }
    }

    override fun onDestroy() {
        worker.shutdown()
        super.onDestroy()
    }
}

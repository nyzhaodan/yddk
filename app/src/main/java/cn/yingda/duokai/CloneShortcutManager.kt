package cn.yingda.duokai

import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.drawable.Icon
import android.os.Build

object CloneShortcutManager {
    enum class Result {
        /** 已经弹出系统「添加到桌面」确认框（Android 8.0+ 的官方接口）。 */
        DIALOG,

        /** 系统不支持官方接口，已改走老的桌面广播方式，多数国产桌面会直接加上。 */
        INSTALLED,

        /** 两种方式都没成，通常是系统或桌面限制了「创建桌面快捷方式」。 */
        FAILED,
    }

    // 小米 / 红米 / POCO 的系统桌面一般不响应官方固定快捷方式接口：
    // 接口返回「支持」，但确认框不会弹出来。这类机型直接走老的广播方式。
    private val LEGACY_LAUNCHERS = setOf("xiaomi", "redmi", "poco")

    fun addToHome(context: Context, clone: CloneItem): Result {
        val preferLegacy = Build.MANUFACTURER.lowercase() in LEGACY_LAUNCHERS

        if (preferLegacy && installLegacyShortcut(context, clone)) {
            return Result.INSTALLED
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(ShortcutManager::class.java)
            if (manager.isRequestPinShortcutSupported) {
                val requested = runCatching {
                    manager.requestPinShortcut(buildShortcut(context, clone), null)
                }.getOrDefault(false)
                if (requested) return Result.DIALOG
            }
        }

        if (!preferLegacy && installLegacyShortcut(context, clone)) {
            return Result.INSTALLED
        }
        return Result.FAILED
    }

    private fun buildShortcut(context: Context, clone: CloneItem): ShortcutInfo =
        ShortcutInfo.Builder(context, clone.shortcutId)
            .setShortLabel(clone.label)
            .setLongLabel("${clone.label} · 英达分身")
            .setIcon(Icon.createWithBitmap(loadShortcutIcon(context, clone)))
            .setIntent(
                CloneLaunchContract.intent(context, clone)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
            .build()

    /**
     * 老接口：发一个 com.android.launcher.action.INSTALL_SHORTCUT 广播。
     * 国产桌面对它兼容性比官方接口好，缺点是桌面可以选择不理，发出去没有回执。
     */
    private fun installLegacyShortcut(context: Context, clone: CloneItem): Boolean =
        runCatching {
            val shortcutIntent = CloneLaunchContract.intent(context, clone).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            val intent = Intent(ACTION_INSTALL_SHORTCUT).apply {
                putExtra(Intent.EXTRA_SHORTCUT_INTENT, shortcutIntent)
                putExtra(Intent.EXTRA_SHORTCUT_NAME, clone.label)
                putExtra(Intent.EXTRA_SHORTCUT_ICON, loadShortcutIcon(context, clone))
                putExtra("duplicate", false)
            }
            context.sendBroadcast(intent)
            true
        }.getOrDefault(false)

    private fun loadShortcutIcon(context: Context, clone: CloneItem): Bitmap {
        clone.iconPath?.let { path ->
            BitmapFactory.decodeFile(path)?.let { return it }
        }
        val iconDrawable = context.packageManager.getApplicationIcon(clone.packageName)
        val size = (72 * context.resources.displayMetrics.density).toInt().coerceAtLeast(144)
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        iconDrawable.setBounds(0, 0, size, size)
        iconDrawable.draw(Canvas(bitmap))
        return bitmap
    }

    fun removeLegacyShortcut(context: Context, clone: CloneItem) {
        runCatching {
            val shortcutIntent = CloneLaunchContract.intent(context, clone)
            val intent = Intent(ACTION_UNINSTALL_SHORTCUT).apply {
                putExtra(Intent.EXTRA_SHORTCUT_INTENT, shortcutIntent)
                putExtra(Intent.EXTRA_SHORTCUT_NAME, clone.label)
            }
            context.sendBroadcast(intent)
        }
    }

    fun disable(context: Context, shortcutId: String, reason: String = "此分身已删除") {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(ShortcutManager::class.java)
        runCatching { manager.disableShortcuts(listOf(shortcutId), reason) }
    }

    private const val ACTION_INSTALL_SHORTCUT = "com.android.launcher.action.INSTALL_SHORTCUT"
    private const val ACTION_UNINSTALL_SHORTCUT = "com.android.launcher.action.UNINSTALL_SHORTCUT"
}

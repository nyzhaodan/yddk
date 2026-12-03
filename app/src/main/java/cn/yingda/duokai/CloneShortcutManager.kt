package cn.yingda.duokai

import android.content.Context
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Rect
import android.graphics.drawable.Icon
import android.os.Build

object CloneShortcutManager {
    fun requestPin(context: Context, clone: CloneItem): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        val manager = context.getSystemService(ShortcutManager::class.java)
        if (!manager.isRequestPinShortcutSupported) return false
        val bitmap = loadShortcutIcon(context, clone)
        val shortcut = ShortcutInfo.Builder(context, clone.shortcutId)
            .setShortLabel(clone.label)
            .setLongLabel("${clone.label} · 英达分身")
            .setIcon(Icon.createWithBitmap(bitmap))
            .setIntent(CloneLaunchContract.intent(context, clone))
            .build()
        return manager.requestPinShortcut(shortcut, null)
    }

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

    fun disable(context: Context, shortcutId: String, reason: String = "此分身已删除") {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(ShortcutManager::class.java)
        runCatching { manager.disableShortcuts(listOf(shortcutId), reason) }
    }
}

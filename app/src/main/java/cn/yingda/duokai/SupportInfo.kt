package cn.yingda.duokai

import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import java.security.MessageDigest
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * 支持页与授权相关的基础信息。
 *
 * 设备码只用应用作用域的 ANDROID_ID、包名和签名摘要做哈希，
 * 不读取 IMEI、序列号、手机号，也不联网。
 */
object SupportInfo {
    private const val PREFS = "donation"
    private const val KEY_PRO = "pro"
    private const val KEY_ACTIVATED_AT = "activated_at"

    // 解锁码由设备码与固定口令做 HMAC 得出，离线也能校验。
    // 口令来自本地 license.properties（构建时写入 BuildConfig），仓库里没有。
    private val LICENSE_SECRET: String = BuildConfig.LICENSE_SECRET

    const val FREE_MAX_CLONES = 3
    const val FREE_MAX_PER_APP = 2

    /** 形如 YD-ABCD-EFGH-IJKL-2345 的短码，便于口头或文字转述。 */
    fun deviceCode(context: Context): String {
        val androidId = runCatching {
            Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        }.getOrNull().orEmpty()
        val signature = runCatching { signatureDigest(context) }.getOrNull().orEmpty()
        val raw = buildString {
            append(androidId)
            append('|')
            append(context.packageName)
            append('|')
            append(signature)
        }
        val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray())
        val hex = digest.joinToString("") { String.format("%02X", it) }
        return "YD-" + hex.take(20).chunked(4).joinToString("-")
    }

    private fun signatureDigest(context: Context): String {
        val pm = context.packageManager
        val info = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
        val signer = info.signingInfo?.apkContentsSigners?.firstOrNull() ?: return ""
        val bytes = MessageDigest.getInstance("SHA-256").digest(signer.toByteArray())
        return bytes.joinToString("") { String.format("%02X", it) }
    }

    /** 由设备码推出的解锁码，格式 YDP-XXXX-XXXX-XXXX。 */
    fun activationCode(context: Context): String {
        if (LICENSE_SECRET.isBlank()) return ""
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(LICENSE_SECRET.toByteArray(), "HmacSHA256"))
        val raw = mac.doFinal(deviceCode(context).toByteArray())
        val hex = raw.joinToString("") { String.format("%02X", it) }.take(12).uppercase()
        return "YDP-" + hex.chunked(4).joinToString("-")
    }

    fun isPro(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_PRO, false)

    fun activatedAt(context: Context): Long =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getLong(KEY_ACTIVATED_AT, 0L)

    /** 校验用户输入，通过后写入本机。只看字母数字，忽略大小写与连字符。 */
    fun activate(context: Context, input: String): Boolean {
        val normalized = input.uppercase().replace(Regex("[^0-9A-Z]"), "")
        val expected = activationCode(context).uppercase().replace(Regex("[^0-9A-Z]"), "")
        if (normalized.isEmpty() || normalized != expected) return false
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_PRO, true)
            .putLong(KEY_ACTIVATED_AT, System.currentTimeMillis())
            .apply()
        return true
    }
}

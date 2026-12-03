package cn.yingda.duokai

data class InstalledAppItem(
    val packageName: String,
    val label: String,
)

data class CloneItem(
    val id: String,
    val packageName: String,
    val label: String,
    val engineUserId: Int,
    val autoRestore: Boolean,
    val createdAt: Long,
    val shortcutId: String = id,
    val iconPath: String? = null,
)

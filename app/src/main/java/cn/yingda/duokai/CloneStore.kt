package cn.yingda.duokai

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class CloneStore(context: Context) {
    private val preferences = context.getSharedPreferences("clone_records", Context.MODE_PRIVATE)

    @Synchronized
    fun list(): List<CloneItem> {
        val array = JSONArray(preferences.getString(KEY_ITEMS, "[]"))
        return buildList {
            for (index in 0 until array.length()) {
                val item = array.getJSONObject(index)
                add(
                    CloneItem(
                        id = item.getString("id"),
                        packageName = item.getString("packageName"),
                        label = item.getString("label"),
                        engineUserId = item.getInt("engineUserId"),
                        autoRestore = item.optBoolean("autoRestore", true),
                        createdAt = item.getLong("createdAt"),
                        shortcutId = item.optString("shortcutId", item.getString("id")),
                        iconPath = item.optString("iconPath").ifBlank { null },
                    ),
                )
            }
        }
    }

    @Synchronized
    fun add(item: CloneItem) {
        save(list() + item)
    }

    @Synchronized
    fun update(item: CloneItem) {
        save(list().map { if (it.id == item.id) item else it })
    }

    @Synchronized
    fun remove(id: String) {
        save(list().filterNot { it.id == id })
    }

    @Synchronized
    fun nextUserId(): Int {
        // 引擎把 0 号虚拟用户当作宿主自身身份，为免与宿主混淆，分身编号从 1 开始。
        val minimum = (list().maxOfOrNull { it.engineUserId } ?: 0) + 1
        val next = maxOf(minimum, preferences.getInt(KEY_NEXT_USER_ID, 1))
        if (!preferences.edit().putInt(KEY_NEXT_USER_ID, next + 1).commit()) {
            throw IllegalStateException("无法分配分身编号")
        }
        return next
    }

    private fun save(items: List<CloneItem>) {
        val array = JSONArray()
        items.forEach { item ->
            array.put(
                JSONObject()
                    .put("id", item.id)
                    .put("packageName", item.packageName)
                    .put("label", item.label)
                    .put("engineUserId", item.engineUserId)
                    .put("autoRestore", item.autoRestore)
                    .put("createdAt", item.createdAt)
                    .put("shortcutId", item.shortcutId)
                    .put("iconPath", item.iconPath ?: ""),
            )
        }
        if (!preferences.edit().putString(KEY_ITEMS, array.toString()).commit()) {
            throw IllegalStateException("无法保存分身记录")
        }
    }

    private companion object {
        const val KEY_ITEMS = "items"
        const val KEY_NEXT_USER_ID = "next_user_id"
    }
}

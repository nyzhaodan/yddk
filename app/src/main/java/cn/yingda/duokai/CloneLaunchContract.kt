package cn.yingda.duokai

import android.content.Context
import android.content.Intent

object CloneLaunchContract {
    const val ACTION_LAUNCH = "cn.yingda.duokai.action.LAUNCH_CLONE"
    const val EXTRA_CLONE_ID = "clone_id"

    fun intent(context: Context, clone: CloneItem): Intent =
        Intent(context, MainActivity::class.java)
            .setAction(ACTION_LAUNCH)
            .putExtra(EXTRA_CLONE_ID, clone.id)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
}

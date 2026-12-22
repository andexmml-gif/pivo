package com.pivo.app.update

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.annotation.RawRes
import com.pivo.app.R

enum class PivoSoundOption(
    val id: String,
    val title: String,
    @RawRes val rawResId: Int
) {
    MESSAGE_TONE("message_tone", "Message Tone", R.raw.message_tone),
    MESSAGE_AYA("message_aya", "Message Aya", R.raw.message_aya),
    GUN_SOUND("gun_sound", "Gun Sound", R.raw.gun_sound),
    FAAHHHH_MESSAGE("faahhhh_message", "Faahhhh Message", R.raw.faahhhh_message),
    OH_NO("oh_no", "Oh No", R.raw.oh_no),
    PIKACHU_LOFI("pikachu_lofi", "Pikachu Lofi", R.raw.pikachu_lofi),
    PING("ping", "Ping", R.raw.ping),
    YOU_GOT_A_MESSAGE("you_got_a_message", "You Got a Message", R.raw.you_got_a_message),
    PIKACHU("pikachu", "Pikachu", R.raw.pikachu),
    MAGIC_TONE("magic_tone", "Magic Tone", R.raw.magic_tone),
    AREEH_YAR_EK_OR_MESSAGE("areeh_yar_ek_or_message", "Areeh Yar Ek Or Message", R.raw.areeh_yar_ek_or_message);

    companion object {
        fun fromId(id: String?): PivoSoundOption =
            entries.firstOrNull { it.id == id } ?: MESSAGE_TONE
    }
}

object PivoNotificationSounds {
    private const val PREFS_NAME = "pivo_notif_prefs"
    private const val KEY_SOUND_ID = "selected_sound_id"

    fun getSelectedSound(context: Context): PivoSoundOption {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return PivoSoundOption.fromId(prefs.getString(KEY_SOUND_ID, PivoSoundOption.MESSAGE_TONE.id))
    }

    fun setSelectedSound(context: Context, option: PivoSoundOption) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SOUND_ID, option.id)
            .apply()
        ensureAllChannels(context)
    }

    fun ensureAllChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val categories = listOf(
            "chat" to "Messages",
            "update" to "Updates",
            "reels" to "Reels",
            "system" to "System"
        )
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        for ((prefix, label) in categories) {
            for (sound in PivoSoundOption.entries) {
                val channelId = channelIdFor(prefix, sound)
                if (manager.getNotificationChannel(channelId) == null) {
                    val soundUri = Uri.parse("android.resource://${context.packageName}/${sound.rawResId}")
                    val ch = NotificationChannel(
                        channelId,
                        "$label · ${sound.title}",
                        NotificationManager.IMPORTANCE_HIGH
                    ).apply {
                        setSound(soundUri, attrs)
                    }
                    manager.createNotificationChannel(ch)
                }
            }
        }
    }

    fun channelIdFor(categoryPrefix: String, sound: PivoSoundOption = PivoSoundOption.MESSAGE_TONE): String =
        "alert_${categoryPrefix}_${sound.id}_v2"

    fun activeChannelId(context: Context, categoryPrefix: String): String {
        val selected = getSelectedSound(context)
        ensureAllChannels(context)
        return channelIdFor(categoryPrefix, selected)
    }
}

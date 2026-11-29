package app.deltacord.manager.domain.manager

import android.content.Context
import android.os.Build
import android.os.Environment
import androidx.annotation.StringRes
import app.deltacord.manager.BuildConfig
import app.deltacord.manager.R
import app.deltacord.manager.domain.manager.base.BasePreferenceManager
import app.deltacord.manager.utils.DiscordVersion
import java.io.File
import java.util.concurrent.TimeUnit

class PreferenceManager(context: Context) :
    BasePreferenceManager(context.getSharedPreferences("prefs", Context.MODE_PRIVATE)) {

    val DEFAULT_MODULE_LOCATION =
        ((context.externalCacheDir ?: context.cacheDir)).resolve("xposed.apk")

    var packageName by stringPreference("package_name", BuildConfig.MODDED_APP_PACKAGE_NAME)

    var appName by stringPreference("app_name", BuildConfig.MOD_NAME)

    var discordVersion by stringPreference("discord_version", "")

    var moduleVersion by stringPreference("module_version", "")

    var patchIcon by booleanPreference("patch_icon", true)

    /** Background color of the patched app icon, as a hex string like #000000. */
    var iconColor by stringPreference("icon_color", "#000000")

    /** Image picked by the user for the patched app icon. Used when the file exists. */
    val customIconFile: File = context.filesDir.resolve("custom_icon.png")

    /** Your own text sound for the Manager's typing, if you picked one (kept only on this phone). */
    val customTextSoundFile: File = context.filesDir.resolve(TEXT_SOUND_FILE)

    var debuggable by booleanPreference("debuggable", false)

    var mirror by enumPreference("mirror", Mirror.DEFAULT)

    var monet by booleanPreference("monet", false)

    var isDeveloper by booleanPreference("is_developer", false)

    var autoClearCache by booleanPreference("auto_clear_cache", true)

    var theme by enumPreference("theme", Theme.DELTARUNE)

    var channel by enumPreference("channel", DiscordVersion.Type.STABLE)

    var updateDuration by enumPreference("update_duration", UpdateCheckerDuration.HOURLY)

    var moduleLocation by filePreference("module_location", DEFAULT_MODULE_LOCATION)

    var installMethod by enumPreference("install_method", InstallMethod.DEFAULT)

    var logsAlternateBackground by booleanPreference("logs_alternate_bg", true)

    var logsLineWrap by booleanPreference("logs_line_wrap", false)

    var allowDowngrade by booleanPreference("allow_downgrade", false)

    var hasAskedForBatteryOpt by booleanPreference("has_asked_for_battery_opt", false)

    /** The guided first setup has been seen (or skipped). */
    var setupDone by booleanPreference("setup_done", false)

    /** Text blips and menu sounds. */
    var sounds by booleanPreference("sounds", true)

    /** The moving backdrops, sparkles, fountain and logo shimmer (replaced by [look]). */
    var flashy by booleanPreference("flashy", true)

    /** How the Manager looks: plain battle boxes, or the moving dark world. */
    var look by enumPreference("look", ManagerLook.BATTLE_BOX)

    /** Update the module by itself when a new one is out (Android still asks to confirm the install). */
    var autoUpdateModule by booleanPreference("auto_update_module", true)

    /** The module version in the installed Deltacord (saved when an install finishes). */
    var installedModule by stringPreference("installed_module", "")

    init {
        if (mirror !in Mirror.entries) {
            mirror = Mirror.DEFAULT
        }
    }
}

enum class ManagerLook(val label: String) {
    /** Black, thick white boxes and the SOUL: the game's battle screen. */
    BATTLE_BOX("Battle Box"),

    /** The moving dark world, fountain, sparkles and city. */
    DARK_WORLD("Dark World"),
}

enum class Theme(@StringRes val labelRes: Int) {
    SYSTEM(R.string.theme_system),
    LIGHT(R.string.theme_light),
    DARK(R.string.theme_dark),
    DELTARUNE(R.string.theme_deltarune)
}

enum class UpdateCheckerDuration(@StringRes val labelRes: Int, val time: Long, val unit: TimeUnit) {
    DISABLED(R.string.duration_disabled, 0, TimeUnit.SECONDS),
    QUARTERLY(R.string.duration_fifteen_min, 15, TimeUnit.MINUTES),
    HALF_HOUR(R.string.duration_half_hour, 30, TimeUnit.MINUTES),
    HOURLY(R.string.duration_hourly, 1, TimeUnit.HOURS),
    BIHOURLY(R.string.duration_bihourly, 2, TimeUnit.HOURS),
    TWICE_DAILY(R.string.duration_twice_daily, 12, TimeUnit.HOURS),
    DAILY(R.string.duration_daily, 1, TimeUnit.DAYS),
    WEEKLY(R.string.duration_weekly, 7, TimeUnit.DAYS)
}

enum class Mirror(val baseUrl: String) {
    DEFAULT("https://tracker.vendetta.rocks"),
    NEXPID("https://tracker.vd.nexpid.xyz"),
    USHIE("https://proxy.vd.ushie.dev")
}

enum class InstallMethod(@StringRes val labelRes: Int) {
    DEFAULT(R.string.default_installer),
    SHIZUKU(R.string.shizuku_installer)
}

/** Where your own text sound is kept (see [PreferenceManager.customTextSoundFile]). */
const val TEXT_SOUND_FILE = "text_sound.audio"

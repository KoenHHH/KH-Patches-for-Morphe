package app.template.patches.davx5

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.template.patches.shared.child
import app.template.patches.shared.isBright
import app.template.patches.shared.mix
import app.template.patches.shared.replaceColors
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import org.w3c.dom.Element

private val COMPATIBILITY_DAVX5 = Compatibility(
    name = "DAVx5",
    packageName = "at.bitfire.davdroid",
    description = "Open source CalDAV and CardDAV sync.",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x7CB342,
    targets = listOf(AppTarget(version = "4.5.24.1-ose"))
)

/** Compose stores a color constant in the upper half of a long. */
private fun packed(argb: Long) = argb shl 32

private fun Method.hasColors(vararg colors: Long): Boolean {
    val literals = implementation?.instructions
        ?.mapNotNull { (it as? WideLiteralInstruction)?.wideLiteral }
        ?.toSet() ?: return false
    return colors.all { packed(it) in literals }
}

// The dark colors are created by DAVx5's theme. Neither patch changes these two.
private object DarkColorsFingerprint : Fingerprint(
    name = "<clinit>",
    custom = { method, _ -> method.hasColors(0xFFF6D0D0L, 0xFFA3A3A3L) }
)

// The light colors were inlined into Material's lightColorScheme function.
private object LightColorsFingerprint : Fingerprint(
    custom = { method, _ -> method.hasColors(0xFFD71717L, 0xFFEFB6B6L) }
)

private fun replace(fingerprint: Fingerprint, colors: Map<Long, Long>) = replaceColors(
    colors.entries.associate { (from, to) -> packed(from) to packed(to) },
    fingerprint
)

// The status and navigation bars show the dark theme's window background.
private val blackBarsPatch = resourcePatch {
    execute {
        document("res/values-night/styles.xml").use { document ->
            val styles = document.getElementsByTagName("style")
            val theme = (0 until styles.length)
                .map { styles.item(it) as Element }
                .first { it.getAttribute("name") == "Theme.AppCompat.DayNight.NoActionBar" }

            listOf("android:windowBackground", "android:statusBarColor", "android:navigationBarColor")
                .forEach { name ->
                    theme.child("item", "name" to name).textContent = "@android:color/black"
                }
        }
    }
}

@Suppress("unused")
val davx5AmoledPatch = bytecodePatch(
    name = "AMOLED Black Theme",
    description = "Makes the dark theme pure black.",
    default = true
) {
    compatibleWith(COMPATIBILITY_DAVX5)
    dependsOn(blackBarsPatch)

    execute {
        replace(
            DarkColorsFingerprint,
            mapOf(
                0xFF1A1A1AL to 0xFF000000L, // background
                0xFF292929L to 0xFF000000L, // surface, top bar
                0xFF333333L to 0xFF000000L,
                0xFF141414L to 0xFF000000L,
                0xFF1F1F1FL to 0xFF0D0D0DL,
                0xFF3A3A3AL to 0xFF0D0D0DL,
                0xFF363636L to 0xFF161616L,
                0xFF383838L to 0xFF121212L,
                0xFF434343L to 0xFF1C1C1CL // cards stay visible
            )
        )
    }
}

@Suppress("unused")
val davx5AccentPatch = bytecodePatch(
    name = "Accent Color",
    description = "Changes the accent color. Pick it in the patch options.",
    default = true
) {
    compatibleWith(COMPATIBILITY_DAVX5)

    val accentColor by stringOption(
        key = "accentColor",
        default = "#E91E63",
        values = mapOf(
            "Pink" to "#E91E63",
            "Red" to "#F44336",
            "Orange" to "#FF9800",
            "Green" to "#4CAF50",
            "Blue" to "#2196F3",
            "Purple" to "#9C27B0"
        ),
        title = "Accent color",
        description = "A hex color such as #E91E63.",
        required = true,
        validator = { it != null && Regex("#?[0-9a-fA-F]{6}").matches(it) }
    )

    execute {
        val black = 0xFF000000L
        val white = 0xFFFFFFFFL
        val accent = black or accentColor!!.removePrefix("#").toLong(16)
        val onAccent = if (isBright(accent)) black else white
        // Darken bright colors for the light theme, so they stay readable on white.
        val onLight = if (isBright(accent)) mix(accent, black, 0.35) else accent
        val tint = mix(accent, white, 0.6)
        val deep = mix(accent, black, 0.8)

        val light = mutableMapOf<Long, Long>()
        listOf(0xFF7CB342L, 0xFFFF7F2AL, 0xFF658A24L).forEach { light[it] = onLight }
        listOf(0xFFB4E47DL, 0xFFFFA565L, 0xFFB0D08EL).forEach { light[it] = tint }
        listOf(0xFF232D18L, 0xFF3A271BL, 0xFF263015L).forEach { light[it] = deep }
        replace(LightColorsFingerprint, light)

        val dark = mutableMapOf<Long, Long>()
        // Primary, secondary, tertiary, their containers and the dividers.
        listOf(0xFFC4E3A4L, 0xFFE5C3ACL, 0xFFC6E597L, 0xFF7CB342L, 0xFFFF7F2AL, 0xFF658A24L)
            .forEach { dark[it] = accent }
        listOf(0xFF2B4310L, 0xFF3E332EL, 0xFF4B661BL, 0xFFEDF5E4L, 0xFFFFEADBL, 0xFFF0F8E2L)
            .forEach { dark[it] = onAccent }
        replace(DarkColorsFingerprint, dark)
    }
}

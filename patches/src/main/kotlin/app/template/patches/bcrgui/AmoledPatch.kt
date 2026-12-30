package app.template.patches.bcrgui

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.rawResourcePatch

private val COMPATIBILITY_BCR_GUI = Compatibility(
    name = "BCR-GUI",
    packageName = "com.github.nicorac.bcrgui",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x43A047,
    targets = listOf(AppTarget(version = null), AppTarget(version = "1.16.3"))
)

// Appended after the app's own CSS. Also covers light mode, so the app is always black.
private val AMOLED_CSS = """

html body, html body.dark {
  color-scheme: dark;
  --ion-background-color: #000 !important;
  --ion-background-color-rgb: 0,0,0 !important;
  --ion-text-color: #dfdfdf !important;
  --ion-text-color-rgb: 223,223,223 !important;
  --ion-toolbar-background: #000 !important;
  --ion-toolbar-color: #dfdfdf !important;
  --ion-toolbar-color-rgb: 223,223,223 !important;
  --ion-item-background: #000 !important;
  --ion-item-background-selected: #0d0d0d !important;
  --ion-card-background: #000 !important;
  --player-background-color: #000 !important;
""" + (1..19).joinToString("") {
    // Neutral greys instead of the green-tinted steps: step 50 is darkest, 950 lightest.
    val v = it * 255 / 20
    "  --ion-color-step-${it * 50}: rgb($v,$v,$v) !important;\n"
} + """}
ion-toolbar { --background: #000 !important; }
.items .item { border: 1px solid #222; }
"""

@Suppress("unused")
val amoledThemePatch = rawResourcePatch(
    name = "AMOLED black theme for BCR-GUI",
    description = "Forces a pure black theme for BCR-GUI.",
    default = true
) {
    compatibleWith(COMPATIBILITY_BCR_GUI)

    execute {
        // The stylesheet name contains a build hash, so look it up in index.html.
        val index = get("assets/public/index.html").readText()
        val css = Regex("""href="(styles-[^"]+\.css)"""").find(index)?.groupValues?.get(1)
            ?: error("BCR-GUI stylesheet not found in index.html")
        get("assets/public/$css").appendText(AMOLED_CSS)
    }
}

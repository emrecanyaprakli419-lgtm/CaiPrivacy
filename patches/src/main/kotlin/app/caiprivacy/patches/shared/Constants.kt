package app.caiprivacy.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * APKMirror supplied this target as an APKM split package.
     * Keep the patch version-gated until another Character.AI build is audited.
     */
    val CHARACTER_AI_1_17_4 = Compatibility(
        name = "Character.AI",
        packageName = "ai.character.app",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x000000,
        targets = listOf(
            AppTarget(version = "1.17.4")
        )
    )
}

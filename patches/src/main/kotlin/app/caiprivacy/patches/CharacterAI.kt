package app.caiprivacy.patches

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/**
 * The uploaded APKM baseline was inspected and identified as Character.AI 1.17.4 (versionCode 162).
 * Keep this target exact until another APK version has been inspected and tested.
 */
internal val characterAi1174 = Compatibility(
    name = "Character.AI",
    packageName = "ai.character.app",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x6B5CE7,
    targets = listOf(
        AppTarget(
            version = "1.17.4",
            versionCode = 162
        )
    )
)

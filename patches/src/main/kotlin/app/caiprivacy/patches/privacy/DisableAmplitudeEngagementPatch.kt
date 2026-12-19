package app.caiprivacy.patches.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.caiprivacy.patches.shared.Constants.CHARACTER_AI_1_17_4

/**
 * This only targets the app-owned Amplitude Engagement initializer.
 * It does not disable the separate Amplitude analytics instance.
 */
private object AmplitudeEngagementInitFingerprint : Fingerprint(
    definingClass = "Lai/character/app/MainApplication;",
    name = "initializeAmplitudeEngagement",
    returnType = "Z",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;"
    )
)

@Suppress("unused")
val disableAmplitudeEngagementPatch = patch(
    name = "Disable Amplitude Engagement",
    description = "Prevents the optional Amplitude Engagement SDK from initializing. Core chat and the separate analytics instance are not changed.",
    default = false
) {
    compatibleWith(CHARACTER_AI_1_17_4)

    execute {
        // The audited 1.17.4 method has two local registers before its parameters.
        // Return false before any SDK initialization side effects can occur.
        AmplitudeEngagementInitFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )
    }
}

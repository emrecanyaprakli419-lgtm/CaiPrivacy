package app.caiprivacy.patches.privacy

import app.caiprivacy.patches.characterAi1174
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

private val mainActivityOnCreateFingerprint = Fingerprint(
    definingClass = "Lai/character/app/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;")
)

/**
 * Opt-in screenshot protection for the primary Character.AI activity.
 *
 * FLAG_SECURE prevents ordinary Android screenshots, screen recordings and recent-app
 * thumbnails for the activity window. This may also prevent the user from capturing
 * useful screenshots, so the patch is intentionally disabled by default.
 */
@Suppress("unused")
val protectChatScreensPatch = patch(
    name = "Protect Chat Screens",
    description = "Opt in to blocking screenshots, screen recording and app-switcher previews.",
    default = false
) {
    compatibleWith(characterAi1174)
    category("Privacy")

    execute {
        mainActivityOnCreateFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
                move-result-object t0
                const/16 t1, 0x2000
                invoke-virtual {t0, t1}, Landroid/view/Window;->addFlags(I)V
            """
        )
    }
}

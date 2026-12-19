package app.caiprivacy.patches.privacy

import app.caiprivacy.patches.characterAi1174
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import java.util.zip.GZIPInputStream

private object CaiPrivacyBundleAsset

/**
 * Installs the version-pinned HBC98 bundle containing the CaiPrivacy Settings hub.
 *
 * The compressed resource is generated and round-trip validated by
 * tools/build_characterai_hbc98.sh before the patch bundle is packaged.
 * Failing closed is intentional: a missing resource must never produce a
 * partially patched Character.AI installation.
 */
@Suppress("unused")
val caiPrivacyControlCenterPatch = patch(
    name = "CaiPrivacy Control Center",
    description = "Adds CaiPrivacy to Character.AI Settings with shortcuts to app appearance and accessibility controls.",
    default = true
) {
    compatibleWith(characterAi1174)
    category("Customization")

    execute {
        val compressedBundle = CaiPrivacyBundleAsset::class.java.getResourceAsStream(
            "/caiprivacy/index.android.bundle.gz"
        ) ?: throw IllegalStateException(
            "CaiPrivacy HBC98 resource is missing from the patch bundle. Rebuild the patch package."
        )

        val bundleBytes = GZIPInputStream(compressedBundle).use { it.readBytes() }
        if (bundleBytes.size < 12 ||
            bundleBytes[0] != 0xC6.toByte() ||
            bundleBytes[1] != 0x1F.toByte() ||
            bundleBytes[2] != 0xBC.toByte() ||
            bundleBytes[3] != 0x03.toByte()
        ) {
            throw IllegalStateException("CaiPrivacy bundle failed the Hermes bytecode signature check.")
        }

        resourceFile("assets/index.android.bundle").writeBytes(bundleBytes)
    }
}

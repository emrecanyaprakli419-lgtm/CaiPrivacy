package app.caiprivacy.patches.privacy

import app.caiprivacy.patches.characterAi1174
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import java.util.zip.GZIPInputStream

private object Beluga's PatchesBundleAsset

/**
 * Installs the version-pinned HBC98 bundle containing the Beluga's Patches Settings hub.
 *
 * The compressed resource is generated and round-trip validated by
 * tools/build_characterai_hbc98.sh before the patch bundle is packaged.
 * Failing closed is intentional: a missing or invalid resource must never
 * produce a partially patched Character.AI installation.
 */
@Suppress("unused")
val caiPrivacyControlCenterPatch = patch(
    name = "Beluga's Patches",
    description = "Adds Beluga's Patches to Character.AI Settings with shortcuts to app appearance and accessibility controls.",
    default = true
) {
    compatibleWith(characterAi1174)
    category("Customization")

    execute {
        val compressedBundle = Beluga's PatchesBundleAsset::class.java.getResourceAsStream(
            "/caiprivacy/index.android.bundle.gz"
        ) ?: throw IllegalStateException(
            "Beluga's Patches HBC98 resource is missing from the patch bundle. Rebuild the patch package."
        )

        val targetBundle = resourceFile("assets/index.android.bundle")
        GZIPInputStream(compressedBundle).use { input ->
            val header = ByteArray(12)
            var headerBytesRead = 0
            while (headerBytesRead < header.size) {
                val count = input.read(header, headerBytesRead, header.size - headerBytesRead)
                if (count < 0) {
                    throw IllegalStateException("Beluga's Patches HBC98 resource is truncated.")
                }
                headerBytesRead += count
            }

            val magicMatches =
                header[0] == 0xC6.toByte() &&
                header[1] == 0x1F.toByte() &&
                header[2] == 0xBC.toByte() &&
                header[3] == 0x03.toByte()
            val version =
                (header[8].toInt() and 0xFF) or
                ((header[9].toInt() and 0xFF) shl 8) or
                ((header[10].toInt() and 0xFF) shl 16) or
                ((header[11].toInt() and 0xFF) shl 24)

            if (!magicMatches || version != 98) {
                throw IllegalStateException("Beluga's Patches resource is not a valid Hermes HBC98 bundle.")
            }

            targetBundle.outputStream().buffered(64 * 1024).use { output ->
                output.write(header)
                input.copyTo(output, 64 * 1024)
            }
        }
    }
}

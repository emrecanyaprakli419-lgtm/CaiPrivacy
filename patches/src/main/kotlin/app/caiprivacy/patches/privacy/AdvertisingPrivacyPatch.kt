package app.caiprivacy.patches.privacy

import app.caiprivacy.patches.characterAi1174
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

private val advertisingPermissionNames = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_AD_ID"
)

/**
 * Removes only Android advertising identifier / Privacy Sandbox advertising permissions.
 *
 * This reduces access to advertising identifiers and ad-measurement APIs. It does not
 * disable ad rendering, remove SDKs, block analytics requests, or guarantee that the app
 * sends no telemetry. Essential networking, account, chat, voice, media, and billing
 * permissions are deliberately untouched.
 */
@Suppress("unused")
val reduceAdvertisingIdentifiersPatch = patch(
    name = "Reduce Advertising Identifiers",
    description = "Removes AD_ID and Android Privacy Sandbox ad permissions for Character.AI 1.17.4.",
    default = true
) {
    compatibleWith(characterAi1174)
    category("Privacy")

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val permissionElements = manifest.root.children
                .filter { element ->
                    element.tag == "uses-permission" ||
                        element.tag == "uses-permission-sdk-23" ||
                        element.tag == "uses-permission-sdk-m"
                }

            permissionElements
                .filter { element ->
                    element.attribute("android:name") in advertisingPermissionNames
                }
                .forEach { it.remove() }
        }
    }
}

package app.beluga.patchlab

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private const val PREFS = "beluga_lab_preferences"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BelugaLabTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SettingsLab(this)
                }
            }
        }
    }
}

@Composable
private fun BelugaLabTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFF9B8CFF),
            secondary = Color(0xFFB9AEFF),
            background = Color(0xFF101018),
            surface = Color(0xFF1B1B27),
            surfaceVariant = Color(0xFF29283A)
        ),
        typography = Typography(),
        content = content
    )
}

@Composable
private fun SettingsLab(context: Context) {
    val preferences = remember { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
    val adId = remember { mutableStateOf(preferences.getBoolean("ad_id", true)) }
    val engagement = remember { mutableStateOf(preferences.getBoolean("engagement", false)) }
    val secureScreen = remember { mutableStateOf(preferences.getBoolean("secure_screen", false)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("BELUGA'S PATCHES", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text("Settings Lab", style = MaterialTheme.typography.headlineLarge)
        Text(
            "Bağımsız test uygulaması",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.secondary
        )

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Test ortamı", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Bu uygulama Character.AI'ye bağlanmaz ve onun dosyalarını değiştirmez. Anahtarlar yalnızca bu test uygulamasının yerel ayarlarını kaydeder. Amaç arayüzü, durum yönetimini ve kalıcılığı güvenle doğrulamaktır.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Text("Gizlilik", style = MaterialTheme.typography.titleLarge)
        SettingSwitch(
            title = "Reklam kimliği azaltma",
            description = "Test anahtarı · yalnızca bu uygulamadaki tercih kaydedilir.",
            checked = adId.value,
            onCheckedChange = {
                adId.value = it
                preferences.edit().putBoolean("ad_id", it).apply()
            }
        )
        SettingSwitch(
            title = "Engagement kontrolü",
            description = "Test anahtarı · gerçek SDK başlatma koduna bağlı değildir.",
            checked = engagement.value,
            onCheckedChange = {
                engagement.value = it
                preferences.edit().putBoolean("engagement", it).apply()
            }
        )

        Text("Ekran", style = MaterialTheme.typography.titleLarge)
        SettingSwitch(
            title = "Ekran koruması",
            description = "Test anahtarı · bu laboratuvarın penceresine FLAG_SECURE uygulamaz.",
            checked = secureScreen.value,
            onCheckedChange = {
                secureScreen.value = it
                preferences.edit().putBoolean("secure_screen", it).apply()
            }
        )

        Spacer(Modifier.height(4.dp))
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Durum", style = MaterialTheme.typography.titleMedium)
                Text("Tercihler cihazda SharedPreferences ile saklanır.")
                Text("Yeniden açıldığında anahtarların korunması kontrol edilebilir.")
            }
        }
        Text(
            "Beluga's Patches · Lab 0.1.0",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
private fun SettingSwitch(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

package com.patrickchoumi.addictphone

import android.content.ActivityNotFoundException
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import com.patrickchoumi.addictphone.permissions.AppPermission
import com.patrickchoumi.addictphone.permissions.SystemPermissions
import com.patrickchoumi.addictphone.ui.onboarding.OnboardingScreen
import com.patrickchoumi.addictphone.ui.theme.AddictPhoneTheme

class MainActivity : ComponentActivity() {

    /**
     * POST_NOTIFICATIONS est la seule autorisation de la liste qui soit une vraie permission
     * runtime (Android 13+). Toutes les autres passent obligatoirement par un ecran de Reglages.
     */
    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* relu on resume */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AddictPhoneTheme {
                OnboardingScreen(onRequest = ::request)
            }
        }
    }

    private fun request(permission: AppPermission) {
        if (permission == AppPermission.NOTIFICATIONS &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
        ) {
            notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            return
        }

        val intent = SystemPermissions.settingsIntent(this, permission) ?: return
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            // Certains OEM (surtout Xiaomi/Huawei) n'exposent pas l'ecran cible directement.
            // On retombe sur "Infos de l'application", d'ou on peut naviguer a la main.
            Toast.makeText(
                this,
                "Ecran introuvable sur ce telephone : ${permission.how}",
                Toast.LENGTH_LONG,
            ).show()
            startActivity(SystemPermissions.appDetailsIntent(this))
        }
    }
}

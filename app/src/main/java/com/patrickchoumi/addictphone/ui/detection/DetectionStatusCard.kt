package com.patrickchoumi.addictphone.ui.detection

import android.content.pm.PackageManager
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.patrickchoumi.addictphone.ServiceLocator
import com.patrickchoumi.addictphone.detection.AppWatcherService

/**
 * Carte de diagnostic de la detection.
 *
 * Elle distingue deux choses que l'on confond facilement : le service est-il *coche* dans
 * les Reglages, et tourne-t-il *vraiment* ? Android peut tuer un service d'accessibilite
 * en laissant la case cochee ; c'est la panne la plus frustrante a diagnostiquer, autant
 * la rendre visible tout de suite.
 *
 * La liste des apps ciblees est en lecture seule ici : elle devient modifiable a l'etape 4.
 */
@Composable
fun DetectionStatusCard() {
    val context = LocalContext.current
    val store = remember { ServiceLocator.targetAppStore(context) }
    val targets by store.targetPackages.collectAsStateWithLifecycle()

    var serviceRunning by remember { mutableStateOf(AppWatcherService.isRunning) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) serviceRunning = AppWatcherService.isRunning
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val entries = remember(targets) { describeTargets(context.packageManager, targets) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = "Detection",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (serviceRunning) "Service en cours d'execution"
                else "Service arrete (ou jamais demarre)",
                style = MaterialTheme.typography.bodyMedium,
                color = if (serviceRunning) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.error,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Apps ciblees (${entries.count { it.installed }} installees sur ${entries.size})",
                style = MaterialTheme.typography.labelLarge,
            )
            Spacer(Modifier.height(4.dp))
            entries.forEach { entry ->
                Text(
                    text = if (entry.installed) "- ${entry.label}" else "- ${entry.label} (non installee)",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (entry.installed) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Liste amorcee par defaut ; elle devient modifiable a l'etape 4.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private data class TargetEntry(val label: String, val installed: Boolean)

private fun describeTargets(
    packageManager: PackageManager,
    packages: Set<String>,
): List<TargetEntry> = packages
    .map { packageName ->
        try {
            val info = packageManager.getApplicationInfo(packageName, 0)
            TargetEntry(packageManager.getApplicationLabel(info).toString(), installed = true)
        } catch (_: PackageManager.NameNotFoundException) {
            TargetEntry(packageName, installed = false)
        }
    }
    .sortedWith(compareByDescending<TargetEntry> { it.installed }.thenBy { it.label.lowercase() })

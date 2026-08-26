package com.patrickchoumi.addictphone.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.patrickchoumi.addictphone.permissions.AppPermission
import com.patrickchoumi.addictphone.permissions.SystemPermissions
import com.patrickchoumi.addictphone.ui.detection.DetectionStatusCard

/**
 * Ecran d'onboarding : une carte par autorisation, avec son etat reel, la raison, et un
 * bouton qui ouvre l'ecran de Reglages correspondant.
 *
 * L'etat est relu a chaque ON_RESUME, parce qu'aucun de ces ecrans systeme ne renvoie de
 * resultat : la seule facon de savoir si tu as bien coche la case, c'est de re-verifier
 * quand tu reviens dans l'app.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(onRequest: (AppPermission) -> Unit) {
    val states = rememberPermissionStates()
    val required = AppPermission.entries.filter { it.required }
    val grantedRequired = required.count { states[it] == true }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Autorisations") }) },
        modifier = Modifier.fillMaxSize(),
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Header(granted = grantedRequired, total = required.size)
            }
            items(AppPermission.entries) { permission ->
                PermissionCard(
                    permission = permission,
                    granted = states[permission] == true,
                    onRequest = { onRequest(permission) },
                )
            }
            item {
                DetectionStatusCard()
            }
            item {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Ces autorisations ne peuvent pas etre demandees par un popup : " +
                        "Android impose de passer par ses propres ecrans de Reglages. " +
                        "L'etat ci-dessus se met a jour quand tu reviens dans l'app.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun Header(granted: Int, total: Int) {
    Column {
        Text(
            text = "$granted / $total autorisations essentielles",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { if (total == 0) 0f else granted.toFloat() / total },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Tant qu'elles ne sont pas toutes accordees, la detection ne marchera pas.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PermissionCard(
    permission: AppPermission,
    granted: Boolean,
    onRequest: () -> Unit,
) {
    val notWiredYet = permission == AppPermission.DEVICE_ADMIN

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (granted) Icons.Filled.CheckCircle
                    else Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = if (granted) "Accordee" else "Non accordee",
                    tint = if (granted) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = permission.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = if (permission.required) "Essentielle" else "Recommandee",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(text = permission.why, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            Text(
                text = permission.how,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!granted) {
                Spacer(Modifier.height(12.dp))
                OutlinedButton(onClick = onRequest, enabled = !notWiredYet) {
                    Text(if (notWiredYet) "Disponible a l'etape 5" else "Ouvrir les reglages")
                }
            }
        }
    }
}

/** Relit l'etat de toutes les autorisations a chaque retour au premier plan. */
@Composable
private fun rememberPermissionStates(): Map<AppPermission, Boolean> {
    val context = LocalContext.current
    var states by remember {
        mutableStateOf(AppPermission.entries.associateWith { SystemPermissions.isGranted(context, it) })
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                states = AppPermission.entries.associateWith { SystemPermissions.isGranted(context, it) }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    return states
}

package com.patrickchoumi.addictphone.permissions

import android.app.AppOpsManager
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.os.Process
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat

/**
 * Lecture de l'etat reel de chaque autorisation + Intent qui ouvre le bon ecran de Reglages.
 *
 * Aucune de ces autorisations n'a d'API "demande-moi et rends-moi un resultat" : on ne peut
 * qu'ouvrir l'ecran systeme et re-verifier l'etat au retour (d'ou le refresh sur ON_RESUME
 * dans l'ecran d'onboarding).
 */
object SystemPermissions {

    /**
     * Le DeviceAdminReceiver arrive a l'etape 5. On le designe par son nom de classe en dur :
     * isAdminActive() sur un composant inexistant renvoie simplement false, sans crasher,
     * donc ce code est deja correct aujourd'hui et le restera.
     */
    private const val DEVICE_ADMIN_CLASS =
        "com.patrickchoumi.addictphone.admin.FrictionDeviceAdminReceiver"

    fun isGranted(context: Context, permission: AppPermission): Boolean = when (permission) {
        AppPermission.ACCESSIBILITY -> isAccessibilityServiceEnabled(context)
        AppPermission.OVERLAY -> Settings.canDrawOverlays(context)
        AppPermission.USAGE_STATS -> hasUsageStatsAccess(context)
        AppPermission.NOTIFICATIONS -> NotificationManagerCompat.from(context).areNotificationsEnabled()
        AppPermission.BATTERY -> isIgnoringBatteryOptimizations(context)
        AppPermission.DEVICE_ADMIN -> isDeviceAdminActive(context)
    }

    /**
     * @return l'Intent a lancer, ou null si l'autorisation n'est pas encore branchee
     *         (cas de DEVICE_ADMIN tant que l'etape 5 n'est pas faite).
     */
    fun settingsIntent(context: Context, permission: AppPermission): Intent? = when (permission) {
        AppPermission.ACCESSIBILITY ->
            Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)

        AppPermission.OVERLAY ->
            Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, appUri(context))

        AppPermission.USAGE_STATS ->
            Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)

        AppPermission.NOTIFICATIONS ->
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)

        AppPermission.BATTERY ->
            Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, appUri(context))

        // TODO(etape 5) : Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN) + EXTRA_DEVICE_ADMIN.
        AppPermission.DEVICE_ADMIN -> null
    }

    /** Ecran "Infos de l'application", qui existe sur tous les telephones. Utilise en repli. */
    fun appDetailsIntent(context: Context): Intent =
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, appUri(context))

    private fun appUri(context: Context): Uri = Uri.fromParts("package", context.packageName, null)

    /**
     * On ne compare pas au nom de classe du service (il n'existe qu'a l'etape 2) mais au prefixe
     * "<package>/" : ca reste vrai quel que soit le nom du service, et ca gere le suffixe
     * .debug du build de debug.
     */
    private fun isAccessibilityServiceEnabled(context: Context): Boolean {
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
        ) ?: return false
        return enabled.split(':').any { it.startsWith("${context.packageName}/") }
    }

    private fun hasUsageStatsAccess(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager
            ?: return false
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName,
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName,
            )
        }
        // MODE_DEFAULT = "decide selon la permission classique" : il faut alors la verifier.
        return if (mode == AppOpsManager.MODE_DEFAULT) {
            context.checkCallingOrSelfPermission(
                android.Manifest.permission.PACKAGE_USAGE_STATS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            mode == AppOpsManager.MODE_ALLOWED
        }
    }

    private fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        val power = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return false
        return power.isIgnoringBatteryOptimizations(context.packageName)
    }

    private fun isDeviceAdminActive(context: Context): Boolean {
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
            ?: return false
        return dpm.isAdminActive(ComponentName(context.packageName, DEVICE_ADMIN_CLASS))
    }
}

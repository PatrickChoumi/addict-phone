package com.patrickchoumi.addictphone.detection

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.patrickchoumi.addictphone.ServiceLocator
import com.patrickchoumi.addictphone.data.TargetAppStore
import com.patrickchoumi.addictphone.friction.FrictionLauncher

/**
 * Detection de l'app au premier plan.
 *
 * Le systeme demarre ce service des qu'il est active dans Reglages > Accessibilite, et le
 * maintient en vie tant qu'il l'est. C'est le seul moyen d'etre prevenu d'un changement
 * d'application *au moment ou il se produit* : UsageStats ne permet que de constater
 * apres coup, avec plusieurs secondes de retard, ce qui est trop tard pour afficher une
 * friction avant que le contenu ne soit visible.
 */
class AppWatcherService : AccessibilityService() {

    private val filter by lazy { ForegroundAppFilter(packageManager) }
    private val targets: TargetAppStore by lazy { ServiceLocator.targetAppStore(this) }

    /** Derniere application reellement passee au premier plan. */
    private var lastForegroundPackage: String? = null

    /** Anti-rebond : plusieurs evenements arrivent souvent pour une seule ouverture. */
    private var lastTriggerAtUptimeMs = 0L
    private var lastTriggeredPackage: String? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        isRunning = true

        // La configuration reelle vient de res/xml/accessibility_service_config.xml. On la
        // reaffirme ici sur l'objet existant (jamais un neuf, qui effacerait le reste de la
        // config) pour que le code qui en depend soit lisible au meme endroit.
        serviceInfo?.let { info ->
            info.eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
            info.feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            info.notificationTimeout = 0
            serviceInfo = info
        }
        Log.i(TAG, "Service d'accessibilite connecte, ${targets.targetPackages.value.size} apps ciblees")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val packageName = event.packageName?.toString() ?: return

        // Notre propre package : jamais une cible, et surtout on ne touche pas a
        // lastForegroundPackage. C'est ce qui evite la boucle infinie a l'etape 3 : quand
        // l'ecran de friction se fermera, l'app cible redeviendra au premier plan alors
        // qu'elle est deja enregistree comme derniere app connue, donc pas de re-declenchement.
        if (packageName == this.packageName) return

        val className = event.className?.toString()
        if (!filter.isRealActivity(packageName, className)) {
            // Utile pendant les tests : `adb logcat -s AddictPhone` montre ce qui est ecarte,
            // au cas ou une app ciblee n'annoncerait pas une vraie Activity a l'ouverture.
            Log.v(TAG, "Ignore (pas une Activity) : $packageName / $className")
            return
        }

        if (packageName == lastForegroundPackage) return
        lastForegroundPackage = packageName

        if (!targets.isTargeted(packageName)) return

        val now = SystemClock.uptimeMillis()
        if (packageName == lastTriggeredPackage && now - lastTriggerAtUptimeMs < MIN_TRIGGER_INTERVAL_MS) {
            return
        }
        lastTriggeredPackage = packageName
        lastTriggerAtUptimeMs = now

        FrictionLauncher.launch(this, packageName)
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        isRunning = false
        Log.i(TAG, "Service d'accessibilite detruit")
        super.onDestroy()
    }

    companion object {
        private const val TAG = "AddictPhone"
        private const val MIN_TRIGGER_INTERVAL_MS = 1_500L

        /**
         * Vrai uniquement quand le systeme a effectivement connecte le service. A distinguer
         * de "coche dans les Reglages" : si Android tue le service, la case reste cochee mais
         * ce drapeau retombe. Utile pour diagnostiquer les morts silencieuses (etape 6).
         */
        @Volatile
        var isRunning: Boolean = false
            private set
    }
}

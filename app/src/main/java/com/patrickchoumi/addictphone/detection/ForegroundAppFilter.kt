package com.patrickchoumi.addictphone.detection

import android.content.ComponentName
import android.content.pm.PackageManager

/**
 * TYPE_WINDOW_STATE_CHANGED ne veut pas dire "l'utilisateur a change d'application".
 * L'evenement est aussi emis pour des dialogues, des popups, des toasts, le clavier,
 * les panneaux de SystemUI... souvent avec un packageName different de l'app visible.
 *
 * Le filtre : ne considerer un evenement que si sa className est bien une Activity
 * declaree par ce package. Un PopupWindow ou un SoftInputWindow ne resout pas, et se
 * retrouve ecarte. Sans ca, un simple toast systeme par-dessus Instagram ferait croire
 * qu'on a quitte Instagram, et le retour declencherait une friction en trop.
 *
 * Appele uniquement depuis le thread principal (les evenements d'accessibilite y sont
 * delivres), donc le cache n'a pas besoin d'etre synchronise.
 */
class ForegroundAppFilter(private val packageManager: PackageManager) {

    private val cache = HashMap<String, Boolean>()

    fun isRealActivity(packageName: String, className: String?): Boolean {
        // Certains constructeurs n'envoient pas de className : on laisse passer plutot que
        // de rater une vraie ouverture d'app.
        if (className.isNullOrEmpty()) return true

        val key = "$packageName/$className"
        cache[key]?.let { return it }

        val isActivity = try {
            packageManager.getActivityInfo(ComponentName(packageName, className), 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }

        // Garde-fou memoire : le cache ne sert qu'a eviter des appels repetes, pas a durer.
        if (cache.size > MAX_CACHE_ENTRIES) cache.clear()
        cache[key] = isActivity
        return isActivity
    }

    private companion object {
        const val MAX_CACHE_ENTRIES = 256
    }
}

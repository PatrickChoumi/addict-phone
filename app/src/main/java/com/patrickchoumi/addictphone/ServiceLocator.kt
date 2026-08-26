package com.patrickchoumi.addictphone

import android.content.Context
import com.patrickchoumi.addictphone.data.PrefsTargetAppStore
import com.patrickchoumi.addictphone.data.TargetAppStore

/**
 * Injection de dependances du pauvre.
 *
 * Pas de Hilt ici : l'app est petite, et surtout elle a deux points d'entree independants
 * (MainActivity et le service d'accessibilite, qui peut demarrer sans qu'aucune Activity
 * n'ait jamais ete lancee). Un singleton de process explicite est plus simple a suivre.
 */
object ServiceLocator {

    @Volatile
    private var targetAppStore: TargetAppStore? = null

    fun targetAppStore(context: Context): TargetAppStore =
        targetAppStore ?: synchronized(this) {
            targetAppStore ?: PrefsTargetAppStore(context.applicationContext)
                .also { targetAppStore = it }
        }
}

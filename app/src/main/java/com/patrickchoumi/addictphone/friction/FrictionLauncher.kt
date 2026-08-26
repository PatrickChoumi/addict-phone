package com.patrickchoumi.addictphone.friction

import android.content.Context
import android.util.Log
import android.widget.Toast

/**
 * Point de declenchement de la friction.
 *
 * Volontairement isole derriere une seule fonction : a l'etape 3, seul le corps de [launch]
 * changera (startActivity vers FrictionActivity), le service d'accessibilite n'aura pas a
 * bouger. Pour l'instant, un toast + un log, ce qui suffit a verifier que la detection
 * marche avant d'ecrire l'overlay.
 */
object FrictionLauncher {

    private const val TAG = "AddictPhone"

    /** Appele sur le thread principal, depuis le service d'accessibilite. */
    fun launch(context: Context, targetPackage: String) {
        Log.i(TAG, "Friction declenchee pour $targetPackage")
        // TODO(etape 3) : remplacer par le lancement de FrictionActivity.
        Toast.makeText(context, "Friction : $targetPackage", Toast.LENGTH_SHORT).show()
    }
}

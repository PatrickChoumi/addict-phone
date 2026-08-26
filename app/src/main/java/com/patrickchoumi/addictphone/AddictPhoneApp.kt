package com.patrickchoumi.addictphone

import android.app.Application

/**
 * Point d'entree unique du process. Pour l'instant vide : c'est ici qu'on branchera
 * la base Room (etape 4) et le demarrage du foreground service (etape 6), pour que
 * ces singletons existent aussi quand le process est reveille par le service
 * d'accessibilite sans que MainActivity soit lancee.
 */
class AddictPhoneApp : Application()

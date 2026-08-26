package com.patrickchoumi.addictphone.permissions

/**
 * Les autorisations dont l'app a besoin.
 *
 * Aucune d'entre elles n'est une "permission dangereuse" classique (sauf POST_NOTIFICATIONS) :
 * elles ne peuvent pas etre obtenues par un popup runtime, il faut envoyer l'utilisateur
 * dans un ecran precis des Reglages systeme via un Intent. D'ou cet ecran d'onboarding.
 */
enum class AppPermission(
    val title: String,
    /** Pourquoi l'app en a besoin. */
    val why: String,
    /** Le chemin exact a suivre une fois dans les Reglages. */
    val how: String,
    /** false = l'app fonctionne sans, mais moins bien. */
    val required: Boolean,
) {
    ACCESSIBILITY(
        title = "Service d'accessibilite",
        why = "C'est le coeur du systeme : il permet de savoir quelle app passe au premier plan, " +
            "en temps reel, pour afficher l'ecran de friction avant que tu ne voies le contenu.",
        how = "Reglages > Accessibilite > Applications installees > AddictPhone > Activer",
        required = true,
    ),
    OVERLAY(
        title = "Affichage par-dessus les autres apps",
        why = "Sans ca, l'ecran de friction ne peut pas se dessiner au-dessus d'Instagram ou TikTok " +
            "quand elles viennent juste de s'ouvrir.",
        how = "Reglages > Applications > Acces speciaux > Superposition d'ecran > AddictPhone",
        required = true,
    ),
    USAGE_STATS(
        title = "Acces aux donnees d'utilisation",
        why = "Filet de securite : si le service d'accessibilite se fait tuer par le systeme, " +
            "on peut encore detecter l'app au premier plan en interrogeant les stats d'usage. " +
            "Sert aussi aux statistiques (etape 7).",
        how = "Reglages > Applications > Acces speciaux > Acces aux donnees d'utilisation",
        required = false,
    ),
    NOTIFICATIONS(
        title = "Notifications",
        why = "Le foreground service qui garde l'app en vie exige une notification persistante. " +
            "Elle sera la plus discrete possible (priorite minimale, pas de son).",
        how = "Popup systeme sur Android 13+, sinon Reglages > Notifications",
        required = true,
    ),
    BATTERY(
        title = "Exemption d'optimisation batterie",
        why = "Sans exemption, Android met le process en veille profonde apres quelques heures " +
            "et la detection s'arrete silencieusement.",
        how = "Popup systeme > 'Autoriser'",
        required = false,
    ),
    DEVICE_ADMIN(
        title = "Administrateur de l'appareil",
        why = "Ajoute une etape manuelle de desactivation avant de pouvoir desinstaller l'app, " +
            "pour que la desinstallation ne soit pas un reflexe de 3 secondes. " +
            "Ca n'empeche jamais la desinstallation.",
        how = "Ecran dedie dans l'app (arrive a l'etape 5)",
        required = false,
    ),
}

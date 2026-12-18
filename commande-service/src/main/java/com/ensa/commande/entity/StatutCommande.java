package com.ensa.commande.entity;

/**
 * États possibles d'une commande et transitions autorisées :
 * EN_ATTENTE -> VALIDEE -> EXPEDIEE -> LIVREE
 * EN_ATTENTE ou VALIDEE -> ANNULEE
 */
public enum StatutCommande {
    EN_ATTENTE,
    VALIDEE,
    EXPEDIEE,
    LIVREE,
    ANNULEE;

    /**
     * Vérifie si la transition vers le statut cible est autorisée par les règles métier.
     */
    public boolean peutTransitionnerVers(StatutCommande cible) {
        return switch (this) {
            case EN_ATTENTE -> cible == VALIDEE || cible == ANNULEE;
            case VALIDEE -> cible == EXPEDIEE || cible == ANNULEE;
            case EXPEDIEE -> cible == LIVREE;
            case LIVREE, ANNULEE -> false;
        };
    }
}

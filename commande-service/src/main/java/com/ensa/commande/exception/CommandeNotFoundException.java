package com.ensa.commande.exception;

/**
 * Exception levée lorsqu'une commande demandée est introuvable (HTTP 404).
 */
public class CommandeNotFoundException extends RuntimeException {

    public CommandeNotFoundException(Long id) {
        super("Commande introuvable avec l'id : " + id);
    }
}

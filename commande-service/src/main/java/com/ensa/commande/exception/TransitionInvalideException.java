package com.ensa.commande.exception;

/**
 * Exception levée lors d'une transition de statut interdite ou d'une modification
 * d'une commande qui n'est plus EN_ATTENTE (HTTP 409).
 */
public class TransitionInvalideException extends RuntimeException {

    public TransitionInvalideException(String message) {
        super(message);
    }
}

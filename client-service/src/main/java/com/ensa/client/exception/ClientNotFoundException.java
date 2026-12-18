package com.ensa.client.exception;

/**
 * Exception levée lorsqu'un client demandé est introuvable (HTTP 404).
 */
public class ClientNotFoundException extends RuntimeException {

    public ClientNotFoundException(Long id) {
        super("Client introuvable avec l'id : " + id);
    }
}

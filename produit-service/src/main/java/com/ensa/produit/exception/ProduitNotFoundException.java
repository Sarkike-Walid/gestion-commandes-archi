package com.ensa.produit.exception;

/**
 * Exception levée lorsqu'un produit demandé est introuvable (HTTP 404).
 */
public class ProduitNotFoundException extends RuntimeException {

    public ProduitNotFoundException(Long id) {
        super("Produit introuvable avec l'id : " + id);
    }
}

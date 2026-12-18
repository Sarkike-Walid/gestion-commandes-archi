package com.ensa.produit.exception;

/**
 * Exception levée lorsque le stock disponible est insuffisant (HTTP 409).
 */
public class StockInsuffisantException extends RuntimeException {

    public StockInsuffisantException(Long produitId, Integer stockDisponible, Integer quantiteDemandee) {
        super(String.format("Stock insuffisant pour le produit %d (disponible : %d, demandé : %d)",
                produitId, stockDisponible, quantiteDemandee));
    }
}

package com.ensa.produit.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Requête de mise à jour du stock d'un produit (utilisée notamment par commande-service).
 * La quantité représente le nombre d'unités à déduire du stock.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockUpdateRequest {

    @NotNull(message = "La quantité est obligatoire")
    @Min(value = 1, message = "La quantité à déduire doit être au moins 1")
    private Integer quantite;
}

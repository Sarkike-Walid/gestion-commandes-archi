package com.ensa.commande.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO miroir pour les réponses de produit-service via OpenFeign.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProduitDTO {

    private Long id;
    private String nom;
    private String description;
    private BigDecimal prix;
    private Integer stock;
}

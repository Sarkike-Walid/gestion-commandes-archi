package com.ensa.commande.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Entité JPA représentant une ligne d'article dans une commande.
 * Référence le produit uniquement par son produitId et fige le prixUnitaire au moment de l'ajout.
 */
@Entity
@Table(name = "lignes_commande")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LigneCommande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commande_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Commande commande;

    @Column(nullable = false)
    private Long produitId;

    @Column(nullable = false)
    private Integer quantite;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal prixUnitaire;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal sousTotal;

    /**
     * Calcule le sous-total de la ligne : prixUnitaire x quantite.
     */
    public void calculerSousTotal() {
        this.sousTotal = this.prixUnitaire.multiply(BigDecimal.valueOf(this.quantite));
    }
}

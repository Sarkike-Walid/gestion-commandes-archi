package com.ensa.commande.dto;

import com.ensa.commande.entity.StatutCommande;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO représentant une commande complète avec ses lignes.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommandeDTO {

    private Long id;
    private LocalDateTime dateCommande;
    private StatutCommande statut;
    private BigDecimal montantTotal;
    private Long clientId;
    private List<LigneCommandeDTO> lignes;
}

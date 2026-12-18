package com.ensa.commande.dto;

import com.ensa.commande.entity.StatutCommande;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Requête de changement de statut d'une commande.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateStatutRequest {

    @NotNull(message = "Le nouveau statut est obligatoire")
    private StatutCommande statut;
}

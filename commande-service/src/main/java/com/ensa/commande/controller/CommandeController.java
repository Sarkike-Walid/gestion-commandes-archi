package com.ensa.commande.controller;

import com.ensa.commande.dto.AddLigneRequest;
import com.ensa.commande.dto.CommandeDTO;
import com.ensa.commande.dto.CreateCommandeRequest;
import com.ensa.commande.dto.UpdateStatutRequest;
import com.ensa.commande.service.CommandeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Contrôleur REST exposant la gestion des commandes, des lignes et des statuts.
 */
@RestController
@RequestMapping("/commandes")
@RequiredArgsConstructor
public class CommandeController {

    private final CommandeService commandeService;

    @PostMapping
    public ResponseEntity<CommandeDTO> createCommande(@Valid @RequestBody CreateCommandeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(commandeService.createCommande(request));
    }

    @GetMapping
    public ResponseEntity<List<CommandeDTO>> getAllCommandes(@RequestParam(required = false) Long clientId) {
        return ResponseEntity.ok(commandeService.getAllCommandes(clientId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CommandeDTO> getCommandeById(@PathVariable Long id) {
        return ResponseEntity.ok(commandeService.getCommandeById(id));
    }

    @PostMapping("/{id}/lignes")
    public ResponseEntity<CommandeDTO> ajouterLigne(@PathVariable Long id,
                                                    @Valid @RequestBody AddLigneRequest request) {
        return ResponseEntity.ok(commandeService.ajouterLigne(id, request));
    }

    @PutMapping("/{id}/lignes/{ligneId}")
    public ResponseEntity<CommandeDTO> modifierLigne(@PathVariable Long id,
                                                     @PathVariable Long ligneId,
                                                     @Valid @RequestBody AddLigneRequest request) {
        return ResponseEntity.ok(commandeService.modifierLigne(id, ligneId, request));
    }

    @DeleteMapping("/{id}/lignes/{ligneId}")
    public ResponseEntity<CommandeDTO> supprimerLigne(@PathVariable Long id, @PathVariable Long ligneId) {
        return ResponseEntity.ok(commandeService.supprimerLigne(id, ligneId));
    }

    @PutMapping("/{id}/statut")
    public ResponseEntity<CommandeDTO> updateStatut(@PathVariable Long id,
                                                    @Valid @RequestBody UpdateStatutRequest request) {
        return ResponseEntity.ok(commandeService.updateStatut(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCommande(@PathVariable Long id) {
        commandeService.deleteCommande(id);
        return ResponseEntity.noContent().build();
    }
}

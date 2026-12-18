package com.ensa.commande.service;

import com.ensa.commande.client.ClientFeignClient;
import com.ensa.commande.client.ProduitFeignClient;
import com.ensa.commande.dto.*;
import com.ensa.commande.entity.Commande;
import com.ensa.commande.entity.LigneCommande;
import com.ensa.commande.entity.StatutCommande;
import com.ensa.commande.exception.CommandeNotFoundException;
import com.ensa.commande.exception.TransitionInvalideException;
import com.ensa.commande.repository.CommandeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Couche métier pour la gestion des commandes, des lignes et des transitions de statut.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class CommandeService {

    private final CommandeRepository commandeRepository;
    private final ClientFeignClient clientFeignClient;
    private final ProduitFeignClient produitFeignClient;

    /**
     * Crée une nouvelle commande après vérification de l'existence du client via Feign.
     * Statut initial : EN_ATTENTE.
     */
    public CommandeDTO createCommande(CreateCommandeRequest request) {
        // Vérifie l'existence du client dans client-service (lève FeignException.NotFound si absent)
        clientFeignClient.getClientById(request.getClientId());

        Commande commande = Commande.builder()
                .clientId(request.getClientId())
                .dateCommande(LocalDateTime.now())
                .statut(StatutCommande.EN_ATTENTE)
                .montantTotal(BigDecimal.ZERO)
                .build();

        return toDTO(commandeRepository.save(commande));
    }

    /**
     * Retourne toutes les commandes, ou celles d'un client si clientId est fourni.
     */
    @Transactional(readOnly = true)
    public List<CommandeDTO> getAllCommandes(Long clientId) {
        List<Commande> commandes = (clientId != null)
                ? commandeRepository.findByClientId(clientId)
                : commandeRepository.findAll();
        return commandes.stream().map(this::toDTO).toList();
    }

    /**
     * Retourne une commande par son identifiant.
     */
    @Transactional(readOnly = true)
    public CommandeDTO getCommandeById(Long id) {
        return toDTO(findCommandeOrThrow(id));
    }

    /**
     * Ajoute un article à une commande EN_ATTENTE.
     * Copie le prix actuel du produit dans prixUnitaire et recalcule le montantTotal.
     */
    public CommandeDTO ajouterLigne(Long commandeId, AddLigneRequest request) {
        Commande commande = findCommandeOrThrow(commandeId);
        verifierCommandeModifiable(commande);

        ProduitDTO produit = produitFeignClient.getProduitById(request.getProduitId());
        verifierStockDisponible(produit, request.getQuantite());

        LigneCommande ligne = LigneCommande.builder()
                .commande(commande)
                .produitId(produit.getId())
                .quantite(request.getQuantite())
                .prixUnitaire(produit.getPrix())
                .build();
        ligne.calculerSousTotal();

        commande.getLignes().add(ligne);
        commande.recalculerMontantTotal();

        return toDTO(commandeRepository.save(commande));
    }

    /**
     * Modifie la quantité d'une ligne existante d'une commande EN_ATTENTE.
     */
    public CommandeDTO modifierLigne(Long commandeId, Long ligneId, AddLigneRequest request) {
        Commande commande = findCommandeOrThrow(commandeId);
        verifierCommandeModifiable(commande);

        LigneCommande ligne = commande.getLignes().stream()
                .filter(l -> l.getId().equals(ligneId))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Ligne introuvable (id=" + ligneId + ") pour la commande " + commandeId));

        ProduitDTO produit = produitFeignClient.getProduitById(ligne.getProduitId());
        verifierStockDisponible(produit, request.getQuantite());

        ligne.setQuantite(request.getQuantite());
        ligne.calculerSousTotal();
        commande.recalculerMontantTotal();

        return toDTO(commandeRepository.save(commande));
    }

    /**
     * Supprime une ligne d'une commande EN_ATTENTE et recalcule le montantTotal.
     */
    public CommandeDTO supprimerLigne(Long commandeId, Long ligneId) {
        Commande commande = findCommandeOrThrow(commandeId);
        verifierCommandeModifiable(commande);

        boolean removed = commande.getLignes().removeIf(l -> l.getId().equals(ligneId));
        if (!removed) {
            throw new IllegalStateException(
                    "Ligne introuvable (id=" + ligneId + ") pour la commande " + commandeId);
        }

        commande.recalculerMontantTotal();
        return toDTO(commandeRepository.save(commande));
    }

    /**
     * Met à jour le statut d'une commande selon les transitions autorisées.
     * Au passage à VALIDEE, déduit le stock de chaque produit via produit-service.
     */
    public CommandeDTO updateStatut(Long commandeId, UpdateStatutRequest request) {
        Commande commande = findCommandeOrThrow(commandeId);
        StatutCommande nouveauStatut = request.getStatut();

        if (!commande.getStatut().peutTransitionnerVers(nouveauStatut)) {
            throw new TransitionInvalideException(String.format(
                    "Transition interdite de %s vers %s", commande.getStatut(), nouveauStatut));
        }

        // Au passage à VALIDEE, déduire le stock de chaque ligne via produit-service
        if (nouveauStatut == StatutCommande.VALIDEE) {
            for (LigneCommande ligne : commande.getLignes()) {
                produitFeignClient.updateStock(
                        ligne.getProduitId(),
                        Map.of("quantite", ligne.getQuantite())
                );
            }
        }

        commande.setStatut(nouveauStatut);
        return toDTO(commandeRepository.save(commande));
    }

    /**
     * Supprime une commande par son identifiant.
     */
    public void deleteCommande(Long id) {
        if (!commandeRepository.existsById(id)) {
            throw new CommandeNotFoundException(id);
        }
        commandeRepository.deleteById(id);
    }

    private Commande findCommandeOrThrow(Long id) {
        return commandeRepository.findById(id)
                .orElseThrow(() -> new CommandeNotFoundException(id));
    }

    private void verifierCommandeModifiable(Commande commande) {
        if (commande.getStatut() != StatutCommande.EN_ATTENTE) {
            throw new TransitionInvalideException(
                    "Impossible de modifier les lignes d'une commande au statut " + commande.getStatut());
        }
    }

    private void verifierStockDisponible(ProduitDTO produit, Integer quantiteDemandee) {
        if (produit.getStock() < quantiteDemandee) {
            throw new IllegalStateException(String.format(
                    "Stock insuffisant pour le produit %d (disponible : %d, demandé : %d)",
                    produit.getId(), produit.getStock(), quantiteDemandee));
        }
    }

    private CommandeDTO toDTO(Commande commande) {
        List<LigneCommandeDTO> ligneDTOs = commande.getLignes().stream()
                .map(l -> LigneCommandeDTO.builder()
                        .id(l.getId())
                        .produitId(l.getProduitId())
                        .quantite(l.getQuantite())
                        .prixUnitaire(l.getPrixUnitaire())
                        .sousTotal(l.getSousTotal())
                        .build())
                .toList();

        return CommandeDTO.builder()
                .id(commande.getId())
                .dateCommande(commande.getDateCommande())
                .statut(commande.getStatut())
                .montantTotal(commande.getMontantTotal())
                .clientId(commande.getClientId())
                .lignes(ligneDTOs)
                .build();
    }
}

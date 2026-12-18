package com.ensa.produit.service;

import com.ensa.produit.dto.ProduitDTO;
import com.ensa.produit.dto.StockUpdateRequest;
import com.ensa.produit.entity.Produit;
import com.ensa.produit.exception.ProduitNotFoundException;
import com.ensa.produit.exception.StockInsuffisantException;
import com.ensa.produit.repository.ProduitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Couche métier pour la gestion des produits et du stock.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class ProduitService {

    private final ProduitRepository produitRepository;

    /**
     * Crée un nouveau produit.
     */
    public ProduitDTO createProduit(ProduitDTO dto) {
        Produit saved = produitRepository.save(toEntity(dto));
        return toDTO(saved);
    }

    /**
     * Retourne tous les produits.
     */
    @Transactional(readOnly = true)
    public List<ProduitDTO> getAllProduits() {
        return produitRepository.findAll()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    /**
     * Retourne un produit par son id ou lève ProduitNotFoundException.
     */
    @Transactional(readOnly = true)
    public ProduitDTO getProduitById(Long id) {
        Produit produit = produitRepository.findById(id)
                .orElseThrow(() -> new ProduitNotFoundException(id));
        return toDTO(produit);
    }

    /**
     * Met à jour un produit existant.
     */
    public ProduitDTO updateProduit(Long id, ProduitDTO dto) {
        Produit existing = produitRepository.findById(id)
                .orElseThrow(() -> new ProduitNotFoundException(id));

        existing.setNom(dto.getNom());
        existing.setDescription(dto.getDescription());
        existing.setPrix(dto.getPrix());
        existing.setStock(dto.getStock());

        return toDTO(produitRepository.save(existing));
    }

    /**
     * Supprime un produit par son id.
     */
    public void deleteProduit(Long id) {
        if (!produitRepository.existsById(id)) {
            throw new ProduitNotFoundException(id);
        }
        produitRepository.deleteById(id);
    }

    /**
     * Déduit une quantité du stock d'un produit.
     * Lève StockInsuffisantException (HTTP 409) si le stock disponible est inférieur à la demande.
     */
    public ProduitDTO updateStock(Long id, StockUpdateRequest request) {
        Produit produit = produitRepository.findById(id)
                .orElseThrow(() -> new ProduitNotFoundException(id));

        if (produit.getStock() < request.getQuantite()) {
            throw new StockInsuffisantException(id, produit.getStock(), request.getQuantite());
        }

        produit.setStock(produit.getStock() - request.getQuantite());
        return toDTO(produitRepository.save(produit));
    }

    private ProduitDTO toDTO(Produit produit) {
        return ProduitDTO.builder()
                .id(produit.getId())
                .nom(produit.getNom())
                .description(produit.getDescription())
                .prix(produit.getPrix())
                .stock(produit.getStock())
                .build();
    }

    private Produit toEntity(ProduitDTO dto) {
        return Produit.builder()
                .nom(dto.getNom())
                .description(dto.getDescription())
                .prix(dto.getPrix())
                .stock(dto.getStock())
                .build();
    }
}

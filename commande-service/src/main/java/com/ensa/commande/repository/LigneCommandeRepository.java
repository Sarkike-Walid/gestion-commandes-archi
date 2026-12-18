package com.ensa.commande.repository;

import com.ensa.commande.entity.LigneCommande;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository Spring Data JPA pour l'entité LigneCommande.
 */
@Repository
public interface LigneCommandeRepository extends JpaRepository<LigneCommande, Long> {

    Optional<LigneCommande> findByIdAndCommandeId(Long id, Long commandeId);
}

package com.ensa.produit.repository;

import com.ensa.produit.entity.Produit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository Spring Data JPA pour l'entité Produit.
 */
@Repository
public interface ProduitRepository extends JpaRepository<Produit, Long> {
}

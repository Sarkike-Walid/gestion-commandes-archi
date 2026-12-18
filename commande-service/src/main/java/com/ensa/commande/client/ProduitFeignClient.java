package com.ensa.commande.client;

import com.ensa.commande.dto.ProduitDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

/**
 * Client OpenFeign pour communiquer avec produit-service via Eureka.
 */
@FeignClient(name = "produit-service")
public interface ProduitFeignClient {

    @GetMapping("/produits/{id}")
    ProduitDTO getProduitById(@PathVariable("id") Long id);

    @PutMapping("/produits/{id}/stock")
    ProduitDTO updateStock(@PathVariable("id") Long id, @RequestBody Map<String, Integer> body);
}

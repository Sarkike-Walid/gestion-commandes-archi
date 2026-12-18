package com.ensa.commande.client;

import com.ensa.commande.dto.ClientDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Client OpenFeign pour communiquer avec client-service via Eureka.
 */
@FeignClient(name = "client-service")
public interface ClientFeignClient {

    @GetMapping("/clients/{id}")
    ClientDTO getClientById(@PathVariable("id") Long id);
}

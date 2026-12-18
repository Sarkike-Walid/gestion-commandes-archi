package com.ensa.client.service;

import com.ensa.client.dto.ClientDTO;
import com.ensa.client.entity.Client;
import com.ensa.client.exception.ClientNotFoundException;
import com.ensa.client.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Couche métier pour la gestion des clients.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class ClientService {

    private final ClientRepository clientRepository;

    /**
     * Crée un nouveau client après vérification de l'unicité de l'email.
     */
    public ClientDTO createClient(ClientDTO dto) {
        if (clientRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalStateException("Un client existe déjà avec l'email : " + dto.getEmail());
        }
        Client saved = clientRepository.save(toEntity(dto));
        return toDTO(saved);
    }

    /**
     * Retourne la liste de tous les clients.
     */
    @Transactional(readOnly = true)
    public List<ClientDTO> getAllClients() {
        return clientRepository.findAll()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    /**
     * Retourne un client par son identifiant ou lève ClientNotFoundException.
     */
    @Transactional(readOnly = true)
    public ClientDTO getClientById(Long id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ClientNotFoundException(id));
        return toDTO(client);
    }

    /**
     * Met à jour les informations d'un client existant.
     */
    public ClientDTO updateClient(Long id, ClientDTO dto) {
        Client existing = clientRepository.findById(id)
                .orElseThrow(() -> new ClientNotFoundException(id));

        // Vérifier si le nouvel email est déjà utilisé par un autre client
        clientRepository.findByEmail(dto.getEmail())
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new IllegalStateException("Un autre client utilise déjà l'email : " + dto.getEmail());
                });

        existing.setNom(dto.getNom());
        existing.setPrenom(dto.getPrenom());
        existing.setEmail(dto.getEmail());
        existing.setTelephone(dto.getTelephone());
        existing.setAdresse(dto.getAdresse());

        return toDTO(clientRepository.save(existing));
    }

    /**
     * Supprime un client par son identifiant.
     */
    public void deleteClient(Long id) {
        if (!clientRepository.existsById(id)) {
            throw new ClientNotFoundException(id);
        }
        clientRepository.deleteById(id);
    }

    private ClientDTO toDTO(Client client) {
        return ClientDTO.builder()
                .id(client.getId())
                .nom(client.getNom())
                .prenom(client.getPrenom())
                .email(client.getEmail())
                .telephone(client.getTelephone())
                .adresse(client.getAdresse())
                .build();
    }

    private Client toEntity(ClientDTO dto) {
        return Client.builder()
                .nom(dto.getNom())
                .prenom(dto.getPrenom())
                .email(dto.getEmail())
                .telephone(dto.getTelephone())
                .adresse(dto.getAdresse())
                .build();
    }
}

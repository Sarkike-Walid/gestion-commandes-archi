package com.ensa.client;

import com.ensa.client.dto.ClientDTO;
import com.ensa.client.entity.Client;
import com.ensa.client.exception.ClientNotFoundException;
import com.ensa.client.repository.ClientRepository;
import com.ensa.client.service.ClientService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires de ClientService avec JUnit 5 et Mockito.
 */
@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @InjectMocks
    private ClientService clientService;

    private Client client;
    private ClientDTO clientDTO;

    @BeforeEach
    void setUp() {
        client = Client.builder()
                .id(1L)
                .nom("El Amrani")
                .prenom("Youssef")
                .email("youssef@ensa.ac.ma")
                .telephone("0612345678")
                .adresse("Agadir")
                .build();

        clientDTO = ClientDTO.builder()
                .nom("El Amrani")
                .prenom("Youssef")
                .email("youssef@ensa.ac.ma")
                .telephone("0612345678")
                .adresse("Agadir")
                .build();
    }

    @Test
    void createClient_succes() {
        when(clientRepository.existsByEmail(clientDTO.getEmail())).thenReturn(false);
        when(clientRepository.save(any(Client.class))).thenReturn(client);

        ClientDTO result = clientService.createClient(clientDTO);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getEmail()).isEqualTo("youssef@ensa.ac.ma");
        verify(clientRepository).save(any(Client.class));
    }

    @Test
    void createClient_emailDejaExistant_leveException() {
        when(clientRepository.existsByEmail(clientDTO.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> clientService.createClient(clientDTO))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("existe déjà");

        verify(clientRepository, never()).save(any());
    }

    @Test
    void getAllClients_retourneListe() {
        when(clientRepository.findAll()).thenReturn(List.of(client));

        List<ClientDTO> result = clientService.getAllClients();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getNom()).isEqualTo("El Amrani");
    }

    @Test
    void getClientById_trouve() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));

        ClientDTO result = clientService.getClientById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getPrenom()).isEqualTo("Youssef");
    }

    @Test
    void getClientById_introuvable_leveException() {
        when(clientRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clientService.getClientById(99L))
                .isInstanceOf(ClientNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void updateClient_succes() {
        ClientDTO updatedDTO = ClientDTO.builder()
                .nom("El Amrani")
                .prenom("Youssef")
                .email("youssef.new@ensa.ac.ma")
                .telephone("0699999999")
                .adresse("Casablanca")
                .build();

        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(clientRepository.findByEmail(updatedDTO.getEmail())).thenReturn(Optional.empty());
        when(clientRepository.save(any(Client.class))).thenAnswer(inv -> inv.getArgument(0));

        ClientDTO result = clientService.updateClient(1L, updatedDTO);

        assertThat(result.getEmail()).isEqualTo("youssef.new@ensa.ac.ma");
        assertThat(result.getAdresse()).isEqualTo("Casablanca");
    }

    @Test
    void deleteClient_succes() {
        when(clientRepository.existsById(1L)).thenReturn(true);

        clientService.deleteClient(1L);

        verify(clientRepository).deleteById(1L);
    }

    @Test
    void deleteClient_introuvable_leveException() {
        when(clientRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> clientService.deleteClient(99L))
                .isInstanceOf(ClientNotFoundException.class);
        verify(clientRepository, never()).deleteById(any());
    }
}

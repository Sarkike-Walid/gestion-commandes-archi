package com.ensa.commande;

import com.ensa.commande.client.ClientFeignClient;
import com.ensa.commande.client.ProduitFeignClient;
import com.ensa.commande.dto.*;
import com.ensa.commande.entity.Commande;
import com.ensa.commande.entity.LigneCommande;
import com.ensa.commande.entity.StatutCommande;
import com.ensa.commande.exception.CommandeNotFoundException;
import com.ensa.commande.exception.TransitionInvalideException;
import com.ensa.commande.repository.CommandeRepository;
import com.ensa.commande.service.CommandeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires de CommandeService (règles métier, calcul des montants, transitions de statut).
 */
@ExtendWith(MockitoExtension.class)
class CommandeServiceTest {

    @Mock
    private CommandeRepository commandeRepository;

    @Mock
    private ClientFeignClient clientFeignClient;

    @Mock
    private ProduitFeignClient produitFeignClient;

    @InjectMocks
    private CommandeService commandeService;

    private Commande commande;
    private ProduitDTO produit;

    @BeforeEach
    void setUp() {
        commande = Commande.builder()
                .id(1L)
                .clientId(10L)
                .dateCommande(LocalDateTime.now())
                .statut(StatutCommande.EN_ATTENTE)
                .montantTotal(BigDecimal.ZERO)
                .lignes(new ArrayList<>())
                .build();

        produit = ProduitDTO.builder()
                .id(5L)
                .nom("Souris Sans Fil")
                .prix(new BigDecimal("150.00"))
                .stock(20)
                .build();
    }

    @Test
    void createCommande_succes() {
        when(clientFeignClient.getClientById(10L)).thenReturn(ClientDTO.builder().id(10L).build());
        when(commandeRepository.save(any(Commande.class))).thenReturn(commande);

        CommandeDTO result = commandeService.createCommande(new CreateCommandeRequest(10L));

        assertThat(result.getClientId()).isEqualTo(10L);
        assertThat(result.getStatut()).isEqualTo(StatutCommande.EN_ATTENTE);
        assertThat(result.getMontantTotal()).isEqualByComparingTo("0");
    }

    @Test
    void ajouterLigne_recalculeMontantTotal() {
        when(commandeRepository.findById(1L)).thenReturn(Optional.of(commande));
        when(produitFeignClient.getProduitById(5L)).thenReturn(produit);
        when(commandeRepository.save(any(Commande.class))).thenAnswer(inv -> inv.getArgument(0));

        CommandeDTO result = commandeService.ajouterLigne(1L, new AddLigneRequest(5L, 3));

        assertThat(result.getLignes()).hasSize(1);
        assertThat(result.getLignes().get(0).getPrixUnitaire()).isEqualByComparingTo("150.00");
        assertThat(result.getLignes().get(0).getSousTotal()).isEqualByComparingTo("450.00");
        assertThat(result.getMontantTotal()).isEqualByComparingTo("450.00");
    }

    @Test
    void ajouterLigne_stockInsuffisant_leveException() {
        when(commandeRepository.findById(1L)).thenReturn(Optional.of(commande));
        when(produitFeignClient.getProduitById(5L)).thenReturn(produit);

        assertThatThrownBy(() -> commandeService.ajouterLigne(1L, new AddLigneRequest(5L, 50)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Stock insuffisant");
    }

    @Test
    void ajouterLigne_commandeNonEnAttente_leveTransitionInvalide() {
        commande.setStatut(StatutCommande.VALIDEE);
        when(commandeRepository.findById(1L)).thenReturn(Optional.of(commande));

        assertThatThrownBy(() -> commandeService.ajouterLigne(1L, new AddLigneRequest(5L, 1)))
                .isInstanceOf(TransitionInvalideException.class);
    }

    @Test
    void updateStatut_validee_deduitLeStock() {
        LigneCommande ligne = LigneCommande.builder()
                .id(100L)
                .commande(commande)
                .produitId(5L)
                .quantite(2)
                .prixUnitaire(new BigDecimal("150.00"))
                .sousTotal(new BigDecimal("300.00"))
                .build();
        commande.getLignes().add(ligne);
        commande.recalculerMontantTotal();

        when(commandeRepository.findById(1L)).thenReturn(Optional.of(commande));
        when(commandeRepository.save(any(Commande.class))).thenAnswer(inv -> inv.getArgument(0));

        CommandeDTO result = commandeService.updateStatut(1L, new UpdateStatutRequest(StatutCommande.VALIDEE));

        assertThat(result.getStatut()).isEqualTo(StatutCommande.VALIDEE);
        verify(produitFeignClient).updateStock(5L, Map.of("quantite", 2));
    }

    @Test
    void updateStatut_transitionInterdite_leveTransitionInvalide() {
        when(commandeRepository.findById(1L)).thenReturn(Optional.of(commande));

        // EN_ATTENTE -> LIVREE directement est interdit
        assertThatThrownBy(() -> commandeService.updateStatut(1L, new UpdateStatutRequest(StatutCommande.LIVREE)))
                .isInstanceOf(TransitionInvalideException.class)
                .hasMessageContaining("Transition interdite");
    }

    @Test
    void getCommandeById_introuvable_leveException() {
        when(commandeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> commandeService.getCommandeById(99L))
                .isInstanceOf(CommandeNotFoundException.class);
    }

    @Test
    void getAllCommandes_filtreParClientId() {
        when(commandeRepository.findByClientId(10L)).thenReturn(List.of(commande));

        List<CommandeDTO> result = commandeService.getAllCommandes(10L);

        assertThat(result).hasSize(1);
        verify(commandeRepository).findByClientId(10L);
    }
}

package com.ensa.produit;

import com.ensa.produit.dto.ProduitDTO;
import com.ensa.produit.dto.StockUpdateRequest;
import com.ensa.produit.entity.Produit;
import com.ensa.produit.exception.ProduitNotFoundException;
import com.ensa.produit.exception.StockInsuffisantException;
import com.ensa.produit.repository.ProduitRepository;
import com.ensa.produit.service.ProduitService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires de ProduitService avec JUnit 5 et Mockito.
 */
@ExtendWith(MockitoExtension.class)
class ProduitServiceTest {

    @Mock
    private ProduitRepository produitRepository;

    @InjectMocks
    private ProduitService produitService;

    private Produit produit;
    private ProduitDTO produitDTO;

    @BeforeEach
    void setUp() {
        produit = Produit.builder()
                .id(1L)
                .nom("Clavier Mécanique")
                .description("Clavier AZERTY rétroéclairé")
                .prix(new BigDecimal("450.00"))
                .stock(10)
                .build();

        produitDTO = ProduitDTO.builder()
                .nom("Clavier Mécanique")
                .description("Clavier AZERTY rétroéclairé")
                .prix(new BigDecimal("450.00"))
                .stock(10)
                .build();
    }

    @Test
    void createProduit_succes() {
        when(produitRepository.save(any(Produit.class))).thenReturn(produit);

        ProduitDTO result = produitService.createProduit(produitDTO);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getNom()).isEqualTo("Clavier Mécanique");
        assertThat(result.getPrix()).isEqualByComparingTo("450.00");
    }

    @Test
    void getAllProduits_retourneListe() {
        when(produitRepository.findAll()).thenReturn(List.of(produit));

        List<ProduitDTO> result = produitService.getAllProduits();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStock()).isEqualTo(10);
    }

    @Test
    void getProduitById_introuvable_leveException() {
        when(produitRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> produitService.getProduitById(99L))
                .isInstanceOf(ProduitNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void updateProduit_succes() {
        ProduitDTO updatedDTO = ProduitDTO.builder()
                .nom("Clavier Pro")
                .description("Nouvelle version")
                .prix(new BigDecimal("520.00"))
                .stock(15)
                .build();

        when(produitRepository.findById(1L)).thenReturn(Optional.of(produit));
        when(produitRepository.save(any(Produit.class))).thenAnswer(inv -> inv.getArgument(0));

        ProduitDTO result = produitService.updateProduit(1L, updatedDTO);

        assertThat(result.getNom()).isEqualTo("Clavier Pro");
        assertThat(result.getStock()).isEqualTo(15);
    }

    @Test
    void deleteProduit_succes() {
        when(produitRepository.existsById(1L)).thenReturn(true);

        produitService.deleteProduit(1L);

        verify(produitRepository).deleteById(1L);
    }

    @Test
    void updateStock_succes() {
        when(produitRepository.findById(1L)).thenReturn(Optional.of(produit));
        when(produitRepository.save(any(Produit.class))).thenAnswer(inv -> inv.getArgument(0));

        ProduitDTO result = produitService.updateStock(1L, new StockUpdateRequest(4));

        assertThat(result.getStock()).isEqualTo(6);
    }

    @Test
    void updateStock_stockInsuffisant_leveException() {
        when(produitRepository.findById(1L)).thenReturn(Optional.of(produit));

        assertThatThrownBy(() -> produitService.updateStock(1L, new StockUpdateRequest(15)))
                .isInstanceOf(StockInsuffisantException.class)
                .hasMessageContaining("Stock insuffisant");

        verify(produitRepository, never()).save(any());
    }
}

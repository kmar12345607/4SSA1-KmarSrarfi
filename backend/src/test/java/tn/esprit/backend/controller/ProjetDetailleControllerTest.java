package tn.esprit.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.service.IProjetDetailleService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests unitaires de ProjetDetailleController : verifie que chaque endpoint du CRUD delegue au service.
 */
@ExtendWith(MockitoExtension.class)
class ProjetDetailleControllerTest {

    @Mock
    IProjetDetailleService service;

    private ProjetDetailleController controller;
    private ProjetDetaille entite;

    @BeforeEach
    void setUp() {
        controller = new ProjetDetailleController(service);
        entite = new ProjetDetaille();
        entite.setId(1L);
    }

    @Test
    void addProjetDetaille_retourneLEntiteCreee() {
        when(service.addProjetDetaille(entite)).thenReturn(entite);

        assertThat(controller.addProjetDetaille(entite)).isSameAs(entite);
    }

    @Test
    void updateProjetDetaille_retourneLEntiteModifiee() {
        when(service.updateProjetDetaille(entite)).thenReturn(entite);

        assertThat(controller.updateProjetDetaille(entite)).isSameAs(entite);
    }

    @Test
    void deleteProjetDetaille_appelleLeService() {
        controller.deleteProjetDetaille(1L);

        verify(service).deleteProjetDetaille(1L);
    }

    @Test
    void getProjetDetailleById_retourneLEntite() {
        when(service.getProjetDetailleById(1L)).thenReturn(entite);

        assertThat(controller.getProjetDetailleById(1L)).isSameAs(entite);
    }

    @Test
    void getAllProjetsDetailles_retourneLaListe() {
        when(service.getAllProjetsDetailles()).thenReturn(List.of(entite));

        assertThat(controller.getAllProjetsDetailles()).containsExactly(entite);
    }

    @Test
    void getProjetDetaillesByProjet_delegueAuService() {
        when(service.getProjetDetaillesByProjet(3L)).thenReturn(List.of(entite));

        assertThat(controller.getProjetDetaillesByProjet(3L)).containsExactly(entite);
    }

    @Test
    void assignProjetDetailleToProjet_delegueAuService() {
        when(service.assignProjetDetailleToProjet(1L, 3L)).thenReturn(entite);

        assertThat(controller.assignProjetDetailleToProjet(1L, 3L)).isSameAs(entite);
        verify(service).assignProjetDetailleToProjet(1L, 3L);
    }
}

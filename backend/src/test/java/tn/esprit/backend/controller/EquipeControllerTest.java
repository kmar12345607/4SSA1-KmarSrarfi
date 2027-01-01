package tn.esprit.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.service.IEquipeService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests unitaires de EquipeController : verifie que chaque endpoint du CRUD delegue au service.
 */
@ExtendWith(MockitoExtension.class)
class EquipeControllerTest {

    @Mock
    IEquipeService service;

    private EquipeController controller;
    private Equipe entite;

    @BeforeEach
    void setUp() {
        controller = new EquipeController(service);
        entite = new Equipe();
        entite.setId(1L);
    }

    @Test
    void addEquipe_retourneLEntiteCreee() {
        when(service.addEquipe(entite)).thenReturn(entite);

        assertThat(controller.addEquipe(entite)).isSameAs(entite);
    }

    @Test
    void updateEquipe_retourneLEntiteModifiee() {
        when(service.updateEquipe(entite)).thenReturn(entite);

        assertThat(controller.updateEquipe(entite)).isSameAs(entite);
    }

    @Test
    void deleteEquipe_appelleLeService() {
        controller.deleteEquipe(1L);

        verify(service).deleteEquipe(1L);
    }

    @Test
    void getEquipeById_retourneLEntite() {
        when(service.getEquipeById(1L)).thenReturn(entite);

        assertThat(controller.getEquipeById(1L)).isSameAs(entite);
    }

    @Test
    void getAllEquipes_retourneLaListe() {
        when(service.getAllEquipes()).thenReturn(List.of(entite));

        assertThat(controller.getAllEquipes()).containsExactly(entite);
    }

    @Test
    void getEquipesByEntreprise_delegueAuService() {
        when(service.getEquipesByEntreprise(2L)).thenReturn(List.of(entite));

        assertThat(controller.getEquipesByEntreprise(2L)).containsExactly(entite);
    }

    @Test
    void assignEquipeToEntreprise_delegueAuService() {
        when(service.assignEquipeToEntreprise(1L, 2L)).thenReturn(entite);

        assertThat(controller.assignEquipeToEntreprise(1L, 2L)).isSameAs(entite);
        verify(service).assignEquipeToEntreprise(1L, 2L);
    }

    @Test
    void assignEquipeToProjet_delegueAuService() {
        when(service.assignEquipeToProjet(1L, 3L)).thenReturn(entite);

        assertThat(controller.assignEquipeToProjet(1L, 3L)).isSameAs(entite);
        verify(service).assignEquipeToProjet(1L, 3L);
    }
}

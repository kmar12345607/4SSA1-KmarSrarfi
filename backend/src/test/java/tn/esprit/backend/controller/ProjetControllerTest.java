package tn.esprit.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.service.IProjetService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests unitaires de ProjetController : verifie que chaque endpoint du CRUD delegue au service.
 */
@ExtendWith(MockitoExtension.class)
class ProjetControllerTest {

    @Mock
    IProjetService service;

    private ProjetController controller;
    private Projet entite;

    @BeforeEach
    void setUp() {
        controller = new ProjetController(service);
        entite = new Projet();
        entite.setId(1L);
    }

    @Test
    void addProjet_retourneLEntiteCreee() {
        when(service.addProjet(entite)).thenReturn(entite);

        assertThat(controller.addProjet(entite)).isSameAs(entite);
    }

    @Test
    void updateProjet_retourneLEntiteModifiee() {
        when(service.updateProjet(entite)).thenReturn(entite);

        assertThat(controller.updateProjet(entite)).isSameAs(entite);
    }

    @Test
    void deleteProjet_appelleLeService() {
        controller.deleteProjet(1L);

        verify(service).deleteProjet(1L);
    }

    @Test
    void getProjetById_retourneLEntite() {
        when(service.getProjetById(1L)).thenReturn(entite);

        assertThat(controller.getProjetById(1L)).isSameAs(entite);
    }

    @Test
    void getAllProjets_retourneLaListe() {
        when(service.getAllProjets()).thenReturn(List.of(entite));

        assertThat(controller.getAllProjets()).containsExactly(entite);
    }
}

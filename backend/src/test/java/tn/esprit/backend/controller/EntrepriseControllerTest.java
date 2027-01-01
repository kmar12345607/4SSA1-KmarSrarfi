package tn.esprit.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.service.IEntrepriseService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests unitaires de EntrepriseController : verifie que chaque endpoint du CRUD delegue au service.
 */
@ExtendWith(MockitoExtension.class)
class EntrepriseControllerTest {

    @Mock
    IEntrepriseService service;

    private EntrepriseController controller;
    private Entreprise entite;

    @BeforeEach
    void setUp() {
        controller = new EntrepriseController(service);
        entite = new Entreprise();
        entite.setId(1L);
    }

    @Test
    void addEntreprise_retourneLEntiteCreee() {
        when(service.addEntreprise(entite)).thenReturn(entite);

        assertThat(controller.addEntreprise(entite)).isSameAs(entite);
    }

    @Test
    void updateEntreprise_retourneLEntiteModifiee() {
        when(service.updateEntreprise(entite)).thenReturn(entite);

        assertThat(controller.updateEntreprise(entite)).isSameAs(entite);
    }

    @Test
    void deleteEntreprise_appelleLeService() {
        controller.deleteEntreprise(1L);

        verify(service).deleteEntreprise(1L);
    }

    @Test
    void getEntrepriseById_retourneLEntite() {
        when(service.getEntrepriseById(1L)).thenReturn(entite);

        assertThat(controller.getEntrepriseById(1L)).isSameAs(entite);
    }

    @Test
    void getAllEntreprises_retourneLaListe() {
        when(service.getAllEntreprises()).thenReturn(List.of(entite));

        assertThat(controller.getAllEntreprises()).containsExactly(entite);
    }
}

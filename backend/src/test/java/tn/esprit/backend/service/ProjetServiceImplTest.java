package tn.esprit.backend.service;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.ProjetServiceImpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests unitaires de ProjetServiceImpl : le repository est simule avec Mockito (pas de base de donnees).
 */
@ExtendWith(MockitoExtension.class)
class ProjetServiceImplTest {

    @Mock
    ProjetRepository repository;


    @InjectMocks
    ProjetServiceImpl service;

    private Projet entite;

    @BeforeEach
    void setUp() {
        entite = new Projet();
        entite.setId(1L);
    }

    @Test
    void addProjet_enregistreLEntite() {
        when(repository.save(entite)).thenReturn(entite);

        Projet resultat = service.addProjet(entite);

        assertThat(resultat).isSameAs(entite);
        verify(repository).save(entite);
    }

    @Test
    void updateProjet_metAJourLEntite() {
        when(repository.save(entite)).thenReturn(entite);

        Projet resultat = service.updateProjet(entite);

        assertThat(resultat.getId()).isEqualTo(1L);
        verify(repository).save(entite);
    }

    @Test
    void deleteProjet_supprimeParId() {
        service.deleteProjet(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void getProjetById_retourneLEntiteSiElleExiste() {
        when(repository.findById(1L)).thenReturn(Optional.of(entite));

        assertThat(service.getProjetById(1L)).isSameAs(entite);
    }

    @Test
    void getProjetById_retourneNullSiElleNExistePas() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThat(service.getProjetById(99L)).isNull();
    }

    @Test
    void getAllProjets_retourneLaListe() {
        when(repository.findAll()).thenReturn(List.of(entite));

        assertThat(service.getAllProjets()).containsExactly(entite);
    }
}

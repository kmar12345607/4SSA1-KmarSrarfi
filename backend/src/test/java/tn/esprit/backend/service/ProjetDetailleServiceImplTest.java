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
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.ProjetDetailleServiceImpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests unitaires de ProjetDetailleServiceImpl : le repository est simule avec Mockito (pas de base de donnees).
 */
@ExtendWith(MockitoExtension.class)
class ProjetDetailleServiceImplTest {

    @Mock
    ProjetDetailleRepository repository;

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    ProjetDetailleServiceImpl service;

    private ProjetDetaille entite;

    @BeforeEach
    void setUp() {
        entite = new ProjetDetaille();
        entite.setId(1L);
    }

    @Test
    void addProjetDetaille_enregistreLEntite() {
        when(repository.save(entite)).thenReturn(entite);

        ProjetDetaille resultat = service.addProjetDetaille(entite);

        assertThat(resultat).isSameAs(entite);
        verify(repository).save(entite);
    }

    @Test
    void updateProjetDetaille_metAJourLEntite() {
        when(repository.save(entite)).thenReturn(entite);

        ProjetDetaille resultat = service.updateProjetDetaille(entite);

        assertThat(resultat.getId()).isEqualTo(1L);
        verify(repository).save(entite);
    }

    @Test
    void deleteProjetDetaille_supprimeParId() {
        service.deleteProjetDetaille(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void getProjetDetailleById_retourneLEntiteSiElleExiste() {
        when(repository.findById(1L)).thenReturn(Optional.of(entite));

        assertThat(service.getProjetDetailleById(1L)).isSameAs(entite);
    }

    @Test
    void getProjetDetailleById_retourneNullSiElleNExistePas() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThat(service.getProjetDetailleById(99L)).isNull();
    }

    @Test
    void getAllProjetsDetailles_retourneLaListe() {
        when(repository.findAll()).thenReturn(List.of(entite));

        assertThat(service.getAllProjetsDetailles()).containsExactly(entite);
    }

    @Test
    void getProjetDetaillesByProjet_retourneLesDetailsDuProjet() {
        when(repository.findByProjetId(3L)).thenReturn(List.of(entite));

        List<ProjetDetaille> resultat = service.getProjetDetaillesByProjet(3L);

        assertThat(resultat).containsExactly(entite);
    }

    @Test
    void assignProjetDetailleToProjet_associeLeProjet() {
        Projet projet = new Projet();
        projet.setId(3L);
        when(repository.findById(1L)).thenReturn(Optional.of(entite));
        when(projetRepository.findById(3L)).thenReturn(Optional.of(projet));
        when(repository.save(entite)).thenReturn(entite);

        ProjetDetaille resultat = service.assignProjetDetailleToProjet(1L, 3L);

        assertThat(resultat.getProjet()).isSameAs(projet);
        verify(repository).save(entite);
    }
}

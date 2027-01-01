package tn.esprit.backend.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.EquipeServiceImpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests unitaires de EquipeServiceImpl : le repository est simule avec Mockito (pas de base de donnees).
 */
@ExtendWith(MockitoExtension.class)
class EquipeServiceImplTest {

    @Mock
    EquipeRepository repository;

    @Mock
    EntrepriseRepository entrepriseRepository;

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    EquipeServiceImpl service;

    private Equipe entite;

    @BeforeEach
    void setUp() {
        entite = new Equipe();
        entite.setId(1L);
    }

    @Test
    void addEquipe_enregistreLEntite() {
        when(repository.save(entite)).thenReturn(entite);

        Equipe resultat = service.addEquipe(entite);

        assertThat(resultat).isSameAs(entite);
        verify(repository).save(entite);
    }

    @Test
    void updateEquipe_metAJourLEntite() {
        when(repository.save(entite)).thenReturn(entite);

        Equipe resultat = service.updateEquipe(entite);

        assertThat(resultat.getId()).isEqualTo(1L);
        verify(repository).save(entite);
    }

    @Test
    void deleteEquipe_supprimeParId() {
        service.deleteEquipe(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void getEquipeById_retourneLEntiteSiElleExiste() {
        when(repository.findById(1L)).thenReturn(Optional.of(entite));

        assertThat(service.getEquipeById(1L)).isSameAs(entite);
    }

    @Test
    void getEquipeById_retourneNullSiElleNExistePas() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThat(service.getEquipeById(99L)).isNull();
    }

    @Test
    void getAllEquipes_retourneLaListe() {
        when(repository.findAll()).thenReturn(List.of(entite));

        assertThat(service.getAllEquipes()).containsExactly(entite);
    }

    @Test
    void getEquipesByEntreprise_retourneLesEquipesDeLEntreprise() {
        when(repository.findByEntrepriseId(1L)).thenReturn(List.of(entite));

        List<Equipe> resultat = service.getEquipesByEntreprise(1L);

        assertThat(resultat).containsExactly(entite);
    }

    @Test
    void assignEquipeToEntreprise_associeLEntreprise() {
        Entreprise entreprise = new Entreprise();
        entreprise.setId(5L);
        when(repository.findById(1L)).thenReturn(Optional.of(entite));
        when(entrepriseRepository.findById(5L)).thenReturn(Optional.of(entreprise));
        when(repository.save(entite)).thenReturn(entite);

        Equipe resultat = service.assignEquipeToEntreprise(1L, 5L);

        assertThat(resultat.getEntreprise()).isSameAs(entreprise);
        verify(repository).save(entite);
    }

    @Test
    void assignEquipeToProjet_ajouteLeProjet() {
        Projet projet = new Projet();
        projet.setId(7L);
        entite.setProjets(new ArrayList<>());
        when(repository.findById(1L)).thenReturn(Optional.of(entite));
        when(projetRepository.findById(7L)).thenReturn(Optional.of(projet));
        when(repository.save(entite)).thenReturn(entite);

        Equipe resultat = service.assignEquipeToProjet(1L, 7L);

        assertThat(resultat.getProjets()).containsExactly(projet);
        verify(repository).save(entite);
    }
}

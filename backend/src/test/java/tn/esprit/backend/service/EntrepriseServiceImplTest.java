package tn.esprit.backend.service;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.service.impl.EntrepriseServiceImpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests unitaires de EntrepriseServiceImpl : le repository est simule avec Mockito (pas de base de donnees).
 */
@ExtendWith(MockitoExtension.class)
class EntrepriseServiceImplTest {

    @Mock
    EntrepriseRepository repository;


    @InjectMocks
    EntrepriseServiceImpl service;

    private Entreprise entite;

    @BeforeEach
    void setUp() {
        entite = new Entreprise();
        entite.setId(1L);
    }

    @Test
    void addEntreprise_enregistreLEntite() {
        when(repository.save(entite)).thenReturn(entite);

        Entreprise resultat = service.addEntreprise(entite);

        assertThat(resultat).isSameAs(entite);
        verify(repository).save(entite);
    }

    @Test
    void updateEntreprise_metAJourLEntite() {
        when(repository.save(entite)).thenReturn(entite);

        Entreprise resultat = service.updateEntreprise(entite);

        assertThat(resultat.getId()).isEqualTo(1L);
        verify(repository).save(entite);
    }

    @Test
    void deleteEntreprise_supprimeParId() {
        service.deleteEntreprise(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void getEntrepriseById_retourneLEntiteSiElleExiste() {
        when(repository.findById(1L)).thenReturn(Optional.of(entite));

        assertThat(service.getEntrepriseById(1L)).isSameAs(entite);
    }

    @Test
    void getEntrepriseById_retourneNullSiElleNExistePas() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThat(service.getEntrepriseById(99L)).isNull();
    }

    @Test
    void getAllEntreprises_retourneLaListe() {
        when(repository.findAll()).thenReturn(List.of(entite));

        assertThat(service.getAllEntreprises()).containsExactly(entite);
    }
}

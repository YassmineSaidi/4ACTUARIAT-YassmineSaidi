package tn.esprit.backend.service.impl;

import java.util.List;
import org.junit.jupiter.api.Test;
import tn.esprit.backend.entity.*;
import static org.mockito.Mockito.*;
import java.util.Optional;
import tn.esprit.backend.repository.*;
import static org.junit.jupiter.api.Assertions.*;

class EquipeServiceImplTest {
    private final EquipeRepository repo = mock(EquipeRepository.class);
    private final EntrepriseRepository entreprises = mock(EntrepriseRepository.class);
    private final ProjetRepository projets = mock(ProjetRepository.class);
    private final EquipeServiceImpl service = new EquipeServiceImpl(repo, entreprises, projets);

    @Test
    void ajoutRetourneEntitePersistee() {
        var input = new Equipe();
        var saved = new Equipe();
        saved.setId(7L);
        when(repo.save(input)).thenReturn(saved);
        assertSame(saved, service.addEquipe(input));
    }

    @Test
    void modificationEnregistreLesNouvellesValeurs() {
        var item = new Equipe();
        item.setId(7L);
        item.setNom("DevOps");
        when(repo.save(item)).thenReturn(item);
        assertSame(item, service.updateEquipe(item));
        verify(repo).save(item);
    }

    @Test
    void suppressionParIdentifiant() {
        service.deleteEquipe(7L);
        verify(repo).deleteById(7L);
    }

    @Test
    void rechercheExistante() {
        var item = new Equipe();
        when(repo.findById(7L)).thenReturn(Optional.of(item));
        assertSame(item, service.getEquipeById(7L));
    }

    @Test
    void rechercheAbsente() {
        when(repo.findById(99L)).thenReturn(Optional.empty());
        assertNull(service.getEquipeById(99L));
    }

    @Test
    void listeComplete() {
        var items = List.of(new Equipe(), new Equipe());
        when(repo.findAll()).thenReturn(items);
        assertEquals(items, service.getAllEquipes());
    }

    @Test
    void erreurDeSuppressionTransmise() {
        var error = new IllegalStateException("Suppression impossible");
        doThrow(error).when(repo).deleteById(7L);
        assertSame(error, assertThrows(IllegalStateException.class, () -> service.deleteEquipe(7L)));
    }

    @Test
    void filtrageParEntreprise() {
        var items = List.of(new Equipe());
        when(repo.findByEntrepriseId(8L)).thenReturn(items);
        assertEquals(items, service.getEquipesByEntreprise(8L));
    }

    @Test
    void affectationAEntreprise() {
        var item = new Equipe();
        var parent = new Entreprise();
        when(repo.findById(7L)).thenReturn(Optional.of(item));
        when(entreprises.findById(8L)).thenReturn(Optional.of(parent));
        when(repo.save(item)).thenReturn(item);
        assertSame(item, service.assignEquipeToEntreprise(7L, 8L));
        assertSame(parent, item.getEntreprise());
        verify(repo).save(item);
    }

    @Test
    void ajoutProjetConserveLesProjetsExistants() {
        var equipe = new Equipe();
        var ancien = new Projet();
        var nouveau = new Projet();
        equipe.getProjets().add(ancien);
        when(repo.findById(7L)).thenReturn(Optional.of(equipe));
        when(projets.findById(8L)).thenReturn(Optional.of(nouveau));
        when(repo.save(equipe)).thenReturn(equipe);
        assertSame(equipe, service.assignEquipeToProjet(7L, 8L));
        assertEquals(List.of(ancien, nouveau), equipe.getProjets());
        verify(repo).save(equipe);
    }
}

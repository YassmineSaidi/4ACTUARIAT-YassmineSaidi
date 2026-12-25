package tn.esprit.backend.service.impl;

import java.util.List;
import org.junit.jupiter.api.Test;
import tn.esprit.backend.entity.*;
import static org.mockito.Mockito.*;
import java.util.Optional;
import tn.esprit.backend.repository.*;
import static org.junit.jupiter.api.Assertions.*;

class ProjetDetailleServiceImplTest {
    private final ProjetDetailleRepository repo = mock(ProjetDetailleRepository.class);
    private final ProjetRepository projets = mock(ProjetRepository.class);
    private final ProjetDetailleServiceImpl service = new ProjetDetailleServiceImpl(repo, projets);

    @Test
    void ajoutRetourneEntitePersistee() {
        var input = new ProjetDetaille();
        var saved = new ProjetDetaille();
        saved.setId(7L);
        when(repo.save(input)).thenReturn(saved);
        assertSame(saved, service.addProjetDetaille(input));
    }

    @Test
    void modificationEnregistreLesNouvellesValeurs() {
        var item = new ProjetDetaille();
        item.setId(7L);
        item.setDescription("DevOps");
        when(repo.save(item)).thenReturn(item);
        assertSame(item, service.updateProjetDetaille(item));
        verify(repo).save(item);
    }

    @Test
    void suppressionParIdentifiant() {
        service.deleteProjetDetaille(7L);
        verify(repo).deleteById(7L);
    }

    @Test
    void rechercheExistante() {
        var item = new ProjetDetaille();
        when(repo.findById(7L)).thenReturn(Optional.of(item));
        assertSame(item, service.getProjetDetailleById(7L));
    }

    @Test
    void rechercheAbsente() {
        when(repo.findById(99L)).thenReturn(Optional.empty());
        assertNull(service.getProjetDetailleById(99L));
    }

    @Test
    void listeComplete() {
        var items = List.of(new ProjetDetaille(), new ProjetDetaille());
        when(repo.findAll()).thenReturn(items);
        assertEquals(items, service.getAllProjetsDetailles());
    }

    @Test
    void erreurDeSuppressionTransmise() {
        var error = new IllegalStateException("Suppression impossible");
        doThrow(error).when(repo).deleteById(7L);
        assertSame(error, assertThrows(IllegalStateException.class, () -> service.deleteProjetDetaille(7L)));
    }

    @Test
    void filtrageParProjet() {
        var items = List.of(new ProjetDetaille());
        when(repo.findByProjetId(8L)).thenReturn(items);
        assertEquals(items, service.getProjetDetaillesByProjet(8L));
    }

    @Test
    void affectationAProjet() {
        var item = new ProjetDetaille();
        var parent = new Projet();
        when(repo.findById(7L)).thenReturn(Optional.of(item));
        when(projets.findById(8L)).thenReturn(Optional.of(parent));
        when(repo.save(item)).thenReturn(item);
        assertSame(item, service.assignProjetDetailleToProjet(7L, 8L));
        assertSame(parent, item.getProjet());
        verify(repo).save(item);
    }
}

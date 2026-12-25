package tn.esprit.backend.service.impl;

import java.util.List;
import org.junit.jupiter.api.Test;
import tn.esprit.backend.entity.*;
import static org.mockito.Mockito.*;
import java.util.Optional;
import tn.esprit.backend.repository.*;
import static org.junit.jupiter.api.Assertions.*;

class ProjetServiceImplTest {
    private final ProjetRepository repo = mock(ProjetRepository.class);
    private final ProjetServiceImpl service = new ProjetServiceImpl(repo);

    @Test
    void ajoutRetourneEntitePersistee() {
        var input = new Projet();
        var saved = new Projet();
        saved.setId(7L);
        when(repo.save(input)).thenReturn(saved);
        assertSame(saved, service.addProjet(input));
    }

    @Test
    void modificationEnregistreLesNouvellesValeurs() {
        var item = new Projet();
        item.setId(7L);
        item.setSujet("DevOps");
        when(repo.save(item)).thenReturn(item);
        assertSame(item, service.updateProjet(item));
        verify(repo).save(item);
    }

    @Test
    void suppressionParIdentifiant() {
        service.deleteProjet(7L);
        verify(repo).deleteById(7L);
    }

    @Test
    void rechercheExistante() {
        var item = new Projet();
        when(repo.findById(7L)).thenReturn(Optional.of(item));
        assertSame(item, service.getProjetById(7L));
    }

    @Test
    void rechercheAbsente() {
        when(repo.findById(99L)).thenReturn(Optional.empty());
        assertNull(service.getProjetById(99L));
    }

    @Test
    void listeComplete() {
        var items = List.of(new Projet(), new Projet());
        when(repo.findAll()).thenReturn(items);
        assertEquals(items, service.getAllProjets());
    }

    @Test
    void erreurDeSuppressionTransmise() {
        var error = new IllegalStateException("Suppression impossible");
        doThrow(error).when(repo).deleteById(7L);
        assertSame(error, assertThrows(IllegalStateException.class, () -> service.deleteProjet(7L)));
    }
}

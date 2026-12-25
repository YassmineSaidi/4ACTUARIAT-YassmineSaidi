package tn.esprit.backend.service.impl;

import java.util.List;
import org.junit.jupiter.api.Test;
import tn.esprit.backend.entity.*;
import static org.mockito.Mockito.*;
import java.util.Optional;
import tn.esprit.backend.repository.*;
import static org.junit.jupiter.api.Assertions.*;

class EntrepriseServiceImplTest {
    private final EntrepriseRepository repo = mock(EntrepriseRepository.class);
    private final EntrepriseServiceImpl service = new EntrepriseServiceImpl(repo);

    @Test
    void ajoutRetourneEntitePersistee() {
        var input = new Entreprise();
        var saved = new Entreprise();
        saved.setId(7L);
        when(repo.save(input)).thenReturn(saved);
        assertSame(saved, service.addEntreprise(input));
    }

    @Test
    void modificationEnregistreLesNouvellesValeurs() {
        var item = new Entreprise();
        item.setId(7L);
        item.setNom("DevOps");
        when(repo.save(item)).thenReturn(item);
        assertSame(item, service.updateEntreprise(item));
        verify(repo).save(item);
    }

    @Test
    void suppressionParIdentifiant() {
        service.deleteEntreprise(7L);
        verify(repo).deleteById(7L);
    }

    @Test
    void rechercheExistante() {
        var item = new Entreprise();
        when(repo.findById(7L)).thenReturn(Optional.of(item));
        assertSame(item, service.getEntrepriseById(7L));
    }

    @Test
    void rechercheAbsente() {
        when(repo.findById(99L)).thenReturn(Optional.empty());
        assertNull(service.getEntrepriseById(99L));
    }

    @Test
    void listeComplete() {
        var items = List.of(new Entreprise(), new Entreprise());
        when(repo.findAll()).thenReturn(items);
        assertEquals(items, service.getAllEntreprises());
    }

    @Test
    void erreurDeSuppressionTransmise() {
        var error = new IllegalStateException("Suppression impossible");
        doThrow(error).when(repo).deleteById(7L);
        assertSame(error, assertThrows(IllegalStateException.class, () -> service.deleteEntreprise(7L)));
    }
}

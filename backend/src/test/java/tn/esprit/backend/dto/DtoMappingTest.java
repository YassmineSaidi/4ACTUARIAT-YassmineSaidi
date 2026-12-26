package tn.esprit.backend.dto;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class DtoMappingTest {

    @Test
    void entrepriseMapping() {
        var dto = new EntrepriseDTO(
                1L, "ESPRIT", "Tunis");

        var entity = dto.toEntity(dto.id());

        assertEquals(1L, entity.getId());
        assertEquals("ESPRIT", entity.getNom());
        assertEquals("Tunis", entity.getAdresse());
        assertNull(dto.toEntity(null).getId());
    }

    @Test
    void projetMapping() {
        var dto = new ProjetDTO(1L, "DevOps");

        var entity = dto.toEntity(dto.id());

        assertEquals(1L, entity.getId());
        assertEquals("DevOps", entity.getSujet());
        assertNull(dto.toEntity(null).getId());
    }

    @Test
    void equipeAvecEntreprise() {
        var dto = new EquipeDTO(
                1L, "Equipe DevOps", "Cloud",
                new ReferenceDTO(2L));

        var entity = dto.toEntity(dto.id());

        assertEquals(1L, entity.getId());
        assertEquals("Equipe DevOps", entity.getNom());
        assertEquals("Cloud", entity.getSpecialite());
        assertNotNull(entity.getEntreprise());
        assertEquals(2L, entity.getEntreprise().getId());
    }

    @Test
    void equipeSansEntreprise() {
        var dto = new EquipeDTO(
                1L, "Equipe DevOps", "Cloud", null);

        assertNull(dto.toEntity(1L).getEntreprise());
    }

    @Test
    void equipeAvecReferenceVide() {
        var dto = new EquipeDTO(
                1L, "Equipe DevOps", "Cloud",
                new ReferenceDTO(null));

        assertNull(dto.toEntity(1L).getEntreprise());
    }

    @Test
    void projetDetailleAvecProjet() {
        LocalDate date = LocalDate.of(2026, 12, 26);

        var dto = new ProjetDetailleDTO(
                1L, "Application DevOps", "Spring Boot",
                1000.0, date, new ReferenceDTO(2L));

        var entity = dto.toEntity(dto.id());

        assertEquals(1L, entity.getId());
        assertEquals("Application DevOps", entity.getDescription());
        assertEquals("Spring Boot", entity.getTechnologie());
        assertEquals(1000.0, entity.getCoutProvisoire());
        assertEquals(date, entity.getDateDebut());
        assertNotNull(entity.getProjet());
        assertEquals(2L, entity.getProjet().getId());
    }

    @Test
    void projetDetailleSansProjet() {
        var dto = new ProjetDetailleDTO(
                1L, "Application", "Angular",
                1000.0, LocalDate.now(), null);

        assertNull(dto.toEntity(1L).getProjet());
    }

    @Test
    void projetDetailleAvecReferenceVide() {
        var dto = new ProjetDetailleDTO(
                1L, "Application", "Angular",
                1000.0, LocalDate.now(),
                new ReferenceDTO(null));

        assertNull(dto.toEntity(1L).getProjet());
    }
}

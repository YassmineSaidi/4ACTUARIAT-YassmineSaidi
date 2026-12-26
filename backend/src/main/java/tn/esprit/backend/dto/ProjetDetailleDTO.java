package tn.esprit.backend.dto;

import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.entity.Projet;
import java.time.LocalDate;

public record ProjetDetailleDTO(Long id, String description, String technologie, Double coutProvisoire, LocalDate dateDebut, ReferenceDTO projet) {

    public ProjetDetaille toEntity(Long entityId) {
        ProjetDetaille entity = new ProjetDetaille();
        entity.setId(entityId);
        entity.setDescription(description);
        entity.setTechnologie(technologie);
        entity.setCoutProvisoire(coutProvisoire);
        entity.setDateDebut(dateDebut);
        if (projet != null && projet.id() != null) {
            Projet ref = new Projet();
            ref.setId(projet.id());
            entity.setProjet(ref);
        }
        return entity;
    }
}

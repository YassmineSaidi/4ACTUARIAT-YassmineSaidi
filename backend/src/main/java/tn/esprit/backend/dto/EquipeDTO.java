package tn.esprit.backend.dto;

import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Entreprise;

public record EquipeDTO(Long id, String nom, String specialite, ReferenceDTO entreprise) {

    public Equipe toEntity(Long entityId) {
        Equipe entity = new Equipe();
        entity.setId(entityId);
        entity.setNom(nom);
        entity.setSpecialite(specialite);
        if (entreprise != null && entreprise.id() != null) {
            Entreprise ref = new Entreprise();
            ref.setId(entreprise.id());
            entity.setEntreprise(ref);
        }
        return entity;
    }
}

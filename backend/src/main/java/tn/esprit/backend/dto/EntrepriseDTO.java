package tn.esprit.backend.dto;

import tn.esprit.backend.entity.Entreprise;

public record EntrepriseDTO(Long id, String nom, String adresse) {

    public Entreprise toEntity(Long entityId) {
        Entreprise entity = new Entreprise();
        entity.setId(entityId);
        entity.setNom(nom);
        entity.setAdresse(adresse);
        return entity;
    }
}

package tn.esprit.backend.dto;

import tn.esprit.backend.entity.Projet;

public record ProjetDTO(Long id, String sujet) {

    public Projet toEntity(Long entityId) {
        Projet entity = new Projet();
        entity.setId(entityId);
        entity.setSujet(sujet);
        return entity;
    }
}

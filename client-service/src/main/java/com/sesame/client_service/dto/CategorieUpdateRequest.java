package com.sesame.client_service.dto;

import com.sesame.client_service.model.CategorieClient;
import jakarta.validation.constraints.NotNull;

public class CategorieUpdateRequest {

    @NotNull(message = "La catégorie est obligatoire")
    private CategorieClient categorie;

    public CategorieUpdateRequest() {
    }

    public CategorieUpdateRequest(CategorieClient categorie) {
        this.categorie = categorie;
    }

    public CategorieClient getCategorie() {
        return categorie;
    }

    public void setCategorie(CategorieClient categorie) {
        this.categorie = categorie;
    }
}

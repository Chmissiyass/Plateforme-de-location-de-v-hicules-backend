package com.sesame.vehicule_service.dto;

import com.sesame.vehicule_service.model.StatutVehicule;
import jakarta.validation.constraints.NotNull;

public class StatutUpdateRequest {

    @NotNull(message = "Le statut est obligatoire")
    private StatutVehicule statut;

    public StatutUpdateRequest() {
    }

    public StatutUpdateRequest(StatutVehicule statut) {
        this.statut = statut;
    }

    public StatutVehicule getStatut() {
        return statut;
    }

    public void setStatut(StatutVehicule statut) {
        this.statut = statut;
    }
}

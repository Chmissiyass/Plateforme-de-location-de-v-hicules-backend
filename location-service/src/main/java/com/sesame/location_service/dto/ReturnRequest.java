package com.sesame.location_service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class ReturnRequest {

    @NotNull(message = "Le kilométrage de retour est obligatoire")
    @Min(value = 0, message = "Le kilométrage doit être positif")
    private Integer kmRetour;

    private LocalDate dateRetourEffectif;

    public ReturnRequest() {}

    public Integer getKmRetour() { return kmRetour; }
    public void setKmRetour(Integer kmRetour) { this.kmRetour = kmRetour; }
    public LocalDate getDateRetourEffectif() { return dateRetourEffectif; }
    public void setDateRetourEffectif(LocalDate dateRetourEffectif) { this.dateRetourEffectif = dateRetourEffectif; }
}

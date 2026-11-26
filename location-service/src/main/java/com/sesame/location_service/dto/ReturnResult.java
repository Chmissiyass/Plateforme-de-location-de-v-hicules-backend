package com.sesame.location_service.dto;

import com.sesame.location_service.model.Location;
import java.math.BigDecimal;

public class ReturnResult {
    private Location location;
    private int kmParcourus;
    private long joursRetard;
    private BigDecimal penaliteRetard;
    private BigDecimal montantFinal;

    public ReturnResult() {}

    public ReturnResult(Location location, int kmParcourus, long joursRetard, BigDecimal penaliteRetard, BigDecimal montantFinal) {
        this.location = location;
        this.kmParcourus = kmParcourus;
        this.joursRetard = joursRetard;
        this.penaliteRetard = penaliteRetard;
        this.montantFinal = montantFinal;
    }

    public Location getLocation() { return location; }
    public void setLocation(Location location) { this.location = location; }
    public int getKmParcourus() { return kmParcourus; }
    public void setKmParcourus(int kmParcourus) { this.kmParcourus = kmParcourus; }
    public long getJoursRetard() { return joursRetard; }
    public void setJoursRetard(long joursRetard) { this.joursRetard = joursRetard; }
    public BigDecimal getPenaliteRetard() { return penaliteRetard; }
    public void setPenaliteRetard(BigDecimal penaliteRetard) { this.penaliteRetard = penaliteRetard; }
    public BigDecimal getMontantFinal() { return montantFinal; }
    public void setMontantFinal(BigDecimal montantFinal) { this.montantFinal = montantFinal; }
}

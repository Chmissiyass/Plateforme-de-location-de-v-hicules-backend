package com.sesame.location_service.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class StatistiquesResponse {
    private BigDecimal chiffreAffairesTotal;
    private BigDecimal chiffreAffairesMois;
    private int totalLocations;
    private int locationsEnCours;
    private int locationsReservees;
    private int locationsTerminees;
    private int locationsAnnulees;
    private double tauxOccupation;
    private List<Map<String, Object>> topVehicules;

    public StatistiquesResponse() {}

    public BigDecimal getChiffreAffairesTotal() { return chiffreAffairesTotal; }
    public void setChiffreAffairesTotal(BigDecimal chiffreAffairesTotal) { this.chiffreAffairesTotal = chiffreAffairesTotal; }
    public BigDecimal getChiffreAffairesMois() { return chiffreAffairesMois; }
    public void setChiffreAffairesMois(BigDecimal chiffreAffairesMois) { this.chiffreAffairesMois = chiffreAffairesMois; }
    public int getTotalLocations() { return totalLocations; }
    public void setTotalLocations(int totalLocations) { this.totalLocations = totalLocations; }
    public int getLocationsEnCours() { return locationsEnCours; }
    public void setLocationsEnCours(int locationsEnCours) { this.locationsEnCours = locationsEnCours; }
    public int getLocationsReservees() { return locationsReservees; }
    public void setLocationsReservees(int locationsReservees) { this.locationsReservees = locationsReservees; }
    public int getLocationsTerminees() { return locationsTerminees; }
    public void setLocationsTerminees(int locationsTerminees) { this.locationsTerminees = locationsTerminees; }
    public int getLocationsAnnulees() { return locationsAnnulees; }
    public void setLocationsAnnulees(int locationsAnnulees) { this.locationsAnnulees = locationsAnnulees; }
    public double getTauxOccupation() { return tauxOccupation; }
    public void setTauxOccupation(double tauxOccupation) { this.tauxOccupation = tauxOccupation; }
    public List<Map<String, Object>> getTopVehicules() { return topVehicules; }
    public void setTopVehicules(List<Map<String, Object>> topVehicules) { this.topVehicules = topVehicules; }
}

package com.sesame.location_service.dto;

import java.math.BigDecimal;

public class SimulationResult {
    private long nbJours;
    private BigDecimal prixJournalier;
    private BigDecimal prixBase;
    private String categorieClient;
    private double pourcentageRemise;
    private BigDecimal montantRemise;
    private BigDecimal montantTotal;

    public SimulationResult() {}

    public SimulationResult(long nbJours, BigDecimal prixJournalier, BigDecimal prixBase,
                            String categorieClient, double pourcentageRemise,
                            BigDecimal montantRemise, BigDecimal montantTotal) {
        this.nbJours = nbJours;
        this.prixJournalier = prixJournalier;
        this.prixBase = prixBase;
        this.categorieClient = categorieClient;
        this.pourcentageRemise = pourcentageRemise;
        this.montantRemise = montantRemise;
        this.montantTotal = montantTotal;
    }

    public long getNbJours() { return nbJours; }
    public void setNbJours(long nbJours) { this.nbJours = nbJours; }
    public BigDecimal getPrixJournalier() { return prixJournalier; }
    public void setPrixJournalier(BigDecimal prixJournalier) { this.prixJournalier = prixJournalier; }
    public BigDecimal getPrixBase() { return prixBase; }
    public void setPrixBase(BigDecimal prixBase) { this.prixBase = prixBase; }
    public String getCategorieClient() { return categorieClient; }
    public void setCategorieClient(String categorieClient) { this.categorieClient = categorieClient; }
    public double getPourcentageRemise() { return pourcentageRemise; }
    public void setPourcentageRemise(double pourcentageRemise) { this.pourcentageRemise = pourcentageRemise; }
    public BigDecimal getMontantRemise() { return montantRemise; }
    public void setMontantRemise(BigDecimal montantRemise) { this.montantRemise = montantRemise; }
    public BigDecimal getMontantTotal() { return montantTotal; }
    public void setMontantTotal(BigDecimal montantTotal) { this.montantTotal = montantTotal; }
}

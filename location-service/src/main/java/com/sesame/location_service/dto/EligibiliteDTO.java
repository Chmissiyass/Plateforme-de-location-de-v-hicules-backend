package com.sesame.location_service.dto;

public class EligibiliteDTO {
    private boolean eligible;
    private int age;
    private boolean permisValide;
    private long joursAvantExpirationPermis;
    private String motif;

    public EligibiliteDTO() {}

    public boolean isEligible() { return eligible; }
    public void setEligible(boolean eligible) { this.eligible = eligible; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public boolean isPermisValide() { return permisValide; }
    public void setPermisValide(boolean permisValide) { this.permisValide = permisValide; }
    public long getJoursAvantExpirationPermis() { return joursAvantExpirationPermis; }
    public void setJoursAvantExpirationPermis(long joursAvantExpirationPermis) { this.joursAvantExpirationPermis = joursAvantExpirationPermis; }
    public String getMotif() { return motif; }
    public void setMotif(String motif) { this.motif = motif; }
}

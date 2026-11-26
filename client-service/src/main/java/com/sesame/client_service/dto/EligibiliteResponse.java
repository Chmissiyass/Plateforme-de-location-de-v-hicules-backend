package com.sesame.client_service.dto;

public class EligibiliteResponse {

    private boolean eligible;
    private int age;
    private boolean permisValide;
    private long joursAvantExpirationPermis;
    private String motif;

    public EligibiliteResponse() {
    }

    public EligibiliteResponse(boolean eligible, int age, boolean permisValide, long joursAvantExpirationPermis, String motif) {
        this.eligible = eligible;
        this.age = age;
        this.permisValide = permisValide;
        this.joursAvantExpirationPermis = joursAvantExpirationPermis;
        this.motif = motif;
    }

    public boolean isEligible() {
        return eligible;
    }

    public void setEligible(boolean eligible) {
        this.eligible = eligible;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public boolean isPermisValide() {
        return permisValide;
    }

    public void setPermisValide(boolean permisValide) {
        this.permisValide = permisValide;
    }

    public long getJoursAvantExpirationPermis() {
        return joursAvantExpirationPermis;
    }

    public void setJoursAvantExpirationPermis(long joursAvantExpirationPermis) {
        this.joursAvantExpirationPermis = joursAvantExpirationPermis;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }
}

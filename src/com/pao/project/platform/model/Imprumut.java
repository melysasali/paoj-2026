package com.pao.project.platform.model;

import java.time.LocalDate;

public class Imprumut {
    private String idImprumut;
    private Utilizator utilizator;
    private Carte carte;
    private LocalDate dataImprumut;
    private boolean activ;

    public Imprumut(String idImprumut, Utilizator utilizator, Carte carte) {
        this.idImprumut = idImprumut;
        this.utilizator = utilizator;
        this.carte = carte;
        this.dataImprumut = LocalDate.now();
        this.activ = true;
    }

    public Utilizator getUtilizator() { return utilizator; }
    public Carte getCarte() { return carte; }
    public boolean isActiv() { return activ; }
    public void setActiv(boolean activ) { this.activ = activ; }

    @Override
    public String toString() {
        return "Imprumut [ID=" + idImprumut + ", Utilizator=" + utilizator.getNume() + ", Carte=" + carte.getTitlu() + ", Activ=" + activ + "]";
    }
}

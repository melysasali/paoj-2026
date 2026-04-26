package com.pao.project.platform.model;

public class Utilizator extends Persoana {
    private Companie companie;

    public Utilizator(String id, String nume, String email, Companie companie) {
        super(id, nume, email);
        this.companie = companie;
    }

    @Override
    public String getTipPersoana() {
        return "Utilizator Standard";
    }

    public Companie getCompanie() { return companie; }
    public void setCompanie(Companie companie) { this.companie = companie; }

    @Override
    public String toString() {
        return "Utilizator: " + nume + " (Companie: " + companie.getNume() + ")";
    }
}
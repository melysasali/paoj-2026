package com.pao.project.platform.model;

public class Curier extends Persoana {
    private String masina;

    public Curier(String id, String nume, String email, String masina) {
        super(id, nume, email);
        this.masina = masina;
    }

    @Override
    public String getTipPersoana() {
        return "Curier Partener";
    }

    public String getMasina() { return masina; }
    public void setMasina(String masina) { this.masina = masina; }
}

package com.pao.project.platform.model;

public class Companie {
    private String nume;
    private String cui;

    public Companie(String nume, String cui) {
        this.nume = nume;
        this.cui = cui;
    }

    public String getNume() {
        return nume;
    }

    public void setNume(String nume) {
        this.nume = nume;
    }

    public String getCui() {
        return cui;
    }

    public void setCui(String cui) {
        this.cui = cui;
    }
}
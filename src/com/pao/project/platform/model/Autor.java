package com.pao.project.platform.model;

public class Autor {
    private String nume;
    private String nationalitate;

    public Autor(String nume, String nationalitate) {
        this.nume = nume;
        this.nationalitate = nationalitate;
    }

    public String getNume() { return nume; }
    public void setNume(String nume) { this.nume = nume; }

    @Override
    public String toString() {
        return nume + " (" + nationalitate + ")";
    }
}

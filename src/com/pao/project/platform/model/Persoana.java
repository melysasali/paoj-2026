package com.pao.project.platform.model;

public abstract class Persoana {
    protected String id;
    protected String nume;
    protected String email;

    public Persoana(String id, String nume, String email) {
        this.id = id;
        this.nume = nume;
        this.email = email;
    }
    public abstract String getTipPersoana();

    public String getNume() { return nume; }
    public String getEmail() { return email; }
    public void setNume(String nume) { this.nume = nume; }
    public void setEmail(String email) { this.email = email; }
    public String getId() { return id; }
}
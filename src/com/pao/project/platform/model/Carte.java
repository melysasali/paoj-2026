package com.pao.project.platform.model;

public class Carte implements Comparable<Carte> {
    private String titlu;
    private String autor;
    private CodISBN isbn;

    public Carte(String titlu, String autor, CodISBN isbn) {
        this.titlu = titlu;
        this.autor = autor;
        this.isbn = isbn;
    }

    public CodISBN getIsbn() {
        return isbn;
    }

    public String getTitlu() {
        return titlu;
    }

    public String getAutor() {
        return autor;
    }

    @Override
    public int compareTo(Carte altaCarte) {
        return this.titlu.compareTo(altaCarte.titlu);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Carte carte = (Carte) o;
        return isbn.equals(carte.isbn);
    }

    @Override
    public int hashCode() {
        return isbn.hashCode();
    }

    @Override
    public String toString() {
        return "Carte: '" + titlu + "' de " + autor;
    }
}
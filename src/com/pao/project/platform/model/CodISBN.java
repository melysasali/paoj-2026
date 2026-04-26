package com.pao.project.platform.model;

import java.util.Objects;

public final class CodISBN {
    private final String valoare;

    public CodISBN(String valoare) {
        this.valoare = valoare;
    }

    public String getValoare() {
        return valoare;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CodISBN codISBN = (CodISBN) o;
        return Objects.equals(valoare, codISBN.valoare);
    }

    @Override
    public int hashCode() {
        return Objects.hash(valoare);
    }
}
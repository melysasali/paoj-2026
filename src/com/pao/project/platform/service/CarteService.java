package com.pao.project.platform.service;
import com.pao.project.platform.model.Carte;
import com.pao.project.platform.model.CodISBN;
import com.pao.project.platform.exception.CarteNedisponibilaException;

import java.util.*;

public class CarteService {
    private static CarteService instance;
    private Map<CodISBN, Carte> catalogCarti;
    private Set<Carte> cartiSortate;

    private CarteService() {
        catalogCarti = new HashMap<>();
        cartiSortate = new TreeSet<>();
    }

    public static CarteService getInstance() {
        if (instance == null) {
            instance = new CarteService();
        }
        return instance;
    }

    public void adaugaCarte(Carte carte) {
        catalogCarti.put(carte.getIsbn(), carte);
        cartiSortate.add(carte);
    }

    public Carte cautaDupaIsbn(CodISBN isbn) throws CarteNedisponibilaException {
        if (!catalogCarti.containsKey(isbn)) {
            throw new CarteNedisponibilaException("Cartea cu ISBN-ul " + isbn.getValoare() + " nu există în platformă.");
        }
        return catalogCarti.get(isbn);
    }

    public Set<Carte> getToateCartileSortate() {
        return cartiSortate;
    }
}
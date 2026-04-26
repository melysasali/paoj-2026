package com.pao.project.platform.service;

import com.pao.project.platform.model.Companie;
import com.pao.project.platform.model.Utilizator;
import com.pao.project.platform.exception.UtilizatorNegasitException;

import java.util.ArrayList;
import java.util.List;

public class UtilizatorService {
    private static UtilizatorService instance;
    private List<Companie> companii;
    private List<Utilizator> utilizatori;

    private UtilizatorService() {
        companii = new ArrayList<>();
        utilizatori = new ArrayList<>();
    }

    public static UtilizatorService getInstance() {
        if (instance == null) {
            instance = new UtilizatorService();
        }
        return instance;
    }

    public void adaugaCompanie(Companie companie) {
        companii.add(companie);
    }

    public void adaugaUtilizator(Utilizator u) {
        utilizatori.add(u);
    }

    public Utilizator cautaUtilizatorDupaId(String id) throws UtilizatorNegasitException {
        for (Utilizator u : utilizatori) {
            if (u.getId().equals(id)) {
                return u;
            }
        }
        throw new UtilizatorNegasitException("Utilizatorul cu ID-ul " + id + " nu a fost gasit!");
    }

    public List<Utilizator> getTotiUtilizatorii() {
        return utilizatori;
    }
}

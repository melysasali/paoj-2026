package com.pao.project.platform;

import com.pao.project.platform.model.*;
import com.pao.project.platform.service.*;
import com.pao.project.platform.exception.*;

public class Main {
    public static void main(String[] args) {
        System.out.println("Pornire Platforma Imprumut Carti\n");

        CarteService carteService = CarteService.getInstance();
        UtilizatorService utilizatorService = UtilizatorService.getInstance();

        try {
            Companie comp = new Companie("Tech Solutions", "RO12345");
            utilizatorService.adaugaCompanie(comp);
            System.out.println("1. Companie adaugata: " + comp.getNume());

            Utilizator user1 = new Utilizator("U01", "Andrei Popescu", "andrei@tech.ro", comp);
            utilizatorService.adaugaUtilizator(user1);
            System.out.println("2. " + user1.toString() + " a fost inregistrat.");

            CodISBN isbn1 = new CodISBN("978-3-16-148410-0");
            Carte carte1 = new Carte("Clean Code", "Robert C. Martin", isbn1);
            CodISBN isbn2 = new CodISBN("978-0-13-468599-1");
            Carte carte2 = new Carte("Effective Java", "Joshua Bloch", isbn2);

            carteService.adaugaCarte(carte1);
            carteService.adaugaCarte(carte2);
            System.out.println("3. Carti adaugate in catalog.");

            Carte gasita = carteService.cautaDupaIsbn(isbn1);
            System.out.println("4. Carte cautata: " + gasita.getTitlu());

            System.out.println("5. Verificare disponibilitate pentru carte existenta...");
            carteService.cautaDupaIsbn(isbn2); // Nu da exceptie

            Imprumut imp1 = new Imprumut("IMP-001", user1, carte1);
            System.out.println("6. Carte imprumutata: " + imp1.toString());

            imp1.setActiv(false);
            System.out.println("7. Carte returnata. Status activ: " + imp1.isActiv());

            System.out.println("8. Istoric utilizator " + user1.getNume() + ": 1 carte citita (" + imp1.getCarte().getTitlu() + ")");

            System.out.println("9. Carti disponibile (Sortate alfabetic):");
            for (Carte c : carteService.getToateCartileSortate()) {
                System.out.println("   - " + c.getTitlu() + " de " + c.getAutor());
            }

            System.out.println("\n10. Simulare eroare (Căutare ISBN inexistent):");
            carteService.cautaDupaIsbn(new CodISBN("111-inexistent"));

        } catch (CarteNedisponibilaException e) {
            System.out.println("Eroare prinsa: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Eroare generala: " + e.getMessage());
        }
    }
}
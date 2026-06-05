package com.pao.project.platform;

import com.pao.project.platform.exception.CarteNedisponibilaException;
import com.pao.project.platform.model.*;
import com.pao.project.platform.repository.*;
import com.pao.project.platform.service.AuditService;
import com.pao.project.platform.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.Statement;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        System.out.println("=== Pornire Platforma Imprumut Carti — Etapa II ===\n");

        initSchema();

        AuditService audit = AuditService.getInstance();
        CompanieRepository companieRepo   = new CompanieRepository();
        UtilizatorRepository utilizatorRepo = new UtilizatorRepository();
        CarteRepository carteRepo          = new CarteRepository();
        ImprumutRepository imprumutRepo    = new ImprumutRepository();

        try {

            Companie comp = new Companie("Tech Solutions", "RO12345");
            companieRepo.save(comp);
            audit.log("adauga_companie");
            System.out.println("1. Companie adaugata: " + comp.getNume() + " (CUI: " + comp.getCui() + ")");

            Utilizator user1 = new Utilizator("U01", "Andrei Popescu", "andrei@tech.ro", comp);
            utilizatorRepo.save(user1);
            audit.log("inregistrare_utilizator");
            System.out.println("2. Utilizator inregistrat: " + user1);

            CodISBN isbn1 = new CodISBN("978-3-16-148410-0");
            Carte carte1  = new Carte("Clean Code", "Robert C. Martin", isbn1);
            CodISBN isbn2 = new CodISBN("978-0-13-468599-1");
            Carte carte2  = new Carte("Effective Java", "Joshua Bloch", isbn2);

            carteRepo.save(carte1);
            carteRepo.save(carte2);
            audit.log("adauga_carte");
            System.out.println("3. Carti adaugate in catalog (BD).");

            Carte gasita = carteRepo.findByIsbn(isbn1.getValoare())
                    .orElseThrow(() -> new CarteNedisponibilaException(
                            "ISBN-ul " + isbn1.getValoare() + " nu exista."));
            audit.log("cauta_carte_isbn");
            System.out.println("4. Carte gasita in BD: " + gasita.getTitlu());
            boolean disponibila = carteRepo.findByIsbn(isbn2.getValoare()).isPresent();
            audit.log("verifica_disponibilitate");
            System.out.println("5. Cartea '" + carte2.getTitlu() + "' este " +
                    (disponibila ? "disponibila" : "indisponibila") + " in catalog.");
            Imprumut imp1 = new Imprumut("IMP-001", user1, carte1);
            imprumutRepo.save(imp1);   // <-- tranzactie: insert + update disponibila=0
            audit.log("imprumuta_carte");
            System.out.println("6. " + imp1);
            imprumutRepo.returneazaCarte("IMP-001");  // <-- tranzactie: update activ=0 + disponibila=1
            audit.log("returneaza_carte");
            System.out.println("7. Cartea a fost returnata (imprumut IMP-001 inchis).");
            List<Imprumut> istoric = imprumutRepo.findByUtilizatorId("U01");
            audit.log("afisare_istoric_utilizator");
            System.out.println("8. Istoric " + user1.getNume() + ":");
            for (Imprumut i : istoric) {
                System.out.println("   - " + i.getCarte().getTitlu() +
                        " | Data: " + i.getDataImprumut() +
                        " | Activ: " + i.isActiv());
            }

            audit.log("listeaza_carti_sortate");
            System.out.println("9. Carti disponibile (sortate alfabetic din BD):");
            for (Carte c : carteRepo.findAll()) {
                System.out.println("   - " + c.getTitlu() + " de " + c.getAutor());
            }

            audit.log("cauta_isbn_inexistent");
            System.out.println("\n10. Simulare eroare (ISBN inexistent):");
            carteRepo.findByIsbn("111-inexistent")
                    .orElseThrow(() -> new CarteNedisponibilaException(
                            "Cartea cu ISBN-ul 111-inexistent nu exista in platforma."));

        } catch (CarteNedisponibilaException e) {
            System.out.println("    Eroare prinsa: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("    Eroare generala: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("\n=== Interogari avansate (JOIN) ===");

        CarteRepository carteRepo2        = new CarteRepository();
        UtilizatorRepository utilRepo2    = new UtilizatorRepository();

        System.out.println("\n[JOIN 1] Carti imprumutate activ:");
        List<String> activeLoans = carteRepo2.findCartiImprumutateActiv();
        if (activeLoans.isEmpty()) System.out.println("   (niciuna activa in acest moment)");
        else activeLoans.forEach(s -> System.out.println("   " + s));

        System.out.println("\n[JOIN 2] Top carti dupa numarul de imprumuturi:");
        carteRepo2.findTopCartiDupaImprumuturi().forEach(s -> System.out.println("   " + s));

        System.out.println("\n[JOIN 3] Utilizatori cu numarul de imprumuturi:");
        utilRepo2.findUtilizatoriCuImprumuturi().forEach(s -> System.out.println("   " + s));

        System.out.println("\n=== Finalizat. Fisier audit.csv actualizat. ===");
    }

    private static void initSchema() {
        String schema = """
                PRAGMA foreign_keys = ON;
                DROP TABLE IF EXISTS imprumuturi;
                DROP TABLE IF EXISTS utilizatori;
                DROP TABLE IF EXISTS companii;
                DROP TABLE IF EXISTS carti;
                DROP TABLE IF EXISTS autori;
                
                CREATE TABLE autori (
                    id            INTEGER PRIMARY KEY AUTOINCREMENT,
                    nume          TEXT NOT NULL,
                    nationalitate TEXT NOT NULL
                );
                CREATE TABLE companii (
                    id   INTEGER PRIMARY KEY AUTOINCREMENT,
                    nume TEXT NOT NULL,
                    cui  TEXT NOT NULL UNIQUE
                );
                CREATE TABLE carti (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    titlu       TEXT NOT NULL,
                    autor       TEXT NOT NULL,
                    isbn        TEXT NOT NULL UNIQUE,
                    disponibila INTEGER NOT NULL DEFAULT 1
                );
                CREATE TABLE utilizatori (
                    id          TEXT PRIMARY KEY,
                    nume        TEXT NOT NULL,
                    email       TEXT NOT NULL,
                    companie_id INTEGER NOT NULL,
                    FOREIGN KEY (companie_id) REFERENCES companii(id)
                );
                CREATE TABLE imprumuturi (
                    id              TEXT PRIMARY KEY,
                    utilizator_id   TEXT NOT NULL,
                    carte_id        INTEGER NOT NULL,
                    data_imprumut   TEXT NOT NULL,
                    activ           INTEGER NOT NULL DEFAULT 1,
                    FOREIGN KEY (utilizator_id) REFERENCES utilizatori(id),
                    FOREIGN KEY (carte_id)      REFERENCES carti(id)
                );
                """;

        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (Statement stmt = conn.createStatement()) {
            for (String sql : schema.split(";")) {
                String trimmed = sql.trim();
                if (!trimmed.isEmpty()) {
                    stmt.execute(trimmed);
                }
            }
            System.out.println("[DB] Schema initializata cu succes.\n");
        } catch (Exception e) {
            System.err.println("[DB] Eroare la initializarea schemei: " + e.getMessage());
        }
    }
}
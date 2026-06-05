# Proiect PAO — Platformă de Împrumuturi Cărți (Tip Bookster)
**Etapa I - Modelare și implementare OOP**

Acest proiect simulează o platformă de tip Bookster, care permite companiilor partenere să ofere angajaților (utilizatorilor) posibilitatea de a împrumuta cărți dintr-un catalog digital.

## 1. Acțiuni / Interogări posibile în sistem (10 acțiuni)
Sistemul permite următoarele operații, toate fiind demonstrate funcțional în clasa `Main`:

1. **Adăugarea unei companii partenere** în sistem.
2. **Înregistrarea unui utilizator nou**, asociat companiei sale.
3. **Adăugarea de cărți** în catalogul general al platformei (folosind identificatori unici ISBN).
4. **Căutarea unei cărți specifice** folosind codul său ISBN.
5. **Verificarea disponibilității** unei cărți în catalog.
6. **Împrumutarea unei cărți** (crearea unei tranzacții între un utilizator și o carte).
7. **Returnarea unei cărți** (marcarea împrumutului ca fiind inactiv/finalizat).
8. **Afișarea istoricului/detaliilor de împrumut** pentru un anumit utilizator.
9. **Listarea tuturor cărților disponibile**, sortate automat alfabetic după titlu.
10. **Tratarea controlată a erorilor de sistem**, prin căutarea unor resurse inexistente (ex: un ISBN care nu există) și aruncarea/prinderea excepțiilor personalizate.

## 2. Tipuri de obiecte din domeniu (Clase Model)
Proiectul conține 8 clase de domeniu principale, modelate folosind principiile OOP (moștenire, abstractizare, imutabilitate):

1. `Persoana` - Clasă **abstractă** care definește atributele de bază (id, nume, email).
2. `Utilizator` - Extinde `Persoana`, reprezentând un angajat al unei companii partenere.
3. `Curier` - Extinde `Persoana`, reprezentând persoana care livrează cărțile.
4. `Companie` - Modelează compania parteneră la care sunt angajați utilizatorii.
5. `Carte` - Entitate ce implementează `Comparable` pentru a putea fi sortată în colecții.
6. `CodISBN` - Clasă **imutabilă** (fără setteri, atribute final) ce reprezintă identificatorul unic al unei cărți.
7. `Imprumut` - Entitatea de legătură care înregistrează tranzacția, data și statusul (activ/inactiv).
8. `Autor` - Modelează detalii despre scriitorul cărții (nume, naționalitate).

---
*Notă tehnică:* Proiectul utilizează colecții variate (`Map`, `Set` sortat, `List`), Singleton pattern pentru servicii (`CarteService`, `UtilizatorService`) și excepții personalizate (`CarteNedisponibilaException`, `UtilizatorNegasitException`).

## Etapa II — Persistență JDBC, Tranzacții și Audit

### Tehnologii folosite
- **SQLite** ca bază de date (fișier local `platform_bookster.db`)
- **JDBC** direct, fără ORM
- Driver: `sqlite-jdbc-3.45.3.0`

### Structură adăugată
- `util/DatabaseConnection` — Singleton, citește `db.properties`
- `repository/Repository<T,ID>` — interfață generică CRUD
- `repository/CarteRepository` — CRUD + 2 interogări JOIN
- `repository/CompanieRepository` — CRUD complet
- `repository/UtilizatorRepository` — CRUD + 1 interogare JOIN
- `repository/ImprumutRepository` — CRUD + 2 tranzacții JDBC
- `service/AuditService` — logging CSV thread-safe

### Tranzacții JDBC
- **Împrumutare**: inserează în `imprumuturi` + setează `disponibila=0` în `carti`
- **Returnare**: setează `activ=0` + `disponibila=1`, ambele cu rollback la eroare

### Interogări cu JOIN
1. Cărți împrumutate activ cu numele utilizatorului
2. Top cărți după numărul total de împrumuturi
3. Utilizatori cu numărul de împrumuturi, cu numele companiei

### Audit
Fiecare dintre cele 10 acțiuni loghează în `audit.csv` (append, thread-safe cu `ReentrantLock`):
```
nume_actiune,timestamp
adauga_companie,2026-06-05T03:00:00
...
```
DROP TABLE IF EXISTS imprumuturi;
DROP TABLE IF EXISTS utilizatori;
DROP TABLE IF EXISTS companii;
DROP TABLE IF EXISTS carti;
DROP TABLE IF EXISTS autori;

CREATE TABLE autori (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    nume        TEXT NOT NULL,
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
package com.pao.project.platform.repository;

import com.pao.project.platform.model.*;
import com.pao.project.platform.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ImprumutRepository implements Repository<Imprumut, String> {

    private Connection getConn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public void save(Imprumut imprumut) {
        Connection conn = getConn();
        try {
            conn.setAutoCommit(false);
            try {
                int carteId = findCarteIdByIsbn(conn, imprumut.getCarte().getIsbn().getValoare());

                String sqlInsert = "INSERT INTO imprumuturi (id, utilizator_id, carte_id, data_imprumut, activ) VALUES (?, ?, ?, ?, 1)";
                try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                    ps.setString(1, imprumut.getIdImprumut());
                    ps.setString(2, imprumut.getUtilizator().getId());
                    ps.setInt(3, carteId);
                    ps.setString(4, imprumut.getDataImprumut().toString());
                    ps.executeUpdate();
                }

                String sqlUpdate = "UPDATE carti SET disponibila = 0 WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {
                    ps.setInt(1, carteId);
                    ps.executeUpdate();
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw new RuntimeException("Tranzactie esuata la imprumut, rollback efectuat: " + e.getMessage(), e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la gestionarea tranzactiei: " + e.getMessage(), e);
        }
    }

    public void returneazaCarte(String imprumutId) {
        Connection conn = getConn();
        try {
            conn.setAutoCommit(false);
            try {
                int carteId;
                String sqlSelect = "SELECT carte_id FROM imprumuturi WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlSelect)) {
                    ps.setString(1, imprumutId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new RuntimeException("Imprumutul nu exista: " + imprumutId);
                        carteId = rs.getInt("carte_id");
                    }
                }

                String sqlUpdImp = "UPDATE imprumuturi SET activ = 0 WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlUpdImp)) {
                    ps.setString(1, imprumutId);
                    ps.executeUpdate();
                }

                String sqlUpdCarte = "UPDATE carti SET disponibila = 1 WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlUpdCarte)) {
                    ps.setInt(1, carteId);
                    ps.executeUpdate();
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw new RuntimeException("Tranzactie esuata la returnare, rollback efectuat: " + e.getMessage(), e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la gestionarea tranzactiei de returnare: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Imprumut> findById(String id) {
        String sql = """
                SELECT i.id, i.data_imprumut, i.activ,
                       u.id AS uid, u.nume AS unume, u.email AS uemail,
                       comp.nume AS cnume, comp.cui,
                       c.titlu, c.autor, c.isbn
                FROM imprumuturi i
                JOIN utilizatori u    ON u.id = i.utilizator_id
                JOIN companii comp    ON comp.id = u.companie_id
                JOIN carti c          ON c.id = i.carte_id
                WHERE i.id = ?
                """;
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la cautarea imprumutului: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Imprumut> findAll() {
        String sql = """
                SELECT i.id, i.data_imprumut, i.activ,
                       u.id AS uid, u.nume AS unume, u.email AS uemail,
                       comp.nume AS cnume, comp.cui,
                       c.titlu, c.autor, c.isbn
                FROM imprumuturi i
                JOIN utilizatori u    ON u.id = i.utilizator_id
                JOIN companii comp    ON comp.id = u.companie_id
                JOIN carti c          ON c.id = i.carte_id
                ORDER BY i.data_imprumut DESC
                """;
        List<Imprumut> list = new ArrayList<>();
        try (PreparedStatement ps = getConn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la listarea imprumuturilor: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Imprumut> findByUtilizatorId(String utilizatorId) {
        String sql = """
                SELECT i.id, i.data_imprumut, i.activ,
                       u.id AS uid, u.nume AS unume, u.email AS uemail,
                       comp.nume AS cnume, comp.cui,
                       c.titlu, c.autor, c.isbn
                FROM imprumuturi i
                JOIN utilizatori u    ON u.id = i.utilizator_id
                JOIN companii comp    ON comp.id = u.companie_id
                JOIN carti c          ON c.id = i.carte_id
                WHERE i.utilizator_id = ?
                ORDER BY i.data_imprumut DESC
                """;
        List<Imprumut> list = new ArrayList<>();
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, utilizatorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la cautarea imprumuturilor utilizatorului: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public void update(Imprumut imprumut) {
        String sql = "UPDATE imprumuturi SET activ = ? WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, imprumut.isActiv() ? 1 : 0);
            ps.setString(2, imprumut.getIdImprumut());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la actualizarea imprumutului: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(String id) {
        String sql = "DELETE FROM imprumuturi WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la stergerea imprumutului: " + e.getMessage(), e);
        }
    }


    private int findCarteIdByIsbn(Connection conn, String isbn) throws SQLException {
        String sql = "SELECT id FROM carti WHERE isbn = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, isbn);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("id");
                throw new RuntimeException("Cartea cu ISBN-ul " + isbn + " nu exista in BD.");
            }
        }
    }

    private Imprumut mapRow(ResultSet rs) throws SQLException {
        Companie comp = new Companie(rs.getString("cnume"), rs.getString("cui"));
        Utilizator utilizator = new Utilizator(
                rs.getString("uid"), rs.getString("unume"),
                rs.getString("uemail"), comp);
        Carte carte = new Carte(
                rs.getString("titlu"), rs.getString("autor"),
                new CodISBN(rs.getString("isbn")));

        Imprumut imp = new Imprumut(rs.getString("id"), utilizator, carte,
                LocalDate.parse(rs.getString("data_imprumut")));
        imp.setActiv(rs.getInt("activ") == 1);
        return imp;
    }
}
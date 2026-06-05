package com.pao.project.platform.repository;

import com.pao.project.platform.model.Companie;
import com.pao.project.platform.model.Utilizator;
import com.pao.project.platform.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UtilizatorRepository implements Repository<Utilizator, String> {

    private final CompanieRepository companieRepository = new CompanieRepository();

    private Connection getConn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public void save(Utilizator utilizator) {
        // Gaseste ID-ul companiei dupa CUI
        int companieId = companieRepository
                .findIdByCui(utilizator.getCompanie().getCui())
                .orElseThrow(() -> new RuntimeException(
                        "Compania nu exista in BD: " + utilizator.getCompanie().getCui()));

        String sql = "INSERT INTO utilizatori (id, nume, email, companie_id) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, utilizator.getId());
            ps.setString(2, utilizator.getNume());
            ps.setString(3, utilizator.getEmail());
            ps.setInt(4, companieId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la salvarea utilizatorului: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Utilizator> findById(String id) {
        String sql = """
                SELECT u.id, u.nume, u.email, c.nume AS comp_nume, c.cui
                FROM utilizatori u
                JOIN companii c ON c.id = u.companie_id
                WHERE u.id = ?
                """;
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la cautarea utilizatorului: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Utilizator> findAll() {
        String sql = """
                SELECT u.id, u.nume, u.email, c.nume AS comp_nume, c.cui
                FROM utilizatori u
                JOIN companii c ON c.id = u.companie_id
                ORDER BY u.nume
                """;
        List<Utilizator> list = new ArrayList<>();
        try (PreparedStatement ps = getConn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la listarea utilizatorilor: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public void update(Utilizator utilizator) {
        String sql = "UPDATE utilizatori SET nume = ?, email = ? WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, utilizator.getNume());
            ps.setString(2, utilizator.getEmail());
            ps.setString(3, utilizator.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la actualizarea utilizatorului: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(String id) {
        String sql = "DELETE FROM utilizatori WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la stergerea utilizatorului: " + e.getMessage(), e);
        }
    }

    public List<String> findUtilizatoriCuImprumuturi() {
        String sql = """
                SELECT u.nume, c.nume AS companie, COUNT(i.id) AS total_imprumuturi
                FROM utilizatori u
                JOIN companii c ON c.id = u.companie_id
                LEFT JOIN imprumuturi i ON i.utilizator_id = u.id
                GROUP BY u.id
                ORDER BY total_imprumuturi DESC
                """;
        List<String> result = new ArrayList<>();
        try (PreparedStatement ps = getConn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(String.format("%s (%s) — %d imprumuturi total",
                        rs.getString("nume"),
                        rs.getString("companie"),
                        rs.getInt("total_imprumuturi")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare JOIN utilizatori: " + e.getMessage(), e);
        }
        return result;
    }

    private Utilizator mapRow(ResultSet rs) throws SQLException {
        Companie comp = new Companie(rs.getString("comp_nume"), rs.getString("cui"));
        return new Utilizator(rs.getString("id"), rs.getString("nume"), rs.getString("email"), comp);
    }
}
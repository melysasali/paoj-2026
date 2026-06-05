package com.pao.project.platform.repository;

import com.pao.project.platform.model.Companie;
import com.pao.project.platform.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CompanieRepository implements Repository<Companie, Integer> {

    private Connection getConn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public void save(Companie companie) {
        String sql = "INSERT INTO companii (nume, cui) VALUES (?, ?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, companie.getNume());
            ps.setString(2, companie.getCui());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la salvarea companiei: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Companie> findById(Integer id) {
        String sql = "SELECT * FROM companii WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Companie(rs.getString("nume"), rs.getString("cui")));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la cautarea companiei: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public Optional<Integer> findIdByCui(String cui) {
        String sql = "SELECT id FROM companii WHERE cui = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, cui);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(rs.getInt("id"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la cautarea ID companiei: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Companie> findAll() {
        String sql = "SELECT * FROM companii ORDER BY nume";
        List<Companie> list = new ArrayList<>();
        try (PreparedStatement ps = getConn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Companie(rs.getString("nume"), rs.getString("cui")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la listarea companiilor: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public void update(Companie companie) {
        String sql = "UPDATE companii SET nume = ? WHERE cui = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, companie.getNume());
            ps.setString(2, companie.getCui());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la actualizarea companiei: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM companii WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la stergerea companiei: " + e.getMessage(), e);
        }
    }
}

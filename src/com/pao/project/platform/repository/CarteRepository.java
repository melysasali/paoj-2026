package com.pao.project.platform.repository;

import com.pao.project.platform.model.Carte;
import com.pao.project.platform.model.CodISBN;
import com.pao.project.platform.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CarteRepository implements Repository<Carte, Integer> {

    private Connection getConn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public void save(Carte carte) {
        String sql = "INSERT INTO carti (titlu, autor, isbn, disponibila) VALUES (?, ?, ?, 1)";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, carte.getTitlu());
            ps.setString(2, carte.getAutor());
            ps.setString(3, carte.getIsbn().getValoare());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la salvarea cartii: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Carte> findById(Integer id) {
        String sql = "SELECT * FROM carti WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la cautarea cartii: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public Optional<Carte> findByIsbn(String isbn) {
        String sql = "SELECT * FROM carti WHERE isbn = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, isbn);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la cautarea dupa ISBN: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Carte> findAll() {
        String sql = "SELECT * FROM carti ORDER BY titlu";
        List<Carte> carti = new ArrayList<>();
        try (PreparedStatement ps = getConn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                carti.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la listarea cartilor: " + e.getMessage(), e);
        }
        return carti;
    }

    @Override
    public void update(Carte carte) {
        String sql = "UPDATE carti SET titlu = ?, autor = ? WHERE isbn = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, carte.getTitlu());
            ps.setString(2, carte.getAutor());
            ps.setString(3, carte.getIsbn().getValoare());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la actualizarea cartii: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM carti WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la stergerea cartii: " + e.getMessage(), e);
        }
    }

    /** Seteaza disponibila = 0 sau 1 pentru o carte identificata prin ISBN */
    public void setDisponibila(String isbn, boolean disponibila) {
        String sql = "UPDATE carti SET disponibila = ? WHERE isbn = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, disponibila ? 1 : 0);
            ps.setString(2, isbn);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la actualizarea disponibilitatii: " + e.getMessage(), e);
        }
    }

    public List<String> findCartiImprumutateActiv() {
        String sql = """
                SELECT c.titlu, c.autor, u.nume AS utilizator, i.data_imprumut
                FROM carti c
                JOIN imprumuturi i ON i.carte_id = c.id
                JOIN utilizatori u ON u.id = i.utilizator_id
                WHERE i.activ = 1
                ORDER BY i.data_imprumut DESC
                """;
        List<String> result = new ArrayList<>();
        try (PreparedStatement ps = getConn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(String.format("'%s' de %s — imprumutat de %s la %s",
                        rs.getString("titlu"),
                        rs.getString("autor"),
                        rs.getString("utilizator"),
                        rs.getString("data_imprumut")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare JOIN imprumuturi active: " + e.getMessage(), e);
        }
        return result;
    }

    public List<String> findTopCartiDupaImprumuturi() {
        String sql = """
                SELECT c.titlu, c.autor, COUNT(i.id) AS nr_imprumuturi
                FROM carti c
                LEFT JOIN imprumuturi i ON i.carte_id = c.id
                GROUP BY c.id
                ORDER BY nr_imprumuturi DESC
                LIMIT 5
                """;
        List<String> result = new ArrayList<>();
        try (PreparedStatement ps = getConn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(String.format("'%s' de %s — %d imprumuturi",
                        rs.getString("titlu"),
                        rs.getString("autor"),
                        rs.getInt("nr_imprumuturi")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare JOIN top carti: " + e.getMessage(), e);
        }
        return result;
    }

    private Carte mapRow(ResultSet rs) throws SQLException {
        return new Carte(
                rs.getString("titlu"),
                rs.getString("autor"),
                new CodISBN(rs.getString("isbn"))
        );
    }
}
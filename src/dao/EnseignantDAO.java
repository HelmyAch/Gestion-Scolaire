package dao;

import model.Enseignant;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class EnseignantDAO implements DAO<Enseignant> {

    @Override
    public void create(Enseignant e) throws Exception {
        final String sql = "INSERT INTO enseignants (nom, prenom, specialite, email, telephone) VALUES (?, ?, ?, ?, ?)";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, e.getNom());
            ps.setString(2, e.getPrenom());
            ps.setString(3, e.getSpecialite());
            ps.setString(4, e.getEmail());
            ps.setString(5, e.getTelephone());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) e.setId(rs.getInt(1));
            }
        }
    }

    @Override
    public Enseignant read(int id) throws Exception {
        final String sql = "SELECT * FROM enseignants WHERE id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    @Override
    public void update(Enseignant e) throws Exception {
        final String sql = "UPDATE enseignants SET nom=?, prenom=?, specialite=?, email=?, telephone=? WHERE id=?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getNom());
            ps.setString(2, e.getPrenom());
            ps.setString(3, e.getSpecialite());
            ps.setString(4, e.getEmail());
            ps.setString(5, e.getTelephone());
            ps.setInt(6, e.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws Exception {
        final String sql = "DELETE FROM enseignants WHERE id=?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Enseignant> findAll() throws Exception {
        final String sql = "SELECT * FROM enseignants";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        List<Enseignant> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    private Enseignant map(ResultSet rs) throws SQLException {
        Enseignant e = new Enseignant();
        e.setId(rs.getInt("id"));
        e.setNom(rs.getString("nom"));
        e.setPrenom(rs.getString("prenom"));
        e.setSpecialite(rs.getString("specialite"));
        e.setEmail(rs.getString("email"));
        e.setTelephone(rs.getString("telephone"));
        return e;
    }
}
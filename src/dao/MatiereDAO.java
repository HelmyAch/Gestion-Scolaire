package dao;

import model.Matiere;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MatiereDAO implements DAO<Matiere> {

    @Override
    public void create(Matiere m) throws Exception {
        final String sql = "INSERT INTO matieres (nom, coefficient, volume_horaire) VALUES (?, ?, ?)";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getNom());
            ps.setInt(2, m.getCoefficient());
            if (m.getVolumeHoraire() != null) {
                ps.setInt(3, m.getVolumeHoraire());
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) m.setId(rs.getInt(1));
            }
        }
    }

    @Override
    public Matiere read(int id) throws Exception {
        final String sql = "SELECT * FROM matieres WHERE id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    @Override
    public void update(Matiere m) throws Exception {
        final String sql = "UPDATE matieres SET nom=?, coefficient=?, volume_horaire=? WHERE id=?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNom());
            ps.setInt(2, m.getCoefficient());
            if (m.getVolumeHoraire() != null) {
                ps.setInt(3, m.getVolumeHoraire());
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.setInt(4, m.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws Exception {
        final String sql = "DELETE FROM matieres WHERE id=?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Matiere> findAll() throws Exception {
        final String sql = "SELECT * FROM matieres";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        List<Matiere> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    private Matiere map(ResultSet rs) throws SQLException {
        Matiere m = new Matiere();
        m.setId(rs.getInt("id"));
        m.setNom(rs.getString("nom"));
        m.setCoefficient(rs.getInt("coefficient"));
        Object vh = rs.getObject("volume_horaire");
        m.setVolumeHoraire(vh != null ? rs.getInt("volume_horaire") : null);
        return m;
    }
}
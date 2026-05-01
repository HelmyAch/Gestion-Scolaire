package dao;

import model.Groupe;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class GroupeDAO implements DAO<Groupe> {

    @Override
    public void create(Groupe g) throws Exception {
        final String sql = "INSERT INTO groupes (nom, effectif_max, niveau) VALUES (?, ?, ?)";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, g.getNom());
            if (g.getEffectifMax() != null) {
                ps.setInt(2, g.getEffectifMax());
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setString(3, g.getNiveau());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) g.setId(rs.getInt(1));
            }
        }
    }

    @Override
    public Groupe read(int id) throws Exception {
        final String sql = "SELECT * FROM groupes WHERE id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    @Override
    public void update(Groupe g) throws Exception {
        final String sql = "UPDATE groupes SET nom=?, effectif_max=?, niveau=? WHERE id=?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, g.getNom());
            if (g.getEffectifMax() != null) {
                ps.setInt(2, g.getEffectifMax());
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setString(3, g.getNiveau());
            ps.setInt(4, g.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws Exception {
        final String sql = "DELETE FROM groupes WHERE id=?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Groupe> findAll() throws Exception {
        final String sql = "SELECT * FROM groupes";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        List<Groupe> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    private Groupe map(ResultSet rs) throws SQLException {
        Groupe g = new Groupe();
        g.setId(rs.getInt("id"));
        g.setNom(rs.getString("nom"));
        Object eff = rs.getObject("effectif_max");
        g.setEffectifMax(eff != null ? rs.getInt("effectif_max") : null);
        g.setNiveau(rs.getString("niveau"));
        return g;
    }
}

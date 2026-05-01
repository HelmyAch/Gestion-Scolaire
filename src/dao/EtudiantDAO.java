package dao;

import model.Etudiant;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


public class EtudiantDAO implements DAO<Etudiant> {

    @Override
    public void create(Etudiant e) throws Exception {
        final String sql = "INSERT INTO etudiants (nom, prenom, date_naissance, email, telephone, groupe_id) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, e.getNom());
            ps.setString(2, e.getPrenom());
            if (e.getDateNaissance() != null) {
                ps.setDate(3, Date.valueOf(e.getDateNaissance()));
            } else {
                ps.setNull(3, Types.DATE);
            }
            ps.setString(4, e.getEmail());
            ps.setString(5, e.getTelephone());
            if (e.getGroupeId() > 0) {
                ps.setInt(6, e.getGroupeId());
            } else {
                ps.setNull(6, Types.INTEGER);
            }
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) e.setId(rs.getInt(1));
            }
        }
    }

    @Override
    public Etudiant read(int id) throws Exception {
        final String sql = "SELECT * FROM etudiants WHERE id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    @Override
    public void update(Etudiant e) throws Exception {
        final String sql = "UPDATE etudiants SET nom=?, prenom=?, date_naissance=?, email=?, telephone=?, groupe_id=? WHERE id=?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getNom());
            ps.setString(2, e.getPrenom());
            if (e.getDateNaissance() != null) {
                ps.setDate(3, Date.valueOf(e.getDateNaissance()));
            } else {
                ps.setNull(3, Types.DATE);
            }
            ps.setString(4, e.getEmail());
            ps.setString(5, e.getTelephone());
            if (e.getGroupeId() > 0) {
                ps.setInt(6, e.getGroupeId());
            } else {
                ps.setNull(6, Types.INTEGER);
            }
            ps.setInt(7, e.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws Exception {
        final String sql = "DELETE FROM etudiants WHERE id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Etudiant> findAll() throws Exception {
        final String sql = "SELECT * FROM etudiants";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        List<Etudiant> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    private Etudiant map(ResultSet rs) throws SQLException {
        Etudiant e = new Etudiant();
        e.setId(rs.getInt("id"));
        e.setNom(rs.getString("nom"));
        e.setPrenom(rs.getString("prenom"));
        Date d = rs.getDate("date_naissance");
        e.setDateNaissance(d != null ? d.toLocalDate() : null);
        e.setEmail(rs.getString("email"));
        e.setTelephone(rs.getString("telephone"));
        Object gid = rs.getObject("groupe_id");
        e.setGroupeId(gid != null ? rs.getInt("groupe_id") : 0);
        return e;
    }
}
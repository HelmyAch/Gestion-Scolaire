package dao;

import model.EmploiTemps;
import model.Groupe;
import model.Matiere;
import model.Enseignant;

import java.sql.*;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;


public class EmploiTempsDAO implements DAO<EmploiTemps> {

    @Override
    public void create(EmploiTemps et) throws Exception {
        final String sql = "INSERT INTO emploi_du_temps " +
                "(groupe_id, matiere_id, enseignant_id, jour, heure_debut, heure_fin, salle) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (et.getGroupe() == null || et.getMatiere() == null || et.getEnseignant() == null) {
                throw new IllegalArgumentException("Groupe/Matiere/Enseignant requis");
            }
            ps.setInt(1, et.getGroupe().getId());
            ps.setInt(2, et.getMatiere().getId());
            ps.setInt(3, et.getEnseignant().getId());
            ps.setString(4, et.getJour());
            if (et.getHeureDebut() != null) {
                ps.setTime(5, Time.valueOf(et.getHeureDebut()));
            } else {
                ps.setNull(5, Types.TIME);
            }
            if (et.getHeureFin() != null) {
                ps.setTime(6, Time.valueOf(et.getHeureFin()));
            } else {
                ps.setNull(6, Types.TIME);
            }
            ps.setString(7, et.getSalle());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) et.setId(rs.getInt(1));
            }
        }
    }

    @Override
    public EmploiTemps read(int id) throws Exception {
        final String sql =
                "SELECT ed.id, ed.jour, ed.heure_debut, ed.heure_fin, ed.salle, " +
                        " g.id AS g_id, g.nom AS g_nom, g.effectif_max, g.niveau, " +
                        " m.id AS m_id, m.nom AS m_nom, m.coefficient, m.volume_horaire, " +
                        " e.id AS ens_id, e.nom AS ens_nom, e.prenom AS ens_prenom, e.specialite, e.email, e.telephone " +
                        "FROM emploi_du_temps ed " +
                        "JOIN groupes g ON ed.groupe_id = g.id " +
                        "JOIN matieres m ON ed.matiere_id = m.id " +
                        "JOIN enseignants e ON ed.enseignant_id = e.id " +
                        "WHERE ed.id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapJoined(rs) : null;
            }
        }
    }

    @Override
    public void update(EmploiTemps et) throws Exception {
        final String sql = "UPDATE emploi_du_temps SET groupe_id=?, matiere_id=?, enseignant_id=?, " +
                "jour=?, heure_debut=?, heure_fin=?, salle=? WHERE id=?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (et.getGroupe() == null || et.getMatiere() == null || et.getEnseignant() == null) {
                throw new IllegalArgumentException("Groupe/Matiere/Enseignant requis");
            }
            ps.setInt(1, et.getGroupe().getId());
            ps.setInt(2, et.getMatiere().getId());
            ps.setInt(3, et.getEnseignant().getId());
            ps.setString(4, et.getJour());
            if (et.getHeureDebut() != null) {
                ps.setTime(5, Time.valueOf(et.getHeureDebut()));
            } else {
                ps.setNull(5, Types.TIME);
            }
            if (et.getHeureFin() != null) {
                ps.setTime(6, Time.valueOf(et.getHeureFin()));
            } else {
                ps.setNull(6, Types.TIME);
            }
            ps.setString(7, et.getSalle());
            ps.setInt(8, et.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws Exception {
        final String sql = "DELETE FROM emploi_du_temps WHERE id=?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public List<EmploiTemps> findAll() throws Exception {
        final String sql =
                "SELECT ed.id, ed.jour, ed.heure_debut, ed.heure_fin, ed.salle, " +
                        " g.id AS g_id, g.nom AS g_nom, g.effectif_max, g.niveau, " +
                        " m.id AS m_id, m.nom AS m_nom, m.coefficient, m.volume_horaire, " +
                        " e.id AS ens_id, e.nom AS ens_nom, e.prenom AS ens_prenom, e.specialite, e.email, e.telephone " +
                        "FROM emploi_du_temps ed " +
                        "JOIN groupes g ON ed.groupe_id = g.id " +
                        "JOIN matieres m ON ed.matiere_id = m.id " +
                        "JOIN enseignants e ON ed.enseignant_id = e.id " +
                        "ORDER BY FIELD(ed.jour,'LUNDI','MARDI','MERCREDI','JEUDI','VENDREDI','SAMEDI'), ed.heure_debut";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        List<EmploiTemps> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapJoined(rs));
        }
        return list;
    }

    private EmploiTemps mapJoined(ResultSet rs) throws SQLException {
        EmploiTemps et = new EmploiTemps();
        et.setId(rs.getInt("id"));
        et.setJour(rs.getString("jour"));

        Time hd = rs.getTime("heure_debut");
        Time hf = rs.getTime("heure_fin");
        et.setHeureDebut(hd != null ? hd.toLocalTime() : null);
        et.setHeureFin(hf != null ? hf.toLocalTime() : null);
        et.setSalle(rs.getString("salle"));

        Groupe g = new Groupe();
        g.setId(rs.getInt("g_id"));
        g.setNom(rs.getString("g_nom"));
        Object eff = rs.getObject("effectif_max");
        g.setEffectifMax(eff != null ? rs.getInt("effectif_max") : null);
        g.setNiveau(rs.getString("niveau"));
        et.setGroupe(g);

        Matiere m = new Matiere();
        m.setId(rs.getInt("m_id"));
        m.setNom(rs.getString("m_nom"));
        m.setCoefficient(rs.getInt("coefficient"));
        Object vh = rs.getObject("volume_horaire");
        m.setVolumeHoraire(vh != null ? rs.getInt("volume_horaire") : null);
        et.setMatiere(m);

        Enseignant ens = new Enseignant();
        ens.setId(rs.getInt("ens_id"));
        ens.setNom(rs.getString("ens_nom"));
        ens.setPrenom(rs.getString("ens_prenom"));
        ens.setSpecialite(rs.getString("specialite"));
        ens.setEmail(rs.getString("email"));
        ens.setTelephone(rs.getString("telephone"));
        et.setEnseignant(ens);

        return et;
    }
}
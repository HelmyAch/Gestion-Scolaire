package model;

/**
 * Modèle Enseignant
 * Correspond à la table 'enseignants'.
 */
public class Enseignant {
    private int id;
    private String nom;
    private String prenom;
    private String specialite;
    private String email;
    private String telephone;

    public Enseignant() {}

    public Enseignant(String nom, String prenom, String specialite, String email, String telephone) {
        this.nom = nom;
        this.prenom = prenom;
        this.specialite = specialite;
        this.email = email;
        this.telephone = telephone;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getSpecialite() { return specialite; }
    public void setSpecialite(String specialite) { this.specialite = specialite; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    @Override
    public String toString() {
        String full = (nom != null ? nom : "") + " " + (prenom != null ? prenom : "");
        return specialite != null && !specialite.isEmpty() ? full + " (" + specialite + ")" : full;
    }
}
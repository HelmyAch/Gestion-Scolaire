package model;

import java.time.LocalTime;


public class EmploiTemps {
    private int id;
    private Groupe groupe;
    private Matiere matiere;
    private Enseignant enseignant;
    private String jour;
    private LocalTime heureDebut;
    private LocalTime heureFin;
    private String salle;

    public EmploiTemps() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Groupe getGroupe() { return groupe; }
    public void setGroupe(Groupe groupe) { this.groupe = groupe; }

    public Matiere getMatiere() { return matiere; }
    public void setMatiere(Matiere matiere) { this.matiere = matiere; }

    public Enseignant getEnseignant() { return enseignant; }
    public void setEnseignant(Enseignant enseignant) { this.enseignant = enseignant; }

    public String getJour() { return jour; }
    public void setJour(String jour) { this.jour = jour; }

    public LocalTime getHeureDebut() { return heureDebut; }
    public void setHeureDebut(LocalTime heureDebut) { this.heureDebut = heureDebut; }

    public LocalTime getHeureFin() { return heureFin; }
    public void setHeureFin(LocalTime heureFin) { this.heureFin = heureFin; }

    public String getSalle() { return salle; }
    public void setSalle(String salle) { this.salle = salle; }

    @Override
    public String toString() {
        String g = (groupe != null ? groupe.getNom() : "");
        String m = (matiere != null ? matiere.getNom() : "");
        String e = (enseignant != null ? (enseignant.getNom() + " " + enseignant.getPrenom()) : "");
        String plage = (heureDebut != null ? heureDebut.toString() : "") +
                (heureFin != null ? "-" + heureFin.toString() : "");
        return String.format("%s %s [%s] %s %s",
                jour != null ? jour : "", plage, g, m, e).trim();
    }
}
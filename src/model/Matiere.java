package model;


public class Matiere {
    private int id;
    private String nom;
    private int coefficient;
    private Integer volumeHoraire;
    public Matiere() {}

    public Matiere(String nom, int coefficient, Integer volumeHoraire) {
        this.nom = nom;
        this.coefficient = coefficient;
        this.volumeHoraire = volumeHoraire;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public int getCoefficient() { return coefficient; }
    public void setCoefficient(int coefficient) { this.coefficient = coefficient; }

    public Integer getVolumeHoraire() { return volumeHoraire; }
    public void setVolumeHoraire(Integer volumeHoraire) { this.volumeHoraire = volumeHoraire; }

    @Override
    public String toString() {
        return nom != null ? nom : ("Matiere#" + id);
    }
}
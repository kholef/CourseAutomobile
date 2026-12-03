public class Voiture {
    private final String id;
    private String nom;
    private String marque;
    private double vitesse;

    public Voiture(String id, String nom, String marque, double vitesse) {
        this.id = id;
        modifier(nom, marque, vitesse);
    }

    public String getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getMarque() {
        return marque;
    }

    public double getVitesse() {
        return vitesse;
    }

    public final void modifier(String nom, String marque, double vitesse) {
        if (!Double.isFinite(vitesse) || vitesse <= 0) {
            throw new IllegalArgumentException("La vitesse doit être positive et finie.");
        }

        this.nom = nom;
        this.marque = marque;
        this.vitesse = vitesse;
    }
}
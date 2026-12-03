public class ParticipationCourse {
    private final Voiture voiture;
    private double distanceParcourue;
    private int toursEffectues;
    private boolean arrivee;

    public ParticipationCourse(Voiture voiture) {
        this.voiture = voiture;
    }

    public void avancer(double distanceTotale) {
        if (arrivee) {
            return;
        }

        distanceParcourue = Math.min(
            distanceTotale, distanceParcourue + voiture.getVitesse()
        );
        toursEffectues++;
        arrivee = distanceParcourue >= distanceTotale;
    }

    public Voiture getVoiture() {
        return voiture;
    }

    public double getDistanceParcourue() {
        return distanceParcourue;
    }

    public int getToursEffectues() {
        return toursEffectues;
    }

    public boolean estArrivee() {
        return arrivee;
    }
}
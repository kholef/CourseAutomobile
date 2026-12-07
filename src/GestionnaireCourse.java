import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class GestionnaireCourse {
    private final Map<String, Voiture> voitures = new LinkedHashMap<>();
    private Course courseCourante;

    public void ajouterVoiture(String id, String nom, String marque, double vitesse) {
        if (voitures.containsKey(id)) {
            throw new IllegalArgumentException("Cet identifiant existe déjà : " + id);
        }

        Voiture voiture = new Voiture(id, nom, marque, vitesse);
        voitures.put(id, voiture);
    }

    public List<Voiture> listerVoitures() {
        return List.copyOf(voitures.values());
    }

    public Voiture rechercherVoiture(String id) {
        Voiture voiture = voitures.get(id);
        if (voiture == null) {
            throw new IllegalArgumentException("Voiture introuvable : " + id);
        }
        return voiture;
    }

    public void modifierVoiture(String id, String nom, String marque, double vitesse) {
        Voiture voiture = rechercherVoiture(id);
        verifierVoitureDisponible(id);
        voiture.modifier(nom, marque, vitesse);
    }

    public void supprimerVoiture(String id) {
        rechercherVoiture(id);
        verifierVoitureDisponible(id);
        voitures.remove(id);
    }

    private void verifierVoitureDisponible(String id) {
        if (courseCourante != null
                && courseCourante.getStatut() != StatutCourse.TERMINEE
                && courseCourante.contientVoiture(id)) {
            throw new IllegalStateException(
                "Cette voiture est inscrite à une course non terminée."
            );
        }
    }

    public void creerCourse(String id, String nom, double distanceTotale) {
        courseCourante = new Course(id, nom, distanceTotale);
    }

    public void inscrireVoitureCourse(String idVoiture) {
        getCourseCourante().ajouterParticipant(rechercherVoiture(idVoiture));
    }

    public Course getCourseCourante() {
        if (courseCourante == null) {
            throw new IllegalStateException("Aucune course n'a été créée.");
        }
        return courseCourante;
    }

    public void demarrerCourse(Runnable afficher) {
        getCourseCourante().simuler(afficher);
    }

    /** Partie 2 : simulation concurrente (un thread par voiture ou pool fixe de 3 threads). */
    public List<ResultatVoiture> demarrerCourseConcurrente(SimulationConcurrente.Strategie strategie,
                                                           long delaiMs, boolean verbeux) {
        return SimulationConcurrente.executer(getCourseCourante(), strategie, delaiMs, verbeux);
    }

    public List<ResultatVoiture> consulterClassement() {
        Course course = getCourseCourante();
        if (course.getStatut() != StatutCourse.TERMINEE) {
            throw new IllegalStateException("Le classement sera disponible après la course.");
        }
        return course.getClassement();
    }
}
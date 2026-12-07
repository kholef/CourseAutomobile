import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lanceur.
 *   java -cp out Main                      menu interactif (options 1 à 10)
 *   java -cp out Main --demo               course prédéfinie, séquentielle (partie 1)
 *   java -cp out Main --demo-threads       course prédéfinie, un thread par voiture (partie 2)
 *   java -cp out Main --demo-pool          course prédéfinie, pool de 3 threads (partie 2)
 *   java -cp out Main --pool10             10 voitures avec un pool de 3 threads (exercice 4, Q2.2)
 *   java -cp out Main --essai-egalite [n]  n courses avec 2 voitures de même vitesse (exercice 2, Q2.5)
 *   java -cp out Main --essai-interruption interruption pendant join() / get() (exercice 3)
 */
public class Main {
    public static void main(String[] args) {
        if (args.length == 0) {
            new ConsoleCourse().lancer();
            return;
        }
        try {
            switch (args[0]) {
                case "--demo" -> demoSequentielle();
                case "--demo-threads" -> demoConcurrente(SimulationConcurrente.Strategie.THREAD_PAR_VOITURE);
                case "--demo-pool" -> demoConcurrente(SimulationConcurrente.Strategie.POOL_FIXE);
                case "--pool10" -> poolDixVoitures();
                case "--essai-egalite" -> essaiEgalite(args.length > 1 ? Integer.parseInt(args[1]) : 10);
                case "--essai-interruption" -> essaiInterruption();
                default -> {
                    System.err.println("Option inconnue : " + args[0]);
                    System.exit(2);
                }
            }
        } catch (RuntimeException erreur) {
            System.err.println("Erreur : " + erreur.getMessage());
            System.exit(1);
        }
    }

    /** Jeu prédéfini : 100 km, V1 à 20, V2 à 22, V3 à 16. */
    private static GestionnaireCourse jeuPredefini() {
        GestionnaireCourse gestionnaire = new GestionnaireCourse();

        gestionnaire.ajouterVoiture("V1", "Alpine", "Renault", 20);
        gestionnaire.ajouterVoiture("V2", "Ferrari", "Ferrari", 22);
        gestionnaire.ajouterVoiture("V3", "Mustang", "Ford", 16);

        gestionnaire.creerCourse("C1", "Grand Prix", 100);
        gestionnaire.inscrireVoitureCourse("V1");
        gestionnaire.inscrireVoitureCourse("V2");
        gestionnaire.inscrireVoitureCourse("V3");
        return gestionnaire;
    }

    private static void demoSequentielle() {
        GestionnaireCourse gestionnaire = jeuPredefini();
        Course course = gestionnaire.getCourseCourante();
        System.out.println("Départ du " + course.getNom());

        gestionnaire.demarrerCourse(() -> {
            System.out.println("\nTour " + course.getNombreToursSimulation());
            for (ParticipationCourse participation : course.getParticipants()) {
                System.out.printf("%s : %.1f / %.1f km%n",
                    participation.getVoiture().getNom(),
                    participation.getDistanceParcourue(),
                    course.getDistanceTotale());
            }
        });

        afficherClassement(gestionnaire);
    }

    private static void demoConcurrente(SimulationConcurrente.Strategie strategie) {
        GestionnaireCourse gestionnaire = jeuPredefini();
        gestionnaire.demarrerCourseConcurrente(strategie, SimulationConcurrente.DELAI_PAR_DEFAUT_MS, true);
        afficherClassement(gestionnaire);
    }

    private static void afficherClassement(GestionnaireCourse gestionnaire) {
        System.out.println("\nClassement final");
        int rang = 1;
        for (ResultatVoiture resultat : gestionnaire.consulterClassement()) {
            System.out.printf("%d. %s - arrivée au tour %d%n",
                rang++, resultat.nomVoiture(), resultat.tourArrivee());
        }
        System.out.println("Nombre total de tours : "
            + gestionnaire.getCourseCourante().getNombreToursSimulation());
    }

    /** Exercice 4 - Q2.2 : la voiture la plus rapide est soumise en dernier et attend un worker libre. */
    private static void poolDixVoitures() {
        GestionnaireCourse gestionnaire = new GestionnaireCourse();
        List<String> ids = new ArrayList<>();
        for (int i = 1; i <= 9; i++) {
            gestionnaire.ajouterVoiture("V" + i, "Voiture" + i, "Generique", 20);
            ids.add("V" + i);
        }
        gestionnaire.ajouterVoiture("V10", "Fusee", "Rapide", 100);
        ids.add("V10");
        gestionnaire.creerCourse("C10", "Pool 10 voitures", 100);
        ids.forEach(gestionnaire::inscrireVoitureCourse);
        gestionnaire.demarrerCourseConcurrente(SimulationConcurrente.Strategie.POOL_FIXE, 200, true);
        afficherClassement(gestionnaire);
    }

    /** Exercice 2 - Q2.5 : deux voitures de même vitesse, n exécutions concurrentes. */
    private static void essaiEgalite(int n) {
        Map<String, Integer> premiers = new LinkedHashMap<>();
        for (int i = 1; i <= n; i++) {
            GestionnaireCourse gestionnaire = deuxVoituresEgales();
            List<ResultatVoiture> classement = gestionnaire.demarrerCourseConcurrente(
                SimulationConcurrente.Strategie.THREAD_PAR_VOITURE, 20, false);
            System.out.println("Essai " + i + " : "
                + classement.get(0).idVoiture() + ", " + classement.get(1).idVoiture());
            premiers.merge(classement.get(0).idVoiture(), 1, Integer::sum);
        }
        System.out.println("Premier au classement : " + premiers);

        GestionnaireCourse gestionnaire = deuxVoituresEgales();
        gestionnaire.demarrerCourse(() -> { });
        List<ResultatVoiture> sequentiel = gestionnaire.consulterClassement();
        System.out.println("Séquentiel (règle de départage) : "
            + sequentiel.get(0).idVoiture() + ", " + sequentiel.get(1).idVoiture());
    }

    private static GestionnaireCourse deuxVoituresEgales() {
        GestionnaireCourse gestionnaire = new GestionnaireCourse();
        gestionnaire.ajouterVoiture("V2", "Bleue", "Alpine", 20); // inscrite en premier volontairement
        gestionnaire.ajouterVoiture("V1", "Rouge", "Ferrari", 20);
        gestionnaire.creerCourse("EG", "Egalite", 100);
        gestionnaire.inscrireVoitureCourse("V2");
        gestionnaire.inscrireVoitureCourse("V1");
        return gestionnaire;
    }

    /** Exercice 3 : le thread qui attend la course est interrompu pendant join() / get(). */
    private static void essaiInterruption() {
        for (SimulationConcurrente.Strategie strategie : SimulationConcurrente.Strategie.values()) {
            GestionnaireCourse gestionnaire = jeuPredefini();
            Thread organisateur = new Thread(() -> {
                try {
                    gestionnaire.demarrerCourseConcurrente(strategie, SimulationConcurrente.DELAI_PAR_DEFAUT_MS, true);
                    System.out.println("Course terminée sans interruption.");
                } catch (IllegalStateException erreur) {
                    System.out.println(">> " + erreur.getMessage() + " (statut d'interruption rétabli : "
                        + Thread.currentThread().isInterrupted() + ")");
                }
            }, "Organisateur");
            organisateur.start();
            try {
                Thread.sleep(1200);
                System.out.println(">> Interruption du thread Organisateur (" + strategie.getLibelle() + ")");
                organisateur.interrupt();
                organisateur.join();
            } catch (InterruptedException erreur) {
                Thread.currentThread().interrupt();
                return;
            }
            System.out.println(">> Statut de la course : " + gestionnaire.getCourseCourante().getStatut());
            System.out.println();
        }
    }
}

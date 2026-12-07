import java.util.List;

/**
 * Tests automatisés de la version séquentielle (partie 1), lancés par Jenkins.
 * Programme de vérification sans dépendance externe : il renvoie un code de sortie
 * non nul si au moins un test échoue, ce qui fait échouer le pipeline.
 *
 * Compilation et exécution :
 *   javac -d out src/*.java test/*.java
 *   java -cp out TestsCourse
 */
public class TestsCourse {
    private static int reussis;
    private static int echoues;

    public static void main(String[] args) {
        executer("Création d'une voiture", TestsCourse::testCreationVoiture);
        executer("Progression d'une voiture", TestsCourse::testProgression);
        executer("Détection de l'arrivée", TestsCourse::testArrivee);
        executer("Validation des données", TestsCourse::testValidation);
        executer("Cohérence du classement", TestsCourse::testClassement);

        System.out.println();
        System.out.println("Résultat : " + reussis + " test(s) réussi(s), " + echoues + " échoué(s).");
        if (echoues > 0) {
            System.exit(1);
        }
    }

    // ---------------------------------------------------------------- tests

    /** Les attributs de la voiture correspondent à la saisie. */
    private static void testCreationVoiture() {
        GestionnaireCourse gestionnaire = new GestionnaireCourse();
        gestionnaire.ajouterVoiture("V1", "Alpine", "Renault", 20);
        Voiture voiture = gestionnaire.rechercherVoiture("V1");

        verifierEgal("identifiant", "V1", voiture.getId());
        verifierEgal("nom", "Alpine", voiture.getNom());
        verifierEgal("marque", "Renault", voiture.getMarque());
        verifierEgal("vitesse", 20.0, voiture.getVitesse());
        verifierEgal("taille du parc", 1, gestionnaire.listerVoitures().size());
    }

    /** Vitesse de 20 km/tour : 20 km après un tour. */
    private static void testProgression() {
        ParticipationCourse participation = new ParticipationCourse(new Voiture("V1", "Alpine", "Renault", 20));
        participation.avancer(100);

        verifierEgal("distance après un tour", 20.0, participation.getDistanceParcourue());
        verifierEgal("tours effectués", 1, participation.getToursEffectues());
        verifierVrai("pas encore arrivée", !participation.estArrivee());
    }

    /** Distance de 25 km à 20 km/tour : arrivée au tour 2, distance plafonnée à 25 km. */
    private static void testArrivee() {
        ParticipationCourse participation = new ParticipationCourse(new Voiture("V1", "Alpine", "Renault", 20));
        participation.avancer(25);
        verifierVrai("non arrivée après le tour 1", !participation.estArrivee());

        participation.avancer(25);
        verifierVrai("arrivée après le tour 2", participation.estArrivee());
        verifierEgal("tour d'arrivée", 2, participation.getToursEffectues());
        verifierEgal("distance plafonnée", 25.0, participation.getDistanceParcourue());

        participation.avancer(25);
        verifierEgal("une voiture arrivée ne progresse plus", 2, participation.getToursEffectues());
    }

    /** Vitesse et distance nulles refusées, identifiant en double refusé, moins de deux voitures refusé. */
    private static void testValidation() {
        verifierRefus("vitesse égale à zéro",
            () -> new Voiture("V1", "Alpine", "Renault", 0));
        verifierRefus("vitesse négative",
            () -> new Voiture("V1", "Alpine", "Renault", -5));
        verifierRefus("distance égale à zéro",
            () -> new Course("C1", "Grand Prix", 0));

        GestionnaireCourse gestionnaire = new GestionnaireCourse();
        gestionnaire.ajouterVoiture("V1", "Alpine", "Renault", 20);
        verifierRefus("identifiant en double",
            () -> gestionnaire.ajouterVoiture("V1", "Autre", "Autre", 30));

        gestionnaire.creerCourse("C1", "Grand Prix", 100);
        gestionnaire.inscrireVoitureCourse("V1");
        verifierRefus("inscription en double",
            () -> gestionnaire.inscrireVoitureCourse("V1"));
        verifierRefus("départ avec une seule voiture",
            () -> gestionnaire.demarrerCourse(() -> { }));
    }

    /** Sur 100 km, 22 km/tour précède 20 km/tour au même tour ; à vitesse égale, l'identifiant départage. */
    private static void testClassement() {
        List<ResultatVoiture> classement = courir(100,
            new Voiture("V1", "Alpine", "Renault", 20),
            new Voiture("V2", "Ferrari", "Ferrari", 22),
            new Voiture("V3", "Mustang", "Ford", 16));
        verifierEgal("1er (22 km/tour)", "V2", classement.get(0).idVoiture());
        verifierEgal("2e (20 km/tour)", "V1", classement.get(1).idVoiture());
        verifierEgal("3e (16 km/tour)", "V3", classement.get(2).idVoiture());
        verifierEgal("tour d'arrivée du 1er", 5, classement.get(0).tourArrivee());
        verifierEgal("tour d'arrivée du 3e", 7, classement.get(2).tourArrivee());

        List<ResultatVoiture> egalite = courir(100,
            new Voiture("V2", "Bleue", "Alpine", 20),
            new Voiture("V1", "Rouge", "Ferrari", 20));
        verifierEgal("égalité : identifiant le plus petit d'abord", "V1", egalite.get(0).idVoiture());
    }

    // ---------------------------------------------------------------- outils

    private static List<ResultatVoiture> courir(double distance, Voiture... voitures) {
        GestionnaireCourse gestionnaire = new GestionnaireCourse();
        for (Voiture voiture : voitures) {
            gestionnaire.ajouterVoiture(voiture.getId(), voiture.getNom(), voiture.getMarque(), voiture.getVitesse());
        }
        gestionnaire.creerCourse("T", "Test", distance);
        for (Voiture voiture : voitures) {
            gestionnaire.inscrireVoitureCourse(voiture.getId());
        }
        gestionnaire.demarrerCourse(() -> { });
        return gestionnaire.consulterClassement();
    }

    private static void executer(String nom, Runnable test) {
        try {
            test.run();
            reussis++;
            System.out.println("[OK]     " + nom);
        } catch (AssertionError | RuntimeException erreur) {
            echoues++;
            System.out.println("[ECHEC]  " + nom + " : " + erreur.getMessage());
        }
    }

    private static void verifierEgal(String libelle, Object attendu, Object obtenu) {
        if (!attendu.equals(obtenu)) {
            throw new AssertionError(libelle + " - attendu <" + attendu + "> mais obtenu <" + obtenu + ">");
        }
    }

    private static void verifierVrai(String libelle, boolean condition) {
        if (!condition) {
            throw new AssertionError(libelle + " - condition fausse");
        }
    }

    private static void verifierRefus(String libelle, Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException | IllegalStateException attendue) {
            return;
        }
        throw new AssertionError(libelle + " - aucune erreur levée");
    }
}

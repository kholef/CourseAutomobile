import java.util.Scanner;

public class ConsoleCourse {
    private final Scanner clavier = new Scanner(System.in);
    private final GestionnaireCourse gestionnaire = new GestionnaireCourse();

    public void lancer() {
        while (true) {
            System.out.print("""
                
                =========================================
                 GESTION DE COURSES AUTOMOBILES
                =========================================
                1. Ajouter une voiture
                2. Afficher les voitures
                3. Rechercher une voiture
                4. Modifier une voiture
                5. Supprimer une voiture
                6. Créer et configurer une course
                7. Démarrer une course
                8. Consulter les résultats
                9. Démarrer une course en mode concurrent (un thread par voiture)
                10. Démarrer une course en mode concurrent (pool de 3 threads)
                0. Quitter
                =========================================
                Votre choix : """);

            if (!clavier.hasNextLine()) {
                return;
            }

            try {
                switch (clavier.nextLine().trim()) {
                    case "1" -> gestionnaire.ajouterVoiture(
                        lire("Identifiant"), lire("Nom"), lire("Marque"),
                        lireNombre("Vitesse en km/tour"));
                    case "2" -> {
                        var voitures = gestionnaire.listerVoitures();
                        if (voitures.isEmpty()) {
                            System.out.println("Le parc est vide.");
                        }
                        voitures.forEach(this::afficherVoiture);
                    }
                    case "3" -> afficherVoiture(
                        gestionnaire.rechercherVoiture(lire("Identifiant")));
                    case "4" -> gestionnaire.modifierVoiture(
                        lire("Identifiant"), lire("Nouveau nom"), lire("Nouvelle marque"),
                        lireNombre("Nouvelle vitesse en km/tour"));
                    case "5" -> gestionnaire.supprimerVoiture(lire("Identifiant"));
                    case "6" -> configurerCourse();
                    case "7" -> demarrerCourse();
                    case "8" -> afficherClassement();
                    case "9" -> demarrerConcurrent(SimulationConcurrente.Strategie.THREAD_PAR_VOITURE);
                    case "10" -> demarrerConcurrent(SimulationConcurrente.Strategie.POOL_FIXE);
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Choisis un numéro de 0 à 10.");
                }
            } catch (IllegalArgumentException | IllegalStateException erreur) {
                System.out.println("Erreur : " + erreur.getMessage());
            }
        }
    }

    private String lire(String libelle) {
        System.out.print(libelle + " : ");
        if (!clavier.hasNextLine()) {
            throw new IllegalStateException("Saisie interrompue.");
        }
        return clavier.nextLine().trim();
    }

    private double lireNombre(String libelle) {
        String saisie = lire(libelle);
        try {
            return Double.parseDouble(saisie.replace(',', '.'));
        } catch (NumberFormatException erreur) {
            throw new IllegalArgumentException("Saisis un nombre pour « " + libelle + " ».");
        }
    }

    private void afficherVoiture(Voiture voiture) {
        System.out.printf("%s - %s (%s), %.1f km/tour%n",
            voiture.getId(), voiture.getNom(), voiture.getMarque(), voiture.getVitesse());
    }

    private void configurerCourse() {
        var voitures = gestionnaire.listerVoitures();
        if (voitures.size() < 2) {
            throw new IllegalStateException("Ajoute au moins deux voitures au parc.");
        }

        String id = lire("Identifiant de la course");
        String nom = lire("Nom de la course");
        double distance = lireNombre("Distance totale en km");
        if (!Double.isFinite(distance) || distance <= 0) {
            throw new IllegalArgumentException("La distance doit être positive et finie.");
        }

        voitures.forEach(this::afficherVoiture);
        var ids = new java.util.LinkedHashSet<String>();

        while (true) {
            String idVoiture = lire("Voiture à inscrire (Entrée pour terminer)");
            if (idVoiture.isEmpty()) {
                if (ids.size() >= 2) {
                    break;
                }
                System.out.println("Inscris au moins deux voitures.");
                continue;
            }

            try {
                gestionnaire.rechercherVoiture(idVoiture);
                if (!ids.add(idVoiture)) {
                    System.out.println("Cette voiture est déjà dans la sélection.");
                }
            } catch (IllegalArgumentException erreur) {
                System.out.println("Erreur : " + erreur.getMessage());
            }
        }

        gestionnaire.creerCourse(id, nom, distance);
        ids.forEach(gestionnaire::inscrireVoitureCourse);
        System.out.printf("Course %s - %.1f km - Participants : %s%n",
            nom, distance, String.join(", ", ids));
    }

    private void demarrerCourse() {
        Course course = gestionnaire.getCourseCourante();
        gestionnaire.demarrerCourse(() -> {
            System.out.println("\nTour " + course.getNombreToursSimulation());
            for (ParticipationCourse participation : course.getParticipants()) {
                System.out.printf("%s : %.1f / %.1f km%n",
                    participation.getVoiture().getNom(),
                    participation.getDistanceParcourue(),
                    course.getDistanceTotale());
            }
        });
        afficherClassement();
    }

    private void demarrerConcurrent(SimulationConcurrente.Strategie strategie) {
        gestionnaire.demarrerCourseConcurrente(strategie, SimulationConcurrente.DELAI_PAR_DEFAUT_MS, true);
        afficherClassement();
    }

    private void afficherClassement() {
        var classement = gestionnaire.consulterClassement();
        System.out.println("\nClassement final");
        int rang = 1;

        for (ResultatVoiture resultat : classement) {
            System.out.printf("%d. %s - %.1f km - arrivée au tour %d%n",
                rang++, resultat.nomVoiture(), resultat.distanceFinale(),
                resultat.tourArrivee());
        }

        System.out.println("Nombre total de tours : "
            + gestionnaire.getCourseCourante().getNombreToursSimulation());
    }
}
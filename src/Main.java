public class Main {
    public static void main(String[] args) {
    if (args.length == 0 || !args[0].equals("--demo")) {
    new ConsoleCourse().lancer();
    return;
    }
        GestionnaireCourse gestionnaire = new GestionnaireCourse();

        gestionnaire.ajouterVoiture("V1", "Alpine", "Renault", 20);
        gestionnaire.ajouterVoiture("V2", "Ferrari", "Ferrari", 22);
        gestionnaire.ajouterVoiture("V3", "Mustang", "Ford", 16);

        gestionnaire.creerCourse("C1", "Grand Prix", 100);
        gestionnaire.inscrireVoitureCourse("V1");
        gestionnaire.inscrireVoitureCourse("V2");
        gestionnaire.inscrireVoitureCourse("V3");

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

        System.out.println("\nClassement final");
        int rang = 1;
        for (ResultatVoiture resultat : gestionnaire.consulterClassement()) {
            System.out.printf("%d. %s - arrivée au tour %d%n",
                rang++, resultat.nomVoiture(), resultat.tourArrivee());
        }
    }
}
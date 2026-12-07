import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Partie 2 - contrôleur de la simulation concurrente.
 *  - Exercices 1 à 3 : un thread par voiture, start() puis join() ;
 *  - Exercice 4      : pool fixe de 3 threads (ExecutorService).
 * Le classement final n'est publié qu'une fois toutes les tâches terminées.
 */
public final class SimulationConcurrente {
    public static final long DELAI_PAR_DEFAUT_MS = 500;
    public static final int TAILLE_POOL = 3;

    public enum Strategie {
        THREAD_PAR_VOITURE("un thread par voiture"),
        POOL_FIXE("pool fixe de " + TAILLE_POOL + " threads");

        private final String libelle;

        Strategie(String libelle) {
            this.libelle = libelle;
        }

        public String getLibelle() {
            return libelle;
        }
    }

    private SimulationConcurrente() {
    }

    /**
     * Lance la course et attend la fin de toutes les voitures.
     * @return le classement final (ordre réel d'arrivée)
     * @throws IllegalStateException si la course est invalide ou a été interrompue
     */
    public static List<ResultatVoiture> executer(Course course, Strategie strategie,
                                                 long delaiMs, boolean verbeux) {
        course.demarrerConcurrent(); // vérifie >= 2 voitures, passe EN_COURS
        ClassementPartage classement = new ClassementPartage();
        List<VoitureRunnable> taches = new ArrayList<>();
        for (ParticipationCourse participation : course.getParticipants()) {
            taches.add(new VoitureRunnable(participation, course.getDistanceTotale(),
                classement, delaiMs, verbeux));
        }

        if (verbeux) {
            afficherEntete(course, strategie);
        }

        try {
            if (strategie == Strategie.THREAD_PAR_VOITURE) {
                executerAvecThreads(taches);
            } else {
                executerAvecPool(taches);
            }
        } catch (InterruptedException erreur) {
            Thread.currentThread().interrupt(); // on rétablit le statut pour l'appelant
            course.annulerConcurrent();
            throw new IllegalStateException("Course annulée : l'attente des voitures a été interrompue.");
        } catch (ExecutionException erreur) {
            course.annulerConcurrent();
            throw new IllegalStateException("Course annulée : une tâche a échoué (" + erreur.getCause() + ").");
        }

        // Une tâche terminée peut avoir été interrompue : on vérifie que tout le monde est classé.
        List<ResultatVoiture> resultat = classement.getClassement();
        if (resultat.size() != course.getParticipants().size()) {
            course.annulerConcurrent();
            throw new IllegalStateException("Course annulée : " + resultat.size()
                + " arrivée(s) sur " + course.getParticipants().size() + " participant(s).");
        }
        course.terminerConcurrent(resultat);
        return resultat;
    }

    // ---------------------------------------------------------------- Exercices 1 à 3

    private static void executerAvecThreads(List<VoitureRunnable> taches) throws InterruptedException {
        List<Thread> threads = new ArrayList<>();
        for (VoitureRunnable tache : taches) {
            threads.add(new Thread(tache, "Voiture-" + (threads.size() + 1)));
        }
        for (Thread thread : threads) {
            thread.start(); // start() crée un nouveau thread qui exécutera run()
        }
        try {
            for (Thread thread : threads) {
                thread.join(); // le thread principal attend (état WAITING) la fin de chaque voiture
            }
        } catch (InterruptedException erreur) {
            // On arrête proprement les voitures encore en course avant de propager.
            for (Thread thread : threads) {
                thread.interrupt();
            }
            for (Thread thread : threads) {
                joinSansInterruption(thread);
            }
            throw erreur;
        }
    }

    private static void joinSansInterruption(Thread thread) {
        boolean interrompu = false;
        while (thread.isAlive()) {
            try {
                thread.join();
            } catch (InterruptedException ignoree) {
                interrompu = true;
            }
        }
        if (interrompu) {
            Thread.currentThread().interrupt();
        }
    }

    // ---------------------------------------------------------------- Exercice 4

    private static void executerAvecPool(List<VoitureRunnable> taches)
            throws InterruptedException, ExecutionException {
        ExecutorService pool = Executors.newFixedThreadPool(TAILLE_POOL);
        try {
            List<Future<?>> futures = new ArrayList<>();
            for (VoitureRunnable tache : taches) {
                futures.add(pool.submit(tache)); // au plus 3 tâches actives, les autres attendent en file
            }
            pool.shutdown(); // plus de nouvelles soumissions ; les tâches déjà soumises continuent
            for (Future<?> future : futures) {
                future.get(); // attend la fin de la tâche (et relance son éventuelle exception)
            }
            if (!pool.awaitTermination(1, TimeUnit.MINUTES)) {
                throw new IllegalStateException("Le pool ne s'est pas arrêté dans le délai imparti.");
            }
        } catch (InterruptedException | ExecutionException erreur) {
            pool.shutdownNow(); // retire les tâches en attente et interrompt celles en cours
            pool.awaitTermination(5, TimeUnit.SECONDS);
            throw erreur;
        }
    }

    // ---------------------------------------------------------------- affichage

    private static void afficherEntete(Course course, Strategie strategie) {
        StringJoiner noms = new StringJoiner(", ");
        for (ParticipationCourse participation : course.getParticipants()) {
            noms.add(participation.getVoiture().getNom());
        }
        System.out.println("========== COURSE CONCURRENTE ==========");
        System.out.println("Stratégie : " + strategie.getLibelle());
        System.out.printf("Distance : %.1f km%n", course.getDistanceTotale());
        System.out.println("Participants : " + noms);
    }
}

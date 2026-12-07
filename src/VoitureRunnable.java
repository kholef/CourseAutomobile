/**
 * Partie 2 - Exercice 1 : tâche représentant une voiture.
 *
 * À chaque étape, la voiture avance d'une distance égale à sa vitesse, affiche sa progression,
 * puis attend un délai fixe (Thread.sleep) identique pour toutes les voitures.
 * À l'arrivée, elle s'enregistre dans le ClassementPartage.
 * La même classe sert aux deux stratégies : new Thread(tache) ou pool.submit(tache).
 */
public class VoitureRunnable implements Runnable {
    private final ParticipationCourse participation; // propre à ce thread : non partagée
    private final double distanceTotale;
    private final ClassementPartage classement;      // partagé entre tous les threads
    private final long delaiMs;
    private final boolean verbeux;

    public VoitureRunnable(ParticipationCourse participation, double distanceTotale,
                           ClassementPartage classement, long delaiMs, boolean verbeux) {
        if (participation == null || classement == null) {
            throw new IllegalArgumentException("Participation et classement obligatoires.");
        }
        if (delaiMs < 0) {
            throw new IllegalArgumentException("Le délai ne peut pas être négatif.");
        }
        this.participation = participation;
        this.distanceTotale = distanceTotale;
        this.classement = classement;
        this.delaiMs = delaiMs;
        this.verbeux = verbeux;
    }

    @Override
    public void run() {
        String nom = participation.getVoiture().getNom();
        afficher("[" + nom + "] départ (thread " + Thread.currentThread().getName() + ")");
        try {
            while (!participation.estArrivee()) {
                participation.avancer(distanceTotale);
                afficher(String.format("[%s] %.1f / %.1f km",
                    nom, participation.getDistanceParcourue(), distanceTotale));
                if (!participation.estArrivee()) {
                    Thread.sleep(delaiMs); // TIMED_WAITING : libère le processeur, pas les verrous
                }
            }
            Voiture voiture = participation.getVoiture();
            int rang = classement.enregistrer(new ResultatVoiture(
                voiture.getId(), voiture.getNom(), voiture.getVitesse(),
                participation.getDistanceParcourue(), participation.getToursEffectues()));
            if (rang > 0) {
                // Affichage hors verrou : deux lignes « franchit » peuvent apparaître dans un ordre
                // différent du classement ; le rang indiqué est celui réellement enregistré.
                afficher(nom + " franchit la ligne d'arrivée ! (rang " + rang + ")");
            }
        } catch (InterruptedException erreur) {
            // On rétablit le statut d'interruption pour que l'appelant (ou le pool) le constate.
            Thread.currentThread().interrupt();
            afficher(String.format("[%s] interrompue à %.1f km : abandon.",
                nom, participation.getDistanceParcourue()));
        }
    }

    private void afficher(String message) {
        if (verbeux) {
            System.out.println(message); // println est synchronisé : une ligne n'est jamais coupée
        }
    }
}

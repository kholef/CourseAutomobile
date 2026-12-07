import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class Course {
    private final String id;
    private final String nom;
    private final double distanceTotale;
    private final List<ParticipationCourse> participants = new ArrayList<>();

    private StatutCourse statut = StatutCourse.CONFIGURABLE;
    private int nombreToursSimulation;
    private List<ResultatVoiture> classement = List.of();

    public Course(String id, String nom, double distanceTotale) {
        if (!Double.isFinite(distanceTotale) || distanceTotale <= 0) {
            throw new IllegalArgumentException("La distance doit être positive et finie.");
        }

        this.id = id;
        this.nom = nom;
        this.distanceTotale = distanceTotale;
    }

    public void ajouterParticipant(Voiture voiture) {
        if (statut != StatutCourse.CONFIGURABLE) {
            throw new IllegalStateException("Les inscriptions sont fermées.");
        }
        if (contientVoiture(voiture.getId())) {
            throw new IllegalArgumentException("Cette voiture est déjà inscrite.");
        }

        participants.add(new ParticipationCourse(voiture));
    }

    public boolean contientVoiture(String idVoiture) {
        for (ParticipationCourse participation : participants) {
            if (participation.getVoiture().getId().equals(idVoiture)) {
                return true;
            }
        }
        return false;
    }

    public boolean estValide() {
        return participants.size() >= 2;
    }

    public void simuler(Runnable afficher) {
        Objects.requireNonNull(afficher);
        if (statut != StatutCourse.CONFIGURABLE) {
            throw new IllegalStateException("Cette course a déjà été lancée.");
        }
        if (!estValide()) {
            throw new IllegalStateException("Il faut au moins deux voitures.");
        }

        statut = StatutCourse.EN_COURS;
        int voituresRestantes = participants.size();

        while (voituresRestantes > 0) {
            nombreToursSimulation++;

            for (ParticipationCourse participation : participants) {
                if (!participation.estArrivee()) {
                    participation.avancer(distanceTotale);
                    if (participation.estArrivee()) {
                        voituresRestantes--;
                    }
                }
            }

            afficher.run();
        }

        calculerClassement();
        statut = StatutCourse.TERMINEE;
    }

    private void calculerClassement() {
        List<ResultatVoiture> resultats = new ArrayList<>();
        for (ParticipationCourse participation : participants) {
            Voiture voiture = participation.getVoiture();
            resultats.add(new ResultatVoiture(
                voiture.getId(),
                voiture.getNom(),
                voiture.getVitesse(),
                participation.getDistanceParcourue(),
                participation.getToursEffectues()
            ));
        }

        resultats.sort(Comparator
            .comparingInt(ResultatVoiture::tourArrivee)
            .thenComparingDouble(resultat -> distanceTotale / resultat.vitesse())
            .thenComparing(ResultatVoiture::idVoiture));

        classement = List.copyOf(resultats);
    }

    // ---------------------------------------------------------------- Partie 2 : mode concurrent

    /** Vérifie la configuration et passe la course EN_COURS (les threads font ensuite avancer les voitures). */
    void demarrerConcurrent() {
        if (statut != StatutCourse.CONFIGURABLE) {
            throw new IllegalStateException("Cette course a déjà été lancée.");
        }
        if (!estValide()) {
            throw new IllegalStateException("Il faut au moins deux voitures.");
        }
        statut = StatutCourse.EN_COURS;
    }

    /** Fin du mode concurrent : le classement est l'ordre réel d'arrivée enregistré par les threads. */
    void terminerConcurrent(List<ResultatVoiture> ordreArrivee) {
        classement = List.copyOf(ordreArrivee);
        nombreToursSimulation = 0;
        for (ParticipationCourse participation : participants) {
            nombreToursSimulation = Math.max(nombreToursSimulation, participation.getToursEffectues());
        }
        statut = StatutCourse.TERMINEE;
    }

    /** Course concurrente interrompue : retour à l'état configurable avec des participations à zéro. */
    void annulerConcurrent() {
        List<ParticipationCourse> neuves = new ArrayList<>();
        for (ParticipationCourse participation : participants) {
            neuves.add(new ParticipationCourse(participation.getVoiture()));
        }
        participants.clear();
        participants.addAll(neuves);
        nombreToursSimulation = 0;
        classement = List.of();
        statut = StatutCourse.CONFIGURABLE;
    }

    public String getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public double getDistanceTotale() {
        return distanceTotale;
    }

    public StatutCourse getStatut() {
        return statut;
    }

    public List<ParticipationCourse> getParticipants() {
        return List.copyOf(participants);
    }

    public List<ResultatVoiture> getClassement() {
        return classement;
    }

    public int getNombreToursSimulation() {
        return nombreToursSimulation;
    }
}
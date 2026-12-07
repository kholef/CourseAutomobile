import java.util.ArrayList;
import java.util.List;

/**
 * Partie 2 - Exercice 2 : classement commun à tous les threads (ressource partagée).
 *
 * - enregistrer() est une MÉTHODE synchronisée : la recherche du doublon et l'ajout
 *   forment une seule section critique, ce qui évite une race condition « vérifier puis agir ».
 * - getClassement() utilise un BLOC synchronisé : seule la copie de la liste est protégée.
 */
public class ClassementPartage {
    private final List<ResultatVoiture> arrivees = new ArrayList<>();

    /**
     * Enregistre l'arrivée d'une voiture si elle n'est pas déjà classée.
     * @return le rang obtenu (1, 2, ...) ou 0 si la voiture était déjà enregistrée
     */
    public synchronized int enregistrer(ResultatVoiture resultat) {
        for (ResultatVoiture arrivee : arrivees) {
            if (arrivee.idVoiture().equals(resultat.idVoiture())) {
                return 0;
            }
        }
        arrivees.add(resultat);
        return arrivees.size();
    }

    public synchronized int taille() {
        return arrivees.size();
    }

    /** Copie en lecture seule : l'appelant ne peut pas modifier la liste partagée. */
    public List<ResultatVoiture> getClassement() {
        synchronized (this) {
            return List.copyOf(arrivees);
        }
    }
}

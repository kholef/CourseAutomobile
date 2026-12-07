# CourseAutomobile
Mini-projet transversal L3 MIAGE — Course automobile en Java

## Compiler et lancer

```bash
javac --release 17 -d out src/*.java
java -cp out Main                       # menu interactif (options 1 à 10)
java -cp out Main --demo                # course prédéfinie, séquentielle (partie 1)
java -cp out Main --demo-threads        # course prédéfinie, un thread par voiture (partie 2)
java -cp out Main --demo-pool           # course prédéfinie, pool de 3 threads (partie 2)
java -cp out Main --pool10              # 10 voitures, pool de 3 threads (Ex. 4, Q2.2)
java -cp out Main --essai-egalite 10    # 2 voitures de même vitesse, 10 essais (Ex. 2, Q2.5)
java -cp out Main --essai-interruption  # interruption pendant join()/get() (Ex. 3)
```

## Tests automatisés

```bash
javac -d out src/*.java test/*.java
java -cp out TestsCourse        # code de sortie 0 si les 5 tests réussissent, 1 sinon
```

## Docker

```bash
docker build -t course-automobile .
docker run --name course-automobile-app course-automobile          # mode --demo par défaut
docker run --rm course-automobile --demo-threads                    # autre mode
docker ps -a
docker logs course-automobile-app
docker inspect -f '{{.State.ExitCode}}' course-automobile-app
```

## Pipeline Jenkins

Le `Jenkinsfile` enchaîne Checkout → Build (javac) → Test → Release → Docker Build → Deploy → Operate → Monitor.
Il interroge le dépôt toutes les 5 minutes (Poll SCM) ; un test en échec arrête le pipeline avant Docker.

## Partie 2 – programmation concurrente

| Classe | Rôle |
|---|---|
| `VoitureRunnable` | Tâche d'une voiture : avance, affiche, `Thread.sleep(500)`, s'inscrit à l'arrivée |
| `ClassementPartage` | Classement commun protégé par `synchronized` (pas de doublon) |
| `SimulationConcurrente` | Un thread par voiture (`start()` + `join()`) ou pool `newFixedThreadPool(3)` |

`Course` gagne `demarrerConcurrent()`, `terminerConcurrent()` et `annulerConcurrent()` ;
`GestionnaireCourse` gagne `demarrerCourseConcurrente()` ; le menu gagne les options 9 et 10.

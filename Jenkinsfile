pipeline {
    agent any

    // Jenkins local non joignable depuis Internet : interrogation du dépôt toutes les 5 minutes
    triggers {
        pollSCM('H/5 * * * *')
    }

    options {
        disableConcurrentBuilds()
    }

    environment {
        IMAGE     = 'course-automobile'
        CONTAINER = 'course-automobile-app'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
                sh 'git log -1 --format="Commit %h - %an - %s"'
            }
        }

        stage('Build') {
            steps {
                sh 'rm -rf out && mkdir -p out'
                sh 'javac -version'
                sh 'javac -encoding UTF-8 -d out src/*.java'
            }
        }

        stage('Test') {
            steps {
                // Un test en échec renvoie un code non nul : le pipeline s'arrête ici
                sh 'javac -encoding UTF-8 -cp out -d out test/*.java'
                sh 'java -Dfile.encoding=UTF-8 -cp out TestsCourse'
            }
        }

        stage('Release') {
            steps {
                sh 'git fetch --tags --quiet || true'
                sh 'echo "Version : $(git describe --tags --always)"'
            }
        }

        stage('Docker Build') {
            steps {
                sh 'docker build -t $IMAGE:latest -t $IMAGE:$BUILD_NUMBER .'
            }
        }

        stage('Deploy') {
            steps {
                sh 'docker rm -f $CONTAINER || true'
                // Mode --demo : la course se déroule sans saisie puis le conteneur s'arrête
                sh 'docker run --name $CONTAINER $IMAGE:latest'
            }
        }

        stage('Operate') {
            steps {
                sh 'docker ps -a --filter name=$CONTAINER'
                sh '''
                    CODE=$(docker inspect -f '{{.State.ExitCode}}' $CONTAINER)
                    echo "Code de sortie du conteneur : $CODE"
                    test "$CODE" = "0"
                '''
            }
        }

        stage('Monitor') {
            steps {
                sh 'docker logs $CONTAINER 2>&1 | tail -n 8'
            }
        }
    }

    post {
        success {
            echo 'Pipeline réussi : compilation, tests, image et conteneur OK.'
        }
        failure {
            echo 'Pipeline en échec : consulter la première étape rouge et ses logs.'
        }
    }
}

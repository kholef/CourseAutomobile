# Étape 1 : compilation avec le JDK 17
FROM eclipse-temurin:17-jdk AS build
WORKDIR /build
COPY src/ src/
RUN javac -encoding UTF-8 -d out src/*.java

# Étape 2 : image d'exécution légère (JRE 17) contenant uniquement les classes compilées
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /build/out/ .
ENV LANG=C.UTF-8

# Mode automatique sans saisie : la course prédéfinie se termine puis le conteneur s'arrête (code 0).
# Un autre mode peut être passé en argument : docker run course-automobile --demo-threads
ENTRYPOINT ["java", "-Dfile.encoding=UTF-8", "-Dsun.stdout.encoding=UTF-8", "-cp", "/app", "Main"]
CMD ["--demo"]

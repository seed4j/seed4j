FROM eclipse-temurin:25 AS build
COPY . /code/app/
WORKDIR /code/app/
RUN chmod +x mvnw \
    && ./mvnw install -B \
    -DskipTests \
    -DskipITs \
    -Dmaven.javadoc.skip=true \
    -Dmaven.source.skip \
    -Ddevelocity.cache.remote.enabled=false \
    && mv /code/app/seed4j-server/target/*-exec.jar /code/seed4j.jar
# resolve the default module sources (seed4j-core-modules) into the local repository of the image, from the repository of
# the build: the image starts without network
RUN java -jar /code/seed4j.jar \
    --spring.main.web-application-type=none \
    --seed4j.sources-resolution.settings=/code/app/seed4j-server/src/main/docker/sources-settings.xml \
    --seed4j.sources-resolution.local-repository=/code/repository \
    && find /code/repository -name _remote.repositories -delete

FROM eclipse-temurin:25.0.5.1_2-jre
RUN \
    # configure the "seed4j" user
    groupadd seed4j && \
    useradd seed4j -s /bin/bash -m -g seed4j -G sudo && \
    echo 'seed4j:seed4j'|chpasswd && \
    # owned by seed4j, also when mounted as a volume: the resolution cache of the module sources
    mkdir -p /home/seed4j/.cache/seed4j && \
    chown -R seed4j:seed4j /home/seed4j/.cache
COPY --from=build /code/*.jar /code/
COPY --from=build --chown=seed4j:seed4j /code/repository /code/repository
ENV SPRING_OUTPUT_ANSI_ENABLED=ALWAYS \
    JAVA_OPTS="" \
    SEED4J_FORCED_PROJECT_FOLDER=/tmp/seed4j \
    SEED4J_SOURCESRESOLUTION_LOCALREPOSITORY=/code/repository
USER seed4j
ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "/code/seed4j.jar"]
EXPOSE 1339

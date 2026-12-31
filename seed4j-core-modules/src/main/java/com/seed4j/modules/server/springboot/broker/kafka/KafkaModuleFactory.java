package com.seed4j.modules.server.springboot.broker.kafka;

import static com.seed4j.api.Seed4JModule.artifactId;
import static com.seed4j.api.Seed4JModule.dockerComposeFile;
import static com.seed4j.api.Seed4JModule.from;
import static com.seed4j.api.Seed4JModule.groupId;
import static com.seed4j.api.Seed4JModule.moduleBuilder;
import static com.seed4j.api.Seed4JModule.propertyKey;
import static com.seed4j.api.Seed4JModule.propertyValue;
import static com.seed4j.api.Seed4JModule.toSrcMainDocker;
import static com.seed4j.api.Seed4JModule.toSrcMainJava;
import static com.seed4j.api.Seed4JModule.toSrcTestJava;
import static com.seed4j.api.Seed4JModule.versionSlug;
import static com.seed4j.modules.server.springboot.common.SpringBootProperties.SPRING_MAIN;
import static com.seed4j.modules.server.springboot.common.SpringBootProperties.SPRING_TEST;
import static com.seed4j.modules.server.springboot.common.SpringBootTestExtensions.integrationTestExtension;
import static com.seed4j.modules.shared.readme.ReadmeShortcuts.documentation;
import static com.seed4j.modules.shared.readme.ReadmeShortcuts.documentationTitle;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.docker.DockerImages;
import com.seed4j.api.file.Seed4JSource;
import com.seed4j.api.properties.Seed4JModuleProperties;
import com.seed4j.api.resource.Seed4JModuleServices;
import java.util.UUID;

class KafkaModuleFactory {

  private static final Seed4JSource SOURCE = from("server/springboot/broker/kafka");
  private static final String TECHNICAL_INFRASTRUCTURE_CONFIG_KAFKA = "/wire/kafka/infrastructure/config";
  private static final String SAMPLE_INFRASTRUCTURE_SECONDARY_KAFKA_PRODUCER = "sample/infrastructure/secondary/kafka/producer";
  private static final String SAMPLE_INFRASTRUCTURE_PRIMARY_KAFKA_CONSUMER = "sample/infrastructure/primary/kafka/consumer";
  private static final String STRING_DESERIALIZER = "org.apache.kafka.common.serialization.StringDeserializer";
  private static final String STRING_SERIALIZER = "org.apache.kafka.common.serialization.StringSerializer";

  private final DockerImages dockerImages;

  KafkaModuleFactory(Seed4JModuleServices services) {
    this.dockerImages = services.dockerImages();
  }

  Seed4JModule buildModuleInit(Seed4JModuleProperties properties) {
    String packagePath = properties.packagePath();
    String kafkaClusterId = properties.getOrDefaultString("kafkaClusterId", UUID.randomUUID().toString());

    // @formatter:off
    return moduleBuilder(properties)
      .context()
        .put("kafkaDockerImage", dockerImages.get("apache/kafka-native").fullName())
        .put("kafkaClusterId", kafkaClusterId)
        .and()
      .with(documentation(documentationTitle("Apache Kafka"), SOURCE.template("apache-kafka.md")))
      .startupCommands()
        .dockerCompose("src/main/docker/kafka.yml")
        .and()
      .javaDependencies()
        .addDependency(groupId("org.apache.kafka"), artifactId("kafka-clients"), versionSlug("kafka-clients.version"))
        .addDependency(groupId("org.testcontainers"), artifactId("testcontainers-kafka"), versionSlug("testcontainers.version"))
        .and()
      .files()
        .add(SOURCE.template("kafka.yml"), toSrcMainDocker().append("kafka.yml"))
        .add(SOURCE.template("KafkaTestContainerExtension.java"), toSrcTestJava().append(packagePath + "/KafkaTestContainerExtension.java"))
        .add(SOURCE.template("KafkaPropertiesTest.java"), toSrcTestJava().append(packagePath + "/" + TECHNICAL_INFRASTRUCTURE_CONFIG_KAFKA + "/KafkaPropertiesTest.java"))
        .add(SOURCE.template("KafkaProperties.java"), toSrcMainJava().append(packagePath + "/" + TECHNICAL_INFRASTRUCTURE_CONFIG_KAFKA + "/KafkaProperties.java"))
        .add(SOURCE.template("KafkaConfiguration.java"), toSrcMainJava().append(packagePath + "/" + TECHNICAL_INFRASTRUCTURE_CONFIG_KAFKA + "/KafkaConfiguration.java"))
        .nullMarkedJavaPackage(toSrcMainJava().append(packagePath + TECHNICAL_INFRASTRUCTURE_CONFIG_KAFKA))
        .and()
      .with(integrationTestExtension(properties, "KafkaTestContainerExtension"))
      .applicationProperties(SPRING_MAIN)
        .set(propertyKey("kafka.bootstrap-servers"), propertyValue("localhost:9092"))
        .set(propertyKey("kafka.consumer.'[key.deserializer]'"), propertyValue(STRING_DESERIALIZER))
        .set(propertyKey("kafka.consumer.'[value.deserializer]'"), propertyValue(STRING_DESERIALIZER))
        .set(propertyKey("kafka.consumer.'[group.id]'"), propertyValue("myapp"))
        .set(propertyKey("kafka.consumer.'[auto.offset.reset]'"), propertyValue("earliest"))
        .set(propertyKey("kafka.producer.'[key.serializer]'"), propertyValue(STRING_SERIALIZER))
        .set(propertyKey("kafka.producer.'[value.serializer]'"), propertyValue(STRING_SERIALIZER))
        .set(propertyKey("kafka.polling.timeout"), propertyValue(10000))
        .and()
      .dockerComposeFile()
        .append(dockerComposeFile("src/main/docker/kafka.yml"))
        .and()
      .applicationProperties(SPRING_TEST)
        .set(propertyKey("kafka.bootstrap-servers"), propertyValue("localhost:9092"))
        .and()
      .build();
    // @formatter:on
  }

  Seed4JModule buildModuleSampleProducerConsumer(Seed4JModuleProperties properties) {
    String packagePath = properties.packagePath();

    // @formatter:off
    return moduleBuilder(properties)
      .applicationProperties(SPRING_MAIN)
        .set(propertyKey("kafka.topic.sample"), propertyValue("queue." + properties.projectBaseName().name() + ".sample"))
        .and()
      .files()
        .add(SOURCE.template("SampleProducer.java"), toSrcMainJava().append(packagePath).append(SAMPLE_INFRASTRUCTURE_SECONDARY_KAFKA_PRODUCER).append("SampleProducer.java"))
        .add(SOURCE.template("SampleProducerTest.java"), toSrcTestJava().append(packagePath).append(SAMPLE_INFRASTRUCTURE_SECONDARY_KAFKA_PRODUCER).append("/SampleProducerTest.java"))
        .add(SOURCE.template("SampleProducerIT.java"), toSrcTestJava().append(packagePath).append(SAMPLE_INFRASTRUCTURE_SECONDARY_KAFKA_PRODUCER).append("/SampleProducerIT.java"))
        .add(SOURCE.template("AbstractConsumer.java"), toSrcMainJava().append(packagePath).append(SAMPLE_INFRASTRUCTURE_PRIMARY_KAFKA_CONSUMER).append("/AbstractConsumer.java"))
        .add(SOURCE.template("SampleConsumer.java"), toSrcMainJava().append(packagePath).append(SAMPLE_INFRASTRUCTURE_PRIMARY_KAFKA_CONSUMER).append("/SampleConsumer.java"))
        .add(SOURCE.template("SampleConsumerTest.java"), toSrcTestJava().append(packagePath).append(SAMPLE_INFRASTRUCTURE_PRIMARY_KAFKA_CONSUMER).append("/SampleConsumerTest.java"))
        .add(SOURCE.template("SampleConsumerIT.java"), toSrcTestJava().append(packagePath).append(SAMPLE_INFRASTRUCTURE_PRIMARY_KAFKA_CONSUMER).append("/SampleConsumerIT.java"))
        .nullMarkedJavaPackage(toSrcMainJava().append(packagePath).append(SAMPLE_INFRASTRUCTURE_SECONDARY_KAFKA_PRODUCER))
        .nullMarkedJavaPackage(toSrcMainJava().append(packagePath).append(SAMPLE_INFRASTRUCTURE_PRIMARY_KAFKA_CONSUMER))
        .and()
      .build();
    // @formatter:on
  }

  Seed4JModule buildModuleAkhq(Seed4JModuleProperties properties) {
    // @formatter:off
    return moduleBuilder(properties)
      .context()
        .put("akhqDockerImage", dockerImages.get("tchiotludo/akhq").fullName())
        .and()
      .files()
        .add(SOURCE.template("akhq.yml"), toSrcMainDocker().append("akhq.yml"))
        .and()
        .startupCommands()
          .dockerCompose("src/main/docker/akhq.yml")
          .and()
      .build();
    // @formatter:on
  }
}

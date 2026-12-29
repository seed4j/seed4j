package com.seed4j.modules.server.springboot.apidocumentation.openapicontract;

import static com.seed4j.test.Seed4JModulesAssertions.assertThatModuleWithFiles;
import static com.seed4j.test.Seed4JModulesAssertions.pomFile;
import static com.seed4j.test.Seed4JModulesFixture.propertiesBuilder;
import static com.seed4j.test.TestFileUtils.tmpDirForTest;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.properties.Seed4JModuleProperties;
import com.seed4j.modules.UnitTest;
import org.junit.jupiter.api.Test;

@UnitTest
class OpenApiContractModuleFactoryTest {

  private static final OpenApiContractModuleFactory factory = new OpenApiContractModuleFactory();

  @Test
  void shouldBuildOpenApiContractModule() {
    Seed4JModuleProperties properties = propertiesBuilder(tmpDirForTest()).basePackage("com.seed4j.growth").build();

    Seed4JModule module = factory.buildModule(properties);

    assertThatModuleWithFiles(module, pomFile())
      .hasFile("pom.xml")
      .containing(
        // prettier-ignore
        // language=xml
        """
              <plugin>
                <groupId>io.github.kbuntrock</groupId>
                <artifactId>openapi-maven-plugin</artifactId>
              </plugin>\
        """
      )
      .containing(
        // prettier-ignore
        // language=xml
        """
                <plugin>
                  <groupId>io.github.kbuntrock</groupId>
                  <artifactId>openapi-maven-plugin</artifactId>
                  <version>${openapi-maven-plugin.version}</version>
                  <executions>
                    <execution>
                      <id>generate-openapi-contract</id>
                      <goals>
                        <goal>documentation</goal>
                      </goals>
                    </execution>
                  </executions>
                  <configuration>
                    <apiConfiguration>
                      <library>SPRING_MVC</library>
                    </apiConfiguration>
                    <apis>
                      <api>
                        <filename>openapi-contract.yml</filename>
                        <locations>
                          <location>com.seed4j.growth</location>
                        </locations>
                        <tag>
                          <substitutions>
                            <sub>
                              <regex>Resource$</regex>
                              <substitute />
                            </sub>
                          </substitutions>
                        </tag>
                      </api>
                    </apis>
                  </configuration>
                </plugin>\
        """
      );
  }

  @Test
  void shouldBuildOpenApiBackwardsCompatibilityCheckModule() {
    Seed4JModuleProperties properties = propertiesBuilder(tmpDirForTest()).build();

    Seed4JModule module = factory.buildBackwardsCompatibilityCheckModule(properties);

    assertThatModuleWithFiles(module, pomFile())
      .hasFile("pom.xml")
      .containing(
        // prettier-ignore
        // language=xml
        """
              <plugin>
                <groupId>io.kemtoa.openapi</groupId>
                <artifactId>openapi-backwards-compat-maven-plugin</artifactId>
              </plugin>\
        """
      )
      .containing(
        // prettier-ignore
        // language=xml
        """
                <plugin>
                  <groupId>io.kemtoa.openapi</groupId>
                  <artifactId>openapi-backwards-compat-maven-plugin</artifactId>
                  <version>${openapi-backwards-compat-maven-plugin.version}</version>
                  <executions>
                    <execution>
                      <goals>
                        <goal>backwards-compatibility-check</goal>
                      </goals>
                    </execution>
                  </executions>
                  <configuration>
                    <openApiSourceDir>${project.build.directory}</openApiSourceDir>
                  </configuration>
                </plugin>\
        """
      );
  }
}

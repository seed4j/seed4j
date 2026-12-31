Feature: Seed4J Extension

  Scenario: Should apply seed4j-extension module
    When I apply modules to default project
      | maven-java       |
      | seed4j-extension |
    Then I should have "<artifactId>seed4j-api</artifactId>" in "pom.xml"

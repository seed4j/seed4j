Feature: Seed4J Extension sample

  Scenario: Should apply seed4j-extension-sample module
    When I apply modules to default project
      | maven-java              |
      | seed4j-extension        |
      | seed4j-extension-sample |
    Then I should have files in "src/main/java/com/seed4j/growth/sample"
      | GrowthSampleModuleFactory.java |

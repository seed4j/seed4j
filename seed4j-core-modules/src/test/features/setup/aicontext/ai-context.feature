Feature: AI context

  Scenario: Should add AI agents context
    When I apply "ai-context" module to default project
      | packageName | com.seed4j.growth |
    Then I should have files in ""
      | AGENTS.md |

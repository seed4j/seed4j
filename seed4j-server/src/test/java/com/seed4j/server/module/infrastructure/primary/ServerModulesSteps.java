package com.seed4j.server.module.infrastructure.primary;

import static com.seed4j.server.TestProjects.newTestFolder;
import static com.seed4j.server.cucumber.rest.CucumberRestAssertions.assertThatLastResponse;
import static org.assertj.core.api.Assertions.assertThat;

import com.seed4j.server.cucumber.rest.CucumberRestTestContext;
import com.seed4j.test.GitTestUtil;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import net.minidev.json.JSONArray;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

public class ServerModulesSteps {

  private static final String MODULE_APPLICATION_TEMPLATE = """
  {
  "projectFolder": "{PROJECT_FOLDER}",
  "parameters": {{ PARAMETERS }}
  }
  """;

  private static final String MODULE_APPLY_AND_COMMIT_TEMPLATE = """
  {
  "projectFolder": "{PROJECT_FOLDER}",
  "commit": true,
  "parameters": {{ PARAMETERS }}
  }
  """;

  private static final String DEFAULT_MODULES_PROPERTIES_TEMPLATE = """
  {
    "modules": [{MODULES}],
    "properties":
      {
        "projectFolder": "{PROJECT_FOLDER}",
        "parameters": {
          "projectName": "Growth Project",
          "baseName": "growth",
          "packageName": "com.seed4j.growth",
          "serverPort": 8080
        }
      }
  }
  """;

  private final RestTestClient rest;

  public ServerModulesSteps(RestTestClient rest) {
    this.rest = rest;
  }

  @When("I apply modules to default project")
  public void applyModulesForDefaultProject(List<String> modulesSlugs) {
    String projectFolder = newTestFolder();

    String query = DEFAULT_MODULES_PROPERTIES_TEMPLATE.replace("{PROJECT_FOLDER}", projectFolder).replace(
      "{MODULES}",
      buildModulesList(modulesSlugs)
    );

    post("/api/apply-patches", query);
  }

  private String buildModulesList(List<String> modulesSlugs) {
    return modulesSlugs
      .stream()
      .map(slug -> "\"" + slug + "\"")
      .collect(Collectors.joining(","));
  }

  @When("I get module {string} properties definition")
  public void getModulePropertiesDefinition(String moduleSlug) {
    rest.get().uri(moduleUrl(moduleSlug)).exchange();
  }

  @When("I apply {string} module to default project without parameters")
  public void applyModuleForDefaultProjectWithoutProperties(String moduleSlug) {
    applyModuleForDefaultProject(moduleSlug, Map.of());
  }

  @When("I apply and commit {string} module to default project")
  public void applyAndCommitModuleForDefaultProject(String moduleSlug, Map<String, String> parameters) throws IOException {
    String projectFolder = newTestFolder();

    Path projectPath = Path.of(projectFolder);
    Files.createDirectories(projectPath);

    loadGitConfig(projectPath);

    String query = MODULE_APPLY_AND_COMMIT_TEMPLATE.replace("{PROJECT_FOLDER}", projectFolder).replace(
      "{{ PARAMETERS }}",
      buildModuleParameters(parameters)
    );

    post(applyModuleUrl(moduleSlug), query);
  }

  @When("I get modules landscape")
  public void getModuleLandscape() {
    rest.get().uri("/api/modules-landscape").exchange();
  }

  private void loadGitConfig(Path project) {
    GitTestUtil.execute(project, "init");
    GitTestUtil.execute(project, "config", "init.defaultBranch", "main");
    GitTestUtil.execute(project, "config", "user.email", "\"test@seed4j.com\"");
    GitTestUtil.execute(project, "config", "user.name", "\"Test\"");
  }

  @When("I apply {string} module to default project")
  public void applyModuleForDefaultProject(String moduleSlug, Map<String, String> parameters) {
    String projectFolder = newTestFolder();

    post(applyModuleUrl(moduleSlug), buildModuleQuery(projectFolder, parameters));
  }

  private String applyModuleUrl(String moduleSlug) {
    return moduleUrl(moduleSlug) + "/apply-patch";
  }

  private String moduleUrl(String moduleSlug) {
    return "/api/modules/" + moduleSlug;
  }

  private String buildModuleQuery(String projectFolder, Map<String, String> parameters) {
    return MODULE_APPLICATION_TEMPLATE.replace("{PROJECT_FOLDER}", projectFolder).replace(
      "{{ PARAMETERS }}",
      buildModuleParameters(parameters)
    );
  }

  private String buildModuleParameters(Map<String, String> parameters) {
    if (parameters == null) {
      return "null";
    }

    return parameters
      .entrySet()
      .stream()
      .map(entry -> "\"" + entry.getKey() + "\":" + buildParameterValue(entry.getValue()))
      .collect(Collectors.joining(",", "{", "}"));
  }

  private String buildParameterValue(String value) {
    if (value == null) {
      return "null";
    }

    if ("true".equals(value)) {
      return "true";
    }

    if ("false".equals(value)) {
      return "false";
    }

    if (StringUtils.isNumeric(value)) {
      return value;
    }

    return "\"" + value + "\"";
  }

  private void post(String uri, String content) {
    rest.post().uri(uri).contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON).body(content).exchange();
  }

  @Then("I should have properties definitions")
  public void shouldHaveModulePropertiesDefinitions(List<Map<String, Object>> propertiesDefinition) {
    assertThatLastResponse().hasOkStatus().hasElement("$.definitions").containingExactly(propertiesDefinition);
  }

  @Then("I should have landscape level {int} with elements")
  public void shouldHaveLandscapeLevelElements(int level, List<Map<String, String>> elements) {
    assertThatLastResponse().hasOkStatus();

    elements.forEach(element -> {
      JSONArray types = (JSONArray) Objects.requireNonNull(
        CucumberRestTestContext.getElement("$.levels[" + level + "].elements[?(@.slug=='" + element.get("Slug") + "')].type")
      );

      assertThat(types.getFirst()).isEqualTo(element.get("Type"));
    });
  }

  @Then("I should have unknown slug {string} error message")
  public void shouldHaveUnknownSlugErrorMessage(String slugName) {
    assertThatLastResponse().hasHttpStatus(HttpStatus.INTERNAL_SERVER_ERROR);
  }

  @When("I get the presets definition")
  public void getPresetsDefinition() {
    rest.get().uri("/api/presets").accept(MediaType.APPLICATION_JSON).exchange();
  }

  @Then("I should have preset names")
  public void shouldHavePresetName(List<String> names) {
    assertThatLastResponse().hasOkStatus().hasElement("$.presets.*.name").withValues(names);
  }

  @And("I should have preset modules")
  public void shouldHavePresetModules(List<String> modules) {
    assertThatLastResponse().hasOkStatus().hasElement("$.presets.*.modules.*.slug").withValues(modules);
  }
}

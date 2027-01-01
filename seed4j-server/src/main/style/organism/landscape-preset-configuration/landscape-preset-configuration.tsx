export const LandscapePresetConfiguration = () => (
  <div class="seed4j-landscape-preset-configuration">
    <button class="seed4j-button-main -rounded-top -small">
      <em class="seed4j-icon seed4j-icon-eye-off" role="img" aria-label="Icon eye-off" />
    </button>
    <div class="seed4j-landscape-preset-configuration--content">
      <div class="seed4j-field--label">
        <label class="seed4j-input" htmlFor="preset-configuration">
          Presets Configurations
        </label>
      </div>
      <div class="seed4j-landscape-preset-configuration--field">
        <select id="preset-configuration" class="seed4j-select">
          <option value="">Select a preset...</option>
          <option value="preset.name">Java Library with Maven</option>
          <option value="preset.name">Webapp: Vue + Spring Boot</option>
          <option value="preset.name">Seed4J Extension with Maven</option>
        </select>
      </div>
    </div>
  </div>
);

export const LandscapeMinimap = () => (
  <div class="seed4j-landscape-minimap">
    <div class="seed4j-minimap--container">
      <button class="seed4j-button-main -rounded-top -small">
        <em class="seed4j-icon seed4j-icon-eye-off" role="img" aria-label="Icon eye-off" />
      </button>
      <div class="seed4j-minimap--size" style="height: 100px; width: 200px">
        <div class="seed4j-minimap--viewer" />
        <div class="seed4j-minimap--content" />
      </div>
    </div>
  </div>
);

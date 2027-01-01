import { Icon } from '../../atom/icon/icon';

export const LandscapeMinimap = () => (
  <div class="seed4j-landscape-minimap">
    <div class="seed4j-minimap--container">
      <button class="seed4j-button-main -rounded-top -small" title="Hide minimap" aria-label="Hide minimap">
        <Icon name="eye-off" />
      </button>
      <div class="seed4j-minimap--size" style="height: 100px; width: 200px">
        <div class="seed4j-minimap--viewer" />
        <div class="seed4j-minimap--content" />
      </div>
    </div>
  </div>
);

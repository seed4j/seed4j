import { Icon } from '../../atom/icon/icon';

const Action = ({ icon, label }: { icon: string; label: string }) => (
  <div class="seed4j-vertical-space--line">
    <button class="seed4j-button-main -block">
      <Icon name={icon} />
      <span>&nbsp;{label}</span>
    </button>
  </div>
);

export const ProjectActions = () => (
  <div class="seed4j-side-form--actions">
    <div class="seed4j-vertical-space -paragraph">
      <Action icon="play-circled" label="Apply new" />
      <Action icon="play-circled" label="Apply selected" />
      <Action icon="code" label="Format" />
      <Action icon="download" label="Download" />
    </div>
  </div>
);

import type { ComponentChildren } from 'preact';
import { classes } from '../../../classes';

interface ButtonToggleState {
  active?: boolean;
  disabled?: boolean;
}

interface ButtonToggleNames {
  shortName: string;
  fullName: string;
}

interface ButtonToggleLabel {
  children: ComponentChildren;
}

type ButtonToggleProps = ButtonToggleState & (ButtonToggleNames | ButtonToggleLabel);

export const ButtonToggle = (props: ButtonToggleProps) => (
  <button class={classes('seed4j-button-toggle', props.active && '-active')} disabled={props.disabled}>
    {'shortName' in props ? (
      <span class="seed4j-button-toggle-content">
        <span class="seed4j-button-toggle-full-name">{props.fullName}</span>
        <span class="seed4j-button-toggle-short-name">{props.shortName}</span>
      </span>
    ) : (
      props.children
    )}
  </button>
);

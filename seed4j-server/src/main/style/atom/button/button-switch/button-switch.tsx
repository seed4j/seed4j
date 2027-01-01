import type { ComponentChildren } from 'preact';
import { classes } from '../../../classes';

interface ButtonSwitchProps {
  selected?: boolean;
  children: ComponentChildren;
}

export const ButtonSwitch = ({ selected, children }: ButtonSwitchProps) => (
  <button class={classes('seed4j-button-switch', selected && '-selected')}>{children}</button>
);

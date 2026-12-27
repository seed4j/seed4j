import type { ComponentChildren } from 'preact';
import { classes } from '../../../classes';

interface ButtonMainProps {
  block?: boolean;
  small?: boolean;
  disabled?: boolean;
  children: ComponentChildren;
}

export const ButtonMain = ({ block, small, disabled, children }: ButtonMainProps) => (
  <button class={classes('seed4j-button-main', block ? '-block' : small && '-small')} disabled={disabled}>
    {children}
  </button>
);

import type { ComponentChildren } from 'preact';
import { Icon } from '../../atom/icon/icon';
import { classes } from '../../classes';

interface IconTextProps {
  icon: string;
  only?: 'lg';
  children: ComponentChildren;
}

export const IconText = ({ icon, only, children }: IconTextProps) => (
  <span class="seed4j-icon-text">
    <span class="seed4j-icon-text--icon">
      <Icon name={icon} />
    </span>
    <span class={classes('seed4j-icon-text--text', only && `-${only}-only`)}>{children}</span>
  </span>
);

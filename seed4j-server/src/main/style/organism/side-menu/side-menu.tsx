import type { ComponentChildren } from 'preact';
import { classes } from '../../classes';

interface Children {
  children: ComponentChildren;
}

export const SideMenu = ({ children }: Children) => <div class="seed4j-side-menu">{children}</div>;

export const SideMenuSlot = ({ expand, children }: Children & { expand?: boolean }) => (
  <div class={classes('seed4j-side-menu--slot', expand && '-expand')}>{children}</div>
);

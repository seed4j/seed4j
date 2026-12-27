import type { ComponentChildren } from 'preact';

interface NavItemProps {
  current?: boolean;
  href?: string;
  children: ComponentChildren;
}

export const NavItem = ({ current, href, children }: NavItemProps) =>
  current ? (
    <span class="seed4j-nav-item -current">{children}</span>
  ) : (
    <a class="seed4j-nav-item" href={href ?? '#'}>
      {children}
    </a>
  );

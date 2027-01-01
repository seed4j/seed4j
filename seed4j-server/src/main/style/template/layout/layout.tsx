import type { ComponentChildren } from 'preact';
import { Header } from '../../organism/header/header';

interface AppLayoutProps {
  children?: ComponentChildren;
}

export const AppLayout = ({ children }: AppLayoutProps) => (
  <div class="seed4j-layout">
    <div class="seed4j-layout--header">
      <Header />
    </div>
    <div class="seed4j-layout--body">{children}</div>
  </div>
);

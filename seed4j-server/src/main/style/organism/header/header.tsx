import { Logo } from '../../atom/logo/logo';
import { Nav } from '../../molecule/nav/nav';

export const Header = () => (
  <header class="seed4j-header">
    <div class="seed4j-header--slot seed4j-with-theme-switch">
      <Logo />
    </div>
    <div class="seed4j-header--slot -expand" />
    <div class="seed4j-header--slot">
      <Nav />
    </div>
  </header>
);

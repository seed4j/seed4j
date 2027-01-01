import { NavItem } from '../../atom/nav-item/nav-item';
import { IconText } from '../icon-text/icon-text';

export const Nav = () => (
  <nav>
    <ul class="seed4j-nav">
      <li class="seed4j-nav--item">
        <NavItem current>
          <IconText icon="puzzle">Modules</IconText>
        </NavItem>
      </li>
      <li class="seed4j-nav--item">
        <NavItem>
          <IconText icon="map">Landscape</IconText>
        </NavItem>
      </li>
      <li class="seed4j-nav--item">
        <NavItem>
          <IconText icon="book">Documentation</IconText>
        </NavItem>
      </li>
      <li class="seed4j-nav--item">
        <NavItem>
          <IconText icon="binoculars">Swagger UI</IconText>
        </NavItem>
      </li>
    </ul>
  </nav>
);

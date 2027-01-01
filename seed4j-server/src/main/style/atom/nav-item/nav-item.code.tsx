import { NavItem } from './nav-item';

export default function NavItemCode() {
  return (
    <>
      <NavItem href="#">Link item</NavItem>
      <NavItem current>Current item</NavItem>
    </>
  );
}

import { SideMenu, SideMenuSlot } from './side-menu';

export default function SideMenuCode() {
  return (
    <SideMenu>
      <SideMenuSlot expand>First</SideMenuSlot>
      <SideMenuSlot>Second</SideMenuSlot>
    </SideMenu>
  );
}

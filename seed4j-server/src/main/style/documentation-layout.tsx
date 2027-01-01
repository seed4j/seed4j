import type { ComponentChildren } from 'preact';
import { LayoutAtomic, Navbar, NavbarItem } from 'tikuidoc-tikui/tsx';

type Level = 'atom' | 'molecule' | 'organism' | 'template';

interface DocumentationLayoutProps {
  title: string;
  active?: Level;
  children: ComponentChildren;
}

const Header = ({ active }: { active?: Level }) => (
  <Navbar url="[[TIKUI_BASEPATH]]index.html" title="Tikui">
    <NavbarItem url="[[TIKUI_BASEPATH]]index.html" name="Home" selected={active === undefined} />
    <NavbarItem url="[[TIKUI_BASEPATH]]atom/atom.html" name="Atoms" selected={active === 'atom'} />
    <NavbarItem url="[[TIKUI_BASEPATH]]molecule/molecule.html" name="Molecules" selected={active === 'molecule'} />
    <NavbarItem url="[[TIKUI_BASEPATH]]organism/organism.html" name="Organisms" selected={active === 'organism'} />
    <NavbarItem url="[[TIKUI_BASEPATH]]template/template.html" name="Templates" selected={active === 'template'} />
  </Navbar>
);

export const DocumentationLayout = ({ title, active, children }: DocumentationLayoutProps) => (
  <LayoutAtomic title={title} header={<Header active={active} />}>
    {children}
  </LayoutAtomic>
);

export const VerticalSpacing = ({ size, children }: { size: 24 | 32; children: ComponentChildren }) => (
  <div class={`tikui-vertical-spacing -s${size}`}>{children}</div>
);

export const Line = ({ children }: { children: ComponentChildren }) => <div class="tikui-vertical-spacing--line">{children}</div>;

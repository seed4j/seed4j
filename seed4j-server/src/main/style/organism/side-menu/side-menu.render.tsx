import { Layout } from '../../layout';
import Example from './side-menu.code';

export default function SideMenuRender() {
  return (
    <Layout>
      <div style="position: absolute; top: 0; bottom: 0; left: 0; right: 0">
        <Example />
      </div>
    </Layout>
  );
}

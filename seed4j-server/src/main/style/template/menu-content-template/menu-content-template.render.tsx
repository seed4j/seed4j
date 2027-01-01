import { Layout } from '../../layout';
import { AppLayout } from '../layout/layout';
import Example from './menu-content-template.code';

export default function MenuContentTemplateRender() {
  return (
    <Layout>
      <AppLayout>
        <Example />
      </AppLayout>
    </Layout>
  );
}

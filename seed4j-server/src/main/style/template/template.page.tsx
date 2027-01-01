import { TemplateDoc } from '@tikui/core/tsx';
import { TemplateQuote } from 'tikuidoc-tikui/tsx';
import { DocumentationLayout, Line, VerticalSpacing } from '../documentation-layout';

export default function TemplatePage() {
  return (
    <DocumentationLayout title="Tikui - Templates" active="template">
      <VerticalSpacing size={32}>
        <Line>
          <h1 id="templates" class="tikui-title-main">
            Templates
          </h1>
        </Line>
        <Line>
          <TemplateQuote />
        </Line>
        <Line>
          <TemplateDoc src="layout/layout.md" />
        </Line>
        <Line>
          <TemplateDoc src="menu-content-template/menu-content-template.md" />
        </Line>
        <Line>
          <TemplateDoc src="toast-overlay/toast-overlay.md" />
        </Line>
      </VerticalSpacing>
    </DocumentationLayout>
  );
}

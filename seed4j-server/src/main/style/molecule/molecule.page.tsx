import { ComponentDoc } from '@tikui/core/tsx';
import { MoleculeQuote } from 'tikuidoc-tikui/tsx';
import { DocumentationLayout, Line, VerticalSpacing } from '../documentation-layout';

export default function MoleculePage() {
  return (
    <DocumentationLayout title="Tikui - Molecules" active="molecule">
      <VerticalSpacing size={32}>
        <Line>
          <h1 id="molecules" class="tikui-title-main">
            Molecules
          </h1>
        </Line>
        <Line>
          <MoleculeQuote />
        </Line>
        <Line>
          <ComponentDoc src="field/field.md" height={160} />
        </Line>
        <Line>
          <ComponentDoc src="icon-text/icon-text.md" height={50} />
        </Line>
        <Line>
          <ComponentDoc src="loader-container/loader-container.md" height={70} />
        </Line>
        <Line>
          <ComponentDoc src="mode-switch/mode-switch.md" height={70} />
        </Line>
        <Line>
          <ComponentDoc src="nav/nav.md" height={50} />
        </Line>
        <Line>
          <ComponentDoc src="tag-filter/tag-filter.md" height={50} />
        </Line>
        <Line>
          <ComponentDoc src="toast/toast.md" height={200} />
        </Line>
      </VerticalSpacing>
    </DocumentationLayout>
  );
}

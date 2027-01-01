import { ComponentDoc } from '@tikui/core/tsx';
import { AtomQuote } from 'tikuidoc-tikui/tsx';
import { DocumentationLayout, Line, VerticalSpacing } from '../documentation-layout';
import { ButtonDoc } from './button/button';
import { InputDoc } from './input/input';

export default function AtomPage() {
  return (
    <DocumentationLayout title="Tikui - Atoms" active="atom">
      <VerticalSpacing size={32}>
        <Line>
          <h1 id="atoms" class="tikui-title-main">
            Atoms
          </h1>
        </Line>
        <Line>
          <AtomQuote />
        </Line>
        <Line>
          <ButtonDoc />
        </Line>
        <Line>
          <ComponentDoc src="chip/chip.md" height={610} />
        </Line>
        <Line>
          <ComponentDoc src="icon/icon.md" height={70} />
        </Line>
        <Line>
          <InputDoc />
        </Line>
        <Line>
          <ComponentDoc src="label/label.md" height={70} />
        </Line>
        <Line>
          <ComponentDoc src="loader/loader.md" height={70} />
        </Line>
        <Line>
          <ComponentDoc src="logo/logo.md" height={70} />
        </Line>
        <Line>
          <ComponentDoc src="nav-item/nav-item.md" height={70} />
        </Line>
        <Line>
          <ComponentDoc src="select/select.md" height={70} />
        </Line>
        <Line>
          <ComponentDoc src="theme-button/theme-button.md" height={70} />
        </Line>
      </VerticalSpacing>
    </DocumentationLayout>
  );
}

import { ComponentDoc } from '@tikui/core/tsx';
import { Line, VerticalSpacing } from '../../documentation-layout';

export const InputDoc = () => (
  <VerticalSpacing size={32}>
    <Line>
      <h2 id="input" class="tikui-title-section">
        Input
      </h2>
    </Line>
    <Line>
      <ComponentDoc src="input-text/input-text.md" height={150} />
    </Line>
  </VerticalSpacing>
);

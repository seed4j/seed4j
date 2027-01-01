import { ComponentDoc } from '@tikui/core/tsx';
import { Line, VerticalSpacing } from '../../documentation-layout';

export const ButtonDoc = () => (
  <VerticalSpacing size={32}>
    <Line>
      <h2 id="button" class="tikui-title-section">
        Button
      </h2>
    </Line>
    <Line>
      <ComponentDoc src="button-main/button-main.md" height={150} />
    </Line>
    <Line>
      <ComponentDoc src="button-switch/button-switch.md" height={150} />
    </Line>
    <Line>
      <ComponentDoc src="button-toggle/button-toggle.md" height={150} />
    </Line>
  </VerticalSpacing>
);

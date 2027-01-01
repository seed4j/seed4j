import { ComponentDoc } from '@tikui/core/tsx';
import { OrganismQuote } from 'tikuidoc-tikui/tsx';
import { DocumentationLayout, Line, VerticalSpacing } from '../documentation-layout';

export default function OrganismPage() {
  return (
    <DocumentationLayout title="Tikui - Organisms" active="organism">
      <VerticalSpacing size={32}>
        <Line>
          <h1 id="organisms" class="tikui-title-main">
            Organisms
          </h1>
        </Line>
        <Line>
          <OrganismQuote />
        </Line>
        <Line>
          <ComponentDoc src="header/header.md" height={70} />
        </Line>
        <Line>
          <ComponentDoc src="landscape/landscape.md" height={910} />
        </Line>
        <Line>
          <ComponentDoc src="landscape-loader/landscape-loader.md" height={320} />
        </Line>
        <Line>
          <ComponentDoc src="landscape-minimap/landscape-minimap.md" height={160} />
        </Line>
        <Line>
          <ComponentDoc src="landscape-preset-configuration/landscape-preset-configuration.md" height={160} />
        </Line>
        <Line>
          <ComponentDoc src="landscape-rank-module-filter/landscape-rank-module-filter.md" height={160} />
        </Line>
        <Line>
          <ComponentDoc src="module-parameters/module-parameters.md" height={230} />
        </Line>
        <Line>
          <ComponentDoc src="modules-patch/modules-patch.md" height={870} />
        </Line>
        <Line>
          <ComponentDoc src="module-patch-loader/module-patch-loader.md" height={700} />
        </Line>
        <Line>
          <ComponentDoc src="module-properties/module-properties.md" height={600} />
        </Line>
        <Line>
          <ComponentDoc src="project-actions/project-actions.md" height={230} />
        </Line>
        <Line>
          <ComponentDoc src="side-menu/side-menu.md" height={300} />
        </Line>
        <Line>
          <ComponentDoc src="vertical-space/vertical-space.md" height={100} />
        </Line>
      </VerticalSpacing>
    </DocumentationLayout>
  );
}

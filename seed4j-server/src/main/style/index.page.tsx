import { DocumentationLayout, Line, VerticalSpacing } from './documentation-layout';

export default function IndexPage() {
  return (
    <DocumentationLayout title="Tikui">
      <VerticalSpacing size={32}>
        <Line>
          <h1 class="tikui-title-main">Tikui pattern library</h1>
        </Line>
        <Line>
          <VerticalSpacing size={24}>
            <Line>
              <h2 class="tikui-title-section">About</h2>
            </Line>
            <Line>
              <p class="tikui-paragraph">
                The style is embedded under <strong>{'<link href="/style/tikui.css" rel="stylesheet" />'}</strong>.
              </p>
            </Line>
            <Line>
              <h2 class="tikui-title-section">Documentation</h2>
            </Line>
            <Line>
              <p class="tikui-paragraph">
                The Style have an{' '}
                <a class="tikui-link" href="https://atomicdesign.bradfrost.com" target="_blank" rel="noopener noreferrer">
                  Atomic Design
                </a>{' '}
                organization.
              </p>
            </Line>
            <Line>
              <ul class="tikui-list">
                <li>
                  <a class="tikui-link" href="[[TIKUI_BASEPATH]]index.html">
                    Home
                  </a>
                </li>
                <li>
                  <a class="tikui-link" href="[[TIKUI_BASEPATH]]atom/atom.html">
                    Atoms
                  </a>
                </li>
                <li>
                  <a class="tikui-link" href="[[TIKUI_BASEPATH]]molecule/molecule.html">
                    Molecules
                  </a>
                </li>
                <li>
                  <a class="tikui-link" href="[[TIKUI_BASEPATH]]organism/organism.html">
                    Organisms
                  </a>
                </li>
                <li>
                  <a class="tikui-link" href="[[TIKUI_BASEPATH]]template/template.html">
                    Templates
                  </a>
                </li>
              </ul>
            </Line>
          </VerticalSpacing>
        </Line>
      </VerticalSpacing>
    </DocumentationLayout>
  );
}

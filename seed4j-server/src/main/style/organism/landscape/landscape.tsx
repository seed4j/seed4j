import { ModeSwitch } from '../../molecule/mode-switch/mode-switch';
import { LandscapeModule } from '../landscape-module/landscape-module';
import { ModuleProperties } from '../module-properties/module-properties';
import { ProjectActions } from '../project-actions/project-actions';

const LandscapeLevel = ({ modules }: { modules: number }) => (
  <ul class="seed4j-landscape-levels--level -compacted">
    <li class="seed4j-landscape-element -compacted">
      {Array.from({ length: modules }, (_, index) => index + 1).map(module => (
        <LandscapeModule key={module} />
      ))}
    </li>
  </ul>
);

export const Landscape = () => (
  <div class="seed4j-landscape seed4j-menu-content-template">
    <div class="seed4j-landscape-modes-selection">
      <ModeSwitch selectedLabel="Compacted" unselectedLabel="Extended" />
    </div>
    <div class="seed4j-landscape-map seed4j-menu-content-template--content">
      <div class="seed4j-landscape-levels">
        <LandscapeLevel modules={1} />
        <LandscapeLevel modules={3} />
        <LandscapeLevel modules={21} />
      </div>
      <svg class="seed4j-landscape-connectors" style="width: 800px; height: 724px" aria-hidden="true">
        <path class="seed4j-landscape-connectors--line -selectable -compacted" d="M 212 412 l 138 0" />
        <path class="seed4j-landscape-connectors--line -selectable -compacted" d="M 503 412 l 142 0" />
      </svg>
    </div>
    <div class="seed4j-menu-content-template--menu">
      <div class="seed4j-side-menu">
        <div class="seed4j-side-menu--slot -expand">
          <div class="seed4j-vertical-space -paragraph">
            <div class="seed4j-vertical-space--line">
              <ModuleProperties />
            </div>
          </div>
        </div>
        <div class="seed4j-side-menu--slot">
          <ProjectActions />
        </div>
      </div>
    </div>
  </div>
);

import { Icon } from '../../atom/icon/icon';
import { TagFilter } from '../../molecule/tag-filter/tag-filter';
import { ModuleParameters } from '../module-parameters/module-parameters';
import { ModuleProperties } from '../module-properties/module-properties';
import { ProjectActions } from '../project-actions/project-actions';

export const ModulesPatch = () => (
  <div class="seed4j-modules-patch seed4j-menu-content-template">
    <div class="seed4j-modules-list seed4j-menu-content-template--content">
      <div class="seed4j-modules-filters">
        <div class="seed4j-modules-filters--tags">
          <TagFilter />
          <TagFilter />
          <TagFilter />
        </div>
        <input class="seed4j-modules-filters--filter" placeholder="Filter" />
        <div class="seed4j-modules-filters--displayed-modules-count">3 / 5</div>
      </div>
      <div class="seed4j-modules-list--categories">
        <div>
          <div>
            <h2 class="seed4j-module-category--name">Angular</h2>
            <div class="seed4j-module not-selected not-applied">
              <div class="seed4j-module--content not-selected not-applied">
                <div class="seed4j-module--tags not-selected not-applied">
                  <div class="seed4j-module--tag">angular</div>
                  <div class="seed4j-module--tag">client</div>
                </div>
                <div class="seed4j-module--slug not-selected not-applied">angular-core</div>
                <div class="seed4j-module--description not-selected not-applied">
                  Add Angular + Angular CLI
                  <ModuleParameters select="selected" parameters="all-valid-parameters" />
                </div>
              </div>
              <button class="seed4j-module--apply-button">
                <span>
                  <Icon name="play" />
                </span>
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
    <aside class="seed4j-menu-content-template--menu">
      <div class="seed4j-side-menu">
        <div class="seed4j-side-menu--slot -expand">
          <ModuleProperties />
        </div>
        <div class="seed4j-side-menu--slot">
          <ProjectActions />
        </div>
      </div>
    </aside>
  </div>
);

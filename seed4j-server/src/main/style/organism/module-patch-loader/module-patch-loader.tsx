import { SideMenuTopPlaceholder } from '../../side-menu-placeholder';

export const ModulePatchLoader = () => (
  <div class="seed4j-module-patch-loader seed4j-modules-loader-content seed4j-menu-content-template">
    <div class="ph-seed4j-modules-container-content seed4j-menu-content-template--content">
      <div class="modules-filter">
        <div class="ph-item">
          <div class="ph-col-12">
            <div class="ph-row">
              <div class="ph-col-12 ph-big" />
            </div>
          </div>
        </div>
      </div>
      <div class="modules-list">
        <div class="ph-item">
          <div class="ph-col-12">
            <div class="ph-row">
              <div class="ph-col-2 ph-big" />
              <div class="ph-col-10 ph-empty ph-big" />
              <div class="ph-col-12 ph-empty" />
              <div class="ph-col-12 ph-big" />
              <div class="ph-col-12 ph-big" />
              <div class="ph-col-12 ph-big" />
              <div class="ph-col-12 ph-big" />
              <div class="ph-col-12 ph-empty ph-big" />
            </div>
          </div>
        </div>
      </div>
      <div class="seed4j-menu-content-template--menu">
        <div class="ph-seed4j-modules-sidemenu">
          <div class="ph-seed4j-modules-sidemenu-top">
            <SideMenuTopPlaceholder />
          </div>
          <div class="ph-seed4j-modules-sidemenu-bottom">
            <div class="ph-item">
              <div class="ph-col-12">
                <div class="ph-row">
                  <div class="ph-col-12 ph-big" />
                  <div class="ph-col-12 ph-big" />
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
);

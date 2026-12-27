import { SideMenuTopPlaceholder } from '../../side-menu-placeholder';

export const LandscapeLoader = () => (
  <div class="seed4j-landscape-loader seed4j-menu-content-template">
    <div class="ph-seed4j-landscape-modes-selection">
      <div class="ph-item">
        <div class="ph-row">
          <div class="ph-col-12 ph-big" />
        </div>
      </div>
    </div>
    <div class="ph-seed4j-landscape-map seed4j-menu-content-template--content">
      <div class="ph-seed4j-landscape-levels" />
    </div>
    <div class="seed4j-menu-content-template--menu">
      <div class="ph-seed4j-landscape-sidemenu">
        <div class="ph-seed4j-landscape-sidemenu-top">
          <SideMenuTopPlaceholder />
        </div>
        <div class="ph-seed4j-landscape-sidemenu-bottom">
          <div class="ph-item">
            <div class="ph-col-12">
              <div class="ph-row">
                <div class="ph-col-12 ph-big" />
                <div class="ph-col-12 ph-big" />
                <div class="ph-col-12 ph-big" />
                <div class="ph-col-12 ph-big" />
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
);

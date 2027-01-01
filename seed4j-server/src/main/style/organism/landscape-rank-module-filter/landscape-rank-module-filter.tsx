import { ButtonToggle } from '../../atom/button/button-toggle/button-toggle';

export const LandscapeRankModuleFilter = () => (
  <div class="seed4j-landscape-rank-module-filter">
    <div class="seed4j-landscape-rank-module-filter--ranks">
      <ButtonToggle>D</ButtonToggle>
      <ButtonToggle disabled>C</ButtonToggle>
      <ButtonToggle disabled>B</ButtonToggle>
      <ButtonToggle disabled>A</ButtonToggle>
      <ButtonToggle active>S</ButtonToggle>
    </div>
  </div>
);

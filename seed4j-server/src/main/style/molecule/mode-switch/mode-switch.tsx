import { ButtonSwitch } from '../../atom/button/button-switch/button-switch';

interface ModeSwitchProps {
  selectedLabel: string;
  unselectedLabel: string;
}

export const ModeSwitch = ({ selectedLabel, unselectedLabel }: ModeSwitchProps) => (
  <div class="seed4j-mode-switch">
    <div class="seed4j-mode-switch--modes">
      <ButtonSwitch selected>{selectedLabel}</ButtonSwitch>
      <ButtonSwitch>{unselectedLabel}</ButtonSwitch>
    </div>
  </div>
);

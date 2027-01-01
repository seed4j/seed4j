import { ButtonToggle } from './button-toggle';

export default function ButtonToggleCode() {
  return (
    <>
      <ButtonToggle>Toggle</ButtonToggle>
      <ButtonToggle active>Toggle active</ButtonToggle>
      <ButtonToggle disabled>Toggle disabled</ButtonToggle>
      <ButtonToggle shortName="JS" fullName="JavaScript" />
      <ButtonToggle shortName="TS" fullName="TypeScript" active />
      <ButtonToggle shortName="CSS" fullName="Cascading Style Sheets" disabled />
    </>
  );
}

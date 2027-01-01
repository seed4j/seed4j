import { InputText } from './input-text';

export default function InputTextCode() {
  return (
    <>
      <InputText value="With text" />
      <InputText disabled value="Disabled" />
      <InputText placeholder="Placeholder" />
    </>
  );
}

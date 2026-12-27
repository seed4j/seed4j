interface InputTextProps {
  id?: string;
  value?: string;
  placeholder?: string;
  disabled?: boolean;
}

export const InputText = ({ id, value, placeholder, disabled }: InputTextProps) => (
  <input class="seed4j-input-text" id={id} value={value} disabled={disabled} placeholder={placeholder} />
);

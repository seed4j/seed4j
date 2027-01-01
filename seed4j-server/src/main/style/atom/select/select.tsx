interface SelectProps {
  disabled?: boolean;
}

export const Select = ({ disabled }: SelectProps) => (
  <select class="seed4j-select" disabled={disabled}>
    <option value="">Select a preset...</option>
    <option value="preset.name">Java Library with Maven</option>
    <option value="preset.name">Webapp: Vue + Spring Boot</option>
    <option value="preset.name">Seed4J Extension with Maven</option>
  </select>
);

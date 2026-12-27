import type { ComponentChildren } from 'preact';
import { Label } from '../../atom/label/label';

interface FieldProps {
  label: string;
  forId?: string;
  optional?: boolean;
  children: ComponentChildren;
}

export const Field = ({ label, forId, optional, children }: FieldProps) => (
  <div class="seed4j-field">
    <div class="seed4j-field--label">
      <Label forId={forId}>{label}</Label>
    </div>
    <div class="seed4j-field--field">{children}</div>
    {optional && <div class="seed4j-field--optional">Optional</div>}
  </div>
);

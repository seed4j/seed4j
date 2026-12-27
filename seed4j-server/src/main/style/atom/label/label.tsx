import type { ComponentChildren } from 'preact';

interface LabelProps {
  forId?: string;
  children: ComponentChildren;
}

export const Label = ({ forId, children }: LabelProps) => (
  <label class="seed4j-label" for={forId}>
    {children}
  </label>
);

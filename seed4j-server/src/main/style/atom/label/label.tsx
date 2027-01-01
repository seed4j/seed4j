import type { ComponentChildren } from 'preact';

interface LabelProps {
  forId?: string;
  children: ComponentChildren;
}

export const Label = ({ forId, children }: LabelProps) => (
  <label class="seed4j-label" htmlFor={forId}>
    {children}
  </label>
);

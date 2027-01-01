import type { ComponentChildren } from 'preact';

interface Children {
  children: ComponentChildren;
}

export const VerticalSpace = ({ kind, children }: Children & { kind: 'paragraph' }) => (
  <div class={`seed4j-vertical-space -${kind}`}>{children}</div>
);

export const VerticalSpaceLine = ({ children }: Children) => <div class="seed4j-vertical-space--line">{children}</div>;

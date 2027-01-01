import { VerticalSpace, VerticalSpaceLine } from './vertical-space';

export default function VerticalSpaceCode() {
  return (
    <VerticalSpace kind="paragraph">
      <VerticalSpaceLine>First paragraph</VerticalSpaceLine>
      <VerticalSpaceLine>Second paragraph</VerticalSpaceLine>
      <VerticalSpaceLine>Third paragraph</VerticalSpaceLine>
    </VerticalSpace>
  );
}

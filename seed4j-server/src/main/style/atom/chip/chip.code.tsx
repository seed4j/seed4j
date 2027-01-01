import { Chip } from './chip';

export default function ChipCode() {
  return (
    <>
      <Chip compacted />
      <Chip selectableHighlighted compacted />
      <Chip notSelectableHighlighted compacted />
      <Chip selected applied compacted />
      <Chip extended />
      <Chip selectableHighlighted extended />
      <Chip notSelectableHighlighted extended />
      <Chip selected applied extended />
      <Chip compacted hasLeftAnchorPoint />
      <Chip selectableHighlighted compacted hasLeftAnchorPoint hasRightAnchorPoint />
      <Chip notSelectableHighlighted compacted hasRightAnchorPoint />
    </>
  );
}

import { classes } from '../../classes';

interface ChipProps {
  selectableHighlighted?: boolean;
  notSelectableHighlighted?: boolean;
  compacted?: boolean;
  extended?: boolean;
  selected?: boolean;
  applied?: boolean;
  hasLeftAnchorPoint?: boolean;
  hasRightAnchorPoint?: boolean;
}

export const Chip = (props: ChipProps) => (
  <div
    class={classes(
      'seed4j-chip',
      props.selectableHighlighted && '-selectable-highlighted',
      props.notSelectableHighlighted && '-not-selectable-highlighted',
      props.selected && '-selected',
      props.extended && '-extended',
      props.hasLeftAnchorPoint && '-left-anchor-point',
      props.hasRightAnchorPoint && '-right-anchor-point',
    )}
  >
    <div class={classes('seed4j-chip--title', props.applied && '-applied')}>Chip title</div>
    <div class={classes('seed4j-chip--description', props.compacted && '-compacted')}>Chip description</div>
  </div>
);

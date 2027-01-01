interface IconProps {
  name: string;
}

export const Icon = ({ name }: IconProps) => <em class={`seed4j-icon seed4j-icon-${name}`} aria-label={`Icon ${name}`} />;

import { IconText } from './icon-text';

export default function IconTextCode() {
  return (
    <>
      <IconText icon="book">Icon text</IconText>
      <IconText icon="book" only="lg">
        Show lg only
      </IconText>
    </>
  );
}

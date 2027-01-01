import { ModuleParameters } from './module-parameters';

export default function ModuleParametersCode() {
  return (
    <>
      <ModuleParameters select="selected" parameters="all-valid-parameters" />
      <ModuleParameters select="selected" parameters="invalid-optional-parameter" />
      <ModuleParameters select="selected" parameters="invalid-mandatory-parameter" />
    </>
  );
}

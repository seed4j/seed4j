interface ModuleParametersProps {
  select: 'selected';
  parameters: 'all-valid-parameters' | 'invalid-optional-parameter' | 'invalid-mandatory-parameter';
}

export const ModuleParameters = ({ select, parameters }: ModuleParametersProps) => {
  const state = `${select} ${parameters}`;
  const parameter = (key: string) => (
    <div class={`seed4j-module-parameters--parameter ${state}`}>
      <div class={`seed4j-module-parameters--parameter-key ${state}`}>{key}</div>
      <div class={`seed4j-module-parameters--parameter-value ${state}`} />
    </div>
  );

  return (
    <div class={`seed4j-module-parameters ${state}`}>
      <div class={`seed4j-module-parameters--type ${state}`}>
        <div class={`seed4j-module-parameters--type-title ${state}`}>Mandatory</div>
        <div class={`seed4j-module-parameters--type-stats ${state}`}>3 / 3</div>
      </div>
      {parameter('packageName')}
      {parameter('projectName')}
      {parameter('baseName')}
    </div>
  );
};

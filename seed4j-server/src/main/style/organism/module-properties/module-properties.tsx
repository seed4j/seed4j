interface PropertyProps {
  description: string;
  name: string;
  type: 'text' | 'number';
  optional?: boolean;
}

const Property = ({ description, name, type, optional }: PropertyProps) => (
  <div class="seed4j-vertical-space--line">
    <div class="seed4j-field">
      <div class="seed4j-field--label">
        <label class="seed4j-label">
          <span>{description} -&nbsp;</span>
          <strong>{name}</strong>
        </label>
      </div>
      <div class="seed4j-field--field">
        {type === 'number' ? <input class="seed4j-input-text" type="number" /> : <input class="seed4j-input-text" type="text" />}
      </div>
      {optional && <div class="seed4j-field--optional">Optional</div>}
    </div>
  </div>
);

export const ModuleProperties = () => (
  <div class="seed4j-module-properties seed4j-vertical-space -paragraph">
    <div class="seed4j-vertical-space--line">
      <h2 class="seed4j-modules-properties-form--properties-title">Properties</h2>
    </div>
    <div class="seed4j-vertical-space--line">
      <div class="seed4j-field">
        <div class="seed4j-field--label">
          <label htmlFor="folder-path" class="seed4j-input">
            Project folder
          </label>
        </div>
        <div class="seed4j-field--field">
          <input id="folder-path" class="seed4j-input-text" type="text" />
        </div>
      </div>
    </div>
    <Property description="Base java package" name="packageName" type="text" />
    <Property description="Base Project full name" name="projectName" type="text" />
    <Property description="Project short name (only letters and numbers)" name="baseName" type="text" />
    <Property description="Server port" name="serverPort" type="number" />
    <Property description="Type of line break (lf or crlf)" name="endOfLine" type="text" optional />
    <Property description="Number of spaces in indentation" name="indentSize" type="number" optional />
    <div class="seed4j-vertical-space--line">
      <input id="commit-modules" type="checkbox" />
      <label htmlFor="commit-modules" class="seed4j-modules-properties-form--commit-modules-label">
        Commit module application
      </label>
    </div>
  </div>
);

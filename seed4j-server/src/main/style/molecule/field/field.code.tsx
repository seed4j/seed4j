import { InputText } from '../../atom/input/input-text/input-text';
import { Select } from '../../atom/select/select';
import { Field } from './field';

export default function FieldCode() {
  return (
    <>
      <Field label="Field name" forId="field-name">
        <InputText id="field-name" value="Field value" />
      </Field>
      <Field label="Field optional" forId="field-optional" optional>
        <InputText id="field-optional" />
      </Field>
      <Field label="Field select name" forId="field-select-name">
        <Select />
      </Field>
    </>
  );
}

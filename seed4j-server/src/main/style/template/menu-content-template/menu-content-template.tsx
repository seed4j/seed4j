import { ButtonMain } from '../../atom/button/button-main/button-main';
import { InputText } from '../../atom/input/input-text/input-text';
import { Field } from '../../molecule/field/field';
import { SideMenu, SideMenuSlot } from '../../organism/side-menu/side-menu';
import { VerticalSpace, VerticalSpaceLine } from '../../organism/vertical-space/vertical-space';

export const MenuContentTemplate = () => (
  <div class="seed4j-menu-content-template">
    <div class="seed4j-menu-content-template--content">Content</div>
    <div class="seed4j-menu-content-template--menu">
      <SideMenu>
        <SideMenuSlot expand>
          <VerticalSpace kind="paragraph">
            <VerticalSpaceLine>
              <Field label="First">
                <InputText />
              </Field>
            </VerticalSpaceLine>
            <VerticalSpaceLine>
              <Field label="Second">
                <InputText />
              </Field>
            </VerticalSpaceLine>
          </VerticalSpace>
        </SideMenuSlot>
        <SideMenuSlot>
          <VerticalSpace kind="paragraph">
            <VerticalSpaceLine>
              <ButtonMain block>Button</ButtonMain>
            </VerticalSpaceLine>
            <VerticalSpaceLine>
              <ButtonMain block>Button</ButtonMain>
            </VerticalSpaceLine>
          </VerticalSpace>
        </SideMenuSlot>
      </SideMenu>
    </div>
  </div>
);

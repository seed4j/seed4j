import type { ComponentChildren } from 'preact';
import { Icon } from '../../atom/icon/icon';

interface ToastProps {
  type: 'success' | 'error';
  children: ComponentChildren;
}

export const Toast = ({ type, children }: ToastProps) => (
  <div class={`seed4j-toast -${type}`} role="alert">
    <div class="seed4j-toast--message">{children}</div>
    <button class="seed4j-toast--action" aria-label="Close">
      <Icon name="cancel" />
    </button>
  </div>
);

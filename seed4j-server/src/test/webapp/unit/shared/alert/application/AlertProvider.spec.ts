import { inject } from '@/injections';
import { ALERT_BUS, ALERT_LISTENER, provideForAlerts } from '@/shared/alert/application/AlertProvider';
import { describe, expect, it, vi } from 'vitest';

describe('AlertProvider', () => {
  it('should provide a listener alerted by the provided bus', () => {
    provideForAlerts();
    const spyAlerted = vi.fn();
    inject(ALERT_LISTENER).onSuccess(spyAlerted);

    inject(ALERT_BUS).success('A message');

    expect(spyAlerted).toHaveBeenCalledExactlyOnceWith('A message');
  });
});

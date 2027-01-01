import { expect, test } from '../support/Coverage';
import { fixture } from '../support/Interceptor';
import { dataSelector } from '../support/Selector';

test.describe('Network change', () => {
  test('should load the application when the network changes while the page loads', async ({ page }) => {
    await page.route('**/api/project-folders', route => route.fulfill({ body: '/tmp/seed4j/1234' }));
    await page.route('**/api/modules', route => route.fulfill(fixture('modules.json')));
    let networkChanged = false;
    await page.route('**/app/shared/alert/infrastructure/secondary/MittAlertBus.ts*', async route => {
      if (networkChanged) {
        await route.fallback();
        return;
      }

      networkChanged = true;
      await route.abort('internetdisconnected');
    });

    await page.goto('/patches');

    await expect(page.locator(dataSelector('modules-list'))).toBeVisible();
  });
});

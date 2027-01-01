import type { Page } from '@playwright/test';

import { expect, test } from '../support/Coverage';
import { fixture } from '../support/Interceptor';
import { dataSelector } from '../support/Selector';

const countRequests = async (page: Page, url: string): Promise<() => number> => {
  let requests = 0;
  await page.route(url, async route => {
    requests++;
    await route.fallback();
  });

  return () => requests;
};

test.describe('Network change', () => {
  test.beforeEach(async ({ page }) => {
    await page.route('**/api/project-folders', route => route.fulfill({ body: '/tmp/seed4j/1234' }));
    await page.route('**/api/modules', route => route.fulfill(fixture('modules.json')));
  });

  test('should load the application when the network changes while the page loads', async ({ page }) => {
    let moduleRequests = 0;
    await page.route('**/app/shared/alert/infrastructure/secondary/MittAlertBus.ts*', async route => {
      moduleRequests++;
      if (moduleRequests === 1) {
        await route.abort('internetdisconnected');
        return;
      }

      await route.fallback();
    });

    await page.goto('/patches');

    await expect(page.locator(dataSelector('modules-list'))).toBeVisible();
    expect(moduleRequests).toBe(2);
  });

  test('should not load the page again when only another site is unreachable', async ({ page }) => {
    const pageRequests = await countRequests(page, '**/patches');
    await page.route('https://fonts.googleapis.com/**', route => route.abort('internetdisconnected'));

    await page.goto('/patches');

    await expect(page.locator(dataSelector('modules-list'))).toBeVisible();
    expect(pageRequests()).toBe(1);
  });
});

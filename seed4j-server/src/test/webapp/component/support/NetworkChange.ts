import type { Page, Request } from '@playwright/test';

// Chromium aborts the requests in flight when the network interfaces of the machine change, even for localhost: on CI runners, a
// module of the application can then fail to load and the application never starts. These errors come from the machine, never
// from the application. Playwright can't simulate net::ERR_NETWORK_CHANGED: the tests use net::ERR_INTERNET_DISCONNECTED.
const NETWORK_ERRORS = new Set(['net::ERR_NETWORK_CHANGED', 'net::ERR_INTERNET_DISCONNECTED']);

// Only the requests of the application matter: another site (the fonts, for example) unreachable doesn't stop it.
const APPLICATION_ORIGIN = 'http://localhost:9000';

/**
 * Makes `page.goto` load the page again, once, when a request of the application failed because the network of the machine changed
 * while it loaded.
 * Any other failure stays a failure.
 * @param page - The page to watch.
 */
export const reloadOnNetworkChange = (page: Page): void => {
  const goto = page.goto.bind(page);

  page.goto = async (url, options) => {
    const failures: string[] = [];
    const onFailure = (request: Request): void => {
      const error = request.failure()?.errorText;
      if (error && NETWORK_ERRORS.has(error) && new URL(request.url()).origin === APPLICATION_ORIGIN) {
        failures.push(`${request.url()} (${error})`);
      }
    };

    page.on('requestfailed', onFailure);
    try {
      const response = await goto(url, options);
      if (failures.length === 0) {
        return response;
      }

      console.warn(`Loading ${url} again, the network changed while loading: ${failures.join(', ')}`);
      return await page.reload(options);
    } finally {
      page.off('requestfailed', onFailure);
    }
  };
};

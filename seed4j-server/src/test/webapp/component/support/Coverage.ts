import { type Page, test as base } from '@playwright/test';
import convert from 'ast-v8-to-istanbul';
import { randomUUID } from 'node:crypto';
import { mkdir, writeFile } from 'node:fs/promises';
import path from 'node:path';
import { pathToFileURL } from 'node:url';
import { parseAstAsync } from 'vite';

import { reloadOnNetworkChange } from './NetworkChange';

export const COMPONENT_COVERAGE_FOLDER = path.resolve(import.meta.dirname, '../../../../../target/frontend-coverage/components-tests/raw');

const WEBAPP_FOLDER = path.resolve(import.meta.dirname, '../../../../main/webapp');
const APPLICATION_URL = /^http:\/\/localhost:9000(\/app\/[^?]+)/;
const INLINE_SOURCE_MAP = /\/\/# sourceMappingURL=data:application\/json;base64,(\S+)\s*$/;

type ScriptCoverage = Awaited<ReturnType<Page['coverage']['stopJSCoverage']>>[number];

const applicationFile = (url: string): string | undefined => {
  const applicationUrl = APPLICATION_URL.exec(url);

  return applicationUrl ? path.join(WEBAPP_FOLDER, applicationUrl[1]) : undefined;
};

// Same sources as the coverage of the unit tests: the Vue SFC scripts (`X.component.ts?vue&type=script…`) count for their file
// and the templates are not covered.
const withoutQuery = (source: string): string => source.replace(/\?.*$/, '');
const isCoveredSource = (source: string): boolean => source.startsWith(WEBAPP_FOLDER) && /\.(ts|vue)$/.test(source);

// Converts the V8 coverage of a script served by Vite with ast-v8-to-istanbul, as @vitest/coverage-v8 does for the unit tests:
// nyc merges both coverages by position, so they must be mapped to the sources the same way.
const toIstanbul = async (script: ScriptCoverage, file: string) => {
  const sourceMap = INLINE_SOURCE_MAP.exec(script.source ?? '');
  if (!script.source || !sourceMap) {
    return {};
  }

  return convert({
    code: script.source,
    sourceMap: JSON.parse(Buffer.from(sourceMap[1], 'base64').toString()),
    ast: parseAstAsync(script.source),
    coverage: { url: pathToFileURL(file).href, functions: script.functions },
  });
};

// Several scripts can map to the same source (a Vue SFC and its script, for example): each script coverage is saved in its own
// file, merged by nyc with the others.
const saveCoverage = async (script: ScriptCoverage): Promise<void> => {
  const file = applicationFile(script.url);
  if (!file) {
    return;
  }

  const coverage = Object.fromEntries(
    Object.values(await toIstanbul(script, file))
      .map(fileCoverage => ({ ...fileCoverage, path: withoutQuery(fileCoverage.path) }))
      .filter(fileCoverage => isCoveredSource(fileCoverage.path))
      .map(fileCoverage => [fileCoverage.path, fileCoverage]),
  );
  await writeFile(path.join(COMPONENT_COVERAGE_FOLDER, `${randomUUID()}.json`), JSON.stringify(coverage));
};

/**
 * Playwright test saving, after each test, the V8 coverage of the application scripts collected by Chromium, and loading a page
 * again when the network of the machine changed while it loaded.
 */
export const test = base.extend<{ coverage: void }>({
  page: async ({ page }, use) => {
    reloadOnNetworkChange(page);
    await use(page);
  },
  coverage: [
    async ({ page }, use) => {
      await page.coverage.startJSCoverage({ resetOnNavigation: false });

      await use();

      const scripts = await page.coverage.stopJSCoverage();
      await mkdir(COMPONENT_COVERAGE_FOLDER, { recursive: true });
      await Promise.all(scripts.map(saveCoverage));
    },
    { auto: true },
  ],
});

export { expect } from '@playwright/test';

const { defineConfig } = require('@playwright/test');

module.exports = defineConfig({
    testDir: './tests',
    fullyParallel: false,
    workers: 1,
    reporter: [['list'], ['html', { open: 'never' }]],
    use: {
        baseURL: 'http://127.0.0.1:4173',
        headless: true,
        viewport: { width: 1280, height: 800 }
    },
    webServer: {
        command: 'npx http-server docs -p 4173 -c-1',
        url: 'http://127.0.0.1:4173',
        reuseExistingServer: false,
        timeout: 120000
    }
});

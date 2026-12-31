const pagesUrl = new URL(process.env.DOCS_PAGES_URL || 'http://localhost:3000');

module.exports = {
  title: 'ShopAPI',
  url: pagesUrl.origin,
  baseUrl: pagesUrl.pathname.replace(/\/+$/, '') + '/',
  trailingSlash: true,
  i18n: {
    defaultLocale: 'ru',
    locales: ['ru'],
  },
  presets: [
    [
      'classic',
      {
        docs: {
          routeBasePath: '/',
          sidebarPath: false,
        },
        blog: false,
      },
    ],
  ],
  themeConfig: {
    navbar: {
      title: 'ShopAPI',
    },
  },
};

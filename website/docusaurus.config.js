// @ts-check
const {themes} = require('prism-react-renderer');

/** @type {import('@docusaurus/types').Config} */
const config = {
  title: 'Cron4s',
  tagline: 'Idiomatic Cron expression parsing in Scala, Scala.js and Scala Native',
  url: 'https://alonsodomin.github.io',
  baseUrl: '/cron4s/',
  onBrokenLinks: 'throw',
  favicon: 'img/sidebar_brand.png',
  organizationName: 'alonsodomin',
  projectName: 'cron4s',

  presets: [
    [
      'classic',
      /** @type {import('@docusaurus/preset-classic').Options} */ ({
        docs: {
          path: '../docs/target/mdoc',
          routeBasePath: '/',
          sidebarPath: require.resolve('./sidebars.js'),
          editUrl: 'https://github.com/alonsodomin/cron4s/edit/master/docs/src/main/mdoc/',
        },
        blog: false,
        theme: {
          customCss: require.resolve('./src/css/custom.css'),
        },
      }),
    ],
  ],

  themeConfig:
    /** @type {import('@docusaurus/preset-classic').ThemeConfig} */ ({
      navbar: {
        title: 'Cron4s',
        logo: {alt: 'Cron4s', src: 'img/sidebar_brand.png'},
        items: [
          {type: 'docSidebar', sidebarId: 'docs', position: 'left', label: 'Docs'},
          {href: 'https://alonsodomin.github.io/cron4s/api/index.html', label: 'API', position: 'left'},
          {href: 'https://github.com/alonsodomin/cron4s', label: 'GitHub', position: 'right'},
          {href: 'https://gitter.im/alonsodomin/cron4s', label: 'Gitter', position: 'right'},
        ],
      },
      footer: {
        style: 'dark',
        links: [
          {
            title: 'Docs',
            items: [
              {label: 'Getting Started', to: '/userguide'},
              {label: 'Extensions', to: '/extensions'},
              {label: 'API', href: 'https://alonsodomin.github.io/cron4s/api/index.html'},
            ],
          },
          {
            title: 'Community',
            items: [
              {label: 'Gitter', href: 'https://gitter.im/alonsodomin/cron4s'},
              {label: 'GitHub', href: 'https://github.com/alonsodomin/cron4s'},
            ],
          },
        ],
        copyright: `Copyright © ${new Date().getFullYear()} Antonio Alonso Dominguez. Built with Docusaurus.`,
      },
      prism: {
        theme: themes.github,
        darkTheme: themes.dracula,
        additionalLanguages: ['java', 'scala'],
      },
    }),
};

module.exports = config;

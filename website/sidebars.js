/** @type {import('@docusaurus/plugin-content-docs').SidebarsConfig} */
const sidebars = {
  docs: [
    'index',
    {
      type: 'category',
      label: 'User Guide',
      items: [
        'userguide/index',
        'userguide/ast',
        {
          type: 'category',
          label: 'Working with Time',
          items: [
            'userguide/time_usage',
            'userguide/time_usage/matching',
            'userguide/time_usage/forward_backwards',
          ],
        },
        'userguide/builtin_libs',
        'userguide/custom_datetime',
      ],
    },
    {
      type: 'category',
      label: 'Extensions',
      items: [
        'extensions/index',
        'extensions/circe',
        'extensions/decline',
        'extensions/doobie',
      ],
    },
    'changelog',
    {
      type: 'category',
      label: 'Migration Guides',
      items: [
        'migration/index',
        'migration/0_4_1',
        'migration/0_4_0',
        'migration/0_3_0',
      ],
    },
  ],
};

module.exports = sidebars;

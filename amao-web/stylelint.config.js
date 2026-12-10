export default {
  extends: ['stylelint-config-standard-scss', 'stylelint-config-recommended-vue'],
  ignoreFiles: ['dist/**', 'node_modules/**'],
  rules: {
    'at-rule-no-unknown': null,
    'scss/at-rule-no-unknown': [
      true,
      {
        ignoreAtRules: [
          'theme',
          'apply',
          'custom-variant',
          'source',
          'utility',
          'variant',
          'plugin',
          'config',
          'reference',
        ],
      },
    ],
    'selector-pseudo-class-no-unknown': [true, { ignorePseudoClasses: ['deep', 'global'] }],
    'no-descending-specificity': null,
  },
}

const fs = require('fs');
const path = './src/views/403.vue';

let content = fs.readFileSync(path, 'utf8');

// Add i18n import
content = content.replace(
  "import { useRouter } from 'vue-router'",
  "import { useRouter } from 'vue-router'\nimport { useI18n } from 'vue-i18n'"
);

// Add const { t } = useI18n()
content = content.replace(
  'const router = useRouter()',
  "const { t } = useI18n()\nconst router = useRouter()"
);

const replacements = [
  ['Access denied', "{{ t('errors.forbidden.title') }}"],
  ['You do not have permission to view this page.', "{{ t('errors.forbidden.description') }}"],
  ['Go to dashboard', "{{ t('common.home') }}"],
];

replacements.forEach(([from, to]) => {
  content = content.replace(from, to);
});

fs.writeFileSync(path, content, 'utf8');
console.log('403 file i18n done');

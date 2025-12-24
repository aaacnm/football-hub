const fs = require('fs');
const path = './src/views/player/my-matches/index.vue';

let content = fs.readFileSync(path, 'utf8');

// Add i18n import
content = content.replace(
  "import { useRouter, useRoute } from 'vue-router'",
  "import { useRouter, useRoute } from 'vue-router'\nimport { useI18n } from 'vue-i18n'"
);

// Add const { t } = useI18n()
content = content.replace(
  'const route = useRoute()',
  "const { t } = useI18n()\nconst route = useRoute()"
);

const replacements = [
  // Template
  ['Registration Center', "{{ t('myMatches.title') }}"],
  ['My Match Entries', "{{ t('myMatches.title') }}"],
  ['Track your registrations, review decisions, and stay ready for kickoff.', "{{ t('myMatches.subtitle') }}"],
  ['Search Filters', "{{ t('common.search') }}"],
  ['Use filters to narrow down your entries.', "{{ t('common.search') }}"],
  ['Match title', "{{ t('myMatches.matchInfo') }}"],
  ['Enter match title', "{{ t('myMatches.matchInfo') }}"],
  ['Status', "{{ t('common.status') }}"],
  ['Select status', "{{ t('common.status') }}"],
  ['Apply date', "{{ t('myMatches.applyTime') }}"],
  ['Start date', "{{ t('myMatches.applyTime') }}"],
  ['End date', "{{ t('myMatches.applyTime') }}"],
  ['Search', "{{ t('common.search') }}"],
  ['Reset', "{{ t('common.refresh') }}"],
  ['My Matches', "{{ t('myMatches.title') }}"],
  ['total entries', "{{ t('myMatches.title') }}"],
  ['View', "{{ t('common.view') }}"],
  ['Registrations', "{{ t('myMatches.title') }}"],
  ['Match', "{{ t('myMatches.matchInfo') }}"],
  ['Team', "{{ t('myMatches.teamName') }}"],
  ['Match time', "{{ t('myMatches.matchInfo') }}"],
  ['Applied at', "{{ t('myMatches.applyTime') }}"],
  ['Actions', "{{ t('common.action') }}"],
  ['Details', "{{ t('common.detail') }}"],
  ['No registrations found', "{{ t('myMatches.messages.noRegistrations') }}"],
  // Script statCards
  ["{ label: 'Total entries'", "{ label: t('myMatches.title')"],
  ["{ label: 'Pending'", "{ label: t('myMatches.statusOptions.pending')"],
  ["{ label: 'Approved'", "{ label: t('myMatches.statusOptions.approved')"],
  ["{ label: 'Rejected'", "{ label: t('myMatches.statusOptions.rejected')"],
  ["{ label: 'Canceled'", "{ label: t('matches.statusOptions.cancelled')"],
  // Script getStatusText
  ["ElMessage.error('Failed to load registrations.')", "ElMessage.error(t('messages.operationFailed'))"],
];

replacements.forEach(([from, to]) => {
  content = content.replace(from, to);
});

// Fix getStatusText function
content = content.replace(
  `const getStatusText = (status) => {
  const textMap = {
    0: 'Pending',
    1: 'Approved',
    2: 'Rejected',
    3: 'Canceled'
  }
  return textMap[status] || 'Unknown'
}`,
  `const getStatusText = (status) => {
  const statusKey = ['pending', 'approved', 'rejected', 'cancelled'][status] || 'pending'
  return t(\`myMatches.statusOptions.\${statusKey}\`)
}`
);

// Fix placeholder bindings
content = content.replace('placeholder="Enter match title"', ':placeholder="t(\'myMatches.matchInfo\')"');
content = content.replace('placeholder="Select status"', ':placeholder="t(\'common.status\')"');

// Fix label bindings
content = content.replace('label="Match title"', ':label="t(\'myMatches.matchInfo\')"');
content = content.replace('label="Status"', ':label="t(\'common.status\')"');
content = content.replace('label="Apply date"', ':label="t(\'myMatches.applyTime\')"');

// Fix option labels
content = content.replace('label="Pending"', ':label="t(\'myMatches.statusOptions.pending\')"');
content = content.replace('label="Approved"', ':label="t(\'myMatches.statusOptions.approved\')"');
content = content.replace('label="Rejected"', ':label="t(\'myMatches.statusOptions.rejected\')"');
content = content.replace('label="Canceled"', ':label="t(\'matches.statusOptions.cancelled\')"');

// Fix date picker placeholders
content = content.replace('start-placeholder="Start date"', ':start-placeholder="t(\'myMatches.applyTime\')"');
content = content.replace('end-placeholder="End date"', ':end-placeholder="t(\'myMatches.applyTime\')"');

// Fix el-table-column labels
content = content.replace('label="Match"', ':label="t(\'myMatches.matchInfo\')"');
content = content.replace('label="Team"', ':label="t(\'myMatches.teamName\')"');
content = content.replace('label="Match time"', ':label="t(\'myMatches.matchInfo\')"');
content = content.replace('label="Applied at"', ':label="t(\'myMatches.applyTime\')"');

// Fix select options
content = content.replace('label="Registrations"', ':label="t(\'myMatches.title\')"');
content = content.replace('label="My Matches"', ':label="t(\'myMatches.title\')"');

fs.writeFileSync(path, content, 'utf8');
console.log('My matches file i18n done');

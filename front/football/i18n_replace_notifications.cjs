const fs = require('fs');
const path = './src/views/player/notifications/index.vue';

let content = fs.readFileSync(path, 'utf8');

// Add i18n import
content = content.replace(
  "import { ref } from 'vue'",
  "import { ref } from 'vue'\nimport { useI18n } from 'vue-i18n'"
);

// Add const { t } = useI18n()
content = content.replace(
  'const loading = ref(false)',
  "const { t } = useI18n()\nconst loading = ref(false)"
);

const replacements = [
  // Template
  ['Player Inbox', "{{ t('notifications.title') }}"],
  ['Notifications', "{{ t('notifications.title') }}"],
  ['Stay on top of match approvals and upcoming kickoffs.', "{{ t('notifications.subtitle') }}"],
  ['Refresh feed', "{{ t('common.refresh') }}"],
  ['Registrations', "{{ t('myMatches.title') }}"],
  ['Awaiting or finalized decisions', "{{ t('notifications.subtitle') }}"],
  ['Upcoming matches', "{{ t('matches.title') }}"],
  ['Starting in the next 24 hours', "{{ t('matches.title') }}"],
  ['Registration status', "{{ t('notifications.title') }}"],
  ['Team invitations', "{{ t('notifications.types.teamInvite') }}"],
  ['Upcoming matches (24h)', "{{ t('matches.title') }}"],
  ['No registrations yet.', "{{ t('notifications.empty') }}"],
  ['No invitations yet.', "{{ t('notifications.empty') }}"],
  ['No upcoming matches.', "{{ t('notifications.empty') }}"],
  // Table columns
  ['label="Match"', ':label="t(\'myMatches.matchInfo\')"'],
  ['label="Status"', ':label="t(\'common.status\')"'],
  ['label="Applied"', ':label="t(\'myMatches.applyTime\')"'],
  ['label="Team"', ':label="t(\'teams.title\')"'],
  ['label="Captain"', ':label="t(\'teamDetail.captain\')"'],
  ['label="Message"', ':label="t(\'common.description\')"'],
  ['label="Sent"', ':label="t(\'notifications.title\')"'],
  ['label="Start time"', ':label="t(\'matches.matchTime\')"'],
  ['label="Location"', ':label="t(\'matches.location\')"'],
  ['label="Actions"', ':label="t(\'common.action\')"'],
  // Buttons
  ['Accept', "{{ t('common.confirm') }}"],
  ['Decline', "{{ t('common.cancel') }}"],
];

replacements.forEach(([from, to]) => {
  content = content.replace(from, to);
});

// Fix getStatusText function
content = content.replace(
  `const getStatusText = (status) => {
  if (status === 1) return 'Approved'
  if (status === 2) return 'Rejected'
  return 'Pending'
}`,
  `const getStatusText = (status) => {
  const statusKey = ['pending', 'approved', 'rejected'][status] || 'pending'
  return t(\`myMatches.statusOptions.\${statusKey}\`)
}`
);

// Fix getInviteStatusText function
content = content.replace(
  `const getInviteStatusText = (status) => {
  if (status === 1) return 'Accepted'
  if (status === 2) return 'Declined'
  return 'Pending'
}`,
  `const getInviteStatusText = (status) => {
  if (status === 1) return t('common.confirm')
  if (status === 2) return t('common.cancel')
  return t('myMatches.statusOptions.pending')
}`
);

// Fix script messages
content = content.replace(
  "ElMessage.error(error.message || 'Failed to load notifications.')",
  "ElMessage.error(error.message || t('messages.operationFailed'))"
);
content = content.replace(
  "ElMessage.success(status === 1 ? 'Invitation accepted.' : 'Invitation declined.')",
  "ElMessage.success(status === 1 ? t('common.confirm') : t('common.cancel'))"
);
content = content.replace(
  "ElMessage.error(error.message || 'Failed to respond to invitation.')",
  "ElMessage.error(error.message || t('messages.operationFailed'))"
);

fs.writeFileSync(path, content, 'utf8');
console.log('Notifications file i18n done');

const fs = require('fs');
const path = './src/views/player/matches/index.vue';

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
  ['Match Registration', "{{ t('matches.title') }}"],
  ['Scan the fixture board and lock in your team spot.', "{{ t('matches.subtitle') }}"],
  ['Refresh Fixtures', "{{ t('common.refresh') }}"],
  ['My Registrations', "{{ t('myMatches.title') }}"],
  ['Search Filters', "{{ t('common.search') }}"],
  ['Fixture Summary', "{{ t('matches.title') }}"],
  ['Total Matches', "{{ t('matches.title') }}"],
  ['Open for Registration', "{{ t('matches.statusOptions.open') }}"],
  ['My Teams', "{{ t('dashboard.player.myTeams') }}"],
  ['Review My Matches', "{{ t('myMatches.title') }}"],
  ['Match Board', "{{ t('matches.title') }}"],
  ['Match', "{{ t('matches.matchTitle') }}"],
  ['Location', "{{ t('matches.location') }}"],
  ['Kickoff', "{{ t('matches.matchTime') }}"],
  ['Slots', "{{ t('matches.maxTeams') }}"],
  ['Taken', "{{ t('matches.registeredTeams') }}"],
  ['Status', "{{ t('common.status') }}"],
  ['Actions', "{{ t('common.action') }}"],
  ['Register', "{{ t('matches.register') }}"],
  ['Details', "{{ t('common.detail') }}"],
  ['No available matches', "{{ t('matches.messages.noData') }}"],
  ['Register Match', "{{ t('matches.confirmRegister') }}"],
  ['Select team', "{{ t('matches.selectTeam') }}"],
  ['Optional remark', "{{ t('common.description') }}"],
  ['Cancel', "{{ t('common.cancel') }}"],
  ['Submit', "{{ t('common.submit') }}"],
  ['Open', "{{ t('matches.statusOptions.open') }}"],
  ['Closed', "{{ t('matches.statusOptions.closed') }}"],
  ['Ongoing', "{{ t('matches.statusOptions.ongoing') }}"],
  ['Finished', "{{ t('matches.statusOptions.finished') }}"],
  ['Canceled', "{{ t('matches.statusOptions.cancelled') }}"],
  ['Registered', "{{ t('myMatches.statusOptions.approved') }}"],
  ['Unknown', "{{ t('common.noData') }}"],
  // Placeholders
  ['placeholder="Match title"', ':placeholder="t(\'matches.matchTitle\')"'],
  ['placeholder="City or venue"', ':placeholder="t(\'matches.location\')"'],
  ['placeholder="Status"', ':placeholder="t(\'common.status\')"'],
  // Labels
  ['label="Title"', 'label="{{ t(\'matches.matchTitle\') }}"'],
  ['label="Location"', 'label="{{ t(\'matches.location\') }}"'],
  ['label="Status"', 'label="{{ t(\'common.status\') }}"'],
  ['label="Team"', 'label="{{ t(\'teams.title\') }}"'],
  ['label="Remark"', 'label="{{ t(\'common.description\') }}"'],
  ['label="Match"', 'label="{{ t(\'matches.title\') }}"'],
  ['label="Kickoff"', 'label="{{ t(\'matches.matchTime\') }}"'],
  // Validation messages
  ["message: 'Please select a team.'", "message: t('matches.messages.noAvailableTeams')"],
  // Script messages
  ["ElMessage.error('Failed to load matches.')", "ElMessage.error(t('messages.operationFailed'))"],
  ["ElMessage.info('All your teams are already registered for this match.')", "ElMessage.info(t('matches.messages.matchFull'))"],
  ["ElMessage.success('Registration submitted and pending review.')", "ElMessage.success(t('matches.messages.registerSuccess'))"],
  ["ElMessage.error(error.message || 'Registration failed.')", "ElMessage.error(error.message || t('matches.messages.registerFailed'))"],
  ["ElMessage.error('Failed to load teams.')", "ElMessage.error(t('messages.operationFailed'))"],
];

replacements.forEach(([from, to]) => {
  content = content.replace(from, to);
});

// Fix getStatusText function to use t()
content = content.replace(
  `const getStatusText = (status) => {
  const textMap = {
    0: 'Open',
    1: 'Closed',
    2: 'Ongoing',
    3: 'Finished',
    4: 'Canceled'
  }
  return textMap[status] || 'Unknown'
}`,
  `const getStatusText = (status) => {
  const statusKey = ['open', 'closed', 'ongoing', 'finished', 'cancelled'][status] || 'open'
  return t(\`matches.statusOptions.\${statusKey}\`)
}`
);

fs.writeFileSync(path, content, 'utf8');
console.log('Matches file i18n done');

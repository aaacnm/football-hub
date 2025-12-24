const fs = require('fs');

// Process team-browser
const teamBrowserPath = './src/views/player/team-browser/index.vue';
let content = fs.readFileSync(teamBrowserPath, 'utf8');

content = content.replace(
  "import { useRouter } from 'vue-router'",
  "import { useRouter } from 'vue-router'\nimport { useI18n } from 'vue-i18n'"
);
content = content.replace(
  'const router = useRouter()',
  "const { t } = useI18n()\nconst router = useRouter()"
);

const teamBrowserReplacements = [
  ['Explore Clubs', "{{ t('teamBrowser.title') }}"],
  ['Team Browser', "{{ t('teamBrowser.title') }}"],
  ['Search verified teams and request a spot in the lineup.', "{{ t('teamBrowser.subtitle') }}"],
  ['Team search', "{{ t('common.search') }}"],
  ['Only verified teams are listed.', "{{ t('teamBrowser.title') }}"],
  ['Team name', "{{ t('teamBrowser.teamName') }}"],
  ['Search by team name', "{{ t('teamBrowser.teamName') }}"],
  ['Verified teams', "{{ t('teamBrowser.title') }}"],
  ['teams available', "{{ t('teamBrowser.title') }}"],
  ['Verified', "{{ t('common.confirm') }}"],
  ['No verified teams available', "{{ t('teamBrowser.messages.noTeams') }}"],
  ['label="Team"', ':label="t(\'teamBrowser.teamName\')"'],
  ['label="About"', ':label="t(\'teamBrowser.description\')"'],
  ['label="Captain"', ':label="t(\'teamBrowser.captain\')"'],
  ['label="Roster"', ':label="t(\'teamBrowser.memberCount\')"'],
  ['label="Created"', ':label="t(\'teamDetail.joinDate\')"'],
  ['label="My status"', ':label="t(\'common.status\')"'],
  ['label="Actions"', ':label="t(\'common.action\')"'],
  ['View detail', "{{ t('common.detail') }}"],
  ['Not joined', "{{ t('teamBrowser.messages.noTeams') }}"],
];

teamBrowserReplacements.forEach(([from, to]) => {
  content = content.replace(from, to);
});

content = content.replace('placeholder="Search by team name"', ':placeholder="t(\'teamBrowser.teamName\')"');
content = content.replace('empty-text="No verified teams available"', ':empty-text="t(\'teamBrowser.messages.noTeams\')"');

fs.writeFileSync(teamBrowserPath, content, 'utf8');
console.log('team-browser done');

// Process team-apply
const teamApplyPath = './src/views/player/team-apply/index.vue';
content = fs.readFileSync(teamApplyPath, 'utf8');

content = content.replace(
  "import { useRouter } from 'vue-router'",
  "import { useRouter } from 'vue-router'\nimport { useI18n } from 'vue-i18n'"
);
content = content.replace(
  'const router = useRouter()',
  "const { t } = useI18n()\nconst router = useRouter()"
);

const teamApplyReplacements = [
  ['Club Creation', "{{ t('teamApply.title') }}"],
  ['Apply to Create a Team', "{{ t('teamApply.title') }}"],
  ['Submit your club details and wait for admin review before launch.', "{{ t('teamApply.subtitle') }}"],
  ['Complete the form', "{{ t('common.submit') }}"],
  ['Wait for review', "{{ t('teamApply.messages.pendingApproval') }}"],
  ['Start recruiting', "{{ t('teams.title') }}"],
  ['Team application', "{{ t('teamApply.title') }}"],
  ['Tell us who you are and what you stand for.', "{{ t('teamApply.description') }}"],
];

teamApplyReplacements.forEach(([from, to]) => {
  content = content.replace(from, to);
});

fs.writeFileSync(teamApplyPath, content, 'utf8');
console.log('team-apply done');

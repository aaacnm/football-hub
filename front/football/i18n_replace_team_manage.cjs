const fs = require('fs');

const path = './src/views/player/team-manage/index.vue';
let content = fs.readFileSync(path, 'utf8');

content = content.replace(
  "import { ref, computed, onMounted } from 'vue'",
  "import { ref, computed, onMounted } from 'vue'\nimport { useI18n } from 'vue-i18n'"
);
content = content.replace(
  'const route = useRoute()',
  "const { t } = useI18n()\nconst route = useRoute()"
);

const replacements = [
  ['Team Command', "{{ t('teamManage.title') }}"],
  ['No description yet.', "{{ t('common.description') }}"],
  ['Created:', "{{ t('teamDetail.joinDate') }}:"],
  ['Members:', "{{ t('teamDetail.members') }}:"],
  ['Edit team', "{{ t('teamDetail.actions.edit') }}"],
  ['Invite player', "{{ t('teamManage.actions.invite') }}"],
  ['Team not found or failed to load', "{{ t('teamDetail.messages.notFound') }}"],
  ['Go back', "{{ t('common.back') }}"],
  ['Team overview', "{{ t('teamManage.teamInfo') }}"],
  ['Team name', "{{ t('teamBrowser.teamName') }}"],
  ['Summary', "{{ t('common.description') }}"],
  ['Members', "{{ t('teamDetail.members') }}"],
  ['Captain', "{{ t('teamDetail.captain') }}"],
  ['Remove', "{{ t('common.delete') }}"],
  ['label="Name"', ':label="t(\'teamDetail.playerName\')"'],
  ['label="Role"', ':label="t(\'teamDetail.role\')"'],
  ['label="Position"', ':label="t(\'teamDetail.position\')"'],
  ['label="Jersey"', ':label="t(\'teamDetail.jerseyNumber\')"'],
  ['label="Joined"', ':label="t(\'teamDetail.joinDate\')"'],
  ['label="Actions"', ':label="t(\'common.action\')"'],
  ['label="Team name"', ':label="t(\'teamBrowser.teamName\')"'],
  ['label="Summary"', ':label="t(\'common.description\')"'],
  ['label="Created"', ':label="t(\'teamDetail.joinDate\')"'],
  ['label="Members"', ':label="t(\'teamDetail.members\')"'],
];

replacements.forEach(([from, to]) => {
  content = content.replace(from, to);
});

fs.writeFileSync(path, content, 'utf8');
console.log('team-manage done');

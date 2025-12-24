const fs = require('fs');

// Helper function to process file
function processFile(path, importLine, initLine, replacements, placeholderFixes = [], labelFixes = []) {
  if (!fs.existsSync(path)) {
    console.log('File not found:', path);
    return;
  }
  
  let content = fs.readFileSync(path, 'utf8');
  
  // Add i18n import
  content = content.replace(importLine[0], importLine[1]);
  
  // Add const { t } = useI18n()
  content = content.replace(initLine[0], initLine[1]);
  
  // Apply replacements
  replacements.forEach(([from, to]) => {
    content = content.replace(from, to);
  });
  
  // Fix placeholders
  placeholderFixes.forEach(([from, to]) => {
    content = content.replace(from, to);
  });
  
  // Fix labels
  labelFixes.forEach(([from, to]) => {
    content = content.replace(from, to);
  });
  
  fs.writeFileSync(path, content, 'utf8');
  console.log('Done:', path);
}

// Process apply-admin
processFile(
  './src/views/apply-admin/index.vue',
  ["import { ref, reactive } from 'vue'", "import { ref, reactive } from 'vue'\nimport { useI18n } from 'vue-i18n'"],
  ['const submitting = ref(false)', "const { t } = useI18n()\nconst submitting = ref(false)"],
  [
    ['Referee Track', "{{ t('applyAdmin.title') }}"],
    ['Admin Application', "{{ t('applyAdmin.title') }}"],
    ['Apply for elevated permissions to manage matches and safeguard the league.', "{{ t('applyAdmin.subtitle') }}"],
    ['Application form', "{{ t('applyAdmin.title') }}"],
    ['Reason', "{{ t('applyAdmin.reason') }}"],
    ['Description', "{{ t('applyAdmin.description') }}"],
    ['Experience', "{{ t('applyAdmin.experience') }}"],
    ['Contact', "{{ t('profile.mobile') }}"],
    ['Expected permissions', "{{ t('applyAdmin.title') }}"],
    ['Agreement', "{{ t('applyAdmin.title') }}"],
    ['I will follow platform rules and use admin permissions responsibly.', "{{ t('applyAdmin.messages.hasPendingApplication') }}"],
    ['Submit application', "{{ t('applyAdmin.submit') }}"],
    ['Cancel', "{{ t('common.cancel') }}"],
    ['Explain why you should become an admin', "{{ t('applyAdmin.description') }}"],
    ['Describe your football organization or management experience', "{{ t('applyAdmin.experience') }}"],
    ['Phone or email', "{{ t('profile.mobile') }}"],
    ['label="Reason"', ':label="t(\'applyAdmin.reason\')"'],
    ['label="Description"', ':label="t(\'applyAdmin.description\')"'],
    ['label="Experience"', ':label="t(\'applyAdmin.experience\')"'],
    ['label="Contact"', ':label="t(\'profile.mobile\')"'],
  ],
  [
    ['placeholder="Explain why you should become an admin"', ':placeholder="t(\'applyAdmin.description\')"'],
    ['placeholder="Describe your football organization or management experience"', ':placeholder="t(\'applyAdmin.experience\')"'],
    ['placeholder="Phone or email"', ':placeholder="t(\'profile.mobile\')"'],
  ]
);

// Process team-detail
processFile(
  './src/views/player/team-detail/index.vue',
  ["import { ref, computed, onMounted } from 'vue'", "import { ref, computed, onMounted } from 'vue'\nimport { useI18n } from 'vue-i18n'"],
  ['const route = useRoute()', "const { t } = useI18n()\nconst route = useRoute()"],
  [
    ['Team HQ', "{{ t('teamDetail.title') }}"],
    ['No team description yet.', "{{ t('common.description') }}"],
    ['Active', "{{ t('teams.statusOptions.active') }}"],
    ['Dissolved', "{{ t('teams.statusOptions.inactive') }}"],
    ['Captain:', "{{ t('teamDetail.captain') }}"],
    ['Created:', "{{ t('teamDetail.joinDate') }}"],
    ['Edit team', "{{ t('teamDetail.actions.edit') }}"],
    ['Manage roster', "{{ t('teamManage.title') }}"],
    ['Total members', "{{ t('teamDetail.memberCount') }}"],
    ['Vice captains', "{{ t('teamDetail.captain') }}"],
    ['Roster status', "{{ t('common.status') }}"],
    ['Roster', "{{ t('teamDetail.members') }}"],
    ['players listed', "{{ t('teamDetail.members') }}"],
    ['Manage team', "{{ t('teamManage.title') }}"],
    ['No members yet', "{{ t('teamDetail.messages.notFound') }}"],
    ['label="Name"', ':label="t(\'teamDetail.playerName\')"'],
    ['label="Role"', ':label="t(\'teamDetail.role\')"'],
    ['label="Position"', ':label="t(\'teamDetail.position\')"'],
    ['label="Jersey"', ':label="t(\'teamDetail.jerseyNumber\')"'],
    ['label="Joined"', ':label="t(\'teamDetail.joinDate\')"'],
  ]
);

// Process match-detail
processFile(
  './src/views/match/detail/index.vue',
  ["import { ref } from 'vue'", "import { ref } from 'vue'\nimport { useI18n } from 'vue-i18n'"],
  ['const router = useRouter()', "const { t } = useI18n()\nconst router = useRouter()"],
  [
    ['Match Center', "{{ t('matches.title') }}"],
    ['Match Detail', "{{ t('matches.matchTitle') }}"],
    ['Match information and registered teams.', "{{ t('matches.title') }}"],
    ['Back', "{{ t('common.back') }}"],
    ['Registered teams', "{{ t('matches.registeredTeams') }}"],
    ['Max teams', "{{ t('matches.maxTeams') }}"],
    ['Status', "{{ t('common.status') }}"],
    ['Match info', "{{ t('matches.matchTitle') }}"],
    ['Description', "{{ t('common.description') }}"],
    ['Teams', "{{ t('teams.title') }}"],
    ['No teams registered yet.', "{{ t('matches.messages.noData') }}"],
    ['label="Team"', ':label="t(\'teams.title\')"'],
    ['label="Description"', ':label="t(\'common.description\')"'],
  ]
);

console.log('All remaining files processed');

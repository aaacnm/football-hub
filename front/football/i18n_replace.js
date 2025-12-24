const fs = require('fs');
const path = './src/views/player/dashboard/index.vue';

let content = fs.readFileSync(path, 'utf8');

const replacements = [
  ['Player Dashboard', "{{ t('dashboard.player.title') }}"],
  ['Explore Matches', "{{ t('dashboard.player.exploreMatches') }}"],
  ['Manage Teams', "{{ t('dashboard.player.manageTeams') }}"],
  ['Active Player', "{{ t('dashboard.player.activePlayer') }}"],
  ['My Teams</div>', "{{ t('dashboard.player.myTeams') }}</div>"],
  ['Open Matches</div>', "{{ t('dashboard.player.openMatches') }}</div>"],
  ['Form Status', "{{ t('dashboard.player.formStatus') }}"],
  ['Match Signups', "{{ t('dashboard.player.matchSignups') }}"],
  ['Browse open fixtures and register your squad.', "{{ t('dashboard.player.matchSignupsDesc') }}"],
  ['Open</el-button>', "{{ t('dashboard.player.open') }}</el-button>"],
  ['My Registrations', "{{ t('dashboard.player.myRegistrations') }}"],
  ['Track approvals and review statuses.', "{{ t('dashboard.player.myRegistrationsDesc') }}"],
  ['Review</el-button>', "{{ t('dashboard.player.review') }}</el-button>"],
  ['Team Base', "{{ t('dashboard.player.teamBase') }}"],
  ['Manage rosters, invitations, and roles.', "{{ t('dashboard.player.teamBaseDesc') }}"],
  ['Manage</el-button>', "{{ t('dashboard.player.manage') }}</el-button>"],
  ['Create a Team', "{{ t('dashboard.player.createTeam') }}"],
  ['Submit a new team for admin approval.', "{{ t('dashboard.player.createTeamDesc') }}"],
  ['Apply</el-button>', "{{ t('dashboard.player.apply') }}</el-button>"],
  ['<span>My Teams</span>', "<span>{{ t('dashboard.player.myTeams') }}</span>"],
  ['View all', "{{ t('dashboard.player.viewAll') }}"],
  ['No description yet.', "t('common.description')"],
  [' players', " {{ t('dashboard.player.players') }}"],
  ['Captain:', "{{ t('dashboard.player.captain') }}"],
  ["'Active'", "t('teams.statusOptions.active')"],
  ["'Inactive'", "t('teams.statusOptions.inactive')"],
  ['No teams yet.', "t('dashboard.player.noTeams')"],
  ['<span>Open Matches</span>', "<span>{{ t('dashboard.player.openMatches') }}</span>"],
  ['Browse</el-button>', "{{ t('dashboard.player.browse') }}</el-button>"],
  ['Register', "{{ t('matches.register') }}"],
  ['No open matches right now.', "t('dashboard.player.noMatches')"],
  ["ElMessage.error('Match ID is missing.')", "ElMessage.error(t('messages.error'))"],
  ["ElMessage.error('Failed to load dashboard data.')", "ElMessage.error(t('messages.operationFailed'))"],
];

replacements.forEach(([from, to]) => {
  content = content.replace(from, to);
});

fs.writeFileSync(path, content, 'utf8');
console.log('Done');

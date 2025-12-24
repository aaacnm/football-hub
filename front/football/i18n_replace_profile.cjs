const fs = require('fs');

// Process profile
const profilePath = './src/views/profile/index.vue';
let content = fs.readFileSync(profilePath, 'utf8');

content = content.replace(
  "import { useUserStore } from '@/stores/user'",
  "import { useUserStore } from '@/stores/user'\nimport { useI18n } from 'vue-i18n'"
);
content = content.replace(
  'const userStore = useUserStore()',
  "const { t } = useI18n()\nconst userStore = useUserStore()"
);

const profileReplacements = [
  ['Player Profile', "{{ t('profile.title') }}"],
  ['Profile Center', "{{ t('profile.title') }}"],
  ['Update your identity, contact details, and security settings.', "{{ t('profile.subtitle') }}"],
  ['Change password', "{{ t('profile.changePassword.title') }}"],
  ['Upload', "{{ t('common.submit') }}"],
  ['Administrator', "{{ t('profile.role') }}"],
  ['Player', "{{ t('profile.role') }}"],
  ['Quick actions', "{{ t('profile.actions.updateProfile') }}"],
  ['Save profile', "{{ t('profile.actions.updateProfile') }}"],
  ['Update password', "{{ t('profile.actions.changePassword') }}"],
  ['Profile details', "{{ t('profile.title') }}"],
  ['Username', "{{ t('profile.username') }}"],
  ['Display name', "{{ t('profile.nickname') }}"],
  ['Mobile', "{{ t('profile.mobile') }}"],
  ['Save changes', "{{ t('profile.actions.updateProfile') }}"],
  ['Current password', "{{ t('profile.changePassword.oldPassword') }}"],
  ['New password', "{{ t('profile.changePassword.newPassword') }}"],
  ['Confirm password', "{{ t('profile.changePassword.confirmPassword') }}"],
  ['Cancel', "{{ t('common.cancel') }}"],
  ['Update password', "{{ t('profile.actions.changePassword') }}"],
];

profileReplacements.forEach(([from, to]) => {
  content = content.replace(from, to);
});

// Fix placeholders
content = content.replace('placeholder="Enter current password"', ':placeholder="t(\'profile.changePassword.oldPassword\')"');
content = content.replace('placeholder="Enter new password"', ':placeholder="t(\'profile.changePassword.newPassword\')"');
content = content.replace('placeholder="Re-enter new password"', ':placeholder="t(\'profile.changePassword.confirmPassword\')"');

// Fix labels
content = content.replace('label="Username"', ':label="t(\'profile.username\')"');
content = content.replace('label="Display name"', ':label="t(\'profile.nickname\')"');
content = content.replace('label="Mobile"', ':label="t(\'profile.mobile\')"');
content = content.replace('label="Current password"', ':label="t(\'profile.changePassword.oldPassword\')"');
content = content.replace('label="New password"', ':label="t(\'profile.changePassword.newPassword\')"');
content = content.replace('label="Confirm password"', ':label="t(\'profile.changePassword.confirmPassword\')"');

fs.writeFileSync(profilePath, content, 'utf8');
console.log('profile done');

// English Language Pack
export default {
  // Common
  common: {
    home: 'Home',
    logout: 'Logout',
    confirm: 'Confirm',
    cancel: 'Cancel',
    save: 'Save',
    delete: 'Delete',
    edit: 'Edit',
    view: 'View',
    create: 'Create',
    submit: 'Submit',
    search: 'Search',
    loading: 'Loading...',
    noData: 'No data',
    back: 'Back',
    next: 'Next',
    close: 'Close',
    refresh: 'Refresh',
    select: 'Select',
    all: 'All',
    yes: 'Yes',
    no: 'No',
    status: 'Status',
    action: 'Action',
    operations: 'Operations',
    detail: 'Detail',
    description: 'Description',
    reset: 'Reset',
    start: 'Start',
    end: 'End',
    unknown: 'Unknown',
    notSet: 'Not set',
    noSummary: 'No description',
    to: 'to'
  },

  // App
  app: {
    name: 'Football Hub',
    slogan: 'Match registrations, team tools, and admin workflows in one place.'
  },

  // Login
  login: {
    title: 'Sign In',
    subtitle: 'Access your dashboard and match flow.',
    username: 'Username',
    password: 'Password',
    captcha: 'Enter captcha',
    signInBtn: 'Sign In',
    signingIn: 'Signing in...',
    noAccount: 'New here?',
    createAccount: 'Create an account',
    features: {
      smartRegistrations: {
        title: 'Smart Registrations',
        desc: 'Track team signups and match slots in real time.'
      },
      teamOperations: {
        title: 'Team Operations',
        desc: 'Manage squads, invitations, and approvals with ease.'
      },
      adminOversight: {
        title: 'Admin Oversight',
        desc: 'Review requests, monitor matches, and keep order.'
      }
    },
    validation: {
      usernameRequired: 'Please enter your username',
      usernameLength: 'Username length must be 3-20 characters',
      passwordRequired: 'Please enter your password',
      passwordLength: 'Password length must be 4-20 characters',
      captchaRequired: 'Please enter the captcha',
      captchaIncorrect: 'Captcha is incorrect.'
    },
    messages: {
      welcomeBack: 'Welcome back!',
      loginFailed: 'Login failed, please check your credentials.'
    }
  },

  // Register
  register: {
    title: 'Create Account',
    subtitle: 'Join Football Hub and start your journey.',
    username: 'Username',
    password: 'Password',
    confirmPassword: 'Confirm Password',
    nickname: 'Nickname',
    mobile: 'Mobile',
    registerBtn: 'Register',
    registering: 'Registering...',
    hasAccount: 'Already have an account?',
    signIn: 'Sign in',
    validation: {
      usernameRequired: 'Please enter your username',
      usernameLength: 'Username length must be 3-20 characters',
      usernameLettersOnly: 'Only letters, numbers, and underscores allowed',
      passwordRequired: 'Please enter your password',
      passwordLength: 'Password length must be 4-20 characters',
      confirmPasswordRequired: 'Please confirm your password',
      passwordMismatch: 'Passwords do not match',
      nicknameRequired: 'Please enter your full name',
      nicknameLength: 'Full name length must be 2-20 characters',
      mobileRequired: 'Please enter your mobile',
      mobileFormat: 'Please enter a valid mobile number'
    },
    messages: {
      registerSuccess: 'Account created. Please sign in.',
      registerFailed: 'Registration failed'
    },
    metrics: {
      teamCreation: 'Team Creation',
      teamCreationDesc: 'Launch your squad with a custom identity.',
      matchAlerts: 'Match Alerts',
      matchAlertsDesc: 'Stay on top of approvals and kick-off times.',
      playerGrowth: 'Player Growth',
      playerGrowthDesc: 'Track your activity across competitions.'
    }
  },

  // Menu
  menu: {
    playerHome: 'Player Home',
    adminHome: 'Admin Home',
    notifications: 'Notifications',
    matches: 'Matches',
    matchSignup: 'Match Signup',
    myMatches: 'My Matches',
    teams: 'Teams',
    myTeams: 'My Teams',
    createTeam: 'Create Team',
    browseTeams: 'Browse Teams',
    account: 'Account',
    profile: 'Profile',
    applyAdmin: 'Apply Admin',
    manageMatches: 'Manage Matches',
    matchReviews: 'Match Reviews',
    teamReviews: 'Team Reviews',
    users: 'Users',
    userManagement: 'User Management',
    adminReviews: 'Admin Reviews'
  },

  // Navbar
  navbar: {
    logoutConfirm: 'Are you sure you want to log out?',
    logoutTitle: 'Confirm logout',
    logoutBtn: 'Log out',
    profile: 'Profile',
    changePassword: 'Change Password',
    loggedOut: 'Logged out'
  },

  // Dashboard
  dashboard: {
    player: {
      title: 'Player Dashboard',
      welcome: 'Welcome back, {name}',
      exploreMatches: 'Explore Matches',
      manageTeams: 'Manage Teams',
      myTeams: 'My Teams',
      openMatches: 'Open Matches',
      formStatus: 'Form Status',
      formStatusValue: 'Elite',
      matchSignups: 'Match Signups',
      matchSignupsDesc: 'Browse open fixtures and register your squad.',
      open: 'Open',
      myRegistrations: 'My Registrations',
      myRegistrationsDesc: 'Track approvals and review statuses.',
      review: 'Review',
      teamBase: 'Team Base',
      teamBaseDesc: 'Manage rosters, invitations, and roles.',
      manage: 'Manage',
      createTeam: 'Create a Team',
      createTeamDesc: 'Submit a new team for admin approval.',
      apply: 'Apply',
      viewAll: 'View all',
      browse: 'Browse',
      noTeams: 'No teams yet.',
      noMatches: 'No open matches right now.',
      activePlayer: 'Active Player',
      players: 'players',
      captain: 'Captain'
    },
    admin: {
      title: 'Admin Dashboard',
      welcome: 'Welcome back, {name}',
      totalUsers: 'Total Users',
      totalTeams: 'Total Teams',
      totalMatches: 'Total Matches',
      pendingApplications: 'Pending Applications',
      manageUsers: 'Manage Users',
      manageTeams: 'Manage Teams',
      manageMatches: 'Manage Matches',
      reviewApplications: 'Review Applications',
      eyebrow: 'Match Control',
      overview: 'Broadcast desk overview - {time}',
      quickActions: 'Quick actions',
      pendingApprovals: 'Pending approvals',
      latestMatches: 'Latest matches',
      viewAll: 'View all',
      actions: {
        manageMatches: 'Manage matches',
        createMatch: 'Create match',
        reviewRequests: 'Review requests',
        userControl: 'User control',
        approve: 'Approve',
        reject: 'Reject'
      },
      empty: {
        pendingApprovals: 'No pending approvals'
      },
      confirm: {
        approveTitle: 'Approve application',
        rejectTitle: 'Reject application',
        approve: 'Approve "{team}" for "{match}"?',
        reject: 'Reject "{team}" for "{match}"?'
      },
      messages: {
        approveSuccess: 'Application approved.',
        rejectSuccess: 'Application rejected.',
        loadFailed: 'Failed to load dashboard data.'
      }
    }
  },

  // Matches
  matches: {
    title: 'Match Signup',
    subtitle: 'Browse and register for upcoming matches',
    matchTitle: 'Match Title',
    matchTime: 'Match Time',
    timeRange: 'Match time range',
    location: 'Location',
    maxTeams: 'Max Teams',
    registeredTeams: 'Registered Teams',
    status: 'Status',
    statusOptions: {
      registerable: 'Available to register',
      open: 'Open',
      full: 'Full',
      closed: 'Closed',
      autoClosed: 'Closed (within 7 days)',
      timePassed: 'Match time passed',
      ongoing: 'Ongoing',
      finished: 'Finished',
      cancelled: 'Cancelled'
    },
    register: 'Register',
    viewDetail: 'View Detail',
    selectTeam: 'Select Team',
    confirmRegister: 'Confirm Registration',
    confirmRegisterMsg: 'Are you sure you want to register for this match?',
    locationTbd: 'Location TBD',
    messages: {
      registerSuccess: 'Registration successful!',
      registerFailed: 'Registration failed.',
      noAvailableTeams: 'No available teams to register.',
      matchFull: 'This match is already full.',
      matchClosed: 'Registration for this match is closed.',
      selectTeamRequired: 'Please select a team to register.',
      captainOnly: 'Only team captains can register for matches.',
      alreadyRegistered: 'Your team has already registered for this match.',
      detailFailed: 'Failed to load match details.'
    }
  },

  // My Matches
  myMatches: {
    title: 'My Matches',
    subtitle: 'View your match registrations',
    matchInfo: 'Match Info',
    teamName: 'Team Name',
    status: 'Status',
    applyTime: 'Apply Time',
    statusOptions: {
      pending: 'Pending',
      approved: 'Approved',
      rejected: 'Rejected',
      canceled: 'Canceled'
    },
    actions: {
      cancel: 'Cancel Registration',
      view: 'View Match'
    },
    messages: {
      cancelSuccess: 'Registration cancelled.',
      cancelFailed: 'Failed to cancel registration.',
      noRegistrations: 'No registrations yet.'
    }
  },

  // Teams
  teams: {
    pageEyebrow: 'Team HQ',
    title: 'My Teams',
    subtitle: 'Manage your teams',
    teamName: 'Team Name',
    description: 'Description',
    captain: 'Captain',
    memberCount: 'Members',
    status: 'Status',
    metrics: {
      total: 'Total teams',
      captainRoles: 'Captain roles',
      memberRoles: 'Member roles',
      roster: 'Roster',
      created: 'Created'
    },
    statusOptions: {
      active: 'Active',
      inactive: 'Inactive'
    },
    actions: {
      findTeams: 'Find teams',
      browse: 'Browse teams',
      manage: 'Manage',
      viewDetail: 'View detail',
      dissolve: 'Dissolve team',
      leave: 'Leave team'
    },
    confirmations: {
      dissolve: 'Dissolve "{name}"? This cannot be undone.',
      leave: 'Leave "{name}"?'
    },
    messages: {
      noTeams: 'You are not a member of any team yet.',
      joinHint: 'Create or join a team to get started.',
      loadFailed: 'Failed to load teams.',
      dissolveSuccess: 'Team dissolved.',
      dissolveFailed: 'Failed to dissolve team.',
      leaveSuccess: 'Left the team successfully.',
      leaveFailed: 'Failed to leave the team.'
    }
  },

  // Team Browser
  teamBrowser: {
    title: 'Browse Teams',
    subtitle: 'Discover and join teams',
    search: 'Search teams...',
    teamName: 'Team Name',
    captain: 'Captain',
    memberCount: 'Members',
    description: 'Description',
    status: 'Status',
    actions: {
      view: 'View Detail',
      join: 'Apply to Join',
      pending: 'Pending'
    },
    dialog: {
      applyTitle: 'Apply to Join',
      detailTitle: 'Team Details',
      roster: 'Roster',
      about: 'About',
      created: 'Created',
      noDescription: 'No description available.'
    },
    form: {
      message: 'Message',
      messagePlaceholder: 'Share your intent with the captain',
      position: 'Position',
      positionPlaceholder: 'Select position',
      jerseyNumber: 'Jersey Number',
      jerseyNumberPlaceholder: 'Enter jersey number',
      messageRequired: 'Please enter a message',
      messageMin: 'Message should be at least 10 characters',
      positionRequired: 'Please select a position',
      jerseyRequired: 'Please enter a jersey number'
    },
    positions: {
      goalkeeper: 'Goalkeeper',
      defender: 'Defender',
      midfielder: 'Midfielder',
      forward: 'Forward'
    },
    messages: {
      noTeams: 'No teams found.',
      loadFailed: 'Failed to load teams.',
      loadDetailFailed: 'Failed to load team details.',
      joinSuccess: 'Application submitted.',
      joinFailed: 'Failed to submit application.'
    }
  },

  // Team Detail
  teamDetail: {
    title: 'Team Detail',
    teamInfo: 'Team Information',
    teamName: 'Team Name',
    description: 'Description',
    captain: 'Captain',
    memberCount: 'Members',
    status: 'Status',
    members: 'Team Members',
    playerName: 'Name',
    position: 'Position',
    jerseyNumber: 'Jersey',
    role: 'Role',
    joinDate: 'Join Date',
      actions: {
        join: 'Apply to Join',
        leave: 'Leave Team',
        edit: 'Edit Team',
        editMyInfo: 'Edit My Info'
      },
    roles: {
      member: 'Member',
      viceCaptain: 'Vice Captain',
      captain: 'Captain'
    },
    unassigned: 'Unassigned',
      placeholders: {
        teamName: 'Enter team name',
        description: 'Enter team description',
        position: 'Enter your position'
      },
      validation: {
        nameRequired: 'Please enter team name',
        nameLength: 'Team name must be 2-50 characters',
        positionLength: 'Position must be 0-20 characters',
        jerseyNumberRange: 'Jersey number must be 0-99'
      },
      messages: {
        notFound: 'Team not found.',
        notMember: 'You are not a member of this team.',
        alreadyMember: 'You are already a member of this team.',
        hasPendingApplication: 'You have a pending application.',
        teamIdRequired: 'Team ID is required.',
        loadFailed: 'Failed to load team info.',
        updateSuccess: 'Team updated.',
        updateFailed: 'Failed to update team.',
        updateMemberSuccess: 'Profile updated.',
        updateMemberFailed: 'Failed to update profile.'
      }
    },

  // Team Manage
  teamManage: {
    title: 'Team Management',
    fallbackName: 'Your Team',
    teamInfo: 'Team Information',
    roster: 'Roster',
    members: 'Team Members',
    invitations: 'Invitations',
    pendingApplications: 'Pending Applications',
    memberName: 'Name',
    position: 'Position',
    jerseyNumber: 'Jersey',
    role: 'Role',
    applicant: 'Applicant',
    message: 'Message',
    applied: 'Applied',
    noPending: 'No pending applications.',
    actions: {
      remove: 'Remove',
      promote: 'Promote to Captain',
      demote: 'Demote to Member',
      accept: 'Accept',
      reject: 'Reject',
      approve: 'Approve',
      invite: 'Invite Player'
    },
    confirmations: {
      approveTitle: 'Approve request',
      approveMessage: 'Approve join request from "{name}"?',
      rejectTitle: 'Reject request',
      rejectMessage: 'Reject join request from "{name}"?'
    },
    invite: {
      username: 'User',
      searchPlaceholder: 'Search by username',
      message: 'Message',
      messagePlaceholder: 'Add an invitation message',
      send: 'Send Invite',
      ready: 'Ready to invite',
      empty: 'No user selected',
      selectUser: 'Select a user to invite',
      sent: 'Invitation sent.',
      failed: 'Failed to send invitation.',
      userNotFound: 'User not found.',
      usernameRequired: 'Please enter a username'
    },
    removeConfirm: 'Remove {name} from the team? Type {name} to confirm.',
    removePlaceholder: 'Type member name to confirm',
    removeMax: 'Input does not match member name.',
    messages: {
      loadFailed: 'Failed to load team info.',
      loadMembersFailed: 'Failed to load team members.',
      loadApplicationsFailed: 'Failed to load applications.',
      approved: 'Application approved.',
      rejected: 'Application rejected.',
      teamIdMissing: 'Team ID is missing.',
      memberIdMissing: 'Member ID is missing.',
      memberRemoved: 'Member removed.',
      removeFailed: 'Failed to remove member.',
      updateSuccess: 'Team updated.',
      updateFailed: 'Failed to update team.',
      removeSuccess: 'Member removed.',
      promoteSuccess: 'Promoted to captain.',
      rejectSuccess: 'Application rejected.',
      inviteSent: 'Invitation sent.'
    }
  },

  // Team Apply
  teamApply: {
    title: 'Create Team',
    subtitle: 'Submit your team for admin approval',
    teamName: 'Team Name',
    teamLogo: 'Team Logo',
    description: 'Description',
    submit: 'Submit Application',
    submitting: 'Submitting...',
    steps: {
      step1: 'Prepare',
      step1Desc: 'Get your team identity ready.',
      step2: 'Review',
      step2Desc: 'Wait for admin approval.',
      step3: 'Launch',
      step3Desc: 'Start recruiting players.'
    },
    form: {
      teamName: 'Team Name',
      teamNamePlaceholder: 'Enter team name',
      teamLogo: 'Team Logo',
      logoTip: 'Upload a square logo for best results.',
      description: 'Description',
      descriptionPlaceholder: 'Describe your team',
      applyReason: 'Apply Reason',
      applyReasonPlaceholder: 'Explain why you are creating this team',
      applyReasonTip: 'Tell us about the team vision and goals.',
      maxPlayers: 'Max Players',
      maxPlayersPlaceholder: 'Enter max players',
      maxPlayersTip: 'Recommended range: 5-50 players.',
      joinMethod: 'Join Method',
      joinInvite: 'Invite only',
      joinApply: 'Applications allowed',
      submit: 'Submit Application'
    },
    tips: {
      title: 'Submission Tips',
      subtitle: 'Increase approval chances with a clear plan.',
      item1: 'Explain your team vision and goals.',
      item2: 'Provide reliable contact information.',
      item3: 'Use a recognisable logo.',
      footnote: 'Admin reviews usually take 1-2 business days.'
    },
    dialog: {
      title: 'Application Details',
      reviewStatus: 'Review Status',
      submitted: 'Submitted',
      reviewed: 'Reviewed',
      reviewNotes: 'Review Notes'
    },
    status: {
      pending: 'Pending',
      approved: 'Approved',
      rejected: 'Rejected'
    },
    validation: {
      nameRequired: 'Please enter team name',
      nameLength: 'Team name must be 2-50 characters',
      descriptionRequired: 'Please enter a description',
      descriptionLength: 'Description must be under 200 characters',
      reasonRequired: 'Please enter the application reason',
      reasonLength: 'Reason must be 10-500 characters',
      maxPlayersRequired: 'Please enter max players',
      maxPlayersRange: 'Max players must be 5-50'
    },
    messages: {
      submitSuccess: 'Application submitted successfully!',
      submitFailed: 'Failed to submit application.',
      pendingApproval: 'Your application is pending approval.',
      uploadFailed: 'Upload failed.',
      imageOnly: 'Please upload an image file.',
      imageSize: 'Image must be smaller than 2MB.'
    }
  },

  // Notifications
  notifications: {
    title: 'Notifications',
    subtitle: 'Stay updated with latest activities',
    markAllRead: 'Mark all as read',
    empty: 'No notifications yet.',
    rejectReason: 'Rejection reason',
    noRemark: 'No remark provided',
    timeToMatch: 'Time to match',
    timeRemainingDays: '{days}d {hours}h',
    timeRemainingHours: '{hours}h {minutes}m',
    timeRemainingMinutes: '{minutes}m',
    started: 'Started',
    types: {
      teamInvite: 'Team Invitation',
      teamApplication: 'Team Application',
      matchRegistration: 'Match Registration',
      system: 'System'
    },
    messages: {
      markedAsRead: 'Marked as read.'
    }
  },

  // Admin
  admin: {
    matches: {
      eyebrow: 'Match Control',
      title: 'Match Management',
      subtitle: 'Create fixtures, control registrations, and keep the schedule moving.',
      actions: {
        create: 'Create match',
        update: 'Update match',
        refresh: 'Refresh list'
      },
      summary: {
        total: 'Total matches',
        open: 'Open registrations',
        ongoing: 'Ongoing'
      },
      list: {
        title: 'Match list',
        total: '{count} total'
      },
      table: {
        title: 'Title',
        location: 'Location',
        matchTime: 'Match time',
        maxTeams: 'Max teams'
      },
      empty: {
        noMatches: 'No matches yet'
      },
      form: {
        title: 'Title',
        description: 'Description',
        location: 'Location',
        matchTime: 'Match time',
        maxTeams: 'Max teams',
        placeholders: {
          title: 'Enter match title',
          description: 'Enter match description',
          location: 'Enter match location',
          matchTime: 'Select match time',
          maxTeams: 'Enter max teams'
        }
      },
      validation: {
        titleRequired: 'Please enter a match title',
        titleLength: 'Title must be 2-100 characters',
        locationRequired: 'Please enter a location',
        locationLength: 'Location must be 2-200 characters',
        matchTimeRequired: 'Please select a match time',
        maxTeamsRequired: 'Please enter max teams',
        maxTeamsRange: 'Max teams must be 2-100'
      },
      dialog: {
        editTitle: 'Edit match',
        createTitle: 'Create match'
      },
      confirm: {
        deleteTitle: 'Confirm delete',
        delete: 'Delete match "{title}"?'
      },
      messages: {
        loadFailed: 'Failed to load matches.',
        updateSuccess: 'Match updated.',
        createSuccess: 'Match created.',
        submitFailed: 'Submission failed.',
        deleteSuccess: 'Match deleted.',
        deleteFailed: 'Delete failed.'
      }
    },
    matchApplications: {
      eyebrow: 'Review Desk',
      title: 'Match Registration Review',
      subtitle: 'Audit team registrations and keep the schedule compliant.',
      filters: {
        title: 'Filters',
        applyDate: 'Apply date'
      },
      placeholders: {
        status: 'Select status',
        matchTitle: 'Enter match title',
        teamName: 'Enter team name',
        remark: 'Add a remark (optional)'
      },
      statusOptions: {
        pending: 'Pending',
        approved: 'Approved',
        rejected: 'Rejected',
        canceled: 'Canceled'
      },
      actions: {
        approveSelected: 'Approve selected',
        rejectSelected: 'Reject selected',
        export: 'Export',
        approve: 'Approve',
        reject: 'Reject'
      },
      list: {
        title: 'Applications ({count})'
      },
      columns: {
        contact: 'Contact',
        applied: 'Applied',
        reviewer: 'Reviewer'
      },
      detail: {
        title: 'Application details',
        reviewed: 'Reviewed',
        remark: 'Remark',
        matchInfo: 'Match info',
        matchTime: 'Time',
        location: 'Location',
        teams: 'Teams',
        teamInfo: 'Team info',
        members: 'Members',
        currentAdmin: 'Current Admin'
      },
      audit: {
        approveTitle: 'Approve application',
        rejectTitle: 'Reject application'
      },
      validation: {
        remarkLength: 'Remark must be 200 characters or less'
      },
      confirm: {
        reviewTitle: 'Confirm',
        review: 'Are you sure you want to {action} this application?',
        batchTitle: 'Confirm',
        batchApprove: 'Approve {count} selected applications?',
        batchReject: 'Reject {count} selected applications?'
      },
      messages: {
        loadFailed: 'Failed to load applications.',
        approveSuccess: 'Application approved.',
        rejectSuccess: 'Application rejected.',
        reviewFailed: 'Review failed, please try again.',
        batchApproveSuccess: 'Selected applications approved.',
        batchRejectSuccess: 'Selected applications rejected.',
        exportUnavailable: 'Export is not implemented yet.'
      }
    },
    teamApplications: {
      eyebrow: 'Club Review',
      title: 'Team Creation Review',
      subtitle: 'Approve or reject requests to create new teams.',
      filters: {
        title: 'Filters'
      },
      placeholders: {
        status: 'Select',
        teamName: 'Enter team name'
      },
      statusOptions: {
        pending: 'Pending',
        approved: 'Approved',
        rejected: 'Rejected'
      },
      list: {
        title: 'Applications ({count})'
      },
      columns: {
        summary: 'Summary',
        contact: 'Contact',
        applied: 'Applied',
        maxPlayers: 'Max players',
        joinMethod: 'Join method',
        reviewer: 'Reviewer'
      },
      actions: {
        approve: 'Approve',
        reject: 'Reject'
      },
      empty: 'No applications',
      detail: {
        title: 'Application details',
        summary: 'Summary',
        reason: 'Reason',
        reviewed: 'Reviewed',
        notes: 'Notes',
        logo: 'Team logo'
      },
      review: {
        approveTitle: 'Approve application',
        rejectTitle: 'Reject application',
        notes: 'Review notes',
        placeholders: {
          approve: 'Optional approval note',
          reject: 'Provide a rejection reason'
        },
        confirmApprove: 'Confirm approval',
        confirmReject: 'Confirm rejection'
      },
      joinMethods: {
        inviteOnly: 'Invite only',
        applicationsAllowed: 'Applications allowed'
      },
      messages: {
        loadFailed: 'Failed to load applications.',
        approveAction: 'approved',
        rejectAction: 'rejected',
        reviewSuccess: 'Application {action} successfully',
        reviewFailed: 'Review failed.'
      }
    },
    users: {
      eyebrow: 'User Control',
      title: 'User Management',
      subtitle: 'Monitor accounts, team memberships, and enforce fair play.',
      summary: {
        total: 'Total users',
        disabled: 'Disabled',
        active: 'Active'
      },
      listTitle: 'Users',
      columns: {
        user: 'User',
        teams: 'Teams',
        created: 'Created'
      },
      fallbackInitial: 'U',
      status: {
        active: 'Active',
        disabled: 'Disabled'
      },
      actions: {
        disable: 'Disable',
        enable: 'Enable'
      },
      confirm: {
        title: 'Confirm',
        disable: 'Disable user {username}?',
        enable: 'Enable user {username}?'
      },
      messages: {
        loadFailed: 'Failed to load users.',
        disabled: 'User disabled.',
        enabled: 'User enabled.'
      },
      empty: 'No user data.'
    },
    adminApplications: {
      eyebrow: 'Admin Review',
      title: 'Admin Application Review',
      subtitle: 'Approve admin requests and manage elevated access.',
      filters: {
        title: 'Filters',
        applyDate: 'Apply date'
      },
      placeholders: {
        status: 'Select status',
        applicant: 'Enter username'
      },
      labels: {
        applicant: 'Applicant',
        applied: 'Applied',
        reviewer: 'Reviewer'
      },
      list: {
        title: 'Applications ({count})'
      },
      statusOptions: {
        pending: 'Pending',
        approved: 'Approved',
        rejected: 'Rejected',
        withdrawn: 'Withdrawn'
      },
      actions: {
        approve: 'Approve',
        reject: 'Reject',
        export: 'Export'
      },
      detail: {
        title: 'Admin application details',
        sectionTitle: 'Application details',
        reviewInfo: 'Review info',
        reviewed: 'Reviewed',
        notes: 'Notes'
      },
      audit: {
        approveTitle: 'Approve application',
        rejectTitle: 'Reject application',
        notes: 'Review notes',
        placeholders: {
          notes: 'Enter review notes'
        }
      },
      validation: {
        notesRequired: 'Please enter review notes',
        notesLength: 'Notes must be 5-200 characters'
      },
      confirm: {
        title: 'Confirm review',
        review: 'Confirm to {action} the admin request from "{name}"?'
      },
      messages: {
        exportUnavailable: 'Export is not implemented yet.',
        approveSuccess: 'Admin application approved.',
        rejectSuccess: 'Admin application rejected.',
        reviewFailed: 'Review failed, please try again.'
      },
      reasons: {
        experience: 'Match management experience',
        organizer: 'Tournament organizer',
        coach: 'Coaching background',
        other: 'Other'
      },
      permissions: {
        matchManagement: 'Match management',
        userManagement: 'User management',
        systemConfig: 'System configuration',
        dataAnalysis: 'Data analysis'
      }
    },
    notifications: {
      eyebrow: 'Referee Desk',
      title: 'Admin Notifications',
      subtitle: 'Track pending reviews across matches, teams, and admin requests.',
      summary: {
        matchRegistrations: 'Match registrations',
        teamApplications: 'Team applications',
        adminApplications: 'Admin applications'
      },
      panels: {
        pendingMatchRegistrations: 'Pending match registrations',
        pendingTeamApplications: 'Pending team applications',
        pendingAdminApplications: 'Pending admin applications'
      },
      labels: {
        applied: 'Applied',
        user: 'User'
      },
      empty: {
        matchRegistrations: 'No pending match registrations.',
        teamApplications: 'No pending team applications.',
        adminApplications: 'No pending admin applications.'
      },
      messages: {
        loadFailed: 'Failed to load notifications.'
      }
    },
    applications: {
      title: 'Match Registration Reviews',
      subtitle: 'Review team registration applications',
      teamName: 'Team Name',
      matchName: 'Match Name',
      applyTime: 'Apply Time',
      status: 'Status',
      actions: {
        approve: 'Approve',
        reject: 'Reject'
      },
      messages: {
        approveSuccess: 'Application approved.',
        rejectSuccess: 'Application rejected.',
        noPendingApplications: 'No pending applications.'
      }
    }
  },

  // Profile
  profile: {
    title: 'Profile',
    subtitle: 'Manage your account information',
    avatar: 'Avatar',
    username: 'Username',
    nickname: 'Nickname',
    mobile: 'Mobile',
    role: 'Role',
    joinDate: 'Join Date',
    actions: {
      updateProfile: 'Update Profile',
      changePassword: 'Change Password',
      uploadAvatar: 'Upload Avatar'
    },
    validation: {
      nicknameRequired: 'Please enter your nickname',
      nicknameLength: 'Nickname length must be 2-20 characters',
      mobileLength: 'Mobile number length must be 5-20 digits'
    },
    changePassword: {
      title: 'Change Password',
      oldPassword: 'Current Password',
      newPassword: 'New Password',
      confirmPassword: 'Confirm Password',
      submit: 'Change Password',
      validation: {
        oldPasswordRequired: 'Please enter current password',
        newPasswordRequired: 'Please enter new password',
        newPasswordLength: 'New password must be 6-20 characters',
        confirmPasswordRequired: 'Please confirm new password',
        passwordMismatch: 'Passwords do not match'
      },
      messages: {
        success: 'Password changed successfully.',
        failed: 'Failed to change password.'
      }
    },
    messages: {
      updateSuccess: 'Profile updated successfully.',
      updateFailed: 'Failed to update profile.',
      uploadFailed: 'Upload failed.',
      imageOnly: 'Please upload an image file.',
      imageSize: 'Image must be smaller than 2MB.'
    }
  },

  // Apply Admin
  applyAdmin: {
    title: 'Apply for Admin',
    subtitle: 'Submit your application for admin privileges',
    reason: 'Reason',
    experience: 'Experience',
    description: 'Description',
    submit: 'Submit Application',
    submitting: 'Submitting...',
    meta: {
      reviewWindow: 'Review window: 1-2 business days',
      verifiedOnly: 'Verified accounts only'
    },
    fields: {
      reason: 'Reason',
      contact: 'Contact'
    },
    reasons: {
      experience: 'Match management experience',
      organizer: 'Tournament organizer',
      coach: 'Coaching background',
      other: 'Other'
    },
    permissions: {
      match: 'Match management',
      user: 'User management',
      system: 'System configuration',
      analysis: 'Data analysis'
    },
    notice: {
      title: 'Application notes',
      permissionsTitle: 'Expected permissions',
      permissionsItem1: 'Match schedule creation and auditing',
      permissionsItem2: 'Registration approval and rejection',
      permissionsItem3: 'Team creation review',
      permissionsItem4: 'User status moderation',
      permissionsItem5: 'System configuration access',
      requirementsTitle: 'Requirements',
      requirementsItem1: 'Provide accurate information',
      requirementsItem2: 'Be responsive to review feedback',
      requirementsItem3: 'Comply with platform rules',
      flowTitle: 'Review flow',
      flowItem1: 'Submit application',
      flowItem2: 'Admin review',
      flowItem3: 'Result notification',
      flowItem4: 'Permission activation',
      noteTitle: 'Note',
      note: 'Admins are responsible for fair play and data integrity.'
    },
    status: {
      title: 'Application status',
      submitted: 'Submitted',
      reviewed: 'Reviewed',
      reviewer: 'Reviewer',
      notes: 'Notes',
      pending: 'Pending',
      approved: 'Approved',
      rejected: 'Rejected',
      withdrawn: 'Withdrawn'
    },
    validation: {
      reasonRequired: 'Please select a reason',
      descriptionRequired: 'Please enter a description',
      descriptionLength: 'Description must be 20-500 characters',
      experienceRequired: 'Please enter experience',
      experienceLength: 'Experience must be 10-500 characters',
      contactRequired: 'Please enter contact information',
      agreementRequired: 'Please accept the terms'
    },
    confirm: {
      title: 'Confirm submission',
      submit: 'Submit admin application?'
    },
    sections: {
      description: 'Description',
      experience: 'Experience',
      permissions: 'Expected permissions'
    },
    messages: {
      submitSuccess: 'Application submitted successfully!',
      submitFailed: 'Failed to submit application.',
      hasPendingApplication: 'You have a pending application.'
    }
  },

  // Errors
  errors: {
    forbidden: {
      title: 'Access Denied',
      description: 'You do not have permission to access this page.'
    },
    notFound: {
      title: 'Page Not Found',
      description: 'The page you are looking for does not exist.'
    },
    serverError: {
      title: 'Server Error',
      description: 'Something went wrong. Please try again later.'
    }
  },

  // Messages
  messages: {
    success: 'Success',
    error: 'Error',
    warning: 'Warning',
    info: 'Info',
    operationSuccess: 'Operation successful',
    operationFailed: 'Operation failed',
    requestFailed: 'Request failed.',
    requestFailedWithStatus: 'Request failed ({status}).',
    networkError: 'Network error, please check your connection',
    unauthorized: 'Unauthorized, please login',
    forbidden: 'Access denied',
    notFound: 'Resource not found',
    serverError: 'Server error'
  }
}

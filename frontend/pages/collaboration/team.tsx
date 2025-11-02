import { useState } from 'react';
import Head from 'next/head';
import Link from 'next/link';
import styles from '../../styles/collaboration/team.module.css';

interface TeamMember {
  id: string;
  name: string;
  email: string;
  role: 'Admin' | 'Manager' | 'Analyst' | 'Viewer';
  status: 'Active' | 'Pending' | 'Inactive';
  joinDate: string;
  lastActivity: string;
  avatar: string;
}

interface ActivityItem {
  id: string;
  user: string;
  action: string;
  timestamp: string;
  icon: string;
}

const mockTeamMembers: TeamMember[] = [
  {
    id: '1',
    name: 'Sarah Johnson',
    email: 'sarah.johnson@company.com',
    role: 'Admin',
    status: 'Active',
    joinDate: '2023-01-15',
    lastActivity: '2 hours ago',
    avatar: 'SJ'
  },
  {
    id: '2',
    name: 'Michael Chen',
    email: 'michael.chen@company.com',
    role: 'Manager',
    status: 'Active',
    joinDate: '2023-02-20',
    lastActivity: '1 day ago',
    avatar: 'MC'
  },
  {
    id: '3',
    name: 'Emily Rodriguez',
    email: 'emily.rodriguez@company.com',
    role: 'Analyst',
    status: 'Active',
    joinDate: '2023-03-10',
    lastActivity: '3 hours ago',
    avatar: 'ER'
  },
  {
    id: '4',
    name: 'David Kim',
    email: 'david.kim@company.com',
    role: 'Viewer',
    status: 'Active',
    joinDate: '2023-04-05',
    lastActivity: '1 week ago',
    avatar: 'DK'
  },
  {
    id: '5',
    name: 'Lisa Thompson',
    email: 'lisa.thompson@company.com',
    role: 'Analyst',
    status: 'Pending',
    joinDate: '2023-05-12',
    lastActivity: 'Never',
    avatar: 'LT'
  },
  {
    id: '6',
    name: 'James Wilson',
    email: 'james.wilson@company.com',
    role: 'Viewer',
    status: 'Inactive',
    joinDate: '2023-01-30',
    lastActivity: '2 weeks ago',
    avatar: 'JW'
  }
];

const mockActivity: ActivityItem[] = [
  {
    id: '1',
    user: 'Sarah Johnson',
    action: 'Invited Emily Rodriguez to the team',
    timestamp: '2 hours ago',
    icon: '👥'
  },
  {
    id: '2',
    user: 'Michael Chen',
    action: 'Updated report permissions for David Kim',
    timestamp: '4 hours ago',
    icon: '🔐'
  },
  {
    id: '3',
    user: 'Emily Rodriguez',
    action: 'Uploaded new campaign report',
    timestamp: '1 day ago',
    icon: '📊'
  },
  {
    id: '4',
    user: 'Sarah Johnson',
    action: 'Changed role for Lisa Thompson to Analyst',
    timestamp: '2 days ago',
    icon: '👤'
  },
  {
    id: '5',
    user: 'Michael Chen',
    action: 'Created new dashboard template',
    timestamp: '3 days ago',
    icon: '📈'
  }
];

export default function TeamManagement() {
  const [members, setMembers] = useState<TeamMember[]>(mockTeamMembers);
  const [selectedMembers, setSelectedMembers] = useState<string[]>([]);
  const [showInviteForm, setShowInviteForm] = useState(false);
  const [inviteForm, setInviteForm] = useState({
    email: '',
    role: 'Viewer',
    message: ''
  });

  const handleMemberSelect = (memberId: string) => {
    setSelectedMembers(prev => 
      prev.includes(memberId) 
        ? prev.filter(id => id !== memberId)
        : [...prev, memberId]
    );
  };

  const handleSelectAll = () => {
    if (selectedMembers.length === members.length) {
      setSelectedMembers([]);
    } else {
      setSelectedMembers(members.map(member => member.id));
    }
  };

  const handleBulkAction = (action: string) => {
    console.log(`Performing ${action} on ${selectedMembers.length} members`);
    setSelectedMembers([]);
  };

  const handleInviteSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    console.log('Inviting new member:', inviteForm);
    setInviteForm({ email: '', role: 'Viewer', message: '' });
    setShowInviteForm(false);
  };

  const handleRoleChange = (memberId: string, newRole: string) => {
    setMembers(prev => 
      prev.map(member => 
        member.id === memberId 
          ? { ...member, role: newRole as TeamMember['role'] }
          : member
      )
    );
  };

  const handleRemoveMember = (memberId: string) => {
    setMembers(prev => prev.filter(member => member.id !== memberId));
  };

  const getRoleClass = (role: string) => {
    switch (role) {
      case 'Admin': return styles.roleAdmin;
      case 'Manager': return styles.roleManager;
      case 'Analyst': return styles.roleAnalyst;
      case 'Viewer': return styles.roleViewer;
      default: return styles.roleViewer;
    }
  };

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'Active': return '#48bb78';
      case 'Pending': return '#ed8936';
      case 'Inactive': return '#e53e3e';
      default: return '#718096';
    }
  };

  const stats = [
    { label: 'Total Members', value: members.length },
    { label: 'Active Members', value: members.filter(m => m.status === 'Active').length },
    { label: 'Pending Invites', value: members.filter(m => m.status === 'Pending').length },
    { label: 'Admins', value: members.filter(m => m.role === 'Admin').length }
  ];

  return (
    <div className={styles.container}>
      <Head>
        <title>Team Management - AdSummaryBeast</title>
        <meta name="description" content="Manage your team members and permissions" />
      </Head>

      <div className={styles.header}>
        <h1>Team Management</h1>
        <p>Manage team members, roles, and permissions for collaborative work</p>
        
        <div className={styles.stats}>
          {stats.map((stat, index) => (
            <div key={index} className={styles.statCard}>
              <div className={styles.statNumber}>{stat.value}</div>
              <div className={styles.statLabel}>{stat.label}</div>
            </div>
          ))}
        </div>
      </div>

      <div className={styles.content}>
        <div className={styles.section}>
          <div className={styles.sectionTitle}>
            <span>👥</span>
            Team Members
          </div>

          <div className={styles.actions}>
            <button 
              className={`${styles.btn} ${styles.btnPrimary}`}
              onClick={() => setShowInviteForm(!showInviteForm)}
            >
              <span>➕</span>
              Invite Member
            </button>
            <button className={`${styles.btn} ${styles.btnSecondary}`}>
              <span>📊</span>
              Export Team
            </button>
            {selectedMembers.length > 0 && (
              <div className={styles.bulkActions}>
                <span>{selectedMembers.length} selected</span>
                <button 
                  className={`${styles.btn} ${styles.btnSecondary}`}
                  onClick={() => handleBulkAction('change-role')}
                >
                  Change Role
                </button>
                <button 
                  className={`${styles.btn} ${styles.btnDanger}`}
                  onClick={() => handleBulkAction('remove')}
                >
                  Remove
                </button>
              </div>
            )}
          </div>

          {showInviteForm && (
            <div className={styles.inviteForm}>
              <form onSubmit={handleInviteSubmit} className={styles.formGrid}>
                <div className={styles.formGroup}>
                  <label>Email Address</label>
                  <input
                    type="email"
                    value={inviteForm.email}
                    onChange={(e) => setInviteForm(prev => ({ ...prev, email: e.target.value }))}
                    placeholder="colleague@company.com"
                    required
                  />
                </div>
                <div className={styles.formGroup}>
                  <label>Role</label>
                  <select
                    value={inviteForm.role}
                    onChange={(e) => setInviteForm(prev => ({ ...prev, role: e.target.value }))}
                  >
                    <option value="Viewer">Viewer</option>
                    <option value="Analyst">Analyst</option>
                    <option value="Manager">Manager</option>
                    <option value="Admin">Admin</option>
                  </select>
                </div>
                <button type="submit" className={`${styles.btn} ${styles.btnPrimary}`}>
                  Send Invite
                </button>
              </form>
            </div>
          )}

          <div className={styles.membersGrid}>
            {members.map((member) => (
              <div key={member.id} className={styles.memberCard}>
                <div className={styles.memberHeader}>
                  <div className={styles.avatar}>{member.avatar}</div>
                  <div className={styles.memberInfo}>
                    <h3>{member.name}</h3>
                    <p>{member.email}</p>
                    <span className={`${styles.role} ${getRoleClass(member.role)}`}>
                      {member.role}
                    </span>
                    <p style={{ color: getStatusColor(member.status), fontSize: '0.8rem', marginTop: '0.25rem' }}>
                      {member.status} • Joined {member.joinDate}
                    </p>
                    <p style={{ fontSize: '0.8rem', color: '#718096' }}>
                      Last active: {member.lastActivity}
                    </p>
                  </div>
                </div>
                <div className={styles.memberActions}>
                  <button 
                    className={`${styles.btn} ${styles.btnSecondary}`}
                    onClick={() => handleRoleChange(member.id, 'Manager')}
                  >
                    Change Role
                  </button>
                  <button 
                    className={`${styles.btn} ${styles.btnSecondary}`}
                  >
                    Resend Invite
                  </button>
                  <button 
                    className={`${styles.btn} ${styles.btnDanger}`}
                    onClick={() => handleRemoveMember(member.id)}
                  >
                    Remove
                  </button>
                </div>
              </div>
            ))}
          </div>
        </div>

        <div className={styles.section}>
          <div className={styles.sectionTitle}>
            <span>📈</span>
            Recent Activity
          </div>
          <div className={styles.activityFeed}>
            {mockActivity.map((activity) => (
              <div key={activity.id} className={styles.activityItem}>
                <div className={styles.activityIcon}>{activity.icon}</div>
                <div className={styles.activityContent}>
                  <div className={styles.activityText}>
                    <strong>{activity.user}</strong> {activity.action}
                  </div>
                  <div className={styles.activityTime}>{activity.timestamp}</div>
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}

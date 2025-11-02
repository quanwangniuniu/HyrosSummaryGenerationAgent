import { useState } from 'react';
import Head from 'next/head';
import Link from 'next/link';
import styles from '../../styles/collaboration/workspace.module.css';

interface Comment {
  id: string;
  author: string;
  text: string;
  timestamp: string;
  avatar: string;
}

interface Annotation {
  id: string;
  author: string;
  text: string;
  timestamp: string;
  type: 'comment' | 'suggestion' | 'question';
}

interface Version {
  id: string;
  version: string;
  author: string;
  changes: string;
  timestamp: string;
}

interface OnlineUser {
  id: string;
  name: string;
  avatar: string;
  status: 'online' | 'away' | 'busy';
}

const mockComments: Comment[] = [
  {
    id: '1',
    author: 'Sarah Johnson',
    text: 'Great analysis! The ROI improvement is impressive. Should we consider scaling this campaign?',
    timestamp: '2 hours ago',
    avatar: 'SJ'
  },
  {
    id: '2',
    author: 'Michael Chen',
    text: 'I agree with Sarah. The data shows strong performance. Let\'s discuss budget allocation for next quarter.',
    timestamp: '1 hour ago',
    avatar: 'MC'
  },
  {
    id: '3',
    author: 'Emily Rodriguez',
    text: 'I\'ve added some additional metrics to the dashboard. Check out the new conversion funnel analysis.',
    timestamp: '30 minutes ago',
    avatar: 'ER'
  }
];

const mockAnnotations: Annotation[] = [
  {
    id: '1',
    author: 'Sarah Johnson',
    text: 'Consider adding mobile performance metrics here',
    timestamp: '1 hour ago',
    type: 'suggestion'
  },
  {
    id: '2',
    author: 'Michael Chen',
    text: 'What\'s the reasoning behind this budget allocation?',
    timestamp: '45 minutes ago',
    type: 'question'
  },
  {
    id: '3',
    author: 'Emily Rodriguez',
    text: 'This section needs more detailed breakdown',
    timestamp: '20 minutes ago',
    type: 'comment'
  }
];

const mockVersions: Version[] = [
  {
    id: '1',
    version: 'v2.1',
    author: 'Emily Rodriguez',
    changes: 'Added conversion funnel analysis and mobile metrics',
    timestamp: '30 minutes ago'
  },
  {
    id: '2',
    version: 'v2.0',
    author: 'Michael Chen',
    changes: 'Updated budget allocation and ROI calculations',
    timestamp: '2 hours ago'
  },
  {
    id: '3',
    version: 'v1.5',
    author: 'Sarah Johnson',
    changes: 'Initial report structure and basic metrics',
    timestamp: '1 day ago'
  }
];

const mockOnlineUsers: OnlineUser[] = [
  {
    id: '1',
    name: 'Sarah Johnson',
    avatar: 'SJ',
    status: 'online'
  },
  {
    id: '2',
    name: 'Michael Chen',
    avatar: 'MC',
    status: 'online'
  },
  {
    id: '3',
    name: 'Emily Rodriguez',
    avatar: 'ER',
    status: 'away'
  },
  {
    id: '4',
    name: 'David Kim',
    avatar: 'DK',
    status: 'busy'
  }
];

const mockTimeline = [
  {
    id: '1',
    text: 'Sarah Johnson started editing the report',
    timestamp: '2 hours ago',
    icon: '✏️'
  },
  {
    id: '2',
    text: 'Michael Chen added budget analysis section',
    timestamp: '1 hour ago',
    icon: '📊'
  },
  {
    id: '3',
    text: 'Emily Rodriguez uploaded new campaign data',
    timestamp: '45 minutes ago',
    icon: '📤'
  },
  {
    id: '4',
    text: 'Sarah Johnson approved version 2.1',
    timestamp: '30 minutes ago',
    icon: '✅'
  }
];

export default function CollaborationWorkspace() {
  const [newComment, setNewComment] = useState('');
  const [expandedSections, setExpandedSections] = useState<string[]>(['comments']);
  const [onlineUsers] = useState<OnlineUser[]>(mockOnlineUsers);
  const [comments] = useState<Comment[]>(mockComments);
  const [annotations] = useState<Annotation[]>(mockAnnotations);
  const [versions] = useState<Version[]>(mockVersions);

  const handleAddComment = (e: React.FormEvent) => {
    e.preventDefault();
    if (newComment.trim()) {
      console.log('Adding comment:', newComment);
      setNewComment('');
    }
  };

  const toggleSection = (section: string) => {
    setExpandedSections(prev => 
      prev.includes(section)
        ? prev.filter(s => s !== section)
        : [...prev, section]
    );
  };

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'online': return '#48bb78';
      case 'away': return '#ed8936';
      case 'busy': return '#e53e3e';
      default: return '#718096';
    }
  };

  return (
    <div className={styles.container}>
      <Head>
        <title>Collaboration Workspace - AdSummaryBeast</title>
        <meta name="description" content="Real-time collaboration on reports and dashboards" />
      </Head>

      <div className={styles.header}>
        <h1>Collaboration Workspace</h1>
        <p>Real-time collaboration on reports, dashboards, and summaries</p>
      </div>

      <div className={styles.content}>
        <div className={styles.workspaceGrid}>
          <div className={styles.mainContent}>
            <div className={styles.collaborationSession}>
              <div className={styles.sessionHeader}>
                <div className={styles.sessionInfo}>
                  <h3>Q4 Marketing Campaign Report</h3>
                  <p>Collaborative editing session • 4 participants</p>
                </div>
                <div className={styles.sessionStatus}>
                  <span>🟢</span>
                  Active Session
                </div>
              </div>

              <div className={styles.participants}>
                {onlineUsers.slice(0, 3).map((user) => (
                  <div key={user.id} className={styles.participant}>
                    {user.avatar}
                  </div>
                ))}
                <span className={styles.participantCount}>+1 more</span>
              </div>
            </div>

            <div className={styles.section}>
              <div className={styles.sectionTitle}>
                <span>💬</span>
                Comments & Discussion
              </div>

              <div className={styles.commentsSection}>
                <form onSubmit={handleAddComment} className={styles.commentForm}>
                  <textarea
                    className={styles.commentInput}
                    placeholder="Add a comment or suggestion..."
                    value={newComment}
                    onChange={(e) => setNewComment(e.target.value)}
                  />
                  <button type="submit" className={`${styles.btn} ${styles.btnPrimary}`}>
                    Post Comment
                  </button>
                </form>

                <div className={styles.commentsList}>
                  {comments.map((comment) => (
                    <div key={comment.id} className={styles.comment}>
                      <div className={styles.commentAvatar}>{comment.avatar}</div>
                      <div className={styles.commentContent}>
                        <div className={styles.commentHeader}>
                          <span className={styles.commentAuthor}>{comment.author}</span>
                          <span className={styles.commentTime}>{comment.timestamp}</span>
                        </div>
                        <div className={styles.commentText}>{comment.text}</div>
                      </div>
                    </div>
                  ))}
                </div>
              </div>
            </div>

            <div className={styles.section}>
              <div className={styles.sectionTitle}>
                <span>📝</span>
                Annotations & Suggestions
              </div>

              <div className={styles.annotationsSection}>
                {annotations.map((annotation) => (
                  <div key={annotation.id} className={styles.annotation}>
                    <div className={styles.annotationIcon}>
                      {annotation.type === 'comment' ? '💬' : 
                       annotation.type === 'suggestion' ? '💡' : '❓'}
                    </div>
                    <div className={styles.annotationContent}>
                      <div className={styles.annotationText}>{annotation.text}</div>
                      <div className={styles.annotationMeta}>
                        <span>{annotation.author}</span>
                        <span>{annotation.timestamp}</span>
                        <span>{annotation.type}</span>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            </div>

            <div className={styles.section}>
              <div className={styles.sectionTitle}>
                <span>📋</span>
                Version History
              </div>

              <div className={styles.versionHistory}>
                {versions.map((version) => (
                  <div key={version.id} className={styles.versionItem}>
                    <div className={styles.versionInfo}>
                      <div className={styles.versionNumber}>{version.version}</div>
                      <div className={styles.versionDetails}>
                        <h4>{version.author}</h4>
                        <p>{version.changes}</p>
                      </div>
                    </div>
                    <div className={styles.versionActions}>
                      <button className={`${styles.btn} ${styles.btnSecondary}`}>
                        View
                      </button>
                      <button className={`${styles.btn} ${styles.btnSecondary}`}>
                        Restore
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            </div>

            <div className={styles.section}>
              <div className={styles.sectionTitle}>
                <span>📈</span>
                Activity Timeline
              </div>

              <div className={styles.activityTimeline}>
                {mockTimeline.map((item) => (
                  <div key={item.id} className={styles.timelineItem}>
                    <div className={styles.timelineIcon}>{item.icon}</div>
                    <div className={styles.timelineContent}>
                      <div className={styles.timelineText}>{item.text}</div>
                      <div className={styles.timelineTime}>{item.timestamp}</div>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          </div>

          <div className={styles.sidebar}>
            <div className={styles.sidebarSection}>
              <div className={styles.sidebarTitle}>
                <span>👥</span>
                Online Users
              </div>
              <div className={styles.onlineUsers}>
                {onlineUsers.map((user) => (
                  <div key={user.id} className={styles.onlineUser}>
                    <div className={styles.onlineUserAvatar}>{user.avatar}</div>
                    <div className={styles.onlineUserInfo}>
                      <div className={styles.onlineUserName}>{user.name}</div>
                      <div className={styles.onlineUserStatus}>
                        <div 
                          className={styles.statusDot} 
                          style={{ backgroundColor: getStatusColor(user.status) }}
                        />
                        {user.status}
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            </div>

            <div className={styles.sidebarSection}>
              <div className={styles.sidebarTitle}>
                <span>⚡</span>
                Quick Actions
              </div>
              <div className={styles.quickActions}>
                <div className={styles.quickAction}>
                  <span>📤</span>
                  Share Report
                </div>
                <div className={styles.quickAction}>
                  <span>📊</span>
                  Export Data
                </div>
                <div className={styles.quickAction}>
                  <span>🔒</span>
                  Lock Editing
                </div>
                <div className={styles.quickAction}>
                  <span>📋</span>
                  Create Copy
                </div>
                <div className={styles.quickAction}>
                  <span>🎯</span>
                  Set Permissions
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}

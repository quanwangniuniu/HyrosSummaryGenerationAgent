import React, { useState } from 'react';
import Link from 'next/link';
import { useRouter } from 'next/router';
import { useAuth } from '../hooks/useAuth';

interface NavItem {
  id: string;
  label: string;
  icon: string;
  href: string;
  children?: NavItem[];
}

interface SidebarProps {
  isCollapsed?: boolean;
  onToggle?: () => void;
}

export default function Sidebar({ isCollapsed = false, onToggle }: SidebarProps) {
  const router = useRouter();
  const { user, logout } = useAuth();
  const [expandedItems, setExpandedItems] = useState<string[]>([]);

  const handleLogout = async () => {
    await logout();
  };

  const navigationItems: NavItem[] = [
    {
      id: 'dashboard',
      label: 'Dashboard & Analytics',
      icon: '📊',
      href: '/dashboard',
      children: [
        { id: 'dashboard-main', label: 'Main Dashboard', icon: '📈', href: '/dashboard' },
        { id: 'dashboard-analytics', label: 'Analytics', icon: '📉', href: '/dashboard/analytics' },
      ]
    },
    {
      id: 'reports',
      label: 'Report Management',
      icon: '📋',
      href: '/reports',
      children: [
        { id: 'reports-upload', label: 'Upload Report', icon: '📤', href: '/reports/upload' },
        { id: 'reports-validation', label: 'Validation', icon: '✅', href: '/reports/validation' },
        { id: 'reports-list', label: 'Report List', icon: '📄', href: '/reports/list' },
      ]
    },
    {
      id: 'summary',
      label: 'Summary Management',
      icon: '📝',
      href: '/dashboard/summary',
      children: [
        { id: 'summary-generate', label: 'Generate Summary', icon: '✨', href: '/dashboard/summary/generate' },
        { id: 'summary-view', label: 'View Summary', icon: '👁️', href: '/dashboard/summary/view' },
        { id: 'summary-library', label: 'Summary Library', icon: '📚', href: '/dashboard/summary/library' },
        { id: 'summary-templates', label: 'Templates', icon: '🎨', href: '/dashboard/summary/templates' },
        { id: 'ai-conversations', label: 'AI Conversations', icon: '🤖', href: '/ai/conversations' },
      ]
    },
    {
      id: 'auth',
      label: 'User & Authentication',
      icon: '👤',
      href: '/profile',
      children: [
        { id: 'auth-signin', label: 'Sign In', icon: '🔑', href: '/signin' },
        { id: 'auth-signup', label: 'Sign Up', icon: '📝', href: '/signup' },
        { id: 'auth-profile', label: 'User Profile', icon: '👤', href: '/profile' },
      ]
    },
    {
      id: 'collaboration',
      label: 'Collaboration & Sharing',
      icon: '🤝',
      href: '/collaboration',
      children: [
        { id: 'collaboration-team', label: 'Team Management', icon: '👥', href: '/collaboration/team' },
        { id: 'collaboration-sharing', label: 'Sharing & Permissions', icon: '🔗', href: '/collaboration/sharing' },
        { id: 'collaboration-workspace', label: 'Collaboration Workspace', icon: '💼', href: '/collaboration/workspace' },
      ]
    },
    {
      id: 'subscription',
      label: 'Subscription & Billing',
      icon: '💳',
      href: '/subscription',
      children: [
        { id: 'subscription-plans', label: 'Subscription Plans', icon: '📦', href: '/subscription/plans' },
        { id: 'subscription-billing', label: 'Billing & Payment', icon: '💰', href: '/subscription/billing' },
        { id: 'subscription-usage', label: 'Usage Analytics', icon: '📊', href: '/subscription/usage' },
      ]
    }
  ];

  const toggleExpanded = (itemId: string) => {
    setExpandedItems(prev => 
      prev.includes(itemId) 
        ? prev.filter(id => id !== itemId)
        : [...prev, itemId]
    );
  };

  const isActive = (href: string) => {
    return router.pathname === href || router.pathname.startsWith(href + '/');
  };

  const isExpanded = (itemId: string) => {
    return expandedItems.includes(itemId);
  };

  return (
    <div className={`bg-white border-r border-gray-200 h-screen flex flex-col transition-all duration-300 ${
      isCollapsed ? 'w-16' : 'w-64'
    }`}>
      {/* Header */}
      <div className="flex items-center justify-between p-4 border-b border-gray-200">
        {!isCollapsed && (
          <div className="flex items-center">
            <div className="w-8 h-8 bg-blue-600 rounded-md flex items-center justify-center">
              <svg className="w-5 h-5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
              </svg>
            </div>
            <span className="ml-2 text-lg font-bold text-gray-900">AI Summary</span>
          </div>
        )}
        <button
          onClick={onToggle}
          className="p-1 rounded-md hover:bg-gray-100 text-gray-500 hover:text-gray-700"
        >
          <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 6h16M4 12h16M4 18h16" />
          </svg>
        </button>
      </div>

      {/* Navigation */}
      <nav className="flex-1 overflow-y-auto py-4">
        <div className="px-2 space-y-1">
          {navigationItems.map((item) => (
            <div key={item.id}>
              {/* Main Navigation Item */}
              <div className="relative">
                <Link
                  href={item.href}
                  className={`group flex items-center px-3 py-2 text-sm font-medium rounded-md transition-colors ${
                    isActive(item.href)
                      ? 'bg-blue-50 text-blue-700 border-r-2 border-blue-700'
                      : 'text-gray-700 hover:bg-gray-50 hover:text-gray-900'
                  }`}
                >
                  <span className="text-lg mr-3">{item.icon}</span>
                  {!isCollapsed && (
                    <>
                      <span className="flex-1">{item.label}</span>
                      {item.children && (
                        <button
                          onClick={(e) => {
                            e.preventDefault();
                            toggleExpanded(item.id);
                          }}
                          className="ml-auto p-1 rounded hover:bg-gray-200"
                        >
                          <svg
                            className={`w-4 h-4 transition-transform ${
                              isExpanded(item.id) ? 'rotate-180' : ''
                            }`}
                            fill="none"
                            stroke="currentColor"
                            viewBox="0 0 24 24"
                          >
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 9l-7 7-7-7" />
                          </svg>
                        </button>
                      )}
                    </>
                  )}
                </Link>
              </div>

              {/* Sub-navigation Items */}
              {item.children && !isCollapsed && isExpanded(item.id) && (
                <div className="ml-6 mt-1 space-y-1">
                  {item.children.map((child) => (
                    <Link
                      key={child.id}
                      href={child.href}
                      className={`group flex items-center px-3 py-2 text-sm rounded-md transition-colors ${
                        isActive(child.href)
                          ? 'bg-blue-50 text-blue-700'
                          : 'text-gray-600 hover:bg-gray-50 hover:text-gray-900'
                      }`}
                    >
                      <span className="text-sm mr-3">{child.icon}</span>
                      <span>{child.label}</span>
                    </Link>
                  ))}
                </div>
              )}
            </div>
          ))}
        </div>
      </nav>

      {/* Footer */}
      {!isCollapsed && (
        <div className="p-4 border-t border-gray-200">
          <div className="flex items-center justify-between">
            <div className="flex items-center">
              <div className="w-8 h-8 bg-blue-600 rounded-full flex items-center justify-center">
                <span className="text-sm font-medium text-white">
                  {user?.firstname?.charAt(0)}{user?.lastname?.charAt(0)}
                </span>
              </div>
              <div className="ml-3">
                <p className="text-sm font-medium text-gray-700">
                  {user?.firstname} {user?.lastname}
                </p>
                <p className="text-xs text-gray-500">{user?.email}</p>
              </div>
            </div>
            <button
              onClick={handleLogout}
              className="text-gray-400 hover:text-gray-600 p-1"
              title="Sign Out"
            >
              <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1" />
              </svg>
            </button>
          </div>
        </div>
      )}
    </div>
  );
}

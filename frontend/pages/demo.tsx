import React from 'react';
import AppLayout from '../components/AppLayout';
import Link from 'next/link';

export default function Demo() {
  const modules = [
    {
      title: 'Dashboard & Analytics',
      description: 'View key performance indicators, analytics, and generate summaries',
      icon: '📊',
      color: 'bg-blue-500',
      links: [
        { name: 'Main Dashboard', href: '/dashboard' },
        { name: 'Analytics', href: '/dashboard/analytics' }
      ]
    },
    {
      title: 'Report Management',
      description: 'Upload, validate, and manage your advertising reports',
      icon: '📋',
      color: 'bg-green-500',
      links: [
        { name: 'Report Mainpage', href: '/reports/' },
        { name: 'Upload Report', href: '/reports/upload' },
        { name: 'Validation', href: '/reports/validation' },
        { name: 'Report List', href: '/reports/list' }
      ]
    },
    {
      title: 'Summary Management',
      description: 'Generate, view, and manage AI-powered summaries',
      icon: '📝',
      color: 'bg-purple-500',
      links: [
        { name: 'Summary Mainpage', href: '/dashboard/summary' },
        { name: 'Generate Summary', href: '/dashboard/summary/generate' },
        { name: 'View Summary', href: '/dashboard/summary/view' },
        { name: 'Summary Library', href: '/dashboard/summary/library' },
        { name: 'Templates', href: '/dashboard/summary/templates' }
      ]
    },
    {
      title: 'User & Authentication',
      description: 'Manage user accounts, authentication, and profiles',
      icon: '👤',
      color: 'bg-orange-500',
      links: [
        { name: 'Sign In', href: '/signin' },
        { name: 'Sign Up', href: '/signup' },
        { name: 'User Profile', href: '/profile' }
      ]
    },
    {
      title: 'Collaboration & Sharing',
      description: 'Team management, sharing permissions, and collaboration tools',
      icon: '🤝',
      color: 'bg-teal-500',
      links: [
        { name: 'Collaboration Mainpage', href: '/collaboration' },
        { name: 'Team Management', href: '/collaboration/team' },
        { name: 'Sharing & Permissions', href: '/collaboration/sharing' },
        { name: 'Collaboration Workspace', href: '/collaboration/workspace' }
      ]
    },
    {
      title: 'Subscription & Billing',
      description: 'Manage subscriptions, billing, and usage analytics',
      icon: '💳',
      color: 'bg-red-500',
      links: [
        { name: 'Subscription Mainpage', href: '/subscription' },
        { name: 'Subscription Plans', href: '/subscription/plans' },
        { name: 'Billing & Payment', href: '/subscription/billing' },
        { name: 'Usage Analytics', href: '/subscription/usage' }
      ]
    }
  ];

  return (
    <AppLayout title="Navigation Demo - AI Report Summary Generation">
      <div className="max-w-7xl mx-auto">
        {/* Header */}
        <div className="mb-8">
          <h1 className="text-3xl font-bold text-gray-900 mb-4">
            Welcome to AI Report Summary Generation
          </h1>
          <p className="text-lg text-gray-600">
            Navigate through all 6 modules using the sidebar on the left. Each module contains comprehensive enterprise-style pages with mock data.
          </p>
        </div>

        {/* Quick Navigation Grid */}
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6 mb-8">
          {modules.map((module, index) => (
            <div key={index} className="bg-white rounded-lg shadow-md border border-gray-200 p-6 hover:shadow-lg transition-shadow">
              <div className="flex items-center mb-4">
                <div className={`w-12 h-12 ${module.color} rounded-lg flex items-center justify-center text-white text-2xl mr-4`}>
                  {module.icon}
                </div>
                <h3 className="text-xl font-semibold text-gray-900">{module.title}</h3>
              </div>
              
              <p className="text-gray-600 mb-4">{module.description}</p>
              
              <div className="space-y-2">
                {module.links.map((link, linkIndex) => (
                  <Link
                    key={linkIndex}
                    href={link.href}
                    className="block text-blue-600 hover:text-blue-800 hover:bg-blue-50 px-2 py-1 rounded text-sm transition-colors"
                  >
                    → {link.name}
                  </Link>
                ))}
              </div>
            </div>
          ))}
        </div>

        {/* Features Overview */}
        <div className="bg-white rounded-lg shadow-md border border-gray-200 p-6">
          <h2 className="text-2xl font-bold text-gray-900 mb-6">Platform Features</h2>
          
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div>
              <h3 className="text-lg font-semibold text-gray-900 mb-3">📊 Dashboard & Analytics</h3>
              <ul className="space-y-2 text-gray-600">
                <li>• Real-time KPI monitoring</li>
                <li>• Interactive charts and graphs</li>
                <li>• Performance trend analysis</li>
                <li>• Custom metric selection</li>
              </ul>
            </div>
            
            <div>
              <h3 className="text-lg font-semibold text-gray-900 mb-3">📋 Report Management</h3>
              <ul className="space-y-2 text-gray-600">
                <li>• Drag & drop file upload</li>
                <li>• Automated data validation</li>
                <li>• Report categorization</li>
                <li>• Bulk operations</li>
              </ul>
            </div>
            
            <div>
              <h3 className="text-lg font-semibold text-gray-900 mb-3">📝 Summary Management</h3>
              <ul className="space-y-2 text-gray-600">
                <li>• AI-powered summary generation</li>
                <li>• Customizable templates</li>
                <li>• Interactive summary viewer</li>
                <li>• Version history tracking</li>
              </ul>
            </div>
            
            <div>
              <h3 className="text-lg font-semibold text-gray-900 mb-3">👤 User & Authentication</h3>
              <ul className="space-y-2 text-gray-600">
                <li>• Secure user authentication</li>
                <li>• Multi-factor authentication</li>
                <li>• Profile management</li>
                <li>• Usage tracking</li>
              </ul>
            </div>
            
            <div>
              <h3 className="text-lg font-semibold text-gray-900 mb-3">🤝 Collaboration & Sharing</h3>
              <ul className="space-y-2 text-gray-600">
                <li>• Team member management</li>
                <li>• Role-based permissions</li>
                <li>• Real-time collaboration</li>
                <li>• Shareable links</li>
              </ul>
            </div>
            
            <div>
              <h3 className="text-lg font-semibold text-gray-900 mb-3">💳 Subscription & Billing</h3>
              <ul className="space-y-2 text-gray-600">
                <li>• Flexible subscription plans</li>
                <li>• Usage-based billing</li>
                <li>• Payment method management</li>
                <li>• Cost optimization insights</li>
              </ul>
            </div>
          </div>
        </div>

        {/* Getting Started */}
        <div className="mt-8 bg-blue-50 rounded-lg p-6">
          <h2 className="text-xl font-bold text-gray-900 mb-4">🚀 Getting Started</h2>
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            <div className="text-center">
              <div className="w-12 h-12 bg-blue-600 rounded-full flex items-center justify-center text-white text-xl mx-auto mb-3">
                1
              </div>
              <h3 className="font-semibold text-gray-900 mb-2">Upload Reports</h3>
              <p className="text-sm text-gray-600">Start by uploading your advertising performance reports</p>
            </div>
            <div className="text-center">
              <div className="w-12 h-12 bg-blue-600 rounded-full flex items-center justify-center text-white text-xl mx-auto mb-3">
                2
              </div>
              <h3 className="font-semibold text-gray-900 mb-2">Generate Summaries</h3>
              <p className="text-sm text-gray-600">Use AI to create comprehensive performance summaries</p>
            </div>
            <div className="text-center">
              <div className="w-12 h-12 bg-blue-600 rounded-full flex items-center justify-center text-white text-xl mx-auto mb-3">
                3
              </div>
              <h3 className="font-semibold text-gray-900 mb-2">Collaborate & Share</h3>
              <p className="text-sm text-gray-600">Share insights with your team and stakeholders</p>
            </div>
          </div>
        </div>
      </div>
    </AppLayout>
  );
}

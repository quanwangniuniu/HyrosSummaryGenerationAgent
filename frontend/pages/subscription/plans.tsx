import { useState } from 'react';
import Head from 'next/head';
import Link from 'next/link';
import styles from '../../styles/subscription/plans.module.css';

interface Plan {
  id: string;
  name: string;
  price: number;
  period: 'monthly' | 'yearly';
  description: string;
  features: string[];
  limits: { [key: string]: string };
  popular?: boolean;
  current?: boolean;
}

const mockPlans: Plan[] = [
  {
    id: 'starter',
    name: 'Starter',
    price: 29,
    period: 'monthly',
    description: 'Perfect for small teams getting started with AI-powered reporting',
    features: [
      'Up to 5 team members',
      'Basic report generation',
      'Standard templates',
      'Email support',
      'Basic analytics',
      '1GB storage'
    ],
    limits: {
      'Reports per month': '50',
      'AI summaries': '100',
      'Data sources': '3',
      'Export formats': 'PDF, CSV'
    }
  },
  {
    id: 'professional',
    name: 'Professional',
    price: 99,
    period: 'monthly',
    description: 'Ideal for growing businesses with advanced reporting needs',
    features: [
      'Up to 25 team members',
      'Advanced AI summaries',
      'Custom templates',
      'Priority support',
      'Advanced analytics',
      '10GB storage',
      'API access',
      'White-label options'
    ],
    limits: {
      'Reports per month': '500',
      'AI summaries': '1000',
      'Data sources': '10',
      'Export formats': 'PDF, CSV, Excel, PowerPoint'
    },
    popular: true
  },
  {
    id: 'enterprise',
    name: 'Enterprise',
    price: 299,
    period: 'monthly',
    description: 'Complete solution for large organizations with complex requirements',
    features: [
      'Unlimited team members',
      'Custom AI models',
      'Advanced integrations',
      'Dedicated support',
      'Custom analytics',
      'Unlimited storage',
      'Full API access',
      'Custom branding',
      'SLA guarantee',
      'On-premise option'
    ],
    limits: {
      'Reports per month': 'Unlimited',
      'AI summaries': 'Unlimited',
      'Data sources': 'Unlimited',
      'Export formats': 'All formats + Custom'
    }
  }
];

const featureComparison = [
  {
    feature: 'Team Members',
    starter: '5',
    professional: '25',
    enterprise: 'Unlimited'
  },
  {
    feature: 'Reports per Month',
    starter: '50',
    professional: '500',
    enterprise: 'Unlimited'
  },
  {
    feature: 'AI Summaries',
    starter: '100',
    professional: '1,000',
    enterprise: 'Unlimited'
  },
  {
    feature: 'Data Sources',
    starter: '3',
    professional: '10',
    enterprise: 'Unlimited'
  },
  {
    feature: 'Storage',
    starter: '1GB',
    professional: '10GB',
    enterprise: 'Unlimited'
  },
  {
    feature: 'API Access',
    starter: '❌',
    professional: '✅',
    enterprise: '✅'
  },
  {
    feature: 'Custom Templates',
    starter: '❌',
    professional: '✅',
    enterprise: '✅'
  },
  {
    feature: 'Priority Support',
    starter: '❌',
    professional: '✅',
    enterprise: '✅'
  },
  {
    feature: 'White-label',
    starter: '❌',
    professional: '✅',
    enterprise: '✅'
  },
  {
    feature: 'SLA Guarantee',
    starter: '❌',
    professional: '❌',
    enterprise: '✅'
  }
];

const recommendations = [
  {
    title: 'Upgrade to Professional',
    text: 'You\'re using 80% of your monthly reports. Consider upgrading for unlimited access.',
    action: 'Upgrade Now',
    type: 'upgrade'
  },
  {
    title: 'Annual Billing',
    text: 'Save 20% with annual billing. Switch to yearly plans for better value.',
    action: 'View Annual Plans',
    type: 'savings'
  },
  {
    title: 'Team Growth',
    text: 'You have 3 pending team invites. Consider the Professional plan for larger teams.',
    action: 'Manage Team',
    type: 'team'
  }
];

export default function SubscriptionPlans() {
  const [billingPeriod, setBillingPeriod] = useState<'monthly' | 'yearly'>('monthly');
  const [currentPlan] = useState('professional');

  const getPlanPrice = (plan: Plan) => {
    if (billingPeriod === 'yearly') {
      return Math.round(plan.price * 12 * 0.8); // 20% discount for yearly
    }
    return plan.price;
  };

  const getPlanPeriod = (plan: Plan) => {
    return billingPeriod === 'yearly' ? 'year' : 'month';
  };

  const handlePlanSelect = (planId: string) => {
    console.log('Selected plan:', planId);
  };

  const handleUpgrade = (planId: string) => {
    console.log('Upgrading to plan:', planId);
  };

  const handleDowngrade = (planId: string) => {
    console.log('Downgrading to plan:', planId);
  };

  return (
    <div className={styles.container}>
      <Head>
        <title>Subscription Plans - AdSummaryBeast</title>
        <meta name="description" content="Choose the perfect plan for your team" />
      </Head>

      <div className={styles.header}>
        <h1>Subscription Plans</h1>
        <p>Choose the perfect plan for your team's reporting and analytics needs</p>
      </div>

      <div className={styles.content}>
        <div className={styles.currentPlan}>
          <h2>Current Plan: Professional</h2>
          <p>You're currently on the Professional plan with annual billing</p>
          <div className={styles.planStatus}>
            Active • Renews on January 15, 2024
          </div>
        </div>

        <div className={styles.trialInfo}>
          <h3>Free Trial Available</h3>
          <p>Try any plan free for 14 days. No credit card required.</p>
          <div className={styles.trialDays}>14 Days Free</div>
        </div>

        <div className={styles.section}>
          <div className={styles.sectionTitle}>
            <span>💳</span>
            Choose Your Plan
          </div>

          <div className={styles.plansGrid}>
            {mockPlans.map((plan) => (
              <div 
                key={plan.id} 
                className={`${styles.planCard} ${plan.popular ? styles.featured : ''} ${plan.current ? styles.current : ''}`}
              >
                <div className={styles.planHeader}>
                  <div className={styles.planName}>{plan.name}</div>
                  <div className={styles.planPrice}>
                    <span className={styles.currency}>$</span>
                    {getPlanPrice(plan)}
                    <span className={styles.period}>/{getPlanPeriod(plan)}</span>
                  </div>
                  <div className={styles.planDescription}>{plan.description}</div>
                </div>

                <ul className={styles.planFeatures}>
                  {plan.features.map((feature, index) => (
                    <li key={index} className={styles.planFeature}>
                      <div className={styles.featureIcon}>✓</div>
                      {feature}
                    </li>
                  ))}
                </ul>

                <div className={styles.planActions}>
                  {plan.current ? (
                    <button className={`${styles.btn} ${styles.btnCurrent}`}>
                      Current Plan
                    </button>
                  ) : plan.id === 'enterprise' ? (
                    <button 
                      className={`${styles.btn} ${styles.btnPrimary}`}
                      onClick={() => handlePlanSelect(plan.id)}
                    >
                      Contact Sales
                    </button>
                  ) : (
                    <button 
                      className={`${styles.btn} ${styles.btnPrimary}`}
                      onClick={() => handleUpgrade(plan.id)}
                    >
                      {currentPlan === 'starter' ? 'Upgrade' : 'Switch Plan'}
                    </button>
                  )}
                </div>
              </div>
            ))}
          </div>
        </div>

        <div className={styles.section}>
          <div className={styles.sectionTitle}>
            <span>📊</span>
            Feature Comparison
          </div>

          <div className={styles.comparisonSection}>
            <table className={styles.comparisonTable}>
              <thead>
                <tr>
                  <th>Feature</th>
                  <th>Starter</th>
                  <th>Professional</th>
                  <th>Enterprise</th>
                </tr>
              </thead>
              <tbody>
                {featureComparison.map((row, index) => (
                  <tr key={index}>
                    <td>{row.feature}</td>
                    <td className={row.starter === '❌' ? styles.featureCross : styles.featureCheck}>
                      {row.starter}
                    </td>
                    <td className={row.professional === '❌' ? styles.featureCross : styles.featureCheck}>
                      {row.professional}
                    </td>
                    <td className={row.enterprise === '❌' ? styles.featureCross : styles.featureCheck}>
                      {row.enterprise}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>

        <div className={styles.section}>
          <div className={styles.sectionTitle}>
            <span>💡</span>
            Recommendations
          </div>

          <div className={styles.recommendations}>
            {recommendations.map((rec, index) => (
              <div key={index} className={styles.recommendationCard}>
                <div className={styles.recommendationTitle}>{rec.title}</div>
                <div className={styles.recommendationText}>{rec.text}</div>
                <div className={styles.recommendationAction}>
                  {rec.action} →
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}

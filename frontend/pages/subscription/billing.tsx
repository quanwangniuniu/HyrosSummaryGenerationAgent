import { useState } from 'react';
import Head from 'next/head';
import Link from 'next/link';
import styles from '../../styles/subscription/billing.module.css';

interface PaymentMethod {
  id: string;
  type: 'card' | 'paypal';
  name: string;
  last4?: string;
  email?: string;
  expiry?: string;
  isDefault: boolean;
}

interface Invoice {
  id: string;
  number: string;
  date: string;
  dueDate: string;
  amount: number;
  status: 'paid' | 'pending' | 'overdue';
  description: string;
  items: InvoiceItem[];
}

interface InvoiceItem {
  description: string;
  quantity: number;
  unitPrice: number;
  total: number;
}

const mockPaymentMethods: PaymentMethod[] = [
  {
    id: '1',
    type: 'card',
    name: 'Visa ending in 4242',
    last4: '4242',
    expiry: '12/25',
    isDefault: true
  },
  {
    id: '2',
    type: 'card',
    name: 'Mastercard ending in 8888',
    last4: '8888',
    expiry: '08/26',
    isDefault: false
  },
  {
    id: '3',
    type: 'paypal',
    name: 'PayPal',
    email: 'sarah.johnson@company.com',
    isDefault: false
  }
];

const mockInvoices: Invoice[] = [
  {
    id: '1',
    number: 'INV-2023-001',
    date: '2023-12-01',
    dueDate: '2023-12-15',
    amount: 1188.00,
    status: 'paid',
    description: 'Professional Plan - Annual Billing',
    items: [
      {
        description: 'Professional Plan (Annual)',
        quantity: 1,
        unitPrice: 950.40,
        total: 950.40
      },
      {
        description: 'Additional Team Members (3)',
        quantity: 3,
        unitPrice: 79.20,
        total: 237.60
      }
    ]
  },
  {
    id: '2',
    number: 'INV-2023-002',
    date: '2023-11-01',
    dueDate: '2023-11-15',
    amount: 1188.00,
    status: 'paid',
    description: 'Professional Plan - Annual Billing',
    items: [
      {
        description: 'Professional Plan (Annual)',
        quantity: 1,
        unitPrice: 950.40,
        total: 950.40
      },
      {
        description: 'Additional Team Members (3)',
        quantity: 3,
        unitPrice: 79.20,
        total: 237.60
      }
    ]
  },
  {
    id: '3',
    number: 'INV-2023-003',
    date: '2024-01-01',
    dueDate: '2024-01-15',
    amount: 1188.00,
    status: 'pending',
    description: 'Professional Plan - Annual Billing',
    items: [
      {
        description: 'Professional Plan (Annual)',
        quantity: 1,
        unitPrice: 950.40,
        total: 950.40
      },
      {
        description: 'Additional Team Members (3)',
        quantity: 3,
        unitPrice: 79.20,
        total: 237.60
      }
    ]
  }
];

const usageData = [
  {
    label: 'Reports Generated',
    used: 342,
    limit: 500,
    unit: 'reports'
  },
  {
    label: 'AI Summaries',
    used: 856,
    limit: 1000,
    unit: 'summaries'
  },
  {
    label: 'Storage Used',
    used: 6.8,
    limit: 10,
    unit: 'GB'
  },
  {
    label: 'Team Members',
    used: 8,
    limit: 25,
    unit: 'members'
  }
];

export default function BillingPayment() {
  const [paymentMethods, setPaymentMethods] = useState<PaymentMethod[]>(mockPaymentMethods);
  const [showAddPayment, setShowAddPayment] = useState(false);
  const [addPaymentForm, setAddPaymentForm] = useState({
    cardNumber: '',
    expiryDate: '',
    cvv: '',
    name: ''
  });

  const handleAddPayment = (e: React.FormEvent) => {
    e.preventDefault();
    console.log('Adding payment method:', addPaymentForm);
    setAddPaymentForm({ cardNumber: '', expiryDate: '', cvv: '', name: '' });
    setShowAddPayment(false);
  };

  const handleSetDefault = (methodId: string) => {
    setPaymentMethods(prev => 
      prev.map(method => ({
        ...method,
        isDefault: method.id === methodId
      }))
    );
  };

  const handleRemovePayment = (methodId: string) => {
    setPaymentMethods(prev => prev.filter(method => method.id !== methodId));
  };

  const getStatusClass = (status: string) => {
    switch (status) {
      case 'paid': return styles.statusPaid;
      case 'pending': return styles.statusPending;
      case 'overdue': return styles.statusOverdue;
      default: return styles.statusPending;
    }
  };

  const getUsagePercentage = (used: number, limit: number) => {
    return Math.round((used / limit) * 100);
  };

  const getUsageClass = (percentage: number) => {
    if (percentage >= 90) return 'danger';
    if (percentage >= 75) return 'warning';
    return '';
  };

  const billingOverview = [
    { label: 'Current Balance', value: '$0.00' },
    { label: 'Next Payment', value: '$1,188.00' },
    { label: 'Due Date', value: 'Jan 15, 2024' },
    { label: 'Billing Cycle', value: 'Annual' }
  ];

  return (
    <div className={styles.container}>
      <Head>
        <title>Billing & Payment - AdSummaryBeast</title>
        <meta name="description" content="Manage your billing and payment methods" />
      </Head>

      <div className={styles.header}>
        <h1>Billing & Payment</h1>
        <p>Manage your subscription, payment methods, and billing history</p>
      </div>

      <div className={styles.content}>
        <div className={styles.billingOverview}>
          {billingOverview.map((item, index) => (
            <div key={index} className={`${styles.overviewCard} ${index === 1 ? styles.current : ''}`}>
              <div className={styles.cardValue}>{item.value}</div>
              <div className={styles.cardLabel}>{item.label}</div>
            </div>
          ))}
        </div>

        <div className={styles.section}>
          <div className={styles.sectionTitle}>
            <span>💳</span>
            Payment Methods
          </div>

          <div className={styles.paymentMethods}>
            {paymentMethods.map((method) => (
              <div key={method.id} className={`${styles.paymentMethod} ${method.isDefault ? styles.default : ''}`}>
                <div className={styles.methodInfo}>
                  <div className={styles.methodIcon}>
                    {method.type === 'card' ? '💳' : '📧'}
                  </div>
                  <div className={styles.methodDetails}>
                    <h4>{method.name}</h4>
                    <p>
                      {method.type === 'card' 
                        ? `Expires ${method.expiry}` 
                        : method.email}
                    </p>
                  </div>
                </div>
                <div className={styles.methodActions}>
                  {!method.isDefault && (
                    <button 
                      className={`${styles.btn} ${styles.btnSecondary}`}
                      onClick={() => handleSetDefault(method.id)}
                    >
                      Set Default
                    </button>
                  )}
                  <button 
                    className={`${styles.btn} ${styles.btnDanger}`}
                    onClick={() => handleRemovePayment(method.id)}
                  >
                    Remove
                  </button>
                </div>
              </div>
            ))}

            <div className={styles.addPaymentForm}>
              <form onSubmit={handleAddPayment} className={styles.formGrid}>
                <div className={styles.formGroup}>
                  <label>Card Number</label>
                  <input
                    type="text"
                    value={addPaymentForm.cardNumber}
                    onChange={(e) => setAddPaymentForm(prev => ({ ...prev, cardNumber: e.target.value }))}
                    placeholder="1234 5678 9012 3456"
                    required
                  />
                </div>
                <div className={styles.formGroup}>
                  <label>Expiry Date</label>
                  <input
                    type="text"
                    value={addPaymentForm.expiryDate}
                    onChange={(e) => setAddPaymentForm(prev => ({ ...prev, expiryDate: e.target.value }))}
                    placeholder="MM/YY"
                    required
                  />
                </div>
                <div className={styles.formGroup}>
                  <label>CVV</label>
                  <input
                    type="text"
                    value={addPaymentForm.cvv}
                    onChange={(e) => setAddPaymentForm(prev => ({ ...prev, cvv: e.target.value }))}
                    placeholder="123"
                    required
                  />
                </div>
                <div className={styles.formGroup}>
                  <label>Cardholder Name</label>
                  <input
                    type="text"
                    value={addPaymentForm.name}
                    onChange={(e) => setAddPaymentForm(prev => ({ ...prev, name: e.target.value }))}
                    placeholder="John Doe"
                    required
                  />
                </div>
                <button type="submit" className={`${styles.btn} ${styles.btnPrimary}`}>
                  Add Payment Method
                </button>
              </form>
            </div>
          </div>
        </div>

        <div className={styles.section}>
          <div className={styles.sectionTitle}>
            <span>📊</span>
            Usage Breakdown
          </div>

          <div className={styles.usageBreakdown}>
            <div className={styles.usageGrid}>
              {usageData.map((item, index) => {
                const percentage = getUsagePercentage(item.used, item.limit);
                const usageClass = getUsageClass(percentage);
                
                return (
                  <div key={index} className={styles.usageItem}>
                    <div className={styles.usageValue}>{item.used}</div>
                    <div className={styles.usageLabel}>{item.label}</div>
                    <div className={styles.usageLimit}>
                      of {item.limit} {item.unit}
                    </div>
                    <div className={styles.usageProgress}>
                      <div 
                        className={`${styles.usageProgressBar} ${usageClass ? styles[usageClass] : ''}`}
                        style={{ width: `${percentage}%` }}
                      />
                    </div>
                  </div>
                );
              })}
            </div>
          </div>
        </div>

        <div className={styles.section}>
          <div className={styles.sectionTitle}>
            <span>📄</span>
            Invoice History
          </div>

          <div className={styles.invoiceHistory}>
            <table className={styles.invoiceTable}>
              <thead>
                <tr>
                  <th>Invoice</th>
                  <th>Date</th>
                  <th>Due Date</th>
                  <th>Amount</th>
                  <th>Status</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {mockInvoices.map((invoice) => (
                  <tr key={invoice.id}>
                    <td>
                      <strong>{invoice.number}</strong>
                      <br />
                      <small>{invoice.description}</small>
                    </td>
                    <td>{invoice.date}</td>
                    <td>{invoice.dueDate}</td>
                    <td>${invoice.amount.toFixed(2)}</td>
                    <td>
                      <span className={`${styles.invoiceStatus} ${getStatusClass(invoice.status)}`}>
                        {invoice.status.toUpperCase()}
                      </span>
                    </td>
                    <td>
                      <div className={styles.invoiceActions}>
                        <button className={`${styles.btn} ${styles.btnSecondary}`}>
                          Download
                        </button>
                        <button className={`${styles.btn} ${styles.btnSecondary}`}>
                          View
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>

        <div className={styles.section}>
          <div className={styles.sectionTitle}>
            <span>🧾</span>
            Tax Information
          </div>

          <div className={styles.taxInfo}>
            <div className={styles.taxForm}>
              <div className={styles.formGroup}>
                <label>Tax ID / VAT Number</label>
                <input type="text" placeholder="Enter your tax identification number" />
              </div>
              <div className={styles.formGroup}>
                <label>Country</label>
                <select>
                  <option value="">Select country</option>
                  <option value="US">United States</option>
                  <option value="CA">Canada</option>
                  <option value="UK">United Kingdom</option>
                  <option value="AU">Australia</option>
                </select>
              </div>
              <div className={styles.formGroup}>
                <label>Tax Exemption</label>
                <select>
                  <option value="">Select exemption type</option>
                  <option value="none">No exemption</option>
                  <option value="nonprofit">Non-profit organization</option>
                  <option value="government">Government entity</option>
                </select>
              </div>
              <button className={`${styles.btn} ${styles.btnPrimary}`}>
                Update Tax Info
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}

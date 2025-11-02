import { useState } from 'react';
import Head from 'next/head';
import Link from 'next/link';
import { useRouter } from 'next/router';
import styles from '../../../styles/dashboard/summary/templates.module.css';

interface Template {
  id: string;
  name: string;
  description: string;
  category: string;
  createdDate: string;
  usageCount: number;
  features: string[];
  isCustom: boolean;
}

export default function SummaryTemplates() {
  const router = useRouter();
  const [selectedCategory, setSelectedCategory] = useState('all');
  const [showBuilder, setShowBuilder] = useState(false);
  const [searchTerm, setSearchTerm] = useState('');

  // Templates data - populated from API
  const [templates, setTemplates] = useState<Template[]>([]);

  const categories = [
    { id: 'all', name: 'All Categories', icon: '📊', count: templates.length },
    { id: 'executive', name: 'Executive', icon: '👔', count: templates.filter(t => t.category === 'Executive').length },
    { id: 'marketing', name: 'Marketing', icon: '📈', count: templates.filter(t => t.category === 'Marketing').length },
    { id: 'technical', name: 'Technical', icon: '🔧', count: templates.filter(t => t.category === 'Technical').length },
    { id: 'analytics', name: 'Analytics', icon: '📊', count: templates.filter(t => t.category === 'Analytics').length },
    { id: 'sales', name: 'Sales', icon: '💰', count: templates.filter(t => t.category === 'Sales').length },
    { id: 'custom', name: 'Custom', icon: '⚙️', count: templates.filter(t => t.category === 'Custom').length }
  ];

  const filteredTemplates = templates.filter(template => {
    const matchesCategory = selectedCategory === 'all' || template.category.toLowerCase() === selectedCategory;
    const matchesSearch = template.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
                         template.description.toLowerCase().includes(searchTerm.toLowerCase());
    return matchesCategory && matchesSearch;
  });

  const handleTemplateUse = (templateId: string) => {
    router.push(`/dashboard/summary/generate?template=${templateId}`);
  };

  const handleTemplateEdit = (templateId: string) => {
    // Handle template editing
    console.log('Edit template:', templateId);
  };

  const handleTemplateDelete = (templateId: string) => {
    // Handle template deletion
    console.log('Delete template:', templateId);
  };

  return (
    <>
      <Head>
        <title>Summary Templates - Enterprise Platform</title>
        <meta name="description" content="Browse and manage summary templates for AI-generated reports" />
      </Head>
      
      <div className={styles.container}>
        <div className={styles.header}>
          <div className={styles.headerContent}>
            <div className={styles.headerInfo}>
              <h1>Summary Templates</h1>
              <p>Browse and manage templates for AI-generated performance summaries</p>
            </div>
            <div className={styles.headerActions}>
              <button 
                className={styles.actionButton}
                onClick={() => setShowBuilder(!showBuilder)}
              >
                ➕ Create Template
              </button>
              <Link href="/dashboard" className={styles.actionButton}>
                ← Back to Dashboard
              </Link>
            </div>
          </div>
        </div>

        <div className={styles.content}>
          {/* Template Categories */}
          <div className={styles.categoriesSection}>
            <h2 className={styles.categoriesTitle}>Template Categories</h2>
            <div className={styles.categoriesGrid}>
              {categories.map(category => (
                <div
                  key={category.id}
                  className={`${styles.categoryCard} ${selectedCategory === category.id ? styles.active : ''}`}
                  onClick={() => setSelectedCategory(category.id)}
                >
                  <div className={styles.categoryIcon}>
                    {category.icon}
                  </div>
                  <div className={styles.categoryTitle}>{category.name}</div>
                  <div className={styles.categoryDescription}>
                    Browse {category.count} template{category.count !== 1 ? 's' : ''} in this category
                  </div>
                  <div className={styles.categoryCount}>
                    {category.count} templates
                  </div>
                </div>
              ))}
            </div>
          </div>

          {/* Template Builder */}
          {showBuilder && (
            <div className={styles.builderSection}>
              <div className={styles.builderHeader}>
                <h2 className={styles.builderTitle}>Create New Template</h2>
                <button 
                  className={styles.templateButton}
                  onClick={() => setShowBuilder(false)}
                >
                  ✕ Close
                </button>
              </div>
              <div className={styles.builderForm}>
                <div className={styles.formGroup}>
                  <label className={styles.formLabel}>Template Name</label>
                  <input
                    type="text"
                    className={styles.formInput}
                    placeholder="Enter template name..."
                  />
                </div>
                <div className={styles.formGroup}>
                  <label className={styles.formLabel}>Category</label>
                  <select className={styles.formSelect}>
                    <option>Executive</option>
                    <option>Marketing</option>
                    <option>Technical</option>
                    <option>Analytics</option>
                    <option>Sales</option>
                    <option>Custom</option>
                  </select>
                </div>
                <div className={styles.formGroup}>
                  <label className={styles.formLabel}>Description</label>
                  <textarea
                    className={styles.formTextarea}
                    placeholder="Describe what this template is for..."
                  />
                </div>
                <div className={styles.formGroup}>
                  <label className={styles.formLabel}>Summary Type</label>
                  <select className={styles.formSelect}>
                    <option>Default Summary</option>
                    <option>Metric-Specific</option>
                    <option>Comparative</option>
                    <option>Forecasting</option>
                  </select>
                </div>
                <div className={styles.formGroup}>
                  <label className={styles.formLabel}>Include Sections</label>
                  <div className={styles.checkboxGroup}>
                    <div className={styles.checkboxItem}>
                      <div className={styles.checkbox}>
                        <input type="checkbox" defaultChecked />
                      </div>
                      <span className={styles.checkboxLabel}>Executive Overview</span>
                    </div>
                    <div className={styles.checkboxItem}>
                      <div className={styles.checkbox}>
                        <input type="checkbox" defaultChecked />
                      </div>
                      <span className={styles.checkboxLabel}>Performance Analysis</span>
                    </div>
                    <div className={styles.checkboxItem}>
                      <div className={styles.checkbox}>
                        <input type="checkbox" defaultChecked />
                      </div>
                      <span className={styles.checkboxLabel}>Campaign Breakdown</span>
                    </div>
                    <div className={styles.checkboxItem}>
                      <div className={styles.checkbox}>
                        <input type="checkbox" />
                      </div>
                      <span className={styles.checkboxLabel}>Charts & Visualizations</span>
                    </div>
                    <div className={styles.checkboxItem}>
                      <div className={styles.checkbox}>
                        <input type="checkbox" />
                      </div>
                      <span className={styles.checkboxLabel}>Recommendations</span>
                    </div>
                  </div>
                </div>
                <div className={styles.formGroup}>
                  <label className={styles.formLabel}>Default Settings</label>
                  <select className={styles.formSelect}>
                    <option>Professional</option>
                    <option>Casual</option>
                    <option>Technical</option>
                    <option>Executive</option>
                  </select>
                  <select className={styles.formSelect}>
                    <option>Standard (3-5 pages)</option>
                    <option>Brief (1-2 pages)</option>
                    <option>Detailed (5+ pages)</option>
                  </select>
                </div>
              </div>
              <div className={styles.builderActions}>
                <button className={styles.templateButton}>
                  💾 Save Template
                </button>
                <button className={`${styles.templateButton} ${styles.secondary}`}>
                  🔄 Reset Form
                </button>
                <button 
                  className={`${styles.templateButton} ${styles.secondary}`}
                  onClick={() => setShowBuilder(false)}
                >
                  ❌ Cancel
                </button>
              </div>
            </div>
          )}

          {/* Templates Grid */}
          <div className={styles.templatesSection}>
            <div className={styles.templatesHeader}>
              <h2 className={styles.templatesTitle}>
                {selectedCategory === 'all' ? 'All Templates' : `${categories.find(c => c.id === selectedCategory)?.name} Templates`}
                <span style={{ fontSize: '1rem', color: '#6b7280', fontWeight: 'normal', marginLeft: '0.5rem' }}>
                  ({filteredTemplates.length} templates)
                </span>
              </h2>
              <div className={styles.templatesActions}>
                <input
                  type="text"
                  className={styles.formInput}
                  placeholder="Search templates..."
                  value={searchTerm}
                  onChange={(e) => setSearchTerm(e.target.value)}
                  style={{ width: '250px' }}
                />
                <button className={styles.templateButton}>
                  📥 Import Template
                </button>
                <button className={`${styles.templateButton} ${styles.secondary}`}>
                  📤 Export All
                </button>
              </div>
            </div>

            {filteredTemplates.length > 0 ? (
              <div className={styles.templatesGrid}>
                {filteredTemplates.map(template => (
                  <div key={template.id} className={styles.templateCard}>
                    <div className={styles.templateCardHeader}>
                      <h3 className={styles.templateCardTitle}>{template.name}</h3>
                      <div className={styles.templateCardCategory}>
                        {template.category}
                      </div>
                      <p className={styles.templateCardDescription}>
                        {template.description}
                      </p>
                      <div className={styles.templateCardMeta}>
                        <div className={styles.templateCardMetaItem}>
                          📅 {template.createdDate}
                        </div>
                        <div className={styles.templateCardMetaItem}>
                          📊 {template.usageCount} uses
                        </div>
                        {template.isCustom && (
                          <div className={styles.templateCardMetaItem}>
                            ⚙️ Custom
                          </div>
                        )}
                      </div>
                    </div>
                    <div className={styles.templateCardBody}>
                      <div className={styles.templateCardFeatures}>
                        <div className={styles.featureTitle}>Included Features:</div>
                        <ul className={styles.featureList}>
                          {template.features.map((feature, index) => (
                            <li key={index} className={styles.featureItem}>
                              <span className={styles.featureIcon}>✓</span>
                              {feature}
                            </li>
                          ))}
                        </ul>
                      </div>
                      <div className={styles.templateCardActions}>
                        <button 
                          className={styles.cardButton}
                          onClick={() => handleTemplateUse(template.id)}
                        >
                          🚀 Use Template
                        </button>
                        <button 
                          className={`${styles.cardButton} ${styles.secondary}`}
                          onClick={() => handleTemplateEdit(template.id)}
                        >
                          ✏️ Edit
                        </button>
                        <button 
                          className={`${styles.cardButton} ${styles.secondary}`}
                          onClick={() => handleTemplateEdit(template.id)}
                        >
                          📋 Duplicate
                        </button>
                        {template.isCustom && (
                          <button 
                            className={`${styles.cardButton} ${styles.danger}`}
                            onClick={() => handleTemplateDelete(template.id)}
                          >
                            🗑️ Delete
                          </button>
                        )}
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            ) : (
              <div className={styles.emptyState}>
                <div className={styles.emptyStateIcon}>📄</div>
                <h3 className={styles.emptyStateTitle}>No Templates Found</h3>
                <p className={styles.emptyStateDescription}>
                  No templates match your current filters. Try adjusting your search criteria or create a new template.
                </p>
                <button 
                  className={styles.emptyStateButton}
                  onClick={() => setShowBuilder(true)}
                >
                  ➕ Create New Template
                </button>
              </div>
            )}
          </div>
        </div>
      </div>
    </>
  );
}

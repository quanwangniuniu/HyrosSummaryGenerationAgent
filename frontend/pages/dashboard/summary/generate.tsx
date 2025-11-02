import { useState, useEffect } from 'react';
import Head from 'next/head';
import Link from 'next/link';
import { useRouter } from 'next/router';
import styles from '../../../styles/dashboard/summary/generate.module.css';

interface SummaryType {
  id: string;
  title: string;
  description: string;
  icon: string;
}

interface UploadedReport {
  uploadId: number;
  fileName: string;
  industry: string;
  description: string;
  createdAt: string;
}

interface Template {
  id: string;
  name: string;
  description: string;
  category: string;
  summaryType: string;
  tone: string;
  granularity: string;
  features: string[];
  sections: {
    executiveOverview: boolean;
    performanceAnalysis: boolean;
    campaignBreakdown: boolean;
    visualizations: boolean;
    recommendations: boolean;
  };
}

interface SummaryGenerateProps {
  tokenBalance?: number;
  isLoadingBalance?: boolean;
  onAIEnhancedSelect?: () => Promise<boolean>;
  aiEnhancedCost?: number;
  onSummaryGenerated?: () => void;
}

export default function SummaryGenerate({
  tokenBalance = 0,
  isLoadingBalance = false,
  onAIEnhancedSelect,
  aiEnhancedCost = 50,
  onSummaryGenerated
}: SummaryGenerateProps = {}) {
  const router = useRouter();
  const [selectedType, setSelectedType] = useState<string>('');
  const [isGenerating, setIsGenerating] = useState(false);
  const [progress, setProgress] = useState(0);
  const [uploadedReports, setUploadedReports] = useState<UploadedReport[]>([]);
  const [selectedUploadId, setSelectedUploadId] = useState<number | null>(null);
  const [summaryName, setSummaryName] = useState<string>('');
  const [tone, setTone] = useState<string>('professional');
  const [granularity, setGranularity] = useState<string>('detailed');
  const [useAI, setUseAI] = useState<boolean>(false);
  const [error, setError] = useState<string>('');
  const [showToast, setShowToast] = useState<boolean>(false);
  
  // Template-related states
  const [templates, setTemplates] = useState<Template[]>([]);
  const [selectedTemplate, setSelectedTemplate] = useState<Template | null>(null);
  const [showTemplateSelector, setShowTemplateSelector] = useState(false);
  const [templateCategory, setTemplateCategory] = useState('all');

  const summaryTypes: SummaryType[] = [
    {
      id: 'default',
      title: 'Default Summary',
      description: 'Comprehensive overview of all campaign performance metrics.',
      icon: '📊'
    },
    {
      id: 'metric-specific',
      title: 'Metric-Specific',
      description: 'Focused analysis on specific metrics like ROAS, CTR, or cost per lead.',
      icon: '🎯'
    },
    {
      id: 'comparative',
      title: 'Comparative Analysis',
      description: 'Compare performance across different campaigns, platforms, or time periods.',
      icon: '⚖️'
    },
    {
      id: 'forecasting',
      title: 'Forecasting & Trends',
      description: 'Predict future performance based on historical data and identify trends.',
      icon: '🔮'
    }
  ];

  // Sample templates data (in production, this would come from an API)
  const sampleTemplates: Template[] = [
    {
      id: 'exec-monthly',
      name: 'Executive Monthly Report',
      description: 'High-level overview for C-suite executives with key metrics and insights',
      category: 'Executive',
      summaryType: 'default',
      tone: 'executive',
      granularity: 'overview',
      features: ['KPI Dashboard', 'ROI Analysis', 'Strategic Recommendations'],
      sections: {
        executiveOverview: true,
        performanceAnalysis: true,
        campaignBreakdown: false,
        visualizations: true,
        recommendations: true
      }
    },
    {
      id: 'marketing-campaign',
      name: 'Marketing Campaign Analysis',
      description: 'Detailed campaign performance with channel-specific metrics',
      category: 'Marketing',
      summaryType: 'comparative',
      tone: 'professional',
      granularity: 'detailed',
      features: ['Channel Performance', 'Audience Insights', 'Creative Analysis'],
      sections: {
        executiveOverview: false,
        performanceAnalysis: true,
        campaignBreakdown: true,
        visualizations: true,
        recommendations: true
      }
    },
    {
      id: 'technical-deep-dive',
      name: 'Technical Performance Report',
      description: 'In-depth technical metrics and system performance analysis',
      category: 'Technical',
      summaryType: 'metric-specific',
      tone: 'technical',
      granularity: 'detailed',
      features: ['API Metrics', 'Load Time Analysis', 'Error Tracking'],
      sections: {
        executiveOverview: false,
        performanceAnalysis: true,
        campaignBreakdown: true,
        visualizations: true,
        recommendations: false
      }
    }
  ];

  // Load templates and reports on component mount
  useEffect(() => {
    // Load templates
    setTemplates(sampleTemplates);
    
    // Check if template ID is in query params
    const { templateId } = router.query;
    if (templateId) {
      const template = sampleTemplates.find(t => t.id === templateId);
      if (template) {
        applyTemplate(template);
      }
    }

    // Load uploaded reports
    const loadReports = async () => {
      try {
        const response = await fetch('/api/reports/list');
        if (response.ok) {
          const reports = await response.json();
          setUploadedReports(reports);
          
          const { uploadId } = router.query;
          if (uploadId && uploadId !== 'latest') {
            const uploadIdNum = parseInt(uploadId as string);
            setSelectedUploadId(uploadIdNum);
            const report = reports.find((r: UploadedReport) => r.uploadId === uploadIdNum);
            if (report) {
              setSummaryName(`Summary for ${report.fileName}`);
            }
          } else if (reports.length > 0) {
            const latestReport = reports[reports.length - 1];
            setSelectedUploadId(latestReport.uploadId);
            setSummaryName(`Summary for ${latestReport.fileName}`);
          }
        }
      } catch (error) {
        console.error('Failed to load reports:', error);
        setError('Failed to load uploaded reports');
      }
    };

    loadReports();
  }, [router.query]);

  // Apply template settings
  const applyTemplate = (template: Template) => {
    setSelectedTemplate(template);
    setSelectedType(template.summaryType);
    setTone(template.tone);
    setGranularity(template.granularity);
    setShowTemplateSelector(false);
    
    // Update summary name if not already set
    if (!summaryName || summaryName.startsWith('Summary for')) {
      const reportName = uploadedReports.find(r => r.uploadId === selectedUploadId)?.fileName;
      setSummaryName(`${template.name} - ${reportName || 'Report'}`);
    }
  };

  // Handle AI Enhanced toggle
  const handleAIToggle = async (checked: boolean) => {
    setUseAI(checked);
  };

  const handleGenerate = async () => {
    if (!selectedUploadId) {
      setError('Please select a report to generate summary from');
      return;
    }

    if (!summaryName.trim()) {
      setError('Please enter a summary name');
      return;
    }

    setIsGenerating(true);
    setProgress(0);
    setError('');

    try {
      // If AI is enabled, confirm and deduct tokens now
      if (useAI && onAIEnhancedSelect) {
        const confirmed = await onAIEnhancedSelect();
        if (!confirmed) {
          setIsGenerating(false);
          return;
        }
      }

      const response = await fetch('/api/summaries/generate', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          uploadId: selectedUploadId,
          name: summaryName,
          tone: tone,
          granularity: granularity,
          useAI: useAI,
          templateId: selectedTemplate?.id,
          templateSections: selectedTemplate?.sections,
          summaryType: selectedType
        }),
      });

      if (!response.ok) {
        const errorData = await response.json();
        throw new Error(errorData.error || 'Failed to generate summary');
      }

      const result = await response.json();
      
      if (result.useAI && result.tokenCost > 0) {
        setShowToast(true);
        setTimeout(() => setShowToast(false), 3000);
      }
      
      const progressInterval = setInterval(() => {
        setProgress(prev => {
          if (prev >= 100) {
            clearInterval(progressInterval);
            setIsGenerating(false);
            if (onSummaryGenerated) {
              onSummaryGenerated();
            }
            router.push(`/dashboard/summary/view?summaryId=${result.summaryId}`);
            return 100;
          }
          return prev + 10;
        });
      }, 200);

    } catch (error) {
      console.error('Generation error:', error);
      setError(error instanceof Error ? error.message : 'Failed to generate summary');
      setIsGenerating(false);
    }
  };

  // Filter templates by category
  const filteredTemplates = templates.filter(template => 
    templateCategory === 'all' || template.category === templateCategory
  );

  return (
    <>
      <Head>
        <title>Generate Summary - Enterprise Platform</title>
        <meta name="description" content="Generate AI-powered performance summaries" />
      </Head>
      
      <div className={styles.container}>
        <div className={styles.header}>
          <div className={styles.headerContent}>
            <div className={styles.headerInfo}>
              <h1>Generate Summary</h1>
              <p>Create AI-powered performance summaries with customizable options</p>
            </div>
            <div className={styles.headerActions}>
              <Link href="/dashboard/summary/templates" className={styles.actionLink}>
                📋 Manage Templates
              </Link>
              <Link href="/dashboard" className={styles.backButton}>
                ← Back to Dashboard
              </Link>
            </div>
          </div>
        </div>

        <div className={styles.content}>
          {error && (
            <div className={styles.errorMessage}>
              {error}
            </div>
          )}

          {/* Report Selection */}
          <div className={styles.typeSection}>
            <h2 className={styles.sectionTitle}>
              📊 Step 1: Select Report
            </h2>
            
            {uploadedReports.length === 0 ? (
              <div className={styles.noReports}>
                <p>No uploaded reports found. Please upload a report first.</p>
                <Link href="/reports/upload" className={styles.uploadButton}>
                  Upload Report
                </Link>
              </div>
            ) : (
              <div
                className={styles.reportList}
                style={uploadedReports.length > 5 ? { maxHeight: '240px', overflowY: 'auto' } : undefined}
              >
                {uploadedReports.map((report) => (
                  <div
                    key={report.uploadId}
                    className={`${styles.reportCard} ${selectedUploadId === report.uploadId ? styles.selected : ''}`}
                    onClick={() => {
                      setSelectedUploadId(report.uploadId);
                      if (!summaryName || summaryName.startsWith('Summary for')) {
                        setSummaryName(`Summary for ${report.fileName}`);
                      }
                    }}
                  >
                    <div style={{ display: 'flex', alignItems: 'flex-start', gap: '0.75rem' }}>
                      <input
                        type="radio"
                        name="reportSelection"
                        aria-label={`Select report ${report.fileName}`}
                        checked={selectedUploadId === report.uploadId}
                        onChange={() => {
                          setSelectedUploadId(report.uploadId);
                          if (!summaryName || summaryName.startsWith('Summary for')) {
                            setSummaryName(`Summary for ${report.fileName}`);
                          }
                        }}
                        style={{ marginTop: '0.25rem' }}
                      />
                      <div className={styles.reportInfo}>
                        <h4 className={styles.reportName}>{report.fileName}</h4>
                        <p className={styles.reportDetails}>
                          {report.industry} • {new Date(report.createdAt).toLocaleDateString()}
                        </p>
                        {report.description && (
                          <p className={styles.reportDescription}>{report.description}</p>
                        )}
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>

          {selectedUploadId && (
            <>
              {/* Template Selection */}
              <div className={styles.typeSection}>
                <h2 className={styles.sectionTitle}>
                  📋 Step 2: Choose Template (Optional)
                </h2>
                
                {selectedTemplate ? (
                  <div className={styles.selectedTemplateInfo}>
                    <div className={styles.templateInfoCard}>
                      <div className={styles.templateInfoHeader}>
                        <h3>{selectedTemplate.name}</h3>
                        <span className={styles.templateCategory}>{selectedTemplate.category}</span>
                      </div>
                      <p className={styles.templateDescription}>{selectedTemplate.description}</p>
                      <div className={styles.templateFeatures}>
                        {selectedTemplate.features.map((feature, idx) => (
                          <span key={idx} className={styles.featureTag}>✓ {feature}</span>
                        ))}
                      </div>
                      <button
                        className={styles.changeTemplateBtn}
                        onClick={() => setShowTemplateSelector(true)}
                      >
                        🔄 Change Template
                      </button>
                    </div>
                  </div>
                ) : (
                  <div className={styles.templatePrompt}>
                    <p>Start with a pre-configured template for faster setup</p>
                    <button
                      className={styles.selectTemplateBtn}
                      onClick={() => setShowTemplateSelector(true)}
                    >
                      📋 Select Template
                    </button>
                    <span className={styles.orText}>or continue with custom settings below</span>
                  </div>
                )}

                {/* Template Selector Modal */}
                {showTemplateSelector && (
                  <div className={styles.templateModal}>
                    <div className={styles.templateModalContent}>
                      <div className={styles.templateModalHeader}>
                        <h3>Select a Template</h3>
                        <button 
                          className={styles.closeModalBtn}
                          onClick={() => setShowTemplateSelector(false)}
                        >
                          ✕
                        </button>
                      </div>
                      
                      {/* Category Filter */}
                      <div className={styles.templateCategories}>
                        {['all', 'Executive', 'Marketing', 'Technical'].map(cat => (
                          <button
                            key={cat}
                            className={`${styles.categoryBtn} ${templateCategory === cat ? styles.active : ''}`}
                            onClick={() => setTemplateCategory(cat)}
                          >
                            {cat === 'all' ? 'All Templates' : cat}
                          </button>
                        ))}
                      </div>

                      {/* Template List */}
                      <div className={styles.templateList}>
                        {filteredTemplates.map(template => (
                          <div key={template.id} className={styles.templateItem}>
                            <div className={styles.templateItemInfo}>
                              <h4>{template.name}</h4>
                              <p>{template.description}</p>
                              <div className={styles.templateItemFeatures}>
                                {template.features.map((f, idx) => (
                                  <span key={idx} className={styles.miniFeature}>{f}</span>
                                ))}
                              </div>
                            </div>
                            <button
                              className={styles.useTemplateBtn}
                              onClick={() => applyTemplate(template)}
                            >
                              Use Template
                            </button>
                          </div>
                        ))}
                      </div>

                      <div className={styles.templateModalFooter}>
                        <button
                          className={styles.skipTemplateBtn}
                          onClick={() => {
                            setSelectedTemplate(null);
                            setShowTemplateSelector(false);
                          }}
                        >
                          Skip Template Selection
                        </button>
                      </div>
                    </div>
                  </div>
                )}
              </div>

              {/* Configuration Panel */}
              <div className={styles.configSection}>
                <h2 className={styles.sectionTitle}>
                  ⚙️ Step 3: Summary Configuration
                </h2>
                
                {selectedTemplate && (
                  <div className={styles.templateNotice}>
                    <span className={styles.noticeIcon}>📋</span>
                    <span>Configuration pre-filled from "{selectedTemplate.name}" template. You can modify as needed.</span>
                  </div>
                )}
                
                {!isLoadingBalance && tokenBalance !== undefined && (
                  <div style={{ 
                    padding: '0.75rem 1rem', 
                    background: '#f0f9ff', 
                    border: '1px solid #bfdbfe',
                    borderRadius: '6px', 
                    marginBottom: '1rem',
                    display: 'flex',
                    justifyContent: 'space-between',
                    alignItems: 'center'
                  }}>
                    <span style={{ fontWeight: 'bold' }}>💰 Available Tokens:</span>
                    <span style={{ fontSize: '1.1em', color: '#1e40af' }}>{tokenBalance}</span>
                  </div>
                )}

                <div className={styles.configGrid}>
                  <div className={styles.configGroup}>
                    <label htmlFor="summaryName" className={styles.configLabel}>
                      Summary Name *
                    </label>
                    <input
                      type="text"
                      id="summaryName"
                      value={summaryName}
                      onChange={(e) => setSummaryName(e.target.value)}
                      className={styles.configInput}
                      placeholder="Enter a descriptive name for your summary"
                    />
                  </div>

                  <div className={styles.configGroup}>
                    <label htmlFor="tone" className={styles.configLabel}>
                      Tone
                    </label>
                    <select
                      id="tone"
                      value={tone}
                      onChange={(e) => setTone(e.target.value)}
                      className={styles.configSelect}
                    >
                      <option value="professional">Professional</option>
                      <option value="casual">Casual</option>
                      <option value="technical">Technical</option>
                      <option value="executive">Executive</option>
                    </select>
                  </div>

                  <div className={styles.configGroup}>
                    <label htmlFor="granularity" className={styles.configLabel}>
                      Granularity
                    </label>
                    <select
                      id="granularity"
                      value={granularity}
                      onChange={(e) => setGranularity(e.target.value)}
                      className={styles.configSelect}
                    >
                      <option value="detailed">Detailed</option>
                      <option value="summary">Summary</option>
                      <option value="overview">Overview</option>
                    </select>
                  </div>

                  <div className={styles.configGroup}>
                    <label htmlFor="useAI" className={styles.configLabel}>
                      🤖 AI Enhancement
                    </label>
                    <div className={styles.aiToggle}>
                      <label className={styles.toggleLabel}>
                        <input
                          type="checkbox"
                          id="useAI"
                          checked={useAI}
                          onChange={(e) => handleAIToggle(e.target.checked)}
                          className={styles.toggleInput}
                        />
                        <span className={styles.toggleSlider}></span>
                        <span className={styles.toggleText}>
                          {useAI ? `AI Enhanced (${aiEnhancedCost} tokens)` : 'Standard Report'}
                          {!isLoadingBalance && tokenBalance < aiEnhancedCost && (
                            <span style={{ color: 'red', marginLeft: '0.5rem', fontSize: '0.85em' }}>
                              ⚠️ Insufficient Balance
                            </span>
                          )}
                        </span>
                      </label>
                      <p className={styles.aiDescription}>
                        {useAI 
                          ? 'Generate AI-powered insights and recommendations using advanced analysis'
                          : 'Generate standard report with basic metrics and insights'
                        }
                      </p>
                    </div>
                  </div>
                </div>
              </div>

              {/* Summary Type Selection */}
              <div className={styles.typeSection}>
                <h2 className={styles.sectionTitle}>
                  📋 Step 4: Select Summary Type
                </h2>
                <div className={styles.typeGrid}>
                  {summaryTypes.map(type => (
                    <div
                      key={type.id}
                      className={`${styles.typeCard} ${selectedType === type.id ? styles.selected : ''}`}
                      onClick={() => setSelectedType(type.id)}
                    >
                      <div className={styles.typeIcon}>
                        {type.icon}
                      </div>
                      <div className={styles.typeTitle}>{type.title}</div>
                      <div className={styles.typeDescription}>{type.description}</div>
                    </div>
                  ))}
                </div>
              </div>
            </>
          )}

          {/* Progress Indicator */}
          <div className={`${styles.progressSection} ${isGenerating ? styles.active : ''}`}>
            <div className={styles.progressHeader}>
              <div className={styles.progressTitle}>Generating Summary...</div>
              <div className={styles.progressPercentage}>{progress}%</div>
            </div>
            <div className={styles.progressBar}>
              <div 
                className={styles.progressFill}
                style={{ width: `${progress}%` }}
              ></div>
            </div>
            <div className={styles.progressSteps}>
              <span>Analyzing Data</span>
              <span>Generating Insights</span>
              <span>Creating Charts</span>
              <span>Finalizing Report</span>
            </div>
          </div>

          {/* Generation Controls */}
          <div className={styles.controlsSection}>
            <h2 className={styles.sectionTitle}>
              🚀 Generate Summary
            </h2>
            {selectedUploadId ? (
              <div className={styles.controlActions}>
                <button
                  className={styles.generateButton}
                  onClick={handleGenerate}
                  disabled={isGenerating || !summaryName.trim()}
                >
                  {isGenerating ? (
                    <>
                      <span>⏳</span>
                      Generating...
                    </>
                  ) : (
                    <>
                      <span>🚀</span>
                      Generate Summary
                      {selectedTemplate && <span className={styles.withTemplate}> (with {selectedTemplate.name})</span>}
                    </>
                  )}
                </button>
                <button 
                  className={styles.secondaryButton}
                  onClick={() => {
                    setSelectedUploadId(null);
                    setSummaryName('');
                    setSelectedTemplate(null);
                    setError('');
                  }}
                >
                  <span>🔄</span>
                  Reset All
                </button>
              </div>
            ) : (
              <div className={styles.controlActions}>
                <p className={styles.helperText}>Please complete the steps above to generate a summary.</p>
              </div>
            )}
          </div>
        </div>

        {/* Toast Notification */}
        {showToast && (
          <div className={styles.toast}>
            <div className={styles.toastContent}>
              <span className={styles.toastIcon}>💰</span>
              <span className={styles.toastMessage}>Consumed 50 tokens for AI enhancement</span>
            </div>
          </div>
        )}
      </div>
    </>
  );
}
import { useState, useRef } from 'react';
import Head from 'next/head';
import Link from 'next/link';
import { useRouter } from 'next/router';
import styles from '../../styles/reports/upload.module.css';
import { useFetchCurrentUser } from '../../hooks/useFetchCurrentUser';
import { useUser } from '../../context/UserContext';



interface UploadFormData {
  reportName: string;
  industry: string;
  dateRange: string;
  startDate: string;
  endDate: string;
  description: string;
  isPublic: boolean;
  autoProcess: boolean;
}

const industries = [
  'Technology',
  'Healthcare',
  'Finance',
  'Education',
  'Manufacturing',
  'Retail',
  'Consulting',
  'Real Estate',
  'Media & Entertainment',
  'Non-profit',
  'E-commerce',
  'SaaS',
  'Other'
];

export default function ReportUpload() {
  const router = useRouter();
  const fileInputRef = useRef<HTMLInputElement>(null);
  const [isDragging, setIsDragging] = useState(false);
  const [uploadProgress, setUploadProgress] = useState(0);
  const [isUploading, setIsUploading] = useState(false);
  const [selectedFile, setSelectedFile] = useState<File | null>(null);
  const [errors, setErrors] = useState<{ [key: string]: string }>({});
  
  const [formData, setFormData] = useState<UploadFormData>({
    reportName: '',
    industry: '',
    dateRange: '',
    startDate: '',
    endDate: '',
    description: '',
    isPublic: false,
    autoProcess: true
  });

  const {user, setUser} = useUser();
  
  useFetchCurrentUser();

  const handleInputChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement>) => {
    const { name, value, type } = e.target;
    const checked = (e.target as HTMLInputElement).checked;
    
    setFormData(prev => ({
      ...prev,
      [name]: type === 'checkbox' ? checked : value
    }));
    
    if (errors[name]) {
      setErrors(prev => ({ ...prev, [name]: '' }));
    }
  };

  const handleFileSelect = (file: File) => {
    if (file) {
      const validTypes = ['.csv', '.tsv', '.xlsx', '.xls'];
      const fileExtension = file.name.toLowerCase().substring(file.name.lastIndexOf('.'));
      
      if (!validTypes.includes(fileExtension)) {
        setErrors(prev => ({ ...prev, file: 'Please select a valid file type (CSV, TSV, XLSX, XLS)' }));
        return;
      }
      
      if (file.size > 50 * 1024 * 1024) { // 50MB limit
        setErrors(prev => ({ ...prev, file: 'File size must be less than 50MB' }));
        return;
      }
      
      setSelectedFile(file);
      setErrors(prev => ({ ...prev, file: '' }));
      
      // Auto-fill report name from filename
      const fileName = file.name.replace(/\.[^/.]+$/, "");
      setFormData(prev => ({ ...prev, reportName: fileName }));
    }
  };

  const handleDragOver = (e: React.DragEvent) => {
    e.preventDefault();
    setIsDragging(true);
  };

  const handleDragLeave = (e: React.DragEvent) => {
    e.preventDefault();
    setIsDragging(false);
  };

  const handleDrop = (e: React.DragEvent) => {
    e.preventDefault();
    setIsDragging(false);
    
    const files = e.dataTransfer.files;
    if (files.length > 0) {
      handleFileSelect(files[0]);
    }
  };

  const handleFileInputChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const files = e.target.files;
    if (files && files.length > 0) {
      handleFileSelect(files[0]);
    }
  };

  const validateForm = (): boolean => {
    const newErrors: { [key: string]: string } = {};

    if (!selectedFile) {
      newErrors.file = 'Please select a file to upload';
    }

    if (!formData.reportName.trim()) {
      newErrors.reportName = 'Report name is required';
    }

    if (!formData.industry) {
      newErrors.industry = 'Industry is required';
    }

    if (!formData.startDate) {
      newErrors.startDate = 'Start date is required';
    }

    if (!formData.endDate) {
      newErrors.endDate = 'End date is required';
    }

    if (formData.startDate && formData.endDate && new Date(formData.startDate) > new Date(formData.endDate)) {
      newErrors.endDate = 'End date must be after start date';
    }

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const handleSubmit = async (e: React.FormEvent) => {

    e.preventDefault();
    
    if (!validateForm() || !selectedFile) return;
    
    setIsUploading(true);
    setUploadProgress(0);

    const payload = new FormData();

    payload.append('file', selectedFile);
    payload.append('reportName', formData.reportName);
    payload.append('industry', formData.industry);
    payload.append('description', formData.description);
    payload.append('startDate', formData.startDate);
    payload.append('endDate', formData.endDate);
    payload.append('isPublic', String(formData.isPublic));
    payload.append('autoProcess', String(formData.autoProcess));

     try {
        const response = await fetch('/api/reports/upload', {
          method: 'POST',
          body: payload,
          //  No need to set Content-Type; the browser adds the correct boundary.
        });

        if (!response.ok) {
          throw new Error(`Upload failed: ${response.statusText}`);
        }

        setUploadProgress(100);
        setIsUploading(false);
        
        // Get the response data to extract upload ID
        const responseData = await response.json();
        console.log('Upload response:', responseData);
        
        // Redirect to summary generation page with upload ID
        router.push(`/dashboard/summary/generate?uploadId=${responseData.uploadId || 'latest'}`);
  } 
  catch (err) {
    console.error(err);
    setIsUploading(false);
    setErrors(prev => ({ ...prev, file: 'Upload failed. Please try again.' }));
  }
};





    
    // // Simulate upload progress
    // const progressInterval = setInterval(() => {
    //   setUploadProgress(prev => {
    //     if (prev >= 90) {
    //       clearInterval(progressInterval);
    //       return 90;
    //     }
    //     return prev + 10;
    //   });
    // }, 200);
    
    // // Simulate API call
    // await new Promise(resolve => setTimeout(resolve, 3000));
    
    // clearInterval(progressInterval);
    // setUploadProgress(100);
    
    // // Simulate processing delay
    // await new Promise(resolve => setTimeout(resolve, 1000));
    
    // setIsUploading(false);
    
    // // Redirect to validation page
    // router.push('/reports/validation?status=success');
  ;

  const formatFileSize = (bytes: number): string => {
    if (bytes === 0) return '0 Bytes';
    const k = 1024;
    const sizes = ['Bytes', 'KB', 'MB', 'GB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
  };

  return (
    <>
      <Head>
        <title>Upload Report - Enterprise Platform</title>
        <meta name="description" content="Upload your ad performance reports for analysis" />
      </Head>
      
      <div className={styles.container}>
        <div className={styles.header}>
          <div className={styles.headerContent}>
            <div className={styles.headerIcon}>
              📊
            </div>
            <div className={styles.headerInfo}>
              <h1>Upload Report</h1>
              <p>Upload your ad performance reports for comprehensive analysis and insights</p>
            </div>
          </div>
        </div>

        <div className={styles.content}>
          <div className={styles.section}>
            <h2 className={styles.sectionTitle}>
              <span className={styles.sectionIcon}>📁</span>
              File Upload
            </h2>
            
            <div
              className={`${styles.uploadArea} ${isDragging ? styles.dragover : ''}`}
              onDragOver={handleDragOver}
              onDragLeave={handleDragLeave}
              onDrop={handleDrop}
              onClick={() => fileInputRef.current?.click()}
            >
              <div className={styles.uploadIcon}>
                📤
              </div>
              <div className={styles.uploadTitle}>
                Drop your file here or click to browse
              </div>
              <div className={styles.uploadSubtitle}>
                Upload your ad performance report in CSV, TSV, or Excel format
              </div>
              
              <div className={styles.fileTypes}>
                <span className={styles.fileType}>CSV</span>
                <span className={styles.fileType}>TSV</span>
                <span className={styles.fileType}>XLSX</span>
                <span className={styles.fileType}>XLS</span>
              </div>
              
              <button className={styles.uploadButton}>
                Choose File
              </button>
              
              <input
                ref={fileInputRef}
                type="file"
                className={styles.fileInput}
                accept=".csv,.tsv,.xlsx,.xls"
                onChange={handleFileInputChange}
              />
            </div>

            {errors.file && <div className={styles.errorMessage}>{errors.file}</div>}

            {selectedFile && (
              <div className={styles.filePreview}>
                <div className={styles.fileInfo}>
                  <div className={styles.fileIcon}>
                    📄
                  </div>
                  <div className={styles.fileDetails}>
                    <h4>{selectedFile.name}</h4>
                    <p>{formatFileSize(selectedFile.size)} • {selectedFile.type || 'Unknown type'}</p>
                  </div>
                </div>
                
                {isUploading && (
                  <div>
                    <div className={styles.progressBar}>
                      <div 
                        className={styles.progressFill} 
                        style={{ width: `${uploadProgress}%` }}
                      ></div>
                    </div>
                    <div className={styles.progressText}>
                      {uploadProgress < 100 ? 'Uploading...' : 'Processing...'}
                    </div>
                  </div>
                )}
              </div>
            )}

            <div className={styles.requirements}>
              <h4>File Requirements</h4>
              <ul className={styles.requirementsList}>
                <li>Maximum file size: 50MB</li>
                <li>Supported formats: CSV, TSV, XLSX, XLS</li>
                <li>Required columns: Name, Status, Budget, Clicks, Cost, Total Revenue</li>
                <li>Data should include campaign performance metrics</li>
                <li>First row should contain column headers</li>
              </ul>
            </div>
          </div>

          <div className={styles.section}>
            <h2 className={styles.sectionTitle}>
              <span className={styles.sectionIcon}>📝</span>
              Report Details
            </h2>
            
            <form className={styles.form} onSubmit={handleSubmit}>
              <div className={styles.formGroup}>
                <label htmlFor="reportName" className={styles.label}>
                  Report Name *
                </label>
                <input
                  type="text"
                  id="reportName"
                  name="reportName"
                  value={formData.reportName}
                  onChange={handleInputChange}
                  className={styles.input}
                  placeholder="Enter a descriptive name for your report"
                />
                {errors.reportName && <div className={styles.errorMessage}>{errors.reportName}</div>}
              </div>

              <div className={styles.formGroup}>
                <label htmlFor="industry" className={styles.label}>
                  Industry *
                </label>
                <select
                  id="industry"
                  name="industry"
                  value={formData.industry}
                  onChange={handleInputChange}
                  className={styles.select}
                >
                  <option value="">Select industry</option>
                  {industries.map(industry => (
                    <option key={industry} value={industry}>{industry}</option>
                  ))}
                </select>
                {errors.industry && <div className={styles.errorMessage}>{errors.industry}</div>}
              </div>

              <div className={styles.formGroup}>
                <label htmlFor="description" className={styles.label}>
                  Description
                </label>
                <textarea
                  id="description"
                  name="description"
                  value={formData.description}
                  onChange={handleInputChange}
                  className={styles.input}
                  placeholder="Describe the campaign or report context"
                  rows={3}
                />
              </div>

              <div className={styles.dateInputs}>
                <div className={styles.formGroup}>
                  <label htmlFor="startDate" className={styles.label}>
                    Start Date *
                  </label>
                  <input
                    type="date"
                    id="startDate"
                    name="startDate"
                    value={formData.startDate}
                    onChange={handleInputChange}
                    className={styles.input}
                  />
                  {errors.startDate && <div className={styles.errorMessage}>{errors.startDate}</div>}
                </div>

                <div className={styles.formGroup}>
                  <label htmlFor="endDate" className={styles.label}>
                    End Date *
                  </label>
                  <input
                    type="date"
                    id="endDate"
                    name="endDate"
                    value={formData.endDate}
                    onChange={handleInputChange}
                    className={styles.input}
                  />
                  {errors.endDate && <div className={styles.errorMessage}>{errors.endDate}</div>}
                </div>
              </div>

              <div className={styles.checkboxGroup}>
                <input
                  type="checkbox"
                  id="isPublic"
                  name="isPublic"
                  checked={formData.isPublic}
                  onChange={handleInputChange}
                  className={styles.checkbox}
                />
                <label htmlFor="isPublic" className={styles.checkboxLabel}>
                  Make this report public (visible to team members)
                </label>
              </div>

              <div className={styles.checkboxGroup}>
                <input
                  type="checkbox"
                  id="autoProcess"
                  name="autoProcess"
                  checked={formData.autoProcess}
                  onChange={handleInputChange}
                  className={styles.checkbox}
                />
                <label htmlFor="autoProcess" className={styles.checkboxLabel}>
                  Automatically process and analyze data
                </label>
              </div>

              <button
                type="submit"
                className={styles.submitButton}
                disabled={isUploading || !selectedFile}
              >
                {isUploading ? (
                  <>
                    <span className={styles.loading}></span>
                    {uploadProgress < 100 ? 'Uploading...' : 'Processing...'}
                  </>
                ) : (
                  'Upload Report'
                )}
              </button>
            </form>
          </div>
        </div>
      </div>
    </>
  );
}

import { useState } from 'react';
import Head from 'next/head';
import Link from 'next/link';
import styles from '../styles/auth/signup.module.css';
import { useRouter } from 'next/router';


interface FormData {
  firstName: string;
  lastName: string;
  email: string;
  password: string;
  confirmPassword: string;
  companyName: string;
  industry: string;
  role: string;
  companySize: string;
  acceptTerms: boolean;
  marketingEmails: boolean;
  productUpdates: boolean;
}

const industries = ['Technology', 'Healthcare', 'Finance', 'Education', 'Manufacturing', 'Retail', 'Consulting', 'Real Estate', 'Media & Entertainment', 'Non-profit', 'Other'];
const roles = ['CEO/Founder', 'CTO/Technical Lead', 'Product Manager', 'Marketing Manager', 'Sales Manager', 'HR Manager', 'Operations Manager', 'Developer', 'Designer', 'Analyst', 'Other'];
const companySizes = ['1-10 employees', '11-50 employees', '51-200 employees', '201-500 employees', '501-1000 employees', '1000+ employees'];

export default function SignUp() {
  const [currentStep, setCurrentStep] = useState(1);
  const [isLoading, setIsLoading] = useState(false);
  const [isComplete, setIsComplete] = useState(false);
  const [errors, setErrors] = useState<{ [key: string]: string }>({});

  const router = useRouter();
  
  const [formData, setFormData] = useState<FormData>({
    firstName: '',
    lastName: '',
    email: '',
    password: '',
    confirmPassword: '',
    companyName: '',
    industry: '',
    role: '',
    companySize: '',
    acceptTerms: false,
    marketingEmails: true,
    productUpdates: true
  });

  const handleInputChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>) => {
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

  const validateStep = (step: number): boolean => {
    const newErrors: { [key: string]: string } = {};

    if (step === 1) {
      if (!formData.firstName) newErrors.firstName = 'First name is required';
      if (!formData.lastName) newErrors.lastName = 'Last name is required';
      if (!formData.email) newErrors.email = 'Email is required';
      else if (!/\S+@\S+\.\S+/.test(formData.email)) newErrors.email = 'Email is invalid';
      if (!formData.password) newErrors.password = 'Password is required';
      else if (formData.password.length < 8) newErrors.password = 'Password must be at least 8 characters';
      if (formData.password !== formData.confirmPassword) newErrors.confirmPassword = 'Passwords do not match';
    }

    if (step === 2) {
      if (!formData.companyName) newErrors.companyName = 'Company name is required';
      if (!formData.industry) newErrors.industry = 'Industry is required';
      if (!formData.role) newErrors.role = 'Role is required';
      if (!formData.companySize) newErrors.companySize = 'Company size is required';
    }

    if (step === 3) {
      if (!formData.acceptTerms) newErrors.acceptTerms = 'You must accept the terms and conditions';
    }

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const nextStep = () => {
    if (validateStep(currentStep)) {
      setCurrentStep(prev => Math.min(prev + 1, 3));
    }
  };

  const prevStep = () => {
    setCurrentStep(prev => Math.max(prev - 1, 1));
  };

  const handleSubmit = async () => {
    if (!validateStep(3)) return;

    try {
      const response = await fetch("/api/auth/signup",{
        method:"POST",
        headers:{
          'Content-Type': 'application/json'
        },
        body:JSON.stringify({
          displayName: formData.firstName + " " + formData.lastName,
          email: formData.email,
          password: formData.password,
          mfaEnabled: false,
          role: formData.role,

          organization:{
            
            name: formData.companyName,
            defaultIndustry: formData.industry,
            retentionDays: 0,
            staffSize: formData.companySize

          },

          timezone:"TIMEZONE A",
          

          
        })
      });

      if (response.ok){
        // window.alert("LOGIN SUCCESSFUL");
        // window.alert("Signup successful.")
        router.push("/login")
      }
      else{
        
        const errorMessage = await response.text();
        
        console.error("User signup failed", errorMessage);
        // window.alert("Login details incorrect.")
      }


      
    } catch (error) {
      
    }
    
    setIsLoading(true);
    await new Promise(resolve => setTimeout(resolve, 3000));
    setIsLoading(false);
    setIsComplete(true);
  };

  const getPasswordStrength = (password: string) => {
    if (password.length === 0) return { strength: '', class: '' };
    if (password.length < 6) return { strength: 'Weak', class: 'weak' };
    if (password.length < 8) return { strength: 'Fair', class: 'fair' };
    if (password.length < 10) return { strength: 'Good', class: 'good' };
    return { strength: 'Strong', class: 'strong' };
  };

  const passwordStrength = getPasswordStrength(formData.password);

  if (isComplete) {
    return (
      <>
        <Head>
          <title>Account Created - Enterprise Platform</title>
        </Head>
        <div className={styles.container}>
          <div className={styles.card}>
            <div className={styles.verificationSection}>
              <div className={styles.verificationIcon}>✓</div>
              <h2 className={styles.verificationTitle}>Account Created Successfully!</h2>
              <p className={styles.verificationText}>
                We've sent a verification email to <strong>{formData.email}</strong>. 
                Please check your inbox and click the verification link to activate your account.
              </p>
            </div>
            <div className={styles.footer}>
              Already have an account? 
              <Link href="/signin" className={styles.signinLink}>
                Sign in
              </Link>
            </div>
          </div>
        </div>
      </>
    );
  }

  return (
    <>
      <Head>
        <title>Sign Up - Enterprise Platform</title>
        <meta name="description" content="Create your enterprise account" />
      </Head>
      
      <div className={styles.container}>
        <div className={styles.card}>
          <div className={styles.header}>
            <div className={styles.logo}>EP</div>
            <h1 className={styles.title}>Create your account</h1>
            <p className={styles.subtitle}>Join thousands of enterprises using our platform</p>
          </div>

          <div className={styles.progressBar}>
            <div className={styles.progressStep}>
              <div className={`${styles.stepIndicator} ${currentStep >= 1 ? styles.active : ''} ${currentStep > 1 ? styles.completed : ''}`}>
                {currentStep > 1 ? '✓' : '1'}
              </div>
              <div className={`${styles.stepLabel} ${currentStep >= 1 ? styles.active : ''}`}>Basic Info</div>
            </div>
            <div className={styles.progressStep}>
              <div className={`${styles.stepIndicator} ${currentStep >= 2 ? styles.active : ''} ${currentStep > 2 ? styles.completed : ''}`}>
                {currentStep > 2 ? '✓' : '2'}
              </div>
              <div className={`${styles.stepLabel} ${currentStep >= 2 ? styles.active : ''}`}>Company</div>
            </div>
            <div className={styles.progressStep}>
              <div className={`${styles.stepIndicator} ${currentStep >= 3 ? styles.active : ''}`}>3</div>
              <div className={`${styles.stepLabel} ${currentStep >= 3 ? styles.active : ''}`}>Preferences</div>
            </div>
          </div>

          <form className={styles.form} onSubmit={(e) => e.preventDefault()}>
            {currentStep === 1 && (
              <>
                <div className={styles.formRow}>
                  <div className={styles.formGroup}>
                    <label htmlFor="firstName" className={styles.label}>First name</label>
                    <input
                      type="text"
                      id="firstName"
                      name="firstName"
                      value={formData.firstName}
                      onChange={handleInputChange}
                      className={`${styles.input} ${errors.firstName ? styles.error : ''}`}
                      placeholder="Enter your first name"
                    />
                    {errors.firstName && <div className={styles.errorMessage}>{errors.firstName}</div>}
                  </div>
                  <div className={styles.formGroup}>
                    <label htmlFor="lastName" className={styles.label}>Last name</label>
                    <input
                      type="text"
                      id="lastName"
                      name="lastName"
                      value={formData.lastName}
                      onChange={handleInputChange}
                      className={`${styles.input} ${errors.lastName ? styles.error : ''}`}
                      placeholder="Enter your last name"
                    />
                    {errors.lastName && <div className={styles.errorMessage}>{errors.lastName}</div>}
                  </div>
                </div>

                <div className={styles.formGroup}>
                  <label htmlFor="email" className={styles.label}>Email address</label>
                  <input
                    type="email"
                    id="email"
                    name="email"
                    value={formData.email}
                    onChange={handleInputChange}
                    className={`${styles.input} ${errors.email ? styles.error : ''}`}
                    placeholder="Enter your email address"
                  />
                  {errors.email && <div className={styles.errorMessage}>{errors.email}</div>}
                </div>

                <div className={styles.formGroup}>
                  <label htmlFor="password" className={styles.label}>Password</label>
                  <input
                    type="password"
                    id="password"
                    name="password"
                    value={formData.password}
                    onChange={handleInputChange}
                    className={`${styles.input} ${errors.password ? styles.error : ''}`}
                    placeholder="Create a strong password"
                  />
                  {formData.password && (
                    <div className={styles.passwordStrength}>
                      <div className={styles.strengthBar}>
                        <div className={`${styles.strengthFill} ${passwordStrength.class}`}></div>
                      </div>
                      <div className={styles.strengthText}>{passwordStrength.strength}</div>
                    </div>
                  )}
                  {errors.password && <div className={styles.errorMessage}>{errors.password}</div>}
                </div>

                <div className={styles.formGroup}>
                  <label htmlFor="confirmPassword" className={styles.label}>Confirm password</label>
                  <input
                    type="password"
                    id="confirmPassword"
                    name="confirmPassword"
                    value={formData.confirmPassword}
                    onChange={handleInputChange}
                    className={`${styles.input} ${errors.confirmPassword ? styles.error : ''}`}
                    placeholder="Confirm your password"
                  />
                  {errors.confirmPassword && <div className={styles.errorMessage}>{errors.confirmPassword}</div>}
                </div>
              </>
            )}

            {currentStep === 2 && (
              <>
                <div className={styles.formGroup}>
                  <label htmlFor="companyName" className={styles.label}>Company name</label>
                  <input
                    type="text"
                    id="companyName"
                    name="companyName"
                    value={formData.companyName}
                    onChange={handleInputChange}
                    className={`${styles.input} ${errors.companyName ? styles.error : ''}`}
                    placeholder="Enter your company name"
                  />
                  {errors.companyName && <div className={styles.errorMessage}>{errors.companyName}</div>}
                </div>

                <div className={styles.formRow}>
                  <div className={styles.formGroup}>
                    <label htmlFor="industry" className={styles.label}>Industry</label>
                    <select
                      id="industry"
                      name="industry"
                      value={formData.industry}
                      onChange={handleInputChange}
                      className={`${styles.select} ${errors.industry ? styles.error : ''}`}
                    >
                      <option value="">Select industry</option>
                      {industries.map(industry => (
                        <option key={industry} value={industry}>{industry}</option>
                      ))}
                    </select>
                    {errors.industry && <div className={styles.errorMessage}>{errors.industry}</div>}
                  </div>
                  <div className={styles.formGroup}>
                    <label htmlFor="role" className={styles.label}>Your role</label>
                    <select
                      id="role"
                      name="role"
                      value={formData.role}
                      onChange={handleInputChange}
                      className={`${styles.select} ${errors.role ? styles.error : ''}`}
                    >
                      <option value="">Select role</option>
                      {roles.map(role => (
                        <option key={role} value={role}>{role}</option>
                      ))}
                    </select>
                    {errors.role && <div className={styles.errorMessage}>{errors.role}</div>}
                  </div>
                </div>

                <div className={styles.formGroup}>
                  <label htmlFor="companySize" className={styles.label}>Company size</label>
                  <select
                    id="companySize"
                    name="companySize"
                    value={formData.companySize}
                    onChange={handleInputChange}
                    className={`${styles.select} ${errors.companySize ? styles.error : ''}`}
                  >
                    <option value="">Select company size</option>
                    {companySizes.map(size => (
                      <option key={size} value={size}>{size}</option>
                    ))}
                  </select>
                  {errors.companySize && <div className={styles.errorMessage}>{errors.companySize}</div>}
                </div>
              </>
            )}

            {currentStep === 3 && (
              <>
                <div className={styles.checkboxGroup}>
                  <input
                    type="checkbox"
                    id="acceptTerms"
                    name="acceptTerms"
                    checked={formData.acceptTerms}
                    onChange={handleInputChange}
                    className={styles.checkbox}
                  />
                  <label htmlFor="acceptTerms" className={styles.checkboxLabel}>
                    I agree to the <Link href="/terms" className={styles.termsLink}>Terms of Service</Link> and{' '}
                    <Link href="/privacy" className={styles.termsLink}>Privacy Policy</Link>
                  </label>
                </div>
                {errors.acceptTerms && <div className={styles.errorMessage}>{errors.acceptTerms}</div>}

                <div className={styles.checkboxGroup}>
                  <input
                    type="checkbox"
                    id="marketingEmails"
                    name="marketingEmails"
                    checked={formData.marketingEmails}
                    onChange={handleInputChange}
                    className={styles.checkbox}
                  />
                  <label htmlFor="marketingEmails" className={styles.checkboxLabel}>
                    Send me marketing emails about new features and updates
                  </label>
                </div>

                <div className={styles.checkboxGroup}>
                  <input
                    type="checkbox"
                    id="productUpdates"
                    name="productUpdates"
                    checked={formData.productUpdates}
                    onChange={handleInputChange}
                    className={styles.checkbox}
                  />
                  <label htmlFor="productUpdates" className={styles.checkboxLabel}>
                    Send me product updates and announcements
                  </label>
                </div>
              </>
            )}

            <div className={styles.navigation}>
              {currentStep > 1 && (
                <button
                  type="button"
                  onClick={prevStep}
                  className={`${styles.button} ${styles.secondaryButton}`}
                >
                  Back
                </button>
              )}
              
              {currentStep < 3 ? (
                <button
                  type="button"
                  onClick={nextStep}
                  className={`${styles.button} ${styles.primaryButton}`}
                >
                  Next
                </button>
              ) : (
                <button
                  type="button"
                  onClick={handleSubmit}
                  disabled={isLoading}
                  className={`${styles.button} ${styles.primaryButton}`}
                >
                  {isLoading ? (
                    <>
                      <span className={styles.loading}></span>
                      Creating account...
                    </>
                  ) : (
                    'Create account'
                  )}
                </button>
              )}
            </div>
          </form>

          <div className={styles.footer}>
            Already have an account? 
            <Link href="/signin" className={styles.signinLink}>
              Sign in
            </Link>
          </div>
        </div>
      </div>
    </>
  );
}

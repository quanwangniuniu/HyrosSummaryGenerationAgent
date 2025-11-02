// pages/share/[token].tsx
import { useRouter } from 'next/router';
import { useEffect, useState } from 'react';
// import SummaryView from '../../dashboard/summary';
import SummaryView from '../dashboard/summary/view';
import { apiRequest } from '../../utils/api';

export default function SharePage() {
  const router = useRouter();
  const { token } = router.query;

  const [summary, setSummary] = useState<any>(null);
  const [error, setError] = useState<string>('');
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    if (!token) return;

    const fetchSharedSummary = async () => {
      try {

        const tokenRes = await apiRequest(`/share-links/token/${token}`);

        if (!tokenRes.ok) throw new Error('Invalid or expired link');

        const tokenData = await tokenRes.json();

        const summaryId = tokenData.summaryId;

        const summaryRes = await apiRequest(`/summaries/public/${token}`);

        if (!summaryRes.ok) throw new Error('Failed to fetch summary');

        const summaryData = await summaryRes.json();

        setSummary(summaryData.summary);
        
      } catch (err) {
        console.error(err);

        setError('Unable to load shared summary');
      } finally {
        setIsLoading(false);
      }
    };

    fetchSharedSummary();
  }, [token]);

  if (isLoading) return <div>Loading summary...</div>;
  if (error) return <div>{error}</div>;
  if (!summary) return <div>Summary not found</div>;

  if(!token)return<div>Loading share token...</div>;

  return <SummaryView initialSummary={summary} shareToken={token as string} />;
}

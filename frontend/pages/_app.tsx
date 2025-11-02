import type { AppProps } from 'next/app';
import '../styles/globals.css';
import { UserProvider } from '../context/UserContext';
import { useState, useEffect } from 'react';
import { initializeApiUrl } from '../utils/api';

export default function App({ Component, pageProps }: AppProps) {
  const [apiReady, setApiReady] = useState(false);

  useEffect(() => {
    // If NEXT_PUBLIC_API_URL is already set, skip ngrok detection
    if (process.env.NEXT_PUBLIC_API_URL) {
      setApiReady(true);
      return;
    }

    // Otherwise, fetch ngrok URL and cache it
    initializeApiUrl()
      .then(() => setApiReady(true))
      .catch(() => setApiReady(true)); // fail gracefully
  }, []);

  if (!apiReady) {
    return <div>Loading...</div>; // or a nicer spinner
  }

  return (
    <UserProvider>
      <Component {...pageProps} />
    </UserProvider>
  );
}

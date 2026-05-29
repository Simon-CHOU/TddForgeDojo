import { useState, useEffect } from 'react';
import type { ChallengeSummary } from './api/types';
import { listChallenges, startSession } from './api/client';
import { ChallengeList } from './components/ChallengeList';
import { SessionView } from './components/SessionView';

function App() {
  const [challenges, setChallenges] = useState<ChallengeSummary[]>([]);
  const [sessionId, setSessionId] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    listChallenges()
      .then(setChallenges)
      .catch(() => setError('Failed to load challenges. Is the backend running on port 8981?'))
      .finally(() => setLoading(false));
  }, []);

  const handleSelectChallenge = async (challengeId: string) => {
    const status = await startSession(challengeId);
    setSessionId(status.sessionId);
  };

  const handleBack = () => setSessionId(null);

  if (sessionId) {
    return <SessionView sessionId={sessionId} onBack={handleBack} />;
  }

  if (loading) {
    return (
      <div style={{ padding: '80px', textAlign: 'center', color: '#6b7280' }}>
        Loading challenges...
      </div>
    );
  }

  if (error) {
    return (
      <div style={{ padding: '80px', textAlign: 'center', color: '#c81e1e' }}>
        {error}
      </div>
    );
  }

  return <ChallengeList challenges={challenges} onSelect={handleSelectChallenge} />;
}

export default App;

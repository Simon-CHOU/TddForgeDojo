import { useState, useEffect, useCallback } from 'react';
import type { SessionStatus, SubmissionResponse } from '../api/types';
import { getSessionStatus, submitTest, submitCode, submitRefactor } from '../api/client';
import { StateBadge } from './StateBadge';
import { CodeEditor } from './CodeEditor';
import { FeedbackPanel } from './FeedbackPanel';
import { TransitionLog } from './TransitionLog';

export function SessionView({
  sessionId,
  onBack,
}: {
  sessionId: string;
  onBack: () => void;
}) {
  const [status, setStatus] = useState<SessionStatus | null>(null);
  const [feedback, setFeedback] = useState<SubmissionResponse | null>(null);
  const [loading, setLoading] = useState(false);

  const refresh = useCallback(async () => {
    const s = await getSessionStatus(sessionId);
    setStatus(s);
  }, [sessionId]);

  useEffect(() => {
    refresh();
  }, [refresh]);

  const handleSubmit = useCallback(
    async (code: string) => {
      setLoading(true);
      setFeedback(null);
      try {
        let response: SubmissionResponse;
        const s = status!.currentState;
        if (s === 'RED') {
          response = await submitTest(sessionId, code);
        } else if (s === 'GREEN') {
          response = await submitCode(sessionId, code);
        } else {
          response = await submitRefactor(sessionId, code);
        }
        setFeedback(response);
        await refresh();
      } catch {
        setFeedback({
          accepted: false,
          newState: status!.currentState,
          message: 'Network error — please try again.',
          severity: 'ERROR',
          suggestions: [],
        });
      } finally {
        setLoading(false);
      }
    },
    [sessionId, status, refresh]
  );

  if (!status) return <div style={{ padding: '40px', color: '#6b7280' }}>Loading...</div>;

  const phaseLabels: Record<string, { label: string; placeholder: string; getInitialCode: () => string }> = {
    RED: {
      label: 'Write a failing test (RED phase)',
      placeholder:
        'Write a JUnit 5 test for the current story.\nThe test should FAIL because the feature is not implemented yet.',
      getInitialCode: () => status!.testCodeTemplate,
    },
    GREEN: {
      label: 'Write production code (GREEN phase)',
      placeholder:
        'Write the minimum production code to make the test pass.\nNo more, no less.',
      getInitialCode: () =>
        `public class ${status!.productionClassName} {\n    // TODO: implement to make the test pass\n}`,
    },
    REFACTOR: {
      label: 'Refactor your code (REFACTOR phase)',
      placeholder:
        'Improve your code structure.\nKeep the tests GREEN — do not change behavior.',
      getInitialCode: () => '',
    },
    COMPLETED: {
      label: 'Challenge completed!',
      placeholder: '',
      getInitialCode: () => '',
    },
  };

  const phase = phaseLabels[status.currentState];

  return (
    <div style={{ maxWidth: '800px', margin: '40px auto', padding: '0 20px' }}>
      <div style={{ display: 'flex', alignItems: 'center', gap: '16px', marginBottom: '24px' }}>
        <button
          onClick={onBack}
          style={{
            background: 'none',
            border: '1px solid #d1d5db',
            borderRadius: '8px',
            padding: '6px 14px',
            cursor: 'pointer',
            color: '#6b7280',
          }}
        >
          ← Back
        </button>
        <div style={{ flex: 1 }}>
          <h2 style={{ margin: 0, color: '#1f2937' }}>
            {status.currentStoryTitle}
          </h2>
          <p style={{ margin: '4px 0 0', color: '#6b7280', fontSize: '14px' }}>
            Story {status.storyIndex + 1} of {status.totalStories}
          </p>
        </div>
        <StateBadge state={status.currentState} />
      </div>

      {status.currentState !== 'COMPLETED' && (
        <div
          style={{
            padding: '16px 20px',
            background: '#f3f4f6',
            borderRadius: '8px',
            marginBottom: '20px',
            color: '#4b5563',
            lineHeight: 1.6,
          }}
        >
          {status.currentStoryDescription}
        </div>
      )}

      {status.completed && (
        <div
          style={{
            padding: '24px',
            background: '#def7ec',
            borderRadius: '12px',
            textAlign: 'center',
            marginBottom: '20px',
          }}
        >
          <h3 style={{ color: '#03543f', margin: 0 }}>
            All stories completed!
          </h3>
          <p style={{ color: '#03543f', marginTop: '8px' }}>
            You've successfully completed the TDD cycle for all stories.
          </p>
        </div>
      )}

      {status.currentState !== 'COMPLETED' && (
        <CodeEditor
          key={`${status.currentState}-${status.storyIndex}`}
          label={phase.label}
          placeholder={phase.placeholder}
          initialCode={phase.getInitialCode()}
          onSubmit={handleSubmit}
          loading={loading}
        />
      )}

      {feedback && (
        <FeedbackPanel
          message={feedback.message}
          severity={feedback.severity}
          suggestions={feedback.suggestions}
        />
      )}

      <TransitionLog transitions={status.transitionLog} />
    </div>
  );
}

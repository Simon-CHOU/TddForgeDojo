import type { FeedbackSeverity } from '../api/types';

const COLORS: Record<FeedbackSeverity, string> = {
  POSITIVE: '#03543f',
  GUIDANCE: '#1e429f',
  WARNING: '#92400e',
  ERROR: '#c81e1e',
};

const BGS: Record<FeedbackSeverity, string> = {
  POSITIVE: '#def7ec',
  GUIDANCE: '#e1effe',
  WARNING: '#fef3c7',
  ERROR: '#fde8e8',
};

interface Props {
  message: string;
  severity: FeedbackSeverity;
  suggestions: string[];
}

export function FeedbackPanel({ message, severity, suggestions }: Props) {
  if (!message) return null;
  return (
    <div
      style={{
        background: BGS[severity],
        borderLeft: `4px solid ${COLORS[severity]}`,
        padding: '16px 20px',
        borderRadius: '0 8px 8px 0',
        marginTop: '16px',
      }}
    >
      <p style={{ margin: 0, color: COLORS[severity], fontWeight: 600 }}>
        {message}
      </p>
      {suggestions.length > 0 && (
        <ul style={{ margin: '10px 0 0', paddingLeft: '20px' }}>
          {suggestions.map((s, i) => (
            <li key={i} style={{ color: '#374151', marginBottom: '4px' }}>
              {s}
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}

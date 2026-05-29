import type { ChallengeSummary } from '../api/types';

export function ChallengeList({
  challenges,
  onSelect,
}: {
  challenges: ChallengeSummary[];
  onSelect: (id: string) => void;
}) {
  return (
    <div style={{ maxWidth: '640px', margin: '80px auto', padding: '0 20px' }}>
      <h1 style={{ fontSize: '28px', color: '#1f2937', marginBottom: '8px' }}>
        TDD Agile Coach
      </h1>
      <p style={{ color: '#6b7280', marginBottom: '32px' }}>
        Select a challenge to begin your TDD training session.
      </p>
      {challenges.map((c) => (
        <div
          key={c.id}
          onClick={() => onSelect(c.id)}
          style={{
            padding: '20px 24px',
            marginBottom: '12px',
            background: '#fff',
            border: '1px solid #e5e7eb',
            borderRadius: '12px',
            cursor: 'pointer',
            transition: 'box-shadow 0.15s',
          }}
          onMouseEnter={(e) =>
            (e.currentTarget.style.boxShadow = '0 4px 12px rgba(0,0,0,0.08)')
          }
          onMouseLeave={(e) =>
            (e.currentTarget.style.boxShadow = 'none')
          }
        >
          <h3 style={{ margin: 0, color: '#1f2937' }}>{c.title}</h3>
          <p style={{ margin: '6px 0 0', color: '#6b7280', fontSize: '14px' }}>
            {c.stories} user stories
          </p>
        </div>
      ))}
    </div>
  );
}

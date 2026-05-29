import type { TddState } from '../api/types';

const COLORS: Record<TddState, { bg: string; text: string; label: string }> = {
  RED: { bg: '#fde8e8', text: '#c81e1e', label: 'RED' },
  GREEN: { bg: '#def7ec', text: '#03543f', label: 'GREEN' },
  REFACTOR: { bg: '#e1effe', text: '#1e429f', label: 'REFACTOR' },
  COMPLETED: { bg: '#f0e6ff', text: '#6c2bd9', label: 'COMPLETED' },
};

export function StateBadge({ state }: { state: TddState }) {
  const c = COLORS[state];
  return (
    <span
      style={{
        background: c.bg,
        color: c.text,
        padding: '4px 14px',
        borderRadius: '20px',
        fontWeight: 700,
        fontSize: '14px',
        letterSpacing: '0.5px',
      }}
    >
      {c.label}
    </span>
  );
}

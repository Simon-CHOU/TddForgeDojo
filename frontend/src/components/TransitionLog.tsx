import type { StateTransition, TddState } from '../api/types';
import { StateBadge } from './StateBadge';

const ACTION_LABELS: Record<string, string> = {
  submitTest: 'Submit Test',
  submitCode: 'Submit Code',
  submitRefactor: 'Submit Refactor',
};

export function TransitionLog({
  transitions,
}: {
  transitions: StateTransition[];
}) {
  if (transitions.length === 0) return null;
  return (
    <div style={{ marginTop: '24px' }}>
      <h4 style={{ margin: '0 0 12px', color: '#6b7280', fontSize: '13px', textTransform: 'uppercase', letterSpacing: '1px' }}>
        Transition Log
      </h4>
      <div style={{ display: 'flex', flexDirection: 'column', gap: '8px' }}>
        {[...transitions].reverse().map((t, i) => (
          <div
            key={i}
            style={{
              display: 'flex',
              alignItems: 'center',
              gap: '12px',
              padding: '10px 14px',
              background: '#f9fafb',
              borderRadius: '8px',
              border: '1px solid #e5e7eb',
            }}
          >
            <StateBadge state={t.from as TddState} />
            <span style={{ color: '#9ca3af', fontWeight: 600 }}>→</span>
            <StateBadge state={t.to as TddState} />
            <span style={{ color: '#6b7280', fontSize: '13px', marginLeft: 'auto' }}>
              {ACTION_LABELS[t.action] ?? t.action}
            </span>
          </div>
        ))}
      </div>
    </div>
  );
}

import { useState } from 'react';

interface Props {
  label: string;
  placeholder: string;
  initialCode?: string;
  onSubmit: (code: string) => void;
  loading: boolean;
}

export function CodeEditor({ label, placeholder, initialCode = '', onSubmit, loading }: Props) {
  const [code, setCode] = useState(initialCode);

  const handleSubmit = () => {
    if (code.trim() && !loading) {
      onSubmit(code);
    }
  };

  return (
    <div style={{ marginTop: '16px' }}>
      <label
        style={{
          display: 'block',
          fontWeight: 600,
          marginBottom: '8px',
          color: '#1f2937',
        }}
      >
        {label}
      </label>
      <textarea
        value={code}
        onChange={(e) => setCode(e.target.value)}
        placeholder={placeholder}
        rows={12}
        spellCheck={false}
        style={{
          width: '100%',
          padding: '14px',
          fontFamily: "'JetBrains Mono', 'Fira Code', 'Consolas', monospace",
          fontSize: '13px',
          lineHeight: 1.5,
          border: '1px solid #d1d5db',
          borderRadius: '8px',
          resize: 'vertical',
          background: '#1e1e2e',
          color: '#cdd6f4',
          boxSizing: 'border-box',
        }}
      />
      <button
        onClick={handleSubmit}
        disabled={loading || !code.trim()}
        style={{
          marginTop: '10px',
          padding: '10px 28px',
          background: loading || !code.trim() ? '#9ca3af' : '#7c3aed',
          color: '#fff',
          border: 'none',
          borderRadius: '8px',
          fontSize: '14px',
          fontWeight: 600,
          cursor: loading || !code.trim() ? 'not-allowed' : 'pointer',
        }}
      >
        {loading ? 'Running...' : 'Submit'}
      </button>
    </div>
  );
}

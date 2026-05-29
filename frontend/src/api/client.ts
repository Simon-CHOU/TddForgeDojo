import type {
  ChallengeSummary,
  SessionStatus,
  SubmissionResponse,
} from './types';

const BASE = '/api/tdd';

async function request<T>(url: string, options?: RequestInit): Promise<T> {
  const res = await fetch(url, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  });
  if (!res.ok) {
    throw new Error(`API error: ${res.status} ${res.statusText}`);
  }
  return res.json();
}

export function listChallenges(): Promise<ChallengeSummary[]> {
  return request<ChallengeSummary[]>(`${BASE}/challenges`);
}

export function startSession(challengeId: string): Promise<SessionStatus> {
  return request<SessionStatus>(`${BASE}/sessions`, {
    method: 'POST',
    body: JSON.stringify({ challengeId }),
  });
}

export function getSessionStatus(sessionId: string): Promise<SessionStatus> {
  return request<SessionStatus>(`${BASE}/sessions/${sessionId}`);
}

export function submitTest(
  sessionId: string,
  code: string
): Promise<SubmissionResponse> {
  return request<SubmissionResponse>(
    `${BASE}/sessions/${sessionId}/submit-test`,
    { method: 'POST', body: JSON.stringify({ code }) }
  );
}

export function submitCode(
  sessionId: string,
  code: string
): Promise<SubmissionResponse> {
  return request<SubmissionResponse>(
    `${BASE}/sessions/${sessionId}/submit-code`,
    { method: 'POST', body: JSON.stringify({ code }) }
  );
}

export function submitRefactor(
  sessionId: string,
  code: string
): Promise<SubmissionResponse> {
  return request<SubmissionResponse>(
    `${BASE}/sessions/${sessionId}/submit-refactor`,
    { method: 'POST', body: JSON.stringify({ code }) }
  );
}

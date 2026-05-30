export type TddState = 'RED' | 'GREEN' | 'REFACTOR' | 'COMPLETED';

export type FeedbackSeverity = 'POSITIVE' | 'GUIDANCE' | 'WARNING' | 'ERROR';

export interface ChallengeSummary {
  id: string;
  title: string;
  stories: string;
}

export interface SessionStatus {
  sessionId: string;
  currentState: TddState;
  currentStoryTitle: string;
  currentStoryDescription: string;
  testCodeTemplate: string;
  productionClassName: string;
  storyIndex: number;
  totalStories: number;
  transitionLog: StateTransition[];
  completed: boolean;
}

export interface StateTransition {
  from: TddState;
  to: TddState;
  action: string;
  diagnostics: string[];
}

export interface SubmissionResponse {
  accepted: boolean;
  newState: TddState;
  message: string;
  severity: FeedbackSeverity;
  suggestions: string[];
}

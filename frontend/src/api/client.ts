import { useAuth } from "../store/auth";
import { useWorkspaceStore } from "../store/workspace";

// Same-origin by default (Vite proxies /api → backend). Override with VITE_API_BASE if needed.
const API_BASE = import.meta.env.VITE_API_BASE ?? "/api/v1";

export type AuthResponse = {
  token: string;
  userId: string;
  email: string;
  displayName: string;
};

export type Workspace = {
  id: string;
  name: string;
  slug: string;
  description?: string;
  color?: string;
  archived: boolean;
  createdAt: string;
};

export type Task = {
  id: string;
  workspaceId: string;
  projectId?: string | null;
  parentTaskId?: string | null;
  title: string;
  notes?: string | null;
  status: string;
  priority: string;
  recurrence?: string;
  dueAt?: string | null;
  completedAt?: string | null;
  createdAt: string;
  updatedAt: string;
};

export type Project = {
  id: string;
  workspaceId: string;
  name: string;
  description?: string | null;
  status: string;
  createdAt: string;
};

export type InboxItem = {
  id: string;
  workspaceId?: string | null;
  rawText: string;
  suggestedType?: string | null;
  suggestedTitle?: string | null;
  suggestedDueAt?: string | null;
  suggestedPriority?: string | null;
  status: string;
  createdAt: string;
};

export type LifeDomain = {
  id: string;
  workspaceId: string;
  name: string;
  description?: string | null;
  importanceWeight: number;
  sortOrder: number;
};

export type Goal = {
  id: string;
  workspaceId: string;
  lifeDomainId?: string | null;
  title: string;
  statement?: string | null;
  motivation?: string | null;
  category: string;
  status: string;
  measurementType: string;
  baselineValue?: number | null;
  targetValue?: number | null;
  currentValue?: number | null;
  unit?: string | null;
  startAt?: string | null;
  targetAt?: string | null;
  linkedTaskCount: number;
  updatedAt: string;
};

export type KeyResult = {
  id: string;
  workspaceId: string;
  goalId: string;
  title: string;
  targetValue?: number | null;
  currentValue?: number | null;
  unit?: string | null;
  status: string;
};

export type Milestone = {
  id: string;
  workspaceId: string;
  goalId: string;
  title: string;
  dueAt?: string | null;
  completedAt?: string | null;
  status: string;
};

export type PriorityItem = {
  task: Task;
  score: number;
  reasons: string[];
  linkedGoalIds: string[];
};

export type GoalAttentionItem = {
  goal: Goal;
  reason: string;
};

export type CalendarEvent = {
  id: string;
  workspaceId: string;
  title: string;
  notes?: string | null;
  startsAt: string;
  endsAt: string;
  allDay: boolean;
  eventType: string;
  linkedTaskId?: string | null;
  recurrence?: string;
  seriesId?: string | null;
};

export type CapacitySnapshot = {
  scheduledMinutes: number;
  openTaskCount: number;
  overcommitted: boolean;
  explanation: string;
  conflicts: { eventId: string; title: string; startsAt: string; endsAt: string }[];
};

export type Habit = {
  id: string;
  workspaceId: string;
  title: string;
  motivation?: string | null;
  cadence: string;
  targetPerPeriod: number;
  active: boolean;
  completionsLast7Days: number;
};

export type JournalEntry = {
  id: string;
  workspaceId: string;
  entryType: string;
  title?: string | null;
  body: string;
  mood?: string | null;
  excludeFromAi: boolean;
  createdAt: string;
};

export type PersonalValue = {
  id: string;
  workspaceId: string;
  name: string;
  description?: string | null;
  rankOrder: number;
};

export type BehavioralReflection = {
  id: string;
  workspaceId: string;
  situation: string;
  triggerText?: string | null;
  emotion?: string | null;
  behavior?: string | null;
  consequence?: string | null;
  alternativeResponse?: string | null;
  lesson?: string | null;
  futureIntention?: string | null;
  excludeFromAi: boolean;
  createdAt: string;
};

export type WheelScore = {
  id: string;
  domainName: string;
  score: number;
};

export type WheelAssessment = {
  id: string;
  workspaceId: string;
  assessedOn: string;
  notes?: string | null;
  createdAt: string;
  scores: WheelScore[];
  averageScore: number;
};

export type Stakeholder = {
  id: string;
  workspaceId: string;
  name: string;
  roleTitle?: string | null;
  organization?: string | null;
  notes?: string | null;
};

export type Commitment = {
  id: string;
  workspaceId: string;
  promiseText: string;
  stakeholderId?: string | null;
  counterparty?: string | null;
  promisedAt?: string | null;
  dueAt?: string | null;
  followUpAt?: string | null;
  status: string;
  overdue: boolean;
  dependencies?: string | null;
  evidence?: string | null;
  outcome?: string | null;
  linkedProjectId?: string | null;
  linkedTaskId?: string | null;
};

export type Decision = {
  id: string;
  workspaceId: string;
  title: string;
  contextText?: string | null;
  problem?: string | null;
  objectives?: string | null;
  optionsText?: string | null;
  constraintsText?: string | null;
  tradeoffs?: string | null;
  rationale?: string | null;
  consequences?: string | null;
  risks?: string | null;
  status: string;
  decidedAt?: string | null;
  followUpAt?: string | null;
  linkedProjectId?: string | null;
};

export type Risk = {
  id: string;
  workspaceId: string;
  title: string;
  description?: string | null;
  category?: string | null;
  likelihood: string;
  impact: string;
  status: string;
  mitigation?: string | null;
  ownerName?: string | null;
  reviewAt?: string | null;
  linkedProjectId?: string | null;
  linkedDecisionId?: string | null;
};

export type Achievement = {
  id: string;
  workspaceId: string;
  title: string;
  description?: string | null;
  evidence?: string | null;
  achievedOn: string;
  category?: string | null;
  linkedProjectId?: string | null;
  linkedGoalId?: string | null;
};

export type MeetingParticipant = {
  id: string;
  stakeholderId?: string | null;
  displayName: string;
  roleInMeeting?: string | null;
};

export type MeetingAction = {
  id: string;
  meetingId: string;
  description: string;
  ownerName?: string | null;
  dueAt?: string | null;
  status: string;
  linkedCommitmentId?: string | null;
  linkedTaskId?: string | null;
};

export type Meeting = {
  id: string;
  workspaceId: string;
  title: string;
  objectives?: string | null;
  agenda?: string | null;
  notes?: string | null;
  locationOrLink?: string | null;
  startsAt?: string | null;
  endsAt?: string | null;
  status: string;
  participants: MeetingParticipant[];
  actions: MeetingAction[];
};

export type NoteLink = {
  id: string;
  sourceNoteId: string;
  targetNoteId: string;
  linkLabel?: string | null;
};

export type Note = {
  id: string;
  workspaceId: string;
  title: string;
  body: string;
  noteType: string;
  tags?: string | null;
  pinned: boolean;
  excludeFromAi: boolean;
  createdAt: string;
  updatedAt: string;
  links: NoteLink[];
};

export type Skill = {
  id: string;
  workspaceId: string;
  name: string;
  category?: string | null;
  description?: string | null;
  currentLevel: number;
  targetLevel: number;
  status: string;
};

export type LearningMilestone = {
  id: string;
  roadmapId: string;
  title: string;
  description?: string | null;
  status: string;
  dueAt?: string | null;
  completedAt?: string | null;
  sortOrder: number;
};

export type LearningRoadmap = {
  id: string;
  workspaceId: string;
  skillId?: string | null;
  title: string;
  objective?: string | null;
  status: string;
  targetAt?: string | null;
  milestones: LearningMilestone[];
};

export type Flashcard = {
  id: string;
  workspaceId: string;
  skillId?: string | null;
  frontText: string;
  backText: string;
  easeFactor: number;
  intervalDays: number;
  repetitions: number;
  dueOn: string;
};

export type SearchHit = {
  type: string;
  id: string;
  title: string;
  snippet: string;
};

export type SearchResponsePayload = {
  tasks: Task[];
  notes: Note[];
  commitments: Commitment[];
  hits: SearchHit[];
};

export type TodayResponse = {
  dueToday: Task[];
  overdue: Task[];
  topPriorities: PriorityItem[];
  goalsNeedingAttention: GoalAttentionItem[];
  todaysEvents: CalendarEvent[];
  capacity: CapacitySnapshot;
  openInboxCount: number;
  overdueCommitments: Commitment[];
};

function authHeaders(token?: string | null): HeadersInit {
  const headers: Record<string, string> = { "Content-Type": "application/json" };
  if (token) headers.Authorization = `Bearer ${token}`;
  return headers;
}

function clearLocalSession() {
  useAuth.getState().clear();
  useWorkspaceStore.getState().setWorkspaces([]);
  useWorkspaceStore.getState().setActiveWorkspaceId(null);
}

async function request<T>(path: string, options: RequestInit = {}, token?: string | null): Promise<T> {
  const res = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers: { ...authHeaders(token), ...(options.headers ?? {}) },
  });
  if (!res.ok) {
    // Stale JWT after DB reset/restart → clear local session so the auth screen shows.
    if (res.status === 401 && !path.startsWith("/auth/")) {
      clearLocalSession();
    }
    let message = `Request failed (${res.status})`;
    try {
      const body = await res.json();
      if (body?.error) message = body.error;
    } catch {
      /* ignore */
    }
    throw new Error(message);
  }
  if (res.status === 204) return undefined as T;
  return res.json() as Promise<T>;
}

export const api = {
  register: (body: { email: string; password: string; displayName: string }) =>
    request<AuthResponse>("/auth/register", { method: "POST", body: JSON.stringify(body) }),
  login: (body: { email: string; password: string }) =>
    request<AuthResponse>("/auth/login", { method: "POST", body: JSON.stringify(body) }),
  listWorkspaces: (token: string) => request<Workspace[]>("/workspaces", {}, token),
  createWorkspace: (token: string, body: { name: string; description?: string; color?: string }) =>
    request<Workspace>("/workspaces", { method: "POST", body: JSON.stringify(body) }, token),
  updateWorkspace: (
    token: string,
    workspaceId: string,
    body: { name: string; description?: string | null; color?: string | null; archived?: boolean },
  ) =>
    request<Workspace>(
      `/workspaces/${workspaceId}`,
      { method: "PUT", body: JSON.stringify(body) },
      token,
    ),
  listTasks: (token: string, workspaceId: string) =>
    request<Task[]>(`/workspaces/${workspaceId}/tasks`, {}, token),
  createTask: (
    token: string,
    workspaceId: string,
    body: {
      title: string;
      notes?: string;
      priority?: string;
      dueAt?: string | null;
      projectId?: string | null;
      parentTaskId?: string | null;
      recurrence?: string;
    },
  ) => request<Task>(`/workspaces/${workspaceId}/tasks`, { method: "POST", body: JSON.stringify(body) }, token),
  updateTask: (
    token: string,
    workspaceId: string,
    taskId: string,
    body: {
      title: string;
      notes?: string | null;
      status: string;
      priority: string;
      dueAt?: string | null;
      projectId?: string | null;
      recurrence?: string;
    },
  ) =>
    request<Task>(
      `/workspaces/${workspaceId}/tasks/${taskId}`,
      { method: "PUT", body: JSON.stringify(body) },
      token,
    ),
  deleteTask: (token: string, workspaceId: string, taskId: string) =>
    request<void>(`/workspaces/${workspaceId}/tasks/${taskId}`, { method: "DELETE" }, token),
  listProjects: (token: string, workspaceId: string) =>
    request<Project[]>(`/workspaces/${workspaceId}/projects`, {}, token),
  createProject: (token: string, workspaceId: string, body: { name: string; description?: string }) =>
    request<Project>(`/workspaces/${workspaceId}/projects`, { method: "POST", body: JSON.stringify(body) }, token),
  updateProject: (
    token: string,
    workspaceId: string,
    projectId: string,
    body: { name: string; description?: string | null; status: string },
  ) =>
    request<Project>(
      `/workspaces/${workspaceId}/projects/${projectId}`,
      { method: "PUT", body: JSON.stringify(body) },
      token,
    ),
  listInbox: (token: string) => request<InboxItem[]>("/inbox", {}, token),
  captureInbox: (token: string, body: { text: string; workspaceId?: string | null }) =>
    request<InboxItem>("/inbox", { method: "POST", body: JSON.stringify(body) }, token),
  processInbox: (
    token: string,
    itemId: string,
    body: { action: string; workspaceId?: string | null; title?: string; priority?: string; dueAt?: string | null },
  ) => request<InboxItem>(`/inbox/${itemId}/process`, { method: "POST", body: JSON.stringify(body) }, token),
  today: (token: string, workspaceIds?: string[]) => {
    const q =
      workspaceIds && workspaceIds.length
        ? `?${workspaceIds.map((id) => `workspaceIds=${encodeURIComponent(id)}`).join("&")}`
        : "";
    return request<TodayResponse>(`/today${q}`, {}, token);
  },
  search: (token: string, workspaceId: string, q: string) =>
    request<SearchResponsePayload>(
      `/search?workspaceId=${encodeURIComponent(workspaceId)}&q=${encodeURIComponent(q)}`,
      {},
      token,
    ),
  exportWorkspace: (token: string, workspaceId: string) =>
    request<Record<string, unknown>>(`/workspaces/${workspaceId}/export`, {}, token),
  listLifeDomains: (token: string, workspaceId: string) =>
    request<LifeDomain[]>(`/workspaces/${workspaceId}/life-domains`, {}, token),
  seedLifeDomains: (token: string, workspaceId: string) =>
    request<LifeDomain[]>(`/workspaces/${workspaceId}/life-domains/seed-defaults`, { method: "POST" }, token),
  listGoals: (token: string, workspaceId: string) =>
    request<Goal[]>(`/workspaces/${workspaceId}/goals`, {}, token),
  createGoal: (
    token: string,
    workspaceId: string,
    body: {
      title: string;
      category?: string;
      lifeDomainId?: string | null;
      measurementType?: string;
      statement?: string;
      motivation?: string;
    },
  ) => request<Goal>(`/workspaces/${workspaceId}/goals`, { method: "POST", body: JSON.stringify(body) }, token),
  updateGoal: (
    token: string,
    workspaceId: string,
    goalId: string,
    body: {
      title: string;
      statement?: string | null;
      motivation?: string | null;
      category?: string;
      lifeDomainId?: string | null;
      status?: string;
      measurementType?: string;
      baselineValue?: number | null;
      targetValue?: number | null;
      currentValue?: number | null;
      unit?: string | null;
      startAt?: string | null;
      targetAt?: string | null;
    },
  ) =>
    request<Goal>(
      `/workspaces/${workspaceId}/goals/${goalId}`,
      { method: "PUT", body: JSON.stringify(body) },
      token,
    ),
  listKeyResults: (token: string, workspaceId: string, goalId: string) =>
    request<KeyResult[]>(`/workspaces/${workspaceId}/goals/${goalId}/key-results`, {}, token),
  createKeyResult: (
    token: string,
    workspaceId: string,
    goalId: string,
    body: { title: string; targetValue?: number; currentValue?: number; unit?: string },
  ) =>
    request<KeyResult>(
      `/workspaces/${workspaceId}/goals/${goalId}/key-results`,
      { method: "POST", body: JSON.stringify(body) },
      token,
    ),
  updateKeyResult: (
    token: string,
    workspaceId: string,
    keyResultId: string,
    body: {
      title: string;
      targetValue?: number | null;
      currentValue?: number | null;
      unit?: string | null;
      status?: string;
    },
  ) =>
    request<KeyResult>(
      `/workspaces/${workspaceId}/key-results/${keyResultId}`,
      { method: "PUT", body: JSON.stringify(body) },
      token,
    ),
  listMilestones: (token: string, workspaceId: string, goalId: string) =>
    request<Milestone[]>(`/workspaces/${workspaceId}/goals/${goalId}/milestones`, {}, token),
  createMilestone: (token: string, workspaceId: string, goalId: string, body: { title: string; dueAt?: string }) =>
    request<Milestone>(
      `/workspaces/${workspaceId}/goals/${goalId}/milestones`,
      { method: "POST", body: JSON.stringify(body) },
      token,
    ),
  updateMilestone: (
    token: string,
    workspaceId: string,
    milestoneId: string,
    body: { title: string; dueAt?: string | null; status?: string },
  ) =>
    request<Milestone>(
      `/workspaces/${workspaceId}/milestones/${milestoneId}`,
      { method: "PUT", body: JSON.stringify(body) },
      token,
    ),
  linkGoalTask: (token: string, workspaceId: string, goalId: string, taskId: string) =>
    request<{ id: string; goalId: string; taskId: string }>(
      `/workspaces/${workspaceId}/goals/${goalId}/tasks`,
      { method: "POST", body: JSON.stringify({ taskId }) },
      token,
    ),
  priorities: (token: string, workspaceId: string) =>
    request<PriorityItem[]>(`/workspaces/${workspaceId}/priorities`, {}, token),
  dailyReview: (token: string, workspaceIds?: string[]) => {
    const q =
      workspaceIds && workspaceIds.length
        ? `?${workspaceIds.map((id) => `workspaceIds=${encodeURIComponent(id)}`).join("&")}`
        : "";
    return request<Record<string, unknown>>(`/reviews/daily${q}`, {}, token);
  },
  weeklyReview: (token: string, workspaceId: string) =>
    request<Record<string, unknown>>(`/reviews/weekly?workspaceId=${encodeURIComponent(workspaceId)}`, {}, token),
  listCalendar: (token: string, workspaceId: string, start?: string, end?: string) => {
    const params = new URLSearchParams();
    if (start) params.set("start", start);
    if (end) params.set("end", end);
    const q = params.toString() ? `?${params}` : "";
    return request<CalendarEvent[]>(`/workspaces/${workspaceId}/calendar${q}`, {}, token);
  },
  createCalendarEvent: (
    token: string,
    workspaceId: string,
    body: {
      title: string;
      startsAt: string;
      endsAt: string;
      eventType?: string;
      notes?: string;
      allDay?: boolean;
      linkedTaskId?: string | null;
      recurrence?: string;
    },
  ) =>
    request<CalendarEvent>(`/workspaces/${workspaceId}/calendar`, { method: "POST", body: JSON.stringify(body) }, token),
  updateCalendarEvent: (
    token: string,
    workspaceId: string,
    eventId: string,
    body: {
      title: string;
      startsAt: string;
      endsAt: string;
      eventType?: string;
      notes?: string | null;
      allDay?: boolean;
      linkedTaskId?: string | null;
      recurrence?: string;
    },
  ) =>
    request<CalendarEvent>(
      `/workspaces/${workspaceId}/calendar/${eventId}`,
      { method: "PUT", body: JSON.stringify(body) },
      token,
    ),
  deleteCalendarEvent: (token: string, workspaceId: string, eventId: string) =>
    request<void>(`/workspaces/${workspaceId}/calendar/${eventId}`, { method: "DELETE" }, token),
  capacity: (token: string, workspaceIds?: string[], day?: string) => {
    const params = new URLSearchParams();
    (workspaceIds ?? []).forEach((id) => params.append("workspaceIds", id));
    if (day) params.set("day", day);
    const q = params.toString() ? `?${params}` : "";
    return request<CapacitySnapshot>(`/capacity${q}`, {}, token);
  },
  listHabits: (token: string, workspaceId: string) =>
    request<Habit[]>(`/workspaces/${workspaceId}/habits`, {}, token),
  createHabit: (
    token: string,
    workspaceId: string,
    body: { title: string; cadence?: string; targetPerPeriod?: number; motivation?: string },
  ) => request<Habit>(`/workspaces/${workspaceId}/habits`, { method: "POST", body: JSON.stringify(body) }, token),
  updateHabit: (
    token: string,
    workspaceId: string,
    habitId: string,
    body: {
      title: string;
      motivation?: string | null;
      cadence?: string;
      targetPerPeriod?: number;
      active?: boolean;
    },
  ) =>
    request<Habit>(
      `/workspaces/${workspaceId}/habits/${habitId}`,
      { method: "PUT", body: JSON.stringify(body) },
      token,
    ),
  logHabit: (
    token: string,
    workspaceId: string,
    habitId: string,
    body: { completed?: boolean; loggedOn?: string; note?: string },
  ) =>
    request<{ id: string; completed: boolean }>(
      `/workspaces/${workspaceId}/habits/${habitId}/logs`,
      { method: "POST", body: JSON.stringify(body) },
      token,
    ),
  listJournal: (token: string, workspaceId: string) =>
    request<JournalEntry[]>(`/workspaces/${workspaceId}/journal`, {}, token),
  createJournal: (
    token: string,
    workspaceId: string,
    body: { body: string; entryType?: string; title?: string; mood?: string; excludeFromAi?: boolean },
  ) =>
    request<JournalEntry>(`/workspaces/${workspaceId}/journal`, { method: "POST", body: JSON.stringify(body) }, token),
  updateJournal: (
    token: string,
    workspaceId: string,
    entryId: string,
    body: { body: string; entryType?: string; title?: string | null; mood?: string | null; excludeFromAi?: boolean },
  ) =>
    request<JournalEntry>(
      `/workspaces/${workspaceId}/journal/${entryId}`,
      { method: "PUT", body: JSON.stringify(body) },
      token,
    ),
  deleteNote: (token: string, workspaceId: string, noteId: string) =>
    request<void>(`/workspaces/${workspaceId}/notes/${noteId}`, { method: "DELETE" }, token),
  notifications: (token: string, workspaceIds?: string[]) => {
    const q =
      workspaceIds && workspaceIds.length
        ? `?${workspaceIds.map((id) => `workspaceIds=${encodeURIComponent(id)}`).join("&")}`
        : "";
    return request<{
      count: number;
      items: {
        id: string;
        type: string;
        title: string;
        body: string;
        href: string;
        workspaceId: string;
        entityId: string;
      }[];
    }>(`/notifications${q}`, {}, token);
  },
  automationInsights: (token: string, workspaceIds?: string[]) => {
    const q =
      workspaceIds && workspaceIds.length
        ? `?${workspaceIds.map((id) => `workspaceIds=${encodeURIComponent(id)}`).join("&")}`
        : "";
    return request<{
      rules: { key: string; title: string; detail: string; href: string }[];
      openInboxCount: number;
      habitsWaitingToday: number;
    }>(`/automation/insights${q}`, {}, token);
  },
  saveReview: (token: string, body: { type: string; workspaceId: string; answers: string }) =>
    request<{ saved: boolean; type: string; entryId: string }>(
      "/reviews/save",
      { method: "POST", body: JSON.stringify(body) },
      token,
    ),
  listValues: (token: string, workspaceId: string) =>
    request<PersonalValue[]>(`/workspaces/${workspaceId}/values`, {}, token),
  updateValue: (
    token: string,
    workspaceId: string,
    valueId: string,
    body: { name: string; description?: string | null; rankOrder?: number },
  ) =>
    request<PersonalValue>(
      `/workspaces/${workspaceId}/values/${valueId}`,
      { method: "PUT", body: JSON.stringify(body) },
      token,
    ),
  createValue: (
    token: string,
    workspaceId: string,
    body: { name: string; description?: string; rankOrder?: number },
  ) =>
    request<PersonalValue>(`/workspaces/${workspaceId}/values`, { method: "POST", body: JSON.stringify(body) }, token),
  listReflections: (token: string, workspaceId: string) =>
    request<BehavioralReflection[]>(`/workspaces/${workspaceId}/reflections`, {}, token),
  createReflection: (
    token: string,
    workspaceId: string,
    body: {
      situation: string;
      triggerText?: string;
      emotion?: string;
      behavior?: string;
      consequence?: string;
      alternativeResponse?: string;
      lesson?: string;
      futureIntention?: string;
      excludeFromAi?: boolean;
    },
  ) =>
    request<BehavioralReflection>(
      `/workspaces/${workspaceId}/reflections`,
      { method: "POST", body: JSON.stringify(body) },
      token,
    ),
  wheelDomains: (token: string, workspaceId: string) =>
    request<{ domains: string[] }>(`/workspaces/${workspaceId}/wheel/domains`, {}, token),
  listWheel: (token: string, workspaceId: string) =>
    request<WheelAssessment[]>(`/workspaces/${workspaceId}/wheel`, {}, token),
  createWheel: (
    token: string,
    workspaceId: string,
    body: { assessedOn?: string; notes?: string; scores: { domainName: string; score: number }[] },
  ) =>
    request<WheelAssessment>(`/workspaces/${workspaceId}/wheel`, { method: "POST", body: JSON.stringify(body) }, token),
  listStakeholders: (token: string, workspaceId: string) =>
    request<Stakeholder[]>(`/workspaces/${workspaceId}/stakeholders`, {}, token),
  createStakeholder: (
    token: string,
    workspaceId: string,
    body: { name: string; roleTitle?: string; organization?: string; notes?: string },
  ) =>
    request<Stakeholder>(
      `/workspaces/${workspaceId}/stakeholders`,
      { method: "POST", body: JSON.stringify(body) },
      token,
    ),
  listCommitments: (token: string, workspaceId: string) =>
    request<Commitment[]>(`/workspaces/${workspaceId}/commitments`, {}, token),
  createCommitment: (
    token: string,
    workspaceId: string,
    body: {
      promiseText: string;
      stakeholderId?: string;
      counterparty?: string;
      promisedAt?: string;
      dueAt?: string;
      followUpAt?: string;
      status?: string;
      dependencies?: string;
      evidence?: string;
    },
  ) =>
    request<Commitment>(
      `/workspaces/${workspaceId}/commitments`,
      { method: "POST", body: JSON.stringify(body) },
      token,
    ),
  updateCommitment: (
    token: string,
    workspaceId: string,
    commitmentId: string,
    body: Record<string, unknown>,
  ) =>
    request<Commitment>(
      `/workspaces/${workspaceId}/commitments/${commitmentId}`,
      { method: "PUT", body: JSON.stringify(body) },
      token,
    ),
  listDecisions: (token: string, workspaceId: string) =>
    request<Decision[]>(`/workspaces/${workspaceId}/decisions`, {}, token),
  createDecision: (
    token: string,
    workspaceId: string,
    body: {
      title: string;
      contextText?: string;
      problem?: string;
      objectives?: string;
      optionsText?: string;
      constraintsText?: string;
      tradeoffs?: string;
      rationale?: string;
      consequences?: string;
      risks?: string;
      status?: string;
      decidedAt?: string;
      followUpAt?: string;
      linkedProjectId?: string;
    },
  ) =>
    request<Decision>(`/workspaces/${workspaceId}/decisions`, { method: "POST", body: JSON.stringify(body) }, token),
  listRisks: (token: string, workspaceId: string) =>
    request<Risk[]>(`/workspaces/${workspaceId}/risks`, {}, token),
  createRisk: (
    token: string,
    workspaceId: string,
    body: {
      title: string;
      description?: string;
      category?: string;
      likelihood?: string;
      impact?: string;
      status?: string;
      mitigation?: string;
      ownerName?: string;
    },
  ) => request<Risk>(`/workspaces/${workspaceId}/risks`, { method: "POST", body: JSON.stringify(body) }, token),
  listAchievements: (token: string, workspaceId: string) =>
    request<Achievement[]>(`/workspaces/${workspaceId}/achievements`, {}, token),
  createAchievement: (
    token: string,
    workspaceId: string,
    body: {
      title: string;
      description?: string;
      evidence?: string;
      achievedOn?: string;
      category?: string;
    },
  ) =>
    request<Achievement>(
      `/workspaces/${workspaceId}/achievements`,
      { method: "POST", body: JSON.stringify(body) },
      token,
    ),
  listMeetings: (token: string, workspaceId: string) =>
    request<Meeting[]>(`/workspaces/${workspaceId}/meetings`, {}, token),
  createMeeting: (
    token: string,
    workspaceId: string,
    body: {
      title: string;
      objectives?: string;
      agenda?: string;
      notes?: string;
      locationOrLink?: string;
      startsAt?: string;
      endsAt?: string;
      status?: string;
      participants?: { displayName: string; roleInMeeting?: string; stakeholderId?: string }[];
    },
  ) =>
    request<Meeting>(`/workspaces/${workspaceId}/meetings`, { method: "POST", body: JSON.stringify(body) }, token),
  addMeetingAction: (
    token: string,
    workspaceId: string,
    meetingId: string,
    body: { description: string; ownerName?: string; dueAt?: string; promoteToCommitment?: boolean },
  ) =>
    request<MeetingAction>(
      `/workspaces/${workspaceId}/meetings/${meetingId}/actions`,
      { method: "POST", body: JSON.stringify(body) },
      token,
    ),
  listWorkspaceTemplates: (token: string) =>
    request<{ key: string; name: string; description: string }[]>("/workspace-templates", {}, token),
  applyWorkspaceTemplate: (token: string, workspaceId: string, templateKey: string) =>
    request<Record<string, unknown>>(
      `/workspaces/${workspaceId}/templates/${encodeURIComponent(templateKey)}`,
      { method: "POST" },
      token,
    ),
  listNotes: (token: string, workspaceId: string, q?: string) => {
    const query = q ? `?q=${encodeURIComponent(q)}` : "";
    return request<Note[]>(`/workspaces/${workspaceId}/notes${query}`, {}, token);
  },
  createNote: (
    token: string,
    workspaceId: string,
    body: {
      title: string;
      body: string;
      noteType?: string;
      tags?: string;
      pinned?: boolean;
      excludeFromAi?: boolean;
    },
  ) => request<Note>(`/workspaces/${workspaceId}/notes`, { method: "POST", body: JSON.stringify(body) }, token),
  updateNote: (
    token: string,
    workspaceId: string,
    noteId: string,
    body: {
      title: string;
      body: string;
      noteType?: string;
      tags?: string | null;
      pinned?: boolean;
      excludeFromAi?: boolean;
    },
  ) =>
    request<Note>(
      `/workspaces/${workspaceId}/notes/${noteId}`,
      { method: "PUT", body: JSON.stringify(body) },
      token,
    ),
  linkNotes: (
    token: string,
    workspaceId: string,
    noteId: string,
    body: { targetNoteId: string; linkLabel?: string },
  ) =>
    request<NoteLink>(
      `/workspaces/${workspaceId}/notes/${noteId}/links`,
      { method: "POST", body: JSON.stringify(body) },
      token,
    ),
  listSkills: (token: string, workspaceId: string) =>
    request<Skill[]>(`/workspaces/${workspaceId}/skills`, {}, token),
  createSkill: (
    token: string,
    workspaceId: string,
    body: {
      name: string;
      category?: string;
      description?: string;
      currentLevel?: number;
      targetLevel?: number;
      status?: string;
    },
  ) => request<Skill>(`/workspaces/${workspaceId}/skills`, { method: "POST", body: JSON.stringify(body) }, token),
  updateSkill: (
    token: string,
    workspaceId: string,
    skillId: string,
    body: {
      name: string;
      category?: string | null;
      description?: string | null;
      currentLevel?: number;
      targetLevel?: number;
      status?: string;
    },
  ) =>
    request<Skill>(
      `/workspaces/${workspaceId}/skills/${skillId}`,
      { method: "PUT", body: JSON.stringify(body) },
      token,
    ),
  listRoadmaps: (token: string, workspaceId: string) =>
    request<LearningRoadmap[]>(`/workspaces/${workspaceId}/learning-roadmaps`, {}, token),
  createRoadmap: (
    token: string,
    workspaceId: string,
    body: { title: string; objective?: string; skillId?: string; status?: string; targetAt?: string },
  ) =>
    request<LearningRoadmap>(
      `/workspaces/${workspaceId}/learning-roadmaps`,
      { method: "POST", body: JSON.stringify(body) },
      token,
    ),
  addRoadmapMilestone: (
    token: string,
    workspaceId: string,
    roadmapId: string,
    body: { title: string; description?: string; dueAt?: string },
  ) =>
    request<LearningMilestone>(
      `/workspaces/${workspaceId}/learning-roadmaps/${roadmapId}/milestones`,
      { method: "POST", body: JSON.stringify(body) },
      token,
    ),
  createFlashcard: (
    token: string,
    workspaceId: string,
    body: { frontText: string; backText: string; skillId?: string },
  ) =>
    request<Flashcard>(
      `/workspaces/${workspaceId}/flashcards`,
      { method: "POST", body: JSON.stringify(body) },
      token,
    ),
  dueFlashcards: (token: string, workspaceId: string) =>
    request<Flashcard[]>(`/workspaces/${workspaceId}/flashcards/due`, {}, token),
  reviewFlashcard: (token: string, workspaceId: string, cardId: string, body: { quality: number }) =>
    request<Flashcard>(
      `/workspaces/${workspaceId}/flashcards/${cardId}/review`,
      { method: "POST", body: JSON.stringify(body) },
      token,
    ),
  aiInsights: (token: string, workspaceId: string) =>
    request<{
      provider: string;
      model?: string;
      paid: boolean;
      selectionReason?: string;
      insights: { category: string; title: string; detail: string; confidence: number }[];
    }>(`/workspaces/${workspaceId}/ai/insights`, {}, token),
  aiSettings: (token: string) =>
    request<{
      profile: string;
      autoSelect: boolean;
      preferredProvider: string;
      preferredModel: string;
      ollamaBaseUrl: string;
      active: {
        providerId: string;
        modelId: string;
        displayName: string;
        paid: boolean;
        local: boolean;
        reason: string;
      };
      updatedAt: string;
    }>("/ai/settings", {}, token),
  updateAiSettings: (
    token: string,
    body: {
      profile: string;
      autoSelect: boolean;
      preferredProvider: string;
      preferredModel: string;
      ollamaBaseUrl: string;
    },
  ) =>
    request<{
      profile: string;
      autoSelect: boolean;
      preferredProvider: string;
      preferredModel: string;
      ollamaBaseUrl: string;
      active: {
        providerId: string;
        modelId: string;
        displayName: string;
        paid: boolean;
        local: boolean;
        reason: string;
      };
      updatedAt: string;
    }>("/ai/settings", { method: "PUT", body: JSON.stringify(body) }, token),
  aiModels: (token: string) =>
    request<{
      ollamaReachable: boolean;
      active: {
        providerId: string;
        modelId: string;
        displayName: string;
        paid: boolean;
        local: boolean;
        reason: string;
      };
      models: {
        id: string;
        providerId: string;
        displayName: string;
        description: string;
        requiresLocalRuntime: boolean;
        available: boolean;
        free: boolean;
        availabilityNote: string;
      }[];
    }>("/ai/models", {}, token),
  refreshAiModels: (token: string) =>
    request<{
      ollamaReachable: boolean;
      active: {
        providerId: string;
        modelId: string;
        displayName: string;
        paid: boolean;
        local: boolean;
        reason: string;
      };
      models: {
        id: string;
        providerId: string;
        displayName: string;
        description: string;
        requiresLocalRuntime: boolean;
        available: boolean;
        free: boolean;
        availabilityNote: string;
      }[];
    }>("/ai/models/refresh", { method: "POST" }, token),
  aiAssist: (token: string, workspaceId: string, body: { kind: string; input?: string }) =>
    request<{ provider: string; model: string; paid: boolean; output: string }>(
      `/workspaces/${workspaceId}/ai/assist`,
      { method: "POST", body: JSON.stringify(body) },
      token,
    ),
  listLifeItems: (token: string, workspaceId: string, area: string) =>
    request<
      {
        id: string;
        workspaceId: string;
        area: string;
        title: string;
        notes?: string | null;
        status: string;
        excludeFromAi: boolean;
        category?: string | null;
        amount?: number | null;
        unit?: string | null;
        dueAt?: string | null;
        recordedAt?: string | null;
        createdAt: string;
        updatedAt: string;
      }[]
    >(`/workspaces/${workspaceId}/life/${encodeURIComponent(area)}`, {}, token),
  lifeAreaSummary: (token: string, workspaceId: string, area: string) =>
    request<{ area: string; openCount: number; doneCount: number; amountSum: number; amountUnit?: string | null }>(
      `/workspaces/${workspaceId}/life/${encodeURIComponent(area)}/summary`,
      {},
      token,
    ),
  createLifeItem: (
    token: string,
    workspaceId: string,
    area: string,
    body: {
      title: string;
      notes?: string;
      status?: string;
      excludeFromAi?: boolean;
      category?: string;
      amount?: number;
      unit?: string;
      dueAt?: string;
      recordedAt?: string;
    },
  ) =>
    request<{
      id: string;
      workspaceId: string;
      area: string;
      title: string;
      notes?: string | null;
      status: string;
      excludeFromAi: boolean;
      category?: string | null;
      amount?: number | null;
      unit?: string | null;
      createdAt: string;
      updatedAt: string;
    }>(`/workspaces/${workspaceId}/life/${encodeURIComponent(area)}`, { method: "POST", body: JSON.stringify(body) }, token),
  updateLifeItem: (
    token: string,
    workspaceId: string,
    area: string,
    itemId: string,
    body: {
      title: string;
      notes?: string;
      status: string;
      excludeFromAi: boolean;
      category?: string | null;
      amount?: number | null;
      unit?: string | null;
      dueAt?: string | null;
      recordedAt?: string | null;
    },
  ) =>
    request<{
      id: string;
      workspaceId: string;
      area: string;
      title: string;
      notes?: string | null;
      status: string;
      excludeFromAi: boolean;
      createdAt: string;
      updatedAt: string;
    }>(
      `/workspaces/${workspaceId}/life/${encodeURIComponent(area)}/${itemId}`,
      { method: "PUT", body: JSON.stringify(body) },
      token,
    ),
  deleteLifeItem: (token: string, workspaceId: string, area: string, itemId: string) =>
    request<void>(
      `/workspaces/${workspaceId}/life/${encodeURIComponent(area)}/${itemId}`,
      { method: "DELETE" },
      token,
    ),
  listMemory: (token: string, workspaceId: string) =>
    request<
      {
        id: string;
        workspaceId: string;
        kind: string;
        content: string;
        sensitivity: string;
        sourceRef?: string | null;
        excludeFromAi: boolean;
        expiresAt?: string | null;
        createdAt: string;
        updatedAt: string;
      }[]
    >(`/workspaces/${workspaceId}/ai/memory`, {}, token),
  createMemory: (
    token: string,
    workspaceId: string,
    body: { kind: string; content: string; sensitivity?: string; excludeFromAi?: boolean },
  ) =>
    request<{ id: string; kind: string; content: string; sensitivity: string; excludeFromAi: boolean }>(
      `/workspaces/${workspaceId}/ai/memory`,
      { method: "POST", body: JSON.stringify(body) },
      token,
    ),
  deleteMemory: (token: string, workspaceId: string, memoryId: string) =>
    request<void>(`/workspaces/${workspaceId}/ai/memory/${memoryId}`, { method: "DELETE" }, token),
  listIntegrations: (token: string, workspaceId: string) =>
    request<
      {
        key: string;
        displayName: string;
        description: string;
        optional: boolean;
        localOnly: boolean;
        enabled: boolean;
        connectionId?: string | null;
      }[]
    >(`/workspaces/${workspaceId}/integrations`, {}, token),
  setIntegrationEnabled: (token: string, workspaceId: string, providerKey: string, enabled: boolean) =>
    request<{
      key: string;
      displayName: string;
      description: string;
      optional: boolean;
      localOnly: boolean;
      enabled: boolean;
      connectionId?: string | null;
    }>(
      `/workspaces/${workspaceId}/integrations/${encodeURIComponent(providerKey)}/enabled`,
      { method: "PUT", body: JSON.stringify({ enabled }) },
      token,
    ),
  exportIcs: async (token: string, workspaceId: string) => {
    const res = await fetch(`${API_BASE}/workspaces/${workspaceId}/integrations/ics/export`, {
      headers: { ...authHeaders(token) },
    });
    if (!res.ok) {
      if (res.status === 401) clearLocalSession();
      throw new Error(`ICS export failed (${res.status})`);
    }
    return res.text();
  },
  importIcs: (token: string, workspaceId: string, ics: string) =>
    request<{ imported: number; skipped: number; warnings: string[] }>(
      `/workspaces/${workspaceId}/integrations/ics/import`,
      { method: "POST", body: JSON.stringify({ ics }) },
      token,
    ),
  setIcsFeedUrl: (token: string, workspaceId: string, feedUrl: string) =>
    request<{ key: string; enabled: boolean }>(
      `/workspaces/${workspaceId}/integrations/ics-feed/url`,
      { method: "PUT", body: JSON.stringify({ feedUrl }) },
      token,
    ),
  syncIcsFeed: (token: string, workspaceId: string) =>
    request<{ imported: number; message: string }>(
      `/workspaces/${workspaceId}/integrations/ics-feed/sync`,
      { method: "POST" },
      token,
    ),
  startOAuth: (token: string, workspaceId: string, providerKey: string) =>
    request<{ providerKey: string; authorizationUrl: string | null; credentialsConfigured: boolean }>(
      `/workspaces/${workspaceId}/integrations/${encodeURIComponent(providerKey)}/oauth/start`,
      {},
      token,
    ),
  syncOAuthCalendar: (token: string, workspaceId: string, providerKey: string) =>
    request<{ imported: number; message: string }>(
      `/workspaces/${workspaceId}/integrations/${encodeURIComponent(providerKey)}/oauth/sync`,
      { method: "POST" },
      token,
    ),
  accountMe: (token: string) =>
    request<{
      userId: string;
      email: string;
      displayName: string;
      createdAt: string;
      subscription: {
        plan: string;
        status: string;
        features: string[];
        maxWorkspaceMembers: number;
        maxAiMemoryEntries: number;
      };
    }>("/account/me", {}, token),
  exportAccount: (token: string) => request<Record<string, unknown>>("/account/export", {}, token),
  deleteAccount: (token: string) => request<void>("/account/delete", { method: "POST" }, token),
  subscription: (token: string) =>
    request<{
      plan: string;
      status: string;
      billingProvider: string;
      features: string[];
      maxWorkspaceMembers: number;
      maxAiMemoryEntries: number;
    }>("/billing/subscription", {}, token),
  changePlan: (token: string, plan: string) =>
    request<{ plan: string; status: string; features: string[] }>(
      "/billing/plan",
      { method: "POST", body: JSON.stringify({ plan }) },
      token,
    ),
  listTenants: (token: string) =>
    request<{ id: string; name: string; slug: string; role: string }[]>("/tenants", {}, token),
  createTenant: (token: string, name: string) =>
    request<{ id: string; name: string; slug: string; role: string }>(
      "/tenants",
      { method: "POST", body: JSON.stringify({ name }) },
      token,
    ),
  inviteToWorkspace: (token: string, workspaceId: string, email: string, role?: string) =>
    request<{ id: string; token: string; email: string; expiresAt: string }>(
      `/workspaces/${workspaceId}/invites`,
      { method: "POST", body: JSON.stringify({ email, role: role ?? "MEMBER" }) },
      token,
    ),
  listInvites: (token: string, workspaceId: string) =>
    request<{ id: string; email: string; role: string; token: string; acceptedAt?: string | null }[]>(
      `/workspaces/${workspaceId}/invites`,
      {},
      token,
    ),
  acceptInvite: (token: string, inviteToken: string) =>
    request<{ id: string; acceptedAt?: string | null }>(
      "/invites/accept",
      { method: "POST", body: JSON.stringify({ token: inviteToken }) },
      token,
    ),
  onboarding: (token: string) =>
    request<{ completed: boolean; steps: { key: string; label: string; done: boolean }[] }>(
      "/onboarding",
      {},
      token,
    ),
  dismissOnboarding: (token: string) =>
    request<{ completed: boolean }>("/onboarding/dismiss", { method: "POST" }, token),
};

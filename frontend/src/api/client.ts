const API_BASE = import.meta.env.VITE_API_BASE ?? "http://localhost:8080/api/v1";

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
  title: string;
  notes?: string | null;
  status: string;
  priority: string;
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

export type TodayResponse = {
  dueToday: Task[];
  overdue: Task[];
  openInboxCount: number;
};

function authHeaders(token?: string | null): HeadersInit {
  const headers: Record<string, string> = { "Content-Type": "application/json" };
  if (token) headers.Authorization = `Bearer ${token}`;
  return headers;
}

async function request<T>(path: string, options: RequestInit = {}, token?: string | null): Promise<T> {
  const res = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers: { ...authHeaders(token), ...(options.headers ?? {}) },
  });
  if (!res.ok) {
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
  listTasks: (token: string, workspaceId: string) =>
    request<Task[]>(`/workspaces/${workspaceId}/tasks`, {}, token),
  createTask: (
    token: string,
    workspaceId: string,
    body: { title: string; notes?: string; priority?: string; dueAt?: string | null; projectId?: string | null },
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
    },
  ) =>
    request<Task>(
      `/workspaces/${workspaceId}/tasks/${taskId}`,
      { method: "PUT", body: JSON.stringify(body) },
      token,
    ),
  listProjects: (token: string, workspaceId: string) =>
    request<Project[]>(`/workspaces/${workspaceId}/projects`, {}, token),
  createProject: (token: string, workspaceId: string, body: { name: string; description?: string }) =>
    request<Project>(`/workspaces/${workspaceId}/projects`, { method: "POST", body: JSON.stringify(body) }, token),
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
    request<Task[]>(`/search?workspaceId=${encodeURIComponent(workspaceId)}&q=${encodeURIComponent(q)}`, {}, token),
  exportWorkspace: (token: string, workspaceId: string) =>
    request<Record<string, unknown>>(`/workspaces/${workspaceId}/export`, {}, token),
};

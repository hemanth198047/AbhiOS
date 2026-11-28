import { create } from "zustand";
import { persist } from "zustand/middleware";
import type { Workspace } from "../api/client";

type WorkspaceState = {
  workspaces: Workspace[];
  activeWorkspaceId: string | null;
  setWorkspaces: (workspaces: Workspace[]) => void;
  setActiveWorkspaceId: (id: string | null) => void;
};

export const useWorkspaceStore = create<WorkspaceState>()(
  persist(
    (set) => ({
      workspaces: [],
      activeWorkspaceId: null,
      setWorkspaces: (workspaces) =>
        set((state) => {
          const stillActive = workspaces.some((w) => w.id === state.activeWorkspaceId);
          return {
            workspaces,
            activeWorkspaceId: stillActive
              ? state.activeWorkspaceId
              : workspaces[0]?.id ?? null,
          };
        }),
      setActiveWorkspaceId: (id) => set({ activeWorkspaceId: id }),
    }),
    { name: "abhios-workspace" },
  ),
);

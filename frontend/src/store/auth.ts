import { create } from "zustand";
import { persist } from "zustand/middleware";

type AuthState = {
  token: string | null;
  userId: string | null;
  email: string | null;
  displayName: string | null;
  setAuth: (payload: { token: string; userId: string; email: string; displayName: string }) => void;
  clear: () => void;
};

export const useAuth = create<AuthState>()(
  persist(
    (set) => ({
      token: null,
      userId: null,
      email: null,
      displayName: null,
      setAuth: (payload) => set(payload),
      clear: () => set({ token: null, userId: null, email: null, displayName: null }),
    }),
    { name: "abhios-auth" },
  ),
);

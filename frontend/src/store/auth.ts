import { create } from "zustand";
import { persist } from "zustand/middleware";

const HAS_ACCOUNT_KEY = "abhios-has-account";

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
      setAuth: (payload) => {
        try {
          localStorage.setItem(HAS_ACCOUNT_KEY, "1");
        } catch {
          /* ignore */
        }
        set(payload);
      },
      clear: () => {
        // Keep HAS_ACCOUNT_KEY so sign-out returns to Sign in, not Create account.
        set({ token: null, userId: null, email: null, displayName: null });
      },
    }),
    { name: "abhios-auth" },
  ),
);

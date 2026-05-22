import React, { createContext, useContext, useMemo, useState } from 'react';

import { authApi } from '../api/modules';

const AuthContext = createContext(null);

function readStoredUser() {
  const raw = localStorage.getItem('workorder_user');
  if (!raw) {
    return null;
  }
  try {
    return JSON.parse(raw);
  } catch (_error) {
    return null;
  }
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(readStoredUser);

  const value = useMemo(
    () => ({
      user,
      isLogin: Boolean(user?.username),
      async login(payload) {
        const loginRes = await authApi.login(payload);
        localStorage.setItem('workorder_user', JSON.stringify(loginRes));
        setUser(loginRes);
        return loginRes;
      },
      logout() {
        localStorage.removeItem('workorder_user');
        setUser(null);
      }
    }),
    [user]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth 必须在 AuthProvider 中使用');
  }
  return context;
}

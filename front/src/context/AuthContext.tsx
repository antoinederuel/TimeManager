import React, { createContext, useState, useEffect, useContext, type ReactNode } from 'react';
import authService from '../services/auth.service';
import userService from '../services/user.service';
import { jwtDecode } from 'jwt-decode';

export interface Role {
  id: string;
  name: string;
}

export interface User {
  id: string;
  firstName: string;
  lastName: string;
  email: string;
  phoneNumber: string;
  role: Role;
}

interface AuthContextType {
  currentUser: User | undefined;
  loading: boolean;
  login: (email: string, password: string) => Promise<void>;
  logout: () => void;
}

export const AuthContext = createContext<AuthContextType>({
  currentUser: undefined,
  loading: true,
  login: async () => {},
  logout: () => {},
});

interface AuthProviderProps {
  children: ReactNode;
}

interface JwtPayload {
  sub: string;
  userId: string;
  exp: number;
}

export const AuthProvider: React.FC<AuthProviderProps> = ({ children }) => {
  const [currentUser, setCurrentUser] = useState<User | undefined>(undefined);
  const [loading, setLoading] = useState<boolean>(true);

  useEffect(() => {
    const initAuth = async () => {
      const token = authService.getCurrentUser();
      if (token) {
        try {
          const decoded = jwtDecode<JwtPayload>(token);
          // Check if token is expired
          if (decoded.exp * 1000 < Date.now()) {
            authService.logout();
            setCurrentUser(undefined);
          } else {
            const response = await userService.getUserById(decoded.userId);
            setCurrentUser(response.data);
          }
        } catch (error) {
          console.error("Failed to fetch user profile", error);
          authService.logout();
          setCurrentUser(undefined);
        }
      }
      setLoading(false);
    };

    initAuth();
  }, []);

  const login = async (email: string, password: string) => {
    try {
      const data = await authService.login(email, password);
      // data.token is the token
      const decoded = jwtDecode<JwtPayload>(data.token);
      const userResponse = await userService.getUserById(decoded.userId);
      setCurrentUser(userResponse.data);
    } catch (error) {
      throw error;
    }
  };

  const logout = () => {
    authService.logout();
    setCurrentUser(undefined);
  };

  return (
    <AuthContext.Provider value={{ currentUser, loading, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => useContext(AuthContext);

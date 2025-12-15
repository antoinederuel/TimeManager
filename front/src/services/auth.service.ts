import api from './api';

const login = async (email: string, password: string): Promise<any> => {
  const response = await api.post('/auth/login', { email, password });
  if (response.data.token) {
    localStorage.setItem('token', response.data.token);
  }
  return response.data;
};

const logout = (): void => {
  localStorage.removeItem('token');
};

const getCurrentUser = (): string | null => {
  return localStorage.getItem('token');
};

const authService = {
  login,
  logout,
  getCurrentUser,
};

export default authService;

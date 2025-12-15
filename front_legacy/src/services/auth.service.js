import api from './api';

const login = async (email, password) => {
  const response = await api.post('/auth/login', { email, password });
  if (response.data.token) {
    localStorage.setItem('token', response.data.token);
  }
  return response.data;
};

const logout = () => {
  localStorage.removeItem('token');
};

const getCurrentUser = () => {
  // You might want to decode the token here or fetch user details
  // For now, we just check if a token exists
  return localStorage.getItem('token');
};

const authService = {
  login,
  logout,
  getCurrentUser,
};

export default authService;

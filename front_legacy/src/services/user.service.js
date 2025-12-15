import api from './api';

const getAllUsers = (page = 0, size = 10, query = '') => {
  return api.get(`/users?page=${page}&size=${size}&query=${query}`);
};

const getUserById = (id) => {
  return api.get(`/users/${id}`);
};

const createUser = (data) => {
  return api.post('/users', data);
};

const updateUser = (id, data) => {
  return api.put(`/users/${id}`, data);
};

const deleteUser = (id) => {
  return api.delete(`/users/${id}`);
};

const getUserClocks = (id) => {
  return api.get(`/users/${id}/clocks`);
};

const userService = {
  getAllUsers,
  getUserById,
  createUser,
  updateUser,
  deleteUser,
  getUserClocks,
};

export default userService;

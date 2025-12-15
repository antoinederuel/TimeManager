import api from './api';

const getAllTeams = (page = 0, size = 10) => {
  return api.get(`/teams?page=${page}&size=${size}`);
};

const getTeamById = (id: string) => {
  return api.get(`/teams/${id}`);
};

const createTeam = (data: any) => {
  return api.post('/teams', data);
};

const updateTeam = (id: string, data: any) => {
  return api.put(`/teams/${id}`, data);
};

const deleteTeam = (id: string) => {
  return api.delete(`/teams/${id}`);
};

const getTeamsByMember = (memberId: string) => {
  return api.get(`/teams/user/${memberId}`);
};

const getTeamsByManager = (managerId: string) => {
  return api.get(`/teams/manager/${managerId}`);
};

const addMember = (teamId: string, userId: string) => {
  return api.post(`/teams/${teamId}/users/${userId}`);
};

const removeMember = (teamId: string, userId: string) => {
  return api.delete(`/teams/${teamId}/users/${userId}`);
};

const teamService = {
  getAllTeams,
  getTeamById,
  createTeam,
  updateTeam,
  deleteTeam,
  getTeamsByMember,
  getTeamsByManager,
  addMember,
  removeMember
};

export default teamService;

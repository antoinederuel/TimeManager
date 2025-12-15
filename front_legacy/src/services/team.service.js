import api from './api';

const getAllTeams = (page = 0, size = 10) => {
  return api.get(`/teams?page=${page}&size=${size}`);
};

const getTeamById = (id) => {
  return api.get(`/teams/${id}`);
};

const createTeam = (data) => {
  return api.post('/teams', data);
};

const updateTeam = (id, data) => {
  return api.put(`/teams/${id}`, data);
};

const deleteTeam = (id) => {
  return api.delete(`/teams/${id}`);
};

const getTeamsByMember = (memberId) => {
  return api.get(`/teams/user/${memberId}`);
};

const teamService = {
  getAllTeams,
  getTeamById,
  createTeam,
  updateTeam,
  deleteTeam,
  getTeamsByMember,
};

export default teamService;

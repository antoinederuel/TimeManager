import api from './api';

const getTotalHoursPerUser = (data) => {
  return api.get('/kpi/users/total-hours', { data }); // Sending body in GET request (axios supports this but it's non-standard)
};

const getAvgHoursPerDayPerUser = (data) => {
  return api.get('/kpi/users/avg-hours-day', { data });
};

const getDaysPresentPerUser = (data) => {
  return api.get('/kpi/users/days-present', { data });
};

const getDaysAbsentPerUser = (data) => {
  return api.get('/kpi/users/days-absent', { data });
};

const getPresenceRatePerUser = (data) => {
  return api.get('/kpi/users/presence-rate', { data });
};

const getDaysLatePerUser = (data) => {
  return api.get('/kpi/users/days-late', { data });
};

const getTotalLatenessMinutesPerUser = (data) => {
  return api.get('/kpi/users/total-lateness', { data });
};

const kpiService = {
  getTotalHoursPerUser,
  getAvgHoursPerDayPerUser,
  getDaysPresentPerUser,
  getDaysAbsentPerUser,
  getPresenceRatePerUser,
  getDaysLatePerUser,
  getTotalLatenessMinutesPerUser,
};

export default kpiService;

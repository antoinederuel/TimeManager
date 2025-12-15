import api from './api';

const clockIn = () => {
  return api.post('/clocks/in');
};

const clockOut = () => {
  return api.post('/clocks/out');
};

const getClocksForUser = (userId) => {
  return api.get(`/clocks/users/${userId}/summary`);
};

const submitManualClock = (data) => {
  return api.post('/clocks/manual', data);
};

const clockService = {
  clockIn,
  clockOut,
  getClocksForUser,
  submitManualClock,
};

export default clockService;

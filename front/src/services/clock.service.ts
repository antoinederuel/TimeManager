import api from './api';

const clockIn = () => {
  return api.post('/clocks/in');
};

const clockOut = () => {
  return api.post('/clocks/out');
};

const getClocksForUser = (userId: string) => {
  return api.get(`/clocks/users/${userId}/summary`);
};

const submitManualClock = (data: any) => {
  return api.post('/clocks/manual', data);
};

const getPendingClocks = () => {
  return api.get('/clocks/manager/pending');
};

const updateClockStatus = (clockId: string, statusName: string) => {
  return api.put(`/clocks/${clockId}/status?statusName=${statusName}`);
};

const clockService = {
  clockIn,
  clockOut,
  getClocksForUser,
  submitManualClock,
  getPendingClocks,
  updateClockStatus
};

export default clockService;

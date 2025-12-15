import api from './api';

const getTotalHoursPerUser = (data: any) => {
  return api.request({
    method: 'GET',
    url: '/kpi/users/total-hours',
    data: data
  });
};

const getAvgHoursPerDayPerUser = (data: any) => {
  return api.request({
    method: 'GET',
    url: '/kpi/users/avg-hours-day',
    data: data
  });
};

const getDaysPresentPerUser = (data: any) => {
  return api.request({
    method: 'GET',
    url: '/kpi/users/days-present',
    data: data
  });
};

const getDaysAbsentPerUser = (data: any) => {
  return api.request({
    method: 'GET',
    url: '/kpi/users/days-absent',
    data: data
  });
};

const getPresenceRatePerUser = (data: any) => {
  return api.request({
    method: 'GET',
    url: '/kpi/users/presence-rate',
    data: data
  });
};

const getDaysLatePerUser = (data: any) => {
  return api.request({
    method: 'GET',
    url: '/kpi/users/days-late',
    data: data
  });
};

const getTotalLatenessMinutesPerUser = (data: any) => {
  return api.request({
    method: 'GET',
    url: '/kpi/users/total-lateness',
    data: data
  });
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

import React, { useState, useEffect, useContext } from 'react';
import clockService from '../services/clock.service';
import { AuthContext } from '../context/AuthContext';

const Dashboard = () => {
  const { currentUser } = useContext(AuthContext);
  const [message, setMessage] = useState('');
  // eslint-disable-next-line no-unused-vars
  const [clocks, setClocks] = useState([]);

  useEffect(() => {
    if (currentUser) {
      // Logic to fetch clocks if needed
    }
  }, [currentUser]);

  const handleClockIn = async () => {
    try {
      await clockService.clockIn();
      setMessage('Clocked In successfully!');
    } catch (error) {
      setMessage('Error clocking in.');
    }
  };

  const handleClockOut = async () => {
    try {
      await clockService.clockOut();
      setMessage('Clocked Out successfully!');
    } catch (error) {
      setMessage('Error clocking out.');
    }
  };

  return (
    <div className="card">
      <h1>Dashboard</h1>
      <p>Welcome back!</p>
      
      <div className="dashboard-actions">
        <button onClick={handleClockIn} className="btn btn-success">Clock In</button>
        <button onClick={handleClockOut} className="btn btn-danger">Clock Out</button>
      </div>

      {message && <p className="mt-4 success-message">{message}</p>}
    </div>
  );
};

export default Dashboard;

import React, { useContext } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { AuthContext } from '../context/AuthContext';

const Navbar = () => {
  const { currentUser, logout } = useContext(AuthContext);
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <nav className="navbar">
      <div className="navbar-links">
        <Link to="/" className="navbar-brand">TimeManager</Link>
        {currentUser && (
          <>
            <Link to="/dashboard" className="nav-link">Dashboard</Link>
            <Link to="/users" className="nav-link">Users</Link>
            <Link to="/teams" className="nav-link">Teams</Link>
            <Link to="/kpi" className="nav-link">KPI</Link>
          </>
        )}
      </div>
      <div>
        {currentUser ? (
          <button onClick={handleLogout} className="btn-logout">Logout</button>
        ) : (
          <Link to="/login" className="btn btn-primary">Login</Link>
        )}
      </div>
    </nav>
  );
};

export default Navbar;

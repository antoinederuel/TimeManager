import React, { useContext, useState, useRef, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { AuthContext } from '../context/AuthContext';

const Navbar: React.FC = () => {
  const { currentUser, logout } = useContext(AuthContext);
  const navigate = useNavigate();
  const [isDropdownOpen, setIsDropdownOpen] = useState(false);
  const dropdownRef = useRef<HTMLDivElement>(null);

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  // Close dropdown when clicking outside
  useEffect(() => {
    const handleClickOutside = (event: MouseEvent) => {
      if (dropdownRef.current && !dropdownRef.current.contains(event.target as Node)) {
        setIsDropdownOpen(false);
      }
    };
    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, []);

  const isAdmin = currentUser?.role.name === 'ADMIN';
  const isManager = currentUser?.role.name === 'MANAGER';

  return (
    <nav className="bg-white shadow-md px-8 py-4 flex justify-between items-center sticky top-0 z-50">
      <div className="flex items-center gap-6">
        <Link to="/" className="text-2xl font-bold text-indigo-600 hover:text-indigo-700 transition-colors">
          TimeManager
        </Link>
      </div>
      <div>
        {currentUser ? (
          <div className="relative" ref={dropdownRef}>
            <button 
              onClick={() => setIsDropdownOpen(!isDropdownOpen)}
              className="flex items-center gap-3 focus:outline-none hover:bg-slate-50 p-2 rounded-lg transition-colors"
            >
              <div className="text-right hidden sm:block">
                <div className="text-sm font-bold text-slate-700">{currentUser.firstName} {currentUser.lastName}</div>
                <div className="text-xs text-slate-500 font-medium">{currentUser.role.name}</div>
              </div>
              <div className="h-10 w-10 rounded-full bg-indigo-100 flex items-center justify-center text-indigo-600 font-bold border border-indigo-200">
                {currentUser.firstName.charAt(0)}
              </div>
              <svg className={`w-4 h-4 text-slate-400 transition-transform ${isDropdownOpen ? 'rotate-180' : ''}`} fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M19 9l-7 7-7-7" />
              </svg>
            </button>

            {isDropdownOpen && (
              <div className="absolute right-0 mt-2 w-56 bg-white rounded-xl shadow-xl border border-slate-100 py-2 z-50 animate-in fade-in slide-in-from-top-2 duration-200">
                <div className="px-4 py-2 border-b border-slate-100 sm:hidden">
                  <div className="text-sm font-bold text-slate-700">{currentUser.firstName}</div>
                  <div className="text-xs text-slate-500">{currentUser.role.name}</div>
                </div>
                
                <Link 
                  to="/dashboard" 
                  className="block px-4 py-2 text-sm text-slate-700 hover:bg-indigo-50 hover:text-indigo-700"
                  onClick={() => setIsDropdownOpen(false)}
                >
                  My Dashboard
                </Link>

                {(isAdmin || isManager) && (
                  <>
                    <div className="my-1 border-t border-slate-100"></div>
                    <div className="px-4 py-1 text-xs font-semibold text-slate-400 uppercase tracking-wider">
                      Management
                    </div>
                    
                    {isAdmin && (
                      <Link 
                        to="/users" 
                        className="block px-4 py-2 text-sm text-slate-700 hover:bg-indigo-50 hover:text-indigo-700"
                        onClick={() => setIsDropdownOpen(false)}
                      >
                        Manage Users
                      </Link>
                    )}
                    
                    <Link 
                      to="/teams" 
                      className="block px-4 py-2 text-sm text-slate-700 hover:bg-indigo-50 hover:text-indigo-700"
                      onClick={() => setIsDropdownOpen(false)}
                    >
                      Manage Teams
                    </Link>
                    
                    <Link 
                      to="/kpi" 
                      className="block px-4 py-2 text-sm text-slate-700 hover:bg-indigo-50 hover:text-indigo-700"
                      onClick={() => setIsDropdownOpen(false)}
                    >
                      View KPIs
                    </Link>
                  </>
                )}

                <div className="my-1 border-t border-slate-100"></div>
                <button 
                  onClick={handleLogout}
                  className="block w-full text-left px-4 py-2 text-sm text-red-600 hover:bg-red-50"
                >
                  Logout
                </button>
              </div>
            )}
          </div>
        ) : (
          <Link 
            to="/login" 
            className="px-4 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 transition-colors font-semibold"
          >
            Login
          </Link>
        )}
      </div>
    </nav>
  );
};

export default Navbar;

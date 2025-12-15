import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import EmployeeDashboard from './EmployeeDashboard';
import userService from '../../services/user.service';
import teamService from '../../services/team.service';
import UserSelector from '../../components/UserSelector';

const AdminDashboard: React.FC = () => {
  const [stats, setStats] = useState({ users: 0, teams: 0 });
  const [showUserForm, setShowUserForm] = useState(false);
  const [showTeamForm, setShowTeamForm] = useState(false);
  const [message, setMessage] = useState<{ type: 'success' | 'error'; text: string } | null>(null);
  
  // User Selector State
  const [showManagerSelector, setShowManagerSelector] = useState(false);
  const [showMemberSelector, setShowMemberSelector] = useState(false);
  const [selectedManagerName, setSelectedManagerName] = useState('');
  const [selectedMemberNames, setSelectedMemberNames] = useState<string[]>([]);

  // Form States
  const [newUser, setNewUser] = useState({
    email: '', password: '', firstName: '', lastName: '', phoneNumber: '', roleName: 'USER'
  });
  const [newTeam, setNewTeam] = useState({ name: '', description: '', managerId: '', members: [] as string[] });

  useEffect(() => {
    fetchStats();
  }, []);

  const fetchStats = async () => {
    try {
      const usersRes = await userService.getAllUsers(0, 1); // Just to get totalElements
      const teamsRes = await teamService.getAllTeams(0, 1);
      setStats({
        users: usersRes.data.totalElements,
        teams: teamsRes.data.totalElements
      });
    } catch (error) {
      console.error("Error fetching stats", error);
    }
  };

  const handleCreateUser = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await userService.createUser(newUser);
      setMessage({ type: 'success', text: 'User created successfully!' });
      setShowUserForm(false);
      setNewUser({ email: '', password: '', firstName: '', lastName: '', phoneNumber: '', roleName: 'USER' });
      fetchStats();
    } catch (error: any) {
      console.error("Create user error:", error);
      let errorMsg = 'Failed to create user.';
      
      if (error.response && error.response.data) {
        const data = error.response.data;
        // Handle Spring Boot Validation Errors (Map<Field, Message>)
        if (typeof data === 'object' && !data.error) {
           const validationErrors = Object.values(data).join('\n');
           if (validationErrors) errorMsg = validationErrors;
        } 
        // Handle Generic Exceptions (Map<"error", Message>)
        else if (data.error) {
           errorMsg = data.error;
        }
      }
      setMessage({ type: 'error', text: errorMsg });
    }
  };

  const handleCreateTeam = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await teamService.createTeam(newTeam);
      setMessage({ type: 'success', text: 'Team created successfully!' });
      setShowTeamForm(false);
      setNewTeam({ name: '', description: '', managerId: '', members: [] });
      setSelectedManagerName('');
      setSelectedMemberNames([]);
      fetchStats();
    } catch (error: any) {
      const errorMsg = error.response?.data?.error || 'Failed to create team.';
      setMessage({ type: 'error', text: errorMsg });
    }
  };

  return (
    <div className="space-y-10">
      {/* Admin Section */}
      <div>
        <div className="flex justify-between items-center mb-6">
          <h1 className="text-3xl font-bold text-slate-800">Admin Control Center</h1>
          <div className="flex gap-3">
            <button 
              onClick={() => { setShowUserForm(!showUserForm); setShowTeamForm(false); }}
              className="px-4 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 transition-colors font-medium shadow-sm"
            >
              + New User
            </button>
            <button 
              onClick={() => { setShowTeamForm(!showTeamForm); setShowUserForm(false); }}
              className="px-4 py-2 bg-teal-600 text-white rounded-lg hover:bg-teal-700 transition-colors font-medium shadow-sm"
            >
              + New Team
            </button>
          </div>
        </div>

        {message && (
          <div className={`p-4 mb-6 rounded-lg ${message.type === 'success' ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'}`}>
            {message.text}
            <button onClick={() => setMessage(null)} className="float-right font-bold">&times;</button>
          </div>
        )}

        {/* Quick Stats */}
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
          <div className="bg-white p-6 rounded-xl shadow-sm border border-slate-200 flex items-center justify-between">
            <div>
              <p className="text-slate-500 text-sm font-medium uppercase tracking-wider">Total Users</p>
              <p className="text-3xl font-bold text-slate-800 mt-1">{stats.users}</p>
            </div>
            <div className="h-12 w-12 bg-indigo-100 rounded-full flex items-center justify-center text-indigo-600">
              <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M12 4.354a4 4 0 110 5.292M15 21H3v-1a6 6 0 0112 0v1zm0 0h6v-1a6 6 0 00-9-5.197M13 7a4 4 0 11-8 0 4 4 0 018 0z" /></svg>
            </div>
          </div>
          <div className="bg-white p-6 rounded-xl shadow-sm border border-slate-200 flex items-center justify-between">
            <div>
              <p className="text-slate-500 text-sm font-medium uppercase tracking-wider">Total Teams</p>
              <p className="text-3xl font-bold text-slate-800 mt-1">{stats.teams}</p>
            </div>
            <div className="h-12 w-12 bg-teal-100 rounded-full flex items-center justify-center text-teal-600">
              <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z" /></svg>
            </div>
          </div>
          <div className="bg-white p-6 rounded-xl shadow-sm border border-slate-200 flex items-center justify-between">
            <div>
              <p className="text-slate-500 text-sm font-medium uppercase tracking-wider">System Health</p>
              <p className="text-3xl font-bold text-green-600 mt-1">Good</p>
            </div>
            <div className="h-12 w-12 bg-green-100 rounded-full flex items-center justify-center text-green-600">
              <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" /></svg>
            </div>
          </div>
        </div>

        {/* Quick Create Forms */}
        {showUserForm && (
          <div className="bg-white p-6 rounded-xl shadow-lg border border-indigo-100 mb-8 animate-in fade-in slide-in-from-top-4">
            <h3 className="text-lg font-bold text-slate-800 mb-4">Create New User</h3>
            <form onSubmit={handleCreateUser} className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <input type="text" placeholder="First Name" required className="p-2 border rounded" value={newUser.firstName} onChange={e => setNewUser({...newUser, firstName: e.target.value})} />
              <input type="text" placeholder="Last Name" required className="p-2 border rounded" value={newUser.lastName} onChange={e => setNewUser({...newUser, lastName: e.target.value})} />
              <input type="email" placeholder="Email" required className="p-2 border rounded" value={newUser.email} onChange={e => setNewUser({...newUser, email: e.target.value})} />
              <input type="tel" placeholder="Phone Number" required className="p-2 border rounded" value={newUser.phoneNumber} onChange={e => setNewUser({...newUser, phoneNumber: e.target.value})} />
              <input type="password" placeholder="Password" required className="p-2 border rounded" value={newUser.password} onChange={e => setNewUser({...newUser, password: e.target.value})} />
              <select className="p-2 border rounded" value={newUser.roleName} onChange={e => setNewUser({...newUser, roleName: e.target.value})}>
                <option value="USER">Employee (User)</option>
                <option value="MANAGER">Manager</option>
                <option value="ADMIN">Admin</option>
              </select>
              <div className="md:col-span-2 flex justify-end gap-2 mt-2">
                <button type="button" onClick={() => setShowUserForm(false)} className="px-4 py-2 text-slate-600 hover:bg-slate-100 rounded">Cancel</button>
                <button type="submit" className="px-6 py-2 bg-indigo-600 text-white rounded hover:bg-indigo-700">Create User</button>
              </div>
            </form>
          </div>
        )}

        {showTeamForm && (
          <div className="bg-white p-6 rounded-xl shadow-lg border border-teal-100 mb-8 animate-in fade-in slide-in-from-top-4">
            <h3 className="text-lg font-bold text-slate-800 mb-4">Create New Team</h3>
            <form onSubmit={handleCreateTeam} className="grid grid-cols-1 gap-4">
              <input type="text" placeholder="Team Name" required className="p-2 border rounded" value={newTeam.name} onChange={e => setNewTeam({...newTeam, name: e.target.value})} />
              <textarea placeholder="Description" className="p-2 border rounded" value={newTeam.description} onChange={e => setNewTeam({...newTeam, description: e.target.value})} />
              
              {/* Manager Selection */}
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">Assign Manager</label>
                <div 
                  onClick={() => setShowManagerSelector(true)}
                  className="w-full p-2 border rounded cursor-pointer bg-white hover:bg-slate-50 flex justify-between items-center"
                >
                  <span className={selectedManagerName ? 'text-slate-800' : 'text-slate-400'}>
                    {selectedManagerName || 'Select a Manager...'}
                  </span>
                  <svg className="w-4 h-4 text-slate-400" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 9l-7 7-7-7" /></svg>
                </div>
              </div>

              {/* Members Selection */}
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">Add Members</label>
                <div 
                  onClick={() => setShowMemberSelector(true)}
                  className="w-full p-2 border rounded cursor-pointer bg-white hover:bg-slate-50 min-h-[42px]"
                >
                  {selectedMemberNames.length > 0 ? (
                    <div className="flex flex-wrap gap-2">
                      {selectedMemberNames.map((name, idx) => (
                        <span key={idx} className="bg-teal-100 text-teal-800 text-xs px-2 py-1 rounded-full">
                          {name}
                        </span>
                      ))}
                    </div>
                  ) : (
                    <span className="text-slate-400">Select Members...</span>
                  )}
                </div>
                <p className="text-xs text-slate-500 mt-1">{newTeam.members.length} members selected</p>
              </div>

              <div className="flex justify-end gap-2 mt-2">
                <button type="button" onClick={() => setShowTeamForm(false)} className="px-4 py-2 text-slate-600 hover:bg-slate-100 rounded">Cancel</button>
                <button type="submit" className="px-6 py-2 bg-teal-600 text-white rounded hover:bg-teal-700">Create Team</button>
              </div>
            </form>
          </div>
        )}

        {/* Modals */}
        {showManagerSelector && (
          <UserSelector 
            title="Select Team Manager"
            onCancel={() => setShowManagerSelector(false)}
            onSelect={(user: any) => {
              setNewTeam({ ...newTeam, managerId: user.id });
              setSelectedManagerName(`${user.firstName} ${user.lastName}`);
              setShowManagerSelector(false);
            }}
          />
        )}

        {showMemberSelector && (
          <UserSelector 
            title="Select Team Members"
            multiple
            initialSelected={newTeam.members}
            onCancel={() => setShowMemberSelector(false)}
            onSelect={(selectedUsers: any) => {
              // selectedUsers is now an array of User objects
              const ids = selectedUsers.map((u: any) => u.id);
              const names = selectedUsers.map((u: any) => `${u.firstName} ${u.lastName}`);
              
              setNewTeam({ ...newTeam, members: ids });
              setSelectedMemberNames(names);
              setShowMemberSelector(false);
            }}
          />
        )}

        {/* Navigation Cards */}
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
          <Link to="/users" className="group bg-white p-6 rounded-xl shadow-sm border border-slate-200 hover:border-indigo-300 hover:shadow-md transition-all">
            <h2 className="text-xl font-semibold mb-2 text-slate-800 group-hover:text-indigo-600">User Management &rarr;</h2>
            <p className="text-slate-500 text-sm">Full access to user list, roles, and detailed editing.</p>
          </Link>

          <Link to="/teams" className="group bg-white p-6 rounded-xl shadow-sm border border-slate-200 hover:border-teal-300 hover:shadow-md transition-all">
            <h2 className="text-xl font-semibold mb-2 text-slate-800 group-hover:text-teal-600">Team Management &rarr;</h2>
            <p className="text-slate-500 text-sm">Organize teams, assign managers, and oversee structures.</p>
          </Link>

          <Link to="/kpi" className="group bg-white p-6 rounded-xl shadow-sm border border-slate-200 hover:border-blue-300 hover:shadow-md transition-all">
            <h2 className="text-xl font-semibold mb-2 text-slate-800 group-hover:text-blue-600">System KPIs &rarr;</h2>
            <p className="text-slate-500 text-sm">View global statistics and performance metrics.</p>
          </Link>
        </div>
      </div>

      <div className="border-t border-slate-200 pt-8">
        <h2 className="text-2xl font-bold text-slate-700 mb-4">My Personal Space</h2>
        <EmployeeDashboard />
      </div>
    </div>
  );
};

export default AdminDashboard;

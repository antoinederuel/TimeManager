import React, { useState, useEffect } from 'react';
import { useAuth } from '../../context/AuthContext';
import teamService from '../../services/team.service';
import clockService from '../../services/clock.service';
import UserSelector from '../../components/UserSelector';
import TeamKPIStats from '../../components/TeamKPIStats';

const ManagerDashboard: React.FC = () => {
  const { currentUser: user } = useAuth();
  const [teams, setTeams] = useState<any[]>([]);
  const [pendingClocks, setPendingClocks] = useState<any[]>([]);
  const [selectedTeam, setSelectedTeam] = useState<any | null>(null);
  const [loading, setLoading] = useState(true);
  const [message, setMessage] = useState<{ type: 'success' | 'error'; text: string } | null>(null);
  
  // Member Management State
  const [showAddMember, setShowAddMember] = useState(false);
  const [showKPIs, setShowKPIs] = useState(false);

  useEffect(() => {
    if (user?.id) {
      fetchData();
    }
  }, [user?.id]);

  const fetchData = async () => {
    setLoading(true);
    try {
      const [teamsRes, pendingRes] = await Promise.all([
        teamService.getTeamsByManager(user!.id),
        clockService.getPendingClocks()
      ]);
      setTeams(teamsRes.data);
      setPendingClocks(pendingRes.data);
    } catch (error) {
      console.error("Error fetching manager data", error);
    } finally {
      setLoading(false);
    }
  };

  const handleValidateClock = async (clockId: string, status: 'Validate' | 'Refuse') => {
    try {
      await clockService.updateClockStatus(clockId, status);
      setMessage({ type: 'success', text: `Clock entry ${status.toLowerCase()}d successfully.` });
      // Refresh pending clocks
      const res = await clockService.getPendingClocks();
      setPendingClocks(res.data);
      
      // Clear message after 3 seconds
      setTimeout(() => setMessage(null), 3000);
    } catch (error) {
      console.error("Error updating clock status", error);
      setMessage({ type: 'error', text: 'Failed to update clock status.' });
    }
  };

  const handleAddMember = async (users: any[]) => {
    if (!selectedTeam) return;
    try {
      // Add all selected users
      // The API adds one by one. We can use Promise.all
      await Promise.all(users.map(u => teamService.addMember(selectedTeam.id, u.id)));
      
      setMessage({ type: 'success', text: 'Members added successfully!' });
      setShowAddMember(false);
      refreshTeams();
    } catch (error) {
      console.error("Error adding members", error);
      setMessage({ type: 'error', text: 'Failed to add members.' });
    }
  };

  const handleRemoveMember = async (userId: string) => {
    if (!selectedTeam || !window.confirm("Are you sure you want to remove this member?")) return;
    try {
      await teamService.removeMember(selectedTeam.id, userId);
      setMessage({ type: 'success', text: 'Member removed successfully.' });
      refreshTeams();
    } catch (error) {
      console.error("Error removing member", error);
      setMessage({ type: 'error', text: 'Failed to remove member.' });
    }
  };

  const refreshTeams = async () => {
    if (!user?.id) return;
    try {
      const res = await teamService.getTeamsByManager(user.id);
      setTeams(res.data);
      // Update selected team if it exists
      if (selectedTeam) {
        const updated = res.data.find((t: any) => t.id === selectedTeam.id);
        if (updated) setSelectedTeam(updated);
      }
    } catch (error) {
      console.error("Error refreshing teams", error);
    }
  };

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleString();
  };

  if (loading) return <div className="p-8 text-center">Loading dashboard...</div>;

  return (
    <div className="space-y-8 animate-in fade-in duration-500">
      <div className="flex justify-between items-center">
        <h1 className="text-3xl font-bold text-slate-800">Manager Dashboard</h1>
        <div className="text-sm text-slate-500">
          Welcome back, {user?.firstName}
        </div>
      </div>

      {message && (
        <div className={`p-4 rounded-lg ${message.type === 'success' ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'}`}>
          {message.text}
        </div>
      )}

      {/* Pending Validations Section */}
      <div className="bg-white rounded-xl shadow-sm border border-slate-200 overflow-hidden">
        <div className="p-6 border-b border-slate-100 flex justify-between items-center bg-orange-50">
          <div>
            <h2 className="text-xl font-bold text-slate-800 flex items-center gap-2">
              <svg className="w-5 h-5 text-orange-500" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" /></svg>
              Pending Validations
            </h2>
            <p className="text-sm text-slate-500 mt-1">Review and validate manual clock entries from your team.</p>
          </div>
          <span className="bg-orange-100 text-orange-700 px-3 py-1 rounded-full text-sm font-bold">
            {pendingClocks.length} Pending
          </span>
        </div>

        {pendingClocks.length === 0 ? (
          <div className="p-8 text-center text-slate-500">
            No pending validations. Good job!
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead className="bg-slate-50 text-slate-600 font-medium border-b border-slate-200">
                <tr>
                  <th className="p-4">Employee</th>
                  <th className="p-4">Date & Time</th>
                  <th className="p-4">Type</th>
                  <th className="p-4">Justification</th>
                  <th className="p-4 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {pendingClocks.map((clock) => (
                  <tr key={clock.id} className="hover:bg-slate-50 transition-colors">
                    <td className="p-4 font-medium text-slate-800">
                      {clock.user ? `${clock.user.firstName} ${clock.user.lastName}` : 'Unknown User'}
                    </td>
                    <td className="p-4 text-slate-600">
                      <div>In: {formatDate(clock.time)}</div>
                      {/* Note: The backend Clock object structure might vary. Assuming 'time' is the main timestamp. 
                          If it's a manual entry, it might have start/end or just one timestamp depending on implementation.
                          Based on ClockController, it seems to return a Clock object. 
                          Let's assume standard Clock fields. */}
                    </td>
                    <td className="p-4">
                      <span className={`px-2 py-1 rounded text-xs font-medium ${
                        clock.status.name === 'Waiting' ? 'bg-yellow-100 text-yellow-700' : 'bg-slate-100 text-slate-600'
                      }`}>
                        {clock.status.name}
                      </span>
                    </td>
                    <td className="p-4 text-slate-600 italic max-w-xs truncate">
                      "{clock.justification || 'No justification provided'}"
                    </td>
                    <td className="p-4 text-right space-x-2">
                      <button 
                        onClick={() => handleValidateClock(clock.id, 'Validate')}
                        className="px-3 py-1 bg-green-600 text-white rounded hover:bg-green-700 text-xs font-medium transition-colors"
                      >
                        Approve
                      </button>
                      <button 
                        onClick={() => handleValidateClock(clock.id, 'Refuse')}
                        className="px-3 py-1 bg-red-100 text-red-600 rounded hover:bg-red-200 text-xs font-medium transition-colors"
                      >
                        Reject
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* My Teams Section */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        {/* Team List */}
        <div className="lg:col-span-1 space-y-4">
          <h2 className="text-xl font-bold text-slate-800 flex items-center gap-2">
            <svg className="w-5 h-5 text-indigo-500" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z" /></svg>
            My Teams
          </h2>
          <div className="space-y-3">
            {teams.map(team => (
              <div 
                key={team.id}
                onClick={() => setSelectedTeam(team)}
                className={`p-4 rounded-lg border cursor-pointer transition-all ${
                  selectedTeam?.id === team.id 
                    ? 'bg-indigo-50 border-indigo-500 shadow-sm' 
                    : 'bg-white border-slate-200 hover:border-indigo-300 hover:shadow-sm'
                }`}
              >
                <h3 className="font-bold text-slate-800">{team.name}</h3>
                <p className="text-sm text-slate-500 mt-1 line-clamp-2">{team.description}</p>
                <div className="mt-3 flex items-center gap-2 text-xs text-slate-400">
                  <span className="bg-slate-100 px-2 py-1 rounded-full">{team.members?.length || 0} Members</span>
                </div>
              </div>
            ))}
            {teams.length === 0 && (
              <div className="p-4 bg-slate-50 rounded-lg text-center text-slate-500 text-sm">
                You are not managing any teams yet.
              </div>
            )}
          </div>
        </div>

        {/* Team Details & Members */}
        <div className="lg:col-span-2">
          {selectedTeam ? (
            <div className="bg-white rounded-xl shadow-sm border border-slate-200 p-6 animate-in fade-in slide-in-from-right-4">
              <div className="flex justify-between items-start mb-6">
                <div>
                  <h2 className="text-2xl font-bold text-slate-800">{selectedTeam.name}</h2>
                  <p className="text-slate-500 mt-1">{selectedTeam.description}</p>
                </div>
                <div className="flex gap-2">
                  <button 
                    onClick={() => setShowKPIs(true)}
                    className="bg-white border border-slate-200 text-slate-700 px-4 py-2 rounded-lg text-sm font-medium hover:bg-slate-50 transition-colors shadow-sm flex items-center gap-2"
                  >
                    <svg className="w-4 h-4 text-blue-500" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z" /></svg>
                    View KPIs
                  </button>
                  <button 
                    onClick={() => setShowAddMember(true)}
                    className="bg-indigo-600 text-white px-4 py-2 rounded-lg text-sm font-medium hover:bg-indigo-700 transition-colors shadow-sm flex items-center gap-2"
                  >
                    <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4v16m8-8H4" /></svg>
                    Add Member
                  </button>
                  <span className="bg-indigo-100 text-indigo-700 px-3 py-2 rounded-lg text-xs font-bold flex items-center">
                    Active
                  </span>
                </div>
              </div>

              <h3 className="font-bold text-slate-700 mb-4 border-b pb-2">Team Members</h3>
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                {selectedTeam.members?.map((member: any) => (
                  <div key={member.id} className="flex items-center justify-between p-3 bg-slate-50 rounded-lg border border-slate-100 group hover:border-indigo-200 transition-colors">
                    <div className="flex items-center">
                      <div className="w-10 h-10 rounded-full bg-indigo-100 flex items-center justify-center text-indigo-600 font-bold mr-3">
                        {member.firstName.charAt(0)}{member.lastName.charAt(0)}
                      </div>
                      <div>
                        <div className="font-medium text-slate-800">{member.firstName} {member.lastName}</div>
                        <div className="text-xs text-slate-500">{member.email}</div>
                      </div>
                    </div>
                    <button 
                      onClick={(e) => { e.stopPropagation(); handleRemoveMember(member.id); }}
                      className="text-slate-400 hover:text-red-500 p-2 opacity-0 group-hover:opacity-100 transition-opacity"
                      title="Remove member"
                    >
                      <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" /></svg>
                    </button>
                  </div>
                ))}
                {(!selectedTeam.members || selectedTeam.members.length === 0) && (
                  <div className="col-span-2 text-center py-8 text-slate-400 italic">
                    No members in this team.
                  </div>
                )}
              </div>
            </div>
          ) : (
            <div className="h-full flex flex-col items-center justify-center text-slate-400 bg-slate-50 rounded-xl border border-dashed border-slate-300 p-12">
              <svg className="w-16 h-16 mb-4 text-slate-300" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z" /></svg>
              <p>Select a team from the list to view details and members.</p>
            </div>
          )}
        </div>
      </div>

      {/* Modals */}
      {showKPIs && selectedTeam && (
        <TeamKPIStats 
          teamId={selectedTeam.id}
          teamName={selectedTeam.name}
          onClose={() => setShowKPIs(false)}
        />
      )}

      {showAddMember && (
        <UserSelector 
          title="Add Team Members"
          multiple={true}
          initialSelected={selectedTeam?.members ? selectedTeam.members.map((m: any) => m.id) : []}
          onCancel={() => setShowAddMember(false)}
          onSelect={(users: any) => handleAddMember(users)}
        />
      )}
    </div>
  );
};

export default ManagerDashboard;

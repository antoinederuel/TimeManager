import React, { useState, useEffect, useContext } from 'react';
import { AuthContext } from '../../context/AuthContext';
import clockService from '../../services/clock.service';
import teamService from '../../services/team.service';
import kpiService from '../../services/kpi.service';

interface Clock {
  id: string;
  clockIn: string;
  clockOut: string | null;
  status: string;
  justification?: string;
}

interface Team {
  id: string;
  name: string;
  description: string;
}

const EmployeeDashboard: React.FC = () => {
  const { currentUser } = useContext(AuthContext);
  const [clocks, setClocks] = useState<Clock[]>([]);
  const [teams, setTeams] = useState<Team[]>([]);
  const [loading, setLoading] = useState(true);
  const [message, setMessage] = useState<{ type: 'success' | 'error'; text: string } | null>(null);
  
  // KPI State
  const [totalHours, setTotalHours] = useState<number>(0);
  const [daysPresent, setDaysPresent] = useState<number>(0);

  // Manual Entry State
  const [showManualEntry, setShowManualEntry] = useState(false);
  const [manualEntry, setManualEntry] = useState({
    clockIn: '',
    clockOut: '',
    justification: ''
  });

  useEffect(() => {
    if (currentUser) {
      fetchData();
    }
  }, [currentUser]);

  const fetchData = async () => {
    setLoading(true);
    try {
      if (!currentUser) return;

      // 1. Fetch Clocks
      const clocksRes = await clockService.getClocksForUser(currentUser.id);
      setClocks(clocksRes.data);

      // 2. Fetch Teams
      const teamsRes = await teamService.getTeamsByMember(currentUser.id);
      setTeams(teamsRes.data);

      // 3. Fetch KPIs (if user has a team)
      if (teamsRes.data.length > 0) {
        const teamId = teamsRes.data[0].id; // Use first team for now
        const now = new Date();
        const startOfWeek = new Date(now.setDate(now.getDate() - now.getDay() + 1)); // Monday
        startOfWeek.setHours(0, 0, 0, 0);
        const endOfWeek = new Date(now.setDate(now.getDate() - now.getDay() + 7)); // Sunday
        endOfWeek.setHours(23, 59, 59, 999);

        const kpiPayload = {
          startDate: startOfWeek.toISOString(),
          endDate: endOfWeek.toISOString(),
          teamId: teamId
        };

        const hoursRes = await kpiService.getTotalHoursPerUser(kpiPayload);
        const presentRes = await kpiService.getDaysPresentPerUser(kpiPayload);

        // Match by LastName (as per backend logic)
        const myHours = hoursRes.data[currentUser.lastName] || 0;
        const myDays = presentRes.data[currentUser.lastName] || 0;

        setTotalHours(myHours);
        setDaysPresent(myDays);
      }

    } catch (error) {
      console.error("Error fetching dashboard data", error);
    } finally {
      setLoading(false);
    }
  };

  const handleClockIn = async () => {
    try {
      await clockService.clockIn();
      setMessage({ type: 'success', text: 'Clocked In successfully!' });
      fetchData(); // Refresh data
    } catch (error: any) {
      const errorMsg = error.response?.data?.error || 'Error clocking in.';
      setMessage({ type: 'error', text: errorMsg });
    }
  };

  const handleClockOut = async () => {
    try {
      await clockService.clockOut();
      setMessage({ type: 'success', text: 'Clocked Out successfully!' });
      fetchData(); // Refresh data
    } catch (error: any) {
      const errorMsg = error.response?.data?.error || 'Error clocking out.';
      setMessage({ type: 'error', text: errorMsg });
    }
  };

  const handleManualSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await clockService.submitManualClock({
        clockIn: new Date(manualEntry.clockIn).toISOString(),
        clockOut: new Date(manualEntry.clockOut).toISOString(),
        justification: manualEntry.justification
      });
      setMessage({ type: 'success', text: 'Manual entry submitted for approval.' });
      setShowManualEntry(false);
      setManualEntry({ clockIn: '', clockOut: '', justification: '' });
      fetchData();
    } catch (error) {
      setMessage({ type: 'error', text: 'Failed to submit manual entry.' });
    }
  };

  const getLastClockStatus = () => {
    if (clocks.length === 0) return 'Unknown';
    const lastClock = clocks[clocks.length - 1];
    return lastClock.clockOut ? 'Clocked Out' : 'Clocked In';
  };

  if (loading) return <div className="p-8 text-center">Loading dashboard...</div>;

  return (
    <div className="space-y-8">
      {/* Header */}
      <div className="flex justify-between items-center">
        <div>
          <h1 className="text-3xl font-bold text-slate-800">Welcome, {currentUser?.firstName}</h1>
          <p className="text-slate-500">Here is your activity overview for this week.</p>
        </div>
        <div className="text-right">
          <span className={`inline-block px-4 py-2 rounded-full text-sm font-semibold ${getLastClockStatus() === 'Clocked In' ? 'bg-green-100 text-green-800' : 'bg-slate-100 text-slate-800'}`}>
            Status: {getLastClockStatus()}
          </span>
        </div>
      </div>

      {/* Message Alert */}
      {message && (
        <div className={`p-4 rounded-lg ${message.type === 'success' ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'}`}>
          {message.text}
          <button onClick={() => setMessage(null)} className="float-right font-bold">&times;</button>
        </div>
      )}

      {/* Main Actions & Stats Grid */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        
        {/* Clock Action Card */}
        <div className="bg-white p-6 rounded-xl shadow-sm border border-slate-200 md:col-span-1">
          <h2 className="text-xl font-semibold mb-4 text-slate-700">Quick Actions</h2>
          <div className="flex flex-col gap-3">
            <button 
              onClick={handleClockIn}
              disabled={getLastClockStatus() === 'Clocked In'}
              className={`w-full py-3 rounded-lg font-bold transition-colors ${getLastClockStatus() === 'Clocked In' ? 'bg-slate-200 text-slate-400 cursor-not-allowed' : 'bg-green-600 text-white hover:bg-green-700'}`}
            >
              Clock In
            </button>
            <button 
              onClick={handleClockOut}
              disabled={getLastClockStatus() !== 'Clocked In'}
              className={`w-full py-3 rounded-lg font-bold transition-colors ${getLastClockStatus() !== 'Clocked In' ? 'bg-slate-200 text-slate-400 cursor-not-allowed' : 'bg-red-600 text-white hover:bg-red-700'}`}
            >
              Clock Out
            </button>
            <button 
              onClick={() => setShowManualEntry(!showManualEntry)}
              className="w-full py-2 mt-2 text-blue-600 hover:bg-blue-50 rounded-lg transition-colors text-sm font-medium"
            >
              {showManualEntry ? 'Cancel Manual Entry' : 'Forgot to clock?'}
            </button>
          </div>
        </div>

        {/* Stats Cards */}
        <div className="md:col-span-2 grid grid-cols-1 sm:grid-cols-2 gap-6">
          <div className="bg-white p-6 rounded-xl shadow-sm border border-slate-200">
            <h3 className="text-slate-500 text-sm font-medium uppercase tracking-wider">Hours This Week</h3>
            <p className="text-4xl font-bold text-slate-800 mt-2">{totalHours.toFixed(1)}h</p>
            <p className="text-xs text-slate-400 mt-1">Based on approved clocks</p>
          </div>
          <div className="bg-white p-6 rounded-xl shadow-sm border border-slate-200">
            <h3 className="text-slate-500 text-sm font-medium uppercase tracking-wider">Days Present</h3>
            <p className="text-4xl font-bold text-slate-800 mt-2">{daysPresent} days</p>
            <p className="text-xs text-slate-400 mt-1">This week</p>
          </div>
        </div>
      </div>

      {/* Manual Entry Form */}
      {showManualEntry && (
        <div className="bg-white p-6 rounded-xl shadow-sm border border-blue-200 bg-blue-50">
          <h3 className="text-lg font-semibold mb-4 text-slate-800">Submit Manual Entry</h3>
          <form onSubmit={handleManualSubmit} className="grid grid-cols-1 md:grid-cols-3 gap-4">
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">Clock In Time</label>
              <input 
                type="datetime-local" 
                required
                className="w-full p-2 border rounded-md"
                value={manualEntry.clockIn}
                onChange={e => setManualEntry({...manualEntry, clockIn: e.target.value})}
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">Clock Out Time</label>
              <input 
                type="datetime-local" 
                required
                className="w-full p-2 border rounded-md"
                value={manualEntry.clockOut}
                onChange={e => setManualEntry({...manualEntry, clockOut: e.target.value})}
              />
            </div>
            <div className="md:col-span-3">
              <label className="block text-sm font-medium text-slate-700 mb-1">Justification</label>
              <textarea 
                required
                className="w-full p-2 border rounded-md"
                placeholder="Reason for manual entry..."
                value={manualEntry.justification}
                onChange={e => setManualEntry({...manualEntry, justification: e.target.value})}
              />
            </div>
            <div className="md:col-span-3 text-right">
              <button type="submit" className="px-6 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700">
                Submit Request
              </button>
            </div>
          </form>
        </div>
      )}

      {/* Recent Activity Table */}
      <div className="bg-white rounded-xl shadow-sm border border-slate-200 overflow-hidden">
        <div className="px-6 py-4 border-b border-slate-100">
          <h2 className="text-lg font-semibold text-slate-800">Recent Activity</h2>
        </div>
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="bg-slate-50 text-slate-600">
              <tr>
                <th className="px-6 py-3 font-medium">Date</th>
                <th className="px-6 py-3 font-medium">Clock In</th>
                <th className="px-6 py-3 font-medium">Clock Out</th>
                <th className="px-6 py-3 font-medium">Status</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {clocks.slice().reverse().slice(0, 5).map((clock) => (
                <tr key={clock.id} className="hover:bg-slate-50">
                  <td className="px-6 py-3 text-slate-800">
                    {new Date(clock.clockIn).toLocaleDateString()}
                  </td>
                  <td className="px-6 py-3 text-slate-600">
                    {new Date(clock.clockIn).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                  </td>
                  <td className="px-6 py-3 text-slate-600">
                    {clock.clockOut 
                      ? new Date(clock.clockOut).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }) 
                      : '-'}
                  </td>
                  <td className="px-6 py-3">
                    <span className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium
                      ${clock.status === 'VALIDATED' ? 'bg-green-100 text-green-800' : 
                        clock.status === 'WAITING' ? 'bg-yellow-100 text-yellow-800' : 
                        'bg-slate-100 text-slate-800'}`}>
                      {clock.status}
                    </span>
                  </td>
                </tr>
              ))}
              {clocks.length === 0 && (
                <tr>
                  <td colSpan={4} className="px-6 py-8 text-center text-slate-400">
                    No recent activity found.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>

      {/* My Teams Section */}
      <div className="bg-white rounded-xl shadow-sm border border-slate-200 p-6">
        <h2 className="text-lg font-semibold text-slate-800 mb-4">My Teams</h2>
        <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-4">
          {teams.map(team => (
            <div key={team.id} className="p-4 border border-slate-200 rounded-lg hover:border-blue-300 transition-colors">
              <h3 className="font-bold text-slate-700">{team.name}</h3>
              <p className="text-sm text-slate-500 mt-1">{team.description}</p>
            </div>
          ))}
          {teams.length === 0 && (
            <p className="text-slate-400 text-sm">You are not a member of any team yet.</p>
          )}
        </div>
      </div>
    </div>
  );
};

export default EmployeeDashboard;

import React, { useState, useEffect } from 'react';
import kpiService from '../services/kpi.service';

interface TeamKPIStatsProps {
  teamId: string;
  teamName: string;
  onClose: () => void;
}

const TeamKPIStats: React.FC<TeamKPIStatsProps> = ({ teamId, teamName, onClose }) => {
  const [loading, setLoading] = useState(false);
  const [stats, setStats] = useState<any>(null);
  const [startDate, setStartDate] = useState(new Date(new Date().getFullYear(), new Date().getMonth(), 1).toISOString().split('T')[0]);
  const [endDate, setEndDate] = useState(new Date().toISOString().split('T')[0]);

  useEffect(() => {
    fetchKPIs();
  }, [teamId, startDate, endDate]);

  const fetchKPIs = async () => {
    setLoading(true);
    try {
      const period = {
        startDate: new Date(startDate).toISOString(),
        endDate: new Date(endDate).toISOString(),
        teamId: teamId
      };

      // Fetch multiple KPIs in parallel
      const [totalHours, avgHours, presenceRate, daysLate] = await Promise.all([
        kpiService.getTotalHoursPerUser(period),
        kpiService.getAvgHoursPerDayPerUser(period),
        kpiService.getPresenceRatePerUser(period),
        kpiService.getDaysLatePerUser(period)
      ]);

      setStats({
        totalHours: totalHours.data,
        avgHours: avgHours.data,
        presenceRate: presenceRate.data,
        daysLate: daysLate.data
      });
    } catch (error) {
      console.error("Error fetching KPIs", error);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50 backdrop-blur-sm p-4">
      <div className="bg-white rounded-xl shadow-2xl w-full max-w-4xl overflow-hidden flex flex-col max-h-[90vh]">
        
        {/* Header */}
        <div className="p-6 border-b border-slate-100 flex justify-between items-center bg-slate-50">
          <div>
            <h3 className="text-xl font-bold text-slate-800">Team KPIs: {teamName}</h3>
            <p className="text-sm text-slate-500">Performance metrics for the selected period</p>
          </div>
          <button onClick={onClose} className="text-slate-400 hover:text-slate-600">
            <svg xmlns="http://www.w3.org/2000/svg" className="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
            </svg>
          </button>
        </div>

        {/* Controls */}
        <div className="p-4 border-b border-slate-100 flex gap-4 bg-white">
          <div>
            <label className="block text-xs font-medium text-slate-500 mb-1">Start Date</label>
            <input 
              type="date" 
              className="border rounded p-2 text-sm" 
              value={startDate} 
              onChange={e => setStartDate(e.target.value)} 
            />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-500 mb-1">End Date</label>
            <input 
              type="date" 
              className="border rounded p-2 text-sm" 
              value={endDate} 
              onChange={e => setEndDate(e.target.value)} 
            />
          </div>
          <div className="flex items-end">
            <button onClick={fetchKPIs} className="bg-indigo-600 text-white px-4 py-2 rounded text-sm hover:bg-indigo-700">
              Refresh
            </button>
          </div>
        </div>

        {/* Content */}
        <div className="flex-1 overflow-y-auto p-6 bg-slate-50">
          {loading ? (
            <div className="flex justify-center p-12">
              <div className="animate-spin rounded-full h-10 w-10 border-b-2 border-indigo-600"></div>
            </div>
          ) : !stats ? (
            <div className="text-center p-12 text-slate-500">No data available.</div>
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              
              {/* Total Hours Card */}
              <div className="bg-white p-4 rounded-xl shadow-sm border border-slate-100">
                <h4 className="font-bold text-slate-700 mb-4 flex items-center gap-2">
                  <svg className="w-5 h-5 text-blue-500" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" /></svg>
                  Total Hours Worked
                </h4>
                <div className="space-y-3">
                  {Object.entries(stats.totalHours || {}).map(([userId, hours]: [string, any]) => (
                    <div key={userId} className="flex justify-between items-center">
                      <span className="text-sm text-slate-600 truncate w-1/2" title={userId}>User ID: {userId.substring(0, 8)}...</span>
                      <span className="font-mono font-bold text-slate-800">{Number(hours).toFixed(1)} h</span>
                    </div>
                  ))}
                  {Object.keys(stats.totalHours || {}).length === 0 && <p className="text-sm text-slate-400 italic">No data</p>}
                </div>
              </div>

              {/* Presence Rate Card */}
              <div className="bg-white p-4 rounded-xl shadow-sm border border-slate-100">
                <h4 className="font-bold text-slate-700 mb-4 flex items-center gap-2">
                  <svg className="w-5 h-5 text-green-500" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" /></svg>
                  Presence Rate
                </h4>
                <div className="space-y-3">
                  {Object.entries(stats.presenceRate || {}).map(([userId, rate]: [string, any]) => (
                    <div key={userId} className="flex justify-between items-center">
                      <span className="text-sm text-slate-600 truncate w-1/2">User ID: {userId.substring(0, 8)}...</span>
                      <div className="flex items-center gap-2">
                        <div className="w-24 h-2 bg-slate-100 rounded-full overflow-hidden">
                          <div className="h-full bg-green-500" style={{ width: `${rate}%` }}></div>
                        </div>
                        <span className="font-mono font-bold text-slate-800 text-xs">{Number(rate).toFixed(0)}%</span>
                      </div>
                    </div>
                  ))}
                  {Object.keys(stats.presenceRate || {}).length === 0 && <p className="text-sm text-slate-400 italic">No data</p>}
                </div>
              </div>

              {/* Days Late Card */}
              <div className="bg-white p-4 rounded-xl shadow-sm border border-slate-100">
                <h4 className="font-bold text-slate-700 mb-4 flex items-center gap-2">
                  <svg className="w-5 h-5 text-orange-500" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" /></svg>
                  Days Late
                </h4>
                <div className="space-y-3">
                  {Object.entries(stats.daysLate || {}).map(([userId, days]: [string, any]) => (
                    <div key={userId} className="flex justify-between items-center">
                      <span className="text-sm text-slate-600 truncate w-1/2">User ID: {userId.substring(0, 8)}...</span>
                      <span className={`font-mono font-bold ${Number(days) > 0 ? 'text-orange-600' : 'text-slate-400'}`}>
                        {days} days
                      </span>
                    </div>
                  ))}
                  {Object.keys(stats.daysLate || {}).length === 0 && <p className="text-sm text-slate-400 italic">No data</p>}
                </div>
              </div>

              {/* Avg Hours Card */}
              <div className="bg-white p-4 rounded-xl shadow-sm border border-slate-100">
                <h4 className="font-bold text-slate-700 mb-4 flex items-center gap-2">
                  <svg className="w-5 h-5 text-purple-500" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M13 10V3L4 14h7v7l9-11h-7z" /></svg>
                  Avg Hours / Day
                </h4>
                <div className="space-y-3">
                  {Object.entries(stats.avgHours || {}).map(([userId, hours]: [string, any]) => (
                    <div key={userId} className="flex justify-between items-center">
                      <span className="text-sm text-slate-600 truncate w-1/2">User ID: {userId.substring(0, 8)}...</span>
                      <span className="font-mono font-bold text-slate-800">{Number(hours).toFixed(1)} h</span>
                    </div>
                  ))}
                  {Object.keys(stats.avgHours || {}).length === 0 && <p className="text-sm text-slate-400 italic">No data</p>}
                </div>
              </div>

            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default TeamKPIStats;

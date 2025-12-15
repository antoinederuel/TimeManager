import React, { useState, useEffect } from 'react';
import teamService from '../services/team.service';

const TeamList = () => {
  const [teams, setTeams] = useState([]);

  useEffect(() => {
    loadTeams();
  }, []);

  const loadTeams = async () => {
    try {
      const response = await teamService.getAllTeams();
      setTeams(response.data.content);
    } catch (error) {
      console.error('Error loading teams', error);
    }
  };

  return (
    <div className="card">
      <h2 className="mb-4">Teams</h2>
      <div className="table-container">
        <table className="table">
          <thead>
            <tr>
              <th>Name</th>
              <th>Description</th>
            </tr>
          </thead>
          <tbody>
            {teams.map(team => (
              <tr key={team.id}>
                <td>{team.name}</td>
                <td>{team.description || '-'}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
};

export default TeamList;

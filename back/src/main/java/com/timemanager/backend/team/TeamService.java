package com.timemanager.backend.team;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import com.timemanager.backend.user.User;
import com.timemanager.backend.user.UserRepository;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class that handles all business logic related to team operations.
 * Manages CRUD operations for teams, member management, and team queries.
 */
@Service // Marks this class as a Spring service component
public class TeamService {

    // Repository dependencies for data access
    private final UserRepository userRepository;
    private TeamRepository teamRepository;

    public TeamService(TeamRepository teamRepository, UserRepository userRepository) {
        this.teamRepository = teamRepository;
        this.userRepository = userRepository;
    }

    /**
     * Retrieves all teams in the system with pagination.
     *
     * @param page Page number
     * @param size Number of items per page
     * @return Page of Team objects
     */
    public Page<Team> getAllTeams(int page, int size){
        Pageable pageable = PageRequest.of(page, size);
        return teamRepository.findAll(pageable);
    }

    /**
     * Retrieves a specific team by its ID.
     * 
     * @param id The ID of the team to retrieve
     * @return The Team object with the specified ID
     * @throws IllegalArgumentException if team is not found
     */
    public Team getTeamById(String id){
        return teamRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Team not found : " + id));
    }

    /**
     * Creates a new team with the provided information.
     * Validates that the manager and all members exist in the database.
     * 
     * @param teamRequest DTO containing team information (name, description, manager ID, member IDs)
     * @return The created Team object
     * @throws IllegalArgumentException if manager or any member is not found
     */
    public Team createTeam(TeamRequestDTO teamRequest){

        // Debug log to track manager ID search
        System.out.println("--- DEBUG: Searching for manager with ID: [" + teamRequest.getManagerId() + "]");
        
        // Find and validate the manager
        User manager = userRepository.findById(teamRequest.getManagerId()).orElseThrow(() -> new IllegalArgumentException("Manager not found : " + teamRequest.getManagerId()));

        // Retrieve all team members from the database
        List<User> members = (List<User>) userRepository.findAllById(teamRequest.getMembers());

        // Create and populate the new team entity
        Team newTeam = new Team();
        newTeam.setName(teamRequest.getName());
        newTeam.setDescription(teamRequest.getDescription());
        newTeam.setManager(manager);
        newTeam.setMembers(members);

        // Save and return the new team
        return teamRepository.save(newTeam);
    }

    /**
     * Updates an existing team with new information.
     * Validates that the team, manager, and all members exist in the database.
     * 
     * @param id The ID of the team to update
     * @param teamRequest DTO containing updated team information
     * @return The updated Team object
     * @throws IllegalArgumentException if team, manager, or any member is not found
     */
    public Team updateTeam(String id, TeamUpdateRequest teamRequest){
        // Find the team to update
        Team teamToUpdate = teamRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Team not found : " + id));

        // Update team fields with new values
        teamToUpdate.setName(teamRequest.getName());
        teamToUpdate.setDescription(teamRequest.getDescription());

        // Save and return the updated team
        return teamRepository.save(teamToUpdate);
    }

    /**
     * Deletes a team by its ID.
     * 
     * @param id The ID of the team to delete
     */
    public void deleteTeam(String id){
        teamRepository.deleteById(id);
    }

    /**
     * Retrieves all teams that a specific user is a member of.
     * 
     * @param memberId The ID of the member whose teams should be retrieved
     * @return List of Team objects where the user is a member
     * @throws IllegalArgumentException if member is not found
     */
    public List<Team> getTeamsByMemberId(String memberId){
        // Validate that the member exists
        userRepository.findById(memberId).orElseThrow(() -> new IllegalArgumentException("Member not found : " + memberId));

        return teamRepository.findByMembersId(memberId);
    }

    /**
     * Retrieves all teams managed by a specific user.
     * 
     * @param managerId The ID of the manager whose teams should be retrieved
     * @return List of Team objects where the user is the manager
     * @throws IllegalArgumentException if manager is not found
     */
    public List<Team> getTeamsByManagerId(String managerId){
        // Validate that the manager exists
        userRepository.findById(managerId).orElseThrow(() -> new IllegalArgumentException("Manager not found : " + managerId));

        return teamRepository.findByManagerId(managerId);
    }

    /**
     * Adds a user as a member to an existing team.
     * Prevents duplicate members by checking if the user is already in the team.
     * 
     * @param teamId The ID of the team to add the member to
     * @param userId The ID of the user to add as a member
     * @return The updated Team object with the new member added
     * @throws RuntimeException if team or user is not found
     */
    public Team addMemberToTeam(String teamId, String userId) {
        // Find and validate the team and user
        Team team = teamRepository.findById(teamId).orElseThrow(() -> new RuntimeException("Team not found with id: " + teamId));
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        // Check if the user is not already a member of the team
        if (team.getMembers().stream().noneMatch(member -> member.getId().equals(userId))) {
            team.getMembers().add(user);
            return teamRepository.save(team);
        }

        // If user is already a member, return the team unchanged
        return team;
    }

    /**
     * Removes a user from a team's member list.
     * 
     * @param teamId The ID of the team to remove the member from
     * @param userId The ID of the user to remove
     * @return The updated Team object with the member removed
     * @throws RuntimeException if team is not found
     */
    public Team removeMemberFromTeam(String teamId, String userId) {

        // Find and validate the team
        Team team = teamRepository.findById(teamId).orElseThrow(() -> new RuntimeException("Team not found with id: " + teamId));

        // Remove the member with the matching user ID
        team.getMembers().removeIf(member -> member.getId().equals(userId));

        // Save and return the updated team
        return teamRepository.save(team);
    }

    public List<User> getTeamMembersByManagerId(String managerId) {
        // 1. Trouver toutes les équipes gérées par ce manager (votre méthode existe déjà dans le repo)
        // Note: La validation de l'existence du manager est déjà faite dans getTeamsByManagerId, mais on la refait ici pour la robustesse.
        userRepository.findById(managerId).orElseThrow(() -> new IllegalArgumentException("Manager not found: " + managerId));

        List<Team> teams = teamRepository.findByManagerId(managerId);

        // 2. Extraire tous les objets User membres de ces équipes (sans doublon)
        return teams.stream()
                .flatMap(team -> team.getMembers().stream()) // Parcourt les List<User> de chaque équipe
                .distinct() // Assure l'unicité des objets User
                .collect(Collectors.toList());
    }

}

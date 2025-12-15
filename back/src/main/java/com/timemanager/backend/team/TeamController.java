package com.timemanager.backend.team;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/**
 * REST Controller responsible for handling team-related HTTP requests.
 * Manages CRUD operations for teams, member management, and team queries.
 */
@RestController
@RequestMapping("/api/teams")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class TeamController {

    private final TeamService teamService;

    /**
     * Retrieves all teams in the system with pagination.
     *
     * @param page Page number (default: 0)
     * @param size Number of items per page (default: 10)
     * @return Page of Team objects
     */
    @GetMapping
    public ResponseEntity<Page<Team>> getAllTeams(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(teamService.getAllTeams(page, size));
    }
    /**
     * Retrieves a specific team by its ID.
     *
     * @param id The ID of the team to retrieve
     * @return The Team object with the specified ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Team> getTeamById(@PathVariable String id) {
        return ResponseEntity.ok(teamService.getTeamById(id));
    }

    /**
     * Creates a new team.
     *
     * @param teamRequest DTO containing team information (name, description, manager, members)
     * @return The created Team object
     */
    @PostMapping
    public ResponseEntity<Team> createTeam(@Valid @RequestBody TeamRequestDTO teamRequest) {
        return ResponseEntity.ok(teamService.createTeam(teamRequest));
    }

    /**
     * Updates an existing team's information.
     *
     * @param id The ID of the team to update
     * @param teamRequest DTO containing updated team information
     * @return The updated Team object
     */
    @PutMapping("/{id}")
    public ResponseEntity<Team> updateTeam(
            @PathVariable String id,
            @Valid @RequestBody TeamUpdateRequest teamRequest
    ) {
        return ResponseEntity.ok(teamService.updateTeam(id, teamRequest));
    }

    /**
     * Deletes a team by its ID.
     *
     * @param id The ID of the team to delete
     * @return Success message
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteTeam(@PathVariable String id) {
        teamService.deleteTeam(id);
        return ResponseEntity.ok(Map.of("message", "Team deleted successfully"));
    }

    /**
     * Retrieves all teams that a specific user is a member of.
     *
     * @param memberId The ID of the user whose teams should be retrieved
     * @return List of Team objects where the user is a member
     */
    @GetMapping("/user/{memberId}")
    public ResponseEntity<List<Team>> getTeamsByMember(@PathVariable String memberId) {
        return ResponseEntity.ok(teamService.getTeamsByMemberId(memberId));
    }

    /**
     * Retrieves all teams managed by a specific user.
     *
     * @param managerId The ID of the manager whose teams should be retrieved
     * @return List of Team objects where the user is the manager
     */
    @GetMapping("/manager/{managerId}")
    public ResponseEntity<List<Team>> getTeamsByManager(@PathVariable String managerId) {
        return ResponseEntity.ok(teamService.getTeamsByManagerId(managerId));
    }

    /**
     * Adds a user as a member to an existing team.
     *
     * @param teamId The ID of the team to add the member to
     * @param userId The ID of the user to add as a member
     * @return The updated Team object with the new member added
     */
    @PostMapping("/{teamId}/users/{userId}")
    public ResponseEntity<Team> addMemberToTeam(
            @PathVariable String teamId,
            @PathVariable String userId
    ) {
        return ResponseEntity.ok(teamService.addMemberToTeam(teamId, userId));
    }

    /**
     * Removes a user from a team's member list.
     *
     * @param teamId The ID of the team to remove the member from
     * @param userId The ID of the user to remove
     * @return The updated Team object with the member removed
     */
    @DeleteMapping("/{teamId}/users/{userId}")
    public ResponseEntity<Team> removeMemberFromTeam(
            @PathVariable String teamId,
            @PathVariable String userId
    ) {
        return ResponseEntity.ok(teamService.removeMemberFromTeam(teamId, userId));
    }
}
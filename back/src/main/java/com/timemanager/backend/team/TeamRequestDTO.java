package com.timemanager.backend.team;

import jakarta.validation.constraints.*;
import java.util.List;
import lombok.*;

/**
 * Data Transfer Object (DTO) for team-related requests.
 * This class is used to receive team data from the client for creating or updating teams.
 * It contains all the necessary information to define a team's structure and membership.
 */
@Data // Lombok annotation that generates getters, setters, toString, equals, and hashCode methods
public class TeamRequestDTO {

    // Name of the team
    @NotBlank(message = "Team name is required")
    @Size(max = 100, message = "Team name must not exceed 100 characters")
    private String name;
    
    // Description providing additional information about the team's purpose or function
    @Size(max = 500, message = "Team description must not exceed 500 characters")
    private String description;
    
    // ID of the user who will be the manager of the team
    @NotBlank(message = "Manager ID is required")
    private String managerId;
    
    // List of user IDs who will be members of the team
    private List<String> members;
}

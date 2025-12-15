package com.timemanager.backend.team;

import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

/**
 * Repository interface for Team entity data access operations.
 * Extends MongoRepository to provide CRUD operations and custom query methods
 * for interacting with the Team collection in MongoDB.
 */
public interface TeamRepository extends MongoRepository<Team,String> {

    /**
     * Finds all teams where a specific user is a member.
     * This m
     * ethod queries the members list to find teams containing the specified user ID.
     * 
     * @param UserId The ID of the user to search for in team members
     * @return List of Team objects where the user is a member
     */
    List<Team> findByMembersId(String UserId);

    /**
     * Finds all teams managed by a specific user.
     * This method queries teams based on the manager's ID.
     * 
     * @param ManagerId The ID of the manager whose teams should be retrieved
     * @return List of Team objects where the specified user is the manager
     */
    List<Team> findByManagerId(String ManagerId);

}

package com.timemanager.backend.clock;

import com.timemanager.backend.status.Status;
import com.timemanager.backend.status.StatusRepository;
import com.timemanager.backend.team.TeamService;
import com.timemanager.backend.user.User;
import com.timemanager.backend.user.UserRepository;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Service class that handles all business logic related to clock operations.
 * Manages clock-in, clock-out, manual entries, and validation workflows.
 */
@Service // Marks this class as a Spring service component
public class ClockService {

    // Repository dependencies for data access
    private final ClockRepository clockRepository;
    private final UserRepository userRepository;
    private final StatusRepository statusRepository;
    private final TeamService teamService;
    private final MongoTemplate mongoTemplate;

    /**
     * Constructor-based dependency injection for repositories.
     * 
     * @param clockRepository Repository for clock data operations
     * @param userRepository Repository for user data operations
     * @param statusRepository Repository for status data operations
     */
    public ClockService(ClockRepository clockRepository, UserRepository userRepository, StatusRepository statusRepository, TeamService teamService, MongoTemplate mongoTemplate) {
        this.clockRepository = clockRepository;
        this.userRepository = userRepository;
        this.statusRepository = statusRepository;
        this.teamService = teamService;
        this.mongoTemplate = mongoTemplate;
    }

    /**
     * Finds a user by their ID.
     * 
     * @param userId The ID of the user to find
     * @return The User object
     * @throws RuntimeException if the user is not found
     */
    public User findUser(String userId) {
        return userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found! " +  userId));
    }

    /**
     * Finds a status by its name.
     * 
     * @param status The name of the status to find
     * @return The Status object
     * @throws RuntimeException if the status is not found
     */
    public Status findStatusByName(String status) {
        return statusRepository.findByName(status).orElseThrow(() -> new RuntimeException("Status not found! " +  status));
    }

    /**
     * Handles automatic clock toggle operation (smart clock-in/clock-out).
     * If an open clock entry exists, it closes it (clock-out).
     * If no open clock entry exists, it creates a new one (clock-in).
     * Prevents multiple clock entries for the same day.
     * 
     * @param userId The ID of the user performing the clock operation
     * @return The created or updated Clock entry
     * @throws RuntimeException if user is not found
     * @throws IllegalStateException if a clock entry already exists for today
     */
    public Clock handleClock(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        // Check if there's an open clock entry (user is currently clocked in)
        Optional<Clock> openClockOpt = clockRepository.findByUserAndClockOutIsNull(user);

        if (openClockOpt.isPresent()) {
            // An open clock entry exists, close it (Clock Out)
            Clock openClock = openClockOpt.get();
            openClock.setClockOut(LocalDateTime.now());
            return clockRepository.save(openClock);
        } else {
            // --- ADDED LOGIC ---
            // Rule #1: Check if a clock entry (open or closed) already exists for today
            String today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
            if (clockRepository.existsByUserAndClockDate(user, today)) {
                throw new IllegalStateException("Un pointage a déjà été effectué pour cette journée.");
            }
            // --- END OF ADDED LOGIC ---

            // No open clock entry and no clock entry for today -> Create a new one (Clock In)
            Clock newClock = new Clock();
            newClock.setUser(user);
            newClock.setClockDate(today);
            newClock.setClockIn(LocalDateTime.now());
            return clockRepository.save(newClock);
        }
    }

    /**
     * Handles clock-in operation (user starts work).
     * Creates a new clock entry with the current timestamp.
     * Validates that no open clock entry exists and no entry exists for today.
     * 
     * @param userId The ID of the user clocking in
     * @return The created Clock entry
     * @throws RuntimeException if user is not found
     * @throws IllegalStateException if an open clock entry exists or if a clock entry already exists for today
     */
    public Clock clockIn(String userId){
        User user = findUser(userId);
        String date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);

        // Check if there's already an open clock entry
        Optional<Clock> openClockOpt = clockRepository.findByUserAndClockOutIsNull(user);

        if (openClockOpt.isPresent()) {
            throw new IllegalStateException("Un pointage est déja ouvert manque un Clock Out");
        }

        // Check if a clock entry already exists for today
        if (clockRepository.existsByUserAndClockDate(user,date)){
            throw new IllegalStateException("Pointage déja effectué pour cette journée");
        }

        // Create new clock entry
        Clock newClock = new Clock();
        newClock.setUser(user);
        newClock.setClockDate(date);
        newClock.setClockIn(LocalDateTime.now());
        return clockRepository.save(newClock);
    }

    /**
     * Handles clock-out operation (user finishes work).
     * Updates the existing open clock entry with the current timestamp.
     * Validates that an open clock entry exists and that it's not a manual entry.
     * 
     * @param userId The ID of the user clocking out
     * @return The updated Clock entry with clock-out timestamp
     * @throws RuntimeException if user is not found
     * @throws IllegalStateException if no open clock entry exists or if trying to close a manual entry
     */
    public Clock clockOut(String userId){
        User user = findUser(userId);
        String date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);

        // Find the open clock entry for this user
        Optional<Clock> openClockOpt = clockRepository.findByUserAndClockOutIsNull(user);

        if (openClockOpt.isEmpty()) {
            throw new IllegalStateException("Aucun pointage d'arrivée");
        }

        Clock openClock = openClockOpt.get();

        // Prevent closing manual entries via automatic clock-out
        if (openClock.getStatus() != null) {
            throw new IllegalStateException("Impossible de fermer un pointage manuel via le bouton automatique.");
        }

        // Set clock-out time
        openClock.setClockOut(LocalDateTime.now());

        return clockRepository.save(openClock);
    }

    /**
     * Retrieves all clock entries for a specific user.
     * 
     * @param userId The ID of the user whose clock entries should be retrieved
     * @return List of all Clock entries for the user
     * @throws RuntimeException if user is not found
     */
    public List<Clock> getClocksForUser(String userId) {
        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found: " + userId);
        }
        return clockRepository.findByUserId(userId);
    }

    /**
     * Handles manual clock entry submission.
     * Allows users to submit clock entries with custom timestamps and justification.
     * The entry is automatically set to "Waiting" status for manager validation.
     * 
     * @param userId The ID of the user submitting the manual entry
     * @param clockIn The clock-in timestamp
     * @param clockOut The clock-out timestamp
     * @param justification The justification or reason for the manual entry
     * @return The created Clock entry with "Waiting" status
     * @throws RuntimeException if user is not found
     * @throws IllegalStateException if a clock entry already exists for that date, if timestamps are null, or if clockIn is after clockOut
     */
    public Clock submitManualClock(String userId, LocalDateTime clockIn, LocalDateTime clockOut,  String justification) {
        // Find the user
        User user = findUser(userId);

        // Validate that both timestamps are provided (do this before using clockIn)
        if (clockIn == null || clockOut == null){
            throw new IllegalStateException("ClockIn ou ClockOut not found");
        }

        // Define the date from the clock-in timestamp
        String clockDate = clockIn.toLocalDate().format(DateTimeFormatter.ISO_LOCAL_DATE);

        // Check if a clock entry already exists for this date
        boolean openClockOpt = clockRepository.existsByUserAndClockDate(user,clockDate);
        if (openClockOpt) {
            throw new IllegalStateException("Un pointage existe déja à cette date");
        }

        // Validate that clock-in is before clock-out
        if (!clockIn.isBefore(clockOut)) {
            throw new IllegalStateException("Erreur la date d'entrée est après la date de sortie !");
        }

        // Set status to "Waiting" for manager validation
        Status status = findStatusByName("Waiting");

        // Create the new manual clock entry
        Clock newClock = new Clock();
        newClock.setUser(user);
        newClock.setClockDate(clockDate);
        newClock.setClockIn(clockIn);
        newClock.setClockOut(clockOut);
        newClock.setStatus(status);
        newClock.setCommentaire(justification);

        return  clockRepository.save(newClock);
    }

    /**
     * Updates the status of a clock entry (manager validation).
     * Allows managers to validate or refuse pending manual clock entries.
     * 
     * @param managerId The ID of the manager validating the entry
     * @param statusName The new status name ("Validate" or "Refuse")
     * @param clockId The ID of the clock entry to update
     * @return The updated Clock entry with new status and validator information
     * @throws IllegalStateException if clock entry is not found, not in "Waiting" status, or if invalid status name
     * @throws IllegalArgumentException if status name is not "Validate" or "Refuse"
     */
    public Clock updateClockStatus(String managerId,String statusName, String clockId){
        // Find the clock entry
        Clock clock = clockRepository.findById(clockId).orElseThrow(() -> new IllegalStateException("Clock not found: " + clockId));

        // Validate that the clock entry is in "Waiting" status
        if (clock.getStatus() == null || !clock.getStatus().getName().equals("Waiting")) {
            throw new IllegalStateException("Le pointage n'est pas en attente de validation (il est déjà cloturé ou automatique).");
        }

        // Validate the status name
        boolean isStatusValid = statusName.equals("Validate") || statusName.equals("Refuse");

        if (!isStatusValid) {
            throw new IllegalArgumentException("Le statut fourni est invalide. Seuls 'Validate' et 'Refuse' sont acceptés.");
        }

        // Find the status and manager
        Status status = findStatusByName(statusName);
        User manager = findUser(managerId);

        // Update the clock entry with validation information
        clock.setValidateBy(manager);
        clock.setStatus(status);
        return clockRepository.save(clock);
    }

    public List<Clock> getPendingClocksForTeam(String managerId) {

        Status waitingStatus = findStatusByName("Waiting");
        List<User> teamMembers = teamService.getTeamMembersByManagerId(managerId);

        if (teamMembers.isEmpty()) {
            return List.of();
        }

        // Utilisation du Repository pour la recherche par liste de User et Status
        return clockRepository.findByUserInAndStatus(teamMembers, waitingStatus);
    }
}


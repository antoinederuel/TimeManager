package com.timemanager.backend.kpi;

import com.timemanager.backend.clock.Clock;
import com.timemanager.backend.user.User;
import com.timemanager.backend.team.Team;
import com.timemanager.backend.clock.ClockRepository;
import com.timemanager.backend.user.UserRepository;
import com.timemanager.backend.team.TeamRepository;
import org.springframework.stereotype.Service;

import java.time.*;
import java.time.temporal.ChronoField;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class KpiService {

    private final ClockRepository clockRepository;
    private final UserRepository userRepository;
    private final TeamRepository teamRepository;

    public KpiService(ClockRepository clockRepository, UserRepository userRepository, TeamRepository teamRepository) {
        this.clockRepository = clockRepository;
        this.userRepository = userRepository;
        this.teamRepository = teamRepository;
    }

    /**
     * Calcule le nombre total d'heures travaillées par chaque utilisateur d'une équipe
     * sur une période donnée.
     *
     * <p>Un utilisateur est considéré comme ayant travaillé sur une période donnée
     * uniquement si ses enregistrements d'horloge ("Clock") ne sont pas en statut
     * "Refuse" ou "Waiting".</p>
     *
     * @param startDate la date et heure de début de la période
     * @param endDate   la date et heure de fin de la période
     * @param teamId    l'identifiant de l'équipe
     * @return une map associant le nom de famille de chaque utilisateur à son total d'heures travaillées
     */
    public Map<String, Double> getTotalHoursPerUser(LocalDateTime startDate, LocalDateTime endDate, String teamId) {
        return teamRepository.findById(teamId)
                .map(team -> team.getMembers().stream()
                        .collect(Collectors.toMap(
                                User::getLastName,
                                user -> calculateUserTotalHours(user, startDate, endDate)
                        ))
                ).orElseGet(HashMap::new);
    }

    /**
     * Calcule le nombre total d'heures travaillées pour un utilisateur
     * sur une période donnée.
     *
     * @param user      l'utilisateur concerné
     * @param startDate la date et heure de début
     * @param endDate   la date et heure de fin
     * @return le total d'heures travaillées (en heures)
     */
    private double calculateUserTotalHours(User user, LocalDateTime startDate, LocalDateTime endDate) {
        return clockRepository.findByUserIdAndClockInBetween(user.getId(), startDate, endDate).stream()
                .filter(this::isValidClock)
                .mapToDouble(clock -> Duration.between(
                        clock.getClockIn(),
                        clock.getClockOut() != null ? clock.getClockOut() : LocalDateTime.now()
                ).toHours())
                .sum();
    }

    /**
     * Vérifie si un enregistrement d'horloge est valide.
     * Un enregistrement est valide si son statut est défini et différent de "Refuse" ou "Waiting".
     *
     * @param clock l'enregistrement d'horloge à vérifier
     * @return true si le statut est valide, false sinon
     */
    private boolean isValidClock(Clock clock) {
        if (clock.getStatus() == null) return false;
        String statusName = clock.getStatus().getName();
        return !statusName.equalsIgnoreCase("Refuse") && !statusName.equalsIgnoreCase("Waiting");
    }


    /**
     * Calcule la moyenne d'heures travaillées par jour (du lundi au vendredi)
     * pour chaque utilisateur d'une équipe sur une période donnée.
     *
     * <p>Les heures supplémentaires (>7h/jour) sont incluses dans le total.
     * Les heures du week-end ne sont jamais comptées.</p>
     *
     * @param startDate la date et heure de début de la période
     * @param endDate   la date et heure de fin de la période
     * @param teamId    l'identifiant de l'équipe
     * @return map associant le nom de famille de chaque utilisateur à sa moyenne d'heures/jour
     */
    public Map<String, Double> getAverageWeekdayHoursPerUser(LocalDateTime startDate, LocalDateTime endDate, String teamId) {
        return teamRepository.findById(teamId)
                .map(team -> team.getMembers().stream()
                        .collect(Collectors.toMap(
                                User::getLastName,
                                user -> calculateAverageWeekdayHours(user, startDate, endDate)
                        ))
                ).orElse(new HashMap<>());
    }

    /**
     * Calcule la moyenne d'heures travaillées par jour ouvré (lundi-vendredi)
     * pour un utilisateur donné.
     *
     * @param user      l'utilisateur concerné
     * @param startDate date de début
     * @param endDate   date de fin
     * @return moyenne d'heures travaillées par jour ouvré
     */
    private double calculateAverageWeekdayHours(User user, LocalDateTime startDate, LocalDateTime endDate) {
        // Récupère tous les clocks valides
        List<Clock> clocks = clockRepository.findByUserIdAndClockInBetween(user.getId(), startDate, endDate).stream()
                .filter(this::isValidClock)
                .toList();

        // Total d'heures uniquement sur les jours ouvrés (lundi-vendredi)
        double totalHours = clocks.stream()
                .filter(clock -> {
                    DayOfWeek day = clock.getClockIn().getDayOfWeek();
                    return day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY;
                })
                .mapToDouble(clock -> Duration.between(
                        clock.getClockIn(),
                        clock.getClockOut() != null ? clock.getClockOut() : LocalDateTime.now()
                ).toHours())
                .sum();

        // Nombre de jours ouvrés dans la période
        long totalDays = ChronoUnit.DAYS.between(startDate.toLocalDate(), endDate.toLocalDate()) + 1;
        long weekdays = 0;
        for (int i = 0; i < totalDays; i++) {
            DayOfWeek day = startDate.toLocalDate().plusDays(i).getDayOfWeek();
            if (day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY) weekdays++;
        }

        return weekdays > 0 ? totalHours / weekdays : 0.0;
    }

    /**
     * Calcule le nombre de jours où chaque utilisateur d'une équipe a été présent
     * sur une période donnée.
     *
     * <p>Un utilisateur est considéré présent un jour si au moins un enregistrement
     * "Clock" valide (non "Refuse" ou "Waiting") existe ce jour-là.</p>
     *
     * @param startDate la date et heure de début de la période
     * @param endDate   la date et heure de fin de la période
     * @param teamId    l'identifiant de l'équipe
     * @return une map associant le nom de famille de chaque utilisateur au nombre de jours présents
     */
    public Map<String, Long> getDaysPresentPerUser(LocalDateTime startDate, LocalDateTime endDate, String teamId) {
        return teamRepository.findById(teamId)
                .map(team -> team.getMembers().stream()
                        .collect(Collectors.toMap(
                                User::getLastName,
                                user -> calculateDaysPresent(user, startDate, endDate)
                        ))
                ).orElseGet(HashMap::new);
    }

    /**
     * Calcule le nombre de jours où un utilisateur a été présent sur une période donnée.
     *
     * @param user      l'utilisateur concerné
     * @param startDate la date de début
     * @param endDate   la date de fin
     * @return le nombre de jours uniques avec présence
     */
    private long calculateDaysPresent(User user, LocalDateTime startDate, LocalDateTime endDate) {
        return clockRepository.findByUserIdAndClockInBetween(user.getId(), startDate, endDate).stream()
                .filter(this::isValidClock) // réutilisation de la méthode existante
                .map(clock -> clock.getClockIn().toLocalDate())
                .distinct()
                .count();
    }

    /**
     * Calcule le nombre de jours d'absence pour chaque utilisateur d'une équipe
     * sur une période donnée, en ne comptant que les jours ouvrés (lundi-vendredi).
     *
     * <p>Un jour est considéré comme absent si l'utilisateur n'a aucun enregistrement
     * "Clock" valide (non "Refuse" ou "Waiting") ce jour-là.</p>
     *
     * @param startDate la date et heure de début de la période
     * @param endDate   la date et heure de fin de la période
     * @param teamId    l'identifiant de l'équipe
     * @return une map associant le nom de famille de chaque utilisateur au nombre de jours d'absence
     */
    public Map<String, Long> getDaysAbsentPerUser(LocalDateTime startDate, LocalDateTime endDate, String teamId) {
        long totalWeekdays = calculateWeekdays(startDate, endDate); // nouveau calcul limité aux jours ouvrés
        return teamRepository.findById(teamId)
                .map(team -> team.getMembers().stream()
                        .collect(Collectors.toMap(
                                User::getLastName,
                                user -> totalWeekdays - calculateWeekdayPresence(user, startDate, endDate)
                        ))
                ).orElseGet(HashMap::new);
    }

    /**
     * Retourne tous les clocks valides pour un utilisateur sur une période donnée.
     * Un clock est valide si son statut est défini et différent de "Refuse" ou "Waiting".
     */
    private List<Clock> getValidClocks(User user, LocalDateTime startDate, LocalDateTime endDate) {
        return clockRepository.findByUserIdAndClockInBetween(user.getId(), startDate, endDate).stream()
                .filter(this::isValidClock)
                .collect(Collectors.toList());
    }

    /**
     * Calcule le nombre de jours présents pour un utilisateur (jours ouvrés seulement).
     */
    private long calculateWeekdayPresence(User user, LocalDateTime startDate, LocalDateTime endDate) {
        List<Clock> clocks = getValidClocks(user, startDate, endDate);
        return clocks.stream()
                .filter(c -> {
                    DayOfWeek day = c.getClockIn().getDayOfWeek();
                    return day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY;
                })
                .map(c -> c.getClockIn().toLocalDate())
                .distinct()
                .count();
    }

    /**
     * Calcule le nombre de jours ouvrés (lundi-vendredi) entre deux dates incluses.
     *
     * @param startDate la date de début
     * @param endDate   la date de fin
     * @return le nombre de jours ouvrés
     */
    private long calculateWeekdays(LocalDateTime startDate, LocalDateTime endDate) {
        long totalDays = ChronoUnit.DAYS.between(startDate.toLocalDate(), endDate.toLocalDate()) + 1;
        long weekdays = 0;
        for (int i = 0; i < totalDays; i++) {
            DayOfWeek day = startDate.toLocalDate().plusDays(i).getDayOfWeek();
            if (day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY) weekdays++;
        }
        return weekdays;
    }



    /**
     * Calcule le taux de présence (en pourcentage) pour chaque utilisateur
     * d'une équipe sur une période donnée, en ne comptant que les jours ouvrés (lundi-vendredi).
     *
     * <p>Le taux de présence est défini comme le nombre de jours ouvrés avec présence
     * divisé par le nombre total de jours ouvrés de la période, multiplié par 100.</p>
     *
     * @param startDate la date et heure de début de la période
     * @param endDate   la date et heure de fin de la période
     * @param teamId    l'identifiant de l'équipe
     * @return une map associant le nom de famille de chaque utilisateur à son taux de présence (%)
     */
    public Map<String, Double> getPresenceRatePerUser(LocalDateTime startDate, LocalDateTime endDate, String teamId) {
        long totalWeekdays = calculateWeekdays(startDate, endDate);
        return teamRepository.findById(teamId)
                .map(team -> team.getMembers().stream()
                        .collect(Collectors.toMap(
                                User::getLastName,
                                user -> calculateWeekdayPresenceRate(user, startDate, endDate, totalWeekdays)
                        ))
                ).orElseGet(HashMap::new);
    }

    /**
     * Calcule le taux de présence d'un utilisateur sur les jours ouvrés d'une période donnée.
     *
     * @param user          l'utilisateur concerné
     * @param startDate     la date de début
     * @param endDate       la date de fin
     * @param totalWeekdays le nombre total de jours ouvrés dans la période
     * @return le taux de présence en pourcentage
     */
    private double calculateWeekdayPresenceRate(User user, LocalDateTime startDate, LocalDateTime endDate, long totalWeekdays) {
        long weekdaysPresent = calculateWeekdayPresence(user, startDate, endDate);
        return totalWeekdays > 0 ? (double) weekdaysPresent / totalWeekdays * 100 : 0.0;
    }

    /**
     * Calcule le nombre de jours de retard pour chaque utilisateur d'une équipe
     * sur une période donnée, uniquement sur les jours ouvrés (lundi-vendredi).
     *
     * <p>Un jour est considéré en retard si l'utilisateur a enregistré son
     * clock-in après l'heure prévue (09:00).</p>
     *
     * @param startDate la date et heure de début de la période
     * @param endDate   la date et heure de fin de la période
     * @param teamId    l'identifiant de l'équipe
     * @return une map associant le nom de famille de chaque utilisateur au nombre de jours en retard
     */
    public Map<String, Long> getDaysLatePerUser(LocalDateTime startDate, LocalDateTime endDate, String teamId) {
        LocalTime scheduledStart = LocalTime.of(9, 0); // Heure de début prévue
        return teamRepository.findById(teamId)
                .map(team -> team.getMembers().stream()
                        .collect(Collectors.toMap(
                                User::getLastName,
                                user -> calculateWeekdayDaysLate(user, startDate, endDate, scheduledStart)
                        ))
                ).orElseGet(HashMap::new);
    }

    /**
     * Calcule le nombre de jours en retard pour un utilisateur donné,
     * uniquement sur les jours ouvrés.
     *
     * @param user           l'utilisateur concerné
     * @param startDate      la date de début
     * @param endDate        la date de fin
     * @param scheduledStart l'heure prévue de début de journée
     * @return le nombre de jours ouvrés où l'utilisateur est arrivé en retard
     */
    private long calculateWeekdayDaysLate(User user, LocalDateTime startDate, LocalDateTime endDate, LocalTime scheduledStart) {
        return clockRepository.findByUserIdAndClockInBetween(user.getId(), startDate, endDate).stream()
                .filter(this::isValidClock)
                .filter(clock -> clock.getClockIn().toLocalTime().isAfter(scheduledStart))
                .map(clock -> clock.getClockIn().toLocalDate())
                .filter(date -> {
                    DayOfWeek day = date.getDayOfWeek();
                    return day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY;
                })
                .distinct()
                .count();
    }


    /**
     * Calcule le total des minutes de retard pour chaque utilisateur d'une équipe
     * sur une période donnée, uniquement sur les jours ouvrés.
     *
     * <p>Un retard est calculé comme la différence entre l'heure d'arrivée réelle
     * et l'heure prévue de début (09:00), uniquement si l'utilisateur arrive après.</p>
     *
     * @param startDate la date et heure de début de la période
     * @param endDate   la date et heure de fin de la période
     * @param teamId    l'identifiant de l'équipe
     * @return une map associant le nom de famille de chaque utilisateur au total de minutes de retard
     */
    public Map<String, Double> getTotalLatenessMinutesPerUser(LocalDateTime startDate, LocalDateTime endDate, String teamId) {
        LocalTime scheduledStart = LocalTime.of(9, 0); // Heure prévue de début
        return teamRepository.findById(teamId)
                .map(team -> team.getMembers().stream()
                        .collect(Collectors.toMap(
                                User::getLastName,
                                user -> calculateWeekdayTotalLatenessMinutes(user, startDate, endDate, scheduledStart)
                        ))
                ).orElseGet(HashMap::new);
    }

    /**
     * Calcule le total des minutes de retard pour un utilisateur donné sur les jours ouvrés.
     *
     * @param user           l'utilisateur concerné
     * @param startDate      la date de début
     * @param endDate        la date de fin
     * @param scheduledStart l'heure prévue de début de journée
     * @return le total de minutes de retard sur les jours ouvrés
     */
    private double calculateWeekdayTotalLatenessMinutes(User user, LocalDateTime startDate, LocalDateTime endDate, LocalTime scheduledStart) {
        return clockRepository.findByUserIdAndClockInBetween(user.getId(), startDate, endDate).stream()
                .filter(this::isValidClock)
                .filter(clock -> clock.getClockIn().toLocalTime().isAfter(scheduledStart))
                .filter(clock -> {
                    DayOfWeek day = clock.getClockIn().getDayOfWeek();
                    return day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY;
                })
                .mapToDouble(clock -> Duration.between(scheduledStart, clock.getClockIn().toLocalTime()).toMinutes())
                .sum();
    }


    /**
     * Calcule le retard moyen (en minutes) pour chaque utilisateur d'une équipe
     * sur une période donnée, uniquement sur les jours ouvrés.
     *
     * <p>Le retard moyen est calculé uniquement sur les jours où l'utilisateur
     * est arrivé après l'heure prévue de début (09:00).</p>
     *
     * @param startDate la date et heure de début de la période
     * @param endDate   la date et heure de fin de la période
     * @param teamId    l'identifiant de l'équipe
     * @return une map associant le nom de famille de chaque utilisateur au retard moyen (minutes)
     */
    public Map<String, Double> getAverageLatenessPerUser(LocalDateTime startDate, LocalDateTime endDate, String teamId) {
        LocalTime scheduledStart = LocalTime.of(9, 0); // Heure prévue de début
        return teamRepository.findById(teamId)
                .map(team -> team.getMembers().stream()
                        .collect(Collectors.toMap(
                                User::getLastName,
                                user -> calculateWeekdayAverageLateness(user, startDate, endDate, scheduledStart)
                        ))
                ).orElseGet(HashMap::new);
    }

    /**
     * Calcule le retard moyen (en minutes) pour un utilisateur donné sur les jours ouvrés.
     *
     * @param user           l'utilisateur concerné
     * @param startDate      la date de début
     * @param endDate        la date de fin
     * @param scheduledStart l'heure prévue de début de journée
     * @return le retard moyen en minutes sur les jours ouvrés
     */
    private double calculateWeekdayAverageLateness(User user, LocalDateTime startDate, LocalDateTime endDate, LocalTime scheduledStart) {
        List<Double> latenessList = clockRepository.findByUserIdAndClockInBetween(user.getId(), startDate, endDate).stream()
                .filter(this::isValidClock)
                .filter(clock -> clock.getClockIn().toLocalTime().isAfter(scheduledStart))
                .filter(clock -> {
                    DayOfWeek day = clock.getClockIn().getDayOfWeek();
                    return day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY;
                })
                .map(clock -> (double) Duration.between(scheduledStart, clock.getClockIn().toLocalTime()).toMinutes())
                .toList();

        return latenessList.isEmpty() ? 0.0 : latenessList.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }



    /**
     * Calcule le nombre de jours avec heures supplémentaires pour chaque utilisateur
     * d'une équipe sur une période donnée.
     *
     * <p>En semaine (lundi à vendredi), un jour est considéré avec heures supplémentaires
     * si l'utilisateur a travaillé plus de 7h. Le week-end (samedi et dimanche),
     * toute présence est considérée comme heures supplémentaires.</p>
     *
     * @param startDate la date et heure de début de la période
     * @param endDate   la date et heure de fin de la période
     * @param teamId    l'identifiant de l'équipe
     * @return une map associant le nom de famille de chaque utilisateur au nombre de jours avec heures supplémentaires
     */
    public Map<String, Long> getDaysWithOvertimePerUser(LocalDateTime startDate, LocalDateTime endDate, String teamId) {
        return teamRepository.findById(teamId)
                .map(team -> team.getMembers().stream()
                        .collect(Collectors.toMap(
                                User::getLastName,
                                user -> calculateDaysWithOvertime(user, startDate, endDate)
                        ))
                ).orElseGet(HashMap::new);
    }

    /**
     * Calcule le nombre de jours avec heures supplémentaires pour un utilisateur donné.
     *
     * @param user      l'utilisateur concerné
     * @param startDate la date de début
     * @param endDate   la date de fin
     * @return le nombre de jours avec heures supplémentaires
     */
    private long calculateDaysWithOvertime(User user, LocalDateTime startDate, LocalDateTime endDate) {
        List<Clock> clocks = clockRepository.findByUserIdAndClockInBetween(user.getId(), startDate, endDate).stream()
                .filter(this::isValidClock)
                .toList();

        // Regrouper les clocks par jour
        Map<LocalDate, List<Clock>> clocksByDay = clocks.stream()
                .collect(Collectors.groupingBy(clock -> clock.getClockIn().toLocalDate()));

        long overtimeDays = 0;

        for (Map.Entry<LocalDate, List<Clock>> entry : clocksByDay.entrySet()) {
            LocalDate day = entry.getKey();
            List<Clock> dayClocks = entry.getValue();

            // Somme des heures travaillées ce jour
            double hoursWorked = dayClocks.stream()
                    .mapToDouble(clock -> Duration.between(
                            clock.getClockIn(),
                            clock.getClockOut() != null ? clock.getClockOut() : LocalDateTime.now()
                    ).toHours())
                    .sum();

            DayOfWeek dow = day.getDayOfWeek();
            if (dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY) {
                // Week-end : toute présence compte comme jour avec heures sup
                overtimeDays++;
            } else if (hoursWorked > 7) {
                // Semaine : seules les journées >7h comptent
                overtimeDays++;
            }
        }

        return overtimeDays;
    }


    /**
     * Calcule le total d'heures supplémentaires pour chaque utilisateur
     * d'une équipe sur une période donnée.
     *
     * <p>En semaine (lundi à vendredi), seules les heures au-delà de 7h/jour
     * sont considérées comme heures supplémentaires. Le week-end (samedi et dimanche),
     * toutes les heures travaillées sont considérées comme heures supplémentaires.</p>
     *
     * @param startDate la date et heure de début de la période
     * @param endDate   la date et heure de fin de la période
     * @param teamId    l'identifiant de l'équipe
     * @return une map associant le nom de famille de chaque utilisateur au total d'heures supplémentaires
     */
    public Map<String, Double> getOvertimeHoursPerUser(LocalDateTime startDate, LocalDateTime endDate, String teamId) {
        return teamRepository.findById(teamId)
                .map(team -> team.getMembers().stream()
                        .collect(Collectors.toMap(
                                User::getLastName,
                                user -> calculateOvertimeHours(user, startDate, endDate)
                        ))
                ).orElseGet(HashMap::new);
    }

    /**
     * Calcule le total d'heures supplémentaires pour un utilisateur donné.
     *
     * @param user      l'utilisateur concerné
     * @param startDate la date de début
     * @param endDate   la date de fin
     * @return le total d'heures supplémentaires
     */
    private double calculateOvertimeHours(User user, LocalDateTime startDate, LocalDateTime endDate) {
        List<Clock> clocks = clockRepository.findByUserIdAndClockInBetween(user.getId(), startDate, endDate).stream()
                .filter(this::isValidClock)
                .toList();

        // Regrouper les clocks par jour
        Map<LocalDate, List<Clock>> clocksByDay = clocks.stream()
                .collect(Collectors.groupingBy(clock -> clock.getClockIn().toLocalDate()));

        double totalOvertime = 0.0;

        for (Map.Entry<LocalDate, List<Clock>> entry : clocksByDay.entrySet()) {
            LocalDate day = entry.getKey();
            List<Clock> dayClocks = entry.getValue();

            // Somme des heures travaillées ce jour
            double hoursWorked = dayClocks.stream()
                    .mapToDouble(clock -> Duration.between(
                            clock.getClockIn(),
                            clock.getClockOut() != null ? clock.getClockOut() : LocalDateTime.now()
                    ).toHours())
                    .sum();

            DayOfWeek dow = day.getDayOfWeek();
            if (dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY) {
                // Week-end : toutes les heures sont considérées comme sup
                totalOvertime += hoursWorked;
            } else {
                // Semaine : seules les heures au-delà de 7h/jour sont sup
                totalOvertime += Math.max(0, hoursWorked - 7);
            }
        }

        return totalOvertime;
    }



    /**
     * Calcule le ratio d'heures supplémentaires (en pourcentage) par rapport
     * au total des heures travaillées pour chaque utilisateur d'une équipe
     * sur une période donnée.
     *
     * <p>Le ratio est défini comme : (heures supplémentaires / heures totales) * 100.</p>
     *
     * @param startDate la date et heure de début de la période
     * @param endDate   la date et heure de fin de la période
     * @param teamId    l'identifiant de l'équipe
     * @return une map associant le nom de famille de chaque utilisateur au ratio d'heures supplémentaires (%)
     */
    public Map<String, Double> getOvertimeRatioPerUser(LocalDateTime startDate, LocalDateTime endDate, String teamId) {
        return teamRepository.findById(teamId)
                .map(team -> team.getMembers().stream()
                        .collect(Collectors.toMap(
                                User::getLastName,
                                user -> calculateOvertimeRatio(user, startDate, endDate)
                        ))
                ).orElseGet(HashMap::new);
    }

    /**
     * Calcule le ratio d'heures supplémentaires pour un utilisateur donné.
     *
     * @param user      l'utilisateur concerné
     * @param startDate la date de début
     * @param endDate   la date de fin
     * @return le ratio d'heures supplémentaires (%)
     */
    private double calculateOvertimeRatio(User user, LocalDateTime startDate, LocalDateTime endDate) {
        double totalHours = calculateUserTotalHours(user, startDate, endDate); // heures totales
        double totalOvertime = calculateOvertimeHours(user, startDate, endDate); // heures sup selon règle

        return totalHours > 0 ? (totalOvertime / totalHours) * 100 : 0.0;
    }


    /**
     * Retourne les utilisateurs ayant travaillé le plus d'heures sur une période donnée,
     * triés par ordre décroissant.
     *
     * @param startDate la date et heure de début de la période
     * @param endDate   la date et heure de fin de la période
     * @param teamId    l'identifiant de l'équipe
     * @param topN      le nombre d'utilisateurs à retourner
     * @return une liste de maps contenant le nom de l'utilisateur et ses heures totales
     */
    public List<Map<String, Object>> getTopUsersByHours(LocalDateTime startDate, LocalDateTime endDate, String teamId, int topN) {
        // Récupérer le total d'heures travaillées par utilisateur
        Map<String, Double> totalHoursMap = getTotalHoursPerUser(startDate, endDate, teamId);

        // Trier les utilisateurs par heures décroissantes et retourner les topN
        return totalHoursMap.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(topN)
                .map(entry -> {
                    Map<String, Object> userMap = new HashMap<>();
                    userMap.put("user", entry.getKey());
                    userMap.put("totalHours", entry.getValue());
                    return userMap;
                })
                .toList();
    }



    /**
     * Retourne la liste des utilisateurs ayant travaillé le moins d'heures
     * sur une période donnée, triée par ordre croissant.
     *
     * @param startDate la date et heure de début de la période
     * @param endDate   la date et heure de fin de la période
     * @param teamId    l'identifiant de l'équipe
     * @param bottomN   le nombre d'utilisateurs à retourner
     * @return une liste de maps contenant le nom de l'utilisateur et ses heures totales
     */
    public List<Map<String, Object>> getBottomUsersByHours(LocalDateTime startDate, LocalDateTime endDate, String teamId, int bottomN) {
        // Récupérer le total d'heures travaillées par utilisateur
        Map<String, Double> totalHoursMap = getTotalHoursPerUser(startDate, endDate, teamId);

        // Trier par heures croissantes et retourner les bottomN
        return totalHoursMap.entrySet().stream()
                .sorted(Map.Entry.comparingByValue()) // ordre croissant
                .limit(bottomN)
                .map(entry -> {
                    Map<String, Object> userMap = new HashMap<>();
                    userMap.put("user", entry.getKey());
                    userMap.put("totalHours", entry.getValue());
                    return userMap;
                })
                .toList();
    }



    /**
     * Retourne la liste des utilisateurs ayant le meilleur taux de présence
     * sur une période donnée, triée par ordre décroissant.
     *
     * @param startDate la date et heure de début de la période
     * @param endDate   la date et heure de fin de la période
     * @param teamId    l'identifiant de l'équipe
     * @param topN      le nombre d'utilisateurs à retourner
     * @return une liste de maps contenant le nom de l'utilisateur et son taux de présence (%)
     */
    public List<Map<String, Object>> getTopUsersByPresence(LocalDateTime startDate, LocalDateTime endDate, String teamId, int topN) {
        // Récupérer le taux de présence par utilisateur
        Map<String, Double> presenceRateMap = getPresenceRatePerUser(startDate, endDate, teamId);

        // Trier par taux décroissant et limiter au topN
        return presenceRateMap.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(topN)
                .map(entry -> {
                    Map<String, Object> userMap = new HashMap<>();
                    userMap.put("user", entry.getKey());
                    userMap.put("presenceRate", entry.getValue());
                    return userMap;
                })
                .toList();
    }



    /**
     * Retourne la liste des utilisateurs ayant le plus faible taux de présence
     * sur une période donnée, triée par ordre croissant.
     *
     * @param startDate la date et heure de début de la période
     * @param endDate   la date et heure de fin de la période
     * @param teamId    l'identifiant de l'équipe
     * @param bottomN   le nombre d'utilisateurs à retourner
     * @return une liste de maps contenant le nom de l'utilisateur et son taux de présence (%)
     */
    public List<Map<String, Object>> getBottomUsersByPresence(LocalDateTime startDate, LocalDateTime endDate, String teamId, int bottomN) {
        // Récupérer le taux de présence par utilisateur
        Map<String, Double> presenceRateMap = getPresenceRatePerUser(startDate, endDate, teamId);

        // Trier par taux croissant et limiter au bottomN
        return presenceRateMap.entrySet().stream()
                .sorted(Map.Entry.comparingByValue())
                .limit(bottomN)
                .map(entry -> {
                    Map<String, Object> userMap = new HashMap<>();
                    userMap.put("user", entry.getKey());
                    userMap.put("presenceRate", entry.getValue());
                    return userMap;
                })
                .toList();
    }


    /**
     * Calcule le total d'heures travaillées pour chaque équipe d'un manager
     * sur une période donnée.
     *
     * @param startDate la date et heure de début de la période
     * @param endDate   la date et heure de fin de la période
     * @param managerId l'identifiant du manager
     * @return une map associant le nom de chaque équipe au total d'heures travaillées
     */
    public Map<String, Double> getTotalHoursPerTeam(LocalDateTime startDate, LocalDateTime endDate, String managerId) {
        Map<String, Double> totalHoursMap = new HashMap<>();
        List<Team> teams = teamRepository.findByManagerId(managerId);

        for (Team team : teams) {
            double teamTotalHours = team.getMembers().stream()
                    .mapToDouble(user -> calculateUserTotalHours(user, startDate, endDate)) // réutilisation
                    .sum();
            totalHoursMap.put(team.getName(), teamTotalHours);
        }

        return totalHoursMap;
    }


    /**
     * Calcule le nombre moyen d'heures travaillées par jour pour chaque équipe
     * d'un manager sur une période donnée.
     *
     * @param startDate la date et heure de début de la période
     * @param endDate   la date et heure de fin de la période
     * @param managerId l'identifiant du manager
     * @return une map associant le nom de chaque équipe au nombre moyen d'heures travaillées par jour
     */
    public Map<String, Double> getAverageHoursPerTeam(LocalDateTime startDate, LocalDateTime endDate, String managerId) {
        Map<String, Double> avgHoursMap = new HashMap<>();
        List<Team> teams = teamRepository.findByManagerId(managerId);
        long totalDays = Duration.between(startDate.toLocalDate().atStartOfDay(), endDate.toLocalDate().atStartOfDay()).toDays() + 1;

        for (Team team : teams) {
            double teamTotalHours = team.getMembers().stream()
                    .mapToDouble(user -> calculateUserTotalHours(user, startDate, endDate)) // réutilisation
                    .sum();

            double avgHours = totalDays > 0 ? teamTotalHours / totalDays : 0;
            avgHoursMap.put(team.getName(), avgHours);
        }

        return avgHoursMap;
    }


    /**
     * Calcule le taux de présence moyen pour chaque équipe d'un manager
     * sur une période donnée, en ne considérant que les jours ouvrés (lun-ven).
     *
     * <p>Le taux de présence est défini comme le nombre total de jours
     * présents divisé par le nombre total de jours ouvrés théoriques pour tous
     * les membres de l'équipe, multiplié par 100.</p>
     *
     * @param startDate la date et heure de début de la période
     * @param endDate   la date et heure de fin de la période
     * @param managerId l'identifiant du manager
     * @return une map associant le nom de chaque équipe au taux de présence (%)
     */
    public Map<String, Double> getPresenceRatePerTeam(LocalDateTime startDate, LocalDateTime endDate, String managerId) {
        Map<String, Double> presenceRateMap = new HashMap<>();
        List<Team> teams = teamRepository.findByManagerId(managerId);

        long totalWeekdays = calculateWeekdays(startDate.toLocalDate(), endDate.toLocalDate());

        for (Team team : teams) {
            long teamDaysPresent = team.getMembers().stream()
                    .mapToLong(user -> getWeekdaysPresentPerUser(user, startDate, endDate))
                    .sum();

            int memberCount = team.getMembers().size();
            double presenceRate = totalWeekdays > 0 && memberCount > 0
                    ? (double) teamDaysPresent / (totalWeekdays * memberCount) * 100
                    : 0;

            presenceRateMap.put(team.getName(), presenceRate);
        }

        return presenceRateMap;
    }

    /**
     * Calcule le nombre de jours ouvrés où un utilisateur était présent.
     *
     * @param user      l'utilisateur concerné
     * @param startDate la date de début
     * @param endDate   la date de fin
     * @return le nombre de jours ouvrés présents
     */
    private long getWeekdaysPresentPerUser(User user, LocalDateTime startDate, LocalDateTime endDate) {
        return clockRepository.findByUserIdAndClockInBetween(user.getId(), startDate, endDate).stream()
                .filter(this::isValidClock)
                .map(clock -> clock.getClockIn().toLocalDate())
                .filter(date -> {
                    DayOfWeek dow = date.getDayOfWeek();
                    return dow != DayOfWeek.SATURDAY && dow != DayOfWeek.SUNDAY;
                })
                .distinct()
                .count();
    }

    /**
     * Calcule le nombre de jours ouvrés entre deux dates, bornes incluses.
     *
     * @param startDate la date de début
     * @param endDate   la date de fin
     * @return le nombre de jours ouvrés
     */
    private long calculateWeekdays(LocalDate startDate, LocalDate endDate) {
        long days = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        long weekdays = 0;
        for (int i = 0; i < days; i++) {
            DayOfWeek dow = startDate.plusDays(i).getDayOfWeek();
            if (dow != DayOfWeek.SATURDAY && dow != DayOfWeek.SUNDAY) weekdays++;
        }
        return weekdays;
    }



    /**
     * Calcule le retard moyen (en minutes) par équipe sur une période donnée.
     *
     * <p>Le retard est calculé uniquement sur les jours ouvrés (lun-ven)
     * et uniquement pour les utilisateurs arrivant après l'heure prévue (09:00).</p>
     *
     * @param startDate la date et heure de début
     * @param endDate   la date et heure de fin
     * @param managerId l'identifiant du manager
     * @return une map associant le nom de chaque équipe au retard moyen (minutes)
     */
    public Map<String, Double> getAvgLatenessPerTeam(LocalDateTime startDate, LocalDateTime endDate, String managerId) {
        Map<String, Double> avgLatenessMap = new HashMap<>();
        List<Team> teams = teamRepository.findByManagerId(managerId);
        LocalTime scheduledStart = LocalTime.of(9, 0);

        for (Team team : teams) {
            List<User> users = team.getMembers();

            double teamTotalLateness = 0;
            long latenessCount = 0;

            for (User user : users) {
                List<Clock> clocks = clockRepository.findByUserIdAndClockInBetween(user.getId(), startDate, endDate);

                // Liste des retards pour cet utilisateur
                List<Double> latenessList = clocks.stream()
                        .filter(this::isValidClock)
                        .filter(clock -> isWeekday(clock.getClockIn().toLocalDate()))
                        .filter(clock -> clock.getClockIn().toLocalTime().isAfter(scheduledStart))
                        .map(clock -> (double) Duration.between(scheduledStart, clock.getClockIn().toLocalTime()).toMinutes())
                        .toList();

                teamTotalLateness += latenessList.stream().mapToDouble(Double::doubleValue).sum();
                latenessCount += latenessList.size();
            }

            double avgLateness = latenessCount > 0 ? teamTotalLateness / latenessCount : 0.0;
            avgLatenessMap.put(team.getName(), avgLateness);
        }

        return avgLatenessMap;
    }


    /**
     * Vérifie si une date est un jour ouvré (lundi à vendredi).
     *
     * @param date la date à vérifier
     * @return true si c'est un jour ouvré, false sinon
     */
    private boolean isWeekday(LocalDate date) {
        DayOfWeek dow = date.getDayOfWeek();
        return dow != DayOfWeek.SATURDAY && dow != DayOfWeek.SUNDAY;
    }


    /**
     * Calcule le total d'heures supplémentaires pour chaque équipe d'un manager
     * sur une période donnée.
     *
     * <p>Pour chaque utilisateur de l'équipe, les heures supplémentaires sont calculées
     * comme suit :</p>
     * <ul>
     *     <li>En semaine (lundi à vendredi) : seules les heures au-delà de 7h/jour sont comptées.</li>
     *     <li>Le week-end (samedi et dimanche) : toutes les heures travaillées sont comptées.</li>
     * </ul>
     *
     * @param startDate la date et heure de début de la période
     * @param endDate   la date et heure de fin de la période
     * @param managerId l'identifiant du manager
     * @return une map associant le nom de chaque équipe au total d'heures supplémentaires
     */
    public Map<String, Double> getOvertimePerTeam(LocalDateTime startDate, LocalDateTime endDate, String managerId) {
        Map<String, Double> overtimeMap = new HashMap<>();
        List<Team> teams = teamRepository.findByManagerId(managerId);

        for (Team team : teams) {
            double teamTotalOvertime = team.getMembers().stream()
                    .mapToDouble(user -> calculateOvertimeHours(user, startDate, endDate))
                    .sum();
            overtimeMap.put(team.getName(), teamTotalOvertime);
        }

        return overtimeMap;
    }

    /**
     * Calcule le nombre total de jours en retard pour chaque équipe d'un manager
     * sur une période donnée, en excluant les week-ends.
     *
     * <p>Un jour est considéré en retard si l'utilisateur a enregistré son
     * clock-in après l'heure prévue de début (09:00).</p>
     *
     * @param startDate la date et heure de début de la période
     * @param endDate   la date et heure de fin de la période
     * @param managerId l'identifiant du manager
     * @return une map associant le nom de chaque équipe au nombre total de jours en retard
     */
    public Map<String, Double> getDaysLatePerTeam(LocalDateTime startDate, LocalDateTime endDate, String managerId) {
        Map<String, Double> teamLateMap = new HashMap<>();
        List<Team> teams = teamRepository.findByManagerId(managerId);

        for (Team team : teams) {
            double totalTeamDaysLate = team.getMembers().stream()
                    .mapToLong(user -> calculateUserWeekdayDaysLate(user, startDate, endDate))
                    .sum();
            teamLateMap.put(team.getName(), totalTeamDaysLate);
        }

        return teamLateMap;
    }

    /**
     * Calcule le nombre de jours en retard pour un utilisateur donné,
     * en excluant les week-ends.
     *
     * <p>Un jour est considéré en retard si l'utilisateur a enregistré son
     * clock-in après l'heure prévue de début (09:00).</p>
     *
     * @param user      l'utilisateur concerné
     * @param startDate la date de début
     * @param endDate   la date de fin
     * @return le nombre de jours en retard pour l'utilisateur (uniquement les jours de semaine)
     */
    private long calculateUserWeekdayDaysLate(User user, LocalDateTime startDate, LocalDateTime endDate) {
        LocalTime scheduledStartTime = LocalTime.of(9, 0);

        return clockRepository.findByUserIdAndClockInBetween(user.getId(), startDate, endDate).stream()
                .filter(this::isValidClock)
                .filter(clock -> {
                    LocalDate date = clock.getClockIn().toLocalDate();
                    DayOfWeek day = date.getDayOfWeek();
                    // Exclure samedis et dimanches
                    return day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY;
                })
                .filter(clock -> clock.getClockIn().toLocalTime().isAfter(scheduledStartTime))
                .map(clock -> clock.getClockIn().toLocalDate())
                .distinct()
                .count();
    }



    /**
     * Retourne la liste des équipes ayant travaillé le plus d'heures
     * sur une période donnée, triée par ordre décroissant.
     *
     * @param startDate la date et heure de début de la période
     * @param endDate   la date et heure de fin de la période
     * @param managerId l'identifiant du manager
     * @param topN      le nombre d'équipes à retourner
     * @return une liste de maps contenant le nom de l'équipe et ses heures totales
     */
    public List<Map<String, Object>> getTopTeamsByHours(LocalDateTime startDate, LocalDateTime endDate, String managerId, int topN) {
        Map<String, Double> totalHoursMap = getTotalHoursPerTeam(startDate, endDate, managerId); // réutilisation

        return totalHoursMap.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(topN)
                .map(entry -> {
                    Map<String, Object> teamMap = new HashMap<>();
                    teamMap.put("team", entry.getKey());
                    teamMap.put("totalHours", entry.getValue());
                    return teamMap;
                })
                .toList();
    }


    /**
     * Retourne la liste des équipes ayant travaillé le moins d'heures
     * sur une période donnée, triée par ordre croissant.
     *
     * @param startDate la date et heure de début de la période
     * @param endDate   la date et heure de fin de la période
     * @param managerId l'identifiant du manager
     * @param bottomN   le nombre d'équipes à retourner
     * @return une liste de maps contenant le nom de l'équipe et ses heures totales
     */
    public List<Map<String, Object>> getBottomTeamsByHours(LocalDateTime startDate, LocalDateTime endDate, String managerId, int bottomN) {
        Map<String, Double> totalHoursMap = getTotalHoursPerTeam(startDate, endDate, managerId); // réutilisation

        return totalHoursMap.entrySet().stream()
                .sorted(Map.Entry.comparingByValue())
                .limit(bottomN)
                .map(entry -> {
                    Map<String, Object> teamMap = new HashMap<>();
                    teamMap.put("team", entry.getKey());
                    teamMap.put("totalHours", entry.getValue());
                    return teamMap;
                })
                .toList();
    }


    /**
     * Retourne la liste des équipes ayant le meilleur taux de présence
     * sur une période donnée, triée par ordre décroissant.
     *
     * @param startDate la date et heure de début de la période
     * @param endDate   la date et heure de fin de la période
     * @param userId    l'identifiant du manager
     * @param i         le nombre d'équipes à retourner
     * @return une liste de maps contenant le nom de l'équipe et son taux de présence (%)
     */
    public List<Map<String, Object>> topTeamsByPunctuality(LocalDateTime startDate, LocalDateTime endDate, String userId, int i) {
        Map<String, Double> presenceRateMap = getPresenceRatePerTeam(startDate, endDate, userId);
        return presenceRateMap.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(i)
                .map(entry -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("team", entry.getKey());
                    map.put("presenceRate", entry.getValue());
                    return map;
                })
                .collect(Collectors.toList());
    }

    /**
     * Retourne la liste des équipes ayant le plus faible taux de présence
     * sur une période donnée, triée par ordre croissant.
     *
     * @param startDate la date et heure de début de la période
     * @param endDate   la date et heure de fin de la période
     * @param userId    l'identifiant du manager
     * @param i         le nombre d'équipes à retourner
     * @return une liste de maps contenant le nom de l'équipe et son taux de présence (%)
     */
    public List<Map<String, Object>> bottomTeamsByPunctuality(LocalDateTime startDate, LocalDateTime endDate, String userId, int i) {
        Map<String, Double> presenceRateMap = getPresenceRatePerTeam(startDate, endDate, userId);
        return presenceRateMap.entrySet().stream()
                .sorted(Map.Entry.comparingByValue())
                .limit(i)
                .map(entry -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("team", entry.getKey());
                    map.put("presenceRate", entry.getValue());
                    return map;
                })
                .collect(Collectors.toList());
    }

    /**
     * Calcule le ratio d'heures supplémentaires pour chaque utilisateur
     * sur une période donnée.
     *
     * <p>Règles :
     * <ul>
     *     <li>Lundi à vendredi : seules les heures au-delà de 7h/jour sont considérées comme heures supplémentaires.</li>
     *     <li>Samedi et dimanche : toutes les heures travaillées sont considérées comme heures supplémentaires.</li>
     * </ul>
     * Le ratio est défini comme : (heures supplémentaires / heures totales) * 100.</p>
     *
     * @param startDate la date et heure de début de la période
     * @param endDate   la date et heure de fin de la période
     * @param userId    l'identifiant de l'utilisateur
     * @return le ratio d'heures supplémentaires en pourcentage
     */
    public Double getOvertimeRatioForUser(LocalDateTime startDate, LocalDateTime endDate, String userId) {
        User user = getUserById(userId);
        List<Clock> validClocks = getValidClocksForUser(user, startDate, endDate);

        Map<LocalDate, List<Clock>> clocksGroupedByDay = groupClocksByDay(validClocks);

        double totalHours = 0.0;
        double totalOvertime = 0.0;

        for (Map.Entry<LocalDate, List<Clock>> entry : clocksGroupedByDay.entrySet()) {
            double hoursWorked = calculateHoursWorked(entry.getValue());
            totalHours += hoursWorked;
            totalOvertime += calculateOvertimeForDay(entry.getKey(), hoursWorked);
        }

        return totalHours > 0 ? (totalOvertime / totalHours) * 100 : 0.0;
    }

    /**
     * Récupère un utilisateur par son identifiant.
     *
     * @param userId l'identifiant de l'utilisateur
     * @return l'utilisateur trouvé
     */
    private User getUserById(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    /**
     * Filtre les clocks valides pour un utilisateur sur une période.
     *
     * @param user      l'utilisateur concerné
     * @param startDate date de début
     * @param endDate   date de fin
     * @return la liste des clocks valides
     */
    private List<Clock> getValidClocksForUser(User user, LocalDateTime startDate, LocalDateTime endDate) {
        return clockRepository.findByUserIdAndClockInBetween(user.getId(), startDate, endDate).stream()
                .filter(clock -> clock.getStatus() == null ||
                        (!clock.getStatus().getName().equals("Refuse") &&
                                !clock.getStatus().getName().equals("Waiting")))
                .toList();
    }

    /**
     * Regroupe les clocks par jour.
     *
     * @param clocks liste de clocks
     * @return map date -> clocks de ce jour
     */
    private Map<LocalDate, List<Clock>> groupClocksByDay(List<Clock> clocks) {
        return clocks.stream()
                .collect(Collectors.groupingBy(clock -> clock.getClockIn().toLocalDate()));
    }

    /**
     * Calcule le nombre d'heures travaillées pour un ensemble de clocks.
     *
     * @param clocks clocks d'un jour
     * @return total d'heures travaillées
     */
    private double calculateHoursWorked(List<Clock> clocks) {
        return clocks.stream()
                .mapToDouble(clock -> Duration.between(
                        clock.getClockIn(),
                        clock.getClockOut() != null ? clock.getClockOut() : LocalDateTime.now()
                ).toHours())
                .sum();
    }

    /**
     * Calcule le nombre d'heures supplémentaires pour un jour donné.
     *
     * @param date        la date du jour
     * @param hoursWorked le total d'heures travaillées
     * @return heures supplémentaires de ce jour
     */
    private double calculateOvertimeForDay(LocalDate date, double hoursWorked) {
        DayOfWeek dow = date.getDayOfWeek();
        if (dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY) {
            return hoursWorked; // week-end : toutes les heures sont sup
        } else {
            return Math.max(0, hoursWorked - 7); // semaine : heures sup au-delà de 7h
        }
    }


    /**
     * Calcule le total d'heures supplémentaires pour un utilisateur
     * sur une période donnée.
     *
     * <p>Règles :
     * <ul>
     *     <li>Lundi à vendredi : seules les heures au-delà de 7h/jour sont considérées comme heures supplémentaires.</li>
     *     <li>Samedi et dimanche : toutes les heures travaillées sont considérées comme heures supplémentaires.</li>
     * </ul>
     * Les clock avec statut "Refuse" ou "Waiting" sont ignorés.</p>
     *
     * @param startDate date et heure de début de la période
     * @param endDate   date et heure de fin de la période
     * @param userId    identifiant de l'utilisateur
     * @return total d'heures supplémentaires
     */
    public double getOvertimeHoursForUser(LocalDateTime startDate, LocalDateTime endDate, String userId) {
        User user = getUserById(userId);
        List<Clock> validClocks = getValidClocksForUser(user, startDate, endDate);
        Map<LocalDate, List<Clock>> clocksByDay = groupClocksByDay(validClocks);

        double totalOvertime = 0.0;
        for (Map.Entry<LocalDate, List<Clock>> entry : clocksByDay.entrySet()) {
            double hoursWorked = calculateHoursWorked(entry.getValue());
            totalOvertime += calculateOvertimeForDay(entry.getKey(), hoursWorked);
        }

        return totalOvertime;
    }

    /**
     * Calcule le nombre de jours avec heures supplémentaires pour un utilisateur
     * sur une période donnée.
     *
     * <p>Règles :
     * <ul>
     *     <li>Lundi à vendredi : un jour compte comme ayant des heures sup si l'utilisateur a travaillé plus de 7h.</li>
     *     <li>Samedi et dimanche : un jour compte comme ayant des heures sup dès qu'il y a au moins une heure travaillée.</li>
     * </ul>
     * Les clock avec statut "Refuse" ou "Waiting" sont ignorés.</p>
     *
     * @param startDate date et heure de début de la période
     * @param endDate   date et heure de fin de la période
     * @param userId    identifiant de l'utilisateur
     * @return nombre de jours avec heures supplémentaires
     */
    public long getDaysWithOvertimeForUser(LocalDateTime startDate, LocalDateTime endDate, String userId) {
        User user = getUserById(userId);
        List<Clock> validClocks = getValidClocksForUser(user, startDate, endDate);
        Map<LocalDate, List<Clock>> clocksByDay = groupClocksByDay(validClocks);

        return clocksByDay.entrySet().stream()
                .filter(entry -> hasOvertimeOnDay(entry.getKey(), entry.getValue()))
                .count();
    }

    private boolean hasOvertimeOnDay(LocalDate date, List<Clock> clocks) {
        double hoursWorked = calculateHoursWorked(clocks);
        DayOfWeek dow = date.getDayOfWeek();
        if (dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY) {
            return hoursWorked > 0; // Week-end : au moins 1h
        } else {
            return hoursWorked > 7; // Semaine : plus de 7h
        }
    }


    /**
     * Calcule le retard moyen (en minutes) pour un utilisateur sur une période donnée,
     * en excluant les week-ends.
     *
     * <p>Un retard est comptabilisé uniquement si l'utilisateur arrive après
     * l'heure prévue de début (09:00). Les clock avec statut "Refuse" ou "Waiting"
     * sont ignorés.</p>
     *
     * @param startDate date et heure de début de la période
     * @param endDate   date et heure de fin de la période
     * @param userId    identifiant de l'utilisateur
     * @return retard moyen en minutes, 0 si aucun retard
     */
    public double getAverageLatenessForUser(LocalDateTime startDate, LocalDateTime endDate, String userId) {
        User user = getUserById(userId);
        List<Clock> validClocks = getValidClocksForUser(user, startDate, endDate);

        List<Double> latenessMinutes = validClocks.stream()
                .filter(clock -> isWeekday(clock.getClockIn()))
                .filter(this::isLate)
                .map(this::calculateMinutesLate)
                .toList();

        return latenessMinutes.isEmpty() ? 0.0
                : latenessMinutes.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }

    /** Vérifie si une date est un jour de semaine (lundi à vendredi). */
    private boolean isWeekday(LocalDateTime dateTime) {
        DayOfWeek dow = dateTime.getDayOfWeek();
        return dow != DayOfWeek.SATURDAY && dow != DayOfWeek.SUNDAY;
    }

    /** Vérifie si l'utilisateur est en retard. */
    private boolean isLate(Clock clock) {
        LocalTime scheduledStart = LocalTime.of(9, 0);
        return clock.getClockIn().toLocalTime().isAfter(scheduledStart);
    }

    /** Calcule le retard en minutes par rapport à l'heure prévue de début. */
    private double calculateMinutesLate(Clock clock) {
        LocalTime scheduledStart = LocalTime.of(9, 0);
        return Duration.between(scheduledStart, clock.getClockIn().toLocalTime()).toMinutes();
    }

    /**
     * Calcule le total des minutes de retard pour un utilisateur sur une période donnée,
     * en excluant les week-ends.
     *
     * <p>Un retard est comptabilisé uniquement si l'utilisateur arrive après
     * l'heure prévue de début (09:00). Les clock avec statut "Refuse" ou "Waiting"
     * sont ignorés.</p>
     *
     * @param startDate date et heure de début de la période
     * @param endDate   date et heure de fin de la période
     * @param userId    identifiant de l'utilisateur
     * @return total des minutes de retard, 0 si aucun retard
     */
    public double getTotalLatenessMinutesForUser(LocalDateTime startDate, LocalDateTime endDate, String userId) {
        User user = getUserById(userId);
        List<Clock> validClocks = getValidClocksForUser(user, startDate, endDate);

        return validClocks.stream()
                .filter(clock -> isWeekday(clock.getClockIn()))
                .filter(this::isLate)
                .mapToDouble(this::calculateMinutesLate)
                .sum();
    }

    /**
     * Calcule le nombre de jours en retard pour un utilisateur sur une période donnée,
     * en excluant les week-ends.
     *
     * <p>Un jour est considéré en retard si l'utilisateur a enregistré son clock-in
     * après l'heure prévue de début (09:00). Les clock avec statut "Refuse" ou "Waiting"
     * sont ignorés.</p>
     *
     * @param startDate date et heure de début de la période
     * @param endDate   date et heure de fin de la période
     * @param userId    identifiant de l'utilisateur
     * @return nombre de jours en retard
     */
    public long getDaysLateForUser(LocalDateTime startDate, LocalDateTime endDate, String userId) {
        User user = getUserById(userId);
        List<Clock> validClocks = getValidClocksForUser(user, startDate, endDate);

        return validClocks.stream()
                .filter(clock -> isWeekday(clock.getClockIn()))
                .filter(this::isLate)
                .map(clock -> clock.getClockIn().toLocalDate())
                .distinct()
                .count();
    }

    /**
     * Calcule le taux de présence (%) d'un utilisateur sur une période donnée,
     * en excluant les week-ends.
     *
     * <p>Le taux de présence est défini comme le nombre de jours uniques
     * où l'utilisateur a enregistré un clock valide divisé par le nombre
     * total de jours de la période, multiplié par 100.</p>
     *
     * <p>Les clock avec statut "Refuse" ou "Waiting" sont ignorés.</p>
     *
     * @param startDate date et heure de début de la période
     * @param endDate   date et heure de fin de la période
     * @param userId    identifiant de l'utilisateur
     * @return taux de présence (%) de l'utilisateur
     */
    public double getPresenceRateForUser(LocalDateTime startDate, LocalDateTime endDate, String userId) {
        User user = getUserById(userId);
        List<Clock> validClocks = getValidClocksForUser(user, startDate, endDate);

        Set<LocalDate> uniqueWeekdays = validClocks.stream()
                .map(Clock::getClockIn)
                .filter(this::isWeekday)
                .map(LocalDateTime::toLocalDate)
                .collect(Collectors.toSet());

        long daysPresent = uniqueWeekdays.size();
        long totalDays = getTotalWeekdays(startDate.toLocalDate(), endDate.toLocalDate());

        return totalDays > 0 ? (double) daysPresent / totalDays * 100 : 0;
    }

    /** Calcule le nombre de jours de semaine entre deux dates inclusives. */
    private long getTotalWeekdays(LocalDate start, LocalDate end) {
        long weekdays = 0;
        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
            if (isWeekday(date.atStartOfDay())) {
                weekdays++;
            }
        }
        return weekdays;
    }

    /**
     * Calcule le nombre de jours d'absence d'un utilisateur sur une période donnée,
     * en excluant les week-ends.
     *
     * <p>Un jour est considéré comme absent si l'utilisateur n'a pas enregistré
     * de clock valide ce jour-là.</p>
     *
     * <p>Les clock avec statut "Refuse" ou "Waiting" sont ignorés.</p>
     *
     * @param startDate date et heure de début de la période
     * @param endDate   date et heure de fin de la période
     * @param userId    identifiant de l'utilisateur
     * @return nombre de jours d'absence
     */
    public long getDaysAbsentForUser(LocalDateTime startDate, LocalDateTime endDate, String userId) {
        User user = getUserById(userId);
        List<Clock> validClocks = getValidClocksForUser(user, startDate, endDate);

        Set<LocalDate> presentWeekdays = validClocks.stream()
                .map(Clock::getClockIn)
                .filter(this::isWeekday)
                .map(LocalDateTime::toLocalDate)
                .collect(Collectors.toSet());

        long totalWeekdays = getTotalWeekdays(startDate.toLocalDate(), endDate.toLocalDate());
        return totalWeekdays - presentWeekdays.size();
    }


    /**
     * Calcule le nombre de jours de présence d'un utilisateur sur une période donnée,
     * en excluant les week-ends.
     *
     * <p>Un jour est considéré comme présent si l'utilisateur a enregistré au moins
     * un clock valide ce jour-là.</p>
     *
     * <p>Les clocks avec statut "Refuse" ou "Waiting" sont ignorés.</p>
     *
     * @param startDate date et heure de début de la période
     * @param endDate   date et heure de fin de la période
     * @param userId    identifiant de l'utilisateur
     * @return nombre de jours de présence
     */
    public long getDaysPresentForUser(LocalDateTime startDate, LocalDateTime endDate, String userId) {
        User user = getUserById(userId);  // Méthode réutilisable pour récupérer l'utilisateur
        List<Clock> validClocks = getValidClocksForUser(user, startDate, endDate); // Méthode réutilisable pour filtrer clocks valides

        Set<LocalDate> presentWeekdays = validClocks.stream()
                .map(Clock::getClockIn)
                .filter(this::isWeekday) // Exclut les week-ends
                .map(LocalDateTime::toLocalDate)
                .collect(Collectors.toSet());

        return presentWeekdays.size();
    }

    /**
     * Calcule le nombre moyen d'heures travaillées par jour pour un utilisateur
     * sur une période donnée, en excluant les week-ends.
     *
     * <p>Seuls les clocks valides (statut différent de "Refuse" ou "Waiting") sont pris en compte.</p>
     *
     * @param startDate date et heure de début de la période
     * @param endDate   date et heure de fin de la période
     * @param userId    identifiant de l'utilisateur
     * @return moyenne d'heures travaillées par jour
     */
    public double getAverageHoursPerDay(LocalDateTime startDate, LocalDateTime endDate, String userId) {
        User user = getUserById(userId);
        List<Clock> validClocks = getValidClocksForUser(user, startDate, endDate);

        // Grouper les clocks par jour et exclure les week-ends
        Map<LocalDate, List<Clock>> clocksByWeekday = validClocks.stream()
                .filter(clock -> isWeekday(clock.getClockIn()))
                .collect(Collectors.groupingBy(clock -> clock.getClockIn().toLocalDate()));

        double totalHours = clocksByWeekday.values().stream()
                .mapToDouble(clocks -> clocks.stream()
                        .mapToDouble(clock -> Duration.between(
                                clock.getClockIn(),
                                clock.getClockOut() != null ? clock.getClockOut() : LocalDateTime.now()
                        ).toHours())
                        .sum())
                .sum();

        long totalDays = clocksByWeekday.keySet().size();

        return totalDays > 0 ? totalHours / totalDays : 0.0;
    }


    /**
     * Calcule le nombre total d'heures travaillées pour un utilisateur
     * sur une période donnée, en excluant les clocks refusés ou en attente.
     *
     * <p>Si une sortie (clock-out) est manquante, l'heure actuelle est utilisée.</p>
     *
     * @param startDate date et heure de début de la période
     * @param endDate   date et heure de fin de la période
     * @param userId    identifiant de l'utilisateur
     * @return nombre total d'heures travaillées (en décimal)
     */
    public double getTotalHours(LocalDateTime startDate, LocalDateTime endDate, String userId) {
        User user = getUserById(userId);
        List<Clock> validClocks = getValidClocksForUser(user, startDate, endDate);

        long totalMinutes = validClocks.stream()
                .mapToLong(clock -> Duration.between(
                        clock.getClockIn(),
                        clock.getClockOut() != null ? clock.getClockOut() : LocalDateTime.now()
                ).toMinutes())
                .sum();

        return totalMinutes / 60.0;
    }


    /**
     * Calcule le pourcentage de retards par jour ouvré pour un utilisateur donné
     * sur une période donnée.
     *
     * <p>Cette méthode récupère les horodatages valides d'un utilisateur, filtre
     * ceux correspondant à des jours ouvrés où l'utilisateur est en retard,
     * puis calcule le pourcentage de retards par jour sur la période.
     *
     * @param startDate la date de début de la période
     * @param endDate   la date de fin de la période
     * @param userId    l'identifiant de l'utilisateur
     * @return une map associant chaque date au pourcentage de retards ce jour-là
     *         (clé = LocalDate, valeur = pourcentage de retard)
     */
    public Map<LocalDate, Double> getLatenessPercentagePerDay(LocalDateTime startDate, LocalDateTime endDate, String userId) {
        User user = getUserById(userId);
        List<Clock> validClocks = getValidClocksForUser(user, startDate, endDate);

        // Comptage des jours où l'utilisateur est en retard
        Map<LocalDate, Long> latenessCountByDay = validClocks.stream()
                .filter(clock -> isWeekday(clock.getClockIn()))
                .filter(this::isLate)
                .collect(Collectors.groupingBy(
                        clock -> clock.getClockIn().toLocalDate(),
                        Collectors.counting()
                ));

        long totalWeekdays = getTotalWeekdays(startDate.toLocalDate(), endDate.toLocalDate());

        // Calcul du pourcentage de retard par jour
        return latenessCountByDay.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> calculateLatenessPercentage(entry.getValue(), totalWeekdays)
                ));
    }

    /**
     * Calcule le pourcentage de retard pour un jour donné.
     *
     * @param latenessCount le nombre de retards ce jour-là
     * @param totalWeekdays le nombre total de jours ouvrés dans la période
     * @return le pourcentage de retard pour ce jour
     */
    private double calculateLatenessPercentage(long latenessCount, long totalWeekdays) {
        return totalWeekdays > 0 ? (double) latenessCount / totalWeekdays * 100 : 0.0;
    }


    /**
     * Calcule, pour chaque équipe gérée par un manager, le pourcentage de jours ouvrés
     * où les membres de l'équipe ont travaillé moins de 7 heures sur la période donnée.
     *
     * <p>Les week-ends et les jours avec statut "Refuse" ou "Waiting" sont exclus du calcul.</p>
     *
     * @param startDate la date de début de la période à analyser
     * @param endDate   la date de fin de la période à analyser
     * @param managerId l'identifiant du manager dont on veut analyser les équipes
     * @return une map associant le nom de chaque équipe à son taux (%) de jours sous 7 heures
     */
    public Map<String, Double> getDaysWorkedLessThan7HoursPerTeam(LocalDateTime startDate, LocalDateTime endDate, String managerId) {
        Map<String, Double> underWorkRateByTeam = new HashMap<>();
        List<Team> teams = teamRepository.findByManagerId(managerId);

        long totalWeekdays = calculateWeekdays(startDate.toLocalDate(), endDate.toLocalDate());

        for (Team team : teams) {
            long totalUnderWorkedDays = 0;
            int memberCount = team.getMembers().size();

            for (User member : team.getMembers()) {
                List<Clock> validClocks = getValidClocksForUser(member, startDate, endDate);

                Map<LocalDate, List<Clock>> clocksByDay = validClocks.stream()
                        .filter(clock -> isWeekday(clock.getClockIn()))
                        .collect(Collectors.groupingBy(clock -> clock.getClockIn().toLocalDate()));

                for (List<Clock> dayClocks : clocksByDay.values()) {
                    double workedHours = calculateWorkedHoursPerDay(dayClocks);
                    if (workedHours < 7) {
                        totalUnderWorkedDays++;
                    }
                }
            }

            double rate = (totalWeekdays > 0 && memberCount > 0)
                    ? (double) totalUnderWorkedDays / (totalWeekdays * memberCount) * 100
                    : 0;

            underWorkRateByTeam.put(team.getName(), rate);
        }

        return underWorkRateByTeam;
    }

    /**
     * Calcule le nombre d'heures totales travaillées dans une journée donnée.
     *
     * @param clocks la liste des enregistrements de pointage pour une journée
     * @return le total d'heures travaillées pour ce jour
     */
    private double calculateWorkedHoursPerDay(List<Clock> clocks) {
        return clocks.stream()
                .mapToDouble(clock -> Duration.between(
                        clock.getClockIn(),
                        clock.getClockOut() != null ? clock.getClockOut() : LocalDateTime.now()
                ).toHours())
                .sum();
    }

    /**
     * Calcule le total d'heures travaillées par jour pour un utilisateur donné sur une période.
     * <p>
     * Les week-ends et les jours dont le statut est "Refuse" ou "Waiting" sont exclus.
     * Si le pointage de sortie (clockOut) est manquant, l'heure actuelle est utilisée par défaut.
     * </p>
     *
     * @param startDate la date de début de la période à analyser
     * @param endDate   la date de fin de la période à analyser
     * @param userId    l'identifiant de l'utilisateur
     * @return une map associant chaque date (jour ouvré) au total d'heures travaillées ce jour-là
     */
    public Map<LocalDate, Double> getTotalHoursPerDay(LocalDateTime startDate, LocalDateTime endDate, String userId) {
        User user = getUserById(userId);
        List<Clock> validClocks = getValidClocksForUser(user, startDate, endDate);

        // Regroupe les pointages par jour ouvré
        Map<LocalDate, List<Clock>> clocksByDay = validClocks.stream()
                .filter(clock -> isWeekday(clock.getClockIn()))
                .collect(Collectors.groupingBy(clock -> clock.getClockIn().toLocalDate()));

        // Calcule le total d'heures pour chaque jour
        Map<LocalDate, Double> totalHoursPerDay = new HashMap<>();
        for (Map.Entry<LocalDate, List<Clock>> entry : clocksByDay.entrySet()) {
            double workedHours = calculateWorkedHoursPerDay(entry.getValue());
            totalHoursPerDay.put(entry.getKey(), workedHours);
        }

        return totalHoursPerDay;
    }

    /**
     * Calcule le total d'heures travaillées par semaine pour un utilisateur donné sur une période.
     * <p>
     * Les week-ends et les jours dont le statut est "Refuse" ou "Waiting" sont exclus.
     * Si le pointage de sortie (clockOut) est manquant, l'heure actuelle est utilisée par défaut.
     * </p>
     *
     * @param startDate la date de début de la période
     * @param endDate   la date de fin de la période
     * @param userId    l'identifiant de l'utilisateur
     * @return une map associant chaque semaine (numéro ISO) au total d'heures travaillées
     */
    public Map<Integer, Double> getTotalHoursForWeek(LocalDateTime startDate, LocalDateTime endDate, String userId) {
        User user = getUserById(userId);
        List<Clock> validClocks = getValidClocksForUser(user, startDate, endDate);

        // Regroupe les heures travaillées par semaine ISO (lundi → dimanche)
        Map<Integer, List<Clock>> clocksByWeek = validClocks.stream()
                .filter(clock -> isWeekday(clock.getClockIn()))
                .collect(Collectors.groupingBy(clock -> clock.getClockIn()
                        .toLocalDate()
                        .get(ChronoField.ALIGNED_WEEK_OF_YEAR)));

        // Calcule le total d'heures pour chaque semaine
        Map<Integer, Double> totalHoursByWeek = new HashMap<>();
        for (Map.Entry<Integer, List<Clock>> entry : clocksByWeek.entrySet()) {
            double totalHours = calculateWorkedHoursPerDay(entry.getValue());
            totalHoursByWeek.put(entry.getKey(), totalHours);
        }

        return totalHoursByWeek;
    }

}

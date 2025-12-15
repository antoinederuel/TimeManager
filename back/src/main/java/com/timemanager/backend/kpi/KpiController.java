package com.timemanager.backend.kpi;

import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for managing Key Performance Indicators (KPIs).
 * Provides endpoints for retrieving various KPI metrics for users, teams, and time-based trends.
 */
@RestController
@RequestMapping("/api/kpi")
@CrossOrigin(origins = "*")
public class KpiController {

    private final KpiService kpiService;

    // Explicit constructor to initialize final kpiService (avoid Lombok dependency for IDE/tests)
    public KpiController(KpiService kpiService) {
        this.kpiService = kpiService;
    }

    /**
     * Retrieves the total hours worked per user within a specified period.
     *
     * @param period The period for which to calculate total hours.
     * @return A map of user IDs to total hours worked.
     */
    @GetMapping("/users/total-hours")
    public Map<String, Double> totalHoursPerUser(@RequestBody KpiRequestDTO period) {
        return kpiService.getTotalHoursPerUser(period.getStartDate(), period.getEndDate(), period.getTeamId());
    }

    /**
     * Retrieves the average hours worked per day per user within a specified period.
     *
     * @param period The period for which to calculate average hours per day.
     * @return A map of user IDs to average hours worked per day.
     */
    @GetMapping("/users/avg-hours-day")
    public Map<String, Double> avgHoursPerDayPerUser(@RequestBody KpiRequestDTO period) {
        return kpiService.getAverageWeekdayHoursPerUser(period.getStartDate(), period.getEndDate(), period.getTeamId());
    }

    /**
     * Retrieves the number of days present per user within a specified period.
     *
     * @param period The period for which to calculate days present.
     * @return A map of user IDs to the number of days present.
     */
    @GetMapping("/users/days-present")
    public Map<String, Long> daysPresentPerUser(@RequestBody KpiRequestDTO period) {
        return kpiService.getDaysPresentPerUser(period.getStartDate(), period.getEndDate(), period.getTeamId());
    }

    /**
     * Retrieves the number of days absent per user within a specified period.
     *
     * @param period The period for which to calculate days absent.
     * @return A map of user IDs to the number of days absent.
     */
    @GetMapping("/users/days-absent")
    public Map<String, Long> daysAbsentPerUser(@RequestBody KpiRequestDTO period) {
        return kpiService.getDaysAbsentPerUser(period.getStartDate(), period.getEndDate(), period.getTeamId());
    }

    /**
     * Retrieves the presence rate per user within a specified period.
     *
     * @param period The period for which to calculate the presence rate.
     * @return A map of user IDs to their presence rate as a percentage.
     */
    @GetMapping("/users/presence-rate")
    public Map<String, Double> presenceRatePerUser(@RequestBody KpiRequestDTO period) {
        return kpiService.getPresenceRatePerUser(period.getStartDate(), period.getEndDate(), period.getTeamId());
    }

    /**
     * Retrieves the number of days late per user within a specified period.
     *
     * @param period The period for which to calculate days late.
     * @return A map of user IDs to the number of days late.
     */
    @GetMapping("/users/days-late")
    public Map<String, Long> daysLatePerUser(@RequestBody KpiRequestDTO period) {
        return kpiService.getDaysLatePerUser(period.getStartDate(), period.getEndDate(), period.getTeamId());
    }

    /**
     * Retrieves the total lateness minutes per user within a specified period.
     *
     * @param period The period for which to calculate total lateness minutes.
     * @return A map of user IDs to total lateness minutes.
     */
    @GetMapping("/users/total-lateness")
    public Map<String, Double> totalLatenessMinutesPerUser(@RequestBody KpiRequestDTO period) {
        return kpiService.getTotalLatenessMinutesPerUser(period.getStartDate(), period.getEndDate(), period.getTeamId());
    }

    /**
     * Retrieves the average lateness minutes per user within a specified period.
     *
     * @param period The period for which to calculate average lateness minutes.
     * @return A map of user IDs to average lateness minutes.
     */
    @GetMapping("/users/avg-lateness")
    public Map<String, Double> avgLatenessPerUser(@RequestBody KpiRequestDTO period) {
        return kpiService.getAverageLatenessPerUser(period.getStartDate(), period.getEndDate(), period.getTeamId());
    }

    /**
     * Retrieves the number of days with overtime per user within a specified period.
     *
     * @param period The period for which to calculate days with overtime.
     * @return A map of user IDs to the number of days with overtime.
     */
    @GetMapping("/users/days-overtime")
    public Map<String, Long> daysWithOvertimePerUser(@RequestBody KpiRequestDTO period) {
        return kpiService.getDaysWithOvertimePerUser(period.getStartDate(), period.getEndDate(), period.getTeamId());
    }

    /**
     * Retrieves the total overtime hours per user within a specified period.
     *
     * @param period The period for which to calculate total overtime hours.
     * @return A map of user IDs to total overtime hours.
     */
    @GetMapping("/users/total-overtime")
    public Map<String, Double> overtimePerUser(@RequestBody KpiRequestDTO period) {
        return kpiService.getOvertimeHoursPerUser(period.getStartDate(), period.getEndDate(), period.getTeamId());
    }

    /**
     * Retrieves the overtime ratio per user within a specified period.
     *
     * @param period The period for which to calculate the overtime ratio.
     * @return A map of user IDs to their overtime ratio as a percentage.
     */
    @GetMapping("/users/overtime-ratio")
    public Map<String, Double> overtimeRatioPerUser(@RequestBody KpiRequestDTO period) {
        return kpiService.getOvertimeRatioPerUser(period.getStartDate(), period.getEndDate(), period.getTeamId());
    }

    /**
     * Retrieves the top users by hours worked within a specified period.
     *
     * @param period The period for which to identify top users.
     * @return A list of maps containing user IDs and their total hours worked.
     */
    @GetMapping("/users/top-hours")
    public List<Map<String, Object>> topUsersByHours(@RequestBody KpiRequestDTO period) {
        return kpiService.getTopUsersByHours(period.getStartDate(), period.getEndDate(), period.getTeamId(), 5);
    }

    /**
     * Retrieves the bottom users by hours worked within a specified period.
     *
     * @param period The period for which to identify bottom users.
     * @return A list of maps containing user IDs and their total hours worked.
     */
    @GetMapping("/users/bottom-hours")
    public List<Map<String, Object>> bottomUsersByHours(@RequestBody KpiRequestDTO period) {
        return kpiService.getBottomUsersByHours(period.getStartDate(), period.getEndDate(), period.getTeamId(), 5);
    }

    /**
     * Retrieves the top users by presence rate within a specified period.
     *
     * @param period The period for which to identify top users by presence.
     * @return A list of maps containing user IDs and their presence rates.
     */
    @GetMapping("/users/top-presence")
    public List<Map<String, Object>> topUsersByPresence(@RequestBody KpiRequestDTO period) {
        return kpiService.getTopUsersByPresence(period.getStartDate(), period.getEndDate(), period.getTeamId(), 5);
    }

    /**
     * Retrieves the bottom users by presence rate within a specified period.
     *
     * @param period The period for which to identify bottom users by presence.
     * @return A list of maps containing user IDs and their presence rates.
     */
    @GetMapping("/users/bottom-presence")
    public List<Map<String, Object>> bottomUsersByPresence(@RequestBody KpiRequestDTO period) {
        return kpiService.getBottomUsersByPresence(period.getStartDate(), period.getEndDate(), period.getTeamId(), 5);
    }

    /**
     * Retrieves the total hours worked per team within a specified period.
     *
     * @param period The period for which to calculate total hours per team.
     * @return A map of team IDs to total hours worked.
     */
    @GetMapping("/team/total-hours")
    public Map<String, Double> totalHoursPerTeam(@RequestBody KpiRequestDTO period) {
        return kpiService.getTotalHoursPerTeam(period.getStartDate(), period.getEndDate(), period.getUserId());
    }

    /**
     * Retrieves the average hours worked per team within a specified period.
     *
     * @param period The period for which to calculate average hours per team.
     * @return A map of team IDs to average hours worked.
     */
    @GetMapping("/team/avg-hours")
    public Map<String, Double> avgHoursPerTeam(@RequestBody KpiRequestDTO period) {
        return kpiService.getAverageHoursPerTeam(period.getStartDate(), period.getEndDate(), period.getUserId());
    }

    /**
     * Retrieves the presence rate per team within a specified period.
     *
     * @param period The period for which to calculate presence rate per team.
     * @return A map of team IDs to their presence rates as percentages.
     */
    @GetMapping("/team/presence-rate")
    public Map<String, Double> presenceRatePerTeam(@RequestBody KpiRequestDTO period) {
        return kpiService.getPresenceRatePerTeam(period.getStartDate(), period.getEndDate(), period.getUserId());
    }

    /**
     * Retrieves the average lateness minutes per team within a specified period.
     *
     * @param period The period for which to calculate average lateness minutes per team.
     * @return A map of team IDs to average lateness minutes.
     */
    @GetMapping("/team/avg-lateness")
    public Map<String, Double> avgLatenessPerTeam(@RequestBody KpiRequestDTO period) {
        return kpiService.getAvgLatenessPerTeam(period.getStartDate(), period.getEndDate(), period.getUserId());
    }

    /**
     * Retrieves the total overtime hours per team within a specified period.
     *
     * @param period The period for which to calculate total overtime hours per team.
     * @return A map of team IDs to total overtime hours.
     */
    @GetMapping("/team/total-overtime")
    public Map<String, Double> overtimePerTeam(@RequestBody KpiRequestDTO period) {
        return kpiService.getOvertimePerTeam(period.getStartDate(), period.getEndDate(), period.getUserId());
    }

    /**
     * Retrieves the number of days late per team within a specified period.
     *
     * @param period The period for which to calculate days late per team.
     * @return A map of team IDs to the number of days late.
     */
    @GetMapping("/team/late-days")
    public Map<String, Double> daysLatePerTeam(@RequestBody KpiRequestDTO period) {
        return kpiService.getDaysLatePerTeam(period.getStartDate(), period.getEndDate(), period.getUserId());
    }

    /**
     * Retrieves the top teams by hours worked within a specified period.
     *
     * @param period The period for which to identify top teams.
     * @return A list of maps containing team IDs and their total hours worked.
     */
    @GetMapping("/team/top-hours")
    public List<Map<String, Object>> topTeamsByHours(@RequestBody KpiRequestDTO period) {
        return kpiService.getTopTeamsByHours(period.getStartDate(), period.getEndDate(), period.getUserId(), 5);
    }

    /**
     * Retrieves the bottom teams by hours worked within a specified period.
     *
     * @param period The period for which to identify bottom teams.
     * @return A list of maps containing team IDs and their total hours worked.
     */
    @GetMapping("/team/bottom-hours")
    public List<Map<String, Object>> bottomTeamsByHours(@RequestBody KpiRequestDTO period) {
        return kpiService.getBottomTeamsByHours(period.getStartDate(), period.getEndDate(), period.getUserId(), 5);
    }

    /**
     * Retrieves the top teams by punctuality within a specified period.
     *
     * @param period The period for which to identify top teams by punctuality.
     * @return A list of maps containing team IDs and their punctuality rates.
     */
    @GetMapping("/team/top-punctuality")
    public List<Map<String, Object>> topTeamsByPunctuality(@RequestBody KpiRequestDTO period) {
        return kpiService.topTeamsByPunctuality(period.getStartDate(), period.getEndDate(), period.getUserId(), 5);
    }

    /**
     * Retrieves the bottom teams by punctuality within a specified period.
     *
     * @param period The period for which to identify bottom teams by punctuality.
     * @return A list of maps containing team IDs and their punctuality rates.
     */
    @GetMapping("/team/bottom-punctuality")
    public List<Map<String, Object>> bottomTeamsByPunctuality(@RequestBody KpiRequestDTO period) {
        return kpiService.bottomTeamsByPunctuality(period.getStartDate(), period.getEndDate(), period.getUserId(), 5);
    }


    /**
     * Retrieves the total hours worked per user within a specified period.
     *
     * @param period The period for which to calculate total hours.
     * @return A map of user IDs to total hours worked.
     */
    @GetMapping("/user/total-hours")
    public Double totalHours(@RequestBody KpiRequestDTO period) {
        return kpiService.getTotalHours(period.getStartDate(), period.getEndDate(), period.getUserId());
    }

    /**
     * Retrieves the average hours worked per day per user within a specified period.
     *
     * @param period The period for which to calculate average hours per day.
     * @return A map of user IDs to average hours worked per day.
     */
    @GetMapping("/user/avg-hours-day")
    public Double avgHoursPerDay(@RequestBody KpiRequestDTO period) {
        return kpiService.getAverageHoursPerDay(period.getStartDate(), period.getEndDate(), period.getUserId());
    }

    /**
     * Retrieves the number of days present per user within a specified period.
     *
     * @param period The period for which to calculate days present.
     * @return A map of user IDs to the number of days present.
     */
    @GetMapping("/user/days-present")
    public Long daysPresent(@RequestBody KpiRequestDTO period) {
        return kpiService.getDaysPresentForUser(period.getStartDate(), period.getEndDate(), period.getUserId());
    }

    /**
     * Retrieves the number of days absent per user within a specified period.
     *
     * @param period The period for which to calculate days absent.
     * @return A map of user IDs to the number of days absent.
     */
    @GetMapping("/user/days-absent")
    public Long daysAbsent(@RequestBody KpiRequestDTO period) {
        return kpiService.getDaysAbsentForUser(period.getStartDate(), period.getEndDate(), period.getUserId());
    }

    /**
     * Retrieves the presence rate per user within a specified period.
     *
     * @param period The period for which to calculate the presence rate.
     * @return A map of user IDs to their presence rate as a percentage.
     */
    @GetMapping("/user/presence-rate")
    public Double presenceRate(@RequestBody KpiRequestDTO period) {
        return kpiService.getPresenceRateForUser(period.getStartDate(), period.getEndDate(), period.getUserId());
    }

    /**
     * Retrieves the number of days late per user within a specified period.
     *
     * @param period The period for which to calculate days late.
     * @return A map of user IDs to the number of days late.
     */
    @GetMapping("/user/days-late")
    public Long daysLate(@RequestBody KpiRequestDTO period) {
        return kpiService.getDaysLateForUser(period.getStartDate(), period.getEndDate(), period.getUserId());
    }

    /**
     * Retrieves the total lateness minutes per user within a specified period.
     *
     * @param period The period for which to calculate total lateness minutes.
     * @return A map of user IDs to total lateness minutes.
     */
    @GetMapping("/user/total-lateness")
    public Double totalLatenessMinutes(@RequestBody KpiRequestDTO period) {
        return kpiService.getTotalLatenessMinutesForUser(period.getStartDate(), period.getEndDate(), period.getUserId());
    }

    /**
     * Retrieves the average lateness minutes per user within a specified period.
     *
     * @param period The period for which to calculate average lateness minutes.
     * @return A map of user IDs to average lateness minutes.
     */
    @GetMapping("/user/avg-lateness")
    public Double avgLateness(@RequestBody KpiRequestDTO period) {
        return kpiService.getAverageLatenessForUser(period.getStartDate(), period.getEndDate(), period.getUserId());
    }

    /**
     * Retrieves the number of days with overtime per user within a specified period.
     *
     * @param period The period for which to calculate days with overtime.
     * @return A map of user IDs to the number of days with overtime.
     */
    @GetMapping("/user/days-overtime")
    public Long daysWithOvertime(@RequestBody KpiRequestDTO period) {
        return kpiService.getDaysWithOvertimeForUser(period.getStartDate(), period.getEndDate(), period.getUserId());
    }

    /**
     * Retrieves the total overtime hours per user within a specified period.
     *
     * @param period The period for which to calculate total overtime hours.
     * @return A map of user IDs to total overtime hours.
     */
    @GetMapping("/user/total-overtime")
    public Double overtime(@RequestBody KpiRequestDTO period) {
        return kpiService.getOvertimeHoursForUser(period.getStartDate(), period.getEndDate(), period.getUserId());
    }

    /**
     * Retrieves the overtime ratio per user within a specified period.
     *
     * @param period The period for which to calculate the overtime ratio.
     * @return A map of user IDs to their overtime ratio as a percentage.
     */
    @GetMapping("/user/overtime-ratio")
    public Double overtimeRatio(@RequestBody KpiRequestDTO period) {
        return kpiService.getOvertimeRatioForUser(period.getStartDate(), period.getEndDate(), period.getUserId());
    }

    @GetMapping("/dashboard")
    public Map<String, Object> getDashboardData(@RequestBody KpiRequestDTO period) {
        Map<String, Object> data = new HashMap<>();
        data.put("totalHours", kpiService.getTotalHours(period.getStartDate(), period.getEndDate(), period.getUserId()));
        data.put("totalOvertime", kpiService.getOvertimeHoursForUser(period.getStartDate(), period.getEndDate(), period.getUserId()));
        data.put("avgHoursPerDay", kpiService.getAverageHoursPerDay(period.getStartDate(), period.getEndDate(), period.getUserId()));
        data.put("daysLate", kpiService.getDaysLateForUser(period.getStartDate(), period.getEndDate(), period.getUserId()));
        return data;
    }

    @GetMapping("/panel-manager/no-team")
    public Map<String, Object> getPanelManagerNoTeamData(@RequestBody KpiRequestDTO period) {
        Map<String, Object> data = new HashMap<>();
        data.put("daysLatePerTeam", kpiService.getDaysLatePerTeam(period.getStartDate(), period.getEndDate(), period.getUserId()));
        data.put("totalOvertimePerTeam", kpiService.getOvertimePerTeam(period.getStartDate(), period.getEndDate(), period.getUserId()));
        data.put("daysWorkedLessThan7Hours", kpiService.getDaysWorkedLessThan7HoursPerTeam(period.getStartDate(), period.getEndDate(), period.getUserId()));
        return data;
    }

    @GetMapping("/panel-manager/team")
    public Map<String, Object> getPanelManagerTeamData(@RequestBody KpiRequestDTO period) {
        Map<String, Object> data = new HashMap<>();
        data.put("totalHoursPerUser", kpiService.getTotalHoursPerUser(period.getStartDate(), period.getEndDate(), period.getTeamId()));
        data.put("presenceRatePerUser", kpiService.getPresenceRatePerUser(period.getStartDate(), period.getEndDate(), period.getTeamId()));
        data.put("daysLatePerUser", kpiService.getDaysLatePerUser(period.getStartDate(), period.getEndDate(), period.getTeamId()));
        data.put("bottomUsersByPresenceRate", kpiService.getBottomUsersByPresence(period.getStartDate(), period.getEndDate(), period.getTeamId(), 5));
        data.put("bottomUsersByHoursWorked", kpiService.getBottomUsersByHours(period.getStartDate(), period.getEndDate(), period.getTeamId(), 5));
        return data;
    }

    @GetMapping("/panel-user")
    public Map<String, Object> getPanelUserData(@RequestBody KpiRequestDTO period) {
        Map<String, Object> data = new HashMap<>();
        data.put("totalHoursMonth", kpiService.getTotalHours(period.getStartDate(), period.getEndDate(), period.getUserId()));
        data.put("totalHoursPerDay", kpiService.getTotalHoursPerDay(period.getStartDate(), period.getEndDate(), period.getUserId()));
        data.put("avgHoursPerDay", kpiService.getAverageHoursPerDay(period.getStartDate(), period.getEndDate(), period.getUserId()));

        // convert week map to a single numeric value (sum of week hours)
        Map<Integer, Double> weekMap = kpiService.getTotalHoursForWeek(period.getStartDate(), period.getEndDate(), period.getUserId());
        double totalWeekHours = 0.0;
        if (weekMap != null) {
            totalWeekHours = weekMap.values().stream().mapToDouble(Double::doubleValue).sum();
        }
        data.put("totalHoursWeek", totalWeekHours);

        data.put("overtimeRatio", kpiService.getOvertimeRatioForUser(period.getStartDate(), period.getEndDate(), period.getUserId()));
        data.put("totalOvertimeHours", kpiService.getOvertimeHoursForUser(period.getStartDate(), period.getEndDate(), period.getUserId()));
        data.put("avgLatenessMinutes", kpiService.getAverageLatenessForUser(period.getStartDate(), period.getEndDate(), period.getUserId()));

        // convert lateness percentage per day map into a single numeric value (take first or 0.0)
        Map<?, Double> latenessMap = kpiService.getLatenessPercentagePerDay(period.getStartDate(), period.getEndDate(), period.getUserId());
        double latenessValue = 0.0;
        if (latenessMap != null && !latenessMap.isEmpty()) {
            latenessValue = latenessMap.values().stream().findFirst().orElse(0.0);
        }
        data.put("latenessPercentagePerDay", latenessValue);
        return data;
    }

}

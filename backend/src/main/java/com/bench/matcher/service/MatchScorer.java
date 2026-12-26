package com.bench.matcher.service;

import java.time.LocalDate;

/** Pure arithmetic: skills 60 points, experience 20, availability 20. */
public final class MatchScorer {
    private MatchScorer() { }

    public static int score(int matchedSkills, int requiredSkills, int years, int minYears,
                            LocalDate availableFrom, LocalDate projectStart) {
        double skillPoints = 60.0 * matchedSkills / requiredSkills;
        double experiencePoints = minYears == 0 ? 20 : 20.0 * Math.min(years, minYears) / minYears;

        double availabilityPoints = 0;
        if (!availableFrom.isAfter(projectStart)) {
            availabilityPoints = 20;                       // free on time
        } else if (!availableFrom.isAfter(projectStart.plusDays(30))) {
            availabilityPoints = 10;                       // up to 30 days late
        }
        return (int) Math.round(skillPoints + experiencePoints + availabilityPoints);
    }
}
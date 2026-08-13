package com.placementcell.service;

import com.placementcell.entity.JobEligibility;
import com.placementcell.entity.Student;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import java.util.stream.Collectors;

/**
 * Reusable eligibility engine that evaluates a student against job eligibility criteria.
 * Returns a detailed EligibilityResult with a boolean status and specific failure reasons.
 */
@Component
public class EligibilityEngine {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EligibilityResult {
        private boolean eligible;
        @Builder.Default
        private List<String> reasons = new ArrayList<>();
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProgramSemesterEligibility {
        private String program;
        private List<Integer> semesters;
    }

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Evaluate whether a student meets the eligibility criteria for a job.
     */
    public EligibilityResult evaluate(Student student, JobEligibility criteria) {
        List<String> reasons = new ArrayList<>();

        if (criteria == null) {
            // No criteria defined — everyone is eligible
            return EligibilityResult.builder().eligible(true).build();
        }

        // 1. School check
        if (criteria.getEligibleSchools() != null && !criteria.getEligibleSchools().isBlank()) {
            Set<String> schools = parseCommaSeparated(criteria.getEligibleSchools());
            if (student.getSchool() == null || !schools.contains(student.getSchool().trim())) {
                reasons.add("School '" + student.getSchool() + "' is not in eligible schools: " + schools);
            }
        }

        // 2. Department check
        if (criteria.getEligibleDepartments() != null && !criteria.getEligibleDepartments().isBlank()) {
            Set<String> departments = parseCommaSeparated(criteria.getEligibleDepartments());
            if (student.getDepartment() == null || !departments.contains(student.getDepartment().trim())) {
                reasons.add("Department '" + student.getDepartment() + "' is not in eligible departments: " + departments);
            }
        }

        // 3. Branch check
        if (criteria.getEligibleBranches() != null && !criteria.getEligibleBranches().isBlank()) {
            Set<String> branches = parseCommaSeparated(criteria.getEligibleBranches());
            if (student.getBranch() == null || !branches.contains(student.getBranch().trim())) {
                reasons.add("Branch '" + student.getBranch() + "' is not in eligible branches: " + branches);
            }
        }

        // Program-specific Eligibility Check (Overrides separate Program & Semester checks)
        boolean skipIndependentProgramSemesterChecks = false;
        if (criteria.getProgramSpecificEligibility() != null && !criteria.getProgramSpecificEligibility().isBlank()) {
            try {
                List<ProgramSemesterEligibility> specificRules = objectMapper.readValue(
                        criteria.getProgramSpecificEligibility(),
                        new TypeReference<List<ProgramSemesterEligibility>>() {}
                );

                boolean specificMatch = false;
                for (ProgramSemesterEligibility rule : specificRules) {
                    if (rule.getProgram() != null && rule.getProgram().trim().equalsIgnoreCase(student.getProgram())) {
                        if (rule.getSemesters() == null || rule.getSemesters().isEmpty() ||
                            rule.getSemesters().contains(student.getCurrentSemester())) {
                            specificMatch = true;
                            break;
                        }
                    }
                }

                if (!specificMatch) {
                    reasons.add("Student program and semester do not match the specific eligibility rules.");
                }
                
                // If specific rules are provided, we skip the independent generic checks
                skipIndependentProgramSemesterChecks = true;

            } catch (Exception e) {
                reasons.add("Failed to parse program-specific eligibility rules.");
            }
        }

        if (!skipIndependentProgramSemesterChecks) {
            // 4. Program check
            if (criteria.getEligiblePrograms() != null && !criteria.getEligiblePrograms().isBlank()) {
                Set<String> programs = parseCommaSeparated(criteria.getEligiblePrograms());
                if (student.getProgram() == null || !programs.contains(student.getProgram().trim())) {
                    reasons.add("Program '" + student.getProgram() + "' is not in eligible programs: " + programs);
                }
            }

            // 5. Semester check
            if (criteria.getEligibleSemesters() != null && !criteria.getEligibleSemesters().isBlank()) {
                Set<Integer> semesters = parseCommaSeparated(criteria.getEligibleSemesters()).stream()
                        .map(s -> {
                            try { return Integer.parseInt(s.trim()); }
                            catch (NumberFormatException e) { return -1; }
                        })
                        .collect(Collectors.toSet());
                if (student.getCurrentSemester() == null || !semesters.contains(student.getCurrentSemester())) {
                    reasons.add("Semester " + student.getCurrentSemester() + " is not in eligible semesters: " + semesters);
                }
            }
        }

        // 6. Batch check
        if (criteria.getEligibleBatches() != null && !criteria.getEligibleBatches().isBlank()) {
            Set<String> batches = parseCommaSeparated(criteria.getEligibleBatches());
            if (student.getBatch() == null || !batches.contains(student.getBatch().trim())) {
                reasons.add("Batch '" + student.getBatch() + "' is not in eligible batches: " + batches);
            }
        }

        // 7. Graduation Year check
        if (criteria.getEligibleGraduationYear() != null) {
            if (student.getGraduationYear() == null || !student.getGraduationYear().equals(criteria.getEligibleGraduationYear())) {
                reasons.add("Graduation year " + student.getGraduationYear() + " does not match required year: " + criteria.getEligibleGraduationYear());
            }
        }

        // 8. CGPA check
        if (criteria.getMinCgpa() != null) {
            Double studentCgpa = student.getCurrentCgpa() != null ? student.getCurrentCgpa() :
                                  student.getOverallCgpa();
            if (studentCgpa == null || studentCgpa < criteria.getMinCgpa()) {
                reasons.add("Minimum CGPA required: " + criteria.getMinCgpa() + ". Student CGPA: " + studentCgpa);
            }
        }

        // 9. Percentage check
        if (criteria.getMinPercentage() != null) {
            if (student.getOverallPercentage() == null || student.getOverallPercentage() < criteria.getMinPercentage()) {
                reasons.add("Minimum percentage required: " + criteria.getMinPercentage() + "%. Student percentage: " + student.getOverallPercentage() + "%");
            }
        }

        // 10. Active backlogs check
        if (criteria.getMaxActiveBacklogs() != null) {
            int studentBacklogs = student.getActiveBacklogs() != null ? student.getActiveBacklogs() : 0;
            if (studentBacklogs > criteria.getMaxActiveBacklogs()) {
                reasons.add("Maximum active backlogs allowed: " + criteria.getMaxActiveBacklogs() + ". Student has: " + studentBacklogs);
            }
        }

        // 11. Total backlogs check
        if (criteria.getMaxTotalBacklogs() != null) {
            int studentTotalBacklogs = student.getTotalBacklogs() != null ? student.getTotalBacklogs() : 0;
            if (studentTotalBacklogs > criteria.getMaxTotalBacklogs()) {
                reasons.add("Maximum total backlogs allowed: " + criteria.getMaxTotalBacklogs() + ". Student has: " + studentTotalBacklogs);
            }
        }

        return EligibilityResult.builder()
                .eligible(reasons.isEmpty())
                .reasons(reasons)
                .build();
    }

    private Set<String> parseCommaSeparated(String value) {
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
    }
}

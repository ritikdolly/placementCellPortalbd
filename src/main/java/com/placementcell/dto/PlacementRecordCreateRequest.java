package com.placementcell.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlacementRecordCreateRequest {
    @NotNull(message = "Student ID is required")
    private Long studentId;

    @NotNull(message = "Company ID is required")
    private Long companyId;

    private Long jobId;
    private String jobRole;
    private String ctc;
    private String placementType;
    private String placementDate;
    private String joiningDate;
    private String location;
    private boolean isFinalOffer;
    private String remarks;
}

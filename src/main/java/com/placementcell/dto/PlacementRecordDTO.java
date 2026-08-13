package com.placementcell.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlacementRecordDTO {
    private Long id;
    private Long studentId;
    private String studentName;
    private String registrationNo;
    private String department;
    private String branch;
    private Long companyId;
    private String companyName;
    private Long jobId;
    private String jobRole;
    private String ctc;
    private String placementType;
    private String placementDate;
    private String joiningDate;
    private String location;
    private String offerStatus;
    private boolean isFinalOffer;
    private String remarks;
    private String createdAt;
}

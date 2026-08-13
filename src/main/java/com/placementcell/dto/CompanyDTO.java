package com.placementcell.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompanyDTO {
    private Long id;
    private String name;
    private String logoUrl;
    private String website;
    private String industry;
    private String description;
    private String headquarters;
    private String contactEmail;
    private String contactNumber;
    private Long jobCount;
    private Long hrCount;
}

package com.hirehub.hirehub.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminReportDTO {

    private long totalUsers;
    private long totalJobs;
    private long totalApplications;
    private long selected;
    private long rejected;

    public long getSelectedCount() {
        return selected;
    }

    public long getRejectedCount() {
        return rejected;
    }
}

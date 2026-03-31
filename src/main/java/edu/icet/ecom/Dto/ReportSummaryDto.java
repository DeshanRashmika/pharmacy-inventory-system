package edu.icet.ecom.Dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
public class ReportSummaryDto {
    private double totalRevenue;
    private double totalCost;
    private double totalProfit;
    private int totalSales;
}


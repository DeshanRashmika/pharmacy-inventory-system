package edu.icet.ecom.Dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
public class ReportRowDto {
    private LocalDate date;
    private String billNumber;
    private String medicine;
    private String category;
    private int qtySold;
    private double unitPrice;
    private double revenue;
    private double cost;
    private double profit;
}


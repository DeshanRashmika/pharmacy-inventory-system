package edu.icet.ecom.Dto;

import lombok.*;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
public class SalesDto {
    private int saleId;
    private String billNumber;
    private String patientName;
    private LocalDate saleDate;
    private String saleTime;
    private int itemCount;
    private double totalAmount;
    private String paymentMethod;
    private int userId;
}

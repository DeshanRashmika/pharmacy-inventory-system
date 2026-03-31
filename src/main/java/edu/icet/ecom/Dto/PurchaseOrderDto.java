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
public class PurchaseOrderDto {
    private String poNumber;
    private Integer supplierId;
    private String supplierName;
    private LocalDate orderDate;
    private double amount;
    private String status;
}


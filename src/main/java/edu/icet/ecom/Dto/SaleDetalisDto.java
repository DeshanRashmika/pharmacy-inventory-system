package edu.icet.ecom.Dto;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString

public class SaleDetalisDto {
    private int detailId;
    private int saleId;
    private int medicineId;
    private int quantitySold;
    private double unitPrice;
    private double subTotal;

}

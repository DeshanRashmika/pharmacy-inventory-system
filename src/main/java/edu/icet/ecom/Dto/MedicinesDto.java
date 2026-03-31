package edu.icet.ecom.Dto;

import lombok.*;

import java.sql.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class MedicinesDto {
    private int medicineId;
    private String name;
    private String brand;
    private String category;
    private Date expiryDate;
    private int quantity;
    private double unitPrice;
    private int supplierId;

    public MedicinesDto(int medicine_id, String name, String brand, String category, Date expiryDate, int quantity, double unitPrice) {
        this.medicineId = medicine_id;
        this.name = name;
        this.brand = brand;
        this.category = category;
        this.expiryDate = expiryDate;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }
}

package edu.icet.ecom.service;

import edu.icet.ecom.Dto.PurchaseOrderDto;
import edu.icet.ecom.Dto.SupplierDto;

import java.util.List;

public interface SupplierService {
    boolean addSupplier(SupplierDto supplierDto);
    boolean updateSupplier(SupplierDto supplierDto);
    boolean deleteSupplier(int supplierId);
    List<SupplierDto> getAllSuppliers();
    List<SupplierDto> searchSuppliers(String query);
    int getNextSupplierId();

    boolean addPurchaseOrder(PurchaseOrderDto purchaseOrderDto);
    List<PurchaseOrderDto> getAllPurchaseOrders();
    List<PurchaseOrderDto> getPurchaseOrdersByStatus(String status);
}

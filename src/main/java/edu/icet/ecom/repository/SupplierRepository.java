package edu.icet.ecom.repository;

import edu.icet.ecom.Dto.PurchaseOrderDto;
import edu.icet.ecom.Dto.SupplierDto;

import java.sql.SQLException;
import java.util.List;

public interface SupplierRepository {
    boolean addSupplier(SupplierDto supplierDto) throws SQLException;
    boolean updateSupplier(SupplierDto supplierDto) throws SQLException;
    boolean deleteSupplier(int supplierId) throws SQLException;
    List<SupplierDto> getAllSuppliers() throws SQLException;
    List<SupplierDto> searchSuppliers(String query) throws SQLException;
    int getNextSupplierId() throws SQLException;

    boolean addPurchaseOrder(PurchaseOrderDto purchaseOrderDto) throws SQLException;
    List<PurchaseOrderDto> getAllPurchaseOrders() throws SQLException;
    List<PurchaseOrderDto> getPurchaseOrdersByStatus(String status) throws SQLException;
}

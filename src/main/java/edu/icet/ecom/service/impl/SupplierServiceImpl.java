package edu.icet.ecom.service.impl;

import edu.icet.ecom.Dto.PurchaseOrderDto;
import edu.icet.ecom.Dto.SupplierDto;
import edu.icet.ecom.repository.SupplierRepository;
import edu.icet.ecom.repository.impl.SupplierRepositoryImpl;
import edu.icet.ecom.service.SupplierService;

import java.util.Collections;
import java.util.List;

public class SupplierServiceImpl implements SupplierService {

    private final SupplierRepository supplierRepository = new SupplierRepositoryImpl();

    @Override
    public boolean addSupplier(SupplierDto supplierDto) {
        try {
            return supplierRepository.addSupplier(supplierDto);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean updateSupplier(SupplierDto supplierDto) {
        try {
            return supplierRepository.updateSupplier(supplierDto);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deleteSupplier(int supplierId) {
        try {
            return supplierRepository.deleteSupplier(supplierId);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<SupplierDto> getAllSuppliers() {
        try {
            return supplierRepository.getAllSuppliers();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    @Override
    public List<SupplierDto> searchSuppliers(String query) {
        try {
            if (query == null || query.isBlank()) {
                return supplierRepository.getAllSuppliers();
            }
            return supplierRepository.searchSuppliers(query);
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    @Override
    public int getNextSupplierId() {
        try {
            return supplierRepository.getNextSupplierId();
        } catch (Exception e) {
            e.printStackTrace();
            return 1;
        }
    }

    @Override
    public boolean addPurchaseOrder(PurchaseOrderDto purchaseOrderDto) {
        try {
            return supplierRepository.addPurchaseOrder(purchaseOrderDto);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<PurchaseOrderDto> getAllPurchaseOrders() {
        try {
            return supplierRepository.getAllPurchaseOrders();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    @Override
    public List<PurchaseOrderDto> getPurchaseOrdersByStatus(String status) {
        try {
            if (status == null || status.isBlank() || "All".equalsIgnoreCase(status)) {
                return supplierRepository.getAllPurchaseOrders();
            }
            return supplierRepository.getPurchaseOrdersByStatus(status);
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }
}

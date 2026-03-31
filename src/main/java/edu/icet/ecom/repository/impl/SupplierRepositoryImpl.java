package edu.icet.ecom.repository.impl;

import edu.icet.ecom.Dto.PurchaseOrderDto;
import edu.icet.ecom.Dto.SupplierDto;
import edu.icet.ecom.db.DbConnection;
import edu.icet.ecom.repository.SupplierRepository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SupplierRepositoryImpl implements SupplierRepository {

    @Override
    public boolean addSupplier(SupplierDto supplierDto) throws SQLException {
        String sql = "INSERT INTO suppliers (supplier_id, supplier_name, contact_person, phone, email, address, status, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DbConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, supplierDto.getSupplierId());
            statement.setString(2, supplierDto.getSupplierName());
            statement.setString(3, supplierDto.getContactPerson());
            statement.setString(4, supplierDto.getPhone());
            statement.setString(5, supplierDto.getEmail());
            statement.setString(6, supplierDto.getAddress());
            statement.setString(7, supplierDto.getStatus());
            statement.setDate(8, supplierDto.getCreatedAt() == null ? Date.valueOf(java.time.LocalDate.now()) : Date.valueOf(supplierDto.getCreatedAt()));
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean updateSupplier(SupplierDto supplierDto) throws SQLException {
        String sql = "UPDATE suppliers SET supplier_name = ?, contact_person = ?, phone = ?, email = ?, address = ?, status = ? WHERE supplier_id = ?";
        try (Connection connection = DbConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, supplierDto.getSupplierName());
            statement.setString(2, supplierDto.getContactPerson());
            statement.setString(3, supplierDto.getPhone());
            statement.setString(4, supplierDto.getEmail());
            statement.setString(5, supplierDto.getAddress());
            statement.setString(6, supplierDto.getStatus());
            statement.setInt(7, supplierDto.getSupplierId());
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deleteSupplier(int supplierId) throws SQLException {
        String sql = "DELETE FROM suppliers WHERE supplier_id = ?";
        try (Connection connection = DbConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, supplierId);
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public List<SupplierDto> getAllSuppliers() throws SQLException {
        String sql = "SELECT supplier_id, supplier_name, contact_person, phone, email, address, status, created_at FROM suppliers ORDER BY supplier_id";
        try (Connection connection = DbConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return mapSuppliers(resultSet);
        }
    }

    @Override
    public List<SupplierDto> searchSuppliers(String query) throws SQLException {
        String sql = "SELECT supplier_id, supplier_name, contact_person, phone, email, address, status, created_at " +
                "FROM suppliers WHERE supplier_name LIKE ? OR contact_person LIKE ? OR phone LIKE ? OR email LIKE ? ORDER BY supplier_id";
        String pattern = "%" + query + "%";
        try (Connection connection = DbConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, pattern);
            statement.setString(2, pattern);
            statement.setString(3, pattern);
            statement.setString(4, pattern);
            try (ResultSet resultSet = statement.executeQuery()) {
                return mapSuppliers(resultSet);
            }
        }
    }

    @Override
    public int getNextSupplierId() throws SQLException {
        String sql = "SELECT COALESCE(MAX(supplier_id), 0) + 1 AS next_id FROM suppliers";
        try (Connection connection = DbConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getInt("next_id");
            }
            return 1;
        }
    }

    @Override
    public boolean addPurchaseOrder(PurchaseOrderDto purchaseOrderDto) throws SQLException {
        String sql = "INSERT INTO purchase_orders (po_number, supplier_id, order_date, amount, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DbConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, purchaseOrderDto.getPoNumber());
            if (purchaseOrderDto.getSupplierId() == null) {
                statement.setNull(2, java.sql.Types.INTEGER);
            } else {
                statement.setInt(2, purchaseOrderDto.getSupplierId());
            }
            statement.setDate(3, purchaseOrderDto.getOrderDate() == null ? Date.valueOf(java.time.LocalDate.now()) : Date.valueOf(purchaseOrderDto.getOrderDate()));
            statement.setDouble(4, purchaseOrderDto.getAmount());
            statement.setString(5, purchaseOrderDto.getStatus());
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public List<PurchaseOrderDto> getAllPurchaseOrders() throws SQLException {
        String sql = "SELECT po.po_number, po.supplier_id, po.order_date, po.amount, po.status, COALESCE(s.supplier_name, 'Unknown') AS supplier_name " +
                "FROM purchase_orders po LEFT JOIN suppliers s ON po.supplier_id = s.supplier_id ORDER BY po.order_date DESC, po.po_number DESC";
        try (Connection connection = DbConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return mapPurchaseOrders(resultSet);
        }
    }

    @Override
    public List<PurchaseOrderDto> getPurchaseOrdersByStatus(String status) throws SQLException {
        String sql = "SELECT po.po_number, po.supplier_id, po.order_date, po.amount, po.status, COALESCE(s.supplier_name, 'Unknown') AS supplier_name " +
                "FROM purchase_orders po LEFT JOIN suppliers s ON po.supplier_id = s.supplier_id WHERE po.status = ? ORDER BY po.order_date DESC, po.po_number DESC";
        try (Connection connection = DbConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            try (ResultSet resultSet = statement.executeQuery()) {
                return mapPurchaseOrders(resultSet);
            }
        }
    }

    private List<SupplierDto> mapSuppliers(ResultSet resultSet) throws SQLException {
        List<SupplierDto> suppliers = new ArrayList<>();
        while (resultSet.next()) {
            suppliers.add(new SupplierDto(
                    resultSet.getInt("supplier_id"),
                    resultSet.getString("supplier_name"),
                    resultSet.getString("contact_person"),
                    resultSet.getString("phone"),
                    resultSet.getString("email"),
                    resultSet.getString("address"),
                    resultSet.getString("status"),
                    resultSet.getDate("created_at") == null ? null : resultSet.getDate("created_at").toLocalDate()
            ));
        }
        return suppliers;
    }

    private List<PurchaseOrderDto> mapPurchaseOrders(ResultSet resultSet) throws SQLException {
        List<PurchaseOrderDto> purchaseOrders = new ArrayList<>();
        while (resultSet.next()) {
            int supplierId = resultSet.getInt("supplier_id");
            purchaseOrders.add(new PurchaseOrderDto(
                    resultSet.getString("po_number"),
                    resultSet.wasNull() ? null : supplierId,
                    resultSet.getString("supplier_name"),
                    resultSet.getDate("order_date").toLocalDate(),
                    resultSet.getDouble("amount"),
                    resultSet.getString("status")
            ));
        }
        return purchaseOrders;
    }
}

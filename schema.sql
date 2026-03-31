CREATE DATABASE IF NOT EXISTS pharmacy_inventory;
USE pharmacy_inventory;

CREATE TABLE IF NOT EXISTS medicines (
    medicine_id INT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    brand VARCHAR(150) NOT NULL,
    category VARCHAR(80) NOT NULL,
    expiry_date DATE NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL
);

CREATE TABLE IF NOT EXISTS suppliers (
    supplier_id INT PRIMARY KEY,
    supplier_name VARCHAR(150) NOT NULL,
    contact_person VARCHAR(150) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    email VARCHAR(150),
    address VARCHAR(255),
    status VARCHAR(20) NOT NULL DEFAULT 'Active',
    created_at DATE NOT NULL
);

CREATE TABLE IF NOT EXISTS sales (
    sale_id INT PRIMARY KEY,
    bill_number VARCHAR(40) NOT NULL UNIQUE,
    patient_name VARCHAR(150),
    sale_date DATE NOT NULL,
    sale_time VARCHAR(20) NOT NULL,
    item_count INT NOT NULL,
    total_amount DECIMAL(12,2) NOT NULL,
    payment_method VARCHAR(30) NOT NULL,
    user_id INT NOT NULL
);

CREATE TABLE IF NOT EXISTS sale_details (
    detail_id INT PRIMARY KEY,
    sale_id INT NOT NULL,
    medicine_id INT NOT NULL,
    quantity_sold INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    sub_total DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_sale_details_sale FOREIGN KEY (sale_id) REFERENCES sales(sale_id),
    CONSTRAINT fk_sale_details_medicine FOREIGN KEY (medicine_id) REFERENCES medicines(medicine_id)
);

CREATE TABLE IF NOT EXISTS purchase_orders (
    po_number VARCHAR(40) PRIMARY KEY,
    supplier_id INT NULL,
    order_date DATE NOT NULL,
    amount DECIMAL(12,2) NOT NULL DEFAULT 0,
    status VARCHAR(30) NOT NULL DEFAULT 'Pending',
    CONSTRAINT fk_purchase_orders_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id)
);

CREATE TABLE BILL_ITEMS (
    bill_item_id NUMBER PRIMARY KEY,
    bill_id NUMBER,
    product_id NUMBER,
    quantity NUMBER,
    amount NUMBER(10,2),
    FOREIGN KEY (bill_id) REFERENCES BILLS(bill_id),
    FOREIGN KEY (product_id) REFERENCES PRODUCTS(product_id)
);
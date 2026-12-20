ALTER SESSION SET CONTAINER = FREEPDB1;

GRANT UNLIMITED TABLESPACE TO ite_user;

CREATE TABLE ite_user.orders (
    id VARCHAR2(36) PRIMARY KEY,
    customer_id VARCHAR2(36),
    business_id VARCHAR2(36),
    tracking_id VARCHAR2(36),
    order_address_id VARCHAR2(36),
    price NUMBER(38, 2),
    order_status VARCHAR2(255),
    failure_messages VARCHAR2(500),
    version NUMBER(19) DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE,
    updated_at TIMESTAMP WITH TIME ZONE
);

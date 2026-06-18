package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CM_CASE_ORDER")
public class CaseOrder {

    @Id
    @Column(name = "ORDER_ID")
    private Long orderId;

    @Column(name = "ORDER_USER", nullable = false)
    private String orderUser;

    @Column(name = "ORDER_TASK_ID", nullable = false, length = 10)
    private String orderTaskId;

    @Column(name = "ORDER_FIELD", nullable = false, length = 20)
    private String orderField;

    @Column(name = "ASCE_DESCE", nullable = false, length = 1)
    private String asceDesce;

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getOrderUser() {
        return orderUser;
    }

    public void setOrderUser(String orderUser) {
        this.orderUser = orderUser;
    }

    public String getOrderTaskId() {
        return orderTaskId;
    }

    public void setOrderTaskId(String orderTaskId) {
        this.orderTaskId = orderTaskId;
    }

    public String getOrderField() {
        return orderField;
    }

    public void setOrderField(String orderField) {
        this.orderField = orderField;
    }

    public String getAsceDesce() {
        return asceDesce;
    }

    public void setAsceDesce(String asceDesce) {
        this.asceDesce = asceDesce;
    }
}

package com.returns.model;

public enum ReturnStatus {
    PENDING_REVIEW("待审核"),
    APPROVED("已批准"),
    REJECTED("已拒绝"),
    SHIPPED("退货中"),
    RECEIVED("已收货"),
    REFUNDED("已退款");
    
    private final String description;
    
    ReturnStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
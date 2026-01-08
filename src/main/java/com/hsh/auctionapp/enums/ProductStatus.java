package com.hsh.auctionapp.enums;

public enum ProductStatus {
    
	REGISTRATION("REGISTRATION"),
    
	BIDDING("BIDDING"),
    
	ENDED("ENDED"),
    
	SHIPPED("SHIPPED"),
	
	COMPLETED("COMPLETED"),
	
	DEACTIVATED("DEACTIVATED");
    
    private final String status;

    ProductStatus(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }
}
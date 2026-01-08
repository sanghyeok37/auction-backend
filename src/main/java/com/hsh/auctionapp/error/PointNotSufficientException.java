package com.hsh.auctionapp.error;

public class PointNotSufficientException extends RuntimeException{

	private static final long serialVersionUID = 1L;
	
	public PointNotSufficientException() {
		super();
	}
	
	public PointNotSufficientException(String message) {
		super(message);
	}

}

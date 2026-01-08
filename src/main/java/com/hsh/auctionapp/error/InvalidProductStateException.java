package com.hsh.auctionapp.error;

public class InvalidProductStateException extends RuntimeException{

	private static final long serialVersionUID = 1L;
	
	public InvalidProductStateException() {
		super();
	}
	
	public InvalidProductStateException(String message) {
		super(message);
	}
	
}

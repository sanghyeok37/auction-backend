package com.hsh.auctionapp.error;

public class InvalidOrderStateException extends RuntimeException{

	private static final long serialVersionUID = 1L;
	
	public InvalidOrderStateException() {
		super();
	}
	
	public InvalidOrderStateException(String message) {
		super(message);
	}
	
}

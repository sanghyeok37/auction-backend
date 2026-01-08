package com.hsh.auctionapp.error;

public class TargetNotfoundException extends RuntimeException{

	public TargetNotfoundException() {
		super();
	}

	public TargetNotfoundException(String message) {
		super(message);
	}
}

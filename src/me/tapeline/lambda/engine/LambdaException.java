package me.tapeline.lambda.engine;

public class LambdaException extends Exception {
	
	public final int pos;

	public LambdaException(String msg, int pos) {
		super(msg);
		this.pos = pos;
	}

}

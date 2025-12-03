package me.tapeline.lambda.engine;

public final class Token {
	
	public static final int LAMBDA = 0;
	public static final int DOT = 1;
	public static final int NAME = 2;
	public static final int LPAR = 3;
	public static final int RPAR = 4;
	public static final int INT = 5;
	
	public final int type;
	public final String lexeme;
	public final int pos;
	
	public Token(int type, String lexeme, int pos) {
		this.type = type;
		this.lexeme = lexeme;
		this.pos = pos;
	}
	
	public String toString() {
		return lexeme;
	}
	
	public static final String tokenTypeName(int type) {
		switch (type) {
		case LAMBDA: return "\\";
		case DOT: return ".";
		case NAME: return "name";
		case LPAR: return "(";
		case RPAR: return ")";
		case INT: return "int";
		default: return "unknown token type";
		}
	}
	
}

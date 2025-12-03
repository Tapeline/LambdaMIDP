package me.tapeline.lambda.engine;

import java.util.Vector;

public final class Lexer {
	
	private final String src;
	private int start = 0;
	private int pos = 0;
	private Vector tokens = new Vector();
	
	public Lexer(String src) {
		this.src = src;
	}
	
	public Token[] scan() throws LambdaException {
		while (!isAtEnd()) scanChar();
		Token[] tokens = new Token[this.tokens.size()];
		for (int i = 0; i < tokens.length; i++)
			tokens[i] = (Token) this.tokens.elementAt(i);
		return tokens;
	}
	
	private final boolean isAtEnd() {
		return pos >= src.length();
	}
	
	private final void addToken(int type) {
		tokens.addElement(new Token(type, src.substring(start, pos), start));
		start = pos;
	}

	private final void scanChar() throws LambdaException {
		char c = src.charAt(pos++);
		switch (c) {
		case '\\': case '\u03bb': addToken(Token.LAMBDA); break;
		case '(': addToken(Token.LPAR); break;
		case ')': addToken(Token.RPAR); break;
		case '.': addToken(Token.DOT); break;
		case '\n': case '\t': case ' ': start = pos; break;
		default:
			if (isId(c)) scanId();
			else if ('0' <= c && c <= '9') scanInt();
			else throw new LambdaException("Unexpected char: " + c, pos - 1);
		}
	}
	
	private final boolean isId(char c) {
		return 'a' <= c && c <= 'z' || 'A' <= c && c <= 'Z' || c == '_';
	}
	
	private final void scanInt() {
		while (!isAtEnd() && '0' <= src.charAt(pos) && src.charAt(pos) <= '9') pos++;
		addToken(Token.INT);
	}
	
	private final void scanId() {
		while (!isAtEnd() && isId(src.charAt(pos))) pos++;
		addToken(Token.NAME);
	}
	
}

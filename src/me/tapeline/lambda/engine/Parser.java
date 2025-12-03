package me.tapeline.lambda.engine;

import me.tapeline.lambda.engine.Node.VarNode;

public class Parser {

	private final Token[] tokens;
	private int pos = 0;

	public Parser(Token[] tokens) {
		this.tokens = tokens;
	}
	
	public Node parse() throws LambdaException {
		if (isAtEnd()) 
			throw new LambdaException("Unexpected end", tokens[tokens.length - 1].pos);
		Token lambda = match(Token.LAMBDA);
		if (lambda != null) {
			Token name = require(Token.NAME);
			require(Token.DOT);
			Node body = parse();
			return appOrAsIs(new Node.AbsNode(lambda, name.lexeme, body));
		}
		Token name = match(Token.NAME);
		if (name != null) {
			Node predef = predefMacro(name.lexeme);
			if (predef != null)
				return appOrAsIs(predef);
			else
				return appOrAsIs(new Node.VarNode(name, name.lexeme));
		}
		Token par = match(Token.LPAR);
		if (par != null) {
			Node node = parse();
			require(Token.RPAR);
			return appOrAsIs(node);
		} 
		Token num = match(Token.INT);
		if (num != null) {
			Node n = new Node.VarNode(num, "x");
			for (int i = 0; i < Integer.parseInt(num.lexeme); i++) 
				n = new Node.AppNode(num, new Node.VarNode(num, "f"), n);
			return new Node.AbsNode(num, "f", new Node.AbsNode(num, "x", n));
		}
		// or base case:
		throw new LambdaException("Unexpected '" + tokens[pos].toString() + "'", tokens[pos].pos);
	}
	
	private final Node appOrAsIs(Node node) {
		if (!isAtEnd()) {
			try {
				Node arg = parse();
				return new Node.AppNode(node.token, node, arg);
			} catch (LambdaException ignored) {
				return node;
			}
		}
		return node;
	}
	
	private final boolean isAtEnd() {
		return pos >= tokens.length;
	}
	
	private final Token match(int type) {
		if (isAtEnd()) return null;
		if (tokens[pos].type == type) return tokens[pos++];
		return null;
	}
	
	private final Token require(int type) throws LambdaException {
		Token token = match(type);
		if (token == null) {
			int pos = isAtEnd()? tokens[tokens.length - 1].pos + 1 : tokens[this.pos].pos;
			throw new LambdaException("Expected " + Token.tokenTypeName(type), pos);
		}
		return token;
	}
	
	private static final Node fromSrc(String src) {
		try {
			Lexer lexer = new Lexer(src);
			Parser parser = new Parser(lexer.scan());
			return parser.parse();
		} catch (LambdaException exc) {
			throw new RuntimeException(exc.toString());
		}
	}
	
	private final Node predefMacro(String name) {
		if (name.equals("SUCC")) {
			return fromSrc("\\n.\\f.\\x. f ((n f) x)");
		} else if (name.equals("PLUS")) {
			return fromSrc("\\m.\\n.m SUCC n");
		}
		return null;
	}
	
}

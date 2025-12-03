package me.tapeline.lambda.engine;

public class Node {
	
	public final Token token;
	
	public Node(Token token) {
		this.token = token;
	}

	public static class AbsNode extends Node {
		public final String arg;
		public final Node body;
		
		public AbsNode(Token token, String arg, Node body) {
			super(token);
			this.arg = arg;
			this.body = body;
		}
		
		public String toString() {
			return "Abs(" + arg + ", " + body.toString() + ")";
		}
	}
	
	public static class AppNode extends Node {
		public final Node callee;
		public final Node arg;
		
		public AppNode(Token token, Node callee, Node arg) {
			super(token);
			this.callee = callee;
			this.arg = arg;
		}
		
		public String toString() {
			return "App(" + callee.toString() + ", " + arg.toString() + ")";
		}
	}
	
	public static class VarNode extends Node {
		public final String name;
		
		public VarNode(Token token, String name) {
			super(token);
			this.name = name;
		}
		
		public String toString() {
			return "var " + name;
		}
	}
	
}

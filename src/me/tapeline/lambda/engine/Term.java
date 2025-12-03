package me.tapeline.lambda.engine;

import java.util.Vector;

public class Term {

	public final int pos;

	public Term(int pos) {
		this.pos = pos;
	}
	
	public String print(Vector ctx) {
		return "unknown";
	}
	
	public static final class Var extends Term {
		public final int id;
		public final int ctxLen;
		
		public Var(int pos, int id, int ctxLen) {
			super(pos);
			this.id = id;
			this.ctxLen = ctxLen;
		}
		
		public String print(Vector ctx) {
			if (ctx.size() != ctx.size())
				return "[bad index]";
			else if (id >= ctx.size())
				return "[var lookup error]";
			else
				return ctx.elementAt(ctx.size() - (1 + id)).toString();
		}
		
		public String toString() {
			return "Var(" + id + ", " + ctxLen + ")";
		}
	}
	
	public static final class Abs extends Term {
		public final String repr;
		public final Term body;
		
		public Abs(int pos, String repr, Term body) {
			super(pos);
			this.repr = repr;
			this.body = body;
		}
		
		public String print(Vector ctx) {
			Vector newCtx = pickFreshName(ctx, repr);
			System.out.println("Picked a new name " + newCtx);
			String name = newCtx.elementAt(newCtx.size() - 1).toString();
			return "(\u03bb" + name + ". " + body.print(newCtx) + ")"; 
		}
		
		public String toString() {
			return "Abs(" + repr + ", " + body.toString() + ")";
		}
	}
	
	public static final class App extends Term {
		public final Term callee;
		public final Term arg;
		
		public App(int pos, Term callee, Term arg) {
			super(pos);
			this.callee = callee;
			this.arg = arg;
		}
		
		public String print(Vector ctx) {
			return "(" + callee.print(ctx) + " " + arg.print(ctx) + ")";
		}
		
		public String toString() {
			return "App(" + callee.toString() + ", " + arg.toString() + ")";
		}
	}
	
	private static final Vector pickFreshName(Vector ctx, String repr) {
		int i = 0;
		System.out.println("Picking a new name for ctx=" + ctx + ", name=" + repr);
		while (i < ctx.size()) {
			if (ctx.elementAt(i).equals(repr)) {
				repr = repr + "'";
				i = 0;
				continue;
			}
			i++;
		}
		Vector newCtx = new Vector();
		for (i = 0; i < ctx.size(); i++) newCtx.addElement(ctx.elementAt(i));
		newCtx.addElement(repr);
		return newCtx;
	}
	
}

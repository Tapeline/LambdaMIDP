package me.tapeline.lambda.engine;

import java.util.Vector;

public class Compiler {

	public static Term compile(Node node) throws LambdaException {
		return compileTerm(new Vector(), node);
	}
	
	private static Term compileTerm(Vector ctx, Node node) throws LambdaException {
		if (node instanceof Node.AppNode) {
			return new Term.App(
					node.token.pos, 
					compileTerm(ctx, ((Node.AppNode) node).callee), 
					compileTerm(ctx, ((Node.AppNode) node).arg)
			);
		} else if (node instanceof Node.AbsNode) {
			Vector newCtx = new Vector();
			for (int i = 0; i < ctx.size(); i++) newCtx.addElement(ctx.elementAt(i));
			newCtx.addElement(((Node.AbsNode) node).arg);
			return new Term.Abs(
					node.token.pos, 
					((Node.AbsNode) node).arg, 
					compileTerm(newCtx, ((Node.AbsNode) node).body)
			);
		} else if (node instanceof Node.VarNode) {
			int nameId = -1;
			for (int i = ctx.size() - 1; i >= 0; i--) {
				if (ctx.elementAt(i).equals(((Node.VarNode) node).name)) {
					nameId = ctx.size() - i - 1;
					break;
				}
			}
			if (nameId == -1) 
				throw new LambdaException("Name " + ((Node.VarNode) node).name + " not defined", node.token.pos);
			return new Term.Var(node.token.pos, nameId, ctx.size());
		} else {
			throw new LambdaException("Unknown node " + node.toString(), node.token.pos);
		}
	}
	
}

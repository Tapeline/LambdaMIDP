package me.tapeline.lambda.engine;

import java.util.Vector;

public class Runner {
	
	private static final Term termShift(int d, Term term) {
		return termShiftWalk(0, d, term);
	}
	
	private static final Term termShiftWalk(int cutoff, int d, Term term) {
		if (term instanceof Term.Var) {
			if (((Term.Var) term).id >= cutoff) 
				return new Term.Var(term.pos, ((Term.Var) term).id + d, ((Term.Var) term).ctxLen + d);
			else
				return new Term.Var(term.pos, ((Term.Var) term).id, ((Term.Var) term).ctxLen + d);
		} else if (term instanceof Term.Abs) {
			return new Term.Abs(
					term.pos, 
					((Term.Abs) term).repr, 
					termShiftWalk(cutoff + 1, d, ((Term.Abs) term).body)
			);
		} else if (term instanceof Term.App) {
			return new Term.App(
					term.pos, 
					termShiftWalk(cutoff, d, ((Term.App) term).callee), 
					termShiftWalk(cutoff, d, ((Term.App) term).arg)
			);
		} else throw new RuntimeException("Unexpected term " + term.toString());
	}
	
	private static final Term termSubst(int var, Term subst, Term term) {
		return termSubstWalk(0, var, subst, term);
	}
	
	private static final Term termSubstWalk(int cutoff, int var, Term subst, Term term) {
		if (term instanceof Term.Var) {
			if (var + cutoff == ((Term.Var) term).id) 
				return termShift(cutoff, subst);
			else 
				return term;
		} else if (term instanceof Term.Abs) {
			return new Term.Abs(
					term.pos, 
					((Term.Abs) term).repr, 
					termSubstWalk(cutoff + 1, var, subst, ((Term.Abs) term).body)
			);
		} else if (term instanceof Term.App) {
			return new Term.App(
					term.pos, 
					termSubstWalk(cutoff, var, subst, ((Term.App) term).callee), 
					termSubstWalk(cutoff, var, subst, ((Term.App) term).arg)
			);
		} else throw new RuntimeException("Unexpected term " + term.toString());
	}
	
	private static final Term termSubstTop(Term subst, Term term) {
		return termShift(-1, termSubst(0, termShift(1, subst), term));
	}
	
	private static class NoRuleApplies extends Exception {}
	
	/*private static final Term evalApp(Vector ctx, Term term) throws NoRuleApplies {
		System.out.println("-- for " + term.toString());
		if (term instanceof Term.Abs) 
			return new Term.Abs(term.pos, ((Term.Abs) term).repr, evalApp(ctx, ((Term.Abs) term).body));
		if (!(term instanceof Term.App))
			throw new NoRuleApplies();
		Term.App app = (Term.App) term;
		if (app.callee instanceof Term.Abs && app.arg instanceof Term.Abs)
			return termSubstTop(app.arg, ((Term.Abs) app.callee).body);
		else if (app.callee instanceof Term.Abs)
			return new Term.App(term.pos, app.callee, evalApp(ctx, app.arg));
		else 
			return new Term.App(term.pos, evalApp(ctx, app.callee), app.arg);
	}*/
	
	private static final Term evalApp(Vector ctx, Term term) throws NoRuleApplies {
		System.out.println("-- for " + term.toString());
		if (term instanceof Term.Abs) 
			return new Term.Abs(term.pos, ((Term.Abs) term).repr, evalApp(ctx, ((Term.Abs) term).body));
		if (!(term instanceof Term.App))
			throw new NoRuleApplies();
		Term.App app = (Term.App) term;
		if (app.callee instanceof Term.Abs /*&& app.arg instanceof Term.Abs*/)
			return termSubstTop(app.arg, ((Term.Abs) app.callee).body);
		/*else if (app.callee instanceof Term.Abs)
			return new Term.App(term.pos, app.callee, evalApp(ctx, app.arg));
		else 
			return new Term.App(term.pos, evalApp(ctx, app.callee), app.arg);*/
		try {
			/*return new Term.App(term.pos, app.callee, evalApp(ctx, app.arg));*/
			return new Term.App(term.pos, evalApp(ctx, app.callee), app.arg);
		} catch (NoRuleApplies ignored) {
			return new Term.App(term.pos, app.callee, evalApp(ctx, app.arg));
		}
	}
	
	public static final Term reduce(Term term) {
		Vector ctx = new Vector();
		while (true) {
			try {
				System.out.println("Trying " + term.toString());
				term = evalApp(ctx, term);
			} catch (NoRuleApplies ignored) {
				System.out.println("Failed!");
				break;
			}
		}
		return term;
	}
	
	public static final Vector traceReduce(Term term) {
		Vector ctx = new Vector();
		Vector history = new Vector();
		history.addElement(term);
		while (true) {
			try {
				System.out.println("Trying " + term.toString());
				term = evalApp(ctx, term);
				history.addElement(term);
			} catch (NoRuleApplies ignored) {
				System.out.println("Failed!");
				break;
			}
		}
		return history;
	}
	
}

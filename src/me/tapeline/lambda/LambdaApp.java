package me.tapeline.lambda;

import java.util.Vector;

import javax.microedition.lcdui.Alert;
import javax.microedition.lcdui.AlertType;
import javax.microedition.lcdui.Command;
import javax.microedition.lcdui.CommandListener;
import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.Form;
import javax.microedition.lcdui.StringItem;
import javax.microedition.lcdui.TextBox;
import javax.microedition.lcdui.TextField;
import javax.microedition.midlet.MIDlet;
import javax.microedition.midlet.MIDletStateChangeException;

import me.tapeline.lambda.engine.Compiler;
import me.tapeline.lambda.engine.LambdaException;
import me.tapeline.lambda.engine.Lexer;
import me.tapeline.lambda.engine.Node;
import me.tapeline.lambda.engine.Parser;
import me.tapeline.lambda.engine.Runner;
import me.tapeline.lambda.engine.Term;
import me.tapeline.lambda.engine.Token;

public class LambdaApp extends MIDlet implements CommandListener {

	private Form resultForm;
	private TextBox codeBox;
	private Command runCommand;
	private Command backCommand;
	private Command insertAbsCommand;
	private Command exitCommand;
	
	public LambdaApp() {
		setupUI();
	}
	
	private void setupUI() {
		codeBox = new TextBox("Code", "SUCC 0", 5000, TextField.ANY);
		runCommand = new Command("Run", Command.OK, 1);
		codeBox.addCommand(runCommand);
		insertAbsCommand = new Command("Insert \u03bb", Command.ITEM, 1);
		codeBox.addCommand(insertAbsCommand);
		exitCommand = new Command("Exit", Command.EXIT, 1);
		codeBox.addCommand(exitCommand);
		codeBox.setCommandListener(this);
		resultForm = new Form("Reduction");
		backCommand = new Command("Back", Command.BACK, 1);
		resultForm.addCommand(backCommand);
		resultForm.setCommandListener(this);
	}

	protected void startApp() throws MIDletStateChangeException {
		Display.getDisplay(this).setCurrent(codeBox);
	}

	protected void destroyApp(boolean arg0) throws MIDletStateChangeException {}

	protected void pauseApp() {}
	
	public void commandAction(Command cmd, Displayable _) {
		if (cmd == runCommand) {
			try {
				Lexer lexer = new Lexer(codeBox.getString());
				Token[] tokens = lexer.scan();
				Parser parser = new Parser(tokens);
				Node node = parser.parse();
				Term term = Compiler.compile(node);
				Vector history = Runner.traceReduce(term);
				System.out.println(history);
				resultForm.deleteAll();
				resultForm.append(new StringItem("Initial", ((Term) history.elementAt(0)).print(new Vector())));
				if (history.size() > 2)
					for (int i = 1; i < history.size() - 1; i++)
						resultForm.append(
								new StringItem(
										"Step " + i, 
										"\u2192 " + ((Term) history.elementAt(i)).print(new Vector()) + "\n"
								)
						);
				resultForm.append(new StringItem("Final", ((Term) history.elementAt(history.size() - 1)).print(new Vector())));
				Display.getDisplay(this).setCurrent(resultForm);
			} catch (LambdaException exc) {
				Alert alert = new Alert("Reduction error at " + exc.pos, exc.getMessage(), null, AlertType.ERROR);
				Display.getDisplay(this).setCurrent(alert);
			}
		} else if (cmd == backCommand) {
			Display.getDisplay(this).setCurrent(codeBox);
		} else if (cmd == insertAbsCommand) {
			codeBox.insert("\u03bb.", codeBox.getCaretPosition());
		} else if (cmd == exitCommand) {
			try {
				destroyApp(true);
			} catch (MIDletStateChangeException e) {
				throw new RuntimeException(e.toString());
			}
			notifyDestroyed();
		}
	}

}

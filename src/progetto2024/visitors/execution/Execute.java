package progetto2024.visitors.execution;

import java.io.PrintWriter;

import progetto2024.environments.EnvironmentException;
import progetto2024.environments.GenEnvironment;
import progetto2024.parser.ast.Block;
import progetto2024.parser.ast.Exp;
import progetto2024.parser.ast.Stmt;
import progetto2024.parser.ast.StmtSeq;
import progetto2024.parser.ast.Variable;
import progetto2024.visitors.Visitor;

import static java.util.Objects.requireNonNull;

public class Execute implements Visitor<Value> {

	private final DynamicEnv env = new DynamicEnv();
	private final PrintWriter printWriter; // output stream used to print values

	public Execute() {
		printWriter = new PrintWriter(System.out, true);
	}

	public Execute(PrintWriter printWriter) {
		this.printWriter = requireNonNull(printWriter);
	}

	// dynamic semantics for programs; no value returned by the visitor

	@Override
	public Value visitMyLangProg(StmtSeq stmtSeq) {
		try {
			stmtSeq.accept(this);
			// possible runtime errors
			// EnvironmentException: undefined variable
		} catch (EnvironmentException e) {
			throw new InterpreterException(e);
		}
		return null;
	}

	// dynamic semantics for statements; no value returned by the visitor

	@Override
	public Value visitAssignStmt(Variable var, Exp exp) {
		env.update(var, exp.accept(this));
		return null;
	}

	@Override
	public Value visitPrintStmt(Exp exp) {
		printWriter.println(exp.accept(this));
		return null;
	}

	@Override
	public Value visitVarStmt(Variable var, Exp exp) {
		env.dec(var, exp.accept(this));
		return null;
	}

	@Override
	public Value visitIfStmt(Exp exp, Block thenBlock, Block elseBlock) {
		if (exp.accept(this).toBool())
			thenBlock.accept(this);
		else if (elseBlock != null)
			elseBlock.accept(this);
		return null;
	}

	@Override
	public Value visitForStmt(Variable var, Exp exp, Block block){
		final DictValue dictionary = exp.accept(this).toDict();
        env.enterScope();
        env.dec(var, new IntValue(0));
        for (var el : dictionary.dict().entrySet()) {
        	env.update(var, new PairValue(new IntValue(el.getKey()), el.getValue()));
            block.accept(this);
        }
        env.exitScope();
        return null;
	}

	@Override
	public Value visitBlock(StmtSeq stmtSeq) {
		env.enterScope();
		stmtSeq.accept(this);
		env.exitScope();
		return null;
	}

	// dynamic semantics for sequences of statements
	// no value returned by the visitor

	@Override
	public Value visitEmptyStmtSeq() {
		return null;
	}

	@Override
	public Value visitNonEmptyStmtSeq(Stmt first, StmtSeq rest) {
		first.accept(this);
		rest.accept(this);
		return null;
	}

	// dynamic semantics of expressions; a value is returned by the visitor

	@Override
	public IntValue visitAdd(Exp left, Exp right) {
		return new IntValue(left.accept(this).toInt() + right.accept(this).toInt());
	}

	@Override
	public IntValue visitIntLiteral(int value) {
		return new IntValue(value);
	}

	@Override
	public IntValue visitMul(Exp left, Exp right) {
		return new IntValue(left.accept(this).toInt() * right.accept(this).toInt());
	}

	@Override
	public IntValue visitDiv(Exp left, Exp right) {
		final int l = left.accept(this).toInt();
		final int r = right.accept(this).toInt();
		if(r == 0) throw new InterpreterException("Division by 0");
		return new IntValue(l / r);
	}
		

	@Override
	public IntValue visitSign(Exp exp) {
		return new IntValue(-exp.accept(this).toInt());
	}

	@Override
	public Value visitVariable(Variable var) {
		return env.lookup(var);
	}

	@Override
	public BoolValue visitNot(Exp exp) {
		return new BoolValue(!exp.accept(this).toBool());
	}

	@Override
	public BoolValue visitAnd(Exp left, Exp right) {
		return new BoolValue(left.accept(this).toBool() && right.accept(this).toBool());
	}

	@Override
	public BoolValue visitOr(Exp left, Exp right) {
		return new BoolValue(left.accept(this).toBool() || right.accept(this).toBool());
	}

	@Override
	public BoolValue visitBoolLiteral(boolean value) {
		return new BoolValue(value);
	}


	@Override
	public StringValue visitStringLiteral(String str) {
		return new StringValue(str);
	}


	/*
	 * '==' and '!=' compare values of any type through equals(); the other
	 * comparison operators require both operands to evaluate to integers
	 */

	@Override
	public BoolValue visitEq(Exp left, Exp right) {
		return new BoolValue(left.accept(this).equals(right.accept(this)));
	}

	@Override
	public BoolValue visitNeq(Exp left, Exp right) {
		return new BoolValue(!left.accept(this).equals(right.accept(this)));
	}

	@Override
	public BoolValue visitLt(Exp left, Exp right) {
		final int l = left.accept(this).toInt();
		return new BoolValue(l < right.accept(this).toInt());
	}

	@Override
	public BoolValue visitGt(Exp left, Exp right) {
		final int l = left.accept(this).toInt();
		return new BoolValue(l > right.accept(this).toInt());
	}

	@Override
	public BoolValue visitLeq(Exp left, Exp right) {
		final int l = left.accept(this).toInt();
		return new BoolValue(l <= right.accept(this).toInt());
	}

	@Override
	public BoolValue visitGeq(Exp left, Exp right) {
		final int l = left.accept(this).toInt();
		return new BoolValue(l >= right.accept(this).toInt());
	}

	@Override
	public PairValue visitPairLit(Exp left, Exp right) {
		return new PairValue(left.accept(this), right.accept(this));
	}

	@Override
	public Value visitFst(Exp exp) {
		return exp.accept(this).toPair().getFstVal();
	}

	@Override
	public Value visitSnd(Exp exp) {
		return exp.accept(this).toPair().getSndVal();
	}

	@Override
	public DictValue visitDictLit(Exp exp1, Exp exp2){
		final int key = exp1.accept(this).toInt();
		final Value value = exp2.accept(this);
		final DictValue dict = new DictValue();

		dict.add(key, value);
		return dict;
	}

	@Override
	public Value visitDictGet(Exp exp1, Exp exp2){
		final DictValue dict = exp1.accept(this).toDict();
		final int key = exp2.accept(this).toInt();
		return dict.get(key);
	}

	@Override
	public DictValue visitDictDelete(Exp exp1, Exp exp2){
		final DictValue dict = exp1.accept(this).toDict();
		final int key = exp2.accept(this).toInt();

		final DictValue newDict = new DictValue(dict);
		newDict.delete(key);
		return newDict;
	}

	@Override
	public DictValue visitDictUpdate(Exp exp1, Exp exp2, Exp exp3){
		final DictValue dict = exp1.accept(this).toDict();
		final int key = exp2.accept(this).toInt();
		final Value value = exp3.accept(this);

		final DictValue newDict = new DictValue(dict);
		newDict.add(key, value);
		return newDict;
	}

	@Override
	public BoolValue visitDictSearch(Exp exp1, Exp exp2){
		final DictValue dict = exp1.accept(this).toDict();
		final Value value = exp2.accept(this);
		return new BoolValue(dict.search(value));
	}

}


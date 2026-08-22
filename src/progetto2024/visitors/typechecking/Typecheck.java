package progetto2024.visitors.typechecking;

import static progetto2024.visitors.typechecking.AtomicType.*;

import progetto2024.environments.EnvironmentException;
import progetto2024.environments.GenEnvironment;
import progetto2024.parser.ast.Block;
import progetto2024.parser.ast.Exp;
import progetto2024.parser.ast.Stmt;
import progetto2024.parser.ast.StmtSeq;
import progetto2024.parser.ast.Variable;
import progetto2024.visitors.Visitor;
import progetto2024.visitors.typechecking.DictType;

public class Typecheck implements Visitor<Type> {

	private final StaticEnv env = new StaticEnv();

    // useful to typecheck binary operations where operands must have the same type 
	private void checkBinOp(Exp left, Exp right, Type type) {
		type.checkEqual(left.accept(this));
		type.checkEqual(right.accept(this));
	}

	// static semantics for programs; no value returned by the visitor

	@Override
	public Type visitMyLangProg(StmtSeq stmtSeq) {
		try {
			stmtSeq.accept(this);
		} catch (EnvironmentException e) { // undeclared variable
			throw new TypecheckerException(e);
		}
		return null;
	}

	// static semantics for statements; no value returned by the visitor

	@Override
	public Type visitAssignStmt(Variable var, Exp exp) {
		var found = env.lookup(var);
		found.checkEqual(exp.accept(this));
		return null;
	}

	@Override
	public Type visitPrintStmt(Exp exp) {
		exp.accept(this);
		return null;
	}

	@Override
	public Type visitVarStmt(Variable var, Exp exp) {
		env.dec(var, exp.accept(this));
		return null;
	}

	@Override
	public Type visitIfStmt(Exp exp, Block thenBlock, Block elseBlock) {
		BOOL.checkEqual(exp.accept(this));
		thenBlock.accept(this);
		if (elseBlock != null)
			elseBlock.accept(this);
		return null;
	}

	@Override
	public Type visitForStmt(Variable var, Exp exp, Block block){
		final DictType dict = exp.accept(this).toDict();
		env.enterScope();
		env.dec(var, new PairType(INT, dict.valueType()));
		//env.dec(var, dict);
		block.accept(this);
		env.exitScope();
		return null;
	}
	
	@Override
	public Type visitBlock(StmtSeq stmtSeq) {
		env.enterScope();
		stmtSeq.accept(this);
		env.exitScope();
		return null;
	}

	// static semantics for sequences of statements
	// no value returned by the visitor

	@Override
	public Type visitEmptyStmtSeq() {
		return null;
	}

	@Override
	public Type visitNonEmptyStmtSeq(Stmt first, StmtSeq rest) {
		first.accept(this);
		rest.accept(this);
		return null;
	}

	// static semantics of expressions; a type is returned by the visitor

	@Override
	public AtomicType visitAdd(Exp left, Exp right) {
		checkBinOp(left, right, INT);
		return INT;
	}

	@Override
	public AtomicType visitIntLiteral(int value) {
		return INT;
	}

	@Override
	public AtomicType visitMul(Exp left, Exp right) {
		checkBinOp(left, right, INT);
		return INT;
	}

	@Override 
	public AtomicType visitDiv(Exp left, Exp right){
		checkBinOp(left, right, INT);
		return INT;
	}

	@Override
	public AtomicType visitSign(Exp exp) {
		INT.checkEqual(exp.accept(this));
		return INT;
	}

	@Override
	public Type visitVariable(Variable var) {
		return env.lookup(var);
	}

	@Override
	public AtomicType visitNot(Exp exp) {
		BOOL.checkEqual(exp.accept(this));
		return BOOL;
	}

	@Override
	public AtomicType visitAnd(Exp left, Exp right) {
		checkBinOp(left, right, BOOL);
		return BOOL;
	}

	@Override
	public AtomicType visitOr(Exp left, Exp right) {
		checkBinOp(left, right, BOOL);
		return BOOL;
	}

	@Override
	public AtomicType visitBoolLiteral(boolean value) {
		return BOOL;
	}

	@Override
	public AtomicType visitStringLiteral(String str) {
		return STRING;
	}

	/*
	 * '==' and '!=' accept operands of any type, provided that the two operands have
	 * the same type; the other comparison operators are restricted to INT operands
	 */

	@Override
	public AtomicType visitEq(Exp left, Exp right) {
		left.accept(this).checkEqual(right.accept(this));
		return BOOL;
	}

	@Override
	public AtomicType visitNeq(Exp left, Exp right) {
		left.accept(this).checkEqual(right.accept(this));
		return BOOL;
	}

	@Override
	public AtomicType visitLt(Exp left, Exp right) {
		checkBinOp(left, right, INT);
		return BOOL;
	}

	@Override
	public AtomicType visitGt(Exp left, Exp right) {
		checkBinOp(left, right, INT);
		return BOOL;
	}

	@Override
	public AtomicType visitLeq(Exp left, Exp right) {
		checkBinOp(left, right, INT);
		return BOOL;
	}

	@Override
	public AtomicType visitGeq(Exp left, Exp right) {
		checkBinOp(left, right, INT);
		return BOOL;
	}

	@Override
	public PairType visitPairLit(Exp left, Exp right) {
		return new PairType(left.accept(this), right.accept(this));
	}

	@Override
	public Type visitFst(Exp exp) {
		return exp.accept(this).getFstPairType();
	}

	@Override
	public Type visitSnd(Exp exp) {
		return exp.accept(this).getSndPairType();
	}

	@Override
	public DictType visitDictLit(Exp exp1, Exp exp2){
		//exp1.accept(this).checkEqual(INT);
		INT.checkEqual(exp1.accept(this));
		return new DictType(exp2.accept(this));
	}

	@Override
	public Type visitDictGet(Exp exp1, Exp exp2){
		final DictType dict = exp1.accept(this).toDict();
		INT.checkEqual(exp2.accept(this));
		return dict.valueType();
	}	

	@Override
	public DictType visitDictDelete(Exp exp1, Exp exp2){
		final DictType dict = exp1.accept(this).toDict();
		INT.checkEqual(exp2.accept(this));
		return dict;
	}

	@Override
	public DictType visitDictUpdate(Exp exp1, Exp exp2, Exp exp3){
		final DictType dict = exp1.accept(this).toDict();
		INT.checkEqual(exp2.accept(this));
		//exp3.accept(this).checkEqual(dict.valueType());
		dict.valueType().checkEqual(exp3.accept(this));
		return dict;
	}

	@Override 
	public AtomicType visitDictSearch(Exp exp1, Exp exp2){
		final DictType dict = exp1.accept(this).toDict();
		dict.valueType().checkEqual(exp2.accept(this));
		return BOOL;
	}

}

package progetto2024.visitors;

import progetto2024.parser.ast.Block;
import progetto2024.parser.ast.Exp;
import progetto2024.parser.ast.Stmt;
import progetto2024.parser.ast.StmtSeq;
import progetto2024.parser.ast.Variable;

public interface Visitor<T> {
	T visitAdd(Exp left, Exp right);

	T visitAssignStmt(Variable var, Exp exp);

	T visitIntLiteral(int value);

	T visitEq(Exp left, Exp right);

	T visitNeq(Exp left, Exp right);

	T visitLt(Exp left, Exp right);

	T visitGt(Exp left, Exp right);

	T visitLeq(Exp left, Exp right);

	T visitGeq(Exp left, Exp right);

	T visitNonEmptyStmtSeq(Stmt first, StmtSeq rest);

	T visitMul(Exp left, Exp right);

	T visitDiv(Exp left, Exp right);

	T visitPrintStmt(Exp exp);

	T visitMyLangProg(StmtSeq stmtSeq);

	T visitSign(Exp exp);

	T visitVariable(Variable var); // only in this case more efficient then T visitVariable(String name)

	T visitEmptyStmtSeq();

	T visitVarStmt(Variable var, Exp exp);

	T visitNot(Exp exp);

	T visitAnd(Exp left, Exp right);

	T visitOr(Exp left, Exp right);

	T visitBoolLiteral(boolean value);

	T visitStringLiteral(String str);

	T visitIfStmt(Exp exp, Block thenBlock, Block elseBlock);

	T visitBlock(StmtSeq stmtSeq);

	T visitPairLit(Exp left, Exp right);

	T visitFst(Exp exp);

	T visitSnd(Exp exp);

	T visitDictLit(Exp exp1, Exp exp2);

	T visitDictGet(Exp exp1, Exp exp2);

	T visitDictDelete(Exp exp1, Exp exp2);

	T visitDictUpdate(Exp exp1, Exp exp2, Exp exp3);

	T visitForStmt(Variable var, Exp exp, Block block);

	T visitDictSearch(Exp exp1, Exp exp2);
}

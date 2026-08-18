package progetto2024.parser.ast;
import static java.util.Objects.requireNonNull;

import progetto2024.visitors.Visitor;


public class ForStmt implements Stmt{
    private final Variable var;
    private final Exp exp;
    private final Block block;

    public ForStmt(Variable var, Exp exp, Block block){
        this.var = requireNonNull(var);
        this.exp = requireNonNull(exp);
        this.block = requireNonNull(block);
    }

    @Override
	public <T> T accept(Visitor<T> visitor) {
		return visitor.visitForStmt(this.var, this.exp, this.block);
	}

    @Override
    public String toString(){
        return String.format("%s(%s,%s,%s)", this.getClass().getSimpleName(), this.var, this.exp, this.block);
    }
}
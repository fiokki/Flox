package progetto2024.parser.ast;

import static java.util.Objects.requireNonNull;

public abstract class TernaryOp implements Exp {
	protected final Exp exp1;
	protected final Exp exp2;
    protected final Exp exp3;


	protected TernaryOp(Exp exp1, Exp exp2, Exp exp3) {
		this.exp1 = requireNonNull(exp1);
		this.exp2 = requireNonNull(exp2);
        this.exp3 = requireNonNull(exp3);
	}

	@Override
	public String toString() {
		return String.format("%s(%s,%s,%s)", getClass().getSimpleName(), exp1, exp2, exp3);
	}

}
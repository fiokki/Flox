package progetto2024.parser.ast;

import progetto2024.parser.ast.TernaryOp;
import progetto2024.parser.ast.Exp;
import progetto2024.visitors.Visitor;

public class DictUpdate extends TernaryOp {

    public DictUpdate(Exp exp1, Exp exp2, Exp exp3) {
        super(exp1, exp2, exp3);
    }

    // @Override
    public <T> T accept(Visitor<T> visitor) {
        return visitor.visitDictUpdate(exp1, exp2, exp3);
    }
}
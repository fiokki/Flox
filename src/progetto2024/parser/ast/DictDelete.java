package progetto2024.parser.ast;

import progetto2024.parser.ast.BinaryOp;
import progetto2024.parser.ast.Exp;
import progetto2024.visitors.Visitor;

public class DictDelete extends BinaryOp{

    public DictDelete(Exp left, Exp right){
        super(left, right);
    }

    @Override
    public <T> T accept(Visitor<T> visitor){
        return visitor.visitDictDelete(left, right);
    }
}


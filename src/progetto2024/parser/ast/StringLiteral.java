package progetto2024.parser.ast;

import progetto2024.visitors.Visitor;

public class StringLiteral extends AtomicLiteral<String> {

	public StringLiteral(String str) {
		super(str);
	}
	
	@Override
	public <T> T accept(Visitor<T> visitor) {
		return visitor.visitStringLiteral(value);
	}
}

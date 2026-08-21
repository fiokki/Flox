package progetto2024.visitors.execution;

public class StringValue extends AtomicValue<String> {

	public StringValue(String value) {
		super(value);
	}

	@Override
	public String toString() {
		return value;
	}

}

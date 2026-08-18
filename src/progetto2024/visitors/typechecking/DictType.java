package progetto2024.visitors.typechecking;

import static java.util.Objects.requireNonNull;

public record DictType(Type valueType) implements Type {

	public static final String TYPE_NAME = "DICT";

	public DictType {
		requireNonNull(valueType);
	}

    //@Override
    public DictType toDict(){
        return this;
    }

	@Override
	public String toString() {
		return String.format("%s %s", valueType, TYPE_NAME);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj instanceof DictType other) {
			return valueType.equals(other.valueType);
		}
		return false;
	}
	
}
package progetto2024.visitors.execution;

public class MissingKey extends InterpreterException{
    public MissingKey(int key){
        super("Missing key "+key);
    }
}
package progetto2024.visitors.execution;
import static java.util.Objects.requireNonNull;

import java.util.TreeMap;

public class DictValue implements Value{
    private final TreeMap<Integer, Value> dict;

    public DictValue(){
        dict = new TreeMap<>();
    }

    public DictValue(DictValue OldDict){
        dict = new TreeMap<>(OldDict.dict);
    }

    public void add(Integer key, Value val){
        dict.put(requireNonNull(key), requireNonNull(val));
    }

    public void delete(Integer key) throws MissingKey{
        if(!dict.containsKey(key)){
            throw new MissingKey(key);
        }
        dict.remove(requireNonNull(key));
    }

    public Value get(Integer key) throws MissingKey{
        if(!dict.containsKey(key)){
            throw new MissingKey(key);
        }
        return dict.get(key);
    }

    public boolean search(Value val){
        return dict.containsValue(val);
    }

    @Override
    public DictValue toDict(){
        return this;
    }

    @Override
    public String toString(){
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for(Integer key : dict.keySet()){
            sb.append(key);
            sb.append(":");
            sb.append(dict.get(key));
            sb.append(",");
        }
        if(!dict.isEmpty()){
            sb.deleteCharAt(sb.length() - 1);
        }
        sb.append("]");
        return sb.toString();
    }

    @Override
    public int hashCode(){
        return dict.hashCode();
    }

    @Override
    public final boolean equals(Object obj){
        if(this == obj){
            return true;
        }
        if(obj instanceof DictValue dv){
            return dict.equals(dv.dict);
        }
        return false;
    }

    protected TreeMap<Integer, Value> dict() {
        return dict;
    }
}



package Components;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class Store {

    public ConcurrentHashMap<String, Value> map;

    public ConcurrentHashMap<String, List<String>> list;

    @Autowired
    public RespSerializer respSerializer;

    public Store() {
        map = new ConcurrentHashMap<>();
        list = new ConcurrentHashMap<>();
    }

    public Set<String> getKeys() {
        return map.keySet();
    }

    public String set(String key, String val) {
        try {
            Value value = new Value(
                    val,
                    LocalDateTime.now(),
                    LocalDateTime.MAX
            );

            map.put(key, value);

            return "+OK\r\n";

        } catch (Exception e) {
            return "$-1\r\n";
        }
    }

    public String set(String key, String val, int expiryMiliSeconds) {
        try {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime exp = now.plus(expiryMiliSeconds, ChronoUnit.MILLIS);
            Value value = new Value(
                    val,
                    now,
                    exp
            );

            map.put(key, value);

            return "+OK\r\n";

        } catch (Exception e) {
            return "$-1\r\n";
        }
    }

    public String get(String key) {
        try {
            LocalDateTime now = LocalDateTime.now();
            Value value = map.get(key);

            if (value == null) {
                return "$-1\r\n";
            }

            if(!value.expiry.isAfter(now)){
                map.remove(key);
                return "$-1\r\n";
            }

            return respSerializer.serializeBulkString(value.val);

        } catch (Exception e) {
            return "$-1\r\n";
        }
    }

    public int rpush(String key, String[] values){
        List<String> lst = list.computeIfAbsent(key, k -> new ArrayList<>());
        for(int i = 2; i < values.length; i++) {
            lst.add(values[i]);
        }
        return lst.size();
    }

    public String[] lrange(String key, int start, int end){
        List<String> lst = list.get(key);
        if(lst != null || start >= lst.size() || start > end) {
            return lst.toArray(new String[0]);
        }
        String[] res = new String[Math.min(lst.size(), end) - start];
        int idx = 0;
        for(int i = start; i < Math.min(lst.size(), end + 1); i++){
            res[idx] = lst.get(i);
            idx++;
        }
        return res;
    }
}

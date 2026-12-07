
package Components;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;

@Component
public class Store {

    public ConcurrentHashMap<String, Value> map;

    public ConcurrentHashMap<String, List<String>> list;

    public ConcurrentHashMap<String, BlockingQueue<Client>> queue;

    @Autowired
    public RespSerializer respSerializer;

    public Store() {
        map = new ConcurrentHashMap<>();
        list = new ConcurrentHashMap<>();
        queue = new ConcurrentHashMap<>();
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
        if(lst == null) {
            return new String[0];
        }
        if (start < 0) {
            start = lst.size() + start;
        }
        if (end < 0) {
            end = lst.size() + end;
        }
        start = Math.max(start, 0);
        end = Math.min(lst.size() - 1, end);
        if(start >= lst.size() || start > end) {
            return new String[0];
        }
        String[] res = new String[end - start + 1];
        int idx = 0;
        for(int i = start; i <= end; i++){
            res[idx] = lst.get(i);
            idx++;
        }
        return res;
    }

    public int lpush(String key, String[] values){
        List<String> lst = new ArrayList<>();
        for(int i = values.length - 1; i > 1; i--) {
            lst.add(values[i]);
        }
        if(list.containsKey(key)){
            List<String> l = new ArrayList<>();
            l.addAll(lst);
            l.addAll(list.get(key));
            list.replace(key, l);
        } else {
            list.put(key, lst);
        }
        return list.get(key).size();
    }

    public int llen(String key){
        if(list.containsKey(key)){
            return list.get(key).size();
        }
        return 0;
    }

    public String lpop(String key){
        if(!list.containsKey(key) || list.get(key).isEmpty()){
            return "";
        }
        List<String> l = list.get(key);
        String str = l.remove(0);
        list.replace(key, l);
        return str;
    }

    public String[] lpop(String key, int idx){
        if(!list.containsKey(key) || list.get(key).isEmpty()){
            return new String[0];
        }
        List<String> l = list.get(key);
        String[] str = new String[idx];
        for(int i = 0; i < idx; i++){
            str[i] = l.removeFirst();
        }
        list.replace(key, l);
        return str;
    }

    public String[] blpop(String key, Client client) throws InterruptedException {
        boolean b = queue.computeIfAbsent(key, k -> new LinkedBlockingQueue<>()).offer(client);
        String[] res = new String[2];
        res[0] = key;
        Client c = queue.get(key).poll();
        while(true){
            if(list.get(key) != null && c == client){
                res[1] = lpop(key);
                return res;
            } else {
                wait();
            }
        }
    }

}

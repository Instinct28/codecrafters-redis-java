package Components;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.lang.reflect.Array;
import java.util.Arrays;

@Component
public class CommandHandler {

    @Autowired
    public RespSerializer respSerializer;

    @Autowired
    public Store store;

    public String ping(String[] command){
        return "+PONG\r\n";
    }

    public String echo(String[] command){
        return respSerializer.serializeBulkString(command[1]);
    }

    public String set(String[] command){
        try {
            String key = command[1];
            String value = command[2];
            int pxFlag = Arrays.stream(command).toList().indexOf("PX");
            if(pxFlag > -1){
                int delta = Integer.parseInt(command[pxFlag + 1]);
                return store.set(key, value, delta);
            }else {
                return store.set(key, value);
            }
        }catch (Exception e){
            return "$-1\r\n";
        }
    }

    public String get(String[] command){
        try {
            String key = command[1];
            return store.get(key);
        }catch (Exception e){
            return "$-1\r\n";
        }
    }

    public String rpush(String[] command){
        String key = command[1];
        String[] values = command;
        return ":" + store.rpush(key, values) + "\r\n";
    }

    public String lrange(String[] command){
        String key = command[1];
        int start = Integer.parseInt(command[2]);
        int end = Integer.parseInt(command[3]);
        String[] result = store.lrange(key, start, end);
        StringBuilder respBody = new StringBuilder();
        respBody.append("*").append(result.length).append("\r\n");

        for (String value : result) {
            respBody.append("$")
                    .append(value.length())
                    .append("\r\n")
                    .append(value)
                    .append("\r\n");
        }

        return respBody.toString();
    }

    public String lpush(String[] command){
        String key = command[1];
        String[] values = command;
        return ":" + store.lpush(key, values) + "\r\n";
    }

    public String llen(String[] command){
        String key = command[1];
        return ":" + store.llen(key) + "\r\n";
    }

    public String lpop(String[] command){
        String key = command[1];
        int idx = Integer.parseInt(command[2]);
        String[] res = store.lpop(key, idx);
        if(res.length == 0){
            return "$-1\r\n";
        }
        StringBuilder strBuilder = new StringBuilder();
        strBuilder.append("*").append(res.length).append("\r\n");
        for(String s : res) {
             strBuilder.append("$").append(s.length()).append("\r\n").append(s).append("\r\n");
        }
        return strBuilder.toString();
    }

}

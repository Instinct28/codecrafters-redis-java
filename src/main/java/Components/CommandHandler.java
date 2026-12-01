package Components;

import org.springframework.stereotype.Component;

@Component
public class CommandHandler {
    public String ping(String[] command){
        return "+PONG\r\n";
    }

    public String echo(String[] command){
        int len = command[1].length();
        return "$" + len + "\r\n" + command[1] + "\r\n";
    }

    public String set(String[] command){
        return "";
    }
}

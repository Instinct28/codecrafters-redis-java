package Components;

import ch.qos.logback.core.status.OnErrorConsoleStatusListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;


@Component
public class RespSerializer {

    public void printWorking(){
        System.out.println("-----------------------------------------------------------");
    }

    public String returnString(){
        return "Hi";
    }

    public int getParts(char[] dataArr, int i, String[] subArray){
        int j = 0;
        while(i < dataArr.length && j < subArray.length){
            if(dataArr[i] == '$'){
                //bulk string
                i++;
                String partLenth = "";
                while ( i < dataArr.length && Character.isDigit(dataArr[i])){
                    partLenth += dataArr[i];
                    i++;
                }
                i += 2;
                String part = "";
                for(int k = 0; k < Integer.parseInt(partLenth); k++){
                    part += dataArr[i++];
                }
                i += 2;
                subArray[j++] = part;
            }
        }
        return i;
    }

    public List<String[]> deseralize(byte[] command){
        String data = new String(command, StandardCharsets.UTF_8);
        char[] dataArr = data.toCharArray();

        List<String[]> res = new ArrayList<>();

        int i = 0;
        while(i < dataArr.length){
            char curr = dataArr[i];
            if(curr == '\u0000')
                break;
            if(curr == '*'){
                //array
                String arrLen = "";
                i++;
                while(i < dataArr.length && Character.isDigit(dataArr[i])){
                    arrLen += dataArr[i++];
                }
                i+=2;
                if(dataArr[i] == '*') {
                     for(int j = 0; j < Integer.parseInt(arrLen); j++){
                         String nestedLen = "";
                         i++;
                         while(i < dataArr.length && Character.isDigit(dataArr[i])){
                             nestedLen += dataArr[i++];
                         }
                         i+= 2;
                         String[] subArray = new String[Integer.parseInt(nestedLen)];
                         i = getParts(dataArr, i, subArray);
                         res.add(subArray);
                     }
                }
                else {
                    String[] subArray = new String[Integer.parseInt(arrLen)];
                    i = getParts(dataArr, i, subArray);
                    res.add(subArray);
                }
            }
        }


        return res;

    }

    public String serializeBulkString(String s){
        return "$" + s.length() + "\r\n" + s + "\r\n";
    }

}

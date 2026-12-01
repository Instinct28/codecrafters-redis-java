
package Components;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Component
public class RespSerializer {

    public void printWorking() {
        System.out.println("-----------------------------------------------------------");
    }

    public String returnString() {
        return "Hi";
    }


    public int getParts(char[] dataArr, int i, String[] subArray) {

        int j = 0;

        while (i < dataArr.length && j < subArray.length) {

            if (dataArr[i] == '$') {

                // Bulk string
                i++;

                String partLength = "";

                while (i < dataArr.length && Character.isDigit(dataArr[i])) {
                    partLength += dataArr[i++];
                }

                i += 2; // Skip \r\n

                int length = Integer.parseInt(partLength);
                String part = "";

                for (int k = 0; k < length; k++) {
                    part += dataArr[i++];
                }

                i += 2; // Skip \r\n

                subArray[j++] = part;

            } else {
                i++; // Prevent infinite loop
            }
        }

        return i;
    }


    public List<String[]> deseralize(byte[] command) {

        String data = new String(command, StandardCharsets.UTF_8);
        char[] dataArr = data.toCharArray();

        List<String[]> res = new ArrayList<>();

        int i = 0;

        while (i < dataArr.length) {

            char curr = dataArr[i];

            if (curr == '*') {

                // Array
                String arrLen = "";

                i++;

                while (i < dataArr.length && Character.isDigit(dataArr[i])) {
                    arrLen += dataArr[i++];
                }

                i += 2; // Skip \r\n

                if (i < dataArr.length && dataArr[i] == '*') {

                    // Nested arrays
                    for (int j = 0; j < Integer.parseInt(arrLen); j++) {

                        String nestedLen = "";

                        i++;

                        while (i < dataArr.length && Character.isDigit(dataArr[i])) {
                            nestedLen += dataArr[i++];
                        }

                        i += 2; // Skip \r\n

                        String[] subArray = new String[Integer.parseInt(nestedLen)];

                        i = getParts(dataArr, i, subArray);

                        res.add(subArray);
                    }

                } else {

                    // Normal array
                    String[] subArray = new String[Integer.parseInt(arrLen)];

                    i = getParts(dataArr, i, subArray);

                    res.add(subArray);
                }
            } else {
                i++;
            }
        }

        return res;
    }
<<<<<<< HEAD
=======

    public String serializeBulkString(String s){
        return "$" + s.length() + "\r\n" + s + "\r\n";
    }

>>>>>>> 54e2e55238704c31a58261f6e0d1db9281004f9c
}

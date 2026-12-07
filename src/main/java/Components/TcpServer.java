package Components;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


@Component
public class TcpServer {
    @Autowired
    private  RespSerializer respSerializer;
    @Autowired
    private CommandHandler commandHandler;
    public void startServer(){
        ServerSocket serverSocket = null;
        Socket clientSocket = null;
        int port = 6379;
        try {
            serverSocket = new ServerSocket(port);
            // Since the tester restarts your program quite often, setting SO_REUSEADDR
            // ensures that we don't run into 'Address already in use' errors
            serverSocket.setReuseAddress(true);
            int id = 0;
            ExecutorService executor = Executors.newCachedThreadPool();
            // Wait for connection from client.

            while(true){
                clientSocket = serverSocket.accept();
                id++;
                Socket finalClientSocket = clientSocket;
                InputStream inputStream = clientSocket.getInputStream();
                OutputStream outputStream = clientSocket.getOutputStream();
                Client client = new Client(finalClientSocket, inputStream, outputStream, id);
                CompletableFuture.runAsync(() -> {
                    try {
                        handleClient(client);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }, executor);
            }

        } catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());
        }
    }

    public void handleClient(Client client) throws IOException {

            while(client.socket.isConnected()){
                byte[] buffer = null;
                buffer = new byte[client.socket.getReceiveBufferSize()];
                int bytesRead = client.inputStream.read(buffer);
                if(bytesRead > 0){
                    //byte parsing into string
                    List<String[]> commands = respSerializer.deseralize(buffer);
                    for(String[] command : commands){
                        handleCommand(command, client);
                    }
                }
            }

//            Scanner sc = new Scanner(client.inputStream);
//            while (sc.hasNextLine()) {
//                String str = sc.nextLine();
//                if (str.equalsIgnoreCase("ping")) {
//                    client.outputStream.write("+PONG\r\n".getBytes());
//                    client.outputStream.flush();
//                }
//                if (str.equalsIgnoreCase("echo")) {
//                    String responseHeader = sc.nextLine();
//                    String responseBody = sc.nextLine();
//                    String response = responseHeader + "\r\n" + responseBody + "\r\n";
//
//                    client.outputStream.write(response.getBytes());
//                    client.outputStream.flush();
//                }
//            }
    }

    private void handleCommand(String[] command, Client client) throws IOException {
        String res = "";
         switch (command[0]){
             case "PING":
                 res = commandHandler.ping(command);
                 break;

             case "ECHO":
                 res = commandHandler.echo(command);
                 break;
             case "SET":
                 res = commandHandler.set(command);
                 break;
             case "GET":
                 res = commandHandler.get(command);
                 break;
             case "RPUSH":
                 res = commandHandler.rpush(command);
                 break;
             case "LRANGE":
                 res = commandHandler.lrange(command);
                 break;
             case "LPUSH":
                 res = commandHandler.lpush(command);
                 break;
             case "LLEN":
                 res = commandHandler.llen(command);
                 break;
             case "LPOP":
                 res = commandHandler.lpop(command);
                 break;
             case "BLPOP":
                 res = commandHandler.blpop(command, client);
                 break;
         }
        if (res != null && !res.isEmpty()) {
            client.outputStream.write(res.getBytes(StandardCharsets.UTF_8));
            client.outputStream.flush();
        }
    }
}

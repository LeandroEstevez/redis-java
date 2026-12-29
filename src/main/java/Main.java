import executor.Executor;
import parser.RespParser;
import types.BulkString;
import types.SimpleString;
import utils.ByteArrayKey;
import utils.RespResult;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class Main {

  public static void main(String[] args){
    // You can use print statements as follows for debugging, they'll be visible when running tests.
    System.out.println("Logs from your program will appear here!");

    //  Uncomment the code below to pass the first stage
    ServerSocket serverSocket = null;
    Socket clientSocket = null;
    int port = 6379;
    try {
      serverSocket = new ServerSocket(port);
      // Since the tester restarts your program quite often, setting SO_REUSEADDR
      // ensures that we don't run into 'Address already in use' errors
      serverSocket.setReuseAddress(true);

      while (true) {
        // Wait for connection from client.
        clientSocket = serverSocket.accept();

        Socket finalClientSocket = clientSocket;
        Thread thread = new Thread(() -> {
            try {
                handleConnection(finalClientSocket);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });

        thread.start();
      }

    } catch (IOException e) {
      System.out.println("IOException: " + e.getMessage());
    } finally {
      try {
        if (clientSocket != null) {
          clientSocket.close();
        }
      } catch (IOException e) {
        System.out.println("IOException: " + e.getMessage());
      }
    }
  }

  public static void handleConnection(Socket clientSocket) throws IOException {
    OutputStream output = clientSocket.getOutputStream();
    InputStream input = clientSocket.getInputStream();
    RespParser parser = new RespParser();
    Executor executor = new Executor();
    boolean finishedParsing;

    byte[] buffer = new byte[1024];
    int bytesRead;

    while ((bytesRead = input.read(buffer)) != -1) {
      System.out.println("Parsing");
      finishedParsing = parser.parse(buffer, bytesRead);

      if (finishedParsing) {
        System.out.println("Finished Parsing");

        System.out.println("Executing Command");

        executor.setRespArray(parser.getRespArray());
        RespResult respResult = executor.execute();
        byte[] resultBytesArr = respResult.serialize();

        System.out.println("Command Finished");

        output.write(resultBytesArr);
        output.flush();
        parser = new RespParser();
      }
    }
  }
}

package ch.heigvd.commands;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.io.IOException;
import java.net.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Callable;

@Command(name = "client", description = "TCP Client")
public class Client implements Callable<Integer> {

    @Option(names = {"-H", "--host"}, defaultValue = "127.0.0.1", description = "IP address server")
    private String host;

    @Option(names = {"-p", "--port"}, defaultValue = "5000", description = "server TCP port")
    private int port;

    @Override
    public Integer call() {
        System.out.println("[Client] Connecting to " + host + ":" + port + "...");
        try (Socket socket = new Socket(host, port);
             Reader reader = new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8);
             BufferedReader in = new BufferedReader(reader);
             Writer writer = new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8);
             BufferedWriter out = new BufferedWriter(writer);
             Reader systemInReader = new InputStreamReader(System.in, StandardCharsets.UTF_8);
             BufferedReader bsir = new BufferedReader(systemInReader)
        ) {
            System.out.println("[Client] Connected to " + host + ":" + port);
            System.out.println();

            out.write("0 JOIN" + "\n");
            out.flush();
            String reply = in.readLine();
            if (reply == null) {
                System.out.println("The server closed the connection.");
                return 1;
            }
            if (!(reply.startsWith("UID "))) {
                System.out.println("Registration failed: " + reply);
                return 1;
            }
            String[] replyParts = reply.split(" ");
            int uid = Integer.parseInt(replyParts[1]);
            System.out.println("Registered with UID : " + uid);

            while (!socket.isClosed()) {
                System.out.print("> ");
                String userInput = bsir.readLine();
                if (userInput == null) break;
                userInput = userInput.trim();
                if (userInput.isEmpty()) continue;
                out.write(uid + " " + userInput.toUpperCase() + "\n");
                out.flush();
                reply = in.readLine();
                if (reply == null) {
                    System.out.println("The server closed the connection.");
                    break;
                }
                System.out.println(reply);
                if (reply.equals("BYE")) break;
            }


        } catch (ConnectException e) {
            System.out.println("Server not running. Cannot connect to " + host + ":" + port);
            return 1;
        } catch (IOException e) {
            System.out.println("Network error : " +e.getMessage());
            return 1;
        }



        return 0;
    }




}

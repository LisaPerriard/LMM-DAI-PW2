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

    /**
     * Creates Socket to connect the client with the server
     * @return 0 if success, 1 otherwise
     */
    @Override
    public Integer call() {
        System.out.println("[Client] Connecting to " + host + ":" + port + "...");
        try (Socket socket = new Socket(host, port);
             Reader reader = new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8);
             BufferedReader in = new BufferedReader(reader);
             Writer writer = new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8);
             BufferedWriter out = new BufferedWriter(writer);
             Reader systemInReader = new InputStreamReader(System.in, StandardCharsets.UTF_8); // input from the user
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
            help();

            while (!socket.isClosed()) {
                System.out.print("> ");
                String userInput = bsir.readLine(); // read message from the user

                if (userInput == null) break;
                userInput = userInput.trim();
                if (userInput.isEmpty()) continue;
                if(userInput.equalsIgnoreCase("HELP")) {
                    help();
                    continue;
                }

                out.write(uid + " " + userInput.toUpperCase() + "\n");
                out.flush();

                reply = in.readLine();
                if (reply == null) {
                    System.out.println("The server closed the connection.");
                    break;
                }
                System.out.println(describe(reply)); // display answer from the server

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

    /**
     * Turns an answer of the server into a sentence for the user.
     * @param reply The line received from the server.
     * @return Human-readable message.
     */
    private static String describe(String reply) {
        String[] parts = reply.split(" ");
         switch(parts[0]) {
            case "TOTAL" -> {
                if (parts.length < 2) return "Unexpected server reply: " + reply;
                return "Total: " + parts[1];
            }
            case "BYE" -> {return "Bye!";}
            case "ERROR" -> {
                if (parts.length < 3) return "Unexpected server reply: " + reply;
                String message;
                switch (parts[1]) {
                    case "-1" -> message = "Unknown command or invalid parameter. Type HELP to see the commands.";
                    case "-2" -> message = "Command sent at the wrong time (not registered or wrong UID).";
                    case "1"  -> message = "Division by zero is not allowed.";
                    case "2"  -> message = "This memory slot is empty.";
                    case "3"  -> message = "Square root of a negative number is not allowed.";
                    default   -> { return "Unexpected server reply: " + reply; }
                }
                return "Error: " + message + " (Total unchanged: " + parts[2] + ")";
            }
            default -> { return "Unexpected server reply: " + reply; }
        }

    }

    /**
     * Prints the help message (commands user can type).
     */
    private static void help() {
        System.out.println("Commands (not case-sensitive, [slot] is optional, default 0):");
        System.out.println("  ADD <x>            add x to the total");
        System.out.println("  SUB <x>            subtract x from the total");
        System.out.println("  MULT <x>           multiply the total by x");
        System.out.println("  DIV <x>            divide the total by x");
        System.out.println("  ADD|SUB|MULT|DIV REM [slot]   use the value stored in a memory slot instead of x");
        System.out.println("  SQR                square the total");
        System.out.println("  SRT                square root of the total");
        System.out.println("  MEM [slot]         store the total in a memory slot");
        System.out.println("  CNCL               set the total to 0");
        System.out.println("  RST                set the total to 0 and clear the memory");
        System.out.println("  HELP               show this help");
        System.out.println("  QUIT               leave the calculator");
    }



}

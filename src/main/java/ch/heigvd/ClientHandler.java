package ch.heigvd;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final ConcurrentHashMap<Integer, Operations> clients;
    private final AtomicInteger lastUid;

    public ClientHandler(Socket socket, ConcurrentHashMap<Integer, Operations> clients, AtomicInteger lastUid){
        this.socket = socket;
        this.clients = clients;
        this.lastUid = lastUid;
    }

    /**
     * Serves one client : reads each message, passes it to the Session,
     * and sends back the response, until the client quite or disconnects.
     */
    @Override
    public void run(){
        Session session = new Session(clients, lastUid);

        try(socket;
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            BufferedWriter out = new BufferedWriter(
                    new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
        ) {
            System.out.println("[Server] Client connected from "
                    + socket.getInetAddress().getHostAddress() + ":" + socket.getPort());
            while(true){
                String line = in.readLine();
                if(line == null) {
                    break;
                }
                String response = session.handle(line);
                System.out.println("[Server] " + line + " -> " + response);
                out.write(response + "\n");
                out.flush();

                if(response.equals("BYE")) break;
            }

        }catch (IOException e) {
            System.out.println("[Server] Error with a client: " + e.getMessage());
        }

        session.removeClient();
        System.out.println("[Server] Client disconnected");
    }
}

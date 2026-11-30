package ch.heigvd.commands;
import ch.heigvd.Operations;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import ch.heigvd.ClientHandler;

import java.net.*;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;


@Command(name = "server", description = "TCP server")
public class Server implements Callable<Integer> {

    @Option(names = {"-p", "--port"}, defaultValue = "5000", description = "Server TCP port")
    private int port;

    @Option(names = {"-t", "--threads"}, defaultValue = "5", description = "Thread pool size")
    private int threadPoolSize;


    /**
     * Opens a connection with a client, up to 5 clients at the same time
     * @return 0 if success, 1 otherwise
     */
    @Override
    public Integer call() {
        final ConcurrentHashMap<Integer, Operations> clients = new ConcurrentHashMap<>();
        final AtomicInteger lastUid = new AtomicInteger(0);

        try (ServerSocket serverSocket = new ServerSocket(port);
             ExecutorService executor = Executors.newFixedThreadPool(threadPoolSize);) {
            System.out.println("[Server] Listening on port "+ port + " with " +  threadPoolSize + " threads.");

            while(!serverSocket.isClosed()){
                Socket clientSocket = serverSocket.accept();
                executor.submit(new ClientHandler(clientSocket, clients, lastUid));

            }
        } catch (Exception e) {
            System.out.println("Server error: " + e.getMessage());
            return 1;
        }
        return 0;
    }


}

package ch.heigvd;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Callable;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

//
@Command(name = "server", description = "TCP server")
public class Server implements Callable<Integer> {

    @Option(names = {"-p", "--port"}, defaultValue = "5000", description = "server TCP port")
    private int port;

    @Option(names = {"-t", "--threads"}, defaultValue = "5", description = "Thread pool size")
    private int threadPoolSize;

    @Override
    public Integer call() {
        try (ServerSocket serverSocket = new ServerSocket(port);
             ExecutorService executor = Executors.newFixedThreadPool(threadPoolSize);) {

            while(!serverSocket.isClosed()){
                Socket clientSocket = serverSocket.accept();
                executor.submit(new ClientHandler(clientSocket));

            }
        } catch (Exception e) {
            System.out.println("Server error: " + e.getMessage());
            return 1;
        }
        return 0;
    }


    public static void main(String[] args){
        int exitCode = new CommandLine(new Server()).execute(args);
        System.exit(exitCode);
    }

}

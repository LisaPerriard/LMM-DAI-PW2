package ch.heigvd;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.util.concurrent.Callable;

// Comment
@Command(name = "server", description = "TCP server")
public class Server implements Callable<Integer> {

    @Option(names = {"-p", "--port"}, defaultValue = "5000", description = "server TCP port")
    private int port;

    @Option(names = {"-t", "--threads"}, defaultValue = "5", description = "Thread pool size")
    private int threadPoolSize;


    @Override
    public Integer call() {
        System.out.printf("Serveur lancé sur le port %d avec %d threads%n", port, threadPoolSize);
        // Démarrer le serveur TCP ici
        return 0;
    }

}

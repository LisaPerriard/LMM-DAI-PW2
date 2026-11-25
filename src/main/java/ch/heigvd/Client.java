package ch.heigvd;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.util.concurrent.Callable;

@Command(name = "client", description = "TCP Client")
public class Client implements Callable<Integer> {

    @Option(names = {"-h", "--host"}, defaultValue = "127.0.0.1", description = "IP address server")
    private String host;

    @Option(names = {"-p", "--port"}, defaultValue = "5000", description = "server TCP port")
    private int port;



    @Override
    public Integer call() {
        CommandLine.usage(this, System.out);
        return 0;
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new Client()).execute(args);
        System.exit(exitCode);
    }

}

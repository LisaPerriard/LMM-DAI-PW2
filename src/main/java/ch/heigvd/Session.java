package ch.heigvd;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class Session {
    public enum Command {JOIN, ADD, SUB, MULT, DIV, SQR, SRT, MEM, CNCL, RST, QUIT}

    // Concurrent map that is shared by all clients
    private final ConcurrentHashMap<Integer, Operations> clients;
    private final AtomicInteger lastUid;

    // Specific to this client only
    private int uid = 0; // uid = 0 means client not joined yet.
    private Operations calc = null; // This client's calculator.

    public Session(ConcurrentHashMap<Integer, Operations> clients, AtomicInteger lastUid) {
        this.clients = clients;
        this.lastUid = lastUid;
    }

    public String handle(String line) {
        Command command;
        int inputUid;
        String[] lineParts = line.split(" ");
        if (lineParts.length < 2) return error(-1);
        try {
            inputUid = Integer.parseInt(lineParts[0]);
        } catch (NumberFormatException e) {
            return error(-1);
        }
        try {
            command = Command.valueOf(lineParts[1]);
        } catch (IllegalArgumentException e) {
            return error(-1);
        }
        if (command != Command.JOIN && (this.uid == 0 || inputUid != this.uid)) return error(-2);
        if (command == Command.JOIN && this.uid != 0) { return error(-2); }
        String response = "";
        switch (command) {
            case JOIN -> {
                if (inputUid != 0 || lineParts.length > 2) return error(-1);
                this.uid = lastUid.incrementAndGet();
                calc = new Operations();
                clients.put(this.uid, this.calc);
                response =  "UID " + uid;
            }
            case ADD -> {
            }
            case SUB -> {
            }
            case MULT -> {
            }
            case DIV -> {
            }
            case SQR -> {
            }
            case SRT -> {
            }
            case MEM -> {
            }
            case CNCL -> {
            }
            case RST -> {
            }
            case QUIT -> {
            }
            default -> { response =  error(-1);}
        }
    return response;

    }

    /**
     * Helper to print ERROR messages
     *
     * @param code The error message code.
     * @return The ERROR message with the given code.
     */
    private String error(int code) {
        double total = (calc == null) ? 0.0 : calc.getTotal();
        return "ERROR " + code + " " + total;
    }

    /**
     * Helper to print TOTAL messages
     *
     * @return The TOTAL with this client's total.
     */
    private String total() {
        return "TOTAL " + calc.getTotal();
    }

}
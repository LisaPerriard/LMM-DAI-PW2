package ch.heigvd;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * The protocol logic for ONE client connection: turns each message received
 * into the response to send back.
 * Contains no networks code, just request-response logic.
 */
public class Session {
    public enum Command {JOIN, ADD, SUB, MULT, DIV, SQR, SRT, MEM, CNCL, RST, QUIT}

    // Concurrent map that is shared by all clients
    private final ConcurrentHashMap<Integer, Operations> clients;
    private final AtomicInteger lastUid;

    // Specific to this client only
    private int uid = 0; // uid = 0 means client not joined yet.
    private Operations calc = null; // This client's calculator.

    /**
     * Creates the session of a new connection. The client has not joined yet.
     *
     * @param clients the calculators of all connected clients, by UID (shared by all sessions)
     * @param lastUid the last UID given to a client (shared by all sessions)
     */
    public Session(ConcurrentHashMap<Integer, Operations> clients, AtomicInteger lastUid) {
        this.clients = clients;
        this.lastUid = lastUid;
    }

    /**
     * Parses one message from the client, executes it and returns the response.
     * (as defined in ProtocolSpecification.md)
     *
     * @param line The line to be handled (message received, without the final newline).
     * @return The server response :
     *          {@code UID <uid>}, {@code TOTAL <total>},
     *  *       {@code ERROR <code> <total>} or {@code BYE}
     */
    public String handle(String line) {
        Command command;
        int inputUid;
        double number;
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
            case ADD, SUB, MULT, DIV -> {
                if (lineParts.length != 3) return error(-1);
                try {
                    number = Double.parseDouble(lineParts[2]);
                } catch (NumberFormatException e) { return error(-1); }
                if (!Double.isFinite(number)) return error(-1);
                switch(command) {
                    case ADD -> calc.add(number);
                    case SUB -> calc.sub(number);
                    case MULT -> calc.mult(number);
                    case DIV -> { if(!calc.div(number)) return error(1);}
                }
                response = total();
            }
            case SQR, SRT, CNCL, RST, QUIT -> {
                if(lineParts.length != 2) return error(-1);
                switch(command) {
                    case SQR ->  calc.sqr();
                    case SRT -> { if(!calc.srt()) return error(3);}
                    case CNCL -> calc.cncl();
                    case RST -> calc.rst();
                    case QUIT -> { clients.remove(uid); return "BYE"; }
                }
                response = total();
            }

            case MEM -> {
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
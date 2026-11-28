package ch.heigvd;

import org.junit.jupiter.api.Test;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;


class SessionTest {

    // A new session, with its own empty server data for each test
    private Session newSession() {
        return new Session(new ConcurrentHashMap<>(), new AtomicInteger(0));
    }

    @Test
    void joinGivesTheFirstUid() {
        Session session = newSession();
        assertEquals( "UID 1", session.handle("0 JOIN"));
    }

    @Test
    void unknownCommandIsRefused() {
        Session session = newSession();
        assertEquals("ERROR -1 0.0", session.handle("0 HELLO"));
    }

    @Test
    void secondJoinRefused() {
        Session session = newSession();
        session.handle("0 JOIN");
        assertEquals("ERROR -2 0.0", session.handle("0 JOIN"));
    }

    @Test void commandBeforeJoin() {
        Session session = newSession();
        assertEquals("ERROR -2 0.0", session.handle("1 ADD 5"));
    }

    @Test void UIDnan() {
        Session session = newSession();
        assertEquals("ERROR -1 0.0", session.handle("abd ADD 5"));
    }

    @Test void lowerCaseCommand() {
        Session session = newSession();
        session.handle("0 JOIN");
        assertEquals("ERROR -1 0.0", session.handle("1 add 5"));
    }


 // Operations test without MEM & REM

    @Test void successfulAddition() {
        Session session = newSession();
        session.handle("0 JOIN");
        assertEquals("TOTAL 17.0", session.handle("1 ADD 17"));
    }

    @Test void divisionByZeroError() {
        Session session = newSession();
        session.handle("0 JOIN");
        session.handle("1 ADD 17");
        assertEquals("ERROR 1 17.0", session.handle("1 DIV 0"));
    }

    @Test void negativeSquareRootError() {
        Session session = newSession();
        session.handle("0 JOIN");
        session.handle("1 SUB 4");
        assertEquals("ERROR 3 -4.0", session.handle("1 SRT"));
    }

    @Test void missingNumberError() {
        Session session = newSession();
        session.handle("0 JOIN");
        assertEquals("ERROR -1 0.0", session.handle("1 ADD"));
    }

    @Test void extraNumberError() {
        Session session = newSession();
        session.handle("0 JOIN");
        assertEquals("ERROR -1 0.0", session.handle("1 SQR 3"));
    }

    @Test void valueNanError() {
        Session session = newSession();
        session.handle("0 JOIN");
        assertEquals("ERROR -1 0.0", session.handle("1 ADD abc"));
    }

    @Test void quitRemovesClientFromMap() {
        ConcurrentHashMap<Integer, Operations> clients = new ConcurrentHashMap<>();
        Session session = new Session(clients, new AtomicInteger(0));
        session.handle("0 JOIN");
        assertEquals("BYE", session.handle("1 QUIT"));
        assertTrue(clients.isEmpty());
    }


    //Memory tests (MEM / REM)

    @Test
    void storeAndRecallFromSlot() {
        Session session = newSession();
        session.handle("0 JOIN");
        session.handle("1 ADD 4");
        session.handle("1 MEM 3");
        session.handle("1 CNCL");
        assertEquals("TOTAL 4.0", session.handle("1 ADD REM 3"));
    }

    @Test
    void defaultSlotIsZero() {
        Session session = newSession();
        session.handle("0 JOIN");
        session.handle("1 ADD 5");
        session.handle("1 MEM");
        assertEquals("TOTAL 25.0", session.handle("1 MULT REM"));
    }

    @Test
    void memReplacesOldValue() {
        Session session = newSession();
        session.handle("0 JOIN");
        session.handle("1 ADD 6");
        session.handle("1 MEM 1");
        session.handle("1 ADD 1");
        session.handle("1 MEM 1");
        assertEquals("TOTAL 0.0", session.handle("1 SUB REM 1"));
    }


    @Test
    void emptySlotError() {
        Session session = newSession();
        session.handle("0 JOIN");
        session.handle("1 ADD 4");
        assertEquals("ERROR 2 4.0", session.handle("1 DIV REM 3"));
    }


    @Test
    void slotContainingZeroIsNotEmpty() {
        Session session = newSession();
        session.handle("0 JOIN");
        session.handle("1 MEM 2");
        session.handle("1 ADD 9");
        assertEquals("ERROR 1 9.0", session.handle("1 DIV REM 2"));
    }


    @Test
    void resetEmptiesMemory() {
        Session session = newSession();
        session.handle("0 JOIN");
        session.handle("1 ADD 2");
        session.handle("1 MEM");
        session.handle("1 RST");
        assertEquals("ERROR 2 0.0", session.handle("1 ADD REM"));
    }
    @Test
    void negativeSlotError() {
        Session session = newSession();
        session.handle("0 JOIN");
        assertEquals("ERROR -1 0.0", session.handle("1 MEM -5"));
    }


    @Test
    void slotNotANumberError() {
        Session session = newSession();
        session.handle("0 JOIN");
        assertEquals("ERROR -1 0.0", session.handle("1 MEM abc"));
        assertEquals("ERROR -1 0.0", session.handle("1 ADD REM abc"));
    }
    @Test
    void tooManyPartsAfterSlotError() {
        Session session = newSession();
        session.handle("0 JOIN");
        assertEquals("ERROR -1 0.0", session.handle("1 MEM 1 2"));
        assertEquals("ERROR -1 0.0", session.handle("1 ADD REM 1 2"));
    }


}

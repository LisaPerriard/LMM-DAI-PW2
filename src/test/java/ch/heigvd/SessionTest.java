package ch.heigvd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;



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





}

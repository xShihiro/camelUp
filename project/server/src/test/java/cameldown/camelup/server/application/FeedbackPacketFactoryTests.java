package cameldown.camelup.server.application;

import cameldown.camelup.interfacedefinition.game.v3.Packet;
import cameldown.camelup.interfacedefinition.game.v3.SuccessFeedback;
import cameldown.camelup.server.game.domain.DomainException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static cameldown.camelup.interfacedefinition.game.v3.Packet.Type.JOIN_LOBBY;
import static cameldown.camelup.interfacedefinition.game.v3.Packet.Type.SUCCESS_FEEDBACK;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FeedbackPacketFactoryTest {

    private FeedbackPacketFactory feedbackPacketFactory;

    @BeforeEach
    void setUp() {
        feedbackPacketFactory = new FeedbackPacketFactory();
    }

    @Test
    void success_createsSuccessPacket() {
        var request = JOIN_LOBBY;
        Packet packet = feedbackPacketFactory.success(request);

        assertEquals(SUCCESS_FEEDBACK, packet.getType());
        SuccessFeedback content = (SuccessFeedback) packet.getContent();
        assertTrue(content.getSuccess());
        assertEquals(request, content.getRequest().getType());
    }

    @Test
    void error_createsErrorPacket() {
        var request = JOIN_LOBBY;
        String error = "testError";
        Packet packet = feedbackPacketFactory.error(request, error);

        assertEquals(SUCCESS_FEEDBACK, packet.getType());
        SuccessFeedback content = (SuccessFeedback) packet.getContent();
        assertFalse(content.getSuccess());
        assertEquals(request, content.getRequest().getType());
        assertEquals(error, content.getError());
    }

    @Test
    void runWithFeedback_runsSuccessfully() {
        Runnable runnable = mock(Runnable.class);
        Packet.Type request = SUCCESS_FEEDBACK;

        Packet packet = feedbackPacketFactory.runWithFeedback(runnable, request);

        assertEquals(SUCCESS_FEEDBACK, packet.getType());
        SuccessFeedback content = (SuccessFeedback) packet.getContent();
        assertTrue(content.getSuccess());
        assertEquals(request, content.getRequest().getType());
        verify(runnable).run();
    }

    @Test
    void runWithFeedback_handlesDomainException() {
        Runnable runnable = mock(Runnable.class);
        Packet.Type request = SUCCESS_FEEDBACK;
        doThrow(new DomainException("testError")).when(runnable).run();

        Packet packet = feedbackPacketFactory.runWithFeedback(runnable, request);

        assertEquals(SUCCESS_FEEDBACK, packet.getType());
        SuccessFeedback content = (SuccessFeedback) packet.getContent();
        assertFalse(content.getSuccess());
        assertEquals(request, content.getRequest().getType());
        assertEquals("testError", content.getError());
        verify(runnable).run();
    }
}

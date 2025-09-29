package ru.netology;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.*;

class ChatServerTest {

    private ChatServer server;
    private ClientHandler mockClient1;
    private ClientHandler mockClient2;

    @BeforeEach
    void setUp() {
        server = new ChatServer(5555);
        mockClient1 = mock(ClientHandler.class);
        when(mockClient1.getUserName()).thenReturn("Alice");

        mockClient2 = mock(ClientHandler.class);
        when(mockClient2.getUserName()).thenReturn("Bob");

        server.getClients().add(mockClient1);
        server.getClients().add(mockClient2);
    }

    @Test
    void broadcast_sendsMessageToAllExceptSender() {
        server.broadcast("Hello", mockClient1);

        verify(mockClient2, times(1)).sendMessage(anyString());
        verify(mockClient1, never()).sendMessage(anyString());
    }

    @Test
    void removeClient_removesClientFromSet() {
        server.removeClient(mockClient1);
        Set<ClientHandler> clients = server.getClients();
        assertFalse(clients.contains(mockClient1));
        assertFalse(clients.contains(null));
    }

    @Test
    void broadcast_logsMessageToFile() throws Exception {
        ChatServer spyServer = spy(server);

        doNothing().when(spyServer).logToFile(anyString());

        spyServer.broadcast("TestMessage", mockClient1);

        verify(spyServer).logToFile(contains("TestMessage"));
    }
}
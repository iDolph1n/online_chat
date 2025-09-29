package ru.netology;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.PrintWriter;
import java.net.Socket;

import static org.mockito.Mockito.*;

class ClientHandlerTest {

    private ChatServer mockServer;
    private Socket mockSocket;

    @BeforeEach
    void setUp() throws Exception {
        mockServer = mock(ChatServer.class);
        mockSocket = mock(Socket.class);
    }

    @Test
    void run_shouldExitOnExitCommand() throws Exception {
        String input = "/exit\n";
        ByteArrayInputStream inputStream = new ByteArrayInputStream(input.getBytes());

        ClientHandler clientHandler = new ClientHandler(mockSocket, mockServer);
        clientHandler.setOut(mock(PrintWriter.class));

        // Подменяем InputStream сокета
        when(mockSocket.getInputStream()).thenReturn(inputStream);

        clientHandler.run();

        // Проверяем, что сервер вызвал removeClient
        verify(mockServer).removeClient(clientHandler);
    }
}
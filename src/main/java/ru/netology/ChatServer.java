package ru.netology;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.HashSet;
import java.util.Properties;
import java.util.Set;

@Slf4j
public class ChatServer {
    @Getter
    private final int port;
    @Getter
    private final Set<ClientHandler> clients = Collections.synchronizedSet(new HashSet<>());

    public ChatServer(int port) {
        this.port = port;
    }

    public void start() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            log.info("Сервер ожидает подключения на порту {}", port);

            while (true) {
                Socket socket = serverSocket.accept();
                ClientHandler clientHandler = new ClientHandler(socket, this);
                clients.add(clientHandler);
                new Thread(clientHandler).start();
            }
        } catch (IOException e) {
            log.error("Ошибка сервера: {}", e.getMessage());
        }
    }

    public void broadcast(String message, ClientHandler sender) {
        String timestampedMessage = "[" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) +
                "] " + sender.getUserName() + ": " + message;
        logToFile(timestampedMessage);

        clients.stream()
                .filter(client -> client != sender)
                .forEach(client -> client.sendMessage(timestampedMessage));
    }

    void logToFile(String message) {
        String logFile = "server_messages.log";
        try (FileWriter fw = new FileWriter(logFile, true);
             BufferedWriter bw = new BufferedWriter(fw)) {
            bw.write(message);
            bw.newLine();
        } catch (IOException e) {
            log.error("Ошибка записи в лог: {}", e.getMessage());
        }
    }

    public void removeClient(ClientHandler client) {
        clients.remove(client);
    }

    public static void main(String[] args) {
        int port = 5555; // порт по умолчанию
        Properties props = new Properties();
        try (FileReader reader = new FileReader("settings.txt")) {
            props.load(reader);
            port = Integer.parseInt(props.getProperty("port", "5555"));
        } catch (IOException e) {
            log.warn("Не удалось прочитать settings.txt, будет использован порт по умолчанию {}", port);
        }

        new ChatServer(port).start();
    }
}
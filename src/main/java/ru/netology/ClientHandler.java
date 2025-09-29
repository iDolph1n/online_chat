package ru.netology;

import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

@Slf4j
public class ClientHandler implements Runnable {
    @Getter
    private String userName;
    private final Socket socket;
    private final ChatServer server;
    @Setter
    @Getter
    private PrintWriter out;

    public ClientHandler(Socket socket, ChatServer server) {
        this.socket = socket;
        this.server = server;
    }

    @Override
    public void run() {
        try (
                InputStream input = socket.getInputStream();
                Scanner scanner = new Scanner(input);
        ) {
            out = new PrintWriter(socket.getOutputStream(), true);

            out.println("Введите имя:");
            userName = scanner.nextLine();
            log.info("Пользователь {} подключился", userName);

            out.println("Добро пожаловать в чат, " + userName + "! Введите /exit для выхода.");

            while (scanner.hasNextLine()) {
                String message = scanner.nextLine();
                if ("/exit".equalsIgnoreCase(message.trim())) break;
                server.broadcast(message, this);
            }
        } catch (IOException e) {
            log.error("Ошибка клиента {}: {}", userName, e.getMessage());
        } finally {
            server.removeClient(this);
            log.info("Пользователь {} отключился", userName);
            try {
                socket.close();
            } catch (IOException e) {
                log.error("Ошибка закрытия сокета: {}", e.getMessage());
            }
        }
    }

    public void sendMessage(String message) {
        if (out != null) {
            out.println(message);
        }
    }
}
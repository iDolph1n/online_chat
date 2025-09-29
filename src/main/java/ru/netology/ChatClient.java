package ru.netology;

import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.net.Socket;
import java.util.Properties;
import java.util.Scanner;

@Slf4j
public class ChatClient {
    private final String host;
    private final int port;

    public ChatClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    // Метод для нормального запуска
    public void start() {
        start(System.in, System.out);
    }

    // Метод для тестирования с произвольными потоками
    public void start(InputStream inputStream, PrintStream outputStream) {
        try (Socket socket = new Socket(host, port);
             Scanner scanner = new Scanner(inputStream);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            // Thread для чтения сообщений от сервера
            Thread readerThread = new Thread(() -> {
                try {
                    String line;
                    while ((line = in.readLine()) != null) {
                        outputStream.println(line);
                    }
                } catch (IOException e) {
                    log.info("Соединение с сервером закрыто.");
                }
            });
            readerThread.setDaemon(true);
            readerThread.start();

            // Основной поток — отправка сообщений на сервер
            while (scanner.hasNextLine()) {
                String message = scanner.nextLine();
                out.println(message);
                if ("/exit".equalsIgnoreCase(message.trim())) break;
            }
        } catch (IOException e) {
            log.error("Ошибка клиента: {}", e.getMessage());
        }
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

        new ChatClient("localhost", port).start();
    }
}
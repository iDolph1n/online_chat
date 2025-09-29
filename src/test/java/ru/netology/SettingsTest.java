package ru.netology;

import org.junit.jupiter.api.Test;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SettingsTest {

    @Test
    void readPortFromFile() throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("settings.txt"))) {
            writer.write("port=1234");
        }

        int port = 5555;
        try (var br = new java.io.BufferedReader(new java.io.FileReader("settings.txt"))) {
            port = Integer.parseInt(br.readLine().split("=")[1].trim());
        }

        assertEquals(1234, port);
    }
}
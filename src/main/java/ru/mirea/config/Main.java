package ru.mirea.config;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** CLI: UTF-8 stdin -> транслятор -> JSON-файл, указанный через --output. */
public final class Main {
    private static final String USAGE = "./run.sh --output FILE.json < source.conf\n"
            + "  -o, --output FILE  выходной JSON-файл\n  -h, --help         справка";
    private Main() { }

    /** Коды процесса: 0 успех, 2 параметры/язык, 3 ввод-вывод. */
    public static void main(String[] args) {
        try {
            if (args.length == 1 && (args[0].equals("--help") || args[0].equals("-h"))) {
                System.out.println(USAGE);
                return;
            }
            Path output = output(args);
            String source = StandardCharsets.UTF_8.newDecoder()
                    .decode(ByteBuffer.wrap(System.in.readAllBytes())).toString();
            save(output, JsonWriter.write(Translator.translate(source)));
        } catch (IllegalArgumentException error) {
            System.err.println("Ошибка: " + error.getMessage());
            System.exit(2);
        } catch (IOException error) {
            System.err.println("Ошибка ввода-вывода: " + error.getMessage());
            System.exit(3);
        }
    }

    private static Path output(String[] args) {
        if (args.length != 2 || !(args[0].equals("--output") || args[0].equals("-o"))
                || args[1].isBlank() || args[1].startsWith("--")) {
            throw new IllegalArgumentException("Укажите --output FILE.json\n" + USAGE);
        }
        return Path.of(args[1]).toAbsolutePath().normalize();
    }

    private static void save(Path output, String json) throws IOException {
        Files.createDirectories(output.getParent());
        Path temporary = Files.createTempFile(output.getParent(), ".config-", ".tmp");
        try {
            Files.writeString(temporary, json, StandardCharsets.UTF_8);
            try {
                Files.move(temporary, output, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException error) {
                Files.move(temporary, output, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally { Files.deleteIfExists(temporary); }
    }
}

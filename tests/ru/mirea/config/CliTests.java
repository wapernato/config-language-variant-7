package ru.mirea.config;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/** Интеграционные тесты отдельных JVM: stdin, диагностика, файлы и коды процесса. */
final class CliTests {
    private CliTests() { }

    static void run() throws Exception {
        Path directory = Files.createTempDirectory("config test with spaces");
        Path output = directory.resolve("result.json");
        try {
            TestSuite.check(process("0o12", "--output", output.toString()) == 0);
            TestSuite.check(Files.readString(output).equals("10\n"));
            TestSuite.check(process("0o8", "--output", output.toString()) == 2);
            TestSuite.check(Files.readString(output).equals("10\n"));
            TestSuite.check(process("^{sqrt(-1)}", "--output", output.toString()) == 2);
            TestSuite.check(Files.readString(output).equals("10\n"));
            TestSuite.check(process("0o1") == 2);
            TestSuite.check(process("", "--help") == 0);
            TestSuite.check(process("0o1", "--unknown", "x") == 2);
            TestSuite.check(process("0o1", "--output", output.toString(), "--output", "x") == 2);
            TestSuite.check(process("0o1", "-o", output.toString()) == 0);
            TestSuite.check(process("0o1", "--output", output.resolve("child.json").toString()) == 3);
            TestSuite.check(process("", "--output", output.toString()) == 2);
        } finally {
            Files.deleteIfExists(output);
            Files.delete(directory);
        }
    }

    private static int process(String input, String... args) throws Exception {
        List<String> command = new ArrayList<>(List.of(
                Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-cp", System.getProperty("java.class.path"), "ru.mirea.config.Main"));
        command.addAll(List.of(args));
        Path log = Files.createTempFile("config-cli", ".log");
        try {
            Process process = new ProcessBuilder(command).redirectErrorStream(true)
                    .redirectOutput(log.toFile()).start();
            try (var stdin = process.getOutputStream()) { stdin.write(input.getBytes(StandardCharsets.UTF_8)); }
            if (!process.waitFor(10, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                throw new AssertionError("Timeout");
            }
            return process.exitValue();
        } finally { Files.delete(log); }
    }
}

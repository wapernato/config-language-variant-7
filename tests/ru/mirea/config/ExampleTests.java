package ru.mirea.config;

import java.nio.file.Files;
import java.nio.file.Path;

/** Три предметные области с независимо заданными ожидаемыми значениями. */
final class ExampleTests {
    private ExampleTests() { }

    static void run() throws Exception {
        TestSuite.equal("{\"Server\":{\"Port\":8000,\"Workers\":8,\"BackupPort\":8001},"
                + "\"Timeouts\":[5,10,30],\"Limits\":{\"Connections\":1024,\"RetryBudget\":6}}",
                Files.readString(Path.of("examples/server.conf")));
        TestSuite.equal("{\"Class\":15,\"Scores\":[5,3,4,2,5],\"SortedScores\":[2,3,4,5,5],"
                + "\"Groups\":[{\"Number\":1,\"Students\":14},{\"Number\":2,\"Students\":16}]}",
                Files.readString(Path.of("examples/school.conf")));
        TestSuite.equal("{\"Square\":{\"Area\":81,\"Side\":9,\"Perimeter\":36},"
                + "\"Samples\":[10,8,2],\"SortedSamples\":[2,8,10],\"Delta\":-3}",
                Files.readString(Path.of("examples/geometry.conf")));
        TestSuite.equal("4", "^{sqrt(sqrt(0o400))}");
        TestSuite.equal("[1,2]", "^{sort(sort(array(0o2,0o1)))}");
    }
}

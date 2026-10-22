
package assign251_2;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.io.Serializable;

import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.impl.Log4jLogEvent;
import org.apache.logging.log4j.core.layout.PatternLayout;
import org.apache.logging.log4j.message.SimpleMessage;
import org.apache.logging.log4j.core.Layout;

public class MemAppenderStressTest {

    public static void main(String[] args) {

        int[] sizes = {100, 1000, 100000};
        int numberOfLogs = 1000000;

        System.out.println("========================================");
        System.out.println("       MEMAPPENDER STRESS TESTS");
        System.out.println("========================================");
        System.out.printf("Additional logs per test: %,d%n%n",
                numberOfLogs);

        System.out.printf(
                "%-12s %12s %16s %16s%n",
                "List Type", "maxSize", "Before (ms)", "After (ms)"
        );

        System.out.println(
                "------------------------------------------------------------"
        );

        // Compare ArrayList and LinkedList at each size
        for (int size : sizes) {

            runTest(
                    "ArrayList",
                    new ArrayList<>(),
                    size,
                    numberOfLogs
            );

            runTest(
                    "LinkedList",
                    new LinkedList<>(),
                    size,
                    numberOfLogs
            );

            System.out.println(
                    "------------------------------------------------------------"
            );
        }

        System.out.println("\n========================================");
        System.out.println("          LAYOUT COMPARISON");
        System.out.println("========================================");

        System.out.printf(
                "%-18s %14s %16s%n",
                "Layout", "Events", "Time (ms)"
        );

        System.out.println(
                "--------------------------------------------------"
        );

        testLayout(
                "PatternLayout",
                PatternLayout.newBuilder()
                        .setPattern("[%p] %c: %m%n")
                        .build()
        );

        testLayout(
                "VelocityLayout",
                new VelocityLayout("[$p] $c: $m$n")
        );

        System.out.println("\nAll stress tests completed.");
    }

    private static void runTest(
            String listType,
            List<LogEvent> list,
            int maxSize,
            int numberOfLogs) {

        MemAppender.resetForTesting();

        MemAppender appender = MemAppender.getInstance(
                "StressAppender",
                PatternLayout.newBuilder()
                        .setPattern("%m%n")
                        .build(),
                list,
                maxSize
        );

        LogEvent event = Log4jLogEvent.newBuilder()
                .setMessage(new SimpleMessage("Stress test"))
                .build();

        // Phase 1: Fill buffer to maxSize
        long startBefore = System.nanoTime();

        for (int i = 0; i < maxSize; i++) {
            appender.append(event);
        }

        long endBefore = System.nanoTime();

        // Phase 2: Append after maxSize is reached
        long startAfter = System.nanoTime();

        for (int i = 0; i < numberOfLogs; i++) {
            appender.append(event);
        }

        long endAfter = System.nanoTime();

        double beforeMs =
                (endBefore - startBefore) / 1_000_000.0;

        double afterMs =
                (endAfter - startAfter) / 1_000_000.0;

        System.out.printf(
                "%-12s %,12d %,16.2f %,16.2f%n",
                listType,
                maxSize,
                beforeMs,
                afterMs
        );
    }

    private static void testLayout(
            String layoutName,
            Layout<? extends Serializable> layout) {

        MemAppender.resetForTesting();

        MemAppender appender = MemAppender.getInstance(
                "LayoutTest",
                layout,
                new ArrayList<>(),
                10000
        );

        LogEvent event = Log4jLogEvent.newBuilder()
                .setLoggerName("StressLogger")
                .setLevel(org.apache.logging.log4j.Level.INFO)
                .setMessage(new SimpleMessage("Testing layout"))
                .build();

        for (int i = 0; i < 10000; i++) {
            appender.append(event);
        }

        long start = System.nanoTime();

        List<String> formattedLogs = appender.getEventStrings();

        long end = System.nanoTime();

        double elapsedMs =
                (end - start) / 1_000_000.0;

        System.out.printf(
                "%-18s %,14d %,16.2f%n",
                layoutName,
                formattedLogs.size(),
                elapsedMs
        );
    }
}

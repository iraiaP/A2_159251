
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

        int[] sizes = {1, 10, 100, 1000, 10000};
		int numberOfLogs = 1000000;

		System.out.println("Starting benchmarks in 10 seconds...");

		try {
			Thread.sleep(10000);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
        System.out.println("Starting stress tests...");

        for (int size : sizes) {
            runTest("ArrayList", new ArrayList<>(),
                    size, numberOfLogs);

            runTest("LinkedList", new LinkedList<>(),
                    size, numberOfLogs);
        }

		System.out.println("\nLayout comparison:");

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

	System.out.println("stress testing finished. Keep open for VisualVM");

		try {
			Thread.sleep(120000);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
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

        long startTime = System.nanoTime();

        for (int i = 0; i < numberOfLogs; i++) {
            appender.append(event);
        }

        long endTime = System.nanoTime();

        double elapsedMs = (endTime - startTime) / 1_000_000.0;

        System.out.printf(
			"%s | maxSize=%d | logs=%d | time=%.2f ms%n",
			listType,
			maxSize,
			numberOfLogs,
			elapsedMs
        );
    }


	private static void testLayout(String layoutName, Layout<? extends Serializable> layout) {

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

		System.out.printf(
			"%s | formatted=%d | time=%.2f ms%n",
			layoutName,
			formattedLogs.size(),
			(end - start) / 1_000_000.0
		);
	}


}


package assign251_2;

import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.impl.Log4jLogEvent;
import org.apache.logging.log4j.core.layout.PatternLayout;
import org.apache.logging.log4j.message.SimpleMessage;
import org.junit.jupiter.api.Test;
import org.apache.logging.log4j.Level;
import org.junit.jupiter.api.BeforeEach;


import java.util.ArrayList;
import java.util.List;
import java.util.LinkedList;

import static org.junit.jupiter.api.Assertions.*;

/*

| Code  | Meaning - except use $         |
| ----- | ------------------------------ |
| `%d`  | Date/time                      |
| `%p`  | Log level (INFO, ERROR, DEBUG) |
| `%t`  | Thread name                    |
| `%c`  | Logger/class name              |
| `%m`  | Message                        |
| `%n`  | New line                       |
| `%ex` | Exception stack trace          |


*/



public class MemAppenderTest {

    @BeforeEach //reset MemApp before each test
	void setUp() {
		MemAppender.resetForTesting();
	}
    @Test
    void testSingleton() {

        List<LogEvent> logs = new ArrayList<>();
        PatternLayout layout = PatternLayout.newBuilder()
        .setPattern("%m%n")
        .build();

        MemAppender first = MemAppender.getInstance(
                "MemoryAppender", layout, logs, 10);

        MemAppender second = MemAppender.getInstance(
                "MemoryAppender", layout, logs, 10);

        assertSame(first, second);
    }

    
    @Test
    void testAppendStoresLogEvent() {

        MemAppender appender = MemAppender.getInstance(
                "MemoryAppender",
                PatternLayout.newBuilder()
                        .setPattern("%m%n")
                        .build(),
                new ArrayList<>(),
                10
        );

        LogEvent event = Log4jLogEvent.newBuilder()
                .setLoggerName("TestLogger")
                .setMessage(new SimpleMessage("Hello World"))
                .build();

        appender.append(event);

        assertEquals(1, appender.getCurrentLogs().size());
        assertEquals(
                "Hello World",
                appender.getCurrentLogs().get(0)
                        .getMessage().getFormattedMessage()
        );
    }


    @Test
    void testMaxSizeRemovesOldestLog() {
        MemAppender appender = MemAppender.getInstance(
                "MemoryAppender",
                PatternLayout.newBuilder().setPattern("%m%n").build(),
                new ArrayList<>(),
                10
        );

        appender.clearLogs();

        for (int i = 1; i <= 11; i++) {
            LogEvent event = Log4jLogEvent.newBuilder()
                    .setMessage(new SimpleMessage("Log " + i))
                    .build();

            appender.append(event);
        }

        assertEquals(10, appender.getCurrentLogs().size());
        assertEquals(
                "Log 2",
                appender.getCurrentLogs().get(0)
                        .getMessage().getFormattedMessage()
        );
    }

    @Test
  void testDiscardedLogCount() {                  
      MemAppender appender = MemAppender.getInstance(                 
             "MemoryAppender",
                PatternLayout.newBuilder()
                        .setPattern("%m%n")
                        .build(),
                new ArrayList<>(),
                10
        );

        appender.clearLogs();

        long before = appender.getDiscardedLogCount();

        for (int i = 1; i <= 12; i++) {
                LogEvent event = Log4jLogEvent.newBuilder()
                        .setMessage(new SimpleMessage("Log " + i))
                        .build();

                appender.append(event);
        }

        assertEquals(10, appender.getCurrentLogs().size());
                assertEquals(
                before + 2,
                appender.getDiscardedLogCount()
        );
        }

    
	@Test
    void testGetEventStrings() {
        MemAppender appender = MemAppender.getInstance(
                "MemoryAppender",
                PatternLayout.newBuilder()
                        .setPattern("%m%n")
                        .build(),
                new ArrayList<>(),
                10
        );

        appender.clearLogs();

        LogEvent event = Log4jLogEvent.newBuilder()
                .setMessage(new SimpleMessage("Test message"))
                .build();

        appender.append(event);

        List<String> strings = appender.getEventStrings();

        assertEquals(1, strings.size());
        assertEquals("Test message" + System.lineSeparator(),
            strings.get(0));
    }

        
    @Test
    void testMemAppenderWithVelocityLayout() {
		
		VelocityLayout layout = new VelocityLayout("[$p] $m");

		MemAppender appender = MemAppender.getInstance(
			"VelocityMemAppender",
			layout,
			new ArrayList<>(),
			10
		);

		LogEvent event = Log4jLogEvent.newBuilder()
			.setLevel(Level.INFO)
			.setMessage(new SimpleMessage("Integration test"))
			.build();

		appender.append(event);

		assertEquals(
			"[INFO] Integration test",
			appender.getEventStrings().get(0)
		);
	}



	@Test
	void testChangingMaxSize() {
		MemAppender appender = MemAppender.getInstance(
			"MemoryAppender",
			PatternLayout.newBuilder().setPattern("%m%n").build(),
			new ArrayList<>(),
			5
		);

		for (int i = 1; i <= 5; i++) {
			LogEvent event = Log4jLogEvent.newBuilder()
				.setMessage(new SimpleMessage("Log " + i))
				.build();

			appender.append(event);
		}

		appender.setMaxSize(2);

		assertEquals(2, appender.getCurrentLogs().size());
		assertEquals(3, appender.getDiscardedLogCount());
		assertEquals("Log 4",
				appender.getCurrentLogs().get(0)
						.getMessage().getFormattedMessage());
	}

	@Test
	void testLinkedListStorage() {
		MemAppender appender = MemAppender.getInstance(
				"LinkedListAppender",
				PatternLayout.newBuilder().withPattern("%m%n").build(),
				new LinkedList<>(),
				3
		);

		for (int i = 1; i <= 4; i++) {
			LogEvent event = Log4jLogEvent.newBuilder()
					.setMessage(new SimpleMessage("Log " + i))
					.build();

			appender.append(event);
		}

		assertEquals(3, appender.getCurrentLogs().size());
		assertEquals("Log 2",
				appender.getCurrentLogs().get(0)
						.getMessage().getFormattedMessage());
	}

	@Test
	void testInvalidMaxSize() {
		assertThrows(IllegalArgumentException.class, () -> {
			MemAppender.getInstance(
					"InvalidAppender",
					PatternLayout.newBuilder().withPattern("%m%n").build(),
					new ArrayList<>(),
					0
			);
		});
	}

	@Test
	void testPrintLogsClearsMemory() {
		MemAppender appender = MemAppender.getInstance(
			"MemoryAppender",
			PatternLayout.newBuilder().withPattern("%m%n").build(),
			new ArrayList<>(),
			10
		);

		LogEvent event = Log4jLogEvent.newBuilder()
				.setMessage(new SimpleMessage("Hello"))
				.build();

		appender.append(event);

		long discardedBefore = appender.getDiscardedLogCount();

		appender.printLogs();

		assertEquals(0, appender.getCurrentLogs().size());
		assertEquals(discardedBefore, appender.getDiscardedLogCount());
	}






}

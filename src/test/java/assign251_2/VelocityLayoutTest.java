package assign251_2;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.impl.Log4jLogEvent;
import org.apache.logging.log4j.message.SimpleMessage;

public class VelocityLayoutTest {

    @Test
    void testVelocityFormatting() {

        VelocityLayout layout =
                new VelocityLayout("[$p] $c: $m$n");

        LogEvent event = Log4jLogEvent.newBuilder()
                .setLoggerName("TestLogger")
                .setLevel(Level.INFO)
                .setMessage(new SimpleMessage("Hello World"))
                .build();

        String result = layout.toSerializable(event);

        assertEquals(
                "[INFO] TestLogger: Hello World"
                        + System.lineSeparator(),
                result
        );
    }

    @Test
    void testChangingPattern() {

        VelocityLayout layout = new VelocityLayout("$m");

        LogEvent event = Log4jLogEvent.newBuilder()
                .setMessage(new SimpleMessage("Hello World"))
                .build();

        assertEquals("Hello World", layout.toSerializable(event));

        layout.setPattern("Message: $m");

        assertEquals(
                "Message: Hello World",
                layout.toSerializable(event)
        );
    }

    
    @Test
    void testDateAndThreadVariables() {
        VelocityLayout layout = new VelocityLayout("$d | $t");

        long timestamp = 1000000000000L;

        LogEvent event = Log4jLogEvent.newBuilder()
                .setTimeMillis(timestamp)
                .setThreadName("TestThread")
                .setMessage(new SimpleMessage("Hello"))
                .build();

        String result = layout.toSerializable(event);

        assertEquals(
            new java.util.Date(timestamp).toString()
                + " | TestThread",
            result
        );
    }

}


package assign251_2;

import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.Layout;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/*

| Code  | Meaning                        |
| ----- | ------------------------------ |
| %d  | Date/time                      |
| %p  | Log level (INFO, ERROR, DEBUG) |
| %t  | Thread name                    |
| %c  | Logger/class name              |
| %m  | Message                        |
| %n  | New line                       |
| %ex | Exception stack trace          |


*/

public class MemAppender extends AbstractAppender {

    private static MemAppender instance;

    private final List<LogEvent> logs;
    private int maxSize;
    private long discardedLogCount; 

    private MemAppender(
            String name,
            Layout<? extends Serializable> layout, 
            List<LogEvent> logs,
            int maxSize) {

        super(name, null, layout, true, null);

        if (logs == null) {
            throw new IllegalArgumentException("Log list cannot be null");
        }

        if (maxSize <= 0) {
            throw new IllegalArgumentException("maxSize must be positive");
        }

        this.logs = logs;
        this.maxSize = maxSize;
        this.discardedLogCount = 0;
    }

    public static synchronized MemAppender getInstance(
            String name,
            Layout<? extends Serializable> layout,
            List<LogEvent> logs,
            int maxSize) {

        if (instance == null) {
            instance = new MemAppender(name, layout, logs, maxSize);
        }

        return instance;
    }

    @Override
    public synchronized void append(LogEvent event) {
        if (event == null) {
            throw new IllegalArgumentException("Event cannot be null");
        }

        if (logs.size() >= maxSize) {
            logs.remove(0);
            discardedLogCount++;
        }

        logs.add(event.toImmutable());
    }

    
    public synchronized List<LogEvent> getCurrentLogs() {
        return Collections.unmodifiableList(
            new ArrayList<>(logs)
        );
    }

    public synchronized void clearLogs() {
        logs.clear();
    }

    
}

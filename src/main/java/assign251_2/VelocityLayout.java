package assign251_2;

import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.layout.AbstractStringLayout;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import java.nio.charset.StandardCharsets;

import java.io.StringWriter; 

public class VelocityLayout extends AbstractStringLayout {

    private final VelocityEngine engine;
    private String pattern;

    public VelocityLayout(String pattern) {
        super(StandardCharsets.UTF_8);

        this.engine = new VelocityEngine();
        this.engine.init();

        setPattern(pattern);
    }

    public void setPattern(String pattern) {
        if (pattern == null) {
            throw new IllegalArgumentException(
                    "Pattern cannot be null"
            );
        }

        this.pattern = pattern;
    }

    @Override
    public String toSerializable(LogEvent event) {
        VelocityContext context = new VelocityContext();

        context.put("c", event.getLoggerName());
        context.put("d", new java.util.Date(event.getTimeMillis()).toString());
        context.put("m", event.getMessage().getFormattedMessage());
        context.put("p", event.getLevel().toString());
        context.put("t", event.getThreadName());
        context.put("n", System.lineSeparator());

        StringWriter writer = new StringWriter();

        engine.evaluate(
                context,
                writer,
                "VelocityLayout",
                pattern
        );

        return writer.toString();
    }
}


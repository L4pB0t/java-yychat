package com.yychat.util;

import java.io.IOException;
import java.util.logging.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class YYChatLogger {
    private static final Logger logger = Logger.getLogger("YYChat");
    private static final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
    private static boolean initialized = false;

    public static void init(String logFile) {
        if (initialized) return;
        initialized = true;

        try {
            // File handler - detailed log
            FileHandler fh = new FileHandler(logFile, true);
            fh.setLevel(Level.ALL);
            fh.setFormatter(new Formatter() {
                @Override
                public String format(LogRecord record) {
                    return LocalDateTime.now().format(dtf)
                        + " [" + record.getLevel() + "] "
                        + "[" + record.getSourceMethodName() + "] "
                        + record.getMessage() + "\n";
                }
            });
            logger.addHandler(fh);
        } catch (IOException e) {
            System.err.println("无法创建日志文件: " + logFile);
        }

        // Console handler - concise log
        ConsoleHandler ch = new ConsoleHandler();
        ch.setLevel(Level.INFO);
        ch.setFormatter(new Formatter() {
            @Override
            public String format(LogRecord record) {
                return LocalDateTime.now().format(dtf)
                    + " " + record.getLevel() + ": "
                    + record.getMessage() + "\n";
            }
        });
        logger.addHandler(ch);

        logger.setUseParentHandlers(false);
        logger.setLevel(Level.ALL);
    }

    public static void info(String msg) {
        logger.info(msg);
    }

    public static void warn(String msg) {
        logger.warning(msg);
    }

    public static void error(String msg) {
        logger.severe(msg);
    }

    public static void error(String msg, Throwable t) {
        logger.log(Level.SEVERE, msg, t);
    }

    public static void debug(String msg) {
        logger.fine(msg);
    }

    public static void trace(String msg) {
        logger.finer(msg);
    }

    public static Logger getLogger() {
        return logger;
    }
}

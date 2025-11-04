import java.lang.management.*;
import java.io.*;
import java.time.LocalDateTime;

public class DeadlockDetector {

    private static final String LOG_FILE = "deadlock_log.txt";

    public void startMonitoring() {
        new Thread(() -> {
            while (true) {
                detectDeadlocks();
                try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
            }
        }, "Deadlock-Monitor").start();
    }

    private void detectDeadlocks() {
        ThreadMXBean bean = ManagementFactory.getThreadMXBean();
        long[] threadIds = bean.findDeadlockedThreads();

        if (threadIds != null) {
            ThreadInfo[] infos = bean.getThreadInfo(threadIds);
            StringBuilder sb = new StringBuilder();
            sb.append("\n DEADLOCK DETECTED at ").append(LocalDateTime.now()).append("\n");

            for (ThreadInfo info : infos) {
                sb.append(" - ").append(info.getThreadName())
                  .append(" is waiting for lock held by: ")
                  .append(info.getLockOwnerName()).append("\n");
            }

            System.out.println(sb.toString());
            logToFile(sb.toString());
        } else {
            System.out.println(" No deadlocks detected (" + LocalDateTime.now() + ")");
        }
    }

    private void logToFile(String text) {
        try (FileWriter fw = new FileWriter(LOG_FILE, true);
             BufferedWriter bw = new BufferedWriter(fw);
             PrintWriter out = new PrintWriter(bw)) {
            out.println(text);
        } catch (IOException e) {
            System.err.println("Error writing to log: " + e.getMessage());
        }
    }
}

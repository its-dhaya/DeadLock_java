public class MainApp {

    public static void main(String[] args) {
        System.out.println("Starting Deadlock Simulator & Detector...");

        DeadlockSimulator simulator = new DeadlockSimulator();
        DeadlockDetector detector = new DeadlockDetector();

        detector.startMonitoring();
        simulator.createDeadlock();
    }
}

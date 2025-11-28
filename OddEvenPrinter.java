public class OddEvenPrinter {    
    
    private static int count = 1;
    private static final int LIMIT = 20;
    private static final Object lock = new Object();
    private static boolean isOddTurn = true;

    static class OddPrinter extends Thread {
        public void run() {
            synchronized (lock) {
                while (count <= LIMIT) {
                    if (isOddTurn) {
                        System.out.println("Odd: " + count);
                        count++;
                        isOddTurn = false;
                        lock.notifyAll();
                    } else {
                        try {
                            lock.wait();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }
                }
            }
        }
    }

    static class EvenPrinter extends Thread {
        public void run() {
            synchronized (lock) {
                while (count <= LIMIT) {
                    if (!isOddTurn && count <= LIMIT) {
                        System.out.println("Even: " + count);
                        count++;
                        isOddTurn = true;
                        lock.notifyAll();
                    } else if (count <= LIMIT) {
                        try {
                            lock.wait();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }
                }
            }
        }
    }

    public static void main(String[] args) {
        OddPrinter oddThread = new OddPrinter();
        EvenPrinter evenThread = new EvenPrinter();

        oddThread.start();
        evenThread.start();

        try {
            oddThread.join();
            evenThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

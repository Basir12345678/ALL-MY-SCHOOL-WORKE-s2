public class BankAccount {
    private double balance;
    private final Object lock = new Object();

    public BankAccount(double initialBalance) {
        this.balance = initialBalance;
    }

    public synchronized void deposit(double amount) {
        synchronized (lock) {
            if (amount > 0) {
                balance += amount;
                System.out.println(Thread.currentThread().getName() + " deposited: $" + amount + 
                                 " | New Balance: $" + balance);
            }
        }
    }

    public synchronized void withdraw(double amount) {
        synchronized (lock) {
            if (amount > 0 && amount <= balance) {
                balance -= amount;
                System.out.println(Thread.currentThread().getName() + " withdrew: $" + amount + 
                                 " | New Balance: $" + balance);
            } else if (amount > balance) {
                System.out.println(Thread.currentThread().getName() + " attempted to withdraw $" + amount + 
                                 " but only $" + balance + " available!");
            }
        }
    }

    public synchronized double getBalance() {
        return balance;
    }

    class DepositTransaction extends Thread {
        private double amount;

        public DepositTransaction(String name, double amount) {
            super(name);
            this.amount = amount;
        }

        public void run() {
            for (int i = 0; i < 3; i++) {
                deposit(amount);
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    class WithdrawTransaction extends Thread {
        private double amount;

        public WithdrawTransaction(String name, double amount) {
            super(name);
            this.amount = amount;
        }

        public void run() {
            for (int i = 0; i < 3; i++) {
                withdraw(amount);
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    public static void main(String[] args) {
        BankAccount account = new BankAccount(1000);
        
        Thread depositor1 = account.new DepositTransaction("Depositor-1", 200);
        Thread depositor2 = account.new DepositTransaction("Depositor-2", 150);
        Thread withdrawer1 = account.new WithdrawTransaction("Withdrawer-1", 300);
        Thread withdrawer2 = account.new WithdrawTransaction("Withdrawer-2", 250);

        depositor1.start();
        depositor2.start();
        withdrawer1.start();
        withdrawer2.start();

        try {
            depositor1.join();
            depositor2.join();
            withdrawer1.join();
            withdrawer2.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("\nFinal Balance: $" + account.getBalance());
    }
}

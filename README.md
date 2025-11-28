# Java Multithreading Programs - Complete Explanation

## Overview
This document explains three Java multithreading programs that demonstrate synchronization concepts to prevent race conditions and ensure thread-safe operations.

---

## 1. OddEvenPrinter Program

### Purpose
Prints alternating odd and even numbers from 1 to 20 using two separate threads with proper synchronization.

### How It Works

#### Thread Structure
- **OddPrinter Thread**: Prints odd numbers (1, 3, 5, 7, ...)
- **EvenPrinter Thread**: Prints even numbers (2, 4, 6, 8, ...)

#### Key Components

**Shared Lock Object**
```java
private static final Object lock = new Object();
```
- Controls access to the critical section
- Only one thread can hold the lock at a time
- Other threads must wait

**Turn Flag**
```java
private static boolean isOddTurn = true;
```
- Tracks whose turn it is
- `true` = OddPrinter's turn
- `false` = EvenPrinter's turn

#### Synchronization Mechanism

**Wait and Notify Pattern**
- **synchronized block**: Acquires lock before entering critical section
- **if condition check**: Verifies if it's the current thread's turn
- **lock.wait()**: Thread releases lock and waits if it's not their turn
- **lock.notifyAll()**: Wakes up waiting threads after execution

#### Flow Diagram
```
OddPrinter: Check if isOddTurn = true
├─ YES: Print odd number, increment count, set isOddTurn = false, notify
└─ NO: Wait until notified

EvenPrinter: Check if isOddTurn = false
├─ YES: Print even number, increment count, set isOddTurn = true, notify
└─ NO: Wait until notified
```

#### Expected Output
```
Odd: 1
Even: 2
Odd: 3
Even: 4
Odd: 5
...
Odd: 19
Even: 20
```

#### Why Synchronization is Needed
Without synchronization, both threads could:
- Access `count` simultaneously causing data corruption
- Print numbers out of order
- Skip or duplicate numbers
- Create race conditions

---

## 2. ProducerConsumer Program

### Purpose
Implements the classic producer-consumer problem using a shared buffer with bounded size (5 items max).

### How It Works

#### Components

**Shared Buffer**
```java
private final Queue<Integer> buffer = new LinkedList<>();
private final int BUFFER_SIZE = 5;
```
- Queue stores produced items
- Maximum capacity of 5 items
- Prevents unlimited memory usage

#### Producer Thread

**Responsibility**: Adds 15 items to the buffer

**Logic**
```
For each item to produce:
  1. Acquire lock
  2. While buffer is FULL:
     - Release lock and wait
  3. Add item to buffer
  4. Print status
  5. Wake up consumer threads
  6. Release lock
  7. Sleep 500ms (slower production)
```

#### Consumer Thread

**Responsibility**: Removes 15 items from the buffer

**Logic**
```
For each item to consume:
  1. Acquire lock
  2. While buffer is EMPTY:
     - Release lock and wait
  3. Remove item from buffer
  4. Print status
  5. Wake up producer threads
  6. Release lock
  7. Sleep 1000ms (slower consumption)
```

#### Synchronization Mechanism

**Preventing Race Conditions**
- **Buffer Overflow**: Producer waits if buffer is full
- **Buffer Underflow**: Consumer waits if buffer is empty
- **Mutual Exclusion**: Only one thread accesses buffer at a time
- **Notification**: Threads wake each other when conditions change

#### Flow Diagram
```
Producer                          Consumer
    ↓                                ↓
Check if buffer.size < 5         Check if buffer is not empty
    ├─ YES: Add item             ├─ YES: Remove item
    ├─ Notify consumer           ├─ Notify producer
    └─ Continue                  └─ Continue
    
If buffer FULL:                  If buffer EMPTY:
    └─ Wait for consumer         └─ Wait for producer
```

#### Expected Output
```
Producer added: 1 | Buffer size: 1
Producer added: 2 | Buffer size: 2
Producer added: 3 | Buffer size: 3
Consumer removed: 1 | Buffer size: 2
Producer added: 4 | Buffer size: 3
Consumer removed: 2 | Buffer size: 2
...
```

#### Why Synchronization is Needed
Without synchronization:
- Producer might overwrite items before consumer reads them
- Consumer might read incomplete items
- Buffer could grow unbounded
- Items could be lost or duplicated
- Deadlocks could occur

---

## 3. BankAccount Program

### Purpose
Simulates a bank account with multiple concurrent deposit and withdrawal transactions ensuring financial data integrity.

### How It Works

#### Components

**Account Balance**
```java
private double balance;
private final Object lock = new Object();
```
- Shared resource across all threads
- Lock protects against concurrent modifications

#### Deposit Transaction

**Method**
```java
public synchronized void deposit(double amount)
```

**Logic**
```
1. Acquire lock (synchronized)
2. Verify amount > 0
3. Add amount to balance
4. Display transaction details
5. Release lock
```

#### Withdrawal Transaction

**Method**
```java
public synchronized void withdraw(double amount)
```

**Logic**
```
1. Acquire lock (synchronized)
2. Check if amount > 0 AND amount <= balance
3. If sufficient funds:
   - Subtract amount from balance
   - Display success message
4. Else:
   - Display insufficient funds warning
5. Release lock
```

#### Thread Structure

**Depositor Threads** (2 threads)
- Each performs 3 deposits
- Deposit amounts: $200 and $150
- Sleep 500ms between transactions

**Withdrawer Threads** (2 threads)
- Each performs 3 withdrawals
- Withdrawal amounts: $300 and $250
- Sleep 500ms between transactions

#### Synchronization Mechanism

**Synchronized Methods**
- Both `deposit()` and `withdraw()` are synchronized
- Ensures only one transaction executes at a time
- Atomic operations prevent partial updates

**Prevents**
- Lost updates (one transaction overwrites another)
- Dirty reads (reading inconsistent balance)
- Insufficient funds errors (multiple threads withdrawing simultaneously)

#### Flow Diagram
```
Initial Balance: $1000

Depositor-1: +$200 → $1200
Depositor-2: +$150 → $1350
Withdrawer-1: -$300 → $1050 (if balance sufficient)
Withdrawer-2: -$250 → $800 (if balance sufficient)

Final Balance: Calculated sum of all transactions
```

#### Expected Output
```
Depositor-1 deposited: $200 | New Balance: $1200
Depositor-2 deposited: $150 | New Balance: $1350
Withdrawer-1 withdrew: $300 | New Balance: $1050
Withdrawer-2 withdrew: $250 | New Balance: $800
Depositor-1 deposited: $200 | New Balance: $1000
...
Final Balance: $600
```

#### Why Synchronization is Needed
Without synchronization:
- Multiple threads could read and write balance simultaneously
- Transaction could be lost (two deposits at once overwrite each other)
- Withdrawal might proceed with outdated balance
- Final balance would be incorrect and unpredictable
- Banking integrity compromised

---

## Synchronization Concepts Summary

### Critical Sections
Areas of code where shared resources are accessed that must be protected from concurrent access.

### Mutual Exclusion (Mutex)
Only one thread can execute critical section at a time.

### Lock Objects
- Synchronization primitives that control access
- `synchronized` keyword automatically manages locks
- Only one thread holds lock at a time

### Wait and Notify
- **wait()**: Thread releases lock and waits for notification
- **notify()**: Wakes one waiting thread
- **notifyAll()**: Wakes all waiting threads

### Race Condition
When multiple threads access shared data simultaneously without coordination, causing unpredictable results.

### Data Consistency
Ensuring all threads see the same valid state of shared data.

---

## Compilation and Execution

### Compile All Programs
```bash
javac OddEvenPrinter.java
javac ProducerConsumer.java
javac BankAccount.java
```

### Run Each Program
```bash
java OddEvenPrinter
java ProducerConsumer
java BankAccount
```

---

## Key Takeaways

1. **Synchronization prevents race conditions** in multithreaded applications
2. **Locks ensure mutual exclusion** protecting critical sections
3. **Wait/notify patterns** coordinate thread execution
4. **Synchronized methods/blocks** are essential for shared resource access
5. **Thread safety** is critical for data integrity in concurrent systems

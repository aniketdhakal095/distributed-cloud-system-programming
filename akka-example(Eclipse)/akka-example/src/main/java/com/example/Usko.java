package com.example;
import akka.actor.*;
import scala.concurrent.duration.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

// Message types
class Number {
    public final long value;

    public Number(long value) {
        this.value = value;
    }
}

class PrimeResult {
    public final long number;
    public final boolean isPrime;

    public PrimeResult(long number, boolean isPrime) {
        this.number = number;
        this.isPrime = isPrime;
    }
}

//Producer actor
class Producer extends AbstractActor {
 private final ActorRef supervisor;

 public Producer(ActorRef supervisor) {
     this.supervisor = supervisor;
 }

 @Override
 public void preStart() {
     // Generate 1000 random numbers between 10000 and 100000
     Random random = new Random();
     for (int i = 0; i < 1000; i++) {
         long number = 10000 + random.nextInt(90000);
         supervisor.tell(new Number(number), getSelf());
     }
 }

 @Override
 public Receive createReceive() {
     return receiveBuilder()
             .match(PrimeResult.class, primeResult -> {
                 if (primeResult.isPrime) {
                     System.out.println("The number " + primeResult.number + " is a prime number.");
                 }
             })
             .matchAny(o -> {})
             .build();
 }
}


// Supervisor actor
class Supervisor extends AbstractActor {
    private int workerIndex = 0;
    private final List<ActorRef> workers = new ArrayList<>();

    public Supervisor() {
        // Create 10 Worker actors
        for (int i = 0; i < 10; i++) {
            workers.add(getContext().actorOf(Props.create(Worker.class)));
        }
    }

    @Override
    public Receive createReceive() {
        return receiveBuilder()
                .match(Number.class, number -> {
                    // Forward the message to one of the workers in a round-robin fashion
                    workers.get(workerIndex).forward(number, getContext());
                    workerIndex = (workerIndex + 1) % workers.size();
                })
                .build();
    }
}

// Worker actor
class Worker extends AbstractActor {
    private boolean isPrime(long n) {
        if (n <= 1) return false;
        if (n <= 3) return true;
        if (n % 2 == 0 || n % 3 == 0) return false;
        for (int i = 5; i * i <= n; i += 6) {
            if (n % i == 0 || n % (i + 2) == 0) return false;
        }
        return true;
    }

    @Override
    public Receive createReceive() {
        return receiveBuilder()
                .match(Number.class, number -> {
                    // Determine if the number is prime and send the result to the sender (Supervisor)
                    boolean prime = isPrime(number.value);
                    if (prime) {
                        getContext().getSender().tell(new PrimeResult(number.value, true), getSelf());
                    }
                })
                .build();
    }
}

// Main program
public class Usko {
    public static void main(String[] args) {
        // Create the ActorSystem
        final ActorSystem system = ActorSystem.create("NumberSystem");

        // Create the Supervisor actor
        final ActorRef supervisor = system.actorOf(Props.create(Supervisor.class), "supervisor");

        // Create the Producer actor
        final ActorRef producer = system.actorOf(Props.create(Producer.class, supervisor), "producer");

        // Terminate the ActorSystem after all numbers have been processed
        system.scheduler().scheduleOnce(
                Duration.create(0, TimeUnit.MILLISECONDS),
                () -> system.terminate(),
                system.dispatcher()
        );
    }
}
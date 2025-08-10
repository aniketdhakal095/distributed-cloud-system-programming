// Main.java
package com.example;

import akka.actor.ActorRef;
import akka.actor.ActorSystem;

public class Main {
    public static void main(String[] args) {
        ActorSystem system = ActorSystem.create("CounterSystem");

        // Create Counter actor
        ActorRef counter = system.actorOf(Counter.props(), "counter");

        // Create multiple instances of ActorA
        for (int i = 0; i < 20; i++) {
            ActorRef actorA = system.actorOf(ActorA.props(counter), "actorA" + i);
            actorA.tell("incrementCounter", ActorRef.noSender());
        }

        // Get the final count from the Counter actor
        counter.tell("getCount", ActorRef.noSender());

        // Terminate the actor system
        system.terminate();
    }
}

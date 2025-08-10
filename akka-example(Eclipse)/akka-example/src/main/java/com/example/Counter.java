// Counter.java
package com.example;

import akka.actor.AbstractActor;
import akka.actor.Props;

public class Counter extends AbstractActor {
    private int count = 0;

    public static Props props() {
        return Props.create(Counter.class, Counter::new);
    }

    @Override
    public Receive createReceive() {
        return receiveBuilder()
                .matchEquals("increment", this::incrementCounter)
                .matchEquals("getCount", this::getCount)
                .build();
    }

    private void incrementCounter(String message) {
        count++;
    }

    private void getCount(String message) {
        getSender().tell(count, getSelf());
    }
}

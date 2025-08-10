package com.example;

import akka.actor.AbstractActor;
import akka.actor.Props;
import akka.actor.ReceiveTimeout;

import java.util.concurrent.TimeUnit;

public class ActorB extends AbstractActor {
    @Override
    public void preStart() throws Exception {
        getContext().setReceiveTimeout(java.time.Duration.ofSeconds(2));
    }

    @Override
    public Receive createReceive() {
        return receiveBuilder()
                .match(Integer.class, this::processMessage)
                .matchEquals("stop", this::stopProcessing)
                .match(ReceiveTimeout.class, this::timeout)
                .build();
    }

    private void processMessage(Integer message) {
        System.out.println("ActorB received message: " + message);
        try {
            TimeUnit.SECONDS.sleep(message);
            System.out.println("ActorB finished processing message: " + message);
            getSender().tell("messageProcessed", getSelf());
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private void stopProcessing(String message) {
        System.out.println("ActorB received stop message. Stopping.");
        getContext().stop(getSelf());
    }

    private void timeout(ReceiveTimeout timeout) {
        System.out.println("Timeout occurred. Sending stop message to ActorB.");
        getSelf().tell("stop", getSelf());
    }

    public static Props props() {
        return Props.create(ActorB.class);
    }
}

package com.example;

import akka.actor.AbstractActor;
import akka.actor.ActorRef;
import akka.actor.Props;
import akka.actor.ReceiveTimeout;

import java.util.Random;
import java.util.concurrent.TimeUnit;

public class ActorA extends AbstractActor {
    private static final int TOTAL_MESSAGES = 100;
    private static final Random random = new Random();

    public static Props props(ActorRef actorB) {
        return Props.create(ActorA.class, () -> new ActorA(actorB));
    }

    private final ActorRef actorB;
    private int messageCount = 0;

    public ActorA(ActorRef actorB) {
        this.actorB = actorB;
    }

    @Override
    public void preStart() throws Exception {
        generateAndSendMessage();
    }

    @Override
    public Receive createReceive() {
        return receiveBuilder()
                .matchEquals("messageProcessed", this::messageProcessed)
                .match(ReceiveTimeout.class, this::timeout)
                .build();
    }

    private void generateAndSendMessage() {
        if (messageCount < TOTAL_MESSAGES) {
            int randomNumber = random.nextInt(5) + 1;
            actorB.tell(randomNumber, getSelf());
            getContext().setReceiveTimeout(java.time.Duration.ofSeconds(2));
        } else {
            getContext().stop(getSelf());
        }
    }

    private void messageProcessed(String message) {
        messageCount++;
        generateAndSendMessage();
    }

    private void timeout(ReceiveTimeout timeout) {
        System.out.println("Timeout occurred. Sending stop message to ActorB.");
        actorB.tell("stop", getSelf());
    }
}

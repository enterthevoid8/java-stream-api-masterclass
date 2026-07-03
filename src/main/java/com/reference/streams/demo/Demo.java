package com.reference.streams.demo;

/** Every topic implements this so {@code Main} can run them uniformly. */
public interface Demo {
    String title();

    void run();
}

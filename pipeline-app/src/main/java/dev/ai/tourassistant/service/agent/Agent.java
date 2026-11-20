package dev.ai.tourassistant.service.agent;

public interface Agent<T> {

    String name();

    T enrich(T input);
}

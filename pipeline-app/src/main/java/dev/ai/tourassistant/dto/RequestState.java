package dev.ai.tourassistant.dto;

record RequestState<T>(boolean processed, T response) {
}

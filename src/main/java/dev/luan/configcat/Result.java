package dev.luan.configcat;

import java.util.function.Supplier;

public sealed interface Result<T> {

    record Ok<T>(T result) implements Result<T> {}

    record Failure<T>(String message) implements Result<T> {}

    public static <T> Result<T> ok(T result) {
        return new Ok<>(result);
    }

    public static <T> Result<T> failure(String message) {
        return new Failure<>(message);
    }


    public static <T> Result<T> attempt(Supplier<T> supplier) {
        try {
            return ok(supplier.get());
        } catch (Exception e) {
            return failure(e.getMessage());
        }
    }
}

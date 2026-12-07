package org.example.kafka;

public record UserEvent (
        Operation operation,
        String email
){
    public enum Operation {
        CREATE,
        DELETE
    }
}

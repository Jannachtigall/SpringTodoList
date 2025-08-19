package com.example.springtodolist.model;

import lombok.Getter;

@Getter
public enum Status {
    TODO(2), IN_PROGRESS(1), DONE(3);

    private final int priority;

    Status(int priority) {
        this.priority = priority;
    }

}
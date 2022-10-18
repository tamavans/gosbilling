package es.gossan.core.utils;

import java.util.concurrent.Callable;

public class CallbackDead implements Callable<Void> {
    protected Object value;

    void setValue(Object value) {
        this.value = value;
    }

    public Void call() {
        return null;
    };
}

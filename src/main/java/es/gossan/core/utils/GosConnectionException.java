package es.gossan.core.utils;

public class GosConnectionException extends Exception {

    private static final long serialVersionUID = 4912530387448455427L;

    public GosConnectionException(String msg, Throwable th) {
        super(msg, th);
    }

    public GosConnectionException(String msg) {
        super(msg);
    }

}

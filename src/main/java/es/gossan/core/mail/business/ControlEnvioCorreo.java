package es.gossan.core.mail.business;

public enum ControlEnvioCorreo {
    instance;

    private final int MAX = 5; // intentos en el periodo tiem_to_count
    private final long TIME_TO_COUNT = 60 * 1000; // 1min
    private final long TIME_TO_RESCUE = 30 * TIME_TO_COUNT;
    private long count = 1;
    private long timeBlocked = 0;
    private long lastTime = 0;

    public synchronized boolean isOK() {
        long time = System.currentTimeMillis();

        if (time > timeBlocked) {

            if (time < lastTime + TIME_TO_COUNT) {
                count++;
            }

            if (count % MAX == 0) {
                timeBlocked = System.currentTimeMillis() + TIME_TO_RESCUE;
                count = 1;
            } else {
                return true;
            }
        }
        lastTime = time;
        return false;
    }

    public synchronized void setBlock() {
        timeBlocked = System.currentTimeMillis() + TIME_TO_RESCUE;
    }

}

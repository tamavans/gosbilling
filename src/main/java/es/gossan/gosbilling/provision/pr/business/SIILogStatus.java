package es.gossan.gosbilling.provision.pr.business;

public enum SIILogStatus {

    PENDING(0),

    SENDED(1);

    private int id = 0;

    private SIILogStatus(int id) {
        this.id = id;
    }

    public int value() {
        return this.id;
    }

}

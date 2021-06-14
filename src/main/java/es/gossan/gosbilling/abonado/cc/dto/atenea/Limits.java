package es.gossan.gosbilling.abonado.cc.dto.atenea;

public class Limits {

    private Integer consumptionLimit;

    private Integer billshockLimit;

    private Double sharedConsumptionLimit;

    private boolean sendSmsBehavior = true;

    public Integer getConsumptionLimit() {
        return consumptionLimit;
    }

    public void setConsumptionLimit(Integer consumptionLimit) {
        this.consumptionLimit = consumptionLimit;
    }

    public Integer getBillshockLimit() {
        return billshockLimit;
    }

    public void setBillshockLimit(Integer billshockLimit) {
        this.billshockLimit = billshockLimit;
    }

    public Double getSharedConsumptionLimit() {
        return sharedConsumptionLimit;
    }

    public void setSharedConsumptionLimit(Double sharedConsumptionLimit) {
        this.sharedConsumptionLimit = sharedConsumptionLimit;
    }

    public boolean isSendSmsBehavior() {
        return sendSmsBehavior;
    }

    public void setSendSmsBehavior(boolean sendSmsBehavior) {
        this.sendSmsBehavior = sendSmsBehavior;
    }

}

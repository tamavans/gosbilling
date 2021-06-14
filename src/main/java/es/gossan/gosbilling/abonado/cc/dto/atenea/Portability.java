package es.gossan.gosbilling.abonado.cc.dto.atenea;

import java.util.Date;

public class Portability {

    private boolean prepay = false;
    private String iccidOrigin;
    private Date cahngeTime;

    private boolean otherTitular;
    private Titular titular;

    public boolean isPrepay() {
        return prepay;
    }

    public void setPrepay(boolean prepay) {
        this.prepay = prepay;
    }

    public String getIccidOrigin() {
        return iccidOrigin;
    }

    public void setIccidOrigin(String iccidOrigin) {
        this.iccidOrigin = iccidOrigin;
    }

    public Date getCahngeTime() {
        return cahngeTime;
    }

    public void setCahngeTime(Date cahngeTime) {
        this.cahngeTime = cahngeTime;
    }

    public boolean isOtherTitular() {
        return otherTitular;
    }

    public void setOtherTitular(boolean otherTitular) {
        this.otherTitular = otherTitular;
    }

    public Titular getTitular() {
        return titular;
    }

    public void setTitular(Titular titular) {
        this.titular = titular;
    }

}

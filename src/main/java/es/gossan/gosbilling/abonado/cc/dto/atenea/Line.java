package es.gossan.gosbilling.abonado.cc.dto.atenea;

public class Line {

    private String msisdn;

    private String iccid;

    private Portability portability;

    private Restrictions restrictions;

    private Limits limits;

    private int timezone;

    private String mailbox;

    public Limits getLimits() {
        return limits;
    }

    public String getMailbox() {
        return mailbox;
    }

    public void setMailbox(String mailbox) {
        this.mailbox = mailbox;
    }

    public void setLimits(Limits limits) {
        this.limits = limits;
    }

    public String getMsisdn() {
        return msisdn;
    }

    public void setMsisdn(String msisdn) {
        this.msisdn = msisdn;
    }

    public String getIccid() {
        return iccid;
    }

    public void setIccid(String iccid) {
        this.iccid = iccid;
    }

    public Portability getPortability() {
        return portability;
    }

    public void setPortability(Portability portability) {
        this.portability = portability;
    }

    public Restrictions getRestrictions() {
        return restrictions;
    }

    public void setRestrictions(Restrictions restrictions) {
        this.restrictions = restrictions;
    }

    public int getTimezone() {
        return timezone;
    }

    public void setTimezone(int timezone) {
        this.timezone = timezone;
    }

}

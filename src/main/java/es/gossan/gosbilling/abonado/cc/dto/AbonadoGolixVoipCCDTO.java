package es.gossan.gosbilling.abonado.cc.dto;

import es.gossan.core.dto.BasicDTO;

public class AbonadoGolixVoipCCDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -8938786620808585979L;

    private AbonadosCCDTO abonado;
    private String dialContext;
    private String sipDomain;
    private String rtpInterface;
    private Integer mailboxActive;
    private String mailboxPassword;
    private String sipUsername;
    private String sipPassword;
    private String externalSipProxyId;

    public AbonadosCCDTO getAbonado() {
        return abonado;
    }

    public void setAbonado(AbonadosCCDTO abonado) {
        this.abonado = abonado;
    }

    public String getDialContext() {
        return dialContext;
    }

    public void setDialContext(String dialContext) {
        this.dialContext = dialContext;
    }

    public String getSipDomain() {
        return sipDomain;
    }

    public void setSipDomain(String sipDomain) {
        this.sipDomain = sipDomain;
    }

    public String getRtpInterface() {
        return rtpInterface;
    }

    public void setRtpInterface(String rtpInterface) {
        this.rtpInterface = rtpInterface;
    }

    public Integer getMailboxActive() {
        return mailboxActive;
    }

    public void setMailboxActive(Integer mailboxActive) {
        this.mailboxActive = mailboxActive;
    }

    public void setBmailboxActive(boolean bmailboxActive) {
        this.mailboxActive = bmailboxActive ? 1 : 0;
    }

    public boolean isBmailboxActive() {
        return mailboxActive != null && mailboxActive == 1;
    }

    public String getMailboxPassword() {
        return mailboxPassword;
    }

    public void setMailboxPassword(String mailboxPassword) {
        this.mailboxPassword = mailboxPassword;
    }

    public String getSipUsername() {
        return sipUsername;
    }

    public void setSipUsername(String sipUsername) {
        this.sipUsername = sipUsername;
    }

    public String getSipPassword() {
        return sipPassword;
    }

    public void setSipPassword(String sipPassword) {
        this.sipPassword = sipPassword;
    }

    public String getExternalSipProxyId() {
        return externalSipProxyId;
    }

    public void setExternalSipProxyId(String externalSipProxyId) {
        this.externalSipProxyId = externalSipProxyId;
    }

}

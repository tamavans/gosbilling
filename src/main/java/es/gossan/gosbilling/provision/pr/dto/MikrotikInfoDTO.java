package es.gossan.gosbilling.provision.pr.dto;

public class MikrotikInfoDTO {

    private String address;
    private String callerId;
    private String service;
    private String limitBytesIn;
    private String limitBytesOut;
    private String uptime;
    private String sessionId;
    private String encoding;
    private String radius;

    public MikrotikInfoDTO() {
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCallerId() {
        return callerId;
    }

    public void setCallerId(String callerId) {
        this.callerId = callerId;
    }

    public String getService() {
        return service;
    }

    public void setService(String service) {
        this.service = service;
    }

    public String getLimitBytesIn() {
        return limitBytesIn;
    }

    public void setLimitBytesIn(String limitBytesIn) {
        this.limitBytesIn = limitBytesIn;
    }

    public String getLimitBytesOut() {
        return limitBytesOut;
    }

    public void setLimitBytesOut(String limitBytesOut) {
        this.limitBytesOut = limitBytesOut;
    }

    public String getUptime() {
        return uptime;
    }

    public void setUptime(String uptime) {
        this.uptime = uptime;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getEncoding() {
        return encoding;
    }

    public void setEncoding(String encoding) {
        this.encoding = encoding;
    }

    public String getRadius() {
        return radius;
    }

    public void setRadius(String radius) {
        this.radius = radius;
    }

}

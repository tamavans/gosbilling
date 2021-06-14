package es.gossan.gosbilling.abonado.cc.dto.atenea;

public class Restrictions {

    private boolean outgoingCalls;

    private boolean data;

    private boolean internationalCalls;

    private boolean premiumInformationNumbers;

    private boolean outgoingSms;

    private boolean incomingSms;

    private boolean zonesRoaming;
    private boolean dataRoaming;
    private boolean voiceRoaming;

    private boolean disablePremiumEntertainmentNumbers;
    private boolean disablePremiumSms;
    private boolean disableInternationalFordwarding;
    private boolean disableGlobalRoaming;

    public boolean isOutgoingCalls() {
        return outgoingCalls;
    }

    public void setOutgoingCalls(boolean outgoingCalls) {
        this.outgoingCalls = outgoingCalls;
    }

    public boolean isData() {
        return data;
    }

    public void setData(boolean data) {
        this.data = data;
    }

    public boolean isInternationalCalls() {
        return internationalCalls;
    }

    public void setInternationalCalls(boolean internationalCalls) {
        this.internationalCalls = internationalCalls;
    }

    public boolean isPremiumInformationNumbers() {
        return premiumInformationNumbers;
    }

    public void setPremiumInformationNumbers(boolean premiumInformationNumbers) {
        this.premiumInformationNumbers = premiumInformationNumbers;
    }

    public boolean isOutgoingSms() {
        return outgoingSms;
    }

    public void setOutgoingSms(boolean outgoingSms) {
        this.outgoingSms = outgoingSms;
    }

    public boolean isIncomingSms() {
        return incomingSms;
    }

    public void setIncomingSms(boolean incomingSms) {
        this.incomingSms = incomingSms;
    }

    public boolean isDisablePremiumEntertainmentNumbers() {
        return disablePremiumEntertainmentNumbers;
    }

    public void setDisablePremiumEntertainmentNumbers(boolean disablePremiumEntertainmentNumbers) {
        this.disablePremiumEntertainmentNumbers = disablePremiumEntertainmentNumbers;
    }

    public boolean isDisablePremiumSms() {
        return disablePremiumSms;
    }

    public void setDisablePremiumSms(boolean disablePremiumSms) {
        this.disablePremiumSms = disablePremiumSms;
    }

    public boolean isDisableInternationalFordwarding() {
        return disableInternationalFordwarding;
    }

    public void setDisableInternationalFordwarding(boolean disableInternationalFordwarding) {
        this.disableInternationalFordwarding = disableInternationalFordwarding;
    }

    public boolean isDisableGlobalRoaming() {
        return disableGlobalRoaming;
    }

    public void setDisableGlobalRoaming(boolean disableGlobalRoaming) {
        this.disableGlobalRoaming = disableGlobalRoaming;
    }

    public boolean isZonesRoaming() {
        return zonesRoaming;
    }

    public void setZonesRoaming(boolean zonesRoaming) {
        this.zonesRoaming = zonesRoaming;
    }

    public boolean isDataRoaming() {
        return dataRoaming;
    }

    public void setDataRoaming(boolean dataRoaming) {
        this.dataRoaming = dataRoaming;
    }

    public boolean isVoiceRoaming() {
        return voiceRoaming;
    }

    public void setVoiceRoaming(boolean voiceRoaming) {
        this.voiceRoaming = voiceRoaming;
    }

}

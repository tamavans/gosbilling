package es.gossan.gosbilling.integracion.aeat.dto;

import java.util.List;

import es.gossan.gosbilling.provision.pr.dto.SIILogManualPRDTO;

public class AEATSIIResponse {

    private List<String> messages;
    private SIILogManualPRDTO responseFile;

    public AEATSIIResponse(SIILogManualPRDTO responseFile, List<String> messages) {
        this.responseFile = responseFile;
        this.messages = messages;
    }

    public List<String> getMessages() {
        return messages;
    }

    public void setMessages(List<String> messages) {
        this.messages = messages;
    }

    public SIILogManualPRDTO getResponseFile() {
        return responseFile;
    }

    public void setResponseFile(SIILogManualPRDTO responseFile) {
        this.responseFile = responseFile;
    }
}

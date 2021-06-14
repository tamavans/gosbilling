package es.gossan.gosbilling.provision.pr.dto;

import es.gossan.core.dto.BasicDTO;

public class ServicioPTVFtthPRDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 5562897884904910462L;

    private Long codServicio;
    private String idPTV;

    public ServicioPTVFtthPRDTO() {
    }

    public ServicioPTVFtthPRDTO(Long codServicio, String idPTV) {
        this.setCodServicio(codServicio);
        this.setIdPTV(idPTV);
    }

    public Long getCodServicio() {
        return codServicio;
    }

    public void setCodServicio(Long codServicio) {
        this.codServicio = codServicio;
    }

    public String getIdPTV() {
        return idPTV;
    }

    public void setIdPTV(String idPTV) {
        this.idPTV = idPTV;
    }

}

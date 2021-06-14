package es.gossan.gosbilling.provision.pr.dto;

import es.gossan.core.dto.BasicDTO;

public class ServicioPTVMovilPRDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 5532910205498589470L;

    private Long codServicio;
    private String idPTV;
    private Integer indTipo;

    public ServicioPTVMovilPRDTO() {
    }

    public ServicioPTVMovilPRDTO(Long codServicio, String idPTV, Integer indTipo) {
        this.setCodServicio(codServicio);
        this.setIdPTV(idPTV);
        this.setIndTipo(indTipo);
    }

    public Long getCodServicio() {
        return codServicio;
    }

    public void setCodServicio(Long codServicio) {
        this.codServicio = codServicio;
    }

    public Integer getIndTipo() {
        return indTipo;
    }

    public void setIndTipo(Integer indTipo) {
        this.indTipo = indTipo;
    }

    public String getIdPTV() {
        return idPTV;
    }

    public void setIdPTV(String idPTV) {
        this.idPTV = idPTV;
    }

}

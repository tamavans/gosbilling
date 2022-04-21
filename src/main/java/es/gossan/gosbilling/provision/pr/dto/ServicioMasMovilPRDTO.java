package es.gossan.gosbilling.provision.pr.dto;

import es.gossan.core.dto.BasicDTO;

public class ServicioMasMovilPRDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -4299245646575687870L;

    private Long codServicio;
    private String refMasMovil;
    private Integer indTarifa;

    public ServicioMasMovilPRDTO() {
    }

    public ServicioMasMovilPRDTO(Long codServicio, String refMasMovil, Integer indTarifa) {
        this.codServicio = codServicio;
        this.refMasMovil = refMasMovil;
        this.indTarifa = indTarifa;
    }

    public Long getCodServicio() {
        return codServicio;
    }

    public void setCodServicio(Long codServicio) {
        this.codServicio = codServicio;
    }

    public String getRefMasMovil() {
        return refMasMovil;
    }

    public void setRefMasMovil(String refMasMovil) {
        this.refMasMovil = refMasMovil;
    }

    public Integer getIndTarifa() {
        return indTarifa;
    }

    public void setIndTarifa(Integer indTarifa) {
        this.indTarifa = indTarifa;
    }

}

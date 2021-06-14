package es.gossan.gosbilling.provision.pr.dto;

import es.gossan.core.dto.BasicDTO;

public class ServicioPTVFijoPRDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -8067963269811290242L;

    private Long codServicio;

    public ServicioPTVFijoPRDTO() {
    }

    public ServicioPTVFijoPRDTO(Long codServicio) {
        this.setCodServicio(codServicio);
    }

    public Long getCodServicio() {
        return codServicio;
    }

    public void setCodServicio(Long codServicio) {
        this.codServicio = codServicio;
    }
}

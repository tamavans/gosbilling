package es.gossan.gosbilling.provision.pr.bean.dto;

import es.gossan.gosbilling.provision.pr.dto.ServicioGolixPRDTO;

public class PantallaServicioGolixPRDTO extends ServicioGolixPRDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -239083754509928860L;

    private ServicioGolixPRDTO original;

    public ServicioGolixPRDTO getOriginal() {
        return original;
    }

    public void setOriginal(ServicioGolixPRDTO original) {
        this.original = original;
    }
}
package es.gossan.gosbilling.provision.pr.bean.dto;

import es.gossan.gosbilling.provision.pr.dto.ServicioPTVFijoPRDTO;

public class PantallaServicioPTVFijoPRDTO extends ServicioPTVFijoPRDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 5126203122046924765L;

    private String txtServicio;

    public PantallaServicioPTVFijoPRDTO() {
    }

    public PantallaServicioPTVFijoPRDTO(Long codServicio, String txtServicio, Long id) {
        super(codServicio);

        this.setId(id);
        this.txtServicio = txtServicio;
    }

    public String getTxtServicio() {
        return txtServicio;
    }

    public void setTxtServicio(String txtServicio) {
        this.txtServicio = txtServicio;
    }
}
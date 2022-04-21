package es.gossan.gosbilling.provision.pr.bean.dto;

import es.gossan.gosbilling.provision.pr.dto.ServicioMasMovilPRDTO;

public class PantallaServicioMasMovilPRDTO extends ServicioMasMovilPRDTO {
    /**
     * 
     */
    private static final long serialVersionUID = 5594572258837853181L;

    private String txtServicio;
    private String txtMasMovil;
    private String txtIndTarifa;

    public PantallaServicioMasMovilPRDTO() {
    }

    public PantallaServicioMasMovilPRDTO(Long codServicio, String refMasMovil, Integer indTarifa, String txtServicio, String txtMasMovil,
            String txtIndTarifa, Long id) {
        super(codServicio, refMasMovil, indTarifa);

        this.setId(id);
        this.txtServicio = txtServicio;
        this.txtMasMovil = txtMasMovil;
        this.setTxtIndTarifa(txtIndTarifa);
    }

    public String getTxtServicio() {
        return txtServicio;
    }

    public void setTxtServicio(String txtServicio) {
        this.txtServicio = txtServicio;
    }

    public String getTxtMasMovil() {
        return txtMasMovil;
    }

    public void setTxtMasMovil(String txtMasMovil) {
        this.txtMasMovil = txtMasMovil;
    }

    public String getTxtIndTarifa() {
        return txtIndTarifa;
    }

    public void setTxtIndTarifa(String txtIndTarifa) {
        this.txtIndTarifa = txtIndTarifa;
    }
}
package es.gossan.gosbilling.provision.pr.bean.dto;

import es.gossan.gosbilling.provision.pr.dto.ServicioPTVMovilPRDTO;

public class PantallaServicioPTVPRDTO extends ServicioPTVMovilPRDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -5644722789887451051L;

    private String txtServicio;
    private String txtPTV;
    private String txtIndTipo;

    public PantallaServicioPTVPRDTO() {
    }

    public PantallaServicioPTVPRDTO(Long codServicio, String idPTV, Integer indTipo, String txtServicio, String txtPTV, String txtIndTipo, Long id) {
        super(codServicio, idPTV, indTipo);

        this.setId(id);
        this.txtServicio = txtServicio;
        this.txtPTV = txtPTV;
        this.txtIndTipo = txtIndTipo;
    }

    public String getTxtServicio() {
        return txtServicio;
    }

    public void setTxtServicio(String txtServicio) {
        this.txtServicio = txtServicio;
    }

    public String getTxtPTV() {
        return txtPTV;
    }

    public void setTxtPTV(String txtPTV) {
        this.txtPTV = txtPTV;
    }

    public String getTxtIndTipo() {
        return txtIndTipo;
    }

    public void setTxtIndTipo(String txtIndTipo) {
        this.txtIndTipo = txtIndTipo;
    }
}
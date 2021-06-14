package es.gossan.gosbilling.provision.pr.bean.dto;

import es.gossan.gosbilling.provision.pr.dto.ServicioPTVFtthPRDTO;

public class PantallaServicioPTVFtthPRDTO extends ServicioPTVFtthPRDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 461265190616096082L;

    private String txtServicio;
    private String txtPTV;
    private String txtIndTipo;

    public PantallaServicioPTVFtthPRDTO() {
    }

    public PantallaServicioPTVFtthPRDTO(Long codServicio, String idPTV, String txtServicio, String txtPTV, Long id) {
        super(codServicio, idPTV);

        this.setId(id);
        this.txtServicio = txtServicio;
        this.txtPTV = txtPTV;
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
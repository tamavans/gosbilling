package es.gossan.gosbilling.cobros.co.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;

public class PayLogCODTO extends BasicDTO {

    /**
     * serail uid
     */
    private static final long serialVersionUID = 291712802342443263L;

    private Long codCartera; // COD_CARTERA NUMBER(10,0)
    private Date fecIntro; // FEC_INTRO DATE
    private Integer indEjecutado; // IND_EJECUTADO NUMBER(1,0)
    private String txtEnvio; // TXT_ENVIO VARCHAR2(1500 CHAR)
    private String txtOrder; // TXT_ORDER VARCHAR2(12 BYTE)
    private String txtRespuesta; // TXT_RESPUESTA VARCHAR2(1500 BYTE)

    public PayLogCODTO() {
        this(null);
    }

    public PayLogCODTO(Long codCartera) {
        this.codCartera = codCartera;
    }

    public Long getCodCartera() {
        return codCartera;
    }

    public void setCodCartera(Long codCartera) {
        this.codCartera = codCartera;
    }

    public Date getFecIntro() {
        return fecIntro;
    }

    public void setFecIntro(Date fecIntro) {
        this.fecIntro = fecIntro;
    }

    public Integer getIndEjecutado() {
        return indEjecutado;
    }

    public void setIndEjecutado(Integer indEjecutado) {
        this.indEjecutado = indEjecutado;
    }

    public String getTxtEnvio() {
        return txtEnvio;
    }

    public void setTxtEnvio(String txtEnvio) {
        this.txtEnvio = txtEnvio;
    }

    public String getTxtOrder() {
        return txtOrder;
    }

    public void setTxtOrder(String txtOrder) {
        this.txtOrder = txtOrder;
    }

    public String getTxtRespuesta() {
        return txtRespuesta;
    }

    public void setTxtRespuesta(String txtRespuesta) {
        this.txtRespuesta = txtRespuesta;
    }

}

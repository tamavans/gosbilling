package es.gossan.gosbilling.cajas.co.dto;

import es.gossan.core.dto.BasicDTO;

public class CajasUsuariosCODTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 8395198111565994411L;

    private Long codCaja; // COD_CAJA NUMBER(10,0)
    private String txtUsuario; // TXT_USUARIO VARCHAR2(50 BYTE)

    public CajasUsuariosCODTO() {
    }

    /**
     * @return the codCaja
     */
    public Long getCodCaja() {
        return codCaja;
    }

    /**
     * @param codCaja
     *            the codCaja to set
     */
    public void setCodCaja(Long codCaja) {
        this.codCaja = codCaja;
    }

    /**
     * @return the txtUsuario
     */
    public String getTxtUsuario() {
        return txtUsuario;
    }

    /**
     * @param txtUsuario
     *            the txtUsuario to set
     */
    public void setTxtUsuario(String txtUsuario) {
        this.txtUsuario = txtUsuario;
    }

}
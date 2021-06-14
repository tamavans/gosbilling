package es.gossan.gosbilling.ge.dto;

import es.gossan.core.dto.BasicDTO;

public class BancosGEDTO extends BasicDTO {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -7295067939664663257L;

    private String codBanco; // COD_BANCO VARCHAR2(10 CHAR)
    // name --> TXT_DESCRIPCION VARCHAR2(100 CHAR)
    private String txtSWIFT; // TXT_SWIFT VARCHAR2(11 BYTE)

    public BancosGEDTO() {
    }

    /**
     * @return the codBanco
     */
    public final String getCodBanco() {
        return codBanco;
    }

    /**
     * @param codBanco
     *            the codBanco to set
     */
    public final void setCodBanco(String codBanco) {
        this.codBanco = codBanco;
    }

    /**
     * @param codBanco
     *            the codBanco to set
     */
    public final BancosGEDTO setCodBancoObject(String codBanco) {
        this.codBanco = codBanco;
        return this;
    }

    /**
     * @return the txtSWIFT
     */
    public final String getTxtSWIFT() {
        return txtSWIFT;
    }

    /**
     * @param txtSWIFT
     *            the txtSWIFT to set
     */
    public final void setTxtSWIFT(String txtSWIFT) {
        this.txtSWIFT = txtSWIFT;
    }

}
package es.gossan.gosbilling.incidencias.sp.dto;

import es.gossan.core.dto.BasicDTO;

public class IncidenciasFirmasSPDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 5664736892313905401L;

    private Long codIncidencia; // COD_INCIDENCIA NUMBER(10,0)
    private Long codPaso; // COD_PASO NUMBER(10,0)
    private String txtFirma; // TXT_FIRMA VARCHAR2(4000 BYTE)

    public IncidenciasFirmasSPDTO() {
    }

    /**
     * @return the codIncidencia
     */
    public Long getCodIncidencia() {
        return codIncidencia;
    }

    /**
     * @param codIncidencia
     *            the codIncidencia to set
     */
    public void setCodIncidencia(Long codIncidencia) {
        this.codIncidencia = codIncidencia;
    }

    /**
     * @return the codPaso
     */
    public Long getCodPaso() {
        return codPaso;
    }

    /**
     * @param codPaso
     *            the codPaso to set
     */
    public void setCodPaso(Long codPaso) {
        this.codPaso = codPaso;
    }

    /**
     * @return the txtFirma
     */
    public String getTxtFirma() {
        return txtFirma;
    }

    /**
     * @param txtFirma
     *            the txtFirma to set
     */
    public void setTxtFirma(String txtFirma) {
        this.txtFirma = txtFirma;
    }

}
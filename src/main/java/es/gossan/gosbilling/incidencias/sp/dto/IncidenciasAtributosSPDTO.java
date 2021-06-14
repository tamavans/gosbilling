package es.gossan.gosbilling.incidencias.sp.dto;

import java.text.SimpleDateFormat;
import java.util.Date;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.dto.BasicDTO;
import es.gossan.core.utils.UtilsEnum;

public class IncidenciasAtributosSPDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 8074837698904731921L;

    private IncidenciasSPDTO incidencia;
    private IncidenciasAtributosMastSPDTO atributo; // COD_ATRIBUTO_INCIDENCIA NUMBER(10,0)
    private String txtValor;
    private SimpleDateFormat sdf = null;

    // private name --> TXT_VALOR VARCHAR2(30 BYTE)

    public IncidenciasAtributosSPDTO() {
    }

    public IncidenciasAtributosSPDTO setIncidenciaObject(IncidenciasSPDTO incidencia) {
        this.incidencia = incidencia;
        return this;
    }

    public IncidenciasAtributosSPDTO setAtributoObject(IncidenciasAtributosMastSPDTO atributo) {
        this.atributo = atributo;
        return this;
    }

    /**
     * @return the bTxtValor
     */
    public final Boolean getbTxtValor() {
        return StringUtils.equals("1", txtValor);
    }

    /**
     * @param bTxtValor
     *            the bTxtValor to set
     */
    public final void setbTxtValor(Boolean bTxtValor) {
        txtValor = Boolean.TRUE.equals(bTxtValor) ? "1" : "0";
    }

    public Date getTxtValorDate() {
        if (StringUtils.isBlank(txtValor)) {
            return null;
        } else {
            try {
                if (sdf == null)
                    sdf = new SimpleDateFormat(UtilsEnum.instance.DATE_FORMAT);
                return sdf.parse(txtValor);
            } catch (Exception ex) {
                return null;
            }
        }
    }

    public void setTxtValorDate(Date fec) {
        if (fec == null) {
            txtValor = null;
        } else {
            if (sdf == null)
                sdf = new SimpleDateFormat(UtilsEnum.instance.DATE_FORMAT);
            txtValor = sdf.format(fec);
        }
    }

    /**
     * @return the incidencia
     */
    public final IncidenciasSPDTO getIncidencia() {
        return incidencia;
    }

    /**
     * @param incidencia
     *            the incidencia to set
     */
    public final void setIncidencia(IncidenciasSPDTO incidencia) {
        this.incidencia = incidencia;
    }

    /**
     * @return the atributo
     */
    public final IncidenciasAtributosMastSPDTO getAtributo() {
        return atributo;
    }

    /**
     * @param atributo
     *            the atributo to set
     */
    public final void setAtributo(IncidenciasAtributosMastSPDTO atributo) {
        this.atributo = atributo;
    }

    /**
     * @return the txtValor
     */
    public final String getTxtValor() {
        return txtValor;
    }

    /**
     * @param txtValor
     *            the txtValor to set
     */
    public final void setTxtValor(String txtValor) {
        this.txtValor = txtValor;
    }

}
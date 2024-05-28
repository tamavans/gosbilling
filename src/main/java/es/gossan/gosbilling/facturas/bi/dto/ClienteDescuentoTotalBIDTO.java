package es.gossan.gosbilling.facturas.bi.dto;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.dto.BasicDTO;
import es.gossan.core.utils.Constantes;
import es.gossan.core.utils.UtilsEnum;

public class ClienteDescuentoTotalBIDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -1693451239553797534L;

    private Long id;
    private Long codCliente;
    private Long codConcepto;
    private String txtConcepto;
    private String txtConceptoOrig;
    private Integer indTipo;
    private Double numCantidad;
    private Date fecDesde;
    private Date fecHasta;
    private Long codAbonado;
    private Integer incluirTrafico;

    public ClienteDescuentoTotalBIDTO() {
    }

    public ClienteDescuentoTotalBIDTO setCodClienteObject(long codCliente) {
        this.codCliente = codCliente;
        return this;
    }

    public Long getCodCliente() {
        return codCliente;
    }

    public void setCodCliente(Long codCliente) {
        this.codCliente = codCliente;
    }

    public Long getCodConcepto() {
        return codConcepto;
    }

    public void setCodConcepto(Long codConcepto) {
        this.codConcepto = codConcepto;
    }

    public String getTxtConcepto() {
        return txtConcepto;
    }

    public void setTxtConcepto(String txtConcepto) {
        this.txtConcepto = txtConcepto;
    }

    public Integer getIndTipo() {
        return indTipo;
    }

    public void setIndTipo(Integer indTipo) {
        this.indTipo = indTipo;
    }

    public Double getNumCantidad() {
        return numCantidad;
    }

    public void setNumCantidad(Double numCantidad) {
        this.numCantidad = numCantidad;
    }

    public Date getFecDesde() {
        return fecDesde;
    }

    public void setFecDesde(Date fecDesde) {
        this.fecDesde = fecDesde;
    }

    public Date getFecHasta() {
        return fecHasta;
    }

    public void setFecHasta(Date fecHasta) {
        this.fecHasta = fecHasta;
    }

    public String getTxtConceptoOrig() {
        return txtConceptoOrig;
    }

    public void setTxtConceptoOrig(String txtConceptoOrig) {
        this.txtConceptoOrig = txtConceptoOrig;
    }

    public Long getCodAbonado() {
        return codAbonado;
    }

    public void setCodAbonado(Long codAbonado) {
        this.codAbonado = codAbonado;
    }

    public Integer getIncluirTrafico() {
        return incluirTrafico;
    }

    public void setIncluirTrafico(Integer incluirTrafico) {
        this.incluirTrafico = incluirTrafico;
    }

    public boolean getIncluirTraficoB() {
        return incluirTrafico != null && incluirTrafico != 0;
    }

    public void setIncluirTraficoB(boolean incluirTraficoB) {
        this.incluirTrafico = incluirTraficoB ? 1 : 0;
    }

    @Override
    public String toString() {
        SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.SHORT);
        StringBuilder sbuild = new StringBuilder();
        sbuild.append("{");
        sbuild.append("id:").append(getId() != null ? getId() : "null").append(",");
        sbuild.append("codCliente:").append(codCliente != null ? codCliente : "null").append(",");
        sbuild.append("codConcepto:").append(codConcepto != null ? codConcepto : "null").append(",");
        sbuild.append("txtConcepto:").append(!StringUtils.isBlank(txtConcepto) ? "\"" + txtConcepto + "\"" : "null").append(",");
        sbuild.append("indTipo:").append(indTipo != null ? indTipo : "null").append(",");
        sbuild.append("numCantidad:")
                .append(numCantidad != null ? StringUtils.replace((new DecimalFormat("#0.00").format(numCantidad)), ",", ".") : "null").append(",");
        sbuild.append("fecDesde:").append(fecDesde != null ? sdf.format(fecDesde) : "null").append(",");
        sbuild.append("fecHasta:").append(fecHasta != null ? sdf.format(fecHasta) : "null").append(",");
        sbuild.append("incluirTrafico:").append(incluirTrafico != null ? incluirTrafico : "null").append(",");
        sbuild.append("codAbonado:").append(codAbonado != null ? codAbonado : "null");
        sbuild.append("}");
        return sbuild.toString();
    }

}
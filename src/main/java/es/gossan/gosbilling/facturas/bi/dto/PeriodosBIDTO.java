package es.gossan.gosbilling.facturas.bi.dto;

import java.text.SimpleDateFormat;
import java.util.Date;

import es.gossan.core.dto.BasicDTO;
import es.gossan.core.utils.Constantes;

public class PeriodosBIDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -2311590108193801330L;

    private Long codCiclo;
    // private Long codPeriodo; --> id
    private Date fecDesde;
    private Date fecDesdeFact;
    private Date fecDesdeMovil;
    private Date fecDesdeTrafico;
    private Date fecGeneracion;
    private Date fecHasta;
    private Date fecHastaFact;
    private Date fecHastaMovil;
    private Date fecHastaTrafico;
    private Date fecVencimiento;
    private Integer indFacturado;
    private Integer indMostrar;
    private Long codIntroCartera;

    // codigo cliente
    private Long codCliente = null;
    private Long codAbonado = null;

    // filtro empleado para filtrar en buscar aquellos cod_periodos no facturados para el cliente indicado en
    // este campo
    private Long codClienteFacturado = null;

    // Filtro para find para que sólo devuelva los periodos hasta una fecha
    private Date fechaLimite = null;

    public PeriodosBIDTO() {
    }

    public PeriodosBIDTO(Long codPeriodo) {
        super.setId(codPeriodo);
    }

    /**
     * @return Número con el ID invertido (año mes ciclo) para permitir comparar periodos.
     */
    public Long getReverseId() {
        if (getId() == null)
            return null;

        String strId = getId().toString();

        if (strId.length() < 5) {
            throw new IllegalArgumentException("ID demasiado corto para ser válido");
        }

        String anio = strId.substring(strId.length() - 2); // últimos 2 dígitos
        String mes = strId.substring(strId.length() - 4, strId.length() - 2); // 2 antes de los últimos 2
        String numero = strId.substring(0, strId.length() - 4); // el resto

        return Long.parseLong(anio + mes + numero);
    }

    public PeriodosBIDTO setbFacturadoObject(Boolean bFacturado) {
        setbFacturado(bFacturado);
        return this;
    }

    public PeriodosBIDTO setCodClienteObject(Long codCliente) {
        this.setCodCliente(codCliente);
        return this;
    }

    public PeriodosBIDTO setFecDesdeObject(Date fecha) {
        this.setFecDesde(fecha);
        return this;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.SHORT);
        if (codCiclo != null)
            sb.append(" C").append(codCiclo).append(" - ");

        if (fecDesde != null)
            sb.append(" P[ ").append(sdf.format(fecDesde));
        else
            sb.append(" P[ null ");
        if (fecHasta != null)
            sb.append(" - ").append(sdf.format(fecHasta)).append(" ] ");
        else
            sb.append(" - null ] ");
        return sb.toString();
    }

    /**
     * @return the bFacturado
     */
    public Boolean getbFacturado() {
        return indFacturado != null && indFacturado.intValue() == 1;
    }

    /**
     * @param bFacturado
     *            the bFacturado to set
     */
    public void setbFacturado(Boolean bFacturado) {
        indFacturado = Boolean.TRUE.equals(bFacturado) ? 1 : 0;
    }

    /**
     * @return the bMostrar
     */
    public Boolean getbMostrar() {
        return indMostrar != null && indMostrar.intValue() == 1;
    }

    /**
     * @param bMostrar
     *            the bMostrar to set
     */
    public void setbMostrar(Boolean bMostrar) {
        indMostrar = Boolean.TRUE.equals(bMostrar) ? 1 : 0;
    }

    /**
     * @return the codCiclo
     */
    public Long getCodCiclo() {
        return codCiclo;
    }

    /**
     * @param codCiclo
     *            the codCiclo to set
     */
    public PeriodosBIDTO setCodCicloObject(Long codCiclo) {
        this.codCiclo = codCiclo;
        return this;
    }

    /**
     * @param codCiclo
     *            the codCiclo to set
     */
    public void setCodCiclo(Long codCiclo) {
        this.codCiclo = codCiclo;
    }

    /**
     * @return the fecDesde
     */
    public Date getFecDesde() {
        return fecDesde;
    }

    /**
     * @param fecDesde
     *            the fecDesde to set
     */
    public void setFecDesde(Date fecDesde) {
        this.fecDesde = fecDesde;
    }

    /**
     * @return the fecDesdeFact
     */
    public Date getFecDesdeFact() {
        return fecDesdeFact;
    }

    /**
     * @param fecDesdeFact
     *            the fecDesdeFact to set
     */
    public void setFecDesdeFact(Date fecDesdeFact) {
        this.fecDesdeFact = fecDesdeFact;
    }

    /**
     * @return the fecDesdeMovil
     */
    public Date getFecDesdeMovil() {
        return fecDesdeMovil;
    }

    /**
     * @param fecDesdeMovil
     *            the fecDesdeMovil to set
     */
    public void setFecDesdeMovil(Date fecDesdeMovil) {
        this.fecDesdeMovil = fecDesdeMovil;
    }

    /**
     * @return the fecGeneracion
     */
    public Date getFecGeneracion() {
        return fecGeneracion;
    }

    /**
     * @param fecGeneracion
     *            the fecGeneracion to set
     */
    public void setFecGeneracion(Date fecGeneracion) {
        this.fecGeneracion = fecGeneracion;
    }

    /**
     * @return the fecHasta
     */
    public Date getFecHasta() {
        return fecHasta;
    }

    /**
     * @param fecHasta
     *            the fecHasta to set
     */
    public void setFecHasta(Date fecHasta) {
        this.fecHasta = fecHasta;
    }

    /**
     * @return the fecHastaFact
     */
    public Date getFecHastaFact() {
        return fecHastaFact;
    }

    /**
     * @param fecHastaFact
     *            the fecHastaFact to set
     */
    public void setFecHastaFact(Date fecHastaFact) {
        this.fecHastaFact = fecHastaFact;
    }

    /**
     * @return the fecHastaMovil
     */
    public Date getFecHastaMovil() {
        return fecHastaMovil;
    }

    /**
     * @param fecHastaMovil
     *            the fecHastaMovil to set
     */
    public void setFecHastaMovil(Date fecHastaMovil) {
        this.fecHastaMovil = fecHastaMovil;
    }

    /**
     * @return the fecVencimiento
     */
    public Date getFecVencimiento() {
        return fecVencimiento;
    }

    /**
     * @param fecVencimiento
     *            the fecVencimiento to set
     */
    public void setFecVencimiento(Date fecVencimiento) {
        this.fecVencimiento = fecVencimiento;
    }

    /**
     * @return the indFacturado
     */
    public Integer getIndFacturado() {
        return indFacturado;
    }

    /**
     * @param indFacturado
     *            the indFacturado to set
     */
    public void setIndFacturado(Integer indFacturado) {
        this.indFacturado = indFacturado;
    }

    /**
     * @return the indMostrar
     */
    public Integer getIndMostrar() {
        return indMostrar;
    }

    /**
     * @param indMostrar
     *            the indMostrar to set
     */
    public void setIndMostrar(Integer indMostrar) {
        this.indMostrar = indMostrar;
    }

    /**
     * @return the codCliente
     */
    public Long getCodCliente() {
        return codCliente;
    }

    /**
     * @param codCliente
     *            the codCliente to set
     */
    public void setCodCliente(Long codCliente) {
        this.codCliente = codCliente;
    }

    /**
     * @return the serialversionuid
     */
    public static long getSerialversionuid() {
        return serialVersionUID;
    }

    /**
     * @return the codIntroCartera
     */
    public Long getCodIntroCartera() {
        return codIntroCartera;
    }

    /**
     * @param codIntroCartera
     *            the codIntroCartera to set
     */
    public void setCodIntroCartera(Long codIntroCartera) {
        this.codIntroCartera = codIntroCartera;
    }

    /**
     * @return the codAbonado
     */
    public Long getCodAbonado() {
        return codAbonado;
    }

    /**
     * @param codAbonado
     *            the codAbonado to set
     */
    public void setCodAbonado(Long codAbonado) {
        this.codAbonado = codAbonado;
    }

    /**
     * @return the codClienteFacturado
     */
    public Long getCodClienteFacturado() {
        return codClienteFacturado;
    }

    /**
     * @param codClienteFacturado
     *            the codClienteFacturado to set
     */
    public void setCodClienteFacturado(Long codClienteFacturado) {
        this.codClienteFacturado = codClienteFacturado;
    }

    public Date getFecDesdeTrafico() {
        return fecDesdeTrafico;
    }

    public void setFecDesdeTrafico(Date fecDesdeTrafico) {
        this.fecDesdeTrafico = fecDesdeTrafico;
    }

    public Date getFecHastaTrafico() {
        return fecHastaTrafico;
    }

    public void setFecHastaTrafico(Date fecHastaTrafico) {
        this.fecHastaTrafico = fecHastaTrafico;
    }

    public Date getFechaLimite() {
        return fechaLimite;
    }

    public void setFechaLimite(Date fechaLimite) {
        this.fechaLimite = fechaLimite;
    }

}
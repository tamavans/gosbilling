package es.gossan.gosbilling.facturas.bi.dto;

import java.util.Date;
import java.util.List;

import es.gossan.core.dto.BasicDTO;

public class AbonadosBIDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -790053189097928264L;

    // id --> private Long codAbonado;
    private Long codAgrupaciondescuentos;
    private Long codCiclo;
    private Long codCliente;
    private Long codCtafacturable;
    private Long codEmpresa;
    private Long codPaqueteservicio;
    private String codPatrontasable;
    private Long codPatrontasableDescuento;
    private Long codPeriodoFacturado;
    private Integer codPrepago;
    private Long codSec;
    private Date fecDesde;
    private Date fecHasta;
    private Integer indActuacion;
    private Integer indActuacionOld;
    // private Long numFactinterno;
    private FacturaBIDTO factura;
    private Long numMinutoslibres;
    private String txtTerminal;

    // no bbdd
    private Date fecOperacion;
    private List<AbonadosServicioBIDTO> servicios;

    public AbonadosBIDTO(Long id) {
        this.setId(id);
    }

    public AbonadosBIDTO() {
        this(null);
    }

    /**
     * @return the codAgrupaciondescuentos
     */
    public Long getCodAgrupaciondescuentos() {
        return codAgrupaciondescuentos;
    }

    /**
     * @param codAgrupaciondescuentos
     *            the codAgrupaciondescuentos to set
     */
    public void setCodAgrupaciondescuentos(Long codAgrupaciondescuentos) {
        this.codAgrupaciondescuentos = codAgrupaciondescuentos;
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
    public void setCodCiclo(Long codCiclo) {
        this.codCiclo = codCiclo;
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
     * @return the codCtafacturable
     */
    public Long getCodCtafacturable() {
        return codCtafacturable;
    }

    /**
     * @param codCtafacturable
     *            the codCtafacturable to set
     */
    public void setCodCtafacturable(Long codCtafacturable) {
        this.codCtafacturable = codCtafacturable;
    }

    /**
     * @return the codEmpresa
     */
    public Long getCodEmpresa() {
        return codEmpresa;
    }

    /**
     * @param codEmpresa
     *            the codEmpresa to set
     */
    public void setCodEmpresa(Long codEmpresa) {
        this.codEmpresa = codEmpresa;
    }

    /**
     * @return the codPaqueteservicio
     */
    public Long getCodPaqueteservicio() {
        return codPaqueteservicio;
    }

    /**
     * @param codPaqueteservicio
     *            the codPaqueteservicio to set
     */
    public void setCodPaqueteservicio(Long codPaqueteservicio) {
        this.codPaqueteservicio = codPaqueteservicio;
    }

    /**
     * @return the codPatrontasable
     */
    public String getCodPatrontasable() {
        return codPatrontasable;
    }

    /**
     * @param codPatrontasable
     *            the codPatrontasable to set
     */
    public void setCodPatrontasable(String codPatrontasable) {
        this.codPatrontasable = codPatrontasable;
    }

    /**
     * @return the codPatrontasableDescuento
     */
    public Long getCodPatrontasableDescuento() {
        return codPatrontasableDescuento;
    }

    /**
     * @param codPatrontasableDescuento
     *            the codPatrontasableDescuento to set
     */
    public void setCodPatrontasableDescuento(Long codPatrontasableDescuento) {
        this.codPatrontasableDescuento = codPatrontasableDescuento;
    }

    /**
     * @return the codPeriodoFacturado
     */
    public Long getCodPeriodoFacturado() {
        return codPeriodoFacturado;
    }

    /**
     * @param codPeriodoFacturado
     *            the codPeriodoFacturado to set
     */
    public void setCodPeriodoFacturado(Long codPeriodoFacturado) {
        this.codPeriodoFacturado = codPeriodoFacturado;
    }

    /**
     * @return the codPrepago
     */
    public Integer getCodPrepago() {
        return codPrepago;
    }

    /**
     * @param codPrepago
     *            the codPrepago to set
     */
    public void setCodPrepago(Integer codPrepago) {
        this.codPrepago = codPrepago;
    }

    /**
     * @return the codSec
     */
    public Long getCodSec() {
        return codSec;
    }

    /**
     * @param codSec
     *            the codSec to set
     */
    public void setCodSec(Long codSec) {
        this.codSec = codSec;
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
     * @return the indActuacion
     */
    public Integer getIndActuacion() {
        return indActuacion;
    }

    /**
     * @param indActuacion
     *            the indActuacion to set
     */
    public void setIndActuacion(Integer indActuacion) {
        this.indActuacion = indActuacion;
    }

    /**
     * @return the factura
     */
    public FacturaBIDTO getFactura() {
        return factura;
    }

    /**
     * @param factura
     *            the factura to set
     */
    public void setFactura(FacturaBIDTO factura) {
        this.factura = factura;
    }

    /**
     * @return the numMinutoslibres
     */
    public Long getNumMinutoslibres() {
        return numMinutoslibres;
    }

    /**
     * @param numMinutoslibres
     *            the numMinutoslibres to set
     */
    public void setNumMinutoslibres(Long numMinutoslibres) {
        this.numMinutoslibres = numMinutoslibres;
    }

    /**
     * @return the txtTerminal
     */
    public String getTxtTerminal() {
        return txtTerminal;
    }

    /**
     * @param txtTerminal
     *            the txtTerminal to set
     */
    public void setTxtTerminal(String txtTerminal) {
        this.txtTerminal = txtTerminal;
    }

    /**
     * @return the servicios
     */
    public List<AbonadosServicioBIDTO> getServicios() {
        return servicios;
    }

    /**
     * @param servicios
     *            the servicios to set
     */
    public void setServicios(List<AbonadosServicioBIDTO> servicios) {
        this.servicios = servicios;
    }

    /**
     * @return the fecOperacion
     */
    public Date getFecOperacion() {
        return fecOperacion;
    }

    /**
     * @param fecOperacion
     *            the fecOperacion to set
     */
    public void setFecOperacion(Date fecOperacion) {
        this.fecOperacion = fecOperacion;
    }

    /**
     * @return the indActuacionOld
     */
    public Integer getIndActuacionOld() {
        return indActuacionOld;
    }

    /**
     * @param indActuacionOld
     *            the indActuacionOld to set
     */
    public void setIndActuacionOld(Integer indActuacionOld) {
        this.indActuacionOld = indActuacionOld;
    }

}
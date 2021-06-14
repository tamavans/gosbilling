package es.gossan.gosbilling.facturas.bi.dto;

import java.util.List;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.cobros.co.dto.ConceptosCODTO;
import es.gossan.gosbilling.comercial.mk.dto.GRPServicioConceptoDTO;
import es.gossan.gosbilling.ge.dto.ProductoGEDTO;

public class ConceptosBIDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -82173386795641935L;
    /**
     * private Long codConcepto; --> campo id
     * 
     * private String txtConcepto; --> campo name
     **/
    private Long codConceptoOrig;
    private Long tipConcepto; // 1 Impuesto, 2 Descuento, 3 Cargo
    private Long indDebe; // 0 Abono ; 1 Cargo a cliente debe pagar
    private Long codCtacontable;
    private Long codModulo; // --> MOduloCargoEnum "1">Ventas; "2">Tarifacación; "3">Marketing; "4">Facturación; "5">Cobros; "6">Gestión Clientes;
                            // "7">General
    private Long indActivo;
    private Long indAdelantado; // 0 Vencido; 1 Adelantado
    private Long indRedondeoFinal;
    private Long indSinprorrateo;
    private Double importe;

    private ProductoGEDTO producto; // codProducto;
    private ConceptosCODTO conceptoCobros; // codConceptoCobros;

    private List<GRPServicioConceptoDTO> grpservicios;

    /**
     * xDefecto.
     */
    public ConceptosBIDTO() {
    }

    /**
     * id
     */
    public ConceptosBIDTO(Long id) {
        setId(id);
    }

    /**
     * @return the codConceptoOrig
     */
    public Long getCodConceptoOrig() {
        return codConceptoOrig;
    }

    /**
     * @param codConceptoOrig
     *            the codConceptoOrig to set
     */
    public void setCodConceptoOrig(Long codConceptoOrig) {
        this.codConceptoOrig = codConceptoOrig;
    }

    /**
     * @return the tipConcepto
     */
    public Long getTipConcepto() {
        return tipConcepto;
    }

    /**
     * @param tipConcepto
     *            the tipConcepto to set
     */
    public void setTipConcepto(Long tipConcepto) {
        this.tipConcepto = tipConcepto;
    }

    /**
     * @return the producto
     */
    public ProductoGEDTO getProducto() {
        return producto;
    }

    /**
     * @param producto
     *            the producto to set
     */
    public void setProducto(ProductoGEDTO producto) {
        this.producto = producto;
    }

    /**
     * @return the indDebe
     */
    public Long getIndDebe() {
        return indDebe;
    }

    /**
     * @param indDebe
     *            the indDebe to set
     */
    public void setIndDebe(Long indDebe) {
        this.indDebe = indDebe;
    }

    /**
     * @return the codCtacontable
     */
    public Long getCodCtacontable() {
        return codCtacontable;
    }

    /**
     * @param codCtacontable
     *            the codCtacontable to set
     */
    public void setCodCtacontable(Long codCtacontable) {
        this.codCtacontable = codCtacontable;
    }

    /**
     * @return the codModulo
     */
    public Long getCodModulo() {
        return codModulo;
    }

    /**
     * @param codModulo
     *            the codModulo to set
     */
    public void setCodModulo(Long codModulo) {
        this.codModulo = codModulo;
    }

    /**
     * @return the indActivo
     */
    public Long getIndActivo() {
        return indActivo;
    }

    /**
     * @param indActivo
     *            the indActivo to set
     */
    public void setIndActivo(Long indActivo) {
        this.indActivo = indActivo;
    }

    /**
     * @return the indAdelantado
     */
    public Long getIndAdelantado() {
        return indAdelantado;
    }

    /**
     * @param indAdelantado
     *            the indAdelantado to set
     */
    public void setIndAdelantado(Long indAdelantado) {
        this.indAdelantado = indAdelantado;
    }

    /**
     * @return the conceptoCobros
     */
    public ConceptosCODTO getConceptoCobros() {
        return conceptoCobros;
    }

    /**
     * @param conceptoCobros
     *            the conceptoCobros to set
     */
    public void setConceptoCobros(ConceptosCODTO conceptoCobros) {
        this.conceptoCobros = conceptoCobros;
    }

    /**
     * @return the indRedondeoFinal
     */
    public Long getIndRedondeoFinal() {
        return indRedondeoFinal;
    }

    /**
     * @param indRedondeoFinal
     *            the indRedondeoFinal to set
     */
    public void setIndRedondeoFinal(Long indRedondeoFinal) {
        this.indRedondeoFinal = indRedondeoFinal;
    }

    /**
     * @return the indSinprorrateo
     */
    public Long getIndSinprorrateo() {
        return indSinprorrateo;
    }

    /**
     * @param indSinprorrateo
     *            the indSinprorrateo to set
     */
    public void setIndSinprorrateo(Long indSinprorrateo) {
        this.indSinprorrateo = indSinprorrateo;
    }

    /**
     * @return the bindAdelantado
     */
    public Boolean getBindAdelantado() {
        return indAdelantado != null && indAdelantado.intValue() == 1;
    }

    /**
     * @param bindAdelantado
     *            the bindAdelantado to set
     */
    public void setBindAdelantado(Boolean bindAdelantado) {
        this.indAdelantado = Boolean.TRUE.equals(bindAdelantado) ? 1l : 0l;
    }

    /**
     * @return the cargoAbono
     */
    public Boolean getCargoAbono() {
        return indDebe != null && indDebe.intValue() == 1;
    }

    /**
     * @param cargoAbono
     *            the cargoAbono to set
     */
    public void setCargoAbono(Boolean cargoAbono) {
        this.indDebe = Boolean.TRUE.equals(cargoAbono) ? 1l : 0l;
    }

    /**
     * @return the grpservicios
     */
    public List<GRPServicioConceptoDTO> getGrpservicios() {
        return grpservicios;
    }

    /**
     * @param grpservicios
     *            the grpservicios to set
     */
    public void setGrpservicios(List<GRPServicioConceptoDTO> grpservicios) {
        this.grpservicios = grpservicios;
    }

    public Double getImporte() {
        return importe;
    }

    public void setImporte(Double importe) {
        this.importe = importe;
    }

}

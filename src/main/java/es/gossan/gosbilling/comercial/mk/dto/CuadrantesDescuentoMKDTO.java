package es.gossan.gosbilling.comercial.mk.dto;

import java.util.Date;
import java.util.List;

import es.gossan.core.dto.BasicDTO;

public class CuadrantesDescuentoMKDTO extends BasicDTO {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 7604921187098473562L;

    // id --> private Long codCuadrante;
    // name ---> txtCuadrante;
    private ServiciosMKDTO servicio; // codServicio
    private Date fecDesde; // Fecha inicial del interrvalo en el que esta activo el cuadrante de descuento
    private Date fecHasta; // Fecha final del interrvalo en el que esta activo el cuadrante de descuento
    private Integer indNatural; // Indicador para aplicar el descuento en meses naturales
    private String indTipoRef;
    private String indTipoUmbral; // Modo del umbral: M - Monto o V - Volumne
    private List<RegCuadranteDescuentoMKDTO> regCuadrantes;

    private List<Long> filtroCuad; // filtro para el find no seleccionar aquellos con las id incluidas aquí.
    private List<Long> filtroServicios; // filtro para el find.
    private Date fecVigencia; // filtro para eliminar aquellos registros que quedan fuera de la vigencia de la oferta.
    private Long codAgrupacion; // filtro para no traerme las agrupación sobre la que estoy editando consulta obtenerAgrupacionesCuad

    // atributos para la creación y modificacion de la rejilla
    private Boolean modoDescuento; // forma en la se informa
    private Double desde;
    private Double hasta;
    private Double importe;
    private String tipo;

    public CuadrantesDescuentoMKDTO() {
    }

    /**
     * @return the servicio
     */
    public ServiciosMKDTO getServicio() {
        return servicio;
    }

    /**
     * @param servicio
     *            the servicio to set
     */
    public void setServicio(ServiciosMKDTO servicio) {
        this.servicio = servicio;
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
     * @return the indNatural
     */
    public Integer getIndNatural() {
        return indNatural;
    }

    /**
     * @param indNatural
     *            the indNatural to set
     */
    public void setIndNatural(Integer indNatural) {
        this.indNatural = indNatural;
    }

    /**
     * @return the indTipoRef
     */
    public String getIndTipoRef() {
        return indTipoRef;
    }

    /**
     * @param indTipoRef
     *            the indTipoRef to set
     */
    public void setIndTipoRef(String indTipoRef) {
        this.indTipoRef = indTipoRef;
    }

    /**
     * @return the indTipoUmbral
     */
    public String getIndTipoUmbral() {
        return indTipoUmbral;
    }

    /**
     * @param indTipoUmbral
     *            the indTipoUmbral to set
     */
    public void setIndTipoUmbral(String indTipoUmbral) {
        this.indTipoUmbral = indTipoUmbral;
    }

    /**
     * @return the regCuadrantes
     */
    public List<RegCuadranteDescuentoMKDTO> getRegCuadrantes() {
        return regCuadrantes;
    }

    /**
     * @param regCuadrantes
     *            the regCuadrantes to set
     */
    public void setRegCuadrantes(List<RegCuadranteDescuentoMKDTO> regCuadrantes) {
        this.regCuadrantes = regCuadrantes;
    }

    /**
     * @return the size
     */
    public int getSize() {
        if (regCuadrantes != null) {
            return regCuadrantes.size();
        } else {
            return 0;
        }
    }

    /**
     * @return the filtroServicios
     */
    public List<Long> getFiltroServicios() {
        return filtroServicios;
    }

    /**
     * @param filtroServicios
     *            the filtroServicios to set
     */
    public void setFiltroServicios(List<Long> filtroServicios) {
        this.filtroServicios = filtroServicios;
    }

    /**
     * @return the fecVigencia
     */
    public Date getFecVigencia() {
        return fecVigencia;
    }

    /**
     * @param fecVigencia
     *            the fecVigencia to set
     */
    public void setFecVigencia(Date fecVigencia) {
        this.fecVigencia = fecVigencia;
    }

    /**
     * @return the modoDescuento
     */
    public Boolean getModoDescuento() {
        return modoDescuento;
    }

    /**
     * @param modoDescuento
     *            the modoDescuento to set
     */
    public void setModoDescuento(Boolean modoDescuento) {
        this.modoDescuento = modoDescuento;
    }

    /**
     * @return the desde
     */
    public Double getDesde() {
        return desde;
    }

    /**
     * @param desde
     *            the desde to set
     */
    public void setDesde(Double desde) {
        this.desde = desde;
    }

    /**
     * @return the hasta
     */
    public Double getHasta() {
        return hasta;
    }

    /**
     * @param hasta
     *            the hasta to set
     */
    public void setHasta(Double hasta) {
        this.hasta = hasta;
    }

    /**
     * @return the importe
     */
    public Double getImporte() {
        return importe;
    }

    /**
     * @param importe
     *            the importe to set
     */
    public void setImporte(Double importe) {
        this.importe = importe;
    }

    /**
     * @return the tipo
     */
    public String getTipo() {
        return tipo;
    }

    /**
     * @param tipo
     *            the tipo to set
     */
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    /**
     * @return the filtroCuad
     */
    public List<Long> getFiltroCuad() {
        return filtroCuad;
    }

    /**
     * @param filtroCuad
     *            the filtroCuad to set
     */
    public void setFiltroCuad(List<Long> filtroCuad) {
        this.filtroCuad = filtroCuad;
    }

    /**
     * @return the codAgrupacion
     */
    public Long getCodAgrupacion() {
        return codAgrupacion;
    }

    /**
     * @param codAgrupacion
     *            the codAgrupacion to set
     */
    public void setCodAgrupacion(Long codAgrupacion) {
        this.codAgrupacion = codAgrupacion;
    }

}
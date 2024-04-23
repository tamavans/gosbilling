package es.gossan.gosbilling.abonado.cc.dto;

import java.util.Date;
import java.util.List;
import java.util.Objects;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVArticulosCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVStocksAtributosCCDTO;
import es.gossan.gosbilling.facturas.bi.dto.CargosBIDTO;
import jakarta.faces.model.SelectItem;

public class AbonadoArticuloCCDTO extends BasicDTO {

    private static final long serialVersionUID = 4931077129959309027L;

    /**
     * private Long codSec; --> id
     **/
    private AbonadosCCDTO abonado;
    private IVArticulosCCDTO articulo;
    private String refArticulo;
    private String numSerie;
    private CargosBIDTO cargosExtra;
    private Double numUnidades;
    private Date fecInst;
    private Date fecDesinst;
    private Integer indSnmpCiclico;
    private Long numSegundosCiclo;
    private Date fecUltimaEjecucion;
    private Integer boolPermiteTimeOut;
    private String txtAlias;
    private String txtAgrupacionUmbrales;
    private Long numReintentosSnmp;
    private Long codUltimaAlarma;
    private Long notCodArticulo; // Filtra para no traerse aqullos articulos cuyo id se especifique. Find
    private boolean deshabilitado = false; // Un abonado articulo está deshabilitado cuando tiene informado una fecha fin y el valor se ha leido de
                                           // bbdd.
    private transient boolean recuperable = false;
    private transient boolean enstock = false;
    private Long codAlmacen;
    private IVStocksAtributosCCDTO equipo = null; // Equipo con el que es asociado el abonado
    private transient boolean baja; // Indica que ha sido marcado como baja del sistema.
    private transient List<SelectItem> valuesRefs;
    private transient Boolean articuloIdentificaAbonado = null;
    private List<Long> articulosAFiltrar = null;

    public AbonadoArticuloCCDTO() {
        baja = false;
        deshabilitado = false;
        cargosExtra = new CargosBIDTO();
    }

    public AbonadoArticuloCCDTO(Long codAbonado) {
        this();
        abonado = new AbonadosCCDTO(codAbonado);
    }

    public AbonadoArticuloCCDTO(Long codAbonado, Long codArticulo, Long codSec) {
        this();
        abonado = new AbonadosCCDTO(codAbonado);
        articulo = new IVArticulosCCDTO(codArticulo, null);
        this.setId(codSec);
    }

    public AbonadoArticuloCCDTO setAbonadoObject(AbonadosCCDTO abonado) {
        this.abonado = abonado;
        return this;
    }

    public AbonadosCCDTO getAbonado() {
        return abonado;
    }

    public void setAbonado(AbonadosCCDTO abonado) {
        this.abonado = abonado;
    }

    public IVArticulosCCDTO getArticulo() {
        return articulo;
    }

    public void setArticulo(IVArticulosCCDTO articulo) {
        this.articulo = articulo;
    }

    public String getRefArticulo() {
        return refArticulo;
    }

    public void setRefArticulo(String refArticulo) {
        this.refArticulo = refArticulo;
    }

    public String getNumSerie() {
        return numSerie;
    }

    public void setNumSerie(String numSerie) {
        this.numSerie = numSerie;
    }

    public Date getFecInst() {
        return fecInst;
    }

    public void setFecInst(Date fecInst) {
        this.fecInst = fecInst;
    }

    public Date getFecDesinst() {
        return fecDesinst;
    }

    public void setFecDesinst(Date fecDesinst) {
        this.fecDesinst = fecDesinst;
    }

    public Integer getIndSnmpCiclico() {
        return indSnmpCiclico;
    }

    public void setIndSnmpCiclico(Integer indSnmpCiclico) {
        this.indSnmpCiclico = indSnmpCiclico;
    }

    public Long getNumSegundosCiclo() {
        return numSegundosCiclo;
    }

    public void setNumSegundosCiclo(Long numSegundosCiclo) {
        this.numSegundosCiclo = numSegundosCiclo;
    }

    public Date getFecUltimaEjecucion() {
        return fecUltimaEjecucion;
    }

    public void setFecUltimaEjecucion(Date fecUltimaEjecucion) {
        this.fecUltimaEjecucion = fecUltimaEjecucion;
    }

    public Integer getBoolPermiteTimeOut() {
        return boolPermiteTimeOut;
    }

    public void setBoolPermiteTimeOut(Integer boolPermiteTimeOut) {
        this.boolPermiteTimeOut = boolPermiteTimeOut;
    }

    public String getTxtAlias() {
        return txtAlias;
    }

    public void setTxtAlias(String txtAlias) {
        this.txtAlias = txtAlias;
    }

    public String getTxtAgrupacionUmbrales() {
        return txtAgrupacionUmbrales;
    }

    public void setTxtAgrupacionUmbrales(String txtAgrupacionUmbrales) {
        this.txtAgrupacionUmbrales = txtAgrupacionUmbrales;
    }

    public Long getNumReintentosSnmp() {
        return numReintentosSnmp;
    }

    public void setNumReintentosSnmp(Long numReintentosSnmp) {
        this.numReintentosSnmp = numReintentosSnmp;
    }

    public Long getCodUltimaAlarma() {
        return codUltimaAlarma;
    }

    public void setCodUltimaAlarma(Long codUltimaAlarma) {
        this.codUltimaAlarma = codUltimaAlarma;
    }

    public boolean isBindSnmpCiclico() {
        return (indSnmpCiclico != null && indSnmpCiclico.intValue() == 1);
    }

    public void setBindSnmpCiclico(boolean bindSnmpCiclico) {
        this.indSnmpCiclico = bindSnmpCiclico ? 1 : 0;
    }

    public boolean isBboolPermiteTimeOut() {
        return (boolPermiteTimeOut != null && boolPermiteTimeOut.intValue() == 1);
    }

    public void setBboolPermiteTimeOut(boolean bboolPermiteTimeOut) {
        this.boolPermiteTimeOut = bboolPermiteTimeOut ? 1 : 0;
    }

    public boolean isBaja() {
        return baja;
    }

    public void setBaja(boolean baja) {
        this.baja = baja;
    }

    public IVStocksAtributosCCDTO getEquipo() {
        return equipo;
    }

    public void setEquipo(IVStocksAtributosCCDTO equipo) {
        this.equipo = equipo;
    }

    public List<SelectItem> getValuesRefs() {
        return valuesRefs;
    }

    public void setValuesRefs(List<SelectItem> valuesRefs) {
        this.valuesRefs = valuesRefs;
    }

    public boolean isDeshabilitado() {
        return deshabilitado;
    }

    public void setDeshabilitado(boolean deshabilitado) {
        this.deshabilitado = deshabilitado;
    }

    public Long getNotCodArticulo() {
        return notCodArticulo;
    }

    public void setNotCodArticulo(Long notCodArticulo) {
        this.notCodArticulo = notCodArticulo;
    }

    @Override
    public int hashCode() {
        return Objects.hash( //
                (abonado != null && abonado.getId() != null) ? abonado.getId() : null, //
                (articulo != null && this.articulo.getId() != null) ? articulo.getId() : null, //
                getId(), //
                numSerie, //
                refArticulo, //
                txtAlias, //
                fecInst, //
                fecDesinst);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        AbonadoArticuloCCDTO abonadoArticulo = (AbonadoArticuloCCDTO) o;

        return abonado != null //
                && abonado.getId() != null //
                && abonadoArticulo.getAbonado() != null //
                && abonadoArticulo.getAbonado().getId() != null //
                && Objects.equals(abonado.getId(), abonadoArticulo.getAbonado().getId()) //
                && articulo != null //
                && articulo.getId() != null//
                && abonadoArticulo.getArticulo() != null //
                && abonadoArticulo.getArticulo().getId() != null//
                && Objects.equals(articulo.getId(), abonadoArticulo.getArticulo().getId()) //
                && Objects.equals(getId(), abonadoArticulo.getId()) //
                && Objects.equals(numSerie, abonadoArticulo.getNumSerie()) //
                && Objects.equals(refArticulo, abonadoArticulo.getRefArticulo()) //
                && Objects.equals(txtAlias, abonadoArticulo.getTxtAlias()) //
                && Objects.equals(fecInst, abonadoArticulo.getFecInst()) //
                && Objects.equals(fecDesinst, abonadoArticulo.getFecDesinst());
    }

    public Double getNumUnidades() {
        return numUnidades;
    }

    public void setNumUnidades(Double numUnidades) {
        this.numUnidades = numUnidades;
    }

    public CargosBIDTO getCargosExtra() {
        return cargosExtra;
    }

    public void setCargosExtra(CargosBIDTO cargosExtra) {
        this.cargosExtra = cargosExtra;
    }

    public final boolean isRecuperable() {
        return recuperable;
    }

    public final void setRecuperable(boolean recuperable) {
        this.recuperable = recuperable;
    }

    public final boolean isEnstock() {
        return enstock;
    }

    public final void setEnstock(boolean enstock) {
        this.enstock = enstock;
    }

    public final Long getCodAlmacen() {
        return codAlmacen;
    }

    public final void setCodAlmacen(Long codAlmacen) {
        this.codAlmacen = codAlmacen;
    }

    public Boolean getArticuloIdentificaAbonado() {
        return articuloIdentificaAbonado;
    }

    public void setArticuloIdentificaAbonado(Boolean articuloIdentificaAbonado) {
        this.articuloIdentificaAbonado = articuloIdentificaAbonado;
    }

    public List<Long> getArticulosAFiltrar() {
        return articulosAFiltrar;
    }

    public void setArticulosAFiltrar(List<Long> articulosAFiltrar) {
        this.articulosAFiltrar = articulosAFiltrar;
    }

}
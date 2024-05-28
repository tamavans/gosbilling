package es.gossan.gosbilling.abonado.cc.dto;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.dto.BasicDTO;
import es.gossan.core.utils.Constantes;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.almacen.cc.dto.IVCTOAbonadoCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.comercial.mk.dto.AgrupacionesMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import es.gossan.gosbilling.facturas.bi.dto.CiclosBIDTO;
import es.gossan.gosbilling.ge.dto.TecnologiaGEDTO;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasPasosSPDTO;
import es.gossan.gosbilling.tarificacion.ra.dto.PatDescuLlamMKRADTO;
import es.gossan.gosbilling.tarificacion.ra.dto.PlanTarifRADTO;

public class AbonadosCCDTO extends BasicDTO {

    private static final long serialVersionUID = 7615079067546431937L;

    /**
     * private Long codAbonado; --> super id.
     */

    private Long codSec;
    private Long codAbonadoPadre;
    private String txtAlias;
    private String txtTerminal;
    private String txtObservaciones;
    private Date fecAlta;
    private Date fecBaja;
    private Date fecInstalacion;
    private Date fechaOperacion;
    private Date fecDesde;
    private Date fecHasta;
    private Integer indSnmp = 0;
    private Integer codPrepago = 0;
    private Long numMinutoslibres;
    private Boolean modificado = null; // indica si el abonado ha sido modfiicado trás ejecutar el metodo doModify
    private Integer indCtafacturable = 1;
    private ClienteCCDTO cliente;
    private DireccionCCDTO direccion;
    private TecnologiaGEDTO tecnologia;
    private CiclosBIDTO ciclo;
    private PaquetesMKDTO paquete;
    private AgrupacionesMKDTO agrupaciones;
    private PlanTarifRADTO planTarifario;
    @Deprecated
    private PatDescuLlamMKRADTO descuentoTarifario;
    private List<AbonadoAtributoCCDTO> atributos;
    private List<AbonadoAtributoCCDTO> atributosEliminar;
    private List<AbonadoServicioCCDTO> servicios;
    private Integer prStatus;
    private Integer lockStatus;
    private List<AbonadoArticuloCCDTO> articulos;
    private List<AbonadosDescTarifCCDTO> descuentosTarif;
    private List<AbonadosDescTarifCCDTO> eliminarDescuentos;
    private boolean historico = false;
    private String localidad;
    private Long codLocalidad;
    private Long codProvincia;
    private String calle;
    private String postal;
    private Integer filtroFechaServicio = 0;
    private Integer tipoServicio; // null --> todos, 0 opcional, 1 obligatorios.
    private Date fecAltaServicio;
    private Date fecBajaServicio;
    private Date fecHastaServicio;
    private Integer filtroFechaArticulo = 0;
    private Date fecHastaInstalacion;
    private Long codServicio;
    private Long codArticulo;
    private String nserie;
    private String nreferencia;
    private Integer filtroFechaAltaBaja = 0;
    private Integer indFacturacion = null;
    private Long codPassToken; // tiempo en ms del último cambio del abonado.
    private Long codPassTokenSave; // tiempo en ms del último cambio del abonado.
    private AbonadoObsCCDTO abonadoObs;
    private List<AbonadoObsCCDTO> observaciones = null;
    private List<AbonadoConsumoMinimoCCDTO> consumosMinimos;
    private List<AbonadoConsumoMinimoCCDTO> consumosMinimosBorrar;
    private Long limiteQuery = null;// limita los resultados de la query fineGranular
    private List<Long> fpaquetes = null;// filtra por varios paquetes en la query fineGranular
    private List<Long> fservicios = null;// filtra por varios servicios en la query fineGranular
    private Long codAtributo = null;// filtra por varios servicios en la query fineGranular
    private String txtAtributo = null;// filtra por varios servicios en la query fineGranular
    private Date fecInstalacionDesde;// filtrar la fec de instalación desde
    private Date fecInstalacionHasta; // filtar la fec de instalación hasta
    private Date fecInstalacionArticuloDesde;// filtrar la fec de instalación desde
    private Date fecInstalacionArticuloHasta; // filtar la fec de instalación hasta
    private Integer filtroFechaInstall; // filtro para la fecha de instalación / o sin instalar
    private List<AbonadoServicioCCDTO> serviciosBorrados = null;
    private boolean modoCompatibilidad;
    private Long oldCodCliente; // código de cliente antes del cambio.
    private Double impPrecio;// coste total del abono (no incluye llamadas)
    private Double impIVA;// iva aplicado
    private Boolean modoDescuentoTarifario = null;
    private Integer codProvision; //
    private String idProvision;
    private Long codComercial;
    private IVCTOAbonadoCCDTO cto;
    private PenalizacionAbonadoCCDTO penalizacion;
    private List<AbonadosCCDTO> subscribersChild;
    private Boolean propagateMQ = null;
    private AbonadoGolixCCDTO abonadoGolix;
    private AbonadoGolixVoipCCDTO abonadoGolixVoip;

    private List<IncidenciasPasosSPDTO> notificaciones = null;

    public AbonadosCCDTO() {

    }

    public AbonadosCCDTO(Long id) {
        setId(id);
    }

    public AbonadosCCDTO(Long id, Long codSec) {
        this(id);
        this.codSec = codSec;
    }

    public AbonadosCCDTO setClienteObject(ClienteCCDTO cliente) {
        setCliente(cliente);
        return this;
    }

    public AbonadosCCDTO addCodSec(Long codSec) {
        this.setCodSec(codSec);
        return this;
    }

    public AbonadosCCDTO setTxtTerminalObject(String txtTerminal) {
        this.setTxtTerminal(txtTerminal);
        return this;
    }

    public boolean isInstalled() {
        return fecInstalacion != null && (hasPackage() || hasRate());
    }

    public boolean hasPackage() {
        return paquete != null && paquete.getId() != null;
    }

    public boolean hasRate() {
        return planTarifario != null && !StringUtils.isBlank(planTarifario.getCodPlantarif());
    }

    @Override
    public boolean equals(Object objeto) {
        AbonadosCCDTO abonado = null;

        if (this == objeto) {
            return true;
        }
        if (objeto == null) {
            return false;
        }

        if (this.getClass() != objeto.getClass()) {
            return false;
        }

        abonado = this.getClass().cast(objeto);
        if (UtilsEnum.instance.equalsObject(this.getId(), abonado.getId())) {
            if (UtilsEnum.instance.equalsObject(this.getCodSec(), abonado.getCodSec())) {
                if (StringUtils.equals(this.getTxtAlias(), abonado.getTxtAlias())) {
                    if (StringUtils.equals(this.getTxtTerminal(), abonado.getTxtTerminal())) {
                        if (StringUtils.equals(this.getTxtObservaciones(), abonado.getTxtObservaciones())) {
                            if (UtilsEnum.instance.equalsObject(this.fecAlta, abonado.getFecAlta())) {
                                if (UtilsEnum.instance.equalsObject(this.fecBaja, abonado.getFecBaja())) {
                                    if (UtilsEnum.instance.equalsObject(this.fecInstalacion, abonado.getFecInstalacion())) {
                                        if (UtilsEnum.instance.equalsObject(this.fecDesde, abonado.getFecDesde())) {
                                            if (UtilsEnum.instance.equalsObject(this.fecHasta, abonado.getFecHasta())) {
                                                if (UtilsEnum.instance.equalsObject(this.indSnmp, abonado.getIndSnmp())) {
                                                    if (UtilsEnum.instance.equalsObject(this.codPrepago, abonado.getCodPrepago())) {
                                                        if (UtilsEnum.instance.equalsObject(this.numMinutoslibres, abonado.getNumMinutoslibres())) {
                                                            if (UtilsEnum.instance.equalsObject(this.indCtafacturable,
                                                                    abonado.getIndCtafacturable())) {
                                                                if (UtilsEnum.instance.equalsBASICDTO(this.cliente, abonado.getCliente())) {
                                                                    if (UtilsEnum.instance.equalsBASICDTO(this.direccion, abonado.getDireccion())) {
                                                                        if (UtilsEnum.instance.equalsBASICDTO(this.tecnologia, abonado.tecnologia)) {
                                                                            if (UtilsEnum.instance.equalsBASICDTO(this.ciclo, abonado.getCiclo())) {
                                                                                if (UtilsEnum.instance.equalsBASICDTO(this.paquete,
                                                                                        abonado.paquete)) {
                                                                                    if (UtilsEnum.instance.equalsBASICDTO(this.agrupaciones,
                                                                                            abonado.getAgrupaciones())) {
                                                                                        if (UtilsEnum.instance.equalsObject(this.codProvision,
                                                                                                abonado.codProvision)) {
                                                                                            if (UtilsEnum.instance.equalsBASICDTO(this.planTarifario,
                                                                                                    abonado.getPlanTarifario())) {
                                                                                                if (UtilsEnum.instance.equalsObject(
                                                                                                        this.getCodAbonadoPadre(),
                                                                                                        abonado.getCodAbonadoPadre())) {
                                                                                                    if (UtilsEnum.instance.equalsObject(
                                                                                                            this.getPrStatus(),
                                                                                                            abonado.getPrStatus())) {
                                                                                                        if (UtilsEnum.instance.equalsBASICDTO(
                                                                                                                this.descuentoTarifario,
                                                                                                                abonado.getDescuentoTarifario())) {
                                                                                                            if (UtilsEnum.instance.equalsObject(
                                                                                                                    this.getCodComercial(),
                                                                                                                    abonado.getCodComercial())) {
                                                                                                                if (UtilsEnum.instance.equalsObject(
                                                                                                                        this.getLockStatus(),
                                                                                                                        abonado.getLockStatus())) {
                                                                                                                    if (this.descuentosTarif == abonado
                                                                                                                            .getDescuentosTarif()) {
                                                                                                                        return true;
                                                                                                                    } else {
                                                                                                                        if (this.descuentosTarif != null
                                                                                                                                && abonado
                                                                                                                                        .getDescuentosTarif() != null
                                                                                                                                && this.descuentosTarif
                                                                                                                                        .size() == abonado
                                                                                                                                                .getDescuentosTarif()
                                                                                                                                                .size()) {
                                                                                                                            for (int i = 0,
                                                                                                                                    max = this.descuentosTarif
                                                                                                                                            .size(); i < max; i++) {
                                                                                                                                this.descuentosTarif
                                                                                                                                        .get(i)
                                                                                                                                        .setAbonado(
                                                                                                                                                this);
                                                                                                                                if (!this.descuentosTarif
                                                                                                                                        .get(i)
                                                                                                                                        .equals(abonado
                                                                                                                                                .getDescuentosTarif()
                                                                                                                                                .get(i))) {
                                                                                                                                    return false;
                                                                                                                                }
                                                                                                                            }
                                                                                                                            return true;
                                                                                                                        }
                                                                                                                    }
                                                                                                                }
                                                                                                            }
                                                                                                        }
                                                                                                    }
                                                                                                }
                                                                                            }
                                                                                        }
                                                                                    }
                                                                                }
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    @Override
    public String toString() {
        StringBuilder sbuild = new StringBuilder();
        SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.SHORT);

        sbuild.append("#id:" + getId());
        sbuild.append("#sec:" + getCodSec());
        sbuild.append("#terminal:" + txtTerminal);
        sbuild.append("#alias:" + txtAlias);
        sbuild.append("#falta:" + (fecAlta != null ? sdf.format(fecAlta) : ""));

        if (fecBaja != null)
            sbuild.append("#fbaja:" + sdf.format(fecBaja));

        if (fecInstalacion != null)
            sbuild.append("#finstall:" + sdf.format(fecInstalacion));

        if (fecHasta != null)
            sbuild.append("#fhasta:" + sdf.format(fecHasta));

        if (fecDesde != null)
            sbuild.append("#fdesde:" + sdf.format(fecDesde));

        if (codPrepago != null)
            sbuild.append("#Prepago:" + codPrepago.longValue());

        if (direccion != null)
            sbuild.append("#Dir:" + direccion.getId());

        if (ciclo != null)
            sbuild.append("#Ciclo:" + ciclo.getId());

        if (paquete != null)
            sbuild.append("#Paq:" + paquete.getId());

        if (planTarifario != null)
            sbuild.append("#Plant:" + planTarifario.getId());

        if (agrupaciones != null)
            sbuild.append("#AgrupDesc:" + agrupaciones.getId());

        if (descuentoTarifario != null) {

            sbuild.append("#desctarif:");
            if (descuentosTarif != null) {
                for (AbonadosDescTarifCCDTO item : descuentosTarif) {
                    if (item.getDescuento() != null) {
                        sbuild.append(String.valueOf(item.getDescuento().getId()) + ",");
                    }
                }
            }
        }

        return sbuild.toString();
    }

    public void addAttribute(Long attributeId, String value) {
        addAttribute(new AbonadoAtributoCCDTO(getId(), attributeId, value));
    }

    public void addAttribute(AbonadoAtributoCCDTO attribute) {
        if (this.atributos == null)
            atributos = new ArrayList<>();
        atributos.add(attribute);
    }

    public Optional<String> getAttribute(long attributeId) {
        if (this.atributos != null && !atributos.isEmpty())
            for (AbonadoAtributoCCDTO attr : atributos)
                if (attr.getAtributo().getId().equals(attributeId)) {
                    if (!StringUtils.isBlank(attr.getValue())) {
                        return Optional.of(attr.getValue());
                    }
                    break;
                }
        return Optional.empty();
    }

    public Map<Long, String> getAttributeMap() {
        if (this.atributos == null)
            return Collections.emptyMap();

        Map<Long, String> map = new TreeMap<>();
        for (AbonadoAtributoCCDTO attr : this.atributos) {
            map.put(attr.getAtributo().getId(), attr.getValue());
        }
        return map;
    }

    public void setBcodPrepago(boolean codigo) {
        codPrepago = (codigo) ? 1 : 0;
    }

    public boolean isBcodPrepago() {
        return (codPrepago != null && codPrepago.intValue() == 1);
    }

    public Long getCodSec() {
        return codSec;
    }

    public void setCodSec(Long codSec) {
        this.codSec = codSec;
    }

    public String getTxtTerminal() {
        return txtTerminal;
    }

    public void setTxtTerminal(String txtTerminal) {
        this.txtTerminal = txtTerminal;
    }

    public String getIdProvision() {
        return idProvision;
    }

    public void setIdProvision(String idProvision) {
        this.idProvision = idProvision;
    }

    public DireccionCCDTO getDireccion() {
        return direccion;
    }

    public void setDireccion(DireccionCCDTO direccion) {
        this.direccion = direccion;
    }

    public Date getFecAlta() {
        return fecAlta;
    }

    public void setFecAlta(Date fecAlta) {
        this.fecAlta = fecAlta;
    }

    public Date getFecBaja() {
        return fecBaja;
    }

    public void setFecBaja(Date fecBaja) {
        this.fecBaja = fecBaja;
    }

    public Date getFecInstalacion() {
        return fecInstalacion;
    }

    public void setFecInstalacion(Date fecInstalacion) {
        this.fecInstalacion = fecInstalacion;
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

    public PaquetesMKDTO getPaquete() {
        return paquete;
    }

    public void setPaquete(PaquetesMKDTO paquete) {
        this.paquete = paquete;
    }

    public String getTxtObservaciones() {
        return txtObservaciones;
    }

    public void setTxtObservaciones(String txtObservaciones) {
        this.txtObservaciones = txtObservaciones;
    }

    public Integer getIndSnmp() {
        return indSnmp;
    }

    public void setIndSnmp(Integer indSnmp) {
        this.indSnmp = indSnmp;
    }

    public Integer getCodPrepago() {
        return codPrepago;
    }

    public void setCodPrepago(Integer codPrepago) {
        this.codPrepago = codPrepago;
    }

    public String getTxtAlias() {
        return txtAlias;
    }

    public void setTxtAlias(String txtAlias) {
        this.txtAlias = txtAlias;
    }

    public Long getNumMinutoslibres() {
        return numMinutoslibres;
    }

    public void setNumMinutoslibres(Long numMinutoslibres) {
        this.numMinutoslibres = numMinutoslibres;
    }

    public Integer getIndCtafacturable() {
        return indCtafacturable;
    }

    public void setIndCtafacturable(Integer indCtafacturable) {
        this.indCtafacturable = indCtafacturable;
    }

    public ClienteCCDTO getCliente() {
        return cliente;
    }

    public void setCliente(ClienteCCDTO cliente) {
        this.cliente = cliente;
    }

    public TecnologiaGEDTO getTecnologia() {
        return tecnologia;
    }

    public void setTecnologia(TecnologiaGEDTO tecnologia) {
        this.tecnologia = tecnologia;
    }

    public CiclosBIDTO getCiclo() {
        return ciclo;
    }

    public void setCiclo(CiclosBIDTO ciclo) {
        this.ciclo = ciclo;
    }

    public AgrupacionesMKDTO getAgrupaciones() {
        return agrupaciones;
    }

    public void setAgrupaciones(AgrupacionesMKDTO agrupaciones) {
        this.agrupaciones = agrupaciones;
    }

    public PlanTarifRADTO getPlanTarifario() {
        return planTarifario;
    }

    public void setPlanTarifario(PlanTarifRADTO planTarifario) {
        this.planTarifario = planTarifario;
    }

    @Deprecated
    public PatDescuLlamMKRADTO getDescuentoTarifario() {
        return descuentoTarifario;
    }

    @Deprecated
    public void setDescuentoTarifario(PatDescuLlamMKRADTO descuentoTarifario) {
        this.descuentoTarifario = descuentoTarifario;
    }

    public boolean isHistorico() {
        return historico;
    }

    public void setHistorico(boolean historico) {
        this.historico = historico;
    }

    public Date getFechaOperacion() {
        return fechaOperacion;
    }

    public void setFechaOperacion(Date fechaOperacion) {
        this.fechaOperacion = fechaOperacion;
    }

    public List<AbonadoAtributoCCDTO> getAtributos() {
        return atributos;
    }

    public void setAtributos(List<AbonadoAtributoCCDTO> atributos) {
        this.atributos = atributos;
    }

    public List<AbonadoServicioCCDTO> getServicios() {
        return servicios;
    }

    public void setServicios(List<AbonadoServicioCCDTO> servicios) {
        this.servicios = servicios;
    }

    public List<AbonadoArticuloCCDTO> getArticulos() {
        return articulos;
    }

    public void setArticulos(List<AbonadoArticuloCCDTO> articulos) {
        this.articulos = articulos;
    }

    public String getLocalidad() {
        return localidad;
    }

    public void setLocalidad(String localidad) {
        this.localidad = localidad;
    }

    public String getCalle() {
        return calle;
    }

    public void setCalle(String calle) {
        this.calle = calle;
    }

    public String getPostal() {
        return postal;
    }

    public void setPostal(String postal) {
        this.postal = postal;
    }

    public Integer getFiltroFechaServicio() {
        return filtroFechaServicio;
    }

    public void setFiltroFechaServicio(Integer filtroFechaServicio) {
        this.filtroFechaServicio = filtroFechaServicio;
    }

    public Integer getTipoServicio() {
        return tipoServicio;
    }

    public void setTipoServicio(Integer tipoServicio) {
        this.tipoServicio = tipoServicio;
    }

    public Date getFecAltaServicio() {
        return fecAltaServicio;
    }

    public void setFecAltaServicio(Date fecAltaServicio) {
        this.fecAltaServicio = fecAltaServicio;
    }

    public Date getFecBajaServicio() {
        return fecBajaServicio;
    }

    public void setFecBajaServicio(Date fecBajaServicio) {
        this.fecBajaServicio = fecBajaServicio;
    }

    public Date getFecHastaServicio() {
        return fecHastaServicio;
    }

    public void setFecHastaServicio(Date fecHastaServicio) {
        this.fecHastaServicio = fecHastaServicio;
    }

    public Long getCodServicio() {
        return codServicio;
    }

    public void setCodServicio(Long codServicio) {
        this.codServicio = codServicio;
    }

    public Integer getFiltroFechaArticulo() {
        return filtroFechaArticulo;
    }

    public void setFiltroFechaArticulo(Integer filtroFechaArticulo) {
        this.filtroFechaArticulo = filtroFechaArticulo;
    }

    public Date getFecHastaInstalacion() {
        return fecHastaInstalacion;
    }

    public void setFecHastaInstalacion(Date fecHastaInstalacion) {
        this.fecHastaInstalacion = fecHastaInstalacion;
    }

    public Long getCodArticulo() {
        return codArticulo;
    }

    public void setCodArticulo(Long codArticulo) {
        this.codArticulo = codArticulo;
    }

    public String getNserie() {
        return nserie;
    }

    public void setNserie(String nserie) {
        this.nserie = nserie;
    }

    public String getNreferencia() {
        return nreferencia;
    }

    public void setNreferencia(String nreferencia) {
        this.nreferencia = nreferencia;
    }

    public Integer getFiltroFechaAltaBaja() {
        return filtroFechaAltaBaja;
    }

    public void setFiltroFechaAltaBaja(Integer filtroFechaAltaBaja) {
        this.filtroFechaAltaBaja = filtroFechaAltaBaja;
    }

    public List<AbonadosDescTarifCCDTO> getDescuentosTarif() {
        return descuentosTarif;
    }

    public void setDescuentosTarif(List<AbonadosDescTarifCCDTO> descuentosTarif) {
        this.descuentosTarif = descuentosTarif;
    }

    public List<AbonadosDescTarifCCDTO> getEliminarDescuentos() {
        return eliminarDescuentos;
    }

    public void setEliminarDescuentos(List<AbonadosDescTarifCCDTO> eliminarDescuentos) {
        this.eliminarDescuentos = eliminarDescuentos;
    }

    public AbonadoObsCCDTO getAbonadoObs() {
        return abonadoObs;
    }

    public void setAbonadoObs(AbonadoObsCCDTO abonadoObs) {
        this.abonadoObs = abonadoObs;
    }

    public Integer getIndFacturacion() {
        return indFacturacion;
    }

    public void setIndFacturacion(Integer indFacturacion) {
        this.indFacturacion = indFacturacion;
    }

    public List<AbonadoObsCCDTO> getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(List<AbonadoObsCCDTO> observaciones) {
        this.observaciones = observaciones;
    }

    public Long getCodLocalidad() {
        return codLocalidad;
    }

    public void setCodLocalidad(Long codLocalidad) {
        this.codLocalidad = codLocalidad;
    }

    public String getTxtStyleClassBaja() {
        return fecBaja != null ? "titulo-rojo" : "";
    }

    public List<AbonadoConsumoMinimoCCDTO> getConsumosMinimos() {
        return consumosMinimos;
    }

    public void setConsumosMinimos(List<AbonadoConsumoMinimoCCDTO> consumosMinimos) {
        this.consumosMinimos = consumosMinimos;
    }

    public List<AbonadoConsumoMinimoCCDTO> getConsumosMinimosBorrar() {
        return consumosMinimosBorrar;
    }

    public void setConsumosMinimosBorrar(List<AbonadoConsumoMinimoCCDTO> consumosMinimosBorrar) {
        this.consumosMinimosBorrar = consumosMinimosBorrar;
    }

    public Long getLimiteQuery() {
        return limiteQuery;
    }

    public void setLimiteQuery(Long limiteQuery) {
        this.limiteQuery = limiteQuery;
    }

    public List<Long> getFpaquetes() {
        return fpaquetes;
    }

    public void setFpaquetes(List<Long> fpaquetes) {
        this.fpaquetes = fpaquetes;
    }

    public List<Long> getFservicios() {
        return fservicios;
    }

    public void setFservicios(List<Long> fservicios) {
        this.fservicios = fservicios;
    }

    public Long getCodAtributo() {
        return codAtributo;
    }

    public void setCodAtributo(Long codAtributo) {
        this.codAtributo = codAtributo;
    }

    public String getTxtAtributo() {
        return txtAtributo;
    }

    public void setTxtAtributo(String txtAtributo) {
        this.txtAtributo = txtAtributo;
    }

    public Date getFecInstalacionDesde() {
        return fecInstalacionDesde;
    }

    public void setFecInstalacionDesde(Date fecInstalacionDesde) {
        this.fecInstalacionDesde = fecInstalacionDesde;
    }

    public Date getFecInstalacionHasta() {
        return fecInstalacionHasta;
    }

    public void setFecInstalacionHasta(Date fecInstalacionHasta) {
        this.fecInstalacionHasta = fecInstalacionHasta;
    }

    public Boolean getModificado() {
        return modificado;
    }

    public void setModificado(Boolean modificado) {
        this.modificado = modificado;
    }

    public Integer getFiltroFechaInstall() {
        return filtroFechaInstall;
    }

    public void setFiltroFechaInstall(Integer filtroFechaInstall) {
        this.filtroFechaInstall = filtroFechaInstall;
    }

    public boolean isModoCompatibilidad() {
        return modoCompatibilidad;
    }

    public void setModoCompatibilidad(boolean modoCompatibilidad) {
        this.modoCompatibilidad = modoCompatibilidad;
    }

    public Long getOldCodCliente() {
        return oldCodCliente;
    }

    public void setOldCodCliente(Long oldCodCliente) {
        this.oldCodCliente = oldCodCliente;
    }

    public final List<AbonadoServicioCCDTO> getServiciosBorrados() {
        return serviciosBorrados;
    }

    public final void setServiciosBorrados(List<AbonadoServicioCCDTO> serviciosBorrados) {
        this.serviciosBorrados = serviciosBorrados;
    }

    public final Date getFecInstalacionArticuloDesde() {
        return fecInstalacionArticuloDesde;
    }

    public final void setFecInstalacionArticuloDesde(Date fecInstalacionArticuloDesde) {
        this.fecInstalacionArticuloDesde = fecInstalacionArticuloDesde;
    }

    public final Date getFecInstalacionArticuloHasta() {
        return fecInstalacionArticuloHasta;
    }

    public final void setFecInstalacionArticuloHasta(Date fecInstalacionArticuloHasta) {
        this.fecInstalacionArticuloHasta = fecInstalacionArticuloHasta;
    }

    public final Double getImpPrecio() {
        return impPrecio;
    }

    public final void setImpPrecio(Double impPrecio) {
        this.impPrecio = impPrecio;
    }

    public final Boolean getModoDescuentoTarifario() {
        return modoDescuentoTarifario;
    }

    public final void setModoDescuentoTarifario(Boolean modoDescuentoTarifario) {
        this.modoDescuentoTarifario = modoDescuentoTarifario;
    }

    public final Long getCodPassToken() {
        return codPassToken;
    }

    public final void setCodPassToken(Long codPassToken) {
        this.codPassToken = codPassToken;
    }

    public final Long getCodPassTokenSave() {
        return codPassTokenSave;
    }

    public final void setCodPassTokenSave(Long codPassTokenSave) {
        this.codPassTokenSave = codPassTokenSave;
    }

    public Long getCodProvincia() {
        return codProvincia;
    }

    public void setCodProvincia(Long codProvincia) {
        this.codProvincia = codProvincia;
    }

    public Double getImpIVA() {
        return impIVA;
    }

    public void setImpIVA(Double impIVA) {
        this.impIVA = impIVA;
    }

    public Integer getCodProvision() {
        return codProvision;
    }

    public void setCodProvision(Integer codProvision) {
        this.codProvision = codProvision;
    }

    public Long getCodComercial() {
        return codComercial;
    }

    public void setCodComercial(Long codComercial) {
        this.codComercial = codComercial;
    }

    public List<AbonadoAtributoCCDTO> getAtributosEliminar() {
        return atributosEliminar;
    }

    public void setAtributosEliminar(List<AbonadoAtributoCCDTO> atributosEliminar) {
        this.atributosEliminar = atributosEliminar;
    }

    public IVCTOAbonadoCCDTO getCto() {
        return cto;
    }

    public void setCto(IVCTOAbonadoCCDTO cto) {
        this.cto = cto;
    }

    public PenalizacionAbonadoCCDTO getPenalizacion() {
        return penalizacion;
    }

    public void setPenalizacion(PenalizacionAbonadoCCDTO penalizacion) {
        this.penalizacion = penalizacion;
    }

    public Long getCodAbonadoPadre() {
        return codAbonadoPadre;
    }

    public void setCodAbonadoPadre(Long codAbonadoPadre) {
        this.codAbonadoPadre = codAbonadoPadre;
    }

    public Integer getPrStatus() {
        return prStatus;
    }

    public void setPrStatus(Integer prStatus) {
        this.prStatus = prStatus;
    }

    public List<AbonadosCCDTO> getSubscribersChild() {
        return subscribersChild;
    }

    public void setSubscribersChild(List<AbonadosCCDTO> subscribersChild) {
        this.subscribersChild = subscribersChild;
    }

    public Boolean getPropagateMQ() {
        return propagateMQ;
    }

    public void setPropagateMQ(Boolean propagateMQ) {
        this.propagateMQ = propagateMQ;
    }

    public Integer getLockStatus() {
        return lockStatus;
    }

    public void setLockStatus(Integer lockStatus) {
        this.lockStatus = lockStatus;
    }

    public AbonadoGolixCCDTO getAbonadoGolix() {
        return abonadoGolix;
    }

    public void setAbonadoGolix(AbonadoGolixCCDTO abonadoGolix) {
        this.abonadoGolix = abonadoGolix;
    }

    public AbonadoGolixVoipCCDTO getAbonadoGolixVoip() {
        return abonadoGolixVoip;
    }

    public void setAbonadoGolixVoip(AbonadoGolixVoipCCDTO abonadoGolixVoip) {
        this.abonadoGolixVoip = abonadoGolixVoip;
    }

    public List<IncidenciasPasosSPDTO> getNotificaciones() {
        return notificaciones;
    }

    public void setNotificaciones(List<IncidenciasPasosSPDTO> notificaciones) {
        this.notificaciones = notificaciones;
    }
}

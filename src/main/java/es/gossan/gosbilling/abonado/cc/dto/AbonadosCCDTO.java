package es.gossan.gosbilling.abonado.cc.dto;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.dto.BasicDTO;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.almacen.cc.dto.IVCTOAbonadoCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.comercial.mk.dto.AgrupacionesMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import es.gossan.gosbilling.facturas.bi.dto.CiclosBIDTO;
import es.gossan.gosbilling.ge.dto.TecnologiaGEDTO;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasPasosSPDTO;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasSPDTO;
import es.gossan.gosbilling.tarificacion.ra.dto.PatDescuLlamMKRADTO;
import es.gossan.gosbilling.tarificacion.ra.dto.PlanTarifRADTO;

public class AbonadosCCDTO extends BasicDTO {

    /**
     * serial uid
     */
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
    // indicador de pago
    private Integer codPrepago = 0;
    private Long numMinutoslibres;

    private Boolean modificado = null; // indica si el abonado ha sido modfiicado trás ejecutar el metodo doModify

    /*
     * El valor por defecto deberá ser 1, esta campo vincula el abonado con la factura correspondiente de indicada en clientes_facturas. Será un valor
     * seleccionable del combo.
     * 
     * Si el usuario no selecciona o bien no hay valores para seleccionar debmeos guardar un 1. Esto se creó para que un cliente pudiese generar
     * varias facturas, cada factura se relaciona con el cliente por la tabla cc_clientes_facturas y el campo que relacion el abonado con la facura en
     * la que se va cobrar es este.
     * 
     * Para obtener el listado del combo lanzaremos una query de este tipo: SELECT COD_CLIENTE,IND_CONT,TXT_DESCRIPCION FROM CC_CLIENTE_FACTURAS WHERE
     * COD_CLIENTE=" + sCodCliente + " ORDER BY IND_CONT
     */
    private Integer indCtafacturable = 1;

    private ClienteCCDTO cliente;
    private DireccionCCDTO direccion;
    private TecnologiaGEDTO tecnologia;
    private CiclosBIDTO ciclo;
    private PaquetesMKDTO paquete;
    // AgrupacionesMKDTO -->
    private AgrupacionesMKDTO agrupaciones;
    private PlanTarifRADTO planTarifario;
    @Deprecated
    private PatDescuLlamMKRADTO descuentoTarifario;

    private List<AbonadoAtributoCCDTO> atributos;
    private transient List<AbonadoAtributoCCDTO> atributosEliminar;

    private List<AbonadoServicioCCDTO> servicios;

    private Integer prStatus;
    private Integer lockStatus;

    private List<AbonadoArticuloCCDTO> articulos;
    private List<AbonadosDescTarifCCDTO> descuentosTarif;
    private List<AbonadosDescTarifCCDTO> eliminarDescuentos;
    private List<IncidenciasSPDTO> incidencias;
    private List<IncidenciasPasosSPDTO> notificaciones = null;

    private boolean historico = false;

    // Datos para filtrar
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
    // indicador de facturacion
    private Integer indFacturacion = null;
    private Long codPassToken; // tiempo en ms del último cambio del abonado.
    private Long codPassTokenSave; // tiempo en ms del último cambio del abonado.

    private AbonadoObsCCDTO abonadoObs;
    private List<AbonadoObsCCDTO> observaciones = null;

    private List<AbonadoConsumoMinimoCCDTO> consumosMinimos;
    private List<AbonadoConsumoMinimoCCDTO> consumosMinimosBorrar;

    private transient Long limiteQuery = null;// limita los resultados de la query fineGranular
    private transient List<Long> fpaquetes = null;// filtra por varios paquetes en la query fineGranular
    private transient List<Long> fservicios = null;// filtra por varios servicios en la query fineGranular
    private Long codAtributo = null;// filtra por varios servicios en la query fineGranular
    private String txtAtributo = null;// filtra por varios servicios en la query fineGranular
    private Date fecInstalacionDesde;// filtrar la fec de instalación desde
    private Date fecInstalacionHasta; // filtar la fec de instalación hasta

    private transient Date fecInstalacionArticuloDesde;// filtrar la fec de instalación desde
    private transient Date fecInstalacionArticuloHasta; // filtar la fec de instalación hasta

    private Integer filtroFechaInstall; // filtro para la fecha de instalación / o sin instalar

    private transient List<AbonadoServicioCCDTO> serviciosBorrados = null;
    private transient boolean modoCompatibilidad;

    private transient Long oldCodCliente; // código de cliente antes del cambio.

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

    public AbonadosCCDTO() {
        setCiclo(new CiclosBIDTO());
        setDescuentoTarifario(new PatDescuLlamMKRADTO());
        setPaquete(new PaquetesMKDTO());
        setAgrupaciones(new AgrupacionesMKDTO());
        setPlanTarifario(new PlanTarifRADTO());
        abonadoObs = null;
    }

    public AbonadosCCDTO(Long id) {
        this();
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

    public AbonadosCCDTO setTxtTerminalObject(String txtTerminal) {
        this.setTxtTerminal(txtTerminal);
        return this;
    }

    public void addAttribute(Long attributeId, String value) {
        if (this.atributos == null)
            this.atributos = new ArrayList<>();
        this.atributos.add(new AbonadoAtributoCCDTO(getId(), attributeId, value));
    }

    public Map<Long, String> getAttributeMap() {
        if (this.atributos == null)
            return Collections.emptyMap();

        Map<Long, String> map = new TreeMap<Long, String>();
        for (AbonadoAtributoCCDTO attr : this.atributos) {
            map.put(attr.getAtributo().getId(), attr.getValue());
        }
        return map;
    }

    public boolean isInstalled() {
        return fecInstalacion != null
                && (paquete != null && paquete.getId() != null || planTarifario != null && !StringUtils.isBlank(planTarifario.getCodPlantarif()));
    }

    @Override
    public boolean equals(Object objeto) {
        AbonadosCCDTO abonado = null; // abonado a comparar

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
                                                                                                // por compatibilidad
                                                                                                if (UtilsEnum.instance.equalsBASICDTO(
                                                                                                        this.descuentoTarifario,
                                                                                                        abonado.getDescuentoTarifario())) {
                                                                                                    if (UtilsEnum.instance.equalsObject(
                                                                                                            this.getCodComercial(),
                                                                                                            abonado.getCodComercial())) {

                                                                                                        if (UtilsEnum.instance.equalsObject(
                                                                                                                this.getCodAbonadoPadre(),
                                                                                                                abonado.getCodAbonadoPadre())) {
                                                                                                            if (UtilsEnum.instance.equalsObject(
                                                                                                                    this.getPrStatus(),
                                                                                                                    abonado.getPrStatus())) {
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
    public int hashCode() {
        // TODO Pendiente de implementar
        return super.hashCode();
    }

    @Override
    public String toString() {
        StringBuilder sbuild = new StringBuilder();
        SimpleDateFormat sdf = new SimpleDateFormat(UtilsEnum.instance.DATE_FORMAT);

        sbuild.append("#id:" + String.valueOf(getId()));
        sbuild.append("#sec:" + String.valueOf(getCodSec()));
        sbuild.append("#terminal:" + String.valueOf(txtTerminal));
        sbuild.append("#alias:" + String.valueOf(txtAlias));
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
            sbuild.append("#Prepago:" + String.valueOf(codPrepago.longValue()));

        if (direccion != null)
            sbuild.append("#Dir:" + String.valueOf(direccion.getId()));

        if (ciclo != null)
            sbuild.append("#Ciclo:" + String.valueOf(ciclo.getId()));

        if (paquete != null)
            sbuild.append("#Paq:" + String.valueOf(paquete.getId()));

        if (planTarifario != null)
            sbuild.append("#Plant:" + String.valueOf(planTarifario.getId()));

        if (agrupaciones != null)
            sbuild.append("#AgrupDesc:" + String.valueOf(agrupaciones.getId()));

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

    // Encapsulacion para trabajar desde JSF.
    public void setBcodPrepago(boolean codigo) {
        codPrepago = (codigo) ? 1 : 0;
    }

    public boolean isBcodPrepago() {
        return (codPrepago != null && codPrepago.intValue() == 1);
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

    public String getIdProvision() {
        return idProvision;
    }

    public void setIdProvision(String idProvision) {
        this.idProvision = idProvision;
    }

    /**
     * @return the direccion
     */
    public DireccionCCDTO getDireccion() {
        return direccion;
    }

    /**
     * @param direccion
     *            the direccion to set
     */
    public void setDireccion(DireccionCCDTO direccion) {
        this.direccion = direccion;
    }

    /**
     * @return the fecAlta
     */
    public Date getFecAlta() {
        return fecAlta;
    }

    /**
     * @param fecAlta
     *            the fecAlta to set
     */
    public void setFecAlta(Date fecAlta) {
        this.fecAlta = fecAlta;
    }

    /**
     * @return the fecBaja
     */
    public Date getFecBaja() {
        return fecBaja;
    }

    /**
     * @param fecBaja
     *            the fecBaja to set
     */
    public void setFecBaja(Date fecBaja) {
        this.fecBaja = fecBaja;
    }

    /**
     * @return the fecInstalacion
     */
    public Date getFecInstalacion() {
        return fecInstalacion;
    }

    /**
     * @param fecInstalacion
     *            the fecInstalacion to set
     */
    public void setFecInstalacion(Date fecInstalacion) {
        this.fecInstalacion = fecInstalacion;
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
     * @return the paquete
     */
    public PaquetesMKDTO getPaquete() {
        return paquete;
    }

    /**
     * @param paquete
     *            the paquete to set
     */
    public void setPaquete(PaquetesMKDTO paquete) {
        this.paquete = paquete;
    }

    /**
     * @return the txtObservaciones
     */
    public String getTxtObservaciones() {
        return txtObservaciones;
    }

    /**
     * @param txtObservaciones
     *            the txtObservaciones to set
     */
    public void setTxtObservaciones(String txtObservaciones) {
        this.txtObservaciones = txtObservaciones;
    }

    /**
     * @return the indSnmp
     */
    public Integer getIndSnmp() {
        return indSnmp;
    }

    /**
     * @param indSnmp
     *            the indSnmp to set
     */
    public void setIndSnmp(Integer indSnmp) {
        this.indSnmp = indSnmp;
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
     * @return the txtAlias
     */
    public String getTxtAlias() {
        return txtAlias;
    }

    /**
     * @param txtAlias
     *            the txtAlias to set
     */
    public void setTxtAlias(String txtAlias) {
        this.txtAlias = txtAlias;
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
     * @return the indCtafacturable
     */
    public Integer getIndCtafacturable() {
        return indCtafacturable;
    }

    /**
     * @param indCtafacturable
     *            the indCtafacturable to set
     */
    public void setIndCtafacturable(Integer indCtafacturable) {
        this.indCtafacturable = indCtafacturable;
    }

    /**
     * @return the cliente
     */
    public ClienteCCDTO getCliente() {
        return cliente;
    }

    /**
     * @param cliente
     *            the cliente to set
     */
    public void setCliente(ClienteCCDTO cliente) {
        this.cliente = cliente;
    }

    /**
     * @return the tecnologia
     */
    public TecnologiaGEDTO getTecnologia() {
        return tecnologia;
    }

    /**
     * @param tecnologia
     *            the tecnologia to set
     */
    public void setTecnologia(TecnologiaGEDTO tecnologia) {
        this.tecnologia = tecnologia;
    }

    /**
     * @return the ciclo
     */
    public CiclosBIDTO getCiclo() {
        return ciclo;
    }

    /**
     * @param ciclo
     *            the ciclo to set
     */
    public void setCiclo(CiclosBIDTO ciclo) {
        this.ciclo = ciclo;
    }

    /**
     * @return the agrupaciones
     */
    public AgrupacionesMKDTO getAgrupaciones() {
        return agrupaciones;
    }

    /**
     * @param agrupaciones
     *            the agrupaciones to set
     */
    public void setAgrupaciones(AgrupacionesMKDTO agrupaciones) {
        this.agrupaciones = agrupaciones;
    }

    /**
     * @return the planTarifario
     */
    public PlanTarifRADTO getPlanTarifario() {
        return planTarifario;
    }

    /**
     * @param planTarifario
     *            the planTarifario to set
     */
    public void setPlanTarifario(PlanTarifRADTO planTarifario) {
        this.planTarifario = planTarifario;
    }

    /**
     * @return the descuentoTarifario
     */
    @Deprecated
    public PatDescuLlamMKRADTO getDescuentoTarifario() {
        return descuentoTarifario;
    }

    /**
     * @param descuentoTarifario
     *            the descuentoTarifario to set
     */
    @Deprecated
    public void setDescuentoTarifario(PatDescuLlamMKRADTO descuentoTarifario) {
        this.descuentoTarifario = descuentoTarifario;
    }

    /**
     * @return the historico
     */
    public boolean isHistorico() {
        return historico;
    }

    /**
     * @param historico
     *            the historico to set
     */
    public void setHistorico(boolean historico) {
        this.historico = historico;
    }

    /**
     * @return the fechaOperacion
     */
    public Date getFechaOperacion() {
        return fechaOperacion;
    }

    /**
     * @param fechaOperacion
     *            the fechaOperacion to set
     */
    public void setFechaOperacion(Date fechaOperacion) {
        this.fechaOperacion = fechaOperacion;
    }

    /**
     * @return the atributos
     */
    public List<AbonadoAtributoCCDTO> getAtributos() {
        return atributos;
    }

    /**
     * @param atributos
     *            the atributos to set
     */
    public void setAtributos(List<AbonadoAtributoCCDTO> atributos) {
        this.atributos = atributos;
    }

    /**
     * @return the servicios
     */
    public List<AbonadoServicioCCDTO> getServicios() {
        return servicios;
    }

    /**
     * @param servicios
     *            the servicios to set
     */
    public void setServicios(List<AbonadoServicioCCDTO> servicios) {
        this.servicios = servicios;
    }

    /**
     * @return the articulos
     */
    public List<AbonadoArticuloCCDTO> getArticulos() {
        return articulos;
    }

    /**
     * @param articulos
     *            the articulos to set
     */
    public void setArticulos(List<AbonadoArticuloCCDTO> articulos) {
        this.articulos = articulos;
    }

    /**
     * @return the localidad
     */
    public String getLocalidad() {
        return localidad;
    }

    /**
     * @param localidad
     *            the localidad to set
     */
    public void setLocalidad(String localidad) {
        this.localidad = localidad;
    }

    /**
     * @return the calle
     */
    public String getCalle() {
        return calle;
    }

    /**
     * @param calle
     *            the calle to set
     */
    public void setCalle(String calle) {
        this.calle = calle;
    }

    /**
     * @return the postal
     */
    public String getPostal() {
        return postal;
    }

    /**
     * @param postal
     *            the postal to set
     */
    public void setPostal(String postal) {
        this.postal = postal;
    }

    /**
     * @return the filtroFechaServicio
     */
    public Integer getFiltroFechaServicio() {
        return filtroFechaServicio;
    }

    /**
     * @param filtroFechaServicio
     *            the filtroFechaServicio to set
     */
    public void setFiltroFechaServicio(Integer filtroFechaServicio) {
        this.filtroFechaServicio = filtroFechaServicio;
    }

    /**
     * @return the tipoServicio
     */
    public Integer getTipoServicio() {
        return tipoServicio;
    }

    /**
     * @param tipoServicio
     *            the tipoServicio to set
     */
    public void setTipoServicio(Integer tipoServicio) {
        this.tipoServicio = tipoServicio;
    }

    /**
     * @return the fecAltaServicio
     */
    public Date getFecAltaServicio() {
        return fecAltaServicio;
    }

    /**
     * @param fecAltaServicio
     *            the fecAltaServicio to set
     */
    public void setFecAltaServicio(Date fecAltaServicio) {
        this.fecAltaServicio = fecAltaServicio;
    }

    /**
     * @return the fecBajaServicio
     */
    public Date getFecBajaServicio() {
        return fecBajaServicio;
    }

    /**
     * @param fecBajaServicio
     *            the fecBajaServicio to set
     */
    public void setFecBajaServicio(Date fecBajaServicio) {
        this.fecBajaServicio = fecBajaServicio;
    }

    /**
     * @return the fecHastaServicio
     */
    public Date getFecHastaServicio() {
        return fecHastaServicio;
    }

    /**
     * @param fecHastaServicio
     *            the fecHastaServicio to set
     */
    public void setFecHastaServicio(Date fecHastaServicio) {
        this.fecHastaServicio = fecHastaServicio;
    }

    /**
     * @return the codServicio
     */
    public Long getCodServicio() {
        return codServicio;
    }

    /**
     * @param codServicio
     *            the codServicio to set
     */
    public void setCodServicio(Long codServicio) {
        this.codServicio = codServicio;
    }

    /**
     * @return the filtroFechaArticulo
     */
    public Integer getFiltroFechaArticulo() {
        return filtroFechaArticulo;
    }

    /**
     * @param filtroFechaArticulo
     *            the filtroFechaArticulo to set
     */
    public void setFiltroFechaArticulo(Integer filtroFechaArticulo) {
        this.filtroFechaArticulo = filtroFechaArticulo;
    }

    /**
     * @return the fecHastaInstalacion
     */
    public Date getFecHastaInstalacion() {
        return fecHastaInstalacion;
    }

    /**
     * @param fecHastaInstalacion
     *            the fecHastaInstalacion to set
     */
    public void setFecHastaInstalacion(Date fecHastaInstalacion) {
        this.fecHastaInstalacion = fecHastaInstalacion;
    }

    /**
     * @return the codArticulo
     */
    public Long getCodArticulo() {
        return codArticulo;
    }

    /**
     * @param codArticulo
     *            the codArticulo to set
     */
    public void setCodArticulo(Long codArticulo) {
        this.codArticulo = codArticulo;
    }

    /**
     * @return the nserie
     */
    public String getNserie() {
        return nserie;
    }

    /**
     * @param nserie
     *            the nserie to set
     */
    public void setNserie(String nserie) {
        this.nserie = nserie;
    }

    /**
     * @return the nreferencia
     */
    public String getNreferencia() {
        return nreferencia;
    }

    /**
     * @param nreferencia
     *            the nreferencia to set
     */
    public void setNreferencia(String nreferencia) {
        this.nreferencia = nreferencia;
    }

    /**
     * @return the filtroFechaAltaBaja
     */
    public Integer getFiltroFechaAltaBaja() {
        return filtroFechaAltaBaja;
    }

    /**
     * @param filtroFechaAltaBaja
     *            the filtroFechaAltaBaja to set
     */
    public void setFiltroFechaAltaBaja(Integer filtroFechaAltaBaja) {
        this.filtroFechaAltaBaja = filtroFechaAltaBaja;
    }

    /**
     * @return the incidencias
     */
    public List<IncidenciasSPDTO> getIncidencias() {
        return incidencias;
    }

    /**
     * @param incidencias
     *            the incidencias to set
     */
    public void setIncidencias(List<IncidenciasSPDTO> incidencias) {
        this.incidencias = incidencias;
    }

    /**
     * @return the descuentosTarif
     */
    public List<AbonadosDescTarifCCDTO> getDescuentosTarif() {
        return descuentosTarif;
    }

    /**
     * @param descuentosTarif
     *            the descuentosTarif to set
     */
    public void setDescuentosTarif(List<AbonadosDescTarifCCDTO> descuentosTarif) {
        this.descuentosTarif = descuentosTarif;
    }

    /**
     * @return the eliminarDescuentos
     */
    public List<AbonadosDescTarifCCDTO> getEliminarDescuentos() {
        return eliminarDescuentos;
    }

    /**
     * @param eliminarDescuentos
     *            the eliminarDescuentos to set
     */
    public void setEliminarDescuentos(List<AbonadosDescTarifCCDTO> eliminarDescuentos) {
        this.eliminarDescuentos = eliminarDescuentos;
    }

    /**
     * @return the abonadoObs
     */
    public AbonadoObsCCDTO getAbonadoObs() {
        return abonadoObs;
    }

    /**
     * @param abonadoObs
     *            the abonadoObs to set
     */
    public void setAbonadoObs(AbonadoObsCCDTO abonadoObs) {
        this.abonadoObs = abonadoObs;
    }

    /**
     * @return the indFacturacion
     */
    public Integer getIndFacturacion() {
        return indFacturacion;
    }

    /**
     * @param indFacturacion
     *            the indFacturacion to set
     */
    public void setIndFacturacion(Integer indFacturacion) {
        this.indFacturacion = indFacturacion;
    }

    /**
     * @return the observaciones
     */
    public List<AbonadoObsCCDTO> getObservaciones() {
        return observaciones;
    }

    /**
     * @param observaciones
     *            the observaciones to set
     */
    public void setObservaciones(List<AbonadoObsCCDTO> observaciones) {
        this.observaciones = observaciones;
    }

    /**
     * @return the codLocalidad
     */
    public Long getCodLocalidad() {
        return codLocalidad;
    }

    /**
     * @param codLocalidad
     *            the codLocalidad to set
     */
    public void setCodLocalidad(Long codLocalidad) {
        this.codLocalidad = codLocalidad;
    }

    public String getTxtStyleClassBaja() {
        return fecBaja != null ? "titulo-rojo" : "";
    }

    public void setTxtStyleClassBaja(String style) {
    }

    /**
     * @return the consumosMinimos
     */
    public List<AbonadoConsumoMinimoCCDTO> getConsumosMinimos() {
        return consumosMinimos;
    }

    /**
     * @param consumosMinimos
     *            the consumosMinimos to set
     */
    public void setConsumosMinimos(List<AbonadoConsumoMinimoCCDTO> consumosMinimos) {
        this.consumosMinimos = consumosMinimos;
    }

    /**
     * @return the consumosMinimosBorrar
     */
    public List<AbonadoConsumoMinimoCCDTO> getConsumosMinimosBorrar() {
        return consumosMinimosBorrar;
    }

    /**
     * @param consumosMinimosBorrar
     *            the consumosMinimosBorrar to set
     */
    public void setConsumosMinimosBorrar(List<AbonadoConsumoMinimoCCDTO> consumosMinimosBorrar) {
        this.consumosMinimosBorrar = consumosMinimosBorrar;
    }

    /**
     * @return the limiteQuery
     */
    public Long getLimiteQuery() {
        return limiteQuery;
    }

    /**
     * @param limiteQuery
     *            the limiteQuery to set
     */
    public void setLimiteQuery(Long limiteQuery) {
        this.limiteQuery = limiteQuery;
    }

    /**
     * @return the fpaquetes
     */
    public List<Long> getFpaquetes() {
        return fpaquetes;
    }

    /**
     * @param fpaquetes
     *            the fpaquetes to set
     */
    public void setFpaquetes(List<Long> fpaquetes) {
        this.fpaquetes = fpaquetes;
    }

    /**
     * @return the fservicios
     */
    public List<Long> getFservicios() {
        return fservicios;
    }

    /**
     * @param fservicios
     *            the fservicios to set
     */
    public void setFservicios(List<Long> fservicios) {
        this.fservicios = fservicios;
    }

    /**
     * @return the codAtributo
     */
    public Long getCodAtributo() {
        return codAtributo;
    }

    /**
     * @param codAtributo
     *            the codAtributo to set
     */
    public void setCodAtributo(Long codAtributo) {
        this.codAtributo = codAtributo;
    }

    /**
     * @return the txtAtributo
     */
    public String getTxtAtributo() {
        return txtAtributo;
    }

    /**
     * @param txtAtributo
     *            the txtAtributo to set
     */
    public void setTxtAtributo(String txtAtributo) {
        this.txtAtributo = txtAtributo;
    }

    /**
     * @return the fecInstalacionDesde
     */
    public Date getFecInstalacionDesde() {
        return fecInstalacionDesde;
    }

    /**
     * @param fecInstalacionDesde
     *            the fecInstalacionDesde to set
     */
    public void setFecInstalacionDesde(Date fecInstalacionDesde) {
        this.fecInstalacionDesde = fecInstalacionDesde;
    }

    /**
     * @return the fecInstalacionHasta
     */
    public Date getFecInstalacionHasta() {
        return fecInstalacionHasta;
    }

    /**
     * @param fecInstalacionHasta
     *            the fecInstalacionHasta to set
     */
    public void setFecInstalacionHasta(Date fecInstalacionHasta) {
        this.fecInstalacionHasta = fecInstalacionHasta;
    }

    /**
     * @return the modificado
     */
    public Boolean getModificado() {
        return modificado;
    }

    /**
     * @param modificado
     *            the modificado to set
     */
    public void setModificado(Boolean modificado) {
        this.modificado = modificado;
    }

    /**
     * @return the filtroFechaInstall
     */
    public Integer getFiltroFechaInstall() {
        return filtroFechaInstall;
    }

    /**
     * @param filtroFechaInstall
     *            the filtroFechaInstall to set
     */
    public void setFiltroFechaInstall(Integer filtroFechaInstall) {
        this.filtroFechaInstall = filtroFechaInstall;
    }

    /**
     * @return the modoCompatibilidad
     */
    public boolean isModoCompatibilidad() {
        return modoCompatibilidad;
    }

    /**
     * @param modoCompatibilidad
     *            the modoCompatibilidad to set
     */
    public void setModoCompatibilidad(boolean modoCompatibilidad) {
        this.modoCompatibilidad = modoCompatibilidad;
    }

    /**
     * @return the oldCodCliente
     */
    public Long getOldCodCliente() {
        return oldCodCliente;
    }

    /**
     * @param oldCodCliente
     *            the oldCodCliente to set
     */
    public void setOldCodCliente(Long oldCodCliente) {
        this.oldCodCliente = oldCodCliente;
    }

    /**
     * @return the serviciosBorrados
     */
    public final List<AbonadoServicioCCDTO> getServiciosBorrados() {
        return serviciosBorrados;
    }

    /**
     * @param serviciosBorrados
     *            the serviciosBorrados to set
     */
    public final void setServiciosBorrados(List<AbonadoServicioCCDTO> serviciosBorrados) {
        this.serviciosBorrados = serviciosBorrados;
    }

    /**
     * @return the fecInstalacionArticuloDesde
     */
    public final Date getFecInstalacionArticuloDesde() {
        return fecInstalacionArticuloDesde;
    }

    /**
     * @param fecInstalacionArticuloDesde
     *            the fecInstalacionArticuloDesde to set
     */
    public final void setFecInstalacionArticuloDesde(Date fecInstalacionArticuloDesde) {
        this.fecInstalacionArticuloDesde = fecInstalacionArticuloDesde;
    }

    /**
     * @return the fecInstalacionArticuloHasta
     */
    public final Date getFecInstalacionArticuloHasta() {
        return fecInstalacionArticuloHasta;
    }

    /**
     * @param fecInstalacionArticuloHasta
     *            the fecInstalacionArticuloHasta to set
     */
    public final void setFecInstalacionArticuloHasta(Date fecInstalacionArticuloHasta) {
        this.fecInstalacionArticuloHasta = fecInstalacionArticuloHasta;
    }

    /**
     * @return the impPrecio
     */
    public final Double getImpPrecio() {
        return impPrecio;
    }

    /**
     * @param impPrecio
     *            the impPrecio to set
     */
    public final void setImpPrecio(Double impPrecio) {
        this.impPrecio = impPrecio;
    }

    /**
     * @return the modoDescuentoTarifario
     */
    public final Boolean getModoDescuentoTarifario() {
        return modoDescuentoTarifario;
    }

    /**
     * @param modoDescuentoTarifario
     *            the modoDescuentoTarifario to set
     */
    public final void setModoDescuentoTarifario(Boolean modoDescuentoTarifario) {
        this.modoDescuentoTarifario = modoDescuentoTarifario;
    }

    /**
     * @return the codPassToken
     */
    public final Long getCodPassToken() {
        return codPassToken;
    }

    /**
     * @param codPassToken
     *            the codPassToken to set
     */
    public final void setCodPassToken(Long codPassToken) {
        this.codPassToken = codPassToken;
    }

    /**
     * @return the codPassTokenSave
     */
    public final Long getCodPassTokenSave() {
        return codPassTokenSave;
    }

    /**
     * @param codPassTokenSave
     *            the codPassTokenSave to set
     */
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

    public List<IncidenciasPasosSPDTO> getNotificaciones() {
        return notificaciones;
    }

    public void setNotificaciones(List<IncidenciasPasosSPDTO> notificaciones) {
        this.notificaciones = notificaciones;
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

}

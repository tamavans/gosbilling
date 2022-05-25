package es.gossan.gosbilling.abonado.cc.bean;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.bean.CallBackAction;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoServicioCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.comercial.mk.business.IAgrupacionesMKBusiness;
import es.gossan.gosbilling.comercial.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.gosbilling.comercial.mk.business.IPaquetesMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.AgrupacionesMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteAgrupacionesMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteServicioMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;
import es.gossan.gosbilling.ge.dto.ProductoGEDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.permisos.GosPermisosEnum;
import es.gossan.gosbilling.provision.pr.bean.IProvisionStatus;
import es.gossan.gosbilling.provision.pr.bean.ProvisionEnum;

/**
 * Permite la selección de un paquete, descuento y los correspodientes servicios.
 * 
 * @author jmsanchezmartagon
 * 
 */
public class SelPaqueteServiciosBean extends BasicBean {

    /**
     * Serial uid
     */
    private static final long serialVersionUID = 3273675515692643727L;

    private static final Logger logger = Logger.getLogger(SelPaqueteServiciosBean.class);

    private IPaquetesMKBusiness paquetesMKBusiness;
    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;
    private IAgrupacionesMKBusiness agrupacionesMKBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IProvisionStatus provisionStatus;

    // indican si el componente está visible.
    private boolean visible;

    private Long productId = null;

    // Paquete seleccionado
    private PaquetesMKDTO pkSelect;
    // Agrupacion seleccionada
    private AgrupacionesMKDTO descSelect;
    // Accion por defecto
    private CallBackAction cbAction;

    // codigo del paquete seleccionado.
    private Long codPkOrigen;

    private List<PaquetesMKDTO> paquetesItem;
    private List<SelectItem> paquetesOrig;
    private List<SelectItem> paquetes;
    private List<SelectItem> descuentos;
    private List<PaqueteServicioMKDTO> serviciosObligatorios;
    private List<AbonadoServicioCCDTO> serviciosOpcionales;
    /**
     * mantiene los servicios guardados del abonado, cuando el usuario pulse en guardar se actualizarán con los nuevos servicios.
     */
    private List<AbonadoServicioCCDTO> serviciosAsignados;
    private List<AbonadoServicioCCDTO> historicoOpcionales;

    private Date workFec;

    private boolean indicarUnidades = false;
    private boolean mostrarTodosServicios = true;
    private boolean mostrarDescuento = false;
    private static final Comparator<AbonadoServicioCCDTO> COMPARAR_SERVICIOS;

    static {
        COMPARAR_SERVICIOS = new Comparator<AbonadoServicioCCDTO>() {
            @Override
            public int compare(AbonadoServicioCCDTO o1, AbonadoServicioCCDTO o2) {
                if (o1 == o2)
                    return 0;
                if (o1 != null && o2 == null)
                    return 1;
                if (o1 == null && o2 != null)
                    return -1;
                if (o1.getServicio() == o2.getServicio())
                    return 0;
                if (o1.getServicio() != null && o2.getServicio() == null)
                    return 1;
                if (o1.getServicio() == null && o2.getServicio() != null)
                    return -1;
                if (o1.getServicio().getId() == null && o2.getServicio().getId() == null)
                    return 0;
                if (o1.getServicio().getId() != null && o2.getServicio().getId() == null)
                    return 1;
                if (o1.getServicio().getId() == null && o2.getServicio().getId() != null)
                    return -1;
                return o1.getServicio().getId().compareTo(o2.getServicio().getId());
            }
        };
    }

    @Override
    public void init() {

    }

    public void inicializaPaquetes(ClienteCCDTO cliente, PaquetesMKDTO paquete) {
        try {
            // solo mostramos los visibles.

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ABONADO_SERVICIO_MOSTRAR_DESCUENTOS);
            mostrarDescuento = (param != null && !StringUtils.isBlank(param.getValor()));

            if (paquete != null && paquete.getId() != null && !GosPermisosEnum.tienePermiso(GosPermisosEnum.EDITAR_ABONADO_ATENEA)) {
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PAQUETE_RESTRICCION_CAMBIO_MISMO_PRODUCTO);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    PaquetesMKDTO paqueteEntidad = paquetesMKBusiness.findById(new PaquetesMKDTO(paquete.getId()));
                    productId = paqueteEntidad.getProducto() != null ? paqueteEntidad.getProducto().getId() : null;
                }
            }

            paquetesItem = getPackagesList(cliente);

            paquetesOrig = UtilsEnum.instance.parser2SelectItem(paquetesItem);
            descuentos = new ArrayList<SelectItem>();
            serviciosObligatorios = new ArrayList<PaqueteServicioMKDTO>();
            serviciosOpcionales = new ArrayList<AbonadoServicioCCDTO>();

            pkSelect = new PaquetesMKDTO();
            pkSelect.setId(null);
            descSelect = new AgrupacionesMKDTO();
            visible = false;
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
        }
    }

    private List<PaquetesMKDTO> getPackagesList(ClienteCCDTO cliente) throws BusinessException, RuleException {

        PaquetesMKDTO pfiltro = new PaquetesMKDTO(null, null, null, null, null, 1);
        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PAQUETE_GRP_IMPRESION_ACTIVO);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            pfiltro.setFiltrarPorGRPImpresion(
                    cliente.getGrpImpresion() != null && cliente.getGrpImpresion().getId() != null ? cliente.getGrpImpresion().getId() : -1L);
        }
        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.INDICAR_UNIDADES_ABONADO_SERV_OPC);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            indicarUnidades = "1".equals(param.getValor());
        }
        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.OCULTAR_ABONADO_SERV_OPC_NOVIGENTE);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            mostrarTodosServicios = false;
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PAQUETE_CAT_CLIENTE_ACTIVO);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            pfiltro.setFiltrarPorCatCliente(
                    cliente.getCatCliente() != null && cliente.getCatCliente().getId() != null ? cliente.getCatCliente().getId() : -1L);
        }

        if (productId != null) {
            pfiltro.setProducto(new ProductoGEDTO(productId));
        }
        List<PaquetesMKDTO> allpackages = paquetesMKBusiness.find(pfiltro);

        List<PaquetesMKDTO> packagesForSelect = new ArrayList<>();

        if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.EDITAR_ABONADO_ATENEA) && provisionStatus.isActive(ProvisionEnum.ATENEA)) {
            for (PaquetesMKDTO item : allpackages) {
                if (item.getProducto() == null || !item.getProducto().getId().equals(Constantes.PRODUCTO_ATENEA_MOVIL)
                        && !item.getProducto().getId().equals(Constantes.PRODUCTO_ATENEA_MOVIL_COMPARTIDO)) {
                    packagesForSelect.add(item);
                }
            }
        } else {
            packagesForSelect = allpackages;
        }

        return packagesForSelect;
    }

    public void inicilizar(Date workFec, PaquetesMKDTO pkSelect, AgrupacionesMKDTO descSelect, List<AbonadoServicioCCDTO> serviciosOpcionales,
            List<AbonadoServicioCCDTO> historicoOpcionales, boolean historico, CallBackAction action) {
        this.pkSelect = pkSelect != null ? pkSelect : new PaquetesMKDTO();
        this.descSelect = descSelect != null ? descSelect : new AgrupacionesMKDTO();
        this.serviciosAsignados = serviciosOpcionales;
        this.historicoOpcionales = historicoOpcionales;
        this.cbAction = action;
        this.codPkOrigen = pkSelect != null ? pkSelect.getId() : null;
        this.workFec = workFec;

        handlePaquete(true);

        this.paquetes = new ArrayList<SelectItem>();

        boolean encontrado = false;

        if (this.paquetesOrig != null && !this.paquetesOrig.isEmpty()) {
            this.paquetes.addAll(this.paquetesOrig);
            if (pkSelect != null && pkSelect.getId() != null) {
                for (SelectItem item : paquetesOrig) {
                    if (pkSelect.getId().equals(((Long) item.getValue()))) {
                        encontrado = true;
                        break;
                    }
                }
            }
        }
        if (!encontrado && pkSelect != null && pkSelect.getId() != null) {

            this.paquetes.add(new SelectItem(pkSelect.getId(), pkSelect.getName()));
        }

        visible = true;
    }

    public void handlePaquete() {
        handlePaquete(false);
    }

    private void handlePaquete(boolean init) {
        List<PaqueteServicioMKDTO> elist = null;

        if (pkSelect.getId() != null && pkSelect.getId().longValue() > 0l) {
            try {
                // obtener descuentos
                PaqueteAgrupacionesMKDTO filtro = new PaqueteAgrupacionesMKDTO(pkSelect.getId(), null);
                descuentos = UtilsEnum.instance.parser2SelectItem(this.agrupacionesMKBusiness.obtenerAgrupacionesPaquete(filtro));

                // paquetes servicios.
                PaqueteServicioMKDTO filtroServ = new PaqueteServicioMKDTO();
                filtroServ.setPaquete(pkSelect);
                // filtroServ.setServicio(new ServiciosMKDTO());
                // filtroServ.getServicio().setIndActivo(1);
                if (!mostrarTodosServicios)
                    filtroServ.setVigente(true);
                elist = paqueteServicioMKBusiness.find(filtroServ);

                this.serviciosObligatorios = new ArrayList<PaqueteServicioMKDTO>();
                this.serviciosOpcionales = new ArrayList<AbonadoServicioCCDTO>();

                // 2 obtener servicios
                for (PaqueteServicioMKDTO item : elist) {
                    if (item.getIndOpcional() != null && item.getIndOpcional().intValue() == 1) {

                        // if (codPkOrigen != null && codPkOrigen.longValue() == pkSelect.getId().longValue()) {
                        // paquete actual
                        item.setVigente(esServicioVigente(item));

                        AbonadoServicioCCDTO asignado = estaAsignado(item);

                        if (asignado != null) {
                            AbonadoServicioCCDTO as = UtilsEnum.instance.findSecuencial(serviciosOpcionales, asignado, COMPARAR_SERVICIOS);
                            if (as == null) {
                                as = new AbonadoServicioCCDTO();
                                as.setAbonado(null);

                                as.setFecDesde(asignado.getFecDesde());
                                as.setFecHasta(asignado.getFecHasta());
                                as.setId(asignado.getId());

                                if (asignado.getImpPrecio() == null) {
                                    as.setImpPrecio(item.getImpPrecio());
                                } else {
                                    as.setImpPrecio(asignado.getImpPrecio());
                                }

                                as.setNumUnidades(asignado.getNumUnidades());

                                if (asignado.getIndFacturable() == null) {
                                    as.setIndFacturable(item.getIndFacturable());
                                } else {
                                    as.setIndFacturable(asignado.getIndFacturable());
                                }

                                // TODO: No sé de donde se informa -->abonado.setIndProrrateo( )
                                as.setIndProrrateo(asignado.getIndProrrateo());

                                if (asignado.getNumCiclosAplicar() == null) {
                                    as.setNumCiclosAplicar(item.getNumCiclosAplicar());
                                } else {
                                    as.setNumCiclosAplicar(asignado.getNumCiclosAplicar());
                                }

                                if (asignado.getNumCiclosFact() == null) {
                                    as.setNumCiclosFact(item.getNumCiclosFact());
                                } else {
                                    as.setNumCiclosFact(asignado.getNumCiclosFact());
                                }

                                as.setServicio(item.getServicio());

                                if (StringUtils.isBlank(asignado.getTxtDescuento())) {
                                    as.setTxtDescuento(
                                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_SERVICIOS_DESCUENTO,
                                                    StringUtils.isBlank(asignado.getTxtConcepto()) ? item.getServicio().getName()
                                                            : asignado.getTxtConcepto()));
                                } else {
                                    as.setTxtDescuento(asignado.getTxtDescuento());
                                }

                                if (StringUtils.isBlank(asignado.getTxtConcepto())) {
                                    as.setTxtConcepto(item.getServicio().getName());
                                } else {
                                    as.setTxtConcepto(asignado.getTxtConcepto());
                                }

                                as.setOrigen(item);
                                as.setSeleccionado(true);
                                as.setVigente(item.isVigente());
                                as.setVisible(item.getbIndVisible());

                                as.setIndTipoDescuento(asignado.getIndTipoDescuento());
                                as.setNumDescuento(asignado.getNumDescuento());
                                serviciosOpcionales.add(as);
                            } else {
                                if (item.isVigente()) {
                                    as.setVigente(true);
                                }
                            }
                        } else {
                            if (item.isVigente() && Boolean.TRUE.equals(item.getbIndVisible())) {
                                AbonadoServicioCCDTO as = parserServicio2Abonado(item);
                                as.setSeleccionado(false);
                                as.setVigente(item.isVigente());
                                as.setVisible(item.getbIndVisible());
                                serviciosOpcionales.add(as);
                            }
                        }
                    } else {
                        if (esServicioVigente(item) && item.getIndVisible() != null && item.getIndVisible().intValue() == 1)
                            serviciosObligatorios.add(item);
                    }
                }
                if (!init) {
                    descSelect.setId(null);
                }

                if (serviciosOpcionales != null && !serviciosOpcionales.isEmpty()) {
                    Collections.sort(serviciosOpcionales, CompararAbonadoServicio.instance);
                }
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
            }
        } else {
            descuentos = null;
            serviciosObligatorios = new ArrayList<PaqueteServicioMKDTO>();
            serviciosOpcionales = new ArrayList<AbonadoServicioCCDTO>();
        }
    }

    private boolean esServicioVigente(PaqueteServicioMKDTO servicio) {
        return UtilsEnum.instance.entre(servicio.getFecDesde(), servicio.getFecHasta(), new Date())
                && UtilsEnum.instance.entre(servicio.getServicio().getFecDesde(), servicio.getServicio().getFecHasta(), new Date());
    }

    private AbonadoServicioCCDTO estaAsignado(PaqueteServicioMKDTO servicio) {

        AbonadoServicioCCDTO seleccionado = null;
        if (serviciosAsignados != null && !serviciosAsignados.isEmpty()) {
            for (AbonadoServicioCCDTO p : serviciosAsignados) {
                // nos quedamos con el mayor cod_sec o nulo (es nuevo)
                if (p.getServicio().getId().longValue() == servicio.getServicio().getId().longValue()) {
                    if (seleccionado == null || p.getId() == null
                            || (seleccionado.getId() != null && seleccionado.getId().longValue() < p.getId().longValue()))
                        seleccionado = p;
                }
            }
        }

        if (seleccionado == null && historicoOpcionales != null && !historicoOpcionales.isEmpty()) {
            return UtilsEnum.instance.findSecuencial(historicoOpcionales, new AbonadoServicioCCDTO().addService(servicio.getServicio()),
                    new Comparator<AbonadoServicioCCDTO>() {
                        @Override
                        public int compare(AbonadoServicioCCDTO original, AbonadoServicioCCDTO buscado) {
                            if (original.getServicio().getId().longValue() == buscado.getServicio().getId().longValue()
                                    && UtilsEnum.instance.compararFechas(original.getFecHasta(), new Date()) >= 0) {
                                return 0;
                            }
                            return -1;
                        }
                    });
        }

        return seleccionado;
    }

    public void guardar() {

        boolean serviciosValidos = true;

        if (serviciosOpcionales != null && !serviciosOpcionales.isEmpty()) {
            for (AbonadoServicioCCDTO item : serviciosOpcionales) {
                if (item.isSeleccionado()) {

                    if (item.getFecHasta() != null && item.getFecHasta().before(item.getFecDesde())) {
                        serviciosValidos = false;
                        FacesContext.getCurrentInstance().addMessage(null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                        .getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_SER_OPC_FECHAS, item.getTxtConcepto())));
                    }

                    if (item.getImpPrecio() == null || item.getImpPrecio().doubleValue() < 0) {
                        serviciosValidos = false;
                        FacesContext.getCurrentInstance().addMessage(null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                        .getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_SER_OPC_IMPORTE, item.getTxtConcepto())));
                    }

                    if (item.getNumUnidades() != null && item.getNumUnidades().doubleValue() < 0) {
                        serviciosValidos = false;
                        FacesContext.getCurrentInstance().addMessage(null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                        .getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_SER_OPC_NUM_UNIDADES, item.getTxtConcepto())));
                    }
                }
            }
        }
        if (serviciosValidos) {
            List<AbonadoServicioCCDTO> seleccionados = new ArrayList<AbonadoServicioCCDTO>();

            for (AbonadoServicioCCDTO dto : serviciosOpcionales) {
                if (dto.isSeleccionado()) {
                    actualizarServicioOpcional(dto);
                    seleccionados.add(dto);
                }
            }

            actualizarNombresPaqueteDescuentos();

            serviciosAsignados = seleccionados;
            if (historicoOpcionales != null) {
                AbonadoServicioCCDTO ele = null;

                Comparator<AbonadoServicioCCDTO> comparador = new Comparator<AbonadoServicioCCDTO>() {
                    @Override
                    public int compare(AbonadoServicioCCDTO original, AbonadoServicioCCDTO buscado) {
                        if (original.getServicio().getId().longValue() == buscado.getServicio().getId().longValue()
                                && UtilsEnum.instance.compararFechas(original.getFecHasta(), new Date()) >= 0) {
                            return 0;
                        }
                        return -1;
                    }
                };
                for (AbonadoServicioCCDTO abs : seleccionados) {
                    ele = UtilsEnum.instance.findSecuencial(historicoOpcionales, abs, comparador);
                    if (ele != null) {
                        historicoOpcionales.remove(ele);
                    }
                }
            }
            cbAction.action();
            visible = false;
        }
    }

    /**
     * 
     */
    private void actualizarNombresPaqueteDescuentos() {
        if (pkSelect.getId() == null) {
            pkSelect.setName(null);
        } else {
            for (PaquetesMKDTO ele : paquetesItem) {
                if (ele.getId().longValue() == pkSelect.getId().longValue()) {
                    pkSelect.setName(ele.getName());
                    pkSelect.setIndTelefonia(ele.getIndTelefonia());
                }
            }
        }

        if (descSelect.getId() == null) {
            descSelect.setName(null);
        } else {
            for (SelectItem sitem : descuentos) {
                if (descSelect.getId().longValue() == ((Long) sitem.getValue()).longValue()) {
                    descSelect.setName(sitem.getLabel());
                }
            }
        }
    }

    private AbonadoServicioCCDTO parserServicio2Abonado(PaqueteServicioMKDTO servicio) {
        AbonadoServicioCCDTO abonado = new AbonadoServicioCCDTO();
        abonado.setAbonado(null);
        abonado.setFecDesde(workFec);
        // abonado.setFecHasta(servicio.getFecHasta());
        abonado.setImpPrecio(servicio.getImpPrecio());
        abonado.setIndFacturable(servicio.getIndFacturable());
        // No se de donde se saca -->abonado.setIndProrrateo( )
        abonado.setNumCiclosAplicar(servicio.getNumCiclosAplicar());
        abonado.setNumCiclosFact(servicio.getNumCiclosFact());
        abonado.setServicio(servicio.getServicio());
        abonado.setTxtConcepto(servicio.getServicio().getName());
        abonado.setOrigen(servicio);
        abonado.setSeleccionado(true);

        return abonado;
    }

    /**
     * Informa a null aquellos atributos que no se han modificado.
     * 
     * @param dto
     */
    private void actualizarServicioOpcional(AbonadoServicioCCDTO dto) {

        if (StringUtils.equalsIgnoreCase(dto.getTxtConcepto(), dto.getOrigen().getServicio().getName())) {
            dto.setTxtConcepto(null);
        }

        if (!StringUtils.isBlank(dto.getTxtDescuento()) && //
                StringUtils.equalsIgnoreCase( //
                        dto.getTxtDescuento(), //
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_SERVICIOS_DESCUENTO,
                                dto.getOrigen().getServicio().getName()) //
                )) {
            dto.setTxtDescuento(null);
        }
    }

    /**
     * @return the paquetesMKBusiness
     */
    public IPaquetesMKBusiness getPaquetesMKBusiness() {
        return paquetesMKBusiness;
    }

    /**
     * @param paquetesMKBusiness
     *            the paquetesMKBusiness to set
     */
    public void setPaquetesMKBusiness(IPaquetesMKBusiness paquetesMKBusiness) {
        this.paquetesMKBusiness = paquetesMKBusiness;
    }

    /**
     * @return the paqueteServicioMKBusiness
     */
    public IPaqueteServicioMKBusiness getPaqueteServicioMKBusiness() {
        return paqueteServicioMKBusiness;
    }

    /**
     * @param paqueteServicioMKBusiness
     *            the paqueteServicioMKBusiness to set
     */
    public void setPaqueteServicioMKBusiness(IPaqueteServicioMKBusiness paqueteServicioMKBusiness) {
        this.paqueteServicioMKBusiness = paqueteServicioMKBusiness;
    }

    /**
     * @return the agrupacionesMKBusiness
     */
    public IAgrupacionesMKBusiness getAgrupacionesMKBusiness() {
        return agrupacionesMKBusiness;
    }

    /**
     * @param agrupacionesMKBusiness
     *            the agrupacionesMKBusiness to set
     */
    public void setAgrupacionesMKBusiness(IAgrupacionesMKBusiness agrupacionesMKBusiness) {
        this.agrupacionesMKBusiness = agrupacionesMKBusiness;
    }

    /**
     * @return the visible
     */
    public boolean isVisible() {
        return visible;
    }

    /**
     * @param visible
     *            the visible to set
     */
    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    /**
     * @return the pkSelect
     */
    public PaquetesMKDTO getPkSelect() {
        return pkSelect;
    }

    /**
     * @param pkSelect
     *            the pkSelect to set
     */
    public void setPkSelect(PaquetesMKDTO pkSelect) {
        this.pkSelect = pkSelect;
    }

    /**
     * @return the descSelect
     */
    public AgrupacionesMKDTO getDescSelect() {
        return descSelect;
    }

    /**
     * @param descSelect
     *            the descSelect to set
     */
    public void setDescSelect(AgrupacionesMKDTO descSelect) {
        this.descSelect = descSelect;
    }

    /**
     * @return the cbAction
     */
    public CallBackAction getCbAction() {
        return cbAction;
    }

    /**
     * @param cbAction
     *            the cbAction to set
     */
    public void setCbAction(CallBackAction cbAction) {
        this.cbAction = cbAction;
    }

    /**
     * @return the codPkOrigen
     */
    public Long getCodPkOrigen() {
        return codPkOrigen;
    }

    /**
     * @param codPkOrigen
     *            the codPkOrigen to set
     */
    public void setCodPkOrigen(Long codPkOrigen) {
        this.codPkOrigen = codPkOrigen;
    }

    /**
     * @return the paquetes
     */
    public List<SelectItem> getPaquetes() {
        return paquetes;
    }

    /**
     * @param paquetes
     *            the paquetes to set
     */
    public void setPaquetes(List<SelectItem> paquetes) {
        this.paquetes = paquetes;
    }

    /**
     * @return the descuentos
     */
    public List<SelectItem> getDescuentos() {
        return descuentos;
    }

    /**
     * @param descuentos
     *            the descuentos to set
     */
    public void setDescuentos(List<SelectItem> descuentos) {
        this.descuentos = descuentos;
    }

    /**
     * @return the serviciosObligatorios
     */
    public List<PaqueteServicioMKDTO> getServiciosObligatorios() {
        return serviciosObligatorios;
    }

    /**
     * @param serviciosObligatorios
     *            the serviciosObligatorios to set
     */
    public void setServiciosObligatorios(List<PaqueteServicioMKDTO> serviciosObligatorios) {
        this.serviciosObligatorios = serviciosObligatorios;
    }

    /**
     * @return the serviciosOpcionales
     */
    public List<AbonadoServicioCCDTO> getServiciosOpcionales() {
        return serviciosOpcionales;
    }

    /**
     * @param serviciosOpcionales
     *            the serviciosOpcionales to set
     */
    public void setServiciosOpcionales(List<AbonadoServicioCCDTO> serviciosOpcionales) {
        this.serviciosOpcionales = serviciosOpcionales;
    }

    /**
     * @return the serviciosAsignados
     */
    public List<AbonadoServicioCCDTO> getServiciosAsignados() {
        return serviciosAsignados;
    }

    /**
     * @param serviciosAsignados
     *            the serviciosAsignados to set
     */
    public void setServiciosAsignados(List<AbonadoServicioCCDTO> serviciosAsignados) {
        this.serviciosAsignados = serviciosAsignados;
    }

    /**
     * @return the paramGSBusiness
     */
    public final IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    /**
     * @param paramGSBusiness
     *            the paramGSBusiness to set
     */
    public final void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public boolean isIndicarUnidades() {
        return indicarUnidades;
    }

    public void setIndicarUnidades(boolean indicarUnidades) {
        this.indicarUnidades = indicarUnidades;
    }

    public boolean isMostrarTodosServicios() {
        return mostrarTodosServicios;
    }

    public void setMostrarTodosServicios(boolean mostrarTodosServicios) {
        this.mostrarTodosServicios = mostrarTodosServicios;
    }

    public boolean isMostrarDescuento() {
        return mostrarDescuento;
    }

    public void setMostrarDescuento(boolean mostrarDescuento) {
        this.mostrarDescuento = mostrarDescuento;
    }

    public void setProvisionStatus(IProvisionStatus provisionStatus) {
        this.provisionStatus = provisionStatus;
    }

}

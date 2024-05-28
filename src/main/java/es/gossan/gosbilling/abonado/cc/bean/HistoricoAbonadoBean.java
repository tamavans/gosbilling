package es.gossan.gosbilling.abonado.cc.bean;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoConsumoMinimoCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoServicioCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosDescTarifCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoConsumoMinimoCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoServicioCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosDescTarifCCDTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IClienteFacturasCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteFacturasCCDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.tarificacion.ra.business.IPatDescuLlamMKRABusiness;
import es.gossan.gosbilling.tarificacion.ra.dto.PatDescuLlamMKRADTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.model.SelectItem;

public class HistoricoAbonadoBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 3380783485868780415L;
    private static Logger logger = Logger.getLogger(HistoricoAbonadoBean.class);

    private IAbonadosCCBusiness abonadosCCBusiness;
    private IAbonadoServicioCCBusiness abonadoServicioCCBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private IClienteFacturasCCBusiness clienteFacturasCCBusiness;
    private IPatDescuLlamMKRABusiness patDescuLlamMKRABusiness;
    private IAbonadoConsumoMinimoCCBusiness abonadoConsumoMinimoCCBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IAbonadosDescTarifCCBusiness abonadosDescTarifCCBusiness;

    private ClienteCCDTO cliente;
    private AbonadosCCDTO dto;
    private List<SelectItem> historico;
    private Long select;
    private Long codAbonado = null; // mantendremos el codigo del abonado seleccionado
    private List<AbonadoServicioCCDTO> serviciosOpcionales;
    private List<AbonadoServicioCCDTO> todosServiciosOpcionales;
    private AbonadoConsumoMinimoCCDTO consumoMinimo;
    private List<AbonadoConsumoMinimoCCDTO> todosConsumoMinimoAbonado;

    private boolean indicarUnidades = false;

    private boolean modoCompatible = false;

    private List<PatDescuLlamMKRADTO> descuentos; // listados de descuentos.
    private List<SelectItem> facturas;
    private List<String> descuentosSelect; // listado de descuentos seleccionados por el usuario.

    private boolean mostrarDescuento = false;

    @Override
    public void init() {
        List<AbonadosCCDTO> list = null;
        AbonadosCCDTO abonado = null;
        dto = null;
        cliente = null;
        abonado = processRequest();

        // buscamos todas las versiones del abonado
        if (abonado != null && abonado.getId() != null) {
            codAbonado = abonado.getId();
            try {

                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DESC_TARIF_COMPATIBLE);
                modoCompatible = (param != null && !StringUtils.isBlank(param.getValor()) && "1".equals(param.getValor()));

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ABONADO_SERVICIO_MOSTRAR_DESCUENTOS);
                mostrarDescuento = (param != null && !StringUtils.isBlank(param.getValor()));

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.INDICAR_UNIDADES_ABONADO_SERV_OPC);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    indicarUnidades = "1".equals(param.getValor());
                }

                param = null;

                list = abonadosCCBusiness.obtenerHistoricoAbonado(abonado);
                if (list != null && !list.isEmpty()) {
                    historico = new ArrayList<SelectItem>();
                    for (AbonadosCCDTO item : list) {
                        historico.add(new SelectItem(item.getCodSec(), ab2String(item)));
                    }
                    cliente = clienteCCBusiness.findById(list.get(0).getCliente());
                    AbonadoServicioCCDTO abserv = new AbonadoServicioCCDTO();
                    abserv.setAbonado(list.get(0));
                    todosServiciosOpcionales = abonadoServicioCCBusiness.obtenerTodosPorAbonado(abserv);
                    todosConsumoMinimoAbonado = abonadoConsumoMinimoCCBusiness.find(new AbonadoConsumoMinimoCCDTO(abserv.getAbonado().getId()));
                    abserv = null;

                    select = list.get(0).getCodSec();
                    handleCombo(); // inicializa el dto

                    // obtener las facturas
                    facturas = new ArrayList<SelectItem>();
                    ClienteFacturasCCDTO filtroFc = new ClienteFacturasCCDTO();
                    filtroFc.setCliente(cliente);
                    List<ClienteFacturasCCDTO> listFact = clienteFacturasCCBusiness.find(filtroFc);
                    if (listFact != null && !listFact.isEmpty()) {
                        for (ClienteFacturasCCDTO item : listFact) {
                            facturas.add(new SelectItem(item.getContador(), item.getName()));
                        }
                    }
                }

            } catch (BusinessException e) {
                dto = null;
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                dto = null;
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        } else {
            // Crear mensaje de erro indicando que los parametros no son validos.
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
        }
    }

    private String ab2String(AbonadosCCDTO dto) {
        // terminal - version - fechas - paquete y fec baja
        String base = "V" + String.valueOf(dto.getCodSec()) + " - " + dto.getTxtTerminal() + " - [ "
                + UtilsEnum.instance.formatearFecha(dto.getFecDesde()) + " - "
                + (dto.getFecHasta() != null ? UtilsEnum.instance.formatearFecha(dto.getFecHasta()) : "...") + " ]";
        if (dto.getPaquete() != null && !StringUtils.isBlank(dto.getPaquete().getName())) {
            base += " - " + dto.getPaquete().getName();
        }
        if (dto.getFecBaja() != null) {
            base += " - " + UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_FBAJA) + ": "
                    + UtilsEnum.instance.formatearFecha(dto.getFecBaja());
        }
        return base;
    }

    /**
     * 
     */
    private AbonadosCCDTO processRequest() {
        AbonadosCCDTO abo = new AbonadosCCDTO();
        String sId = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());
        try {
            abo.setId(Long.parseLong(sId));
        } catch (Exception ex) {
            logger.warn(ex);
            abo = null;
        }
        return abo;
    }

    public void handleCombo() {
        if (select != null) {
            try {
                AbonadosCCDTO abonado = new AbonadosCCDTO();
                abonado.setId(codAbonado);
                abonado.setCodSec(select);
                dto = abonadosCCBusiness.findById(abonado);

                PatDescuLlamMKRADTO filtro = new PatDescuLlamMKRADTO();
                filtro.setPlanTarifario(dto.getPlanTarifario());
                // descuentosTarifarios = UtilsEnum.instance.parser2SelectItem(patDescuLlamMKRABusiness.find(filtro));
                // TODO : descuento tarifario aquí
                descuentos = patDescuLlamMKRABusiness.find(filtro);

                descuentosSelect = new ArrayList<String>();

                if (modoCompatible) {
                    if (dto.getDescuentoTarifario() != null && dto.getDescuentoTarifario().getId() > 0)
                        descuentosSelect.add(String.valueOf(dto.getDescuentoTarifario().getId()));
                } else {
                    AbonadosDescTarifCCDTO abdesc = new AbonadosDescTarifCCDTO();
                    abdesc.setAbonado(dto);
                    List<Long> listDesc = abonadosDescTarifCCBusiness.descuentosPorFechas(abdesc);
                    if (listDesc != null && !listDesc.isEmpty()) {
                        for (Long codDesc : listDesc) {
                            descuentosSelect.add(String.valueOf(codDesc));
                        }
                    }
                }
                serviciosVigentesVersionSeleccionada();
                consumoMinimoVersionSeleccionada();

            } catch (BusinessException e) {
                dto = null;
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException re) {
                dto = null;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, re.getMessage()));
            }
        }
    }

    private void serviciosVigentesVersionSeleccionada() {
        serviciosOpcionales = null;
        if (dto != null && todosServiciosOpcionales != null && !todosServiciosOpcionales.isEmpty()) {
            serviciosOpcionales = new ArrayList<AbonadoServicioCCDTO>();
            for (AbonadoServicioCCDTO item : todosServiciosOpcionales) {
                if (dto.getFecHasta() == null) {
                    // el abonado no tiene fecha fin
                    if (item.getFecHasta() == null) {
                        // Si el servicio no tiene fecha fin se cruzan en algún momento
                        serviciosOpcionales.add(item);
                    } else {
                        // hay que ver si el servicio termina dentro del intervalo del abonado
                        if (UtilsEnum.instance.compararFechas(item.getFecHasta(), dto.getFecDesde()) >= 0) {
                            serviciosOpcionales.add(item);
                        }
                    }
                } else {
                    // el abonado tiene un intervalo cerrado
                    if (item.getFecHasta() == null) {
                        // si el servicio no tiene fecha fin solo hay que comprobar que empieza antes o durante el intervalo del abonado.
                        if (UtilsEnum.instance.compararFechas(item.getFecDesde(), dto.getFecHasta()) <= 0) {
                            serviciosOpcionales.add(item);
                        }
                    } else {
                        // El intervalo de abonado y el servicio están cerrados, hay que comprobar si se cruzan en algún momento. Bien por que termine
                        // dentro, este contenido en su plenitud o empiece dentro.
                        if ((UtilsEnum.instance.compararFechas(item.getFecHasta(), dto.getFecHasta()) <= 0
                                && UtilsEnum.instance.compararFechas(item.getFecHasta(), dto.getFecDesde()) >= 0)
                                || (UtilsEnum.instance.compararFechas(item.getFecDesde(), dto.getFecDesde()) >= 0
                                        && UtilsEnum.instance.compararFechas(item.getFecDesde(), dto.getFecHasta()) <= 0)) {
                            serviciosOpcionales.add(item);
                        }
                    }
                }
            }
        }
    }

    private void consumoMinimoVersionSeleccionada() {
        consumoMinimo = null;
        // solo hay un cminimo vigente
        if (dto != null && todosConsumoMinimoAbonado != null && !todosConsumoMinimoAbonado.isEmpty()) {
            for (AbonadoConsumoMinimoCCDTO item : todosConsumoMinimoAbonado) {
                if (dto.getFecHasta() == null) {
                    // el abonado no tiene fecha fin
                    if (item.getFecHasta() == null) {
                        // Si el cminimo no tiene fecha fin se cruzan en algún momento
                        consumoMinimo = item;
                        break;
                    } else {
                        // hay que ver si el cminimo termina dentro del intervalo del abonado
                        if (UtilsEnum.instance.compararFechas(item.getFecHasta(), dto.getFecDesde()) >= 0) {
                            consumoMinimo = item;
                            break;
                        }
                    }
                } else {
                    // el abonado tiene un intervalo cerrado
                    if (item.getFecHasta() == null) {
                        // si el cminimo no tiene fecha fin solo hay que comprobar que empieza antes o durante el intervalo del abonado.
                        if (UtilsEnum.instance.compararFechas(item.getFecDesde(), dto.getFecHasta()) <= 0) {
                            consumoMinimo = item;
                            break;
                        }
                    } else {
                        // El intervalo de abonado y el servicio están cerrados, hay que comprobar si se cruzan en algún momento. Bien por que termine
                        // dentro, este contenido en su plenitud o empiece dentro.
                        if ((UtilsEnum.instance.compararFechas(item.getFecHasta(), dto.getFecHasta()) <= 0
                                && UtilsEnum.instance.compararFechas(item.getFecHasta(), dto.getFecDesde()) >= 0)
                                || (UtilsEnum.instance.compararFechas(item.getFecDesde(), dto.getFecDesde()) >= 0
                                        && UtilsEnum.instance.compararFechas(item.getFecDesde(), dto.getFecHasta()) <= 0)) {
                            consumoMinimo = item;
                            break;
                        }
                    }
                }
            }
        }
    }

    public String redireccionEditarCliente() {
        String view = null;
        if (cliente != null && cliente.getId() != null && cliente.getCodSec() != null) {
            view = StaticRed.EDITAR_CLIENTE + "?faces-redirect=true&amp;id=" + cliente.getId() + "&amp;codSec=" + cliente.getCodSec();
        }
        return view;
    }

    public String volver() {
        String outcome = null;

        if (dto != null && dto.getCliente() != null && dto.getCliente().getId() != null) {
            outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + dto.getCliente().getId();
        }
        return outcome;
    }

    /**
     * @return the clienteCCBusiness
     */
    public IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
    }

    /**
     * @param clienteCCBusiness
     *            the clienteCCBusiness to set
     */
    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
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
     * @return the dto
     */
    public AbonadosCCDTO getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public void setDto(AbonadosCCDTO dto) {
        this.dto = dto;
    }

    /**
     * @return the abonadosCCBusiness
     */
    public IAbonadosCCBusiness getAbonadosCCBusiness() {
        return abonadosCCBusiness;
    }

    /**
     * @param abonadosCCBusiness
     *            the abonadosCCBusiness to set
     */
    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    /**
     * @return the historico
     */
    public List<SelectItem> getHistorico() {
        return historico;
    }

    /**
     * @param historico
     *            the historico to set
     */
    public void setHistorico(List<SelectItem> historico) {
        this.historico = historico;
    }

    /**
     * @return the select
     */
    public Long getSelect() {
        return select;
    }

    /**
     * @param select
     *            the select to set
     */
    public void setSelect(Long select) {
        this.select = select;
    }

    /**
     * @return the clienteFacturasCCBusiness
     */
    public IClienteFacturasCCBusiness getClienteFacturasCCBusiness() {
        return clienteFacturasCCBusiness;
    }

    /**
     * @param clienteFacturasCCBusiness
     *            the clienteFacturasCCBusiness to set
     */
    public void setClienteFacturasCCBusiness(IClienteFacturasCCBusiness clienteFacturasCCBusiness) {
        this.clienteFacturasCCBusiness = clienteFacturasCCBusiness;
    }

    /**
     * @return the descuentos
     */
    public List<PatDescuLlamMKRADTO> getDescuentos() {
        return descuentos;
    }

    /**
     * @param descuentos
     *            the descuentos to set
     */
    public void setDescuentos(List<PatDescuLlamMKRADTO> descuentos) {
        this.descuentos = descuentos;
    }

    /**
     * @return the facturas
     */
    public List<SelectItem> getFacturas() {
        return facturas;
    }

    /**
     * @param facturas
     *            the facturas to set
     */
    public void setFacturas(List<SelectItem> facturas) {
        this.facturas = facturas;
    }

    /**
     * @return the descuentosSelect
     */
    public List<String> getDescuentosSelect() {
        return descuentosSelect;
    }

    /**
     * @param descuentosSelect
     *            the descuentosSelect to set
     */
    public void setDescuentosSelect(List<String> descuentosSelect) {
        this.descuentosSelect = descuentosSelect;
    }

    /**
     * @return the patDescuLlamMKRABusiness
     */
    public IPatDescuLlamMKRABusiness getPatDescuLlamMKRABusiness() {
        return patDescuLlamMKRABusiness;
    }

    /**
     * @param patDescuLlamMKRABusiness
     *            the patDescuLlamMKRABusiness to set
     */
    public void setPatDescuLlamMKRABusiness(IPatDescuLlamMKRABusiness patDescuLlamMKRABusiness) {
        this.patDescuLlamMKRABusiness = patDescuLlamMKRABusiness;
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
     * @return the abonadoServicioCCBusiness
     */
    public IAbonadoServicioCCBusiness getAbonadoServicioCCBusiness() {
        return abonadoServicioCCBusiness;
    }

    /**
     * @param abonadoServicioCCBusiness
     *            the abonadoServicioCCBusiness to set
     */
    public void setAbonadoServicioCCBusiness(IAbonadoServicioCCBusiness abonadoServicioCCBusiness) {
        this.abonadoServicioCCBusiness = abonadoServicioCCBusiness;
    }

    /**
     * @return the consumoMinimo
     */
    public AbonadoConsumoMinimoCCDTO getConsumoMinimo() {
        return consumoMinimo;
    }

    /**
     * @param consumoMinimo
     *            the consumoMinimo to set
     */
    public void setConsumoMinimo(AbonadoConsumoMinimoCCDTO consumoMinimo) {
        this.consumoMinimo = consumoMinimo;
    }

    /**
     * @return the abonadoConsumoMinimoCCBusiness
     */
    public IAbonadoConsumoMinimoCCBusiness getAbonadoConsumoMinimoCCBusiness() {
        return abonadoConsumoMinimoCCBusiness;
    }

    /**
     * @param abonadoConsumoMinimoCCBusiness
     *            the abonadoConsumoMinimoCCBusiness to set
     */
    public void setAbonadoConsumoMinimoCCBusiness(IAbonadoConsumoMinimoCCBusiness abonadoConsumoMinimoCCBusiness) {
        this.abonadoConsumoMinimoCCBusiness = abonadoConsumoMinimoCCBusiness;
    }

    /**
     * @return the paramGSBusiness
     */
    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    /**
     * @param paramGSBusiness
     *            the paramGSBusiness to set
     */
    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    /**
     * @return the abonadosDescTarifCCBusiness
     */
    public IAbonadosDescTarifCCBusiness getAbonadosDescTarifCCBusiness() {
        return abonadosDescTarifCCBusiness;
    }

    /**
     * @param abonadosDescTarifCCBusiness
     *            the abonadosDescTarifCCBusiness to set
     */
    public void setAbonadosDescTarifCCBusiness(IAbonadosDescTarifCCBusiness abonadosDescTarifCCBusiness) {
        this.abonadosDescTarifCCBusiness = abonadosDescTarifCCBusiness;
    }

    public boolean isIndicarUnidades() {
        return indicarUnidades;
    }

    public void setIndicarUnidades(boolean indicarUnidades) {
        this.indicarUnidades = indicarUnidades;
    }

    public boolean isMostrarDescuento() {
        return mostrarDescuento;
    }

    public void setMostrarDescuento(boolean mostrarDescuento) {
        this.mostrarDescuento = mostrarDescuento;
    }

}

package es.gossan.gosbilling.facturas.bi.bean;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.bean.CallBackAction;
import es.gossan.gosbilling.almacen.cc.bean.IVArticulosSearchComponent;
import es.gossan.gosbilling.almacen.cc.bean.ListenerArticulosSearch;
import es.gossan.gosbilling.almacen.cc.business.IIVArticulosCCBusiness;
import es.gossan.gosbilling.almacen.cc.dto.IVArticulosCCDTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteBloqueoCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteBloqueoCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.facturas.bi.business.ICargosBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IPeriodosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.CargosBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.ConceptosBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.PeriodosBIDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

/**
 * @author jmsanchezmartagon
 * 
 */
public class CargosManagerBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 7015576349993136894L;
    private static final Logger logger = Logger.getLogger(CargosManagerBean.class);

    private IClienteCCBusiness clienteCCBusiness;
    private IPeriodosBIBusiness periodosBIBusiness;
    private ICargosBIBusiness cargosBIBusiness;
    private IClienteBloqueoCCBusiness clienteBloqueoCCBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IIVArticulosCCBusiness ivArticulosCCBusiness;
    private IVArticulosSearchComponent articulosSearch;

    private BuscarConceptos buscarConceptos;

    private ClienteCCDTO cliente;
    private List<SelectItem> comboPeriodos;
    private Map<Long, PeriodosBIDTO> cachePeriodos = null;
    private List<CargosBIDTO> eliminar;
    private List<CargosBIDTO> cargos;
    private Map<Long, CargosBIDTO> cargosOriginales;
    private CargosBIDTO selected;
    private boolean showDeshacer;
    // Actualiza el elemento del listado

    private boolean bloqueado = true;
    private String outcome;
    private Long codAbonado;
    private boolean revisarConceptoArticulo = false;
    private boolean activoBuscadorArticulo = false;
    private Long codAlmacen = null;

    @Override
    public void init() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        List<PeriodosBIDTO> periodos = null;
        cachePeriodos = new HashMap<>();
        cliente = processRequest();

        if (cliente != null && cliente.getId() != null) {
            eliminar = new ArrayList<CargosBIDTO>();
            try {
                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GEN_CARGO_EXTRA_AB_ARTICULO);
                revisarConceptoArticulo = param != null && !StringUtils.isBlank(param.getValor()) && "1".equals(StringUtils.trim(param.getValor()));
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CARGOS_EXTRA_ACTIVAR_BUSCADOR_ARTICULO);
                activoBuscadorArticulo = param != null && !StringUtils.isBlank(param.getValor()) && "1".equals(param.getValor());
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GEN_CARGO_EXTRA_AB_ARTICULO_ALMACEN);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    codAlmacen = Long.parseLong(StringUtils.trim(param.getValor()));
                }
                param = null;
                cliente = clienteCCBusiness.findById(cliente);

                bloqueado = clienteBloqueoCCBusiness.bloqueado(new ClienteBloqueoCCDTO(cliente.getId())) >= 1;

                PeriodosBIDTO filtroPeriodos = new PeriodosBIDTO();
                filtroPeriodos.setCodCiclo(cliente.getCiclo().getId());
                filtroPeriodos.setIndMostrar(1);
                filtroPeriodos.setFechaLimite(periodosBIBusiness.fechaLimiteMostrarPeriodosCombo());
                // condición para no incluir los facturados del cliente.
                filtroPeriodos.setCodClienteFacturado(cliente.getId());
                comboPeriodos = new ArrayList<SelectItem>();
                periodos = periodosBIBusiness.find(filtroPeriodos);
                if (periodos != null && !periodos.isEmpty()) {
                    for (PeriodosBIDTO item : periodos) {
                        comboPeriodos.add(new SelectItem(item.getId(),
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CARGOS_EXTRA_CICLOS_PERIODOS,
                                        String.valueOf(item.getCodCiclo()), sdf.format(item.getFecDesde()), sdf.format(item.getFecHasta()))));
                        cachePeriodos.put(item.getId(), item);
                    }
                }
                periodos = null;

                filtroPeriodos = null;

                loadCargos();

            } catch (BusinessException e) {
                cliente = null;
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                cliente = null;
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }

            // inicializamos el buscador de conceptos
            this.buscarConceptos.getFiltro().setTipConcepto(TipoConcepto.CARGOS.getValue());
            this.buscarConceptos.setBloquearConceptoCobro(true);

            // inicializamos artículos
            if (articulosSearch.getFiltro() == null) {
                articulosSearch.setFiltro(new IVArticulosCCDTO());
            }
            articulosSearch.getFiltro().setIndGenCargoExtra(1);
            articulosSearch.getFiltro().setNumAtributos(0l);
            articulosSearch.addListener(new ListenerArticulosSearch() {
                @Override
                public void guardar(List<IVArticulosCCDTO> dir) {
                    CargosManagerBean.this.articuloSeleccionado(dir);
                }

                @Override
                public long getIDBean() {
                    return 1;
                }
            });
        } else {
            // TODO: messaje de error
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO)));
        }
    }

    private void loadCargos() throws BusinessException, RuleException {
        cargosOriginales = new HashMap<>();
        CargosBIDTO filtroCargo = new CargosBIDTO();
        filtroCargo.setCodCliente(cliente.getId());
        filtroCargo.setCodAbonado(codAbonado);
        cargos = cargosBIBusiness.find(filtroCargo);
        if (cargos != null && !cargos.isEmpty()) {
            for (CargosBIDTO item : cargos) {
                if (StringUtils.isBlank(item.getTxtConcepto())) {
                    item.setTxtConcepto(item.getConcepto().getName());
                }

                cargosOriginales.put(item.getId(), UtilsEnum.instance.clone(item));
            }
        }
    }

    private boolean cargoModificado(CargosBIDTO cargo) {
        CargosBIDTO cargoOriginal = cargosOriginales.get(cargo.getId());

        if (!cargo.getPeriodo().getId().equals(cargoOriginal.getPeriodo().getId()))
            return true;

        if (cargo.getFecCargos().compareTo(cargoOriginal.getFecCargos()) != 0)
            return true;

        if (!cargo.getConcepto().getId().equals(cargoOriginal.getConcepto().getId()))
            return true;

        if (!cargo.getImpCargo().equals(cargoOriginal.getImpCargo()))
            return true;

        if (!cargo.getTxtConcepto().equals(cargoOriginal.getTxtConcepto()))
            return true;

        return !cargo.getNumUnidades().equals(cargoOriginal.getNumUnidades());
    }

    private ClienteCCDTO processRequest() {
        ClienteCCDTO cli = null;
        String sid = JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase());
        if (!StringUtils.isBlank(sid)) {
            cli = new ClienteCCDTO();
            try {
                cli.setId(Long.parseLong(sid.trim()));
            } catch (Exception ex) {
                cli = null;
            }
        }

        codAbonado = null;
        sid = JSFUtils.instance.getParameter(AttributeEnum.COD_ABONADO.name().toLowerCase());
        if (!StringUtils.isBlank(sid)) {
            try {
                codAbonado = Long.parseLong(sid.trim());
            } catch (Exception ex) {
                codAbonado = null;
            }
        }

        return cli;
    }

    public void abrirBuscadorConceptos(ActionEvent evt) {
        selected = (CargosBIDTO) evt.getComponent().getAttributes().get("ele");
        showDeshacer = false;
        this.buscarConceptos.getFiltro().setTipConcepto(3l);
        this.buscarConceptos.abrir(new CallBackAction() {
            @Override
            public void action() {
                cargarConcepto();
            }
        });
    }

    public void abrirBuscadorAticulos(ActionEvent evt) {
        selected = (CargosBIDTO) evt.getComponent().getAttributes().get("ele");
        showDeshacer = false;
        if (selected != null) {
            articulosSearch.find();
            articulosSearch.mostrar();
        }
    }

    private void articuloSeleccionado(List<IVArticulosCCDTO> dir) {
        if (dir != null && !dir.isEmpty() && selected != null) {
            IVArticulosCCDTO articulo = dir.get(0);

            if (articulo.getConcepto() != null && articulo.getConcepto().getId() != null) {

                selected.setConcepto(articulo.getConcepto());
                selected.setTxtConcepto(articulo.getConcepto().getName());
                selected.setIndDebe(articulo.getConcepto().getIndDebe() != null ? articulo.getConcepto().getIndDebe().intValue() : null);
                selected.setCodArticulo(articulo.getId());
                selected.setCodAlmacen(codAlmacen);

                if (articulo != null && articulo.getIndGenCargoExtra() != null && articulo.getIndGenCargoExtra().intValue() == 1) {
                    selected.setNumUnidades(1d);
                    selected.setImpCargo(articulo.getImpVenta());
                }
            }
        }
    }

    private void cargarConcepto() {
        ConceptosBIDTO concepto = buscarConceptos.getSelected();
        if (selected != null && concepto != null) {
            selected.setConcepto(concepto);
            selected.setTxtConcepto(concepto.getName());
            selected.setIndDebe(concepto.getIndDebe() != null ? concepto.getIndDebe().intValue() : null);
            selected.setImpCargo(concepto.getImporte());
            if (revisarConceptoArticulo) {
                IVArticulosCCDTO articulo = new IVArticulosCCDTO();
                try {
                    articulo.setConcepto(concepto);
                    articulo = ivArticulosCCBusiness.buscarPorConcepto(articulo);
                } catch (BusinessException e) {
                    articulo = null;
                }
                if (articulo != null && articulo.getIndGenCargoExtra() != null && articulo.getIndGenCargoExtra().intValue() == 1) {
                    selected.setNumUnidades(1d);
                    selected.setImpCargo(articulo.getImpVenta());
                }
            }
        }
    }

    public void anadir(ActionEvent evt) {
        showDeshacer = false;
        if (cargos == null) {
            cargos = new ArrayList<CargosBIDTO>();
        }

        CargosBIDTO item = new CargosBIDTO();
        item.setNumCargo(1l);
        item.setCodCliente(cliente.getId());
        item.setCodAbonado(-1l);
        item.setCodModulo(6l);
        item.setNumUnidades(0d);
        item.setIndFacturable(1);
        item.setNumFactinterno(0l);
        item.setImpCargo(0.0d);
        item.setValDto(null);
        item.setCodCtodto(null);
        item.setTipDto(null);
        item.setCodConceptorel(null);
        item.setPeriodo(new PeriodosBIDTO());
        item.setFecCargos(new Date());
        cargos.add(item);
    }

    public void reviewImp(CargosBIDTO item) {
        if (item != null) {
            item.setImpCargo(item.getImpCargo() == null ? 0 : item.getImpCargo());
            if (item.getImpCargo().doubleValue() == 0) {
                // Cargos extra con Importe 0
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CARGOS_EXTRA_VAL_IMPORTE_CERO)));
            }

            if (item.getImpCargo().doubleValue() < 0) {
                // El importe debe ser mayor o igual q 0
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CARGOS_EXTRA_VAL_IMPORTE_NEGATIVO)));
            }

        }
    }

    public void enviar(ActionEvent evt) {
        showDeshacer = false;
        try {
            outcome = null;
            if (validar()) {
                // TODO Falta transaccionabilidad.
                if (cargos != null && !cargos.isEmpty()) {
                    PeriodosBIDTO aux = null;
                    for (CargosBIDTO item : cargos) {
                        aux = cachePeriodos.get(item.getPeriodo().getId());
                        if (aux != null) {
                            item.getPeriodo().setFecDesde(aux.getFecDesde());
                            item.getPeriodo().setFecHasta(aux.getFecHasta());
                            item.getPeriodo().setCodCiclo(aux.getCodCiclo());
                        }

                        if (codAbonado != null) {
                            item.setCodAbonado(codAbonado);
                        }
                        if (item.getId() != null) {
                            if (cargoModificado(item))
                                cargosBIBusiness.modify(item);
                        } else {
                            cargosBIBusiness.create(item);
                        }
                    }
                }

                if (eliminar != null && !eliminar.isEmpty()) {
                    for (CargosBIDTO item : eliminar) {
                        if (item.getId() != null) {
                            cargosBIBusiness.delete(item);
                        }
                    }
                }
                volver(null);// Redireccionamos a la pantalla de servicios si todo ha ido ok
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    private boolean validar() {
        int contador = 1;
        boolean valid = true;

        for (CargosBIDTO item : cargos) {
            if (item.getFecCargos() == null) {
                valid = false;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CARGOS_EXTRA_VAL_FECHA, String.valueOf(contador))));
            }

            if (StringUtils.isBlank(item.getTxtConcepto())) {
                valid = false;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CARGOS_EXTRA_VAL_CONCEPTO, String.valueOf(contador))));
            }

            if (item.getImpCargo() == null || item.getImpCargo() < 0) {
                valid = false;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CARGOS_EXTRA_VAL_PRECIO, String.valueOf(contador))));
            }

            if (item.getNumUnidades() == null || item.getNumUnidades() <= 0) {
                valid = false;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CARGOS_EXTRA_VAL_UNIDADES, String.valueOf(contador))));
            }

            if (item.getConcepto() == null || item.getConcepto().getId() == null || item.getConcepto().getId() <= 0) {
                valid = false;
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_CARGOS_EXTRA_VAL_SELECT_CONCEPTO, String.valueOf(contador))));
            }

            if (item.getPeriodo() == null || item.getPeriodo().getId() == null) {
                valid = false;
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_CARGOS_EXTRA_VAL_SELECT_PERIODO, String.valueOf(contador))));
            }

            contador++;
        }

        return valid;

    }

    public void eliminar(ActionEvent evt) {
        if (selected != null && cargos != null && !cargos.isEmpty()
                && (selected.getNumFactinterno() == null || selected.getNumFactinterno().longValue() == 0)) {
            cargos.remove(selected);
            if (eliminar == null) {
                eliminar = new ArrayList<CargosBIDTO>();
            }
            eliminar.add(selected);
            showDeshacer = true;

            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUCCESS_DELETE)));
        }

    }

    public void preparaEliminar(ActionEvent evt) {
        showDeshacer = false;
        selected = (CargosBIDTO) evt.getComponent().getAttributes().get("ele");
    }

    public void deshacer(ActionEvent evt) {
        if (selected != null) {
            cargos.add(selected);
            eliminar.remove(selected);
            showDeshacer = false;
        }
    }

    public void redireccionCliente(ActionEvent evt) {
        if (cliente != null && cliente.getId() != null && cliente.getCodSec() != null) {
            outcome = StaticRed.EDITAR_CLIENTE + "?faces-redirect=true&amp;id=" + cliente.getId() + "&amp;codSec=" + cliente.getCodSec();
        }
    }

    public void volver(ActionEvent evt) {
        outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                + cliente.getId();
    }

    public String redireccion() {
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
     * @return the periodosBIBusiness
     */
    public IPeriodosBIBusiness getPeriodosBIBusiness() {
        return periodosBIBusiness;
    }

    /**
     * @param periodosBIBusiness
     *            the periodosBIBusiness to set
     */
    public void setPeriodosBIBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        this.periodosBIBusiness = periodosBIBusiness;
    }

    /**
     * @return the cargosBIBusiness
     */
    public ICargosBIBusiness getCargosBIBusiness() {
        return cargosBIBusiness;
    }

    /**
     * @param cargosBIBusiness
     *            the cargosBIBusiness to set
     */
    public void setCargosBIBusiness(ICargosBIBusiness cargosBIBusiness) {
        this.cargosBIBusiness = cargosBIBusiness;
    }

    /**
     * @return the buscarConceptos
     */
    public BuscarConceptos getBuscarConceptos() {
        return buscarConceptos;
    }

    /**
     * @param buscarConceptos
     *            the buscarConceptos to set
     */
    public void setBuscarConceptos(BuscarConceptos buscarConceptos) {
        this.buscarConceptos = buscarConceptos;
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
     * @return the comboPeriodos
     */
    public List<SelectItem> getComboPeriodos() {
        return comboPeriodos;
    }

    /**
     * @param comboPeriodos
     *            the comboPeriodos to set
     */
    public void setComboPeriodos(List<SelectItem> comboPeriodos) {
        this.comboPeriodos = comboPeriodos;
    }

    /**
     * @return the cargos
     */
    public List<CargosBIDTO> getCargos() {
        return cargos;
    }

    /**
     * @param cargos
     *            the cargos to set
     */
    public void setCargos(List<CargosBIDTO> cargos) {
        this.cargos = cargos;
    }

    /**
     * @return the selected
     */
    public CargosBIDTO getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(CargosBIDTO selected) {
        this.selected = selected;
    }

    /**
     * @return the showDeshacer
     */
    public boolean isShowDeshacer() {
        return showDeshacer;
    }

    /**
     * @param showDeshacer
     *            the showDeshacer to set
     */
    public void setShowDeshacer(boolean showDeshacer) {
        this.showDeshacer = showDeshacer;
    }

    /**
     * @return the clienteBloqueoCCBusiness
     */
    public IClienteBloqueoCCBusiness getClienteBloqueoCCBusiness() {
        return clienteBloqueoCCBusiness;
    }

    /**
     * @param clienteBloqueoCCBusiness
     *            the clienteBloqueoCCBusiness to set
     */
    public void setClienteBloqueoCCBusiness(IClienteBloqueoCCBusiness clienteBloqueoCCBusiness) {
        this.clienteBloqueoCCBusiness = clienteBloqueoCCBusiness;
    }

    /**
     * @return the bloqueado
     */
    public boolean isBloqueado() {
        return bloqueado;
    }

    /**
     * @param bloqueado
     *            the bloqueado to set
     */
    public void setBloqueado(boolean bloqueado) {
        this.bloqueado = bloqueado;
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

    /**
     * @return the ivArticulosCCBusiness
     */
    public final IIVArticulosCCBusiness getIvArticulosCCBusiness() {
        return ivArticulosCCBusiness;
    }

    /**
     * @param ivArticulosCCBusiness
     *            the ivArticulosCCBusiness to set
     */
    public final void setIvArticulosCCBusiness(IIVArticulosCCBusiness ivArticulosCCBusiness) {
        this.ivArticulosCCBusiness = ivArticulosCCBusiness;
    }

    /**
     * @return the articulosSearch
     */
    public final IVArticulosSearchComponent getArticulosSearch() {
        return articulosSearch;
    }

    /**
     * @param articulosSearch
     *            the articulosSearch to set
     */
    public final void setArticulosSearch(IVArticulosSearchComponent articulosSearch) {
        this.articulosSearch = articulosSearch;
    }

    /**
     * @return the activoBuscadorArticulo
     */
    public final boolean isActivoBuscadorArticulo() {
        return activoBuscadorArticulo;
    }

    /**
     * @param activoBuscadorArticulo
     *            the activoBuscadorArticulo to set
     */
    public final void setActivoBuscadorArticulo(boolean activoBuscadorArticulo) {
        this.activoBuscadorArticulo = activoBuscadorArticulo;
    }

}

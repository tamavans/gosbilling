package es.gossan.gosbilling.facturas.bi.bean;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.Constantes;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.bean.CallBackAction;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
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
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

public class CargosManagerBean extends BasicBean {

    private static final long serialVersionUID = 7015576349993136894L;
    private static final Logger logger = Logger.getLogger(CargosManagerBean.class);

    private static final long COD_ABONADO_DEFECTO = -1l;

    private IClienteCCBusiness clienteCCBusiness;
    private IPeriodosBIBusiness periodosBIBusiness;
    private ICargosBIBusiness cargosBIBusiness;
    private IClienteBloqueoCCBusiness clienteBloqueoCCBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IIVArticulosCCBusiness ivArticulosCCBusiness;
    private IVArticulosSearchComponent articulosSearch;
    private IAbonadosCCBusiness abonadosCCBusiness;

    private BuscarConceptos buscarConceptos;

    private ClienteCCDTO cliente;
    private AbonadosCCDTO abonado;
    private List<SelectItem> comboPeriodos;
    private Map<Long, PeriodosBIDTO> cachePeriodos = null;
    private List<CargosBIDTO> eliminar;
    private List<CargosBIDTO> cargos;
    private Map<Long, CargosBIDTO> cargosOriginales;
    private CargosBIDTO selected;
    private boolean showDeshacer;
    private boolean bloqueado = true;
    private String outcome;
    private boolean revisarConceptoArticulo = false;
    private boolean activoBuscadorArticulo = false;
    private Long codAlmacen = null;

    @Override
    public void init() {
        try {
            cachePeriodos = new HashMap<>();

            processRequest();

            eliminar = new ArrayList<>();

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GEN_CARGO_EXTRA_AB_ARTICULO);
            revisarConceptoArticulo = param != null && !StringUtils.isBlank(param.getValor()) && "1".equals(StringUtils.trim(param.getValor()));

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CARGOS_EXTRA_ACTIVAR_BUSCADOR_ARTICULO);
            activoBuscadorArticulo = param != null && !StringUtils.isBlank(param.getValor()) && "1".equals(param.getValor());

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GEN_CARGO_EXTRA_AB_ARTICULO_ALMACEN);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                codAlmacen = Long.parseLong(StringUtils.trim(param.getValor()));
            }

            bloqueado = clienteBloqueoCCBusiness.bloqueado(new ClienteBloqueoCCDTO(cliente.getId())) >= 1;

            loadPeriodos();

            loadCargos();

            // inicializamos el buscador de conceptos
            buscarConceptos.getFiltro().setTipConcepto(TipoConcepto.CARGOS.getValue());
            buscarConceptos.setBloquearConceptoCobro(true);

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
        } catch (RuleException e) {
            cliente = null;
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        } catch (Exception e) {
            cliente = null;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    /*
     * Carga los periodos activos que sean próximos para el cliente.
     */
    private void loadPeriodos() throws BusinessException, RuleException {
        comboPeriodos = new ArrayList<>();

        PeriodosBIDTO filtroPeriodos = new PeriodosBIDTO();

        filtroPeriodos.setCodCiclo(cliente.getCiclo().getId());
        filtroPeriodos.setIndMostrar(1);
        filtroPeriodos.setFechaLimite(periodosBIBusiness.fechaLimiteMostrarPeriodosCombo());

        List<PeriodosBIDTO> periodosActivos = periodosBIBusiness.find(filtroPeriodos);

        SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.SHORT);

        filtroPeriodos = new PeriodosBIDTO();
        filtroPeriodos.setCodCliente(cliente.getId());

        PeriodosBIDTO siguientePeriodoCliente = periodosBIBusiness.obtenerSiguientePeriodoAFacturarCliente(filtroPeriodos);

        if (siguientePeriodoCliente == null)
            siguientePeriodoCliente = periodosBIBusiness.obtenerSiguientePeriodoCliente(filtroPeriodos);

        if (periodosActivos != null && !periodosActivos.isEmpty() && siguientePeriodoCliente != null) {

            for (PeriodosBIDTO periodosActivoLoop : periodosActivos) {

                if (periodosActivoLoop.getReverseId() >= siguientePeriodoCliente.getReverseId()) {

                    comboPeriodos.add(new SelectItem(periodosActivoLoop.getId(),
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_CORE_GENERIC_CICLO_PERIODO,
                                    String.valueOf(periodosActivoLoop.getCodCiclo()), sdf.format(periodosActivoLoop.getFecDesde()),
                                    sdf.format(periodosActivoLoop.getFecHasta()))));

                    cachePeriodos.put(periodosActivoLoop.getId(), periodosActivoLoop);
                }
            }
        }
    }

    private void loadCargos() throws BusinessException, RuleException {
        cargosOriginales = new HashMap<>();
        CargosBIDTO filtroCargo = new CargosBIDTO();
        filtroCargo.setCodCliente(cliente.getId());
        filtroCargo.setCodAbonado(abonado != null ? abonado.getId() : null);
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

    private void processRequest() throws BusinessException, RuleException {
        cliente = null;
        abonado = null;

        String pathParam = JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase());
        if (!StringUtils.isBlank(pathParam) && StringUtils.isNumeric(pathParam)) {
            cliente = new ClienteCCDTO(Long.parseLong(pathParam.trim()));
            cliente = clienteCCBusiness.findById(cliente);
        }

        if (cliente == null || cliente.getId() == null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
        }

        pathParam = JSFUtils.instance.getParameter(AttributeEnum.COD_ABONADO.name().toLowerCase());
        if (!StringUtils.isBlank(pathParam) && StringUtils.isNumeric(pathParam)) {
            abonado = new AbonadosCCDTO(Long.parseLong(pathParam.trim()));
            abonado = abonadosCCBusiness.getMinimalById(abonado);

            if (abonado == null || abonado.getId() == null) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
            }
        }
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

                if (articulo.getIndGenCargoExtra() != null && articulo.getIndGenCargoExtra().intValue() == 1) {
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
            selected.setImpCargo(concepto.getImporte() != null ? concepto.getImporte() : 0);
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
            cargos = new ArrayList<>();
        }

        CargosBIDTO item = new CargosBIDTO();
        item.setNumCargo(1l);
        item.setCodCliente(cliente.getId());
        item.setCodAbonado(COD_ABONADO_DEFECTO);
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
                if (cargos != null && !cargos.isEmpty()) {
                    PeriodosBIDTO aux = null;
                    for (CargosBIDTO item : cargos) {
                        aux = cachePeriodos.get(item.getPeriodo().getId());
                        if (aux != null) {
                            item.getPeriodo().setFecDesde(aux.getFecDesde());
                            item.getPeriodo().setFecHasta(aux.getFecHasta());
                            item.getPeriodo().setCodCiclo(aux.getCodCiclo());
                        }

                        item.setCodAbonado(abonado != null ? abonado.getId() : COD_ABONADO_DEFECTO);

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
                volver(null);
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
                eliminar = new ArrayList<>();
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

    public String redireccionEditarCliente() {
        String view = null;
        if (cliente != null && cliente.getId() != null && cliente.getCodSec() != null) {
            view = StaticRed.EDITAR_CLIENTE + "?faces-redirect=true&amp;id=" + cliente.getId() + "&amp;codSec=" + cliente.getCodSec();
        }
        return view;
    }

    public String redireccionEditarAbonado() {
        String view = null;
        if (abonado != null && abonado.getId() != null) {
            view = StaticRed.EDITAR_ABONADO + "?faces-redirect=true&amp;id=" + abonado.getId();
        }
        return view;
    }

    public void volver(ActionEvent evt) {
        outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                + cliente.getId();
    }

    public String redireccion() {
        return outcome;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public void setPeriodosBIBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        this.periodosBIBusiness = periodosBIBusiness;
    }

    public void setCargosBIBusiness(ICargosBIBusiness cargosBIBusiness) {
        this.cargosBIBusiness = cargosBIBusiness;
    }

    public BuscarConceptos getBuscarConceptos() {
        return buscarConceptos;
    }

    public void setBuscarConceptos(BuscarConceptos buscarConceptos) {
        this.buscarConceptos = buscarConceptos;
    }

    public ClienteCCDTO getCliente() {
        return cliente;
    }

    public void setCliente(ClienteCCDTO cliente) {
        this.cliente = cliente;
    }

    public List<SelectItem> getComboPeriodos() {
        return comboPeriodos;
    }

    public void setComboPeriodos(List<SelectItem> comboPeriodos) {
        this.comboPeriodos = comboPeriodos;
    }

    public List<CargosBIDTO> getCargos() {
        return cargos;
    }

    public void setCargos(List<CargosBIDTO> cargos) {
        this.cargos = cargos;
    }

    public CargosBIDTO getSelected() {
        return selected;
    }

    public void setSelected(CargosBIDTO selected) {
        this.selected = selected;
    }

    public boolean isShowDeshacer() {
        return showDeshacer;
    }

    public void setShowDeshacer(boolean showDeshacer) {
        this.showDeshacer = showDeshacer;
    }

    public void setClienteBloqueoCCBusiness(IClienteBloqueoCCBusiness clienteBloqueoCCBusiness) {
        this.clienteBloqueoCCBusiness = clienteBloqueoCCBusiness;
    }

    public boolean isBloqueado() {
        return bloqueado;
    }

    public void setBloqueado(boolean bloqueado) {
        this.bloqueado = bloqueado;
    }

    public final void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public final void setIvArticulosCCBusiness(IIVArticulosCCBusiness ivArticulosCCBusiness) {
        this.ivArticulosCCBusiness = ivArticulosCCBusiness;
    }

    public final IVArticulosSearchComponent getArticulosSearch() {
        return articulosSearch;
    }

    public final void setArticulosSearch(IVArticulosSearchComponent articulosSearch) {
        this.articulosSearch = articulosSearch;
    }

    public final boolean isActivoBuscadorArticulo() {
        return activoBuscadorArticulo;
    }

    public final void setActivoBuscadorArticulo(boolean activoBuscadorArticulo) {
        this.activoBuscadorArticulo = activoBuscadorArticulo;
    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public AbonadosCCDTO getAbonado() {
        return abonado;
    }

    public void setAbonado(AbonadosCCDTO abonado) {
        this.abonado = abonado;
    }

}

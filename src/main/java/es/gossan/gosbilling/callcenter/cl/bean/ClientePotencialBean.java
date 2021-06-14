package es.gossan.gosbilling.callcenter.cl.bean;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.event.NodeSelectEvent;
import org.primefaces.model.DefaultTreeNode;
import org.primefaces.model.TreeNode;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.converter.DecimalNumberConverter;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.jsf.validator.EmailValidator;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.GosSystemEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.validate.ValidateCIFNIF;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoServicioCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.callcenter.cl.business.IBlackListCLBusiness;
import es.gossan.gosbilling.callcenter.cl.dto.AbonadoClientePotencialDTO;
import es.gossan.gosbilling.callcenter.cl.dto.BlackListCLDTO;
import es.gossan.gosbilling.clientes.cc.bean.TipoIdentificacionEnum;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.ITipoIdentificadorCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.TipoIdentificadorCCDTO;
import es.gossan.gosbilling.comercial.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.gosbilling.comercial.mk.business.IPaquetesMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteServicioMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;
import es.gossan.gosbilling.direccion.cc.bean.DireccionGranollersDTO;
import es.gossan.gosbilling.direccion.cc.bean.ListenerDireccionCC;
import es.gossan.gosbilling.direccion.cc.bean.ManagerDireccionCCBean;
import es.gossan.gosbilling.direccion.cc.business.IDireccionGranollersBusiness;
import es.gossan.gosbilling.direccion.cc.business.ITipoCalleCCBusiness;
import es.gossan.gosbilling.direccion.cc.constantes.TipoDireccionEnum;
import es.gossan.gosbilling.direccion.cc.converter.DireccionCCConverter;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import es.gossan.gosbilling.direccion.cc.dto.TipoCalleCCDTO;
import es.gossan.gosbilling.direccion.cc.dto.TipoDireccionCCDTO;
import es.gossan.gosbilling.direccion.ge.business.ILocalidadGEBusiness;
import es.gossan.gosbilling.direccion.ge.dto.LocalidadGEDTO;
import es.gossan.gosbilling.facturas.bi.business.IImpuestoBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.CatImpositivaBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.ImpuestoBIDTO;
import es.gossan.gosbilling.incidencias.sp.business.IIncidenciasPasosSPBusiness;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasPasosSPDTO;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasSPDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.param.sp.business.IAsignacionesSPBusiness;
import es.gossan.gosbilling.param.sp.dto.AsignacionesSPDTO;
import es.gossan.gosbilling.param.sp.dto.EstadosSPDTO;
import es.gossan.gosbilling.param.sp.dto.PrioridadesSPDTO;
import es.gossan.gosbilling.param.sp.dto.TiposSPDTO;
import es.gossan.gosbilling.param.sp.dto.TrabajosSPDTO;

public class ClientePotencialBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -1174652736760428490L;
    private static final Logger logger = Logger.getLogger(ClientePotencialBean.class);

    private IBlackListCLBusiness blackListCLBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private ManagerDireccionCCBean managerDireccionCC;
    private IPaquetesMKBusiness paquetesMKBusiness;
    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;
    private ITipoIdentificadorCCBusiness tipoIdentificadorCCBusiness;
    private IAbonadosCCBusiness abonadosCCBusiness;
    private ILocalidadGEBusiness localidadGEBusiness;
    private ITipoCalleCCBusiness tipoCalleCCBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness;
    private IDireccionGranollersBusiness direccionGranollersBusiness;
    private IAsignacionesSPBusiness asignacionesSPBusiness;
    private IImpuestoBIBusiness impuestoBIBusiness;

    // indica que pantalla mostrar: 0= formulario alta,1= configuracion de paquetes, 2= resumen operacion.
    private int pantalla;

    // configuracion de paquetes
    private TreeNode configuracion;
    private TreeNode selected;
    private List<AbonadoClientePotencialDTO> paquetesContratados;
    private AbonadoClientePotencialDTO abonado;
    private List<PaquetesMKDTO> paquetes;
    private List<AbonadoServicioCCDTO> obligatorios;
    private List<AbonadoServicioCCDTO> opcionales;

    // cliente
    private ClienteCCDTO dto;
    private String direccion;
    private List<SelectItem> identificadorFiscal;

    // validaciones cliente
    private List<BlackListCLDTO> blist = null;
    private List<ClienteCCDTO> clist = null;
    private List<ClienteCCDTO> dlist = null;
    private boolean avisoCliente = false;

    private double costeMensual = 0d;
    private double costeAlta = 0d;

    private boolean crearIncidencia;
    private boolean crearIncidenciaServiciabilidad;
    private String descripcionIncidencia;

    private String serviciabilidad;
    private String estadoServiciabilidadOK = "";
    private boolean mostrarAvisoNotificacionComercial = false;
    private AsignacionesSPDTO comercialANotificar = null;
    private boolean notificarComercial = false;
    private boolean callFinalizar = false;

    @Override
    public void init() {
        ParamGSDTO param;

        pantalla = 0;
        crearIncidencia = false;

        dto = new ClienteCCDTO();
        dto.setTipoIdentificador(new TipoIdentificadorCCDTO(TipoIdentificacionEnum.DNI.getValue(), ""));
        dto.setDireccion(new DireccionCCDTO());
        dto.getDireccion().setTipoDireccion(new TipoDireccionCCDTO(TipoDireccionEnum.FACTURACION.getValor(), null));
        dto.setAbonados(new ArrayList<AbonadosCCDTO>());

        abonado = new AbonadoClientePotencialDTO();
        abonado.setPaquete(new PaquetesMKDTO());
        configuracion = new DefaultTreeNode("Root", null);

        try {
            identificadorFiscal = UtilsEnum.instance.parser2SelectItem(tipoIdentificadorCCBusiness.findAll(null));
            paquetes = paquetesMKBusiness.find(new PaquetesMKDTO(null, null, null, null, null, 1));

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLI_POT_CAT_IMPOSTIVA);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                dto.setCatImpositiva(new CatImpositivaBIDTO(Long.parseLong(param.getValor())));
            }

        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
        }

        // si no existe quiero que continue, este valor se usa en un campo editable que el usuario puede modificar.
        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLIENTE_POTENCIAL_INCIDENCIA_ASIGNACION_COMERCIAL);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                AsignacionesSPDTO asig = null;
                EmailValidator emv = EmailValidator.getInstance();
                for (String ids : StringUtils.split(StringUtils.replace(param.getValor(), ",", ";"), ";")) {
                    if (comercialANotificar == null) {
                        comercialANotificar = asignacionesSPBusiness.findById(new AsignacionesSPDTO(Long.parseLong(StringUtils.trim(ids))));
                    } else {
                        asig = asignacionesSPBusiness.findById(new AsignacionesSPDTO(Long.parseLong(StringUtils.trim(ids))));
                        if (asig != null && emv.validarMail(asig.getEmail())) {
                            comercialANotificar.setEmail(comercialANotificar.getEmail() + ";" + asig.getEmail());
                        }
                    }
                }
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
        }

        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLIENTE_POTENCIAL_ESTADO_SERVICIABILIDAD_OK);

            if (param != null && !StringUtils.isEmpty(param.getValor())) {
                estadoServiciabilidadOK = param.getValor();
            }

        } catch (BusinessException e1) {
            logger.error(e1.getMessage(), e1);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e1.getMessage())));
        }
    }

    public void editarDireccion(ActionEvent event) {
        managerDireccionCC.inicializarDireccion(dto.getDireccion(), new ListenerDireccionCC() {
            @Override
            public void guardarDireccion(DireccionCCDTO dir) {
                DireccionCCConverter direccionConverter;

                dto.setDireccion(dir);

                if (StringUtils.equalsIgnoreCase(GosSystemEnum.instance.value(GosSystemEnum.CLIENTE_ID), "Granollers")) {
                    serviciabilidad = ClientePotencialBean.this.obtenerServiciabilidad(dir);
                    if (serviciabilidad == null) {
                        serviciabilidad = UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_POTENCIA_FORMULARIO_ALTA_DIRECCION_NO_VALIDA);
                    }
                    descripcionIncidencia = null;
                    if (serviciabilidad.equalsIgnoreCase(estadoServiciabilidadOK)) {
                        // crearIncidencia = false;
                        crearIncidenciaServiciabilidad = false;
                    } else {
                        // crearIncidencia = true;
                        direccionConverter = new DireccionCCConverter();
                        crearIncidenciaServiciabilidad = true;
                        descripcionIncidencia = direccionConverter.getAsString(FacesContext.getCurrentInstance(), null, dir)
                                + "\n\n"
                                + UtilsMessagesEnum.instance
                                        .getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_POTENCIA_FORMULARIO_ALTA_SERVICIABILIDAD) + " "
                                + serviciabilidad;
                    }
                }
            }

            @Override
            public long getIDBean() {
                return ClientePotencialBean.serialVersionUID;
            }
        }, true);
        managerDireccionCC.mostrar(false);
        managerDireccionCC.setBloqueo(true);
    }

    public String obtenerServiciabilidad(DireccionCCDTO dir) {
        String serviciabilidad = null;
        DireccionGranollersDTO direccionGranollers;

        try {
            if (direccionGranollersBusiness != null) {

                direccionGranollers = new DireccionGranollersDTO();

                direccionGranollers.setLocalidad(dir.getLocalidad().getName());
                direccionGranollers.setTipoCalle(dir.getTipoCalle().getName());
                direccionGranollers.setCalle(dir.getTxtCalle());
                direccionGranollers.setCodigoPostal(dir.getLocalidad().getPostalCode());
                direccionGranollers.setNumero(dir.getTxtNumero());
                direccionGranollers.setEscalera(dir.getTxtEscalera());
                direccionGranollers.setPlanta(dir.getTxtPlanta());
                direccionGranollers.setPuerta(dir.getTxtPuerta());

                serviciabilidad = direccionGranollersBusiness.obtenerServiciabilidad(direccionGranollers);
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }

        return serviciabilidad;
    }

    public void siguiente(ActionEvent event) {
        callFinalizar = false;
        if (validar()) {
            avisoCliente = false;
            if (pantalla < 2) {
                pantalla++;
            }
        }
    }

    private boolean validar() {
        boolean valido = true;
        List<TipoCalleCCDTO> vTipoCalles;

        if (pantalla == 0) {

            if (!StringUtils.isBlank(dto.getTxtIndfiscal()) && !dto.getTxtIndfiscal().equalsIgnoreCase("SIN INFORMAR")) {
                valido = valido & validarDNI();
            }

            if (valido && !avisoCliente) {
                BlackListCLDTO filtro = new BlackListCLDTO();
                filtro.setTxtNombre(StringUtils.trim(dto.getTxtNombre()));
                String apellidos = StringUtils.isBlank(dto.getTxtApellido()) ? "" : StringUtils.trim(dto.getTxtApellido());
                apellidos += " " + (StringUtils.isBlank(dto.getTxtLastApellido()) ? "" : StringUtils.trim(dto.getTxtLastApellido()));
                filtro.setTxtApellidos(apellidos);
                filtro.setTxtIdentificadorFiscal(dto.getTxtIndfiscal());
                filtro.setTxtTelefono(dto.getTxtNumtelf1());
                filtro.setTxtTelefono2(dto.getTxtNumtelf2());
                filtro.setTxtMail(dto.getTxtEmail());

                try {
                    blist = blackListCLBusiness.findOR(filtro);

                    if (!StringUtils.isBlank(dto.getTxtNombre()) || !StringUtils.isBlank(dto.getTxtApellido())
                            || !StringUtils.isBlank(dto.getTxtLastApellido()) || !StringUtils.isBlank(dto.getTxtIndfiscal())
                            || !StringUtils.isBlank(dto.getTxtNumtelf1()) || !StringUtils.isBlank(dto.getTxtNumtelf2())
                            || !StringUtils.isBlank(dto.getTxtEmail())) {
                        clist = clienteCCBusiness.existeClientePotencial(dto);
                    } else {
                        clist = null;
                    }

                    if (dto.getDireccion().getLocalidad().getId() != null && dto.getDireccion().getLocalidad().getProvinciaGEDTO().getId() != null
                            && dto.getDireccion().getLocalidad().getPaisGEDTO().getId() != null && dto.getDireccion().getTipoCalle().getId() != null) {
                        dlist = clienteCCBusiness.existeDireccionClientePotencial(dto);
                    } else {
                        dlist = null;
                    }

                    if (blist != null && !blist.isEmpty() || clist != null && !clist.isEmpty() || dlist != null && !dlist.isEmpty()) {
                        avisoCliente = true;
                        valido = false;
                    } else {
                        avisoCliente = false;
                    }

                } catch (BusinessException e) {
                    logger.error(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
                }
            }

            if (valido) {
                try {
                    if (dto.getDireccion().getLocalidad().getId() == null) {
                        dto.getDireccion().setLocalidad(localidadGEBusiness.findById(new LocalidadGEDTO(Constantes.LOCALIDAD_SIN_INFORMAR)));
                    }

                    if (dto.getDireccion().getTipoCalle().getId() == null) {
                        /*
                         * Como tipo de calle establezco el tipo por defecto, o el primero de la lista
                         */
                        vTipoCalles = tipoCalleCCBusiness.findAll(new TipoCalleCCDTO());

                        dto.getDireccion().setTipoCalle(vTipoCalles.get(0));
                    }

                    if (StringUtils.isBlank(dto.getDireccion().getTxtCalle())) {
                        dto.getDireccion().setTxtCalle("SIN INFORMAR");
                    }

                    if (StringUtils.isBlank(dto.getDireccion().getCodPostal())) {
                        dto.getDireccion().setCodPostal("SIN INFORMAR");
                    }
                } catch (BusinessException e) {
                    logger.error(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
                } catch (RuleException e) {
                    logger.error(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
                }

                if (StringUtils.isBlank(dto.getTxtNombre())) {
                    dto.setTxtNombre("SIN INFORMAR");
                }

                if (StringUtils.isBlank(dto.getTxtIndfiscal())) {
                    dto.setTxtIndfiscal("SIN INFORMAR");
                }
            }
        }
        return valido;
    }

    private boolean validarDNI() {

        boolean valido = true;

        switch (TipoIdentificacionEnum.inverse(this.dto.getTipoIdentificador().getId().longValue())) {

            case NIF:
                if (!ValidateCIFNIF.instance.validarNIF(dto.getTxtIndfiscal())) {
                    valido = false;
                    FacesContext.getCurrentInstance().addMessage(
                            null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_NIF_NVALID)));
                }
                break;
            case DNI:
                if (!ValidateCIFNIF.instance.validarNIF(dto.getTxtIndfiscal())) {
                    valido = false;
                    FacesContext.getCurrentInstance().addMessage(
                            null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_DNI_NVALID)));
                }
                break;
            case CIF:
                if (!ValidateCIFNIF.instance.validateCif(dto.getTxtIndfiscal())) {
                    valido = false;
                    FacesContext.getCurrentInstance().addMessage(
                            null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_CIF_NVALID)));
                }
                break;
            case NIE:
                if (!ValidateCIFNIF.instance.validarNIE(dto.getTxtIndfiscal())) {
                    valido = false;
                    FacesContext.getCurrentInstance().addMessage(
                            null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_NIE_NVALID)));
                }
                break;
            default:
                // Nada que hacer
        }
        return valido;
    }

    public void atras(ActionEvent event) {
        if (pantalla > 0) {
            pantalla--;
        }

        if (dto.getDireccion().getLocalidad().getId() == Constantes.LOCALIDAD_SIN_INFORMAR) {
            dto.getDireccion().setLocalidad(new LocalidadGEDTO());
        }

        if (dto.getDireccion().getTxtCalle().equalsIgnoreCase("SIN INFORMAR")) {
            dto.getDireccion().setTxtCalle(null);
        }

        if (dto.getDireccion().getCodPostal().equalsIgnoreCase("SIN INFORMAR")) {
            dto.getDireccion().setCodPostal(null);
        }

        if (dto.getTxtNombre().equalsIgnoreCase("SIN INFORMAR")) {
            dto.setTxtNombre(null);
        }

        if (dto.getTxtIndfiscal().equalsIgnoreCase("SIN INFORMAR")) {
            dto.setTxtIndfiscal(null);
        }
    }

    public String cerrar() {
        return StaticRed.HOME + StaticRed.JSF_STATIC_REDIRECT;
    }

    public String cancelar() {
        return StaticRed.HOME + StaticRed.JSF_STATIC_REDIRECT;
    }

    public void cerrarAvisos(ActionEvent evt) {
        avisoCliente = false;
    }

    public void siguienteAvisos(ActionEvent evt) {
        if (callFinalizar)
            finalizar(null);
        else
            siguiente(null);
    }

    private void calcularCosteConfiguracion() {
        costeAlta = 0d;
        costeMensual = 0d;
        if (paquetesContratados != null) {
            for (AbonadoClientePotencialDTO item : paquetesContratados) {
                if (item.getImpPrecio() != null) {
                    costeMensual += item.getImpPrecio();
                }
                if (item.getImpPrecioServicioAlta() != null) {
                    costeAlta += item.getImpPrecioServicioAlta();
                }
            }
        }
    }

    public void manejadorPaquete() {
        if (abonado.getPaquete().getId() != null) {

            if (paquetes != null) {
                for (PaquetesMKDTO p : paquetes) {
                    if (p.getId().equals(abonado.getPaquete().getId())) {
                        /*
                         * Establezco como 0 el IndTelefonia para que no realice ninguna comprobación al respecto
                         */
                        p.setIndTelefonia(0);
                        abonado.setPaquete(p);
                    }
                }
            }

            List<PaqueteServicioMKDTO> servicios = null;
            PaqueteServicioMKDTO filtroServ = new PaqueteServicioMKDTO();
            filtroServ.setPaquete(abonado.getPaquete());
            filtroServ.setVigente(true);
            try {
                servicios = paqueteServicioMKBusiness.find(filtroServ);
                filtroServ = null;
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
            }
            obligatorios = new ArrayList<AbonadoServicioCCDTO>();
            opcionales = new ArrayList<AbonadoServicioCCDTO>();

            if (servicios != null && !servicios.isEmpty()) {
                AbonadoServicioCCDTO ele = null;
                GregorianCalendar g = new GregorianCalendar();
                g.set(GregorianCalendar.DAY_OF_YEAR, 1);
                Date fdesde = g.getTime();
                g = null;
                Double iva = null;
                for (PaqueteServicioMKDTO item : servicios) {

                    if (abonado.getServicios() != null && !abonado.getServicios().isEmpty()) {
                        for (AbonadoServicioCCDTO ab : abonado.getServicios()) {
                            if (ab.getServicio().getId().equals(item.getServicio().getId())) {
                                ele = ab;
                            }
                        }
                    }

                    if (ele == null) {
                        ele = new AbonadoServicioCCDTO();
                        ele.setIndFacturable(item.getIndFacturable());
                        ele.setFecDesde(fdesde);
                        ele.setFecHasta(null);
                        try {
                            iva = impuestoBIBusiness.obtenerImpuestoServicio(new ImpuestoBIDTO().setCodCatImpositivaObject(
                                    dto.getCatImpositiva().getId()).setCodServicio(item.getServicio().getId()));
                            if (iva != null) {
                                ele.setImpPrecio((item.getImpPrecio() * iva / 100) + item.getImpPrecio());
                            } else {
                                ele.setImpPrecio(item.getImpPrecio());
                            }
                        } catch (Exception e) {
                            logger.error(e.getMessage(), e);
                            ele.setImpPrecio(item.getImpPrecio());
                        }
                        ele.setServicio(item.getServicio());
                        ele.setNumCiclosAplicar(null);
                        ele.setNumCiclosFact(1l);
                        ele.setTxtConcepto(item.getServicio().getName());
                        ele.setAbonado(abonado);
                        ele.setSeleccionado(false);
                    }
                    if (item.getIndOpcional() != null && item.getIndOpcional().longValue() == 1) {
                        opcionales.add(ele);
                    } else {
                        obligatorios.add(ele);
                    }
                    ele = null;
                }
            }

        }
    }

    public void paqueteSeleccionado(NodeSelectEvent e) {
        AbonadoClientePotencialDTO a = (AbonadoClientePotencialDTO) e.getTreeNode().getData();
        if (a != null) {
            abonado = a;
            manejadorPaquete();
            selected = e.getTreeNode();
        }
    }

    public void eliminarPaquete(ActionEvent e) {
        if (paquetesContratados != null && !paquetesContratados.isEmpty()) {
            if (paquetesContratados.contains(abonado)) {
                // List<TreeNode> list = configuracion.getChildren();
                // if (list != null && !list.isEmpty()) {
                // TreeNode toDel = null;
                // for (TreeNode n : list) {
                // if (n.getData() != null && n.getData() == abonado) {
                // toDel = n;
                // break;
                // }
                // }
                // if (toDel != null) {
                // configuracion.getChildren().remove(toDel);
                // }
                // }
                paquetesContratados.remove(abonado);
                configuracion.getChildren().remove(selected);
            }
            calcularCosteConfiguracion();
            nuevoPaquete(e);
        }

    }

    public void nuevoPaquete(ActionEvent e) {
        abonado = new AbonadoClientePotencialDTO();
        abonado.setPaquete(new PaquetesMKDTO());
        obligatorios = null;
        opcionales = null;
        selected = null;
    }

    public void guardarPaquete(ActionEvent e) {
        if (abonado.getPaquete().getId() != null) {
            if (paquetesContratados == null) {
                paquetesContratados = new ArrayList<AbonadoClientePotencialDTO>();
            }

            double totalCiclo = 0d;
            double totalAlta = 0d;

            abonado.setServiciosObligatorios(new ArrayList<AbonadoServicioCCDTO>());
            if (obligatorios != null) {
                for (AbonadoServicioCCDTO item : obligatorios) {
                    abonado.getServiciosObligatorios().add(item);
                    if (item.getIndFacturable() != null && item.getIndFacturable().intValue() == 1) {
                        if (item.getServicio().getIndFacturacion() == null || item.getServicio().getIndFacturacion().intValue() == 1) {
                            totalCiclo += item.getImpPrecio() != null ? item.getImpPrecio().doubleValue() : 0d;
                        } else {
                            totalAlta += item.getImpPrecio() != null ? item.getImpPrecio().doubleValue() : 0d;
                        }
                    }
                }
            }

            abonado.setServicios(new ArrayList<AbonadoServicioCCDTO>());
            if (opcionales != null) {
                for (AbonadoServicioCCDTO item : opcionales) {
                    if (item.isSeleccionado()) {
                        abonado.getServicios().add(item);
                        if (item.getIndFacturable() != null && item.getIndFacturable().intValue() == 1) {
                            if (item.getServicio().getIndFacturacion() == null || item.getServicio().getIndFacturacion().intValue() == 1) {
                                totalCiclo += item.getImpPrecio() != null ? item.getImpPrecio().doubleValue() : 0d;
                            } else {
                                totalAlta += item.getImpPrecio() != null ? item.getImpPrecio().doubleValue() : 0d;
                            }
                        }
                    }
                }
            }

            TreeNode node = null;
            if (!paquetesContratados.contains(abonado)) {
                paquetesContratados.add(abonado);
                node = new DefaultTreeNode(abonado, configuracion);
                node.setSelectable(true);
                node.setType("p");
            } else {
                node = selected;
                node.getChildren().clear();
            }

            TreeNode child = null;
            DecimalFormat df = new DecimalFormat(DecimalNumberConverter.DEF_FORMATO);
            for (AbonadoServicioCCDTO item : abonado.getServicios()) {
                if (item.isbIndFacturable()) {
                    child = new DefaultTreeNode(item.getTxtConcepto() + " [ " + df.format(item.getImpPrecio()) + " ]", node);
                } else {
                    child = new DefaultTreeNode(item.getTxtConcepto() + " [ NF ]", node);
                }
                child.setSelectable(false);
                child.setType("s");
            }

            abonado.setImpPrecio(totalCiclo);
            abonado.setImpPrecioServicioAlta(totalAlta);

            calcularCosteConfiguracion();
            nuevoPaquete(e);
        }
    }

    public void noYFiniliza(ActionEvent evt) {
        notificarComercial = false;
        finalizar(evt);
    }

    public void siYFiniliza(ActionEvent evt) {
        notificarComercial = true;
        finalizar(evt);
    }

    public void finalizar(ActionEvent evt) {

        if (!mostrarAvisoNotificacionComercial && comercialANotificar != null) {
            mostrarAvisoNotificacionComercial = true;
        } else {
            callFinalizar = true;
            if (validar()) {
                mostrarAvisoNotificacionComercial = false;
                dto.setAbonados(new ArrayList<AbonadosCCDTO>());
                if (paquetesContratados != null) {
                    for (AbonadoClientePotencialDTO item : paquetesContratados) {
                        dto.getAbonados().add(item);
                    }
                }

                try {
                    altaClientePotencial();
                    pantalla = 2;
                } catch (BusinessException e) {
                    logger.error(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
                } catch (RuleException e) {
                    logger.debug(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
                }
            }
        }
    }

    private String abonadosToStr() {
        StringBuilder vStrAbonados = new StringBuilder();
        DecimalFormat vDF = new DecimalFormat(DecimalNumberConverter.DEF_FORMATO);

        if (paquetesContratados != null && !paquetesContratados.isEmpty()) {

            for (AbonadoClientePotencialDTO vAbonado : paquetesContratados) {

                if (vStrAbonados.length() != 0) {
                    vStrAbonados.append("\n\n");
                }

                vStrAbonados.append(vAbonado.getPaquete().getName()).append(": ").append(vDF.format(vAbonado.getImpPrecio())).append(" - Alta: ")
                        .append(vDF.format(vAbonado.getImpPrecioServicioAlta()));

                if (vAbonado.getServiciosObligatorios() != null && !vAbonado.getServiciosObligatorios().isEmpty()) {

                    vStrAbonados.append("\n\tSERVICIOS OBLIGATORIOS:");

                    for (AbonadoServicioCCDTO vAbonadoServicio : vAbonado.getServiciosObligatorios()) {

                        if (vAbonadoServicio.isbIndFacturable()) {
                            vStrAbonados.append("\n\t\t").append(vAbonadoServicio.getTxtConcepto()).append(" [ ")
                                    .append(vDF.format(vAbonadoServicio.getImpPrecio())).append(" ]");
                        } else {
                            vStrAbonados.append("\n\t\t").append(vAbonadoServicio.getTxtConcepto()).append(" [ NF ]");
                        }
                    }
                }

                if (vAbonado.getServicios() != null && !vAbonado.getServicios().isEmpty()) {

                    vStrAbonados.append("\n\tSERVICIOS OPCIONALES:");

                    for (AbonadoServicioCCDTO vAbonadoServicio : vAbonado.getServicios()) {

                        if (vAbonadoServicio.isbIndFacturable()) {
                            vStrAbonados.append("\n\t\t").append(vAbonadoServicio.getTxtConcepto())
                                    .append(" [ " + vDF.format(vAbonadoServicio.getImpPrecio())).append(" ]");
                        } else {
                            vStrAbonados.append("\n\t\t").append(vAbonadoServicio.getTxtConcepto()).append(" [ NF ]");
                        }
                    }
                }
            }
        }

        return vStrAbonados.toString();
    }

    public void altaClientePotencial() throws BusinessException, RuleException {
        IncidenciasSPDTO incidencia = null;
        IncidenciasPasosSPDTO incidenciasPasos = null;
        List<AsignacionesSPDTO> asignaciones = null;
        ParamGSDTO param = null;
        Long estadoId = null;
        Long asignacionId = null;
        Long trabajoId = null;
        Long prioridadId = null;
        Long tipoId = null;
        Boolean crearAbonados = false;

        /*
         * Obtengo los parámetros necesarios de gs_param
         */
        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLIENTE_POTENCIAL_INCIDENCIA_ESTADO);

        if (param != null && !StringUtils.isEmpty(param.getValor())) {
            estadoId = Long.parseLong(param.getValor());
        } else {
            estadoId = null;
            logger.warn("Falta el parámetro GS_PARAM.CLIENTE_POTENCIAL_INCIDENCIA_ESTADO");
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLIENTE_POTENCIAL_INCIDENCIA_ASIGNACION);

        if (param != null && !StringUtils.isEmpty(param.getValor())) {
            asignacionId = Long.parseLong(param.getValor());
        } else {
            asignacionId = null;
            logger.warn("Falta el parámetro GS_PARAM.CLIENTE_POTENCIAL_INCIDENCIA_ASIGNACION");
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLIENTE_POTENCIAL_INCIDENCIA_TRABAJO);

        if (param != null && !StringUtils.isEmpty(param.getValor())) {
            trabajoId = Long.parseLong(param.getValor());
        } else {
            trabajoId = null;
            logger.warn("Falta el parámetro GS_PARAM.CLIENTE_POTENCIAL_INCIDENCIA_TRABAJO");
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLIENTE_POTENCIAL_INCIDENCIA_PRIORIDAD);

        if (param != null && !StringUtils.isEmpty(param.getValor())) {
            prioridadId = Long.parseLong(param.getValor());
        } else {
            prioridadId = null;
            logger.warn("Falta el parámetro GS_PARAM.CLIENTE_POTENCIAL_INCIDENCIA_PRIORIDAD");
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLIENTE_POTENCIAL_INCIDENCIA_TIPO);

        if (param != null && !StringUtils.isEmpty(param.getValor())) {
            tipoId = Long.parseLong(param.getValor());
        } else {
            tipoId = null;
            logger.warn("Falta el parámetro GS_PARAM.CLIENTE_POTENCIAL_INCIDENCIA_TIPO");
        }

        /*
         * Verifico que los parámetros necesarios de gs_param tiene valor
         */
        if (estadoId == null || asignacionId == null || trabajoId == null || prioridadId == null || tipoId == null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS));
        }

        /*
         * En las observaciones del cliente le vamos a poner los abonados en texto
         */
        String configuracionPaquetes = abonadosToStr();
        String txtObservacionesUser = dto.getTxtObservaciones();

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLIENTE_POTENCIAL_CREAR_ABONADOS);
        if (param != null && param.getValor().equals("1")) {
            crearAbonados = true;
        }

        if (!crearAbonados) {
            if (!StringUtils.isBlank(configuracionPaquetes)) {
                if (!StringUtils.isBlank(txtObservacionesUser)) {
                    dto.setTxtObservaciones(txtObservacionesUser + "\n" + configuracionPaquetes);
                } else {
                    dto.setTxtObservaciones(configuracionPaquetes);
                }
            }
        }

        /*
         * Doy de alta el cliente
         */
        try {
            clienteCCBusiness.altaClientePotencial(dto);
        } catch (BusinessException | RuleException e) {

            dto.setTxtObservaciones(txtObservacionesUser);
            throw e;
        }

        if (crearAbonados) {
            if (dto.getAbonados() != null && !dto.getAbonados().isEmpty()) {
                for (AbonadosCCDTO item : dto.getAbonados()) {
                    item.setTxtTerminal(item.getPaquete().getName() + "." + String.valueOf(dto.getId()));
                    item.setFecDesde(UtilsEnum.instance.limpiarFecha(new Date()));
                    item.setCliente(dto);
                    item.setDireccion(dto.getDireccion());
                    item.setCiclo(dto.getCiclo());
                    abonadosCCBusiness.create(item);
                }
            }
        }

        /*
         * Doy de alta la incidencia
         */
        if (crearIncidencia && !StringUtils.isEmpty(descripcionIncidencia)) {
            incidenciasPasos = new IncidenciasPasosSPDTO();

            incidencia = new IncidenciasSPDTO();

            incidencia.setCliente(dto);

            incidenciasPasos.setIncidencia(incidencia);
            incidenciasPasos.setTxtDescripcion(descripcionIncidencia);
            incidenciasPasos.setEstado(new EstadosSPDTO(estadoId));
            incidenciasPasos.setTrabajo(new TrabajosSPDTO(trabajoId));
            incidenciasPasos.setPrioridad(new PrioridadesSPDTO(prioridadId));
            incidenciasPasos.setTipo(new TiposSPDTO(tipoId));
            asignaciones = new ArrayList<AsignacionesSPDTO>();

            asignaciones.add(asignacionesSPBusiness.findById(new AsignacionesSPDTO(asignacionId)));

            incidenciasPasos.setAsignaciones(asignaciones);

            incidenciasPasosSPBusiness.create(incidenciasPasos);
            try {
                incidenciasPasosSPBusiness.lanzarNotificaciones(incidenciasPasos);
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            }
        }

        // alta inicidencia notificacion comercial.
        if (notificarComercial && comercialANotificar != null) {
            notificarComercial(configuracionPaquetes);
        }
    }

    private void notificarComercial(String descripcion) throws BusinessException, RuleException {
        IncidenciasSPDTO incidencia = null;
        IncidenciasPasosSPDTO incidenciasPasos = null;
        List<AsignacionesSPDTO> asignaciones = null;
        ParamGSDTO param = null;
        Long estadoId = null;
        Long trabajoId = null;
        Long prioridadId = null;
        Long tipoId = null;

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLIENTE_POTENCIAL_INCIDENCIA_ESTADO_COMERCIAL);

        if (param != null && !StringUtils.isEmpty(param.getValor())) {
            estadoId = Long.parseLong(param.getValor());
        } else {
            estadoId = null;
            logger.warn("Falta el parámetro GS_PARAM.CLIENTE_POTENCIAL_INCIDENCIA_ESTADO");
        }

        // param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLIENTE_POTENCIAL_INCIDENCIA_ASIGNACION_COMERCIAL);

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLIENTE_POTENCIAL_INCIDENCIA_TRABAJO_COMERCIAL);

        if (param != null && !StringUtils.isEmpty(param.getValor())) {
            trabajoId = Long.parseLong(param.getValor());
        } else {
            trabajoId = null;
            logger.warn("Falta el parámetro GS_PARAM.CLIENTE_POTENCIAL_INCIDENCIA_TRABAJO");
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLIENTE_POTENCIAL_INCIDENCIA_PRIORIDAD_COMERCIAL);

        if (param != null && !StringUtils.isEmpty(param.getValor())) {
            prioridadId = Long.parseLong(param.getValor());
        } else {
            prioridadId = null;
            logger.warn("Falta el parámetro GS_PARAM.CLIENTE_POTENCIAL_INCIDENCIA_PRIORIDAD");
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLIENTE_POTENCIAL_INCIDENCIA_TIPO_COMERCIAL);

        if (param != null && !StringUtils.isEmpty(param.getValor())) {
            tipoId = Long.parseLong(param.getValor());
        } else {
            tipoId = null;
            logger.warn("Falta el parámetro GS_PARAM.CLIENTE_POTENCIAL_INCIDENCIA_TIPO");
        }

        /*
         * Verifico que los parámetros necesarios de gs_param tiene valor
         */
        if (estadoId == null || trabajoId == null || prioridadId == null || tipoId == null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS));
        }

        incidenciasPasos = new IncidenciasPasosSPDTO();

        incidencia = new IncidenciasSPDTO();

        incidencia.setCliente(dto);

        incidenciasPasos.setIncidencia(incidencia);
        incidenciasPasos.setTxtDescripcion(dto.getTxtObservaciones());
        incidenciasPasos.setEstado(new EstadosSPDTO(estadoId));
        incidenciasPasos.setTrabajo(new TrabajosSPDTO(trabajoId));
        incidenciasPasos.setPrioridad(new PrioridadesSPDTO(prioridadId));
        incidenciasPasos.setTipo(new TiposSPDTO(tipoId));
        asignaciones = new ArrayList<AsignacionesSPDTO>();

        asignaciones.add(comercialANotificar);

        incidenciasPasos.setAsignaciones(asignaciones);

        incidenciasPasosSPBusiness.create(incidenciasPasos);

        if (!StringUtils.isBlank(comercialANotificar.getEmail())) {
            try {
                incidenciasPasosSPBusiness.lanzarNotificaciones(incidenciasPasos);
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            }
        }
    }

    // / GETTER && SETTER

    /**
     * @return the dto
     */
    public final ClienteCCDTO getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public final void setDto(ClienteCCDTO dto) {
        this.dto = dto;
    }

    /**
     * @return the direccion
     */
    public final String getDireccion() {
        return direccion;
    }

    /**
     * @param direccion
     *            the direccion to set
     */
    public final void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    /**
     * @return the pantalla
     */
    public final int getPantalla() {
        return pantalla;
    }

    /**
     * @param pantalla
     *            the pantalla to set
     */
    public final void setPantalla(int pantalla) {
        this.pantalla = pantalla;
    }

    /**
     * @return the managerDireccionCC
     */
    public final ManagerDireccionCCBean getManagerDireccionCC() {
        return managerDireccionCC;
    }

    /**
     * @param managerDireccionCC
     *            the managerDireccionCC to set
     */
    public final void setManagerDireccionCC(ManagerDireccionCCBean managerDireccionCC) {
        this.managerDireccionCC = managerDireccionCC;
    }

    /**
     * @return the blackListCLBusiness
     */
    public final IBlackListCLBusiness getBlackListCLBusiness() {
        return blackListCLBusiness;
    }

    /**
     * @param blackListCLBusiness
     *            the blackListCLBusiness to set
     */
    public final void setBlackListCLBusiness(IBlackListCLBusiness blackListCLBusiness) {
        this.blackListCLBusiness = blackListCLBusiness;
    }

    /**
     * @return the clienteCCBusiness
     */
    public final IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
    }

    /**
     * @param clienteCCBusiness
     *            the clienteCCBusiness to set
     */
    public final void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    /**
     * @return the blist
     */
    public final List<BlackListCLDTO> getBlist() {
        return blist;
    }

    /**
     * @param blist
     *            the blist to set
     */
    public final void setBlist(List<BlackListCLDTO> blist) {
        this.blist = blist;
    }

    /**
     * @return the clist
     */
    public final List<ClienteCCDTO> getClist() {
        return clist;
    }

    /**
     * @param clist
     *            the clist to set
     */
    public final void setClist(List<ClienteCCDTO> clist) {
        this.clist = clist;
    }

    /**
     * @return the avisoCliente
     */
    public final boolean isAvisoCliente() {
        return avisoCliente;
    }

    /**
     * @param avisoCliente
     *            the avisoCliente to set
     */
    public final void setAvisoCliente(boolean avisoCliente) {
        this.avisoCliente = avisoCliente;
    }

    /**
     * @return the dlist
     */
    public final List<ClienteCCDTO> getDlist() {
        return dlist;
    }

    /**
     * @param dlist
     *            the dlist to set
     */
    public final void setDlist(List<ClienteCCDTO> dlist) {
        this.dlist = dlist;
    }

    /**
     * @return the paquetesMKBusiness
     */
    public final IPaquetesMKBusiness getPaquetesMKBusiness() {
        return paquetesMKBusiness;
    }

    /**
     * @param paquetesMKBusiness
     *            the paquetesMKBusiness to set
     */
    public final void setPaquetesMKBusiness(IPaquetesMKBusiness paquetesMKBusiness) {
        this.paquetesMKBusiness = paquetesMKBusiness;
    }

    /**
     * @return the paqueteServicioMKBusiness
     */
    public final IPaqueteServicioMKBusiness getPaqueteServicioMKBusiness() {
        return paqueteServicioMKBusiness;
    }

    /**
     * @param paqueteServicioMKBusiness
     *            the paqueteServicioMKBusiness to set
     */
    public final void setPaqueteServicioMKBusiness(IPaqueteServicioMKBusiness paqueteServicioMKBusiness) {
        this.paqueteServicioMKBusiness = paqueteServicioMKBusiness;
    }

    /**
     * @return the configuracion
     */
    public final TreeNode getConfiguracion() {
        return configuracion;
    }

    /**
     * @param configuracion
     *            the configuracion to set
     */
    public final void setConfiguracion(TreeNode configuracion) {
        this.configuracion = configuracion;
    }

    /**
     * @return the paquetesContratados
     */
    public final List<AbonadoClientePotencialDTO> getPaquetesContratados() {
        return paquetesContratados;
    }

    /**
     * @param paquetesContratados
     *            the paquetesContratados to set
     */
    public final void setPaquetesContratados(List<AbonadoClientePotencialDTO> paquetesContratados) {
        this.paquetesContratados = paquetesContratados;
    }

    /**
     * @return the abonado
     */
    public final AbonadoClientePotencialDTO getAbonado() {
        return abonado;
    }

    /**
     * @param abonado
     *            the abonado to set
     */
    public final void setAbonado(AbonadoClientePotencialDTO abonado) {
        this.abonado = abonado;
    }

    /**
     * @return the paquetes
     */
    public final List<PaquetesMKDTO> getPaquetes() {
        return paquetes;
    }

    /**
     * @param paquetes
     *            the paquetes to set
     */
    public final void setPaquetes(List<PaquetesMKDTO> paquetes) {
        this.paquetes = paquetes;
    }

    /**
     * @return the obligatorios
     */
    public final List<AbonadoServicioCCDTO> getObligatorios() {
        return obligatorios;
    }

    /**
     * @param obligatorios
     *            the obligatorios to set
     */
    public final void setObligatorios(List<AbonadoServicioCCDTO> obligatorios) {
        this.obligatorios = obligatorios;
    }

    /**
     * @return the opcionales
     */
    public final List<AbonadoServicioCCDTO> getOpcionales() {
        return opcionales;
    }

    /**
     * @param opcionales
     *            the opcionales to set
     */
    public final void setOpcionales(List<AbonadoServicioCCDTO> opcionales) {
        this.opcionales = opcionales;
    }

    /**
     * @return the costeMensual
     */
    public final double getCosteMensual() {
        return costeMensual;
    }

    /**
     * @param costeMensual
     *            the costeMensual to set
     */
    public final void setCosteMensual(double costeMensual) {
        this.costeMensual = costeMensual;
    }

    /**
     * @return the costeAlta
     */
    public final double getCosteAlta() {
        return costeAlta;
    }

    /**
     * @param costeAlta
     *            the costeAlta to set
     */
    public final void setCosteAlta(double costeAlta) {
        this.costeAlta = costeAlta;
    }

    /**
     * @return the identificadorFiscal
     */
    public final List<SelectItem> getIdentificadorFiscal() {
        return identificadorFiscal;
    }

    /**
     * @param identificadorFiscal
     *            the identificadorFiscal to set
     */
    public final void setIdentificadorFiscal(List<SelectItem> identificadorFiscal) {
        this.identificadorFiscal = identificadorFiscal;
    }

    /**
     * @return the tipoIdentificadorCCBusiness
     */
    public final ITipoIdentificadorCCBusiness getTipoIdentificadorCCBusiness() {
        return tipoIdentificadorCCBusiness;
    }

    /**
     * @param tipoIdentificadorCCBusiness
     *            the tipoIdentificadorCCBusiness to set
     */
    public final void setTipoIdentificadorCCBusiness(ITipoIdentificadorCCBusiness tipoIdentificadorCCBusiness) {
        this.tipoIdentificadorCCBusiness = tipoIdentificadorCCBusiness;
    }

    /**
     * @return the abonadosCCBusiness
     */
    public final IAbonadosCCBusiness getAbonadosCCBusiness() {
        return abonadosCCBusiness;
    }

    /**
     * @param abonadosCCBusiness
     *            the abonadosCCBusiness to set
     */
    public final void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public final ILocalidadGEBusiness getLocalidadGEBusiness() {
        return localidadGEBusiness;
    }

    public final ITipoCalleCCBusiness getTipoCalleCCBusiness() {
        return tipoCalleCCBusiness;
    }

    public final void setLocalidadGEBusiness(ILocalidadGEBusiness localidadGEBusiness) {
        this.localidadGEBusiness = localidadGEBusiness;
    }

    public final void setTipoCalleCCBusiness(ITipoCalleCCBusiness tipoCalleCCBusiness) {
        this.tipoCalleCCBusiness = tipoCalleCCBusiness;
    }

    public final IIncidenciasPasosSPBusiness getIncidenciasPasosSPBusiness() {
        return incidenciasPasosSPBusiness;
    }

    public final boolean isCrearIncidencia() {
        return crearIncidencia;
    }

    public final String getDescripcionIncidencia() {
        return descripcionIncidencia;
    }

    public final void setIncidenciasPasosSPBusiness(IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness) {
        this.incidenciasPasosSPBusiness = incidenciasPasosSPBusiness;
    }

    public final void setCrearIncidencia(boolean crearIncidencia) {
        this.crearIncidencia = crearIncidencia;
    }

    public final void setDescripcionIncidencia(String descripcionIncidencia) {
        this.descripcionIncidencia = descripcionIncidencia;
    }

    public final IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public final void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public final String getServiciabilidad() {
        return serviciabilidad;
    }

    public final void setServiciabilidad(String serviciabilidad) {
        this.serviciabilidad = serviciabilidad;
    }

    public final boolean isCrearIncidenciaServiciabilidad() {
        return crearIncidenciaServiciabilidad;
    }

    public final void setCrearIncidenciaServiciabilidad(boolean crearIncidenciaServiciabilidad) {
        this.crearIncidenciaServiciabilidad = crearIncidenciaServiciabilidad;
    }

    public IDireccionGranollersBusiness getDireccionGranollersBusiness() {
        return direccionGranollersBusiness;
    }

    public void setDireccionGranollersBusiness(IDireccionGranollersBusiness direccionGranollersBusiness) {
        this.direccionGranollersBusiness = direccionGranollersBusiness;
    }

    public boolean isMostrarAvisoNotificacionComercial() {
        return mostrarAvisoNotificacionComercial;
    }

    public void setMostrarAvisoNotificacionComercial(boolean mostrarAvisoNotificacionComercial) {
        this.mostrarAvisoNotificacionComercial = mostrarAvisoNotificacionComercial;
    }

    public AsignacionesSPDTO getComercialANotificar() {
        return comercialANotificar;
    }

    public void setComercialANotificar(AsignacionesSPDTO comercialANotificar) {
        this.comercialANotificar = comercialANotificar;
    }

    public IAsignacionesSPBusiness getAsignacionesSPBusiness() {
        return asignacionesSPBusiness;
    }

    public void setAsignacionesSPBusiness(IAsignacionesSPBusiness asignacionesSPBusiness) {
        this.asignacionesSPBusiness = asignacionesSPBusiness;
    }

    public IImpuestoBIBusiness getImpuestoBIBusiness() {
        return impuestoBIBusiness;
    }

    public void setImpuestoBIBusiness(IImpuestoBIBusiness impuestoBIBusiness) {
        this.impuestoBIBusiness = impuestoBIBusiness;
    }

}

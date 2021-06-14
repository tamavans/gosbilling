/**
 * 
 */
package es.gossan.gosbilling.direccion.cc.bean;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.model.SelectItem;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.context.RequestContext;
import org.springframework.context.annotation.Scope;
import org.springframework.web.context.ContextLoader;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.direccion.cc.business.ICallCallesCCBusiness;
import es.gossan.gosbilling.direccion.cc.business.ICallejeroCCBusiness;
import es.gossan.gosbilling.direccion.cc.business.IDireccionGranollersBusiness;
import es.gossan.gosbilling.direccion.cc.business.ITipoCalleCCBusiness;
import es.gossan.gosbilling.direccion.cc.business.ITipoDireccionCCBusiness;
import es.gossan.gosbilling.direccion.cc.constantes.TipoDireccionEnum;
import es.gossan.gosbilling.direccion.cc.converter.DireccionCCConverter;
import es.gossan.gosbilling.direccion.cc.dto.CallCallesCCDTO;
import es.gossan.gosbilling.direccion.cc.dto.CallejeroCCDTO;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import es.gossan.gosbilling.direccion.cc.dto.TipoCalleCCDTO;
import es.gossan.gosbilling.direccion.cc.dto.TipoDireccionCCDTO;
import es.gossan.gosbilling.direccion.ge.business.ICodigoPostalGEBusiness;
import es.gossan.gosbilling.direccion.ge.business.ILocalidadGEBusiness;
import es.gossan.gosbilling.direccion.ge.business.IPaisGEBusiness;
import es.gossan.gosbilling.direccion.ge.business.IProvinciaGEBusiness;
import es.gossan.gosbilling.direccion.ge.dto.CodigoPostalGEDTO;
import es.gossan.gosbilling.direccion.ge.dto.LocalidadGEDTO;
import es.gossan.gosbilling.direccion.ge.dto.PaisGEDTO;
import es.gossan.gosbilling.direccion.ge.dto.ProvinciaGEDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

/**
 * @author jmsanchezmartagon
 * 
 */
@Scope("view")
public class ManagerDireccionCCBean extends BasicBean {

    private static final long TPCALLE_CALLE = 3l;
    public static final String SNUM = "S/N";

    private static final Logger logger = Logger.getLogger(ManagerDireccionCCBean.class);

    /**
     * serial uid
     */
    private static final long serialVersionUID = 3556408445100582464L;

    private ICallCallesCCBusiness callCallesCCBusiness;
    private ITipoCalleCCBusiness tipoCalleCCBusiness;
    private ITipoDireccionCCBusiness tipoDireccionCCBusiness;
    private ICallejeroCCBusiness callejeroCCBusiness;
    private IParamGSBusiness paramGSBusiness;

    private IPaisGEBusiness paisGEBusiness;
    private IProvinciaGEBusiness provinciaGEBusiness;
    private ILocalidadGEBusiness localidadGEBusiness;
    private IDireccionGranollersBusiness direccionGranollersBusiness;
    private ICodigoPostalGEBusiness codigoPostalGEBusiness;

    private DireccionCCDTO direccion;
    private DireccionCCDTO direccionOriginal;

    private List<LocalidadGEDTO> localidadCache = null;
    private List<SelectItem> listTiposDireccion;
    private List<String> selectedTiposDir;
    private List<String> listTiposCalle;
    private List<CodigoPostalGEDTO> codigoPostalCache;

    private ListenerDireccionCC notificacionDirecta;

    private boolean visible = false;
    // modo bloqueo si true no se permite la modificación del tipo de dirección.
    private boolean bloqueo;
    private boolean enlaceCallejeroActivo;
    private Boolean sinNum;
    private boolean numLibre = false;
    private boolean forceSelection = true;
    private String oldPais = "";
    private String oldProv = "";

    public ManagerDireccionCCBean() {
    }

    public void init() {
        visible = false;
        notificacionDirecta = null;
        bloqueo = false;
        sinNum = Boolean.FALSE;
        direccionOriginal = null;

        direccion = new DireccionCCDTO();
        direccion.setLocalidad(new LocalidadGEDTO());
        direccion.getLocalidad().setPaisGEDTO(new PaisGEDTO());
        direccion.getLocalidad().setProvinciaGEDTO(new ProvinciaGEDTO());
        direccion.setTipoDireccion(new TipoDireccionCCDTO());
        direccion.getTipoCalle().setId(TPCALLE_CALLE);
        sinNum = Boolean.FALSE;

        try {
            ParamGSDTO param = null;

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NUMERO_LIBRE);
            numLibre = (param != null && !StringUtils.isBlank(param.getValor()) && "1".equalsIgnoreCase(param.getValor().trim()));

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CREAR_PARAMETROS_DIRECCION);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                forceSelection = false;
            } else {
                forceSelection = true;
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ACTIVAR_CALLE_CALLEJERO_DIRECCION);
            enlaceCallejeroActivo = (param != null && !StringUtils.isBlank(param.getValor()));

            cargarTiposDireccion();

            List<TipoCalleCCDTO> elist = tipoCalleCCBusiness.findAll(null);
            if (elist != null && !elist.isEmpty()) {
                listTiposCalle = new ArrayList<String>();
                for (TipoCalleCCDTO t : elist) {
                    listTiposCalle.add(t.getName());
                }
            }

        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        } catch (RuleException re) {
            logger.error(re.getMessage(), re);
        }

    }

    /**
     * 
     */
    private void cargarTiposDireccion() throws RuleException, BusinessException {
        listTiposDireccion = UtilsEnum.instance.parser2SelectItem(tipoDireccionCCBusiness.findAll(null),
                Arrays.asList(TipoDireccionEnum.PROVEEDOR.getValor()), isProveedor());
        if (isProveedor()) {
            selectedTiposDir = new ArrayList<String>();
            for (SelectItem item : listTiposDireccion) {
                item.setDisabled(true);
                selectedTiposDir.add(String.valueOf((Long) item.getValue()));
            }
        } else {
            selectedTiposDir = new ArrayList<String>();
            if (direccion != null && direccion.getTipoDireccion() != null && direccion.getTipoDireccion().getId() != null
                    && direccion.getTipoDireccion().getId().longValue() > 0l) {
                for (SelectItem item : listTiposDireccion) {
                    if (item.getValue() != null && ((Long) item.getValue()).longValue() == direccion.getTipoDireccion().getId().longValue()) {
                        selectedTiposDir.add(String.valueOf((Long) item.getValue()));
                    } else {
                        selectedTiposDir.add(null);
                    }
                }
            } else {
                for (SelectItem item : listTiposDireccion) {
                    if (item.getValue() != null && ((Long) item.getValue()).longValue() == TipoDireccionEnum.FACTURACION.getValor()) {
                        selectedTiposDir.add(String.valueOf((Long) item.getValue()));
                    } else {
                        selectedTiposDir.add(null);
                    }
                }
            }
        }

    }

    /**
     * inicializa la dirección, pero sólo se informará al notificador indicado y no a los listeners.
     * 
     * @param dir
     * @param notificador
     */
    public final void inicializarDireccion(DireccionCCDTO dir, ListenerDireccionCC notificador) {
        this.inicializarDireccion(dir, notificador, false);
    }

    public final void inicializarDireccion(DireccionCCDTO dir, ListenerDireccionCC notificador, boolean initGranoller) {

        if (initGranoller) {
            try {
                forceSelection = true;

                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GRANOLLERS_SQL_SERVER);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    direccionGranollersBusiness = (IDireccionGranollersBusiness) ContextLoader.getCurrentWebApplicationContext()
                            .getBean("direccionGranollersBusiness");
                }

                // tipos de calle
                if (direccionGranollersBusiness != null) {
                    listTiposCalle = new ArrayList<String>();
                    List<String> stc = direccionGranollersBusiness.obtenerTipoCalle();
                    if (stc != null && !stc.isEmpty()) {
                        for (String valor : stc) {
                            if (!StringUtils.isBlank(valor))
                                listTiposCalle.add(valor);
                        }
                    }
                }
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
            }
        }

        this.notificacionDirecta = notificador;
        inicializarDireccion(dir);
    }

    /**
     * inicializa una dirección ya cargada en el sistema para su modificación
     * 
     * @param dir
     */
    public final void inicializarDireccion(DireccionCCDTO dir) {

        direccionOriginal = dir;
        direccion = new DireccionCCDTO();

        if (dir.getLocalidad().getPaisGEDTO() == null) {
            dir.getLocalidad().setPaisGEDTO(new PaisGEDTO());
        }
        if (dir.getLocalidad().getProvinciaGEDTO() == null) {
            dir.getLocalidad().setProvinciaGEDTO(new ProvinciaGEDTO());
        }

        try {
            BeanUtils.copyProperties(direccion, direccionOriginal);

            if (direccionOriginal.getLocalidad() == null || StringUtils.isBlank(direccionOriginal.getLocalidad().getName())) {

                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DEF_LOCALIDAD);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    direccion.setLocalidad(localidadGEBusiness.findById(new LocalidadGEDTO(Long.parseLong(param.getValor().trim()), null, null)));
                    if (direccion.getLocalidad() == null) {
                        direccion.setLocalidad(new LocalidadGEDTO());
                    }
                    direccion.setCodPostal(direccion.getLocalidad().getPostalCode());
                } else {

                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DEF_PROVINCIA);
                    if (param != null && !StringUtils.isBlank(param.getValor())) {
                        direccion.getLocalidad().setProvinciaGEDTO(
                                provinciaGEBusiness.findById(new ProvinciaGEDTO(Long.parseLong(param.getValor().trim()), null, null)));
                    } else {
                        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DEF_PAIS);
                        if (param != null && !StringUtils.isBlank(param.getValor())) {
                            direccion.getLocalidad()
                                    .setPaisGEDTO(paisGEBusiness.findById(new PaisGEDTO(Long.parseLong(param.getValor().trim()), null, null)));
                        }
                    }
                }
                if (direccion.getLocalidad().getProvinciaGEDTO() == null)
                    direccion.getLocalidad().setProvinciaGEDTO(new ProvinciaGEDTO());
                if (direccion.getLocalidad().getPaisGEDTO() == null)
                    direccion.getLocalidad().setPaisGEDTO(new PaisGEDTO());
            } else {
                direccion.setLocalidad(new LocalidadGEDTO());
                BeanUtils.copyProperties(direccion.getLocalidad(), direccionOriginal.getLocalidad());

                direccion.getLocalidad().setProvinciaGEDTO(new ProvinciaGEDTO());
                BeanUtils.copyProperties(direccion.getLocalidad().getProvinciaGEDTO(), direccionOriginal.getLocalidad().getProvinciaGEDTO());

                direccion.getLocalidad().setPaisGEDTO(new PaisGEDTO());
                BeanUtils.copyProperties(direccion.getLocalidad().getPaisGEDTO(), direccionOriginal.getLocalidad().getPaisGEDTO());
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        oldPais = direccion.getLocalidad().getPaisGEDTO().getName();
        oldProv = direccion.getLocalidad().getProvinciaGEDTO().getName();

        if (!isNumLibre()) {
            sinNum = StringUtils.equalsIgnoreCase(SNUM, dir.getTxtNumero() != null ? dir.getTxtNumero().trim() : "");
            if (sinNum) {
                dir.setTxtNumero("");
            }
        }

        if (!isProveedor()) {
            if (dir.getIdTiposDireccion() != null && !dir.getIdTiposDireccion().isEmpty()) {
                for (Long item : dir.getIdTiposDireccion())
                    selectedTiposDir.add(String.valueOf(item));
            }
        }
    }

    /* Metodos para completar los combos/filtros de pais, prov, loc y calle */
    /**
     * 
     * @param name
     * @return
     */
    public List<String> completarPais(String name) {
        List<String> result = new ArrayList<String>();
        List<PaisGEDTO> elist = null;

        try {
            if (direccionGranollersBusiness != null) {
                result = direccionGranollersBusiness.obtenerPaises(new DireccionGranollersDTO().setPais(name));
            } else {
                elist = paisGEBusiness.find(new PaisGEDTO(null, name + "%", null));
                for (PaisGEDTO item : elist) {
                    result.add(item.getName());
                }
            }
            direccion.getLocalidad().getPaisGEDTO().setName(name);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
        }

        return result;
    }

    public List<String> completarProv(String name) {
        List<String> result = new ArrayList<String>();
        List<ProvinciaGEDTO> elist = null;

        if (!StringUtils.isBlank(direccion.getLocalidad().getPaisGEDTO().getName())) {
            try {
                if (direccionGranollersBusiness != null) {
                    result = direccionGranollersBusiness.obtenerProvincia(new DireccionGranollersDTO()
                            .setPais(StringUtils.trim(direccion.getLocalidad().getPaisGEDTO().getName())).setProvincia(name));
                } else {
                    ProvinciaGEDTO filter = new ProvinciaGEDTO(null, name + "%", null);
                    filter.setPaisGEDTO(new PaisGEDTO(null, StringUtils.trim(direccion.getLocalidad().getPaisGEDTO().getName()), null));
                    elist = provinciaGEBusiness.find(filter);
                    for (ProvinciaGEDTO item : elist) {
                        result.add(item.getName());
                    }
                }
                direccion.getLocalidad().getProvinciaGEDTO().setName(name);
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
            }
        } else {
            JSFUtils.instance.addMessage(FacesMessage.SEVERITY_WARN, FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_VAL_PAIS);
        }
        return result;
    }

    public List<String> completarLoc(String name) {
        List<String> result = new ArrayList<String>();

        if (!StringUtils.isBlank(direccion.getLocalidad().getProvinciaGEDTO().getName())) {
            try {
                if (direccionGranollersBusiness != null) {
                    result = direccionGranollersBusiness.obtenerLocalidad(
                            new DireccionGranollersDTO().setPais(StringUtils.trim(direccion.getLocalidad().getPaisGEDTO().getName()))
                                    .setProvincia(StringUtils.trim(direccion.getLocalidad().getProvinciaGEDTO().getName())).setLocalidad(name));
                } else {
                    LocalidadGEDTO filter = new LocalidadGEDTO(null, null, name + "%");
                    filter.setPaisGEDTO(new PaisGEDTO(null, StringUtils.trim(direccion.getLocalidad().getPaisGEDTO().getName()), null));
                    filter.setProvinciaGEDTO(
                            new ProvinciaGEDTO(null, "%" + StringUtils.trim(direccion.getLocalidad().getProvinciaGEDTO().getName()) + "%", null));
                    localidadCache = localidadGEBusiness.find(filter);
                    for (LocalidadGEDTO item : localidadCache) {
                        result.add(item.getName());
                    }
                }
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
            }
        } else {
            JSFUtils.instance.addMessage(FacesMessage.SEVERITY_WARN, FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_VAL_PROV);
        }
        return result;
    }

    public void paisSeleccionado() {
        if (!StringUtils.equalsIgnoreCase(oldPais, direccion.getLocalidad().getPaisGEDTO().getName())) {
            direccion.getLocalidad().setName("");
            direccion.getLocalidad().getProvinciaGEDTO().setName("");
            oldProv = "";
        }
        oldPais = direccion.getLocalidad().getPaisGEDTO().getName();
    }

    public void provSeleccionado() {
        if (!StringUtils.equalsIgnoreCase(oldProv, direccion.getLocalidad().getProvinciaGEDTO().getName())) {
            direccion.getLocalidad().setName("");
        }
        oldProv = direccion.getLocalidad().getPaisGEDTO().getName();
    }

    public void locSeleccionado() {
        if (localidadCache == null || localidadCache.isEmpty()) { // si no está cargado, lo cargamos
            try {
                LocalidadGEDTO filter = new LocalidadGEDTO(null, null, null);
                filter.setPaisGEDTO(new PaisGEDTO(null, StringUtils.trim(direccion.getLocalidad().getPaisGEDTO().getName()), null));
                filter.setProvinciaGEDTO(
                        new ProvinciaGEDTO(null, "%" + StringUtils.trim(direccion.getLocalidad().getProvinciaGEDTO().getName()) + "%", null));
                localidadCache = localidadGEBusiness.find(filter);
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
            }
        }
        if (localidadCache != null && !localidadCache.isEmpty()) {
            for (LocalidadGEDTO item : localidadCache) {
                if (item.getName().equalsIgnoreCase(direccion.getLocalidad().getName())) {
                    direccion.getLocalidad().getProvinciaGEDTO().setId(item.getProvinciaGEDTO().getId());
                    direccion.getLocalidad().setId(item.getId());
                    direccion.setCodPostal(item.getPostalCode());
                    break;
                }
            }
        }

    }

    public List<String> completarCodigoPostal(String codigoPostal) {
        List<String> result = new ArrayList<String>();

        try {
            if (direccionGranollersBusiness != null) {
                result = direccionGranollersBusiness
                        .obtenerCodigoPostal(new DireccionGranollersDTO().setPais(StringUtils.trim(direccion.getLocalidad().getPaisGEDTO().getName()))
                                .setProvincia(StringUtils.trim(direccion.getLocalidad().getProvinciaGEDTO().getName()))
                                .setLocalidad(direccion.getLocalidad().getName()).setCodigoPostal(codigoPostal));
            } else {
                if (!StringUtils.isBlank(direccion.getLocalidad().getName())) {

                    CodigoPostalGEDTO filter = new CodigoPostalGEDTO();

                    filter.setCodPostal(codigoPostal + "%");
                    filter.setLocalidadGEDTO(new LocalidadGEDTO(null, null, "%" + StringUtils.trim(direccion.getLocalidad().getName()) + "%"));

                    codigoPostalCache = codigoPostalGEBusiness.find(filter);

                    for (CodigoPostalGEDTO item : codigoPostalCache) {
                        result.add(item.getCodPostal());
                    }
                } else {
                    JSFUtils.instance.addMessage(FacesMessage.SEVERITY_WARN, FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_VAL_PROV);
                }
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
        }
        return result;
    }

    public List<String> completarCallCalle(String name) {
        List<String> result = new ArrayList<String>();
        List<CallCallesCCDTO> elist = null;

        try {
            if (direccionGranollersBusiness != null) {
                result = direccionGranollersBusiness
                        .obtenerCalle(new DireccionGranollersDTO().setPais(StringUtils.trim(direccion.getLocalidad().getPaisGEDTO().getName()))
                                .setProvincia(StringUtils.trim(direccion.getLocalidad().getProvinciaGEDTO().getName()))
                                .setLocalidad(direccion.getLocalidad().getName()).setCalle(name));
            } else {
                elist = callCallesCCBusiness.find(new CallCallesCCDTO("%" + name + "%"));
                for (CallCallesCCDTO item : elist) {
                    result.add(item.getName());
                }
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
        }
        return result;
    }

    /**
     * 
     * @param iniciaParametrosSistema
     *            indica si tiene que leer del properties
     */
    public void mostrar(boolean iniciaParametrosSistema) {
        visible = true;
        try {
            cargarTiposDireccion();
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    public void cerrar() {
        visible = false;
    }

    public void handleCalle() {
        if (enlaceCallejeroActivo) {
            try {
                CallejeroCCDTO callejero = null;
                callejero = new CallejeroCCDTO();
                callejero.setCodCallejero(this.direccion.getTxtCalle());
                callejero = callejeroCCBusiness.findById(callejero);
                if (callejero != null) {
                    direccion.setTxtNumero(callejero.getTxtPrimernumeropolicia());
                    direccion.setTxtBloque(callejero.getTxtBloque());
                    direccion.setCodPostal(callejero.getTxtCodpostal());
                    direccion.setTxtEscalera(callejero.getTxtEscalera());
                    direccion.setTxtPlanta(callejero.getTxtPlanta());
                    direccion.setTxtLetra(callejero.getTxtPrimeraletra());
                    direccion.setTxtPuerta(callejero.getTxtPuerta());
                    direccion.setTxtCoordenadasX(callejero.getTxtX());
                    direccion.setTxtCoordenadasY(callejero.getTxtY());
                    String txtCalle = direccion.getTxtCalle();
                    direccion.setTxtCalle(callejero.getTxtNombrevia());
                    direccion.setTxtObservaciones(DireccionCCConverter.generarCalle(direccion));
                    direccion.setTxtCalle(txtCalle);
                    if (direccion.getTipoCalle() == null)
                        direccion.setTipoCalle(new TipoCalleCCDTO());
                    if (!StringUtils.isBlank(callejero.getCodVia()))
                        try {
                            direccion.getTipoCalle().setId(Long.parseLong(callejero.getCodVia()));
                        } catch (Exception ex) {
                            logger.error(ex.getMessage(), ex);
                        }
                    txtCalle = null;
                }
            } catch (BusinessException | RuleException e) {
                logger.error(e.getMessage(), e);
            }
        }
    }

    public void guardarDireccion() {
        if (validarDireccion()) {
            direccion.setIdTiposDireccion(new ArrayList<Long>());
            Long val = null;

            for (String item : selectedTiposDir) {
                if (item != null) {
                    val = Long.parseLong((String) item);
                    if (val.longValue() > 0l) {
                        direccion.getIdTiposDireccion().add(val);
                    }
                }
            }

            // inicializamos localidad
            try {
                List<TipoCalleCCDTO> tipos = tipoCalleCCBusiness.find(new TipoCalleCCDTO(null, direccion.getTipoCalle().getName()));
                if (tipos != null && !tipos.isEmpty()) {
                    direccion.setTipoCalle(tipos.get(0));
                } else {
                    tipoCalleCCBusiness.create(direccion.getTipoCalle());
                }
                tipos = null;
                // List<LocalidadGEDTO> locs = localidadGEBusiness.find(new LocalidadGEDTO(null, null, direccion.getLocalidad().getName()));
                // if (locs != null && !locs.isEmpty()) {
                // direccion.setLocalidad(locs.get(0));
                // } else {

                direccion.getLocalidad().setId(null);
                if (localidadCache == null || localidadCache.isEmpty()) { // si no está cargado, lo cargamos
                    try {
                        LocalidadGEDTO filter = new LocalidadGEDTO(null, null, direccion.getLocalidad().getName());
                        filter.setPaisGEDTO(new PaisGEDTO(null, StringUtils.trim(direccion.getLocalidad().getPaisGEDTO().getName()), null));
                        filter.setProvinciaGEDTO(
                                new ProvinciaGEDTO(null, "%" + StringUtils.trim(direccion.getLocalidad().getProvinciaGEDTO().getName()) + "%", null));
                        localidadCache = localidadGEBusiness.find(filter);
                    } catch (BusinessException e) {
                        logger.error(e.getMessage(), e);
                    } catch (RuleException e) {
                        logger.debug(e.getMessage(), e);
                    }
                }
                if (localidadCache != null && !localidadCache.isEmpty()) {
                    for (LocalidadGEDTO item : localidadCache) {
                        if (item.getName().equalsIgnoreCase(direccion.getLocalidad().getName())) {
                            if (direccion.getLocalidad().getProvinciaGEDTO() == null) {
                                direccion.getLocalidad().setProvinciaGEDTO(new ProvinciaGEDTO());
                                direccion.getLocalidad().getProvinciaGEDTO().setPaisGEDTO(new PaisGEDTO());
                            }
                            direccion.getLocalidad().getProvinciaGEDTO().setId(item.getProvinciaGEDTO().getId());
                            if (direccion.getLocalidad().getProvinciaGEDTO().getPaisGEDTO() == null) {
                                direccion.getLocalidad().getProvinciaGEDTO().setPaisGEDTO(new PaisGEDTO());
                            }
                            direccion.getLocalidad().getProvinciaGEDTO().getPaisGEDTO().setId(item.getPaisGEDTO().getId());
                            if (direccion.getLocalidad().getPaisGEDTO() == null) {
                                direccion.getLocalidad().setPaisGEDTO(new PaisGEDTO());
                            }
                            direccion.getLocalidad().getPaisGEDTO().setId(item.getPaisGEDTO().getId());
                            direccion.getLocalidad().setId(item.getId());
                            // direccion.setCodPostal(item.getPostalCode());
                            break;
                        }
                    }
                }

                if (direccion.getLocalidad().getId() == null) {
                    List<ProvinciaGEDTO> provs = provinciaGEBusiness
                            .find(new ProvinciaGEDTO(null, direccion.getLocalidad().getProvinciaGEDTO().getName(), null));
                    if (provs != null && !provs.isEmpty()) {
                        ProvinciaGEDTO sel = provs.get(0);
                        direccion.getLocalidad().getProvinciaGEDTO().setId(sel.getId());

                        if (direccion.getLocalidad().getProvinciaGEDTO().getPaisGEDTO() == null) {
                            direccion.getLocalidad().getProvinciaGEDTO().setPaisGEDTO(new PaisGEDTO());
                        }
                        direccion.getLocalidad().getProvinciaGEDTO().getPaisGEDTO().setId(sel.getPaisGEDTO().getId());
                        if (direccion.getLocalidad().getPaisGEDTO() == null) {
                            direccion.getLocalidad().setPaisGEDTO(new PaisGEDTO());
                        }
                        direccion.getLocalidad().getPaisGEDTO().setId(sel.getPaisGEDTO().getId());
                        direccion.getLocalidad().getPaisGEDTO().setName(sel.getPaisGEDTO().getName());

                    } else {
                        List<PaisGEDTO> paises = paisGEBusiness.find(new PaisGEDTO(null, direccion.getLocalidad().getPaisGEDTO().getName(), null));
                        if (paises != null && !paises.isEmpty()) {
                            PaisGEDTO selPais = paises.get(0);
                            direccion.getLocalidad().getProvinciaGEDTO().setPaisGEDTO(new PaisGEDTO());
                            direccion.getLocalidad().getProvinciaGEDTO().getPaisGEDTO().setId(selPais.getId());
                            direccion.getLocalidad().getProvinciaGEDTO().getPaisGEDTO().setName(selPais.getName());

                            if (direccion.getLocalidad().getPaisGEDTO() == null) {
                                direccion.getLocalidad().setPaisGEDTO(new PaisGEDTO());
                            }
                            direccion.getLocalidad().getPaisGEDTO().setId(selPais.getId());
                            direccion.getLocalidad().getPaisGEDTO().setName(selPais.getName());
                        } else {
                            paisGEBusiness.create(direccion.getLocalidad().getPaisGEDTO());
                            direccion.getLocalidad().getProvinciaGEDTO().setPaisGEDTO(direccion.getLocalidad().getPaisGEDTO());
                        }
                        provinciaGEBusiness.create(direccion.getLocalidad().getProvinciaGEDTO());
                    }
                    direccion.getLocalidad().setPaisGEDTO(direccion.getLocalidad().getProvinciaGEDTO().getPaisGEDTO());
                    direccion.getLocalidad().setPostalCode(direccion.getCodPostal());
                    localidadGEBusiness.create(direccion.getLocalidad());
                }

                if (Boolean.TRUE.equals(sinNum)) {
                    direccion.setTxtNumero(SNUM);
                }

                if (direccionOriginal != null) {
                    direccionOriginal.setLocalidad(direccion.getLocalidad());
                    try {
                        BeanUtils.copyProperties(direccionOriginal, direccion);
                    } catch (Exception e) {
                        logger.error(e.getMessage(), e);
                    }
                }

                if (notificacionDirecta != null) {
                    notificacionDirecta.guardarDireccion(direccion);
                    notificacionDirecta = null;
                }
                RequestContext.getCurrentInstance().addCallbackParam("errorValidacion", false);
                cerrar();
            } catch (BusinessException e) {
                RequestContext.getCurrentInstance().addCallbackParam("errorValidacion", true);
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                RequestContext.getCurrentInstance().addCallbackParam("errorValidacion", true);
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        } else {
            RequestContext.getCurrentInstance().addCallbackParam("errorValidacion", true);
        }
    }

    private boolean validarDireccion() {

        boolean valido = true;

        // Tipo dirección
        if (!isProveedor()) {
            boolean selected = false;
            if (selectedTiposDir != null && !selectedTiposDir.isEmpty()) {
                selected = false;
                Long val;
                for (String item : selectedTiposDir) {
                    if (item != null) {
                        val = Long.parseLong((String) item);
                        if (val.longValue() > 0l) {
                            selected = true;
                            break;
                        }
                    }
                }
            }

            if (!selected) {
                JSFUtils.instance.addMessage(FacesMessage.SEVERITY_WARN, FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_VAL_TDIR);
                valido = false;
            }
        }

        if (StringUtils.isBlank(direccion.getLocalidad().getPaisGEDTO().getName())) {
            JSFUtils.instance.addMessage(FacesMessage.SEVERITY_WARN, FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_VAL_PAIS);
            valido = false;
        }

        if (StringUtils.isBlank(direccion.getLocalidad().getProvinciaGEDTO().getName())) {
            JSFUtils.instance.addMessage(FacesMessage.SEVERITY_WARN, FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_VAL_PROV);
            valido = false;
        }

        if (StringUtils.isBlank(direccion.getLocalidad().getName())) {
            JSFUtils.instance.addMessage(FacesMessage.SEVERITY_WARN, FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_VAL_LOC);
            valido = false;
        }

        if (StringUtils.isBlank(direccion.getCodPostal())) {
            JSFUtils.instance.addMessage(FacesMessage.SEVERITY_WARN, FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_VAL_CP);
            valido = false;
        }

        if (StringUtils.isBlank(direccion.getTipoCalle().getName())) {
            JSFUtils.instance.addMessage(FacesMessage.SEVERITY_WARN, FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_VAL_TCALL);
            valido = false;
        }

        if (StringUtils.isBlank(direccion.getTxtCalle())) {
            JSFUtils.instance.addMessage(FacesMessage.SEVERITY_WARN, FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_VAL_CALL);
            valido = false;
        }

        return valido;
    }

    /** getter && setter **/

    public boolean isProveedor() {
        return direccion.getTipoDireccion() != null && direccion.getTipoDireccion().getId() != null
                && direccion.getTipoDireccion().getId().longValue() == TipoDireccionEnum.PROVEEDOR.getValor();
    }

    /**
     * @return the callCallesCCBusiness
     */
    public final ICallCallesCCBusiness getCallCallesCCBusiness() {
        return callCallesCCBusiness;
    }

    /**
     * @param callCallesCCBusiness
     *            the callCallesCCBusiness to set
     */
    public final void setCallCallesCCBusiness(ICallCallesCCBusiness callCallesCCBusiness) {
        this.callCallesCCBusiness = callCallesCCBusiness;
    }

    /**
     * @return the tipoCalleCCBusiness
     */
    public final ITipoCalleCCBusiness getTipoCalleCCBusiness() {
        return tipoCalleCCBusiness;
    }

    /**
     * @param tipoCalleCCBusiness
     *            the tipoCalleCCBusiness to set
     */
    public final void setTipoCalleCCBusiness(ITipoCalleCCBusiness tipoCalleCCBusiness) {
        this.tipoCalleCCBusiness = tipoCalleCCBusiness;
    }

    /**
     * @return the tipoDireccionCCBusiness
     */
    public final ITipoDireccionCCBusiness getTipoDireccionCCBusiness() {
        return tipoDireccionCCBusiness;
    }

    /**
     * @param tipoDireccionCCBusiness
     *            the tipoDireccionCCBusiness to set
     */
    public final void setTipoDireccionCCBusiness(ITipoDireccionCCBusiness tipoDireccionCCBusiness) {
        this.tipoDireccionCCBusiness = tipoDireccionCCBusiness;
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
     * @return the paisGEBusiness
     */
    public final IPaisGEBusiness getPaisGEBusiness() {
        return paisGEBusiness;
    }

    /**
     * @param paisGEBusiness
     *            the paisGEBusiness to set
     */
    public final void setPaisGEBusiness(IPaisGEBusiness paisGEBusiness) {
        this.paisGEBusiness = paisGEBusiness;
    }

    /**
     * @return the provinciaGEBusiness
     */
    public final IProvinciaGEBusiness getProvinciaGEBusiness() {
        return provinciaGEBusiness;
    }

    /**
     * @param provinciaGEBusiness
     *            the provinciaGEBusiness to set
     */
    public final void setProvinciaGEBusiness(IProvinciaGEBusiness provinciaGEBusiness) {
        this.provinciaGEBusiness = provinciaGEBusiness;
    }

    /**
     * @return the localidadGEBusiness
     */
    public final ILocalidadGEBusiness getLocalidadGEBusiness() {
        return localidadGEBusiness;
    }

    /**
     * @param localidadGEBusiness
     *            the localidadGEBusiness to set
     */
    public final void setLocalidadGEBusiness(ILocalidadGEBusiness localidadGEBusiness) {
        this.localidadGEBusiness = localidadGEBusiness;
    }

    /**
     * @return the direccionGranollersBusiness
     */
    public final IDireccionGranollersBusiness getDireccionGranollersBusiness() {
        return direccionGranollersBusiness;
    }

    /**
     * @param direccionGranollersBusiness
     *            the direccionGranollersBusiness to set
     */
    public final void setDireccionGranollersBusiness(IDireccionGranollersBusiness direccionGranollersBusiness) {
        this.direccionGranollersBusiness = direccionGranollersBusiness;
    }

    /**
     * @return the direccion
     */
    public final DireccionCCDTO getDireccion() {
        return direccion;
    }

    /**
     * @param direccion
     *            the direccion to set
     */
    public final void setDireccion(DireccionCCDTO direccion) {
        this.direccion = direccion;
    }

    /**
     * @return the listTiposDireccion
     */
    public final List<SelectItem> getListTiposDireccion() {
        return listTiposDireccion;
    }

    /**
     * @param listTiposDireccion
     *            the listTiposDireccion to set
     */
    public final void setListTiposDireccion(List<SelectItem> listTiposDireccion) {
        this.listTiposDireccion = listTiposDireccion;
    }

    /**
     * @return the selectedTiposDir
     */
    public final List<String> getSelectedTiposDir() {
        return selectedTiposDir;
    }

    /**
     * @param selectedTiposDir
     *            the selectedTiposDir to set
     */
    public final void setSelectedTiposDir(List<String> selectedTiposDir) {
        this.selectedTiposDir = selectedTiposDir;
    }

    /**
     * @return the listTiposCalle
     */
    public final List<String> getListTiposCalle() {
        return listTiposCalle;
    }

    /**
     * @param listTiposCalle
     *            the listTiposCalle to set
     */
    public final void setListTiposCalle(List<String> listTiposCalle) {
        this.listTiposCalle = listTiposCalle;
    }

    /**
     * @return the notificacionDirecta
     */
    public final ListenerDireccionCC getNotificacionDirecta() {
        return notificacionDirecta;
    }

    /**
     * @param notificacionDirecta
     *            the notificacionDirecta to set
     */
    public final void setNotificacionDirecta(ListenerDireccionCC notificacionDirecta) {
        this.notificacionDirecta = notificacionDirecta;
    }

    /**
     * @return the visible
     */
    public final boolean isVisible() {
        return visible;
    }

    /**
     * @param visible
     *            the visible to set
     */
    public final void setVisible(boolean visible) {
        this.visible = visible;
    }

    /**
     * @return the bloqueo
     */
    public final boolean isBloqueo() {
        return bloqueo;
    }

    /**
     * @param bloqueo
     *            the bloqueo to set
     */
    public final void setBloqueo(boolean bloqueo) {
        this.bloqueo = bloqueo;
    }

    /**
     * @return the sinNum
     */
    public final Boolean getSinNum() {
        return sinNum;
    }

    /**
     * @param sinNum
     *            the sinNum to set
     */
    public final void setSinNum(Boolean sinNum) {
        this.sinNum = sinNum;
    }

    /**
     * @return the numLibre
     */
    public final boolean isNumLibre() {
        return numLibre;
    }

    /**
     * @param numLibre
     *            the numLibre to set
     */
    public final void setNumLibre(boolean numLibre) {
        this.numLibre = numLibre;
    }

    /**
     * @return the forceSelection
     */
    public final boolean isForceSelection() {
        return forceSelection;
    }

    /**
     * @param forceSelection
     *            the forceSelection to set
     */
    public final void setForceSelection(boolean forceSelection) {
        this.forceSelection = forceSelection;
    }

    public ICallejeroCCBusiness getCallejeroCCBusiness() {
        return callejeroCCBusiness;
    }

    public void setCallejeroCCBusiness(ICallejeroCCBusiness callejeroCCBusiness) {
        this.callejeroCCBusiness = callejeroCCBusiness;
    }

    public boolean isEnlaceCallejeroActivo() {
        return enlaceCallejeroActivo;
    }

    public void setEnlaceCallejeroActivo(boolean enlaceCallejeroActivo) {
        this.enlaceCallejeroActivo = enlaceCallejeroActivo;
    }

    public ICodigoPostalGEBusiness getCodigoPostalGEBusiness() {
        return codigoPostalGEBusiness;
    }

    public void setCodigoPostalGEBusiness(ICodigoPostalGEBusiness codigoPostalGEBusiness) {
        this.codigoPostalGEBusiness = codigoPostalGEBusiness;
    }

}

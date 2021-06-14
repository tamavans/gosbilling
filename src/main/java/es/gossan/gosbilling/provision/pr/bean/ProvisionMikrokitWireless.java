package es.gossan.gosbilling.provision.pr.bean;

import java.util.ArrayList;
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
import es.gossan.core.jsf.utils.WrapperDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoArticuloCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoArticuloCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.almacen.cc.business.IIVArticulosCCBusiness;
import es.gossan.gosbilling.almacen.cc.dto.IVArticulosCCDTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.provision.pr.business.IMikrokitConnPRBusiness;
import es.gossan.gosbilling.provision.pr.dto.MikrokitConnPRDTO;
import me.legrange.mikrotik.ApiConnection;
import me.legrange.mikrotik.ApiConnectionException;
import me.legrange.mikrotik.MikrotikApiException;

public class ProvisionMikrokitWireless extends BasicBean {

    /**
     * serial uidd
     */
    private static final long serialVersionUID = -7956879011535236109L;
    private static final Logger logger = Logger.getLogger(ProvisionMikrokitWireless.class);
    private static final int SIZE_PASSWD = 10;

    private IMikrokitConnPRBusiness mikrokitConnPRBusiness;
    private IAbonadoArticuloCCBusiness abonadoArticuloCCBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IIVArticulosCCBusiness ivArticulosCCBusiness;

    // conexion api
    private List<MikrokitConnPRDTO> hosts;
    private MikrokitConnPRDTO dto;
    private String host;

    private Long codAbonado;
    private Long codCliente;
    private ClienteCCDTO cliente;
    private String outcome;

    // datos de usuario
    private List<WrapperDTO<AbonadoArticuloCCDTO, Boolean>> macs = null;
    private WrapperDTO<AbonadoArticuloCCDTO, Boolean> selected;
    private String user;
    private String pass;// dni del cliente
    private List<SelectItem> perfilesPPP;
    private String profile;
    private String comment;
    private String customer = "gossan";
    private boolean active = true;
    private String name = "";
    private Integer shareUser = 1;
    private String wEcnAlg = "none";
    private String wEncKey = "";
    private String wEncPsk = "";
    private boolean visible = false;
    private boolean mostrarConexiones = false;
    private String id = null;
    private String profileOrig = null;
    private boolean modoMac = false;

    @Override
    public void init() {
        dto = null;
        try {
            String sId = JSFUtils.instance.getParameter(AttributeEnum.COD_ABONADO.name().toLowerCase());
            codAbonado = Long.parseLong(sId);
            sId = JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase());
            codCliente = Long.parseLong(sId);
        } catch (Exception ex) {
            logger.warn(ex);
            codAbonado = null;
        }

        if (codAbonado != null && codCliente != null) {

            try {

                comment = String.valueOf(codCliente);

                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.MIKROTIK_WL_MAC);
                modoMac = param != null && !StringUtils.isBlank(param.getValor());

                if (modoMac) {
                    macs = new ArrayList<>();
                    AbonadoArticuloCCDTO filtro = new AbonadoArticuloCCDTO();
                    filtro.setAbonado(new AbonadosCCDTO(codAbonado));
                    filtro.getAbonado().setCliente(new ClienteCCDTO(codCliente));

                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.MIKROTIK_WL_COD_ARTICULO);
                    filtro.setArticulosAFiltrar(new ArrayList<>());
                    if (param != null && !StringUtils.isBlank(param.getValor())) {
                        for (String v : StringUtils.split(param.getValor(), ",")) {
                            filtro.getArticulosAFiltrar().add(Long.parseLong(StringUtils.trim(v)));
                        }
                    }
                    List<AbonadoArticuloCCDTO> arts = abonadoArticuloCCBusiness.obtenerArticulosInstalados(filtro);

                    if (arts != null && !arts.isEmpty()) {
                        IVArticulosCCDTO ele = null;
                        for (AbonadoArticuloCCDTO a : arts) {
                            if (UtilsEnum.instance.validarMAC(a.getRefArticulo())) {
                                macs.add(new WrapperDTO<AbonadoArticuloCCDTO, Boolean>(a, null));
                                ele = ivArticulosCCBusiness.findByIdMin(new IVArticulosCCDTO(a.getArticulo().getId()));
                                a.setArticulo(ele);
                            }
                        }
                    }

                    if (!macs.isEmpty())
                        user = macs.get(0).getDto().getRefArticulo();
                    pass = "";
                } else {
                    user = String.valueOf(codAbonado);
                    pass = UtilsEnum.instance.generarCadenaAleatoria(SIZE_PASSWD);
                    active = true;
                    profile = "";
                    id = null;
                    visible = true;
                }

                hosts = mikrokitConnPRBusiness.findAll(null);
                // indAutoConn
                dto = null;
                if (hosts != null) {
                    for (MikrokitConnPRDTO m : hosts) {
                        if (m.getIndAutoConn() != null && m.getIndAutoConn().intValue() == 1) {
                            dto = m;
                            host = m.getHost();
                            break;
                        }
                    }
                }
                inicializarDatosConexion();

                cliente = clienteCCBusiness.findById(new ClienteCCDTO(codCliente));
                if (cliente != null) {
                    name = cliente.getName();
                    pass = cliente.getTxtIndfiscal();
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.MIKROTIK_WL_MOSTRAR_ACCESO);
                mostrarConexiones = param != null && !StringUtils.isBlank(param.getValor()) && "1".equals(param.getValor());
                param = null;

            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    public void handleConnection() {
        dto = null;
        if (!StringUtils.isBlank(host) && hosts != null) {
            for (MikrokitConnPRDTO m : hosts) {
                if (m.getHost().equalsIgnoreCase(host.trim())) {
                    dto = m;
                    break;
                }
            }
        }
        if (dto != null) {
            inicializarDatosConexion();
        }
    }

    private void inicializarDatosConexion() {
        ApiConnection con = null;
        try {
            con = MikrotikAPIConnection.connect(dto.getHost(), dto.getPort() == null ? ApiConnection.DEFAULT_PORT : dto.getPort(),
                    dto.getConnTLS() != null && dto.getConnTLS().intValue() == 1);
            con.login(dto.getUser(), dto.getPass());

            List<Map<String, String>> result = con.execute("/tool/user-manager/profile/print ");
            if (result != null) {
                perfilesPPP = new ArrayList<SelectItem>();
                for (Map<String, String> item : result) {
                    perfilesPPP.add(new SelectItem(item.get("name"), item.get("name")));
                }
            }

            if (modoMac) {
                for (WrapperDTO<AbonadoArticuloCCDTO, Boolean> m : macs) {
                    result = con.execute("/tool/user-manager/user/print where username='" + m.getDto().getRefArticulo() + "'");
                    if (result != null && !result.isEmpty()) {
                        Map<String, String> ele = result.get(0);
                        m.setValue("yes".equalsIgnoreCase(ele.get("disabled")));
                    }
                }
            } else {
                result = con.execute("/tool/user-manager/user/print where username='" + user + "'");
                if (result != null && !result.isEmpty()) {
                    Map<String, String> ele = result.get(0);
                    active = ("no".equalsIgnoreCase(ele.get("disabled")) || "false".equalsIgnoreCase(ele.get("disabled")));
                    profile = ele.get("actual-profile");
                    profileOrig = profile;
                    pass = ele.get("password");
                    id = ele.get(".id");
                } else {
                    if (perfilesPPP != null && !perfilesPPP.isEmpty()) {
                        profile = (String) perfilesPPP.get(0).getValue();
                    }
                }
            }

        } catch (MikrotikApiException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "", e.getMessage()));
        } finally {
            if (con != null)
                try {
                    con.close();
                } catch (ApiConnectionException e) {
                    logger.error(e.getMessage(), e);
                }
        }
    }

    private boolean validar() {
        boolean valido = true;
        if (dto == null) {
            valido = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, "",
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_MIKROTIK_ERR_PERFIL)));
        }
        if (StringUtils.isBlank(pass)) {
            // valido = false;
            // FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, "",
            // UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_MIKROTIK_ERR_PASSWD)));
            pass = "";
        }

        if (StringUtils.isBlank(this.profile)) {
            valido = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, "",
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_MIKROTIK_ERR_PERFIL)));
        }
        return valido;
    }

    public boolean isModoMac() {
        return modoMac;
    }

    public void setModoMac(boolean modoMac) {
        this.modoMac = modoMac;
    }

    public void handleSelected() {
        if (selected != null) {
            user = selected.getDto().getRefArticulo();
            if (selected.getValue() == null) {
                pass = (cliente != null) ? cliente.getTxtIndfiscal() : ""; // UtilsEnum.instance.generarCadenaAleatoria(SIZE_PASSWD);
                active = true;
                profile = "";
                id = null;
                if (perfilesPPP != null && !perfilesPPP.isEmpty()) {
                    profile = (String) perfilesPPP.get(0).getValue();
                }
            } else {
                ApiConnection con = null;
                try {
                    con = MikrotikAPIConnection.connect(dto.getHost(), dto.getPort() == null ? ApiConnection.DEFAULT_PORT : dto.getPort(),
                            dto.getConnTLS() != null && dto.getConnTLS().intValue() == 1);
                    con.login(dto.getUser(), dto.getPass());

                    List<Map<String, String>> result = con
                            .execute("/tool/user-manager/user/print where username='" + selected.getDto().getRefArticulo() + "'");
                    if (result != null && !result.isEmpty()) {
                        Map<String, String> ele = result.get(0);
                        active = ("no".equalsIgnoreCase(ele.get("disabled")) || "false".equalsIgnoreCase(ele.get("disabled")));
                        profile = ele.get("actual-profile");
                        profileOrig = profile;
                        pass = ele.get("password");
                        id = ele.get(".id");
                    }
                } catch (MikrotikApiException e) {
                    logger.error(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "", e.getMessage()));
                } finally {
                    if (con != null)
                        try {
                            con.close();
                        } catch (ApiConnectionException e) {
                            logger.error(e.getMessage(), e);
                        }
                }
            }
            visible = true;
        }
    }

    public void guardar(ActionEvent evt) {
        if (validar()) {
            ApiConnection con = null;
            try {
                con = MikrotikAPIConnection.connect(dto.getHost(), dto.getPort() == null ? ApiConnection.DEFAULT_PORT : dto.getPort(),
                        dto.getConnTLS() != null && dto.getConnTLS().intValue() == 1);
                con.login(dto.getUser(), dto.getPass());
                if (StringUtils.isBlank(id)) {

                    con.execute("/tool/user-manager/user/add comment='" + comment + "' "

                            + " customer='" + customer + "'"

                            + " disabled=" + (active ? "no" : "yes")

                            + " first-name='" + name + "'"

                            + " username='" + user + "'"

                            + " password=" + pass

                            + " shared-users=" + (shareUser != null ? String.valueOf(shareUser.intValue()) : "1")

                            + " wireless-enc-algo=" + (!StringUtils.isBlank(wEcnAlg) ? wEcnAlg : "none")

                            + " wireless-enc-key=" + (!StringUtils.isBlank(wEncKey) ? wEncKey : "\"\"")

                            + " wireless-psk=" + (!StringUtils.isBlank(wEncPsk) ? wEncPsk : "\"\"")

                    );

                    con.execute("/tool/user-manager/user/create-and-activate-profile numbers='" + user + "' "

                            + " profile='" + profile + "'"

                            + " customer='" + customer + "'");
                } else {
                    con.execute("/tool/user-manager/user/set .id=" + id + " disabled=" + (active ? "no" : "yes"));
                    con.execute("/tool/user-manager/user/set .id=" + id + " password=" + pass);
                    // con.execute("/tool/user-manager/user/set .id=" + id + " profile='" + profile + "'");
                    if (!StringUtils.equalsIgnoreCase(profileOrig, profile)) {
                        con.execute("/tool/user-manager/user/create-and-activate-profile numbers='" + user + "' "

                                + " profile='" + profile + "'" + " customer='" + customer + "'");
                    }
                }
                selected.setValue(!active);
                selected = null;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
                visible = false;

            } catch (MikrotikApiException ex) {
                logger.error(ex.getMessage(), ex);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "", ex.getMessage()));
            } finally {
                if (con != null)
                    try {
                        con.close();
                    } catch (ApiConnectionException e) {
                        logger.error(e.getMessage(), e);
                    }
            }
        }
    }

    public void cancelar(ActionEvent e) {
        visible = false;
        selected = null;
    }

    public String volver() {
        return StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                + String.valueOf(codCliente);
    }

    public void redireccionCliente(ActionEvent evt) {
        if (cliente != null && cliente.getId() != null && cliente.getCodSec() != null) {
            outcome = StaticRed.EDITAR_CLIENTE + "?faces-redirect=true&amp;id=" + cliente.getId() + "&amp;codSec=" + cliente.getCodSec();
        }
    }

    public String redireccion() {
        return outcome;
    }

    public IMikrokitConnPRBusiness getMikrokitConnPRBusiness() {
        return mikrokitConnPRBusiness;
    }

    public void setMikrokitConnPRBusiness(IMikrokitConnPRBusiness mikrokitConnPRBusiness) {
        this.mikrokitConnPRBusiness = mikrokitConnPRBusiness;
    }

    public IAbonadoArticuloCCBusiness getAbonadoArticuloCCBusiness() {
        return abonadoArticuloCCBusiness;
    }

    public void setAbonadoArticuloCCBusiness(IAbonadoArticuloCCBusiness abonadoArticuloCCBusiness) {
        this.abonadoArticuloCCBusiness = abonadoArticuloCCBusiness;
    }

    public List<MikrokitConnPRDTO> getHosts() {
        return hosts;
    }

    public void setHosts(List<MikrokitConnPRDTO> hosts) {
        this.hosts = hosts;
    }

    public MikrokitConnPRDTO getDto() {
        return dto;
    }

    public void setDto(MikrokitConnPRDTO dto) {
        this.dto = dto;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public List<WrapperDTO<AbonadoArticuloCCDTO, Boolean>> getMacs() {
        return macs;
    }

    public void setMacs(List<WrapperDTO<AbonadoArticuloCCDTO, Boolean>> macs) {
        this.macs = macs;
    }

    public WrapperDTO<AbonadoArticuloCCDTO, Boolean> getSelected() {
        return selected;
    }

    public void setSelected(WrapperDTO<AbonadoArticuloCCDTO, Boolean> selected) {
        this.selected = selected;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getPass() {
        return pass;
    }

    public void setPass(String pass) {
        this.pass = pass;
    }

    public List<SelectItem> getPerfilesPPP() {
        return perfilesPPP;
    }

    public void setPerfilesPPP(List<SelectItem> perfilesPPP) {
        this.perfilesPPP = perfilesPPP;
    }

    public String getProfile() {
        return profile;
    }

    public void setProfile(String profile) {
        this.profile = profile;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public ClienteCCDTO getCliente() {
        return cliente;
    }

    public void setCliente(ClienteCCDTO cliente) {
        this.cliente = cliente;
    }

    public boolean isMostrarConexiones() {
        return mostrarConexiones;
    }

    public void setMostrarConexiones(boolean mostrarConexiones) {
        this.mostrarConexiones = mostrarConexiones;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public IIVArticulosCCBusiness getIvArticulosCCBusiness() {
        return ivArticulosCCBusiness;
    }

    public void setIvArticulosCCBusiness(IIVArticulosCCBusiness ivArticulosCCBusiness) {
        this.ivArticulosCCBusiness = ivArticulosCCBusiness;
    }

}

package es.gossan.gosbilling.provision.pr.bean;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.model.SelectItem;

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
import es.gossan.gosbilling.abonado.cc.business.IAbonadoAtributoCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoAtributoCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.cc.dto.AtributosDTO;
import es.gossan.gosbilling.provision.pr.business.IMikrokitConnPRBusiness;
import es.gossan.gosbilling.provision.pr.dto.MikrokitConnPRDTO;
import es.gossan.gosbilling.provision.pr.dto.MikrotikInfoDTO;
import es.gossan.gosbilling.provision.pr.dto.MikrotikInfoPPPFields;
import me.legrange.mikrotik.ApiConnection;
import me.legrange.mikrotik.ApiConnectionException;
import me.legrange.mikrotik.MikrotikApiException;

public class ProvisionMikrokit extends BasicBean {

    /**
     * serial uidd
     */
    private static final long serialVersionUID = -7956879011535236109L;
    private static final Logger logger = Logger.getLogger(ProvisionMikrokit.class);
    private static final int SIZE_PASSWD = 10;
    private static final int COMMENT_MAX_SIZE = 150;

    private IMikrokitConnPRBusiness mikrokitConnPRBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness;

    private MikrokitConnPRDTO dto;
    private Long codAbonado;
    private Long codCliente;
    private String host;
    private String user;
    private String pass;
    private boolean active;
    private String perfil;
    private String id = null;
    private boolean soloLectura = false;

    private MikrotikInfoDTO info = null;
    private List<MikrokitConnPRDTO> hosts;
    private List<SelectItem> perfilesPPP;

    @Override
    public void init() {
        host = null;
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

        if (codAbonado != null) {

            try {
                AbonadoAtributoCCDTO atrib = abonadoAtributoCCBusiness.findById(
                        new AbonadoAtributoCCDTO(new AbonadosCCDTO(codAbonado), new AtributosDTO(Constantes.ATRIBUTO_INTEGRACION_MITROKIT_USU)));
                if (atrib != null && !StringUtils.isBlank(atrib.getName())) {
                    user = StringUtils.trim(atrib.getName());
                    soloLectura = true;
                }
                if (StringUtils.isBlank(user))
                    user = "mkt_" + String.valueOf(codAbonado);
                pass = UtilsEnum.instance.generarCadenaAleatoria(SIZE_PASSWD);

                hosts = mikrokitConnPRBusiness.findAll(null);

                Long idHost = null;
                atrib = abonadoAtributoCCBusiness.findById(
                        new AbonadoAtributoCCDTO(new AbonadosCCDTO(codAbonado), new AtributosDTO(Constantes.ATRIBUTO_INTEGRACION_MITROKIT_CONN)));
                if (atrib != null && !StringUtils.isBlank(atrib.getName())) {
                    try {
                        idHost = Long.parseLong(atrib.getName());
                    } catch (Exception ex) {
                        idHost = null;
                    }
                }

                // indAutoConn
                dto = null;
                if (hosts != null && StringUtils.isBlank(host)) {
                    for (MikrokitConnPRDTO m : hosts) {
                        if (idHost == null) {
                            if (m.getIndAutoConn() != null && m.getIndAutoConn().intValue() == 1) {
                                dto = m;
                                host = m.getHost();
                                break;
                            }
                        } else {
                            if (idHost.equals(m.getId())) {
                                dto = m;
                                host = m.getHost();
                                break;
                            }
                        }
                    }
                }

                if (dto != null) {
                    obtenerPerfilesYUsuario();
                }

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

    public String cancelar() {
        return StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                + String.valueOf(codCliente);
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
            obtenerPerfilesYUsuario();
        }
    }

    public void obtenerPerfilesYUsuario() {
        ApiConnection con = null;
        try {
            con = MikrotikAPIConnection.connect(dto.getHost(), dto.getPort() == null ? ApiConnection.DEFAULT_PORT : dto.getPort(),
                    dto.getConnTLS() != null && dto.getConnTLS().intValue() == 1);
            con.login(dto.getUser(), dto.getPass());

            List<Map<String, String>> result = con.execute("/ppp/profile/print ");
            if (result != null) {
                perfilesPPP = new ArrayList<SelectItem>();
                for (Map<String, String> item : result) {
                    perfilesPPP.add(new SelectItem(item.get("name"), item.get("name")));
                }
            }
            result = con.execute("/ppp/secret/print where name='" + user + "'");
            if (result != null && !result.isEmpty()) {
                Map<String, String> ele = result.get(0);
                id = ele.get(".id");
                pass = ele.get("password");
                perfil = ele.get("profile");
                this.active = StringUtils.equalsIgnoreCase("no", ele.get("disabled")) || StringUtils.equalsIgnoreCase("false", ele.get("disabled"));
                loadInfo();
            }
            // execute("/ppp active print ");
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

    public void loadInfo() {

        info = null;
        ApiConnection con = null;
        try {
            con = MikrotikAPIConnection.connect(dto.getHost(), dto.getPort() == null ? ApiConnection.DEFAULT_PORT : dto.getPort(),
                    dto.getConnTLS() != null && dto.getConnTLS().intValue() == 1);
            con.login(dto.getUser(), dto.getPass());

            List<Map<String, String>> result = con.execute("/ppp/active/print where name='" + user + "'");
            if (result != null && !result.isEmpty()) {
                info = new MikrotikInfoDTO();
                Map<String, String> map = result.get(0);
                if (!map.isEmpty()) {
                    info.setAddress(map.get(MikrotikInfoPPPFields.ADDRESS.label()));
                    info.setCallerId(map.get(MikrotikInfoPPPFields.CALLER_ID.label()));
                    info.setEncoding(map.get(MikrotikInfoPPPFields.ENCODING.label()));
                    info.setLimitBytesIn(map.get(MikrotikInfoPPPFields.LIMIT_BYTES_IN.label()));
                    info.setLimitBytesOut(map.get(MikrotikInfoPPPFields.LIMIT_BYTES_OUT.label()));
                    info.setRadius(map.get(MikrotikInfoPPPFields.RADIUS.label()));
                    info.setService(map.get(MikrotikInfoPPPFields.SERVICE.label()));
                    info.setSessionId(map.get(MikrotikInfoPPPFields.SESSION_ID.label()));
                    info.setUptime(map.get(MikrotikInfoPPPFields.UPTIME.label()));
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
            valido = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, "",
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_MIKROTIK_ERR_PASSWD)));
        }

        if (StringUtils.isBlank(this.perfil)) {
            valido = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, "",
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_MIKROTIK_ERR_PERFIL)));
        }
        return valido;
    }

    public String guardar() {
        String outcome = null;
        if (validar()) {
            ApiConnection con = null;
            try {
                con = MikrotikAPIConnection.connect(dto.getHost(), dto.getPort() == null ? ApiConnection.DEFAULT_PORT : dto.getPort(),
                        dto.getConnTLS() != null && dto.getConnTLS().intValue() == 1);
                con.login(dto.getUser(), dto.getPass());
                if (StringUtils.isBlank(id)) {
                    StringBuilder comentario = new StringBuilder().append(codCliente);
                    try {
                        ClienteCCDTO cliente = clienteCCBusiness.clienteBasicoPorID(new ClienteCCDTO(codCliente));
                        if (cliente != null) {
                            comentario.append(" ").append(cliente.getTxtNombre());
                            if (!StringUtils.isBlank(cliente.getTxtApellido())) {
                                comentario.append(" ").append(cliente.getTxtApellido());
                            }
                            if (!StringUtils.isBlank(cliente.getTxtLastApellido())) {
                                comentario.append(" ").append(cliente.getTxtLastApellido());
                            }
                        }
                    } catch (Exception ex) {
                        logger.warn(ex.getMessage(), ex);
                    }
                    con.execute("/ppp/secret/add name=" + user + " password=" + StringUtils.trim(pass) + " profile=\"" + StringUtils.trim(perfil)
                            + "\"" + " disabled=" + (active ? "no" : "yes") + " service=pppoe comment=\""
                            + StringUtils.substring(comentario.toString(), 0, COMMENT_MAX_SIZE) + "\"");
                } else {
                    con.execute("/ppp/secret/set .id=" + id + " disabled=" + (active ? "no" : "yes"));
                    con.execute("/ppp/secret/set .id=" + id + " password=" + pass);
                    con.execute("/ppp/secret/set .id=" + id + " profile='" + perfil + "'");
                    // con.execute("/ppp/active/remove where name=" + user);
                }
                AbonadoAtributoCCDTO atrib = new AbonadoAtributoCCDTO(new AbonadosCCDTO(codAbonado),
                        new AtributosDTO(Constantes.ATRIBUTO_INTEGRACION_MITROKIT_USU));
                atrib = abonadoAtributoCCBusiness.findById(atrib);

                // Si no existe se crea.
                if (atrib == null || atrib.getId() == null) {
                    atrib = new AbonadoAtributoCCDTO(new AbonadosCCDTO(codAbonado), new AtributosDTO(Constantes.ATRIBUTO_INTEGRACION_MITROKIT_USU));
                    atrib.setName(user);
                    atrib.setId(1l);
                    abonadoAtributoCCBusiness.create(atrib);
                }

                atrib = new AbonadoAtributoCCDTO(new AbonadosCCDTO(codAbonado), new AtributosDTO(Constantes.ATRIBUTO_INTEGRACION_MITROKIT_CONN));
                atrib = abonadoAtributoCCBusiness.findById(atrib);
                if (atrib != null && atrib.getId() != null) {
                    atrib.setName(String.valueOf(dto.getId()));
                    abonadoAtributoCCBusiness.modify(atrib);
                } else {
                    atrib = new AbonadoAtributoCCDTO(new AbonadosCCDTO(codAbonado), new AtributosDTO(Constantes.ATRIBUTO_INTEGRACION_MITROKIT_CONN));
                    atrib.setName(String.valueOf(dto.getId()));
                    atrib.setId(1l);
                    abonadoAtributoCCBusiness.create(atrib);
                }

                outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                        + String.valueOf(codCliente);
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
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
        return outcome;
    }

    public String eliminar() {
        String outcome = null;
        if (validar()) {
            ApiConnection con = null;
            try {
                con = MikrotikAPIConnection.connect(dto.getHost(), dto.getPort() == null ? ApiConnection.DEFAULT_PORT : dto.getPort(),
                        dto.getConnTLS() != null && dto.getConnTLS().intValue() == 1);

                con.login(dto.getUser(), dto.getPass());
                con.execute("/ppp/secret/remove .id=" + id);
                pass = UtilsEnum.instance.generarCadenaAleatoria(SIZE_PASSWD);
                perfil = null;
                this.active = false;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUCCESS_DELETE)));

                abonadoAtributoCCBusiness.deleteAllByAttrib(
                        new AbonadoAtributoCCDTO(new AbonadosCCDTO(codAbonado), new AtributosDTO(Constantes.ATRIBUTO_INTEGRACION_MITROKIT_USU)));

                outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                        + String.valueOf(codCliente);
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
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
        return outcome;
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

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public List<MikrokitConnPRDTO> getHosts() {
        return hosts;
    }

    public void setHosts(List<MikrokitConnPRDTO> hosts) {
        this.hosts = hosts;
    }

    public IMikrokitConnPRBusiness getMikrokitConnPRBusiness() {
        return mikrokitConnPRBusiness;
    }

    public void setMikrokitConnPRBusiness(IMikrokitConnPRBusiness mikrokitConnPRBusiness) {
        this.mikrokitConnPRBusiness = mikrokitConnPRBusiness;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public List<SelectItem> getPerfilesPPP() {
        return perfilesPPP;
    }

    public void setPerfilesPPP(List<SelectItem> perfilesPPP) {
        this.perfilesPPP = perfilesPPP;
    }

    public String getPerfil() {
        return perfil;
    }

    public void setPerfil(String perfil) {
        this.perfil = perfil;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public IAbonadoAtributoCCBusiness getAbonadoAtributoCCBusiness() {
        return abonadoAtributoCCBusiness;
    }

    public void setAbonadoAtributoCCBusiness(IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness) {
        this.abonadoAtributoCCBusiness = abonadoAtributoCCBusiness;
    }

    public boolean isSoloLectura() {
        return soloLectura;
    }

    public void setSoloLectura(boolean soloLectura) {
        this.soloLectura = soloLectura;
    }

    public MikrotikInfoDTO getInfo() {
        return info;
    }

    public void setInfo(MikrotikInfoDTO info) {
        this.info = info;
    }

    public IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

}

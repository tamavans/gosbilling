package es.gossan.gosbilling.services.mail.bean;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.mail.business.IClienteMailBusiness;
import es.gossan.core.mail.dto.AttachementDTO;
import es.gossan.core.mail.dto.MailDTO;
import es.gossan.core.mapper.ConnectionProfileEnum;
import es.gossan.core.utils.Constantes;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.bean.ExternalContextBean;
import es.gossan.gosbilling.clientes.cc.business.IClienteAtributoCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.mapper.ClienteCCMapper;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class RecPassBean extends ExternalContextBean {

    private static final Logger logger = Logger.getLogger(RecPassBean.class);
    /**
     * 
     */
    public static final String TEMPLATE_MAIL_ENVIO_PASS = "recuperar_pass.vm";
    private static final long serialVersionUID = 1774161621398217175L;

    private String response = "";

    @Override
    public void init() {
        ConnectionProfileEnum session = null;
        Long codCliente = null;
        response = "[ERROR]";

        try {

            try {
                codCliente = Long.parseLong(JSFUtils.instance.getParameter("c"));
                String perfil = JSFUtils.instance.getParameter("perfil");
                session = ConnectionProfileEnum.inverse(StringUtils.trim(perfil));
            } catch (Exception ex) {
                codCliente = null;
                session = null;
            }

            if (session != null && codCliente != null) {
                ClienteCCMapper dao = (ClienteCCMapper) obtenerSpringObject("clienteCCDAO", session != null ? session : ConnectionProfileEnum.DEFAULT);
                ClienteCCDTO cliente = dao.clienteBasicoPorID(new ClienteCCDTO(codCliente));
                dao = null;

                if (cliente != null && !StringUtils.isBlank(cliente.getTxtEmail()) && !StringUtils.isBlank(cliente.getTxtPasswordWeb())) {
                    // /------
                    IClienteMailBusiness clienteMailBusiness = (IClienteMailBusiness) obtenerSpringObject("clienteMailBusiness", session);
                    IParamGSBusiness paramGSBusiness = (IParamGSBusiness) obtenerSpringObject("paramGSBusiness", session);
                    IClienteAtributoCCBusiness clienteAtributoCCBusiness = (IClienteAtributoCCBusiness) obtenerSpringObject(
                            "clienteAtributoCCBusiness", session);

                    MailDTO mdto = new MailDTO();
                    Map<String, String> map = new HashMap<String, String>();

                    String idioma = clienteAtributoCCBusiness.obtenerIdiomaCliente(cliente);

                    // Plantilla y asunto
                    ParamGSDTO param = paramGSBusiness.obtenerParametro(String.format("%s_%s", FinalParamGSEnum.ASUNTO_RECUPERAR_PASS, idioma));
                    if (param == null || StringUtils.isBlank(param.getValor())) {
                        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ASUNTO_RECUPERAR_PASS);
                    }

                    if (param != null && !StringUtils.isBlank(param.getValor())) {
                        mdto.setSubject(StringUtils.trim(param.getValor()));
                    } else {
                        mdto.setSubject(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ENVIO_PASS_CLIENTE));
                    }

                    param = paramGSBusiness.obtenerParametro(String.format("%s_%s", FinalParamGSEnum.PLANTILLA_RECUPERAR_PASS, idioma));

                    if (param == null || StringUtils.isBlank(param.getValor())) {
                        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PLANTILLA_RECUPERAR_PASS);
                    }

                    if (param != null && !StringUtils.isBlank(param.getValor())) {
                        mdto.setTemplate(param.getValor());
                    } else {
                        mdto.setTemplate(TEMPLATE_MAIL_ENVIO_PASS);
                    }

                    mdto.setMails(new ArrayList<String>());
                    for (String correo : StringUtils.split(StringUtils.replace(cliente.getTxtEmail(), ",", ";"), ";")) {
                        if (!StringUtils.isBlank(correo)) {
                            mdto.getMails().add(correo);
                        }
                    }

                    if (!mdto.getMails().isEmpty()) {
                        String aux = StringUtils.trim(cliente.getTxtNombre());
                        if (!StringUtils.isBlank(cliente.getTxtApellido())) {
                            aux += " " + StringUtils.trim(cliente.getTxtApellido());
                        }
                        if (!StringUtils.isBlank(cliente.getTxtLastApellido())) {
                            aux += " " + StringUtils.trim(cliente.getTxtLastApellido());
                        }

                        map.put("name", aux);
                        aux = null;
                        map.put(Constantes.Mail.Body.RecuperarPass.COD_CLIENTE, StringUtils.trim(String.valueOf(cliente.getCodCliente())));
                        map.put(Constantes.Mail.Body.RecuperarPass.PASSWD, StringUtils.trim(cliente.getTxtPasswordWeb()));
                        map.put(Constantes.Mail.Body.RecuperarPass.USER, StringUtils.trim(cliente.getTxtUsuarioWeb()));
                        map.put(Constantes.Mail.Body.RecuperarPass.DATE, (new SimpleDateFormat(Constantes.DateFormat.SHORT)).format(new Date()));
                        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOMBRE_EMPRESA);
                        if (param != null && !StringUtils.isBlank(param.getValor())) {
                            map.put(Constantes.Mail.Body.RecuperarPass.COMPANY, StringUtils.trim(param.getValor()));
                        }
                        param = null;

                        clienteMailBusiness.sendMail(mdto, map, new AttachementDTO[] {});
                        clienteMailBusiness = null;
                        paramGSBusiness = null;
                        response = "[OK]";
                    }

                    // /----
                }

            }
            JSFUtils.instance.sessionInvalidate();
        } catch (Exception e) {
            response = "ERROR";
            logger.error("ERROR ENVIO PASS CLIENTE - COD_CLIENTE : " + String.valueOf(codCliente) + "  - PERFIL : "
                    + (session != null ? session.name() : "null"));
            logger.error(e.getMessage(), e);
        }
    }

    /**
     * @return the response
     */
    public String getResponse() {
        return response;
    }

    /**
     * @param response
     *            the response to set
     */
    public void setResponse(String response) {
        this.response = response;
    }

}

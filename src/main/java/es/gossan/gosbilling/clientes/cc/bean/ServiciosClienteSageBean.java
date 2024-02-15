package es.gossan.gosbilling.clientes.cc.bean;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.GosSystemEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.validate.ValidateCCCIBAN;
import es.gossan.gosbilling.clientes.cc.business.IClienteAtributoCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteAtributoCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.DireccionClienteCCDTO;
import es.gossan.gosbilling.co.business.IFormaPagoCOBusiness;
import es.gossan.gosbilling.cobros.co.business.IReferenciasRemesaCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.ReferenciasRemesaCODTO;
import es.gossan.gosbilling.direccion.cc.constantes.TipoDireccionEnum;
import es.gossan.gosbilling.ge.business.IBancosGEBusiness;
import es.gossan.gosbilling.ge.dto.BancosGEDTO;
import es.gossan.gosbilling.log.cc.business.ILogCCBusiness;
import es.gossan.gosbilling.log.cc.business.LogCCBusiness;
import es.gossan.gosbilling.log.cc.dto.LogCCDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.cc.dto.AtributosDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.sage.GSContext;
import es.gossan.sage.GSContextImpl;
import es.gossan.sage.GSException;
import es.gossan.sage.dto.SClienteDTO;
import es.gossan.sage.dto.SMandatoDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

public class ServiciosClienteSageBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = 2650646745069656836L;

    public static final Logger logger = Logger.getLogger(ServiciosClienteSageBean.class);

    private IClienteCCBusiness clienteCCBusiness;
    private IFormaPagoCOBusiness formaPagoCOBusiness;
    private IBancosGEBusiness bancosGEBusiness;
    private IClienteAtributoCCBusiness clienteAtributoCCBusiness;
    private IReferenciasRemesaCOBusiness referenciasRemesaCOBusiness;
    private IParamGSBusiness paramGSBusiness;
    private ILogCCBusiness logCCBusiness;

    private GSContext sageContext = null;
    private boolean sageActivo = false;
    private String idSAGE;
    private String nContratoSAGE;
    private Boolean estaEnSage = false;
    private String idioma = null;
    private ClienteCCDTO clienteDTO;

    @Override
    public void init() {
        ParamGSDTO param;

        try {
            String urlService = null;
            String userKey = null;
            String societat;

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.INTEGRACION_SAGE_URL_SERVICE);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                urlService = param.getValor();
                sageActivo = true;

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.INTEGRACION_SAGE_KEY);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    userKey = param.getValor();
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.INTEGRACION_SAGE_SOCIETAT);
                if (param == null || StringUtils.isBlank(param.getValor())) {
                    societat = "RFER";
                } else {
                    societat = param.getValor();
                }

                sageContext = new GSContextImpl(urlService, userKey, societat);
            }

        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public void load(Long codCliente) throws BusinessException, RuleException {
        if (!sageActivo) {
            return;
        }

        clienteDTO = new ClienteCCDTO();
        clienteDTO.setId(codCliente);
        clienteDTO = clienteCCBusiness.findById(clienteDTO);

        ClienteAtributoCCDTO clienteAtributo = new ClienteAtributoCCDTO(clienteDTO, new AtributosDTO(Constantes.ATRIBUTO_SAGE_CODCLIENTE));

        try {
            clienteAtributo = clienteAtributoCCBusiness.findById(clienteAtributo);
        } catch (RuleException e) {
            clienteAtributo = null;
        }

        if (clienteAtributo != null && !StringUtils.isBlank(clienteAtributo.getName())) {
            idSAGE = clienteAtributo.getName();

            try {
                clienteAtributo = new ClienteAtributoCCDTO(clienteDTO, new AtributosDTO(Constantes.ATRIBUTO_SAGE_NCONTRATO));
                clienteAtributo = clienteAtributoCCBusiness.findById(clienteAtributo);
                if (clienteAtributo != null && !StringUtils.isBlank(clienteAtributo.getName()))
                    nContratoSAGE = clienteAtributo.getName();
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }

            estaEnSage = true;
        }
    }

    public void alta(ClienteCCDTO c) throws RuleException, BusinessException, GSException {
        load(c.getId());
        alta();
    }

    public void alta() throws RuleException, BusinessException, GSException {
        if (!sageActivo) {
            return;
        }

        if (!estaEnSage && clienteDTO.isFacturable()) {
            SClienteDTO sageClient = gossan2sageClient(clienteDTO, idSAGE, nContratoSAGE);

            altaSageIDSync(clienteAtributoCCBusiness, sageContext, sageClient);

            idSAGE = sageClient.getBpcnum();
            nContratoSAGE = sageClient.getnContrato();
            estaEnSage = true;

            LogCCDTO log = new LogCCDTO();
            log.setCodAbonado(null);
            log.setCodCliente(clienteDTO.getId().toString());
            log.setDescription("idSage=" + idSAGE.toString() + " contratoSAGE=" + nContratoSAGE.toString());
            log.setTxtOperacion(LogCCBusiness.OPERACION.ALTA_SAGE.name() + " # [ServiciosClienteSageBean]");
            log.setClase(ServiciosClienteSageBean.class);
            logCCBusiness.create(log);
        } else {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_SAGE_NOFACTURABLE));
        }
    }

    public SClienteDTO gossan2sageClient(ClienteCCDTO clienteDTO, String idSAGE, String nContratoSAGE) throws RuleException, BusinessException {
        SClienteDTO sageClient = new SClienteDTO();
        sageClient.setCodCliente(clienteDTO.getId());
        sageClient.setBpcnum(idSAGE);
        sageClient.setnContrato(nContratoSAGE);

        sageClient.setIdioma(idioma);

        sageClient.setNombre(clienteDTO.getTxtNombre());
        sageClient.setApellido1(clienteDTO.getTxtApellido());
        sageClient.setApellido2(clienteDTO.getTxtLastApellido());

        sageClient.setIdentificador(clienteDTO.getTxtIndfiscal());
        sageClient.setTipoIdentificador(clienteDTO.getTipoIdentificador().getId());
        sageClient.setCatCliente(String.valueOf(clienteDTO.getCatCliente().getId()));

        sageClient.setTelf1(clienteDTO.getTxtNumtelf1());
        sageClient.setTelf2(clienteDTO.getTxtNumtelf2());
        sageClient.setFax(clienteDTO.getTxtNumfax());
        sageClient.setMail(StringUtils.trim(clienteDTO.getTxtEmail()));

        clienteDTO.setFormapago(formaPagoCOBusiness.findById(clienteDTO.getFormapago()));
        sageClient.setFormaPagoBanco(clienteDTO.getFormapago().getCodN19() != null && clienteDTO.getFormapago().getCodN19().intValue() == 1);
        sageClient.setIban(clienteDTO.getTxtNumformatopago());

        if (sageClient.isFormaPagoBanco()) {
            try {
                String ccc = "";
                if (ValidateCCCIBAN.instance.validarIBAN(sageClient.getIban())) {
                    ccc = StringUtils.substring(sageClient.getIban(), 4);
                }
                if (ValidateCCCIBAN.instance.validarCCCC(sageClient.getIban())) {
                    ccc = sageClient.getIban();
                }

                if (!StringUtils.isBlank(ccc)) {
                    BancosGEDTO b = new BancosGEDTO();
                    b = bancosGEBusiness.findById(new BancosGEDTO().setCodBancoObject(StringUtils.substring(ccc, 0, 4)));
                    sageClient.setBic(b.getTxtSWIFT());
                    sageClient.setNombreBanco(b.getName());
                }

            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }
        }

        if (clienteDTO.getDirecciones() != null && !clienteDTO.getDirecciones().isEmpty()) {
            for (DireccionClienteCCDTO d : clienteDTO.getDirecciones()) {
                if (d.getDireccion().getTipoDireccion() != null
                        && d.getDireccion().getTipoDireccion().getId() == TipoDireccionEnum.FACTURACION.getValor()) {
                    sageClient.setfPaisNom(d.getDireccion().getLocalidad().getPaisGEDTO().getName());
                    sageClient.setfPais("ES");
                    sageClient.setfProvincia(d.getDireccion().getLocalidad().getProvinciaGEDTO().getName());
                    sageClient.setfLocalidad(d.getDireccion().getLocalidad().getName());
                    sageClient.setfCPostal(d.getDireccion().getCodPostal());
                    sageClient.setfCalle(d.getDireccion().getTxtFormatoCalle());
                }

                if (d.getDireccion().getTipoDireccion() != null
                        && d.getDireccion().getTipoDireccion().getId() == TipoDireccionEnum.INSTALACION.getValor()) {
                    sageClient.setfPaisNom(d.getDireccion().getLocalidad().getPaisGEDTO().getName());
                    sageClient.setiPais("ES");
                    sageClient.setiProvincia(d.getDireccion().getLocalidad().getProvinciaGEDTO().getName());
                    sageClient.setiLocalidad(d.getDireccion().getLocalidad().getName());
                    sageClient.setiCPostal(d.getDireccion().getCodPostal());
                    sageClient.setiCalle(d.getDireccion().getTxtFormatoCalle());
                }
            }
        }

        if (sageClient.isFormaPagoBanco()) {
            // datos para dar el alta del mandato/Actualizar
            sageClient.setMandato(new SMandatoDTO());
            sageClient.getMandato().setCodCliente(clienteDTO.getId());
            ClienteAtributoCCDTO ca = clienteAtributoCCBusiness.findById(new ClienteAtributoCCDTO().setClienteObject(clienteDTO)
                    .setAtributoObject(new AtributosDTO(Constantes.ATRIBUTO_FEC_FIRMA_CONTRATO, "")));

            if (ca == null || StringUtils.isBlank(ca.getName())) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_SAGE_FFC));
            }
            try {
                sageClient.getMandato().setFechaFirmaContrato(new SimpleDateFormat("dd/MM/yyyy").parse(ca.getName()));
            } catch (Exception ex) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_SAGE_FFCNV));
            }
            ca = clienteAtributoCCBusiness.findById(new ClienteAtributoCCDTO().setClienteObject(clienteDTO)
                    .setAtributoObject(new AtributosDTO(Constantes.ATRIBUTO_LUGAR_FIRMA_CONTRATO, "")));
            if (ca == null || StringUtils.isBlank(ca.getName())) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_SAGE_LFC));
            }
            sageClient.getMandato().setLugarFirmaContrato(ca.getName());
            ca = null;

            ReferenciasRemesaCODTO rrem = referenciasRemesaCOBusiness.findById(new ReferenciasRemesaCODTO(clienteDTO.getId()));
            if (rrem != null && !StringUtils.isBlank(rrem.getRefRemesa())) {
                sageClient.getMandato().setRefRemesa(rrem.getRefRemesa());
            } else {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_SAGE_MANDATO));
            }
        }

        try {
            ClienteAtributoCCDTO lang = new ClienteAtributoCCDTO(clienteDTO, new AtributosDTO(Constantes.ATRIBUTO_LOCALE_CLIENTE));
            if (lang != null && !StringUtils.isBlank(lang.getName())) {
                sageClient.setIdioma(lang.getName());
            } else {
                sageClient.setIdioma(Constantes.DEFAULT_LOCALE_LANG_CAT);
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return sageClient;
    }

    private static synchronized void altaSageIDSync(IClienteAtributoCCBusiness cAtributoCCBusiness, GSContext sConect, SClienteDTO dto)
            throws GSException, BusinessException, RuleException {

        String ncontrato = cAtributoCCBusiness.findMaxValue(new ClienteAtributoCCDTO(null, new AtributosDTO(Constantes.ATRIBUTO_SAGE_NCONTRATO)));
        String clienteId = GosSystemEnum.instance.value(GosSystemEnum.CLIENTE_ID);

        if (StringUtils.equalsIgnoreCase(clienteId, Constantes.ClienteId.ESTABANELL)) {
            ncontrato = siguienteNumeroContratoGossanIdEstabanell(ncontrato);
        } else {
            ncontrato = siguienteNumeroContrato(ncontrato);
        }

        dto.setnContrato(ncontrato);
        sConect.crearCliente(dto);

        ClienteAtributoCCDTO atributo = null;
        atributo = new ClienteAtributoCCDTO(new ClienteCCDTO(dto.getCodCliente()), new AtributosDTO(Constantes.ATRIBUTO_SAGE_CODCLIENTE));
        atributo.setName(dto.getBpcnum()); // puede cambiar respecto al propuesto en función de la consulta nif
        cAtributoCCBusiness.persistir(atributo);

        try {
            atributo = new ClienteAtributoCCDTO(new ClienteCCDTO(dto.getCodCliente()), new AtributosDTO(Constantes.ATRIBUTO_SAGE_NCONTRATO));
            atributo.setName(ncontrato);
            cAtributoCCBusiness.persistir(atributo);
        } catch (Exception ex) {
            // si no hay contrato no podemos dar de alta el cliente.
            logger.error(ex.getMessage(), ex);
            atributo = new ClienteAtributoCCDTO(new ClienteCCDTO(dto.getCodCliente()), new AtributosDTO(Constantes.ATRIBUTO_SAGE_CODCLIENTE));
            cAtributoCCBusiness.delete(atributo);
            throw ex;
        }
    }

    /**
     * El formato del número de contrato sería TA000
     */
    private static String siguienteNumeroContrato(String numeroContrato) throws RuleException {
        if (numeroContrato == null) {
            return "TA000";
        } else {
            char letra = numeroContrato.charAt(1);
            int secuencia = Integer.parseInt(StringUtils.right(numeroContrato, 3));

            if (secuencia == 999) {
                letra++;

                if (letra >= 91) {
                    throw new RuleException("Se ha superado el límite de identificadores de dirección. Consulte con los administradores.");
                }

                return "T" + letra + "000";
            } else {
                return "T" + letra + new DecimalFormat("000").format(secuencia + 1l);
            }
        }
    }

    private static String siguienteNumeroContratoGossanIdEstabanell(String numeroContrato) throws RuleException {
        if (numeroContrato == null) {
            return "GAA0000";
        } else {
            char letra2 = numeroContrato.charAt(1);
            char letra1 = numeroContrato.charAt(2);
            int secuencia = Integer.parseInt(StringUtils.right(numeroContrato, 4));

            if (secuencia == 9999) {
                letra1++;

                if (letra1 >= 91) {
                    letra1 = 'A';
                    letra2++;
                }

                if (letra2 >= 91) {
                    throw new RuleException("Se ha superado el límite de identificadores de dirección. Consulte con los administradores.");
                }

                return "G" + letra2 + letra1 + "0000";
            } else {
                return "G" + letra2 + letra1 + new DecimalFormat("0000").format(secuencia + 1l);
            }
        }
    }

    public final IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
    }

    public final IFormaPagoCOBusiness getFormaPagoCOBusiness() {
        return formaPagoCOBusiness;
    }

    public final IBancosGEBusiness getBancosGEBusiness() {
        return bancosGEBusiness;
    }

    public final IClienteAtributoCCBusiness getClienteAtributoCCBusiness() {
        return clienteAtributoCCBusiness;
    }

    public final IReferenciasRemesaCOBusiness getReferenciasRemesaCOBusiness() {
        return referenciasRemesaCOBusiness;
    }

    public final IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public final boolean isSageActivo() {
        return sageActivo;
    }

    public final Boolean getEstaEnSage() {
        return estaEnSage;
    }

    public final void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public final void setFormaPagoCOBusiness(IFormaPagoCOBusiness formaPagoCOBusiness) {
        this.formaPagoCOBusiness = formaPagoCOBusiness;
    }

    public final void setBancosGEBusiness(IBancosGEBusiness bancosGEBusiness) {
        this.bancosGEBusiness = bancosGEBusiness;
    }

    public final void setClienteAtributoCCBusiness(IClienteAtributoCCBusiness clienteAtributoCCBusiness) {
        this.clienteAtributoCCBusiness = clienteAtributoCCBusiness;
    }

    public final void setReferenciasRemesaCOBusiness(IReferenciasRemesaCOBusiness referenciasRemesaCOBusiness) {
        this.referenciasRemesaCOBusiness = referenciasRemesaCOBusiness;
    }

    public final void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public final void setEstaEnSage(Boolean estaEnSage) {
        this.estaEnSage = estaEnSage;
    }

    public final ILogCCBusiness getLogCCBusiness() {
        return logCCBusiness;
    }

    public final void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }

    public String getIdSAGE() {
        return idSAGE;
    }

    public String getnContratoSAGE() {
        return nContratoSAGE;
    }
}

package es.gossan.gosbilling.facturae.business;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.squareup.okhttp.logging.HttpLoggingInterceptor;
import com.squareup.okhttp.logging.HttpLoggingInterceptor.Level;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.Constantes;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.business.IClienteAtributoCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IDireccionClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteAtributoCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.DireccionClienteCCDTO;
import es.gossan.gosbilling.co.business.IFormaPagoCOBusiness;
import es.gossan.gosbilling.co.dto.FormaPagoCODTO;
import es.gossan.gosbilling.cobros.co.business.ICollectionCOBusiness;
import es.gossan.gosbilling.cobros.co.business.IRemesaCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.CarteraCODTO;
import es.gossan.gosbilling.cobros.co.dto.CodigoProcesoPagoEnum;
import es.gossan.gosbilling.cobros.co.dto.CollectionsCODTO;
import es.gossan.gosbilling.cobros.co.dto.RemesaCODTO;
import es.gossan.gosbilling.direccion.cc.constantes.TipoDireccionEnum;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import es.gossan.gosbilling.direccion.cc.dto.TipoDireccionCCDTO;
import es.gossan.gosbilling.facturas.bi.bean.TipoConcepto;
import es.gossan.gosbilling.facturas.bi.business.IAbonadosServicioBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IFacturaBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IFacturaConceptoBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.AbonadosServicioBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.FacturaConceptoBIDTO;
import es.gossan.gosbilling.log.cc.business.ILogCCBusiness;
import es.gossan.gosbilling.log.cc.business.LogCCBusiness;
import es.gossan.gosbilling.log.cc.dto.LogCCDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.it.b2brouter.client.api.ClientsApi;
import es.gossan.it.b2brouter.client.api.InvoicesApi;
import es.gossan.it.b2brouter.client.model.ClientDTO;
import es.gossan.it.b2brouter.client.model.CreateClientDTO;
import es.gossan.it.b2brouter.client.model.CreateIssuedInvoiceDTO;
import es.gossan.it.b2brouter.client.model.DocumentTypeCodeEnum;
import es.gossan.it.b2brouter.client.model.InvoiceDTO;
import es.gossan.it.b2brouter.client.model.InvoiceLineAttributeDTO;
import es.gossan.it.b2brouter.client.model.PaymentMethodEnum;
import es.gossan.it.b2brouter.client.model.ResponseListClientsDTO;
import es.gossan.it.b2brouter.client.model.TaxesAttributesDTO;
import es.gossan.it.b2brouter.client.model.TransportTypeCodeEnum;
import es.gossan.it.rest.client.ApiException;
import jakarta.faces.context.FacesContext;

public class GenDebitoB2BrouterBusiness implements IGenDebitoBusiness {

    private static final long serialVersionUID = -2882462979769876017L;

    private static final String B2_BROUTER = "B2Brouter";

    private static final int DELAY_DEFAULT = 100;

    private static final String FALTA_PARAMETRO = "Falta parámetro %s";
    private static final String VALOR_NO_VALIDO_PARA_EL_PARAMETRO = "Valor \"%s\" no válido para el parámetro %s";

    private static final String KEY_APPLICATION_LIST_GET_DEBITO_LOG = "listGetDebitoLog";
    private static final String KEY_APPLICATION_PERCENTAGE_SENT = "percentageSent";
    private static final String KEY_APPLICATION_STOP_SHIPPING = "stopShipping";
    private static final String KEY_APPLICATION_SENDING = "sending";

    private static final Logger logger = Logger.getLogger(GenDebitoB2BrouterBusiness.class);

    private static final String USER_AGENT = "gossan-gosbilling";
    private static final String CURRENCY_EUR = "EUR";
    private static final String COUNTRY_ES = "es";

    private IParamGSBusiness paramGSBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private IClienteAtributoCCBusiness clienteAtributoCCBusiness;
    private IDireccionClienteCCBusiness direccionClienteCCBusiness;
    private IFacturaBIBusiness facturaBIBusiness;
    private IFacturaConceptoBIBusiness facturaConceptoBIBusiness;
    private IFormaPagoCOBusiness formaPagoCOBusiness;
    private IRemesaCOBusiness remesaCOBusiness;
    private ICollectionCOBusiness collectionCOBusiness;
    private ILogCCBusiness logCCBusiness;
    private IAbonadosServicioBIBusiness abonadosServicioBIBusiness;

    private ClientsApi clientsApi;
    private InvoicesApi invoicesApi;

    private String project;
    private boolean sendAfterImport;
    private int delay;
    private boolean active;
    private TransportTypeCodeEnum transportTypeCode;
    private DocumentTypeCodeEnum documentTypeCode;
    private boolean payDeuda;

    private String applicationMapPreKey;

    private Map<String, Object> applicationMap;
    private Authentication authentication;

    public void init() throws BusinessException {
        String basePath = null;
        String api = null;

        active = true;

        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.B2BROUTER_BASE_PATH);

        if (param == null || StringUtils.isBlank(param.getValor())) {
            logger.warn(String.format(FALTA_PARAMETRO, FinalParamGSEnum.B2BROUTER_BASE_PATH));
            active = false;
        } else {
            basePath = param.getValor();
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.B2BROUTER_API_KEY);

        if (param == null || StringUtils.isBlank(param.getValor())) {
            logger.warn(String.format(FALTA_PARAMETRO, FinalParamGSEnum.B2BROUTER_API_KEY));
            active = false;
        } else {
            api = param.getValor();
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.B2BROUTER_PROJECT);

        if (param == null || StringUtils.isBlank(param.getValor())) {
            logger.warn(String.format(FALTA_PARAMETRO, FinalParamGSEnum.B2BROUTER_PROJECT));
            active = false;
        } else {
            project = param.getValor();
        }

        if (active) {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.B2BROUTER_SEND_AFTER_IMPORT);

            if (param == null || StringUtils.isBlank(param.getValor())) {
                sendAfterImport = false;
            } else {
                sendAfterImport = param.getValor().equals("1");
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.B2BROUTER_DELAY);

            if (param == null || StringUtils.isBlank(param.getValor())) {
                delay = DELAY_DEFAULT;
            } else {
                delay = Integer.parseInt(param.getValor());
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.B2BROUTER_TRANSPORT_TYPE_CODE);

            if (param == null || StringUtils.isBlank(param.getValor())) {
                transportTypeCode = TransportTypeCodeEnum.FACE;
            } else {
                transportTypeCode = TransportTypeCodeEnum.fromValue(param.getValor());

                if (transportTypeCode == null) {
                    logger.warn(String.format(VALOR_NO_VALIDO_PARA_EL_PARAMETRO, param.getValor(), FinalParamGSEnum.B2BROUTER_DOCUMENT_TYPE_CODE));
                }
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.B2BROUTER_DOCUMENT_TYPE_CODE);

            if (param == null || StringUtils.isBlank(param.getValor())) {
                documentTypeCode = DocumentTypeCodeEnum.FACTURAE_3_2;
            } else {
                documentTypeCode = DocumentTypeCodeEnum.fromValue(param.getValor());

                if (documentTypeCode == null) {
                    logger.warn(String.format(VALOR_NO_VALIDO_PARA_EL_PARAMETRO, param.getValor(), FinalParamGSEnum.B2BROUTER_DOCUMENT_TYPE_CODE));
                }
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.B2BROUTER_PAY_DEUDA);

            payDeuda = (param != null && StringUtils.isNotBlank(param.getValor()));

            /*
             * Neceistamos almacenar la autentificación para establecerla al contexto de ejecución del hilo para que esté disponible en los business
             */
            authentication = SecurityContextHolder.getContext().getAuthentication();

            applicationMap = FacesContext.getCurrentInstance().getExternalContext().getApplicationMap();

            applicationMapPreKey = GenDebitoB2BrouterBusiness.class.getName() + "." + JSFUtils.instance.getUser().getConnectionProfile() + ".";

            HttpLoggingInterceptor httpLoggingInterceptor = new HttpLoggingInterceptor(new HttpLoggingInterceptor.Logger() {

                @Override
                public void log(String message) {
                    if (logger.isInfoEnabled())
                        logger.info(message);
                }
            });
            httpLoggingInterceptor.setLevel(Level.BODY);

            invoicesApi = new InvoicesApi();
            invoicesApi.getApiClient().setBasePath(basePath);
            invoicesApi.getApiClient().setApiKey(api);
            invoicesApi.getApiClient().setUserAgent(USER_AGENT);
            invoicesApi.getApiClient().setLoggingInterceptor(httpLoggingInterceptor);
            invoicesApi.getApiClient().setDebugging(true);

            clientsApi = new ClientsApi();
            clientsApi.getApiClient().setBasePath(basePath);
            clientsApi.getApiClient().setApiKey(api);
            clientsApi.getApiClient().setUserAgent(USER_AGENT);
            clientsApi.getApiClient().setLoggingInterceptor(httpLoggingInterceptor);
            clientsApi.getApiClient().setDebugging(true);
        }
    }

    @Override
    public void send(List<CarteraCODTO> listCartera) throws BusinessException, RuleException {
        if (!active) {
            throw new RuleException(
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GEN_DEBITO_B2BROUTER_BUSINESS_FUNCIONALIDAD_NO_ACTIVA));
        }

        if (isSending()) {
            throw new RuleException(
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GEN_DEBITO_B2BROUTER_BUSINESS_PROCESO_EN_EJECUCION));
        }

        if (listCartera == null || listCartera.isEmpty()) {
            throw new RuleException(UtilsMessagesEnum.instance
                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_GEN_DEBITO_B2BROUTER_BUSINESS_SELECCIONE_AL_MENOS_UNA_DEUDA));
        }

        final RemesaCODTO remesa;

        if (payDeuda) {
            remesa = createRemesa();
        } else {
            remesa = null;
        }

        setSending(true);
        setStopShipping(false);
        setPercentageSent(0f);

        new Thread(new Runnable() {

            @Override
            public void run() {
                try {
                    SecurityContextHolder.getContext().setAuthentication(authentication);

                    List<GetDebitoLogDTO> listGetDebitoLog = new ArrayList<>();
                    setListGetDebitoLog(listGetDebitoLog);

                    for (int keyLoop = 0; keyLoop < listCartera.size(); keyLoop++) {
                        if (isStopShipping()) {
                            break;
                        }

                        UtilsEnum.instance.sleep(delay);

                        InvoiceDTO invoice = send(listCartera.get(keyLoop), listGetDebitoLog);

                        if (remesa != null && invoice != null) {
                            pay(listCartera.get(keyLoop), remesa, invoice, listGetDebitoLog);
                        }

                        setPercentageSent((keyLoop + 1) * 100f / listCartera.size());
                    }
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                } finally {
                    setSending(false);
                    setStopShipping(false);
                }
            }
        }).start();
    }

    private void setSending(boolean sending) {
        synchronized (GenDebitoB2BrouterBusiness.class) {
            applicationMap.put(applicationMapPreKey + KEY_APPLICATION_SENDING, sending);
        }
    }

    @Override
    public boolean isSending() {
        synchronized (GenDebitoB2BrouterBusiness.class) {
            if (applicationMap.get(applicationMapPreKey + KEY_APPLICATION_SENDING) == null) {
                return false;
            }

            return (boolean) applicationMap.get(applicationMapPreKey + KEY_APPLICATION_SENDING);
        }
    }

    @Override
    public void stopShipping() {
        synchronized (GenDebitoB2BrouterBusiness.class) {
            applicationMap.put(applicationMapPreKey + KEY_APPLICATION_STOP_SHIPPING, true);
        }
    }

    private void setStopShipping(boolean stopShipping) {
        synchronized (GenDebitoB2BrouterBusiness.class) {
            applicationMap.put(applicationMapPreKey + KEY_APPLICATION_STOP_SHIPPING, stopShipping);
        }
    }

    private boolean isStopShipping() {
        if (applicationMap.get(applicationMapPreKey + KEY_APPLICATION_STOP_SHIPPING) == null) {
            return false;
        }

        return (boolean) applicationMap.get(applicationMapPreKey + KEY_APPLICATION_STOP_SHIPPING);
    }

    @Override
    public float getPercentageSent() {
        synchronized (GenDebitoB2BrouterBusiness.class) {
            if (applicationMap.get(applicationMapPreKey + KEY_APPLICATION_PERCENTAGE_SENT) == null) {
                return 0;
            } else {
                return (Float) applicationMap.get(applicationMapPreKey + KEY_APPLICATION_PERCENTAGE_SENT);
            }
        }
    }

    private void setPercentageSent(float percentageSent) {
        synchronized (GenDebitoB2BrouterBusiness.class) {
            applicationMap.put(applicationMapPreKey + KEY_APPLICATION_PERCENTAGE_SENT, percentageSent);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<GetDebitoLogDTO> getListGetDebitoLog() {
        synchronized (GenDebitoB2BrouterBusiness.class) {
            if (applicationMap.get(applicationMapPreKey + KEY_APPLICATION_LIST_GET_DEBITO_LOG) == null) {
                return new ArrayList<>();
            } else {
                return (List<GetDebitoLogDTO>) applicationMap.get(applicationMapPreKey + KEY_APPLICATION_LIST_GET_DEBITO_LOG);
            }
        }
    }

    private void setListGetDebitoLog(List<GetDebitoLogDTO> listGetDebitoLog) {
        synchronized (GenDebitoB2BrouterBusiness.class) {
            applicationMap.put(applicationMapPreKey + KEY_APPLICATION_LIST_GET_DEBITO_LOG, listGetDebitoLog);
        }
    }

    /**
     * Envía una factura a B2Brouter.
     * 
     * @return La factura creada en B2Brouter si ha sido posible, en caso contrario null.
     */
    private InvoiceDTO send(CarteraCODTO cartera, List<GetDebitoLogDTO> listGetDebitoLog) {
        try {
            ClienteCCDTO clienteGossan = clienteCCBusiness.findById(new ClienteCCDTO(cartera.getCodCliente()));

            // Obtengo los atributos del cliente y los mapeo
            Map<Long, ClienteAtributoCCDTO> mapClienteAtributo = new TreeMap<>();

            for (ClienteAtributoCCDTO clienteAtributoLoop : clienteAtributoCCBusiness
                    .obtenerAtributosCliente(new ClienteAtributoCCDTO(clienteGossan))) {
                mapClienteAtributo.put(clienteAtributoLoop.getAtributo().getId(), clienteAtributoLoop);
            }

            if (!mapClienteAtributo.containsKey(Constantes.ATRIBUTO_CODIGO_OFICINA_CONTABLE)
                    || StringUtils.isBlank(mapClienteAtributo.get(Constantes.ATRIBUTO_CODIGO_OFICINA_CONTABLE).getValue())) {
                throw new RuleException(UtilsMessagesEnum.instance
                        .getMessage(FinalKeyPropertiesEnum.MESSAGE_GEN_DEBITO_B2BROUTER_BUSINESS_FALTA_ATRIBUTO_CODIGO_OFICINA_CONTABLE));
            }

            if (!mapClienteAtributo.containsKey(Constantes.ATRIBUTO_CODIGO_ORGANO_GESTOR)
                    || StringUtils.isBlank(mapClienteAtributo.get(Constantes.ATRIBUTO_CODIGO_ORGANO_GESTOR).getValue())) {
                throw new RuleException(UtilsMessagesEnum.instance
                        .getMessage(FinalKeyPropertiesEnum.MESSAGE_GEN_DEBITO_B2BROUTER_BUSINESS_FALTA_ATRIBUTO_CODIGO_ORGANO_GESTOR));
            }

            if (!mapClienteAtributo.containsKey(Constantes.ATRIBUTO_CODIGO_UNIDAD_TRAMITADORA)
                    || StringUtils.isBlank(mapClienteAtributo.get(Constantes.ATRIBUTO_CODIGO_UNIDAD_TRAMITADORA).getValue())) {
                throw new RuleException(UtilsMessagesEnum.instance
                        .getMessage(FinalKeyPropertiesEnum.MESSAGE_GEN_DEBITO_B2BROUTER_BUSINESS_FALTA_ATRIBUTO_CODIGO_UNIDAD_TRAMITADORA));
            }

            FormaPagoCODTO formaPago = formaPagoCOBusiness.findById(new FormaPagoCODTO(cartera.getIndFormapago()));

            if (StringUtils.isBlank(formaPago.getCodCCCCobro())) {
                throw new RuleException(UtilsMessagesEnum.instance
                        .getMessage(FinalKeyPropertiesEnum.MESSAGE_GEN_DEBITO_B2BROUTER_BUSINESS_FALTA_IBAN_EN_FORMA_DE_PAGO, formaPago.getName()));
            }

            FacturaBIDTO factura = facturaBIBusiness.findById(cartera.getFactura());

            ClientDTO clientB2Brouter = findClient(clienteGossan.getId().toString(), clienteGossan.getTxtIndfiscal());

            // Si es nulo doy de alta el cliente antes de crear la factura
            if (clientB2Brouter == null) {
                clientB2Brouter = createClient(clienteGossan);
            }

            CreateIssuedInvoiceDTO createIssuedInvoice = new CreateIssuedInvoiceDTO();

            createIssuedInvoice.setSendAfterImport(sendAfterImport);
            createIssuedInvoice.setInvoice(new InvoiceDTO());
            createIssuedInvoice.getInvoice().setNumber(factura.getNumFactura());
            createIssuedInvoice.getInvoice().setDate(factura.getFecVencimiento());
            createIssuedInvoice.getInvoice().setDueDate(factura.getFecEmision());
            createIssuedInvoice.getInvoice().setClientId(clientB2Brouter.getId());
            createIssuedInvoice.getInvoice().setInvoiceLinesAttributes(listInvoiceLineAttribute(factura.getId()));
            createIssuedInvoice.getInvoice().setPaymentMethod(PaymentMethodEnum.BANK_TRANSFER);
            createIssuedInvoice.getInvoice().setIban(formaPago.getCodCCCCobro());
            createIssuedInvoice.getInvoice().setOficinaComptable(mapClienteAtributo.get(Constantes.ATRIBUTO_CODIGO_OFICINA_CONTABLE).getValue());
            createIssuedInvoice.getInvoice().setOrganGestor(mapClienteAtributo.get(Constantes.ATRIBUTO_CODIGO_ORGANO_GESTOR).getValue());
            createIssuedInvoice.getInvoice().setUnitatTramitadora(mapClienteAtributo.get(Constantes.ATRIBUTO_CODIGO_UNIDAD_TRAMITADORA).getValue());

            createIssuedInvoice = invoicesApi.createIssuedInvoiceJson(createIssuedInvoice, project);

            factura.setB2BrouterInvoiceId(createIssuedInvoice.getInvoice().getId());

            facturaBIBusiness.actualizarB2BrouterInvoiceId(factura);

            log(factura);

            return createIssuedInvoice.getInvoice();

        } catch (RuleException e) {
            listGetDebitoLog.add(new GetDebitoLogDTO(cartera.getFactura().getNumFactura(), e.getMessage()));
        } catch (ApiException e) {
            listGetDebitoLog.add(new GetDebitoLogDTO(cartera.getFactura().getNumFactura(),
                    StringUtils.isNotBlank(e.getResponseBody()) ? e.getResponseBody() : e.getMessage()));

            logger.error(e.getMessage(), e);
        } catch (Exception e) {
            listGetDebitoLog.add(new GetDebitoLogDTO(cartera.getFactura().getNumFactura(),
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GEN_DEBITO_B2BROUTER_BUSINESS_ERROR_INTERNO)));

            logger.error(e.getMessage(), e);
        }

        return null;
    }

    private void log(FacturaBIDTO factura) throws BusinessException, RuleException {
        LogCCDTO log = new LogCCDTO();

        log.setTxtOperacion(LogCCBusiness.OPERACION.ENVIO_FACTURA_B2BROUTER.name());
        log.setClase(GenDebitoB2BrouterBusiness.class);
        log.setDescription(String.format("Invoice [Id: %d]", factura.getB2BrouterInvoiceId()));
        log.setCodCliente(factura.getCodCliente().toString());
        log.setTxtDetalle(String.format("factura.id:%d#factura.numFactura:%s", factura.getId(), factura.getNumFactura()));

        logCCBusiness.create(log);
    }

    /**
     * Crea una remesa.
     * 
     * @return La remesa creada.
     */
    private RemesaCODTO createRemesa() throws BusinessException, RuleException {
        RemesaCODTO remesa = new RemesaCODTO();
        remesa.setFicheroRemesa(String.format(B2_BROUTER + "_%s", new SimpleDateFormat("yyyy_MM_dd_HH_mm_ss").format(new Date())));
        remesa.setFecEnRemesa(new SimpleDateFormat("yyyyMMdd").format(new Date()));
        remesa.setUsuario(JSFUtils.instance.getUser().getUsername());
        remesaCOBusiness.create(remesa);
        return remesa;
    }

    /**
     * Realiza el pago de una deuda.
     */
    private void pay(CarteraCODTO cartera, RemesaCODTO remesa, InvoiceDTO invoice, List<GetDebitoLogDTO> listGetDebitoLog) {
        try {
            CollectionsCODTO collections = new CollectionsCODTO();
            collections.setCodIntroCartera(cartera.getId());
            collections.setImporte(cartera.getImpDebe());
            collections.setCodRemesa(remesa.getId());
            collections.setCodCliente(cartera.getCodCliente());
            collections.setCodProceso(CodigoProcesoPagoEnum.PAGO_TRANSFERENCIA.getId());
            collections.setCodFormaPago(cartera.getIndFormapago());
            collections.setTxtFormaPago(cartera.getTxtNumformatopago());
            collections.setNumfactinterno(cartera.getFactura().getId());
            collections.setNumFact(cartera.getFactura().getNumFactura());
            collections.setCodtipdocum(cartera.getTipDocum() != null ? cartera.getTipDocum().intValue() : null);
            collections.setFecCargo(new Date());
            collections.setFecIntro(new Date());
            collections.setRealizaPago(3);
            collections.setTxtObservaciones(B2_BROUTER + " ID " + invoice.getId());
            collections.setCheckBloqueaoCliente(false);
            collectionCOBusiness.vfnPagos(collections);
        } catch (RuleException e) {
            listGetDebitoLog.add(new GetDebitoLogDTO(cartera.getFactura().getNumFactura(), e.getMessage()));
        } catch (Exception e) {
            listGetDebitoLog.add(new GetDebitoLogDTO(cartera.getFactura().getNumFactura(),
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GEN_DEBITO_B2BROUTER_BUSINESS_ERROR_INTERNO)));

            logger.error(e.getMessage(), e);
        }
    }

    /**
     * Busca un cliente por el código de integración, id cliente Gossan, o por el número de identificación fiscal
     * 
     * @return El cliente en B2Brouter si lo encuentra, en otro caso null.
     */
    private ClientDTO findClient(String integrationCode, String taxcode) throws ApiException {
        ClientDTO client = null;
        int totalProcesados = 0;
        int offset = 0;
        int limit = 100;
        ResponseListClientsDTO responseListClients = clientsApi.listClients(project, offset, limit);

        while (client == null && totalProcesados < responseListClients.getTotalCount().intValue()) {

            if (responseListClients.getClients() != null) {
                for (ClientDTO clientLoop : responseListClients.getClients()) {
                    totalProcesados++;

                    if (StringUtils.equals(clientLoop.getIntegrationCode(), integrationCode)
                            || StringUtils.containsIgnoreCase(clientLoop.getTaxcode(), taxcode)) {
                        client = clientLoop;
                        break;
                    }
                }
            }

            offset += limit;
            responseListClients = clientsApi.listClients(project, offset, limit);
        }

        return client;
    }

    /**
     * Crea un cliente en B2Brouter
     * 
     * @return El cliente creado en B2Brouter.
     */
    private ClientDTO createClient(ClienteCCDTO clienteGossan) throws ApiException, BusinessException, RuleException {
        CreateClientDTO createClient = new CreateClientDTO();
        createClient.setClient(new ClientDTO());

        createClient.getClient()
                .setName(StringUtils.join(clienteGossan.getTxtNombre(), clienteGossan.getTxtApellido(), clienteGossan.getTxtLastApellido()));
        createClient.getClient().setTaxcode(clienteGossan.getTxtIndfiscal());
        createClient.getClient().setPostalcode(findDireccionFacturacion(clienteGossan).getCodPostal());
        createClient.getClient().setCountry(COUNTRY_ES);
        createClient.getClient().setCurrency(CURRENCY_EUR);
        createClient.getClient().setIntegrationCode(clienteGossan.getId().toString());
        createClient.getClient().setTransportTypeCode(transportTypeCode);
        createClient.getClient().setDocumentTypeCode(documentTypeCode);

        return clientsApi.createClientJson(createClient, project).getClient();
    }

    /**
     * @return La dirección de facturación del cliente.
     */
    private DireccionCCDTO findDireccionFacturacion(ClienteCCDTO clienteGossan) throws BusinessException, RuleException {
        DireccionClienteCCDTO direccionCliente = new DireccionClienteCCDTO();
        direccionCliente.setCliente(clienteGossan);
        direccionCliente.setDireccion(new DireccionCCDTO());
        direccionCliente.getDireccion().setTipoDireccion(new TipoDireccionCCDTO(TipoDireccionEnum.FACTURACION.getValor(), null));
        List<DireccionClienteCCDTO> listDireccionCliente = direccionClienteCCBusiness.find(direccionCliente);
        return listDireccionCliente.get(0).getDireccion();
    }

    /**
     * @return Mapa que asocia cada indOrden de BI_FACTURA_CONCEPTOS con el porcentaje de IVA que le corresponde.
     */
    private Map<Long, Double> mapIndOrdenIva(long numFactInterno) throws BusinessException, RuleException {
        Map<Long, Double> mapLineasIva = new TreeMap<>();
        FacturaConceptoBIDTO facturaConcepto = new FacturaConceptoBIDTO();
        facturaConcepto.setFactura(new FacturaBIDTO(numFactInterno));
        facturaConcepto.setTipConcepto(TipoConcepto.IMPUESTO.getValue());
        List<FacturaConceptoBIDTO> listFacturaConcepto = facturaConceptoBIBusiness.find(facturaConcepto);

        if (listFacturaConcepto != null) {
            for (FacturaConceptoBIDTO facturaConceptoLoop : listFacturaConcepto) {
                for (String indOrden : StringUtils
                        .split(StringUtils.join(facturaConceptoLoop.getTxtRelacion(), facturaConceptoLoop.getTxtRelacion2()), "///IMP///")) {
                    mapLineasIva.put(Long.parseLong(indOrden), facturaConceptoLoop.getPrcImpuesto());
                }
            }
        }

        return mapLineasIva;
    }

    /**
     * @return La lista de atributos de una factura en B2Brouter
     */
    private List<InvoiceLineAttributeDTO> listInvoiceLineAttribute(long numFactInterno) throws BusinessException, RuleException {
        List<InvoiceLineAttributeDTO> listInvoiceLineAttribute = new ArrayList<>();

        FacturaConceptoBIDTO facturaConcepto = new FacturaConceptoBIDTO();
        facturaConcepto.setFactura(new FacturaBIDTO(numFactInterno));
        List<FacturaConceptoBIDTO> listFacturaConcepto = facturaConceptoBIBusiness.find(facturaConcepto);

        Map<Long, Double> mapIndOrdenIva = mapIndOrdenIva(numFactInterno);

        if (listFacturaConcepto != null) {
            for (FacturaConceptoBIDTO facturaConceptoLoop : listFacturaConcepto) {

                if (facturaConceptoLoop.getTipConcepto().equals(TipoConcepto.CARGOS.getValue())) {

                    InvoiceLineAttributeDTO invoiceLineAttribute = new InvoiceLineAttributeDTO();

                    invoiceLineAttribute.setDescription(formatConceptoPeriodoFacturado(facturaConceptoLoop));

                    if (facturaConceptoLoop.getOptTrafico().intValue() == 1) {
                        invoiceLineAttribute.setQuantity(1f);
                    } else {
                        invoiceLineAttribute.setQuantity(facturaConceptoLoop.getNumUnidades().floatValue());
                    }

                    if (facturaConceptoLoop.getIndDebe().intValue() == 0) {
                        invoiceLineAttribute.setPrice(facturaConceptoLoop.getImpConcepto().floatValue() * -1);
                    } else {
                        invoiceLineAttribute.setPrice(facturaConceptoLoop.getImpConcepto().floatValue());
                    }

                    if (mapIndOrdenIva.containsKey(facturaConceptoLoop.getIndOrden())) {
                        invoiceLineAttribute.setTaxesAttributes(new ArrayList<>());

                        TaxesAttributesDTO taxesAttributes = new TaxesAttributesDTO();
                        taxesAttributes.setName("IVA");
                        taxesAttributes.setPercent(mapIndOrdenIva.get(facturaConceptoLoop.getIndOrden()).floatValue());

                        invoiceLineAttribute.getTaxesAttributes().add(taxesAttributes);
                    }

                    // Redondeo a dos decimales
                    invoiceLineAttribute.setPrice(Math.round(invoiceLineAttribute.getPrice() * 100) / 100f);

                    listInvoiceLineAttribute.add(invoiceLineAttribute);
                } else if (facturaConceptoLoop.getTipConcepto().equals(TipoConcepto.DESCUENTO.getValue())) {
                    InvoiceLineAttributeDTO invoiceLineAttribute = new InvoiceLineAttributeDTO();

                    invoiceLineAttribute.setDescription(formatConceptoPeriodoFacturado(facturaConceptoLoop));
                    invoiceLineAttribute.setQuantity(1f);

                    if (facturaConceptoLoop.getIndDebe().intValue() == 0) {
                        invoiceLineAttribute.setPrice(facturaConceptoLoop.getImpConcepto().floatValue() * -1);
                    } else {
                        invoiceLineAttribute.setPrice(facturaConceptoLoop.getImpConcepto().floatValue());
                    }

                    if (mapIndOrdenIva.containsKey(facturaConceptoLoop.getIndOrdenrel())) {
                        invoiceLineAttribute.setTaxesAttributes(new ArrayList<>());

                        TaxesAttributesDTO taxesAttributes = new TaxesAttributesDTO();
                        taxesAttributes.setName("IVA");
                        taxesAttributes.setPercent(mapIndOrdenIva.get(facturaConceptoLoop.getIndOrdenrel()).floatValue());

                        invoiceLineAttribute.getTaxesAttributes().add(taxesAttributes);
                    }

                    // Redondeo a dos decimales
                    invoiceLineAttribute.setPrice(Math.round(invoiceLineAttribute.getPrice() * 100) / 100f);

                    listInvoiceLineAttribute.add(invoiceLineAttribute);
                }
            }
        }

        return listInvoiceLineAttribute;
    }

    private String formatConceptoPeriodoFacturado(FacturaConceptoBIDTO facturaConcepto) throws BusinessException, RuleException {

        if (facturaConcepto.getFecDesde() == null || facturaConcepto.getFecHasta() == null)
            return facturaConcepto.getDesConcepto();

        SimpleDateFormat sdfddMMyyyy = new SimpleDateFormat("dd/MM/yyyy");

        long numCiclosFacturacion = getNumCiclosFacturacion(facturaConcepto);

        Date fecHasta = calcularFechaFinPeriodo(numCiclosFacturacion, facturaConcepto.getFecDesde(), facturaConcepto.getFecHasta());

        return String.format("%s [%s - %s]", facturaConcepto.getDesConcepto(), sdfddMMyyyy.format(facturaConcepto.getFecDesde()),
                sdfddMMyyyy.format(fecHasta));
    }

    private long getNumCiclosFacturacion(FacturaConceptoBIDTO facturaConcepto) throws BusinessException, RuleException {

        if (facturaConcepto.getCodAbonado() == null //
                || facturaConcepto.getCodAbonado() <= 0 //
                || facturaConcepto.getCodAbonadoServicio() == null //
                || facturaConcepto.getCodAbonadoServicio() <= 0 //
                || facturaConcepto.getCodAbonadoServicioSec() == null //
                || facturaConcepto.getCodAbonadoServicioSec() <= 0)
            return 0;

        AbonadosServicioBIDTO abonadosServicioBI = new AbonadosServicioBIDTO();

        abonadosServicioBI.setCodAbonado(facturaConcepto.getCodAbonado());
        abonadosServicioBI.setCodServicio(facturaConcepto.getCodAbonadoServicio());
        abonadosServicioBI.setCodSec(facturaConcepto.getCodAbonadoServicioSec());

        abonadosServicioBI = abonadosServicioBIBusiness.findById(abonadosServicioBI);

        if (abonadosServicioBI.getNumContadorOrig() != null)
            return abonadosServicioBI.getNumContadorOrig();
        else
            return 0;
    }

    private Date calcularFechaFinPeriodo(long numCiclosFacturacion, Date fecDesde, Date fecHasta) {
        Calendar calendarDesde = Calendar.getInstance();
        Calendar calendarHasta = Calendar.getInstance();

        calendarDesde.setTime(fecDesde);
        calendarHasta.setTime(fecHasta);

        if (numCiclosFacturacion > 1) {
            calendarHasta.add(Calendar.MONTH, (int) numCiclosFacturacion);
            calendarHasta.add(Calendar.DAY_OF_MONTH, -1);

            return calendarHasta.getTime();
        } else {
            /*
             * Dado que no tenemos garántía que la fecha hasta sea el último día del mes facturado en lugar del primer día del mes siguientes vamos a
             * quitar un día a la fecha hasta si coincide el día de facturación de la fecha desde y fecha hasta y son meses diferente. Esto no es una
             * solución definitiva pero si que válida para la mayoría
             */

            if (calendarDesde.get(Calendar.DAY_OF_MONTH) == calendarHasta.get(Calendar.DAY_OF_MONTH)
                    && calendarDesde.get(Calendar.MONTH) != calendarHasta.get(Calendar.MONTH)) {
                Calendar calendar = Calendar.getInstance();

                calendar.setTime(fecHasta);
                calendar.add(Calendar.DAY_OF_YEAR, -1);

                return calendar.getTime();
            } else {
                return fecHasta;
            }
        }
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public void setClienteAtributoCCBusiness(IClienteAtributoCCBusiness clienteAtributoCCBusiness) {
        this.clienteAtributoCCBusiness = clienteAtributoCCBusiness;
    }

    public void setDireccionClienteCCBusiness(IDireccionClienteCCBusiness direccionClienteCCBusiness) {
        this.direccionClienteCCBusiness = direccionClienteCCBusiness;
    }

    public void setFacturaConceptoBIBusiness(IFacturaConceptoBIBusiness facturaConceptoBIBusiness) {
        this.facturaConceptoBIBusiness = facturaConceptoBIBusiness;
    }

    public void setFacturaBIBusiness(IFacturaBIBusiness facturaBIBusiness) {
        this.facturaBIBusiness = facturaBIBusiness;
    }

    public void setFormaPagoCOBusiness(IFormaPagoCOBusiness formaPagoCOBusiness) {
        this.formaPagoCOBusiness = formaPagoCOBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    @Override
    public boolean isActive() {
        return active;
    }

    public void setRemesaCOBusiness(IRemesaCOBusiness remesaCOBusiness) {
        this.remesaCOBusiness = remesaCOBusiness;
    }

    public void setCollectionCOBusiness(ICollectionCOBusiness collectionCOBusiness) {
        this.collectionCOBusiness = collectionCOBusiness;
    }

    public void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }

    public void setAbonadosServicioBIBusiness(IAbonadosServicioBIBusiness abonadosServicioBIBusiness) {
        this.abonadosServicioBIBusiness = abonadosServicioBIBusiness;
    }
}

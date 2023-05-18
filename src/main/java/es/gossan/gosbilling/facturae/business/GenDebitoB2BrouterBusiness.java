package es.gossan.gosbilling.facturae.business;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import com.squareup.okhttp.logging.HttpLoggingInterceptor;
import com.squareup.okhttp.logging.HttpLoggingInterceptor.Level;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.clientes.cc.business.IClienteAtributoCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IDireccionClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteAtributoCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.DireccionClienteCCDTO;
import es.gossan.gosbilling.cobros.co.dto.CarteraCODTO;
import es.gossan.gosbilling.direccion.cc.constantes.TipoDireccionEnum;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import es.gossan.gosbilling.direccion.cc.dto.TipoDireccionCCDTO;
import es.gossan.gosbilling.facturas.bi.bean.TipoConcepto;
import es.gossan.gosbilling.facturas.bi.business.IFacturaBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IFacturaConceptoBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.FacturaConceptoBIDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.it.b2brouter.client.api.ClientsApi;
import es.gossan.it.b2brouter.client.api.InvoicesApi;
import es.gossan.it.b2brouter.client.model.ClientDTO;
import es.gossan.it.b2brouter.client.model.CreateIssuedInvoiceRequestDTO;
import es.gossan.it.b2brouter.client.model.DocumentTypeCodeEnum;
import es.gossan.it.b2brouter.client.model.InvoiceDTO;
import es.gossan.it.b2brouter.client.model.InvoiceLineAttributeDTO;
import es.gossan.it.b2brouter.client.model.PaymentMethodEnum;
import es.gossan.it.b2brouter.client.model.ResponseListClientsDTO;
import es.gossan.it.b2brouter.client.model.TaxesAttributesDTO;
import es.gossan.it.rest.client.ApiException;

public class GenDebitoB2BrouterBusiness implements IGenDebitoBusiness {

    private static final Logger LOGGER = Logger.getLogger(GenDebitoB2BrouterBusiness.class);

    private static final String USER_AGENT = "gossan-gosbilling";
    private static final String CURRENCY_EUR = "EUR";
    private static final String COUNTRY_ES = "es";

    private IClienteCCBusiness clienteCCBusiness;
    private IClienteAtributoCCBusiness clienteAtributoCCBusiness;
    private IDireccionClienteCCBusiness direccionClienteCCBusiness;
    private IFacturaBIBusiness facturaBIBusiness;
    private IFacturaConceptoBIBusiness facturaConceptoBIBusiness;

    private ClientsApi clientsApi;
    private InvoicesApi invoicesApi;

    private String project;
    private boolean sendAfterImport;

    void ini() {
        String basePath = "https://app-staging.b2brouter.net";
        String api = "f539c8e3694235b17b3003cbe28d66c512d390f3";

        project = "gossan-information-technologie";
        sendAfterImport = false;

        HttpLoggingInterceptor httpLoggingInterceptor = new HttpLoggingInterceptor(new HttpLoggingInterceptor.Logger() {

            @Override
            public void log(String message) {
                if (LOGGER.isInfoEnabled())
                    LOGGER.info(message);
            }
        });
        httpLoggingInterceptor.setLevel(Level.BODY);

        invoicesApi = new InvoicesApi();
        invoicesApi.getApiClient().setBasePath(basePath);
        invoicesApi.getApiClient().setApiKeyPrefix(api);
        invoicesApi.getApiClient().setUserAgent(USER_AGENT);
        invoicesApi.getApiClient().setLoggingInterceptor(httpLoggingInterceptor);
        invoicesApi.getApiClient().setDebugging(true);

        clientsApi = new ClientsApi();
        clientsApi.getApiClient().setBasePath(basePath);
        invoicesApi.getApiClient().setApiKeyPrefix(api);
        clientsApi.getApiClient().setUserAgent(USER_AGENT);
        clientsApi.getApiClient().setLoggingInterceptor(httpLoggingInterceptor);
        clientsApi.getApiClient().setDebugging(true);
    }

    @Override
    public void send(CarteraCODTO cartera) throws BusinessException {
        try {
            ClienteCCDTO clienteGossan = clienteCCBusiness.findById(new ClienteCCDTO(cartera.getCodCliente()));

            // Obtengo los atributos del cliente y los mapeo
            Map<Long, ClienteAtributoCCDTO> mapClienteAtributo = new TreeMap<>();

            for (ClienteAtributoCCDTO clienteAtributoLoop : clienteAtributoCCBusiness
                    .obtenerAtributosCliente(new ClienteAtributoCCDTO(clienteGossan))) {
                mapClienteAtributo.put(clienteAtributoLoop.getAtributo().getId(), clienteAtributoLoop);
            }

            if (!mapClienteAtributo.containsKey(Constantes.ATRIBUTO_CODIGO_OFICINA_CONTABLE)) {
                throw new RuleException("Falta atributo Código oficina contable");
            }

            // Busco la dirección de facturación del cliente
            DireccionClienteCCDTO direccionCliente = new DireccionClienteCCDTO();
            direccionCliente.setCliente(clienteGossan);
            direccionCliente.setDireccion(new DireccionCCDTO());
            direccionCliente.getDireccion().setTipoDireccion(new TipoDireccionCCDTO(TipoDireccionEnum.FACTURACION.getValor(), null));
            List<DireccionClienteCCDTO> listDireccionCliente = direccionClienteCCBusiness.find(direccionCliente);

            FacturaBIDTO factura = facturaBIBusiness.findById(cartera.getFactura());

            ClientDTO clientB2Brouter = findClient(clienteGossan.getId().toString(), clienteGossan.getTxtIndfiscal());

            // Si es nulo doy de alta el cliente antes de crear la factura
            if (clientB2Brouter == null) {
                clientB2Brouter = new ClientDTO();
                clientB2Brouter
                        .setName(StringUtils.join(clienteGossan.getTxtNombre(), clienteGossan.getTxtApellido(), clienteGossan.getTxtLastApellido()));
                clientB2Brouter.setPostalcode(listDireccionCliente.get(0).getDireccion().getCodPostal());
                clientB2Brouter.setCountry(COUNTRY_ES);
                clientB2Brouter.setCurrency(CURRENCY_EUR);
                clientB2Brouter.setDocumentTypeCode(DocumentTypeCodeEnum.FACTURAE_3_2_2);
                clientB2Brouter.setIntegrationCode(clienteGossan.getId().toString());

                clientB2Brouter = clientsApi.createClientJson(clientB2Brouter, project);
            }

            CreateIssuedInvoiceRequestDTO createIssuedInvoiceRequest = new CreateIssuedInvoiceRequestDTO();

            createIssuedInvoiceRequest.setSendAfterImport(sendAfterImport);
            createIssuedInvoiceRequest.setInvoice(new InvoiceDTO());
            createIssuedInvoiceRequest.getInvoice().setNumber(factura.getNumFactura());
            createIssuedInvoiceRequest.getInvoice().setDate(factura.getFecEmision());
            createIssuedInvoiceRequest.getInvoice().setDueDate(factura.getFecVencimiento());
            createIssuedInvoiceRequest.getInvoice().setClientId(clientB2Brouter.getId());
            createIssuedInvoiceRequest.getInvoice().setInvoiceLinesAttributes(listInvoiceLineAttribute(factura.getId()));
            createIssuedInvoiceRequest.getInvoice().setPaymentMethod(PaymentMethodEnum.BANK_TRANSFER);
            createIssuedInvoiceRequest.getInvoice().setIban(null);// TODO
            createIssuedInvoiceRequest.getInvoice().setOficinaComptable(null);// TODO
            createIssuedInvoiceRequest.getInvoice().setOrganGestor(null);// TODO
            createIssuedInvoiceRequest.getInvoice().setUnitatTramitadora(null);// TODO

            invoicesApi.createIssuedInvoiceJson(createIssuedInvoiceRequest, project);
        } catch (ApiException ae) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    StringUtils.isNotBlank(ae.getResponseBody()) ? ae.getResponseBody() : ae.getMessage());
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    /**
     * Busca un cliente por el código de integración, id cliente Gossan, o por el número de identificación fiscal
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

                    if (clientLoop.getIntegrationCode().equals(integrationCode) || StringUtils.containsIgnoreCase(clientLoop.getTaxcode(), taxcode)) {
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
     * Devuelve una mapa que asocia a cada indOrden de BI_FACTURA el IVA que le corresponde
     */
    private Map<Long, Double> mapIndOrdenIva(long numFactInterno) throws BusinessException, RuleException {
        Map<Long, Double> mapLineasIva = new TreeMap<>();
        FacturaConceptoBIDTO facturaConcepto = new FacturaConceptoBIDTO();
        facturaConcepto.setFactura(new FacturaBIDTO(numFactInterno));
        facturaConcepto.setListConceptos(new ArrayList<>());
        facturaConcepto.getListConceptos().add(TipoConcepto.IMPUESTO.getValue());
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

    private List<InvoiceLineAttributeDTO> listInvoiceLineAttribute(long numFactInterno) throws BusinessException, RuleException {
        List<InvoiceLineAttributeDTO> listInvoiceLineAttribute = new ArrayList<>();

        FacturaConceptoBIDTO facturaConcepto = new FacturaConceptoBIDTO();
        facturaConcepto.setFactura(new FacturaBIDTO(numFactInterno));
        facturaConcepto.setListConceptos(new ArrayList<>());
        facturaConcepto.getListConceptos().add(TipoConcepto.CARGOS.getValue());
        facturaConcepto.getListConceptos().add(TipoConcepto.DESCUENTO.getValue());
        List<FacturaConceptoBIDTO> listFacturaConcepto = facturaConceptoBIBusiness.find(facturaConcepto);

        Map<Long, Double> mapIndOrdenIva = mapIndOrdenIva(numFactInterno);

        if (listFacturaConcepto != null) {
            for (FacturaConceptoBIDTO facturaConceptoLoop : listFacturaConcepto) {

                if (facturaConceptoLoop.getTipConcepto().equals(TipoConcepto.CARGOS.getValue())) {

                    InvoiceLineAttributeDTO invoiceLineAttribute = new InvoiceLineAttributeDTO();

                    invoiceLineAttribute.setDescription(facturaConceptoLoop.getDesConcepto());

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

                    listInvoiceLineAttribute.add(invoiceLineAttribute);
                } else {
                    InvoiceLineAttributeDTO invoiceLineAttribute = new InvoiceLineAttributeDTO();

                    invoiceLineAttribute.setDescription(facturaConceptoLoop.getDesConcepto());
                    invoiceLineAttribute.setQuantity(1f);

                    if (facturaConceptoLoop.getIndDebe().intValue() == 0) {
                        invoiceLineAttribute.setPrice(facturaConceptoLoop.getImpConcepto().floatValue() * -1);
                    } else {
                        invoiceLineAttribute.setPrice(facturaConceptoLoop.getImpConcepto().floatValue());
                    }

                    if (mapIndOrdenIva.containsKey(facturaConceptoLoop.getIndOrden())) {
                        invoiceLineAttribute.setTaxesAttributes(new ArrayList<>());

                        TaxesAttributesDTO taxesAttributes = new TaxesAttributesDTO();
                        taxesAttributes.setName("IVA");
                        taxesAttributes.setPercent(mapIndOrdenIva.get(facturaConceptoLoop.getIndOrdenrel()).floatValue());

                        invoiceLineAttribute.getTaxesAttributes().add(taxesAttributes);
                    }

                    listInvoiceLineAttribute.add(invoiceLineAttribute);
                }
            }
        }

        return listInvoiceLineAttribute;
    }

    public IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }
}

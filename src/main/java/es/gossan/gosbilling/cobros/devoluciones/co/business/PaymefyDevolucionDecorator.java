package es.gossan.gosbilling.cobros.devoluciones.co.business;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpResponse;
import org.apache.http.HttpStatus;
import org.apache.http.entity.ContentType;
import org.apache.log4j.Logger;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.ErrorDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.HTTPUtils;
import es.gossan.core.utils.HTTPUtils.AUTH_HEADER;
import es.gossan.core.utils.HTTPUtils.METHOD;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.cobros.co.business.IIntroCarteraCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.CodigoProcesoPagoEnum;
import es.gossan.gosbilling.cobros.co.dto.IntroCarteraCODTO;
import es.gossan.gosbilling.cobros.devoluciones.co.dto.DevolucionDTO;
import es.gossan.gosbilling.facturas.bi.bean.TipoConcepto;
import es.gossan.gosbilling.facturas.bi.business.IFacturaBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.ErroresRecepcionCSBDTO;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.FacturaConceptoBIDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.services.dto.paymefy.InvoiceConceptDTO;
import es.gossan.services.dto.paymefy.InvoiceDTO;
import es.gossan.services.dto.paymefy.InvoiceRequestDTO;
import es.gossan.services.dto.paymefy.PayerDTO;
import es.gossan.services.dto.paymefy.PaymefyConstantes;

public class PaymefyDevolucionDecorator extends DevolucionAbstractDecorator {

    private static final Logger logger = Logger.getLogger(PaymefyDevolucionDecorator.class);

    private IParamGSBusiness paramGSBusiness;
    private IFacturaBIBusiness facturaBIBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private IIntroCarteraCOBusiness introCarteraCOBusiness;

    private String urlServicio = null;
    private String apiToken = null;

    public void init() {
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GOSSERVICES_API);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                this.urlServicio = param.getValor();
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GOSSERVICES_TOKEN);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                this.apiToken = param.getValor();
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    private Map<String, String> generaCabecerasGosService() {
        Map<String, String> header = new HashMap<>();

        header.put("Accept", ContentType.APPLICATION_JSON.toString());
        header.put("Content-Type", ContentType.APPLICATION_JSON.toString());
        header.put(AUTH_HEADER.tokenId.name(), this.apiToken);

        return header;
    }

    @Override
    protected void comprobarRequisitosDecorador(DevolucionDTO dto) throws RuleException {
        if (apiToken == null || urlServicio == null) {
            throw new RuleException(
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS) + " >> Gosservice");
        }
    }

    private List<InvoiceConceptDTO> conceptos(FacturaBIDTO factura) {
        List<InvoiceConceptDTO> listInvoiceConcept = null;
        InvoiceConceptDTO invoiceConcept = null;

        listInvoiceConcept = new ArrayList<>();

        for (FacturaConceptoBIDTO concepto : factura.getConceptos()) {
            if (concepto.getTipConcepto() != TipoConcepto.DESCUENTO.getValue()) {
                invoiceConcept = new InvoiceConceptDTO();

                invoiceConcept.setName(concepto.getDesConcepto().trim());

                if (concepto.getIndDebe() == 1) {
                    invoiceConcept.setAmount(concepto.getImpFacturable());
                } else {
                    invoiceConcept.setAmount(concepto.getImpFacturable() * -1);
                }

                listInvoiceConcept.add(invoiceConcept);
            }
        }

        return listInvoiceConcept;
    }

    // El formato para los números de refinanciación es "Refinanciación 10004. Pago 3 de 3. "
    private Long obtenerIdRefinanciacion(String numFactura) throws BusinessException {
        Pattern pattern = null;
        Matcher matcher = null;

        pattern = Pattern.compile("^([\\D]+)(\\d+)(.+)$");
        matcher = pattern.matcher(numFactura);

        if (matcher.matches()) {
            return Long.parseLong(matcher.group(2));
        } else {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "El número de factura " + numFactura + " no es una refinanciación.");
        }
    }

    /**
     * El formato para el número de una refinanciación sera "Refinanciación 10004. Pago 3 de 3. "
     */
    private void conceptosRefinanciacion(String numRefinanciacionOrigen, String numRefinanciacion, List<InvoiceConceptDTO> listInvoiceConcept)
            throws BusinessException, RuleException {
        InvoiceConceptDTO invoiceConcept = null;
        IntroCarteraCODTO introCartera = null;
        List<IntroCarteraCODTO> listIntroCarteraDTO = null;

        introCartera = new IntroCarteraCODTO();
        introCartera.setIndRefinanciacion(this.obtenerIdRefinanciacion(numRefinanciacion));

        listIntroCarteraDTO = introCarteraCOBusiness.find(introCartera);
        for (IntroCarteraCODTO introCarteraLoop : listIntroCarteraDTO) {
            if (introCarteraLoop.getFactura().getId() == null) {
                this.conceptosRefinanciacion(numRefinanciacionOrigen, introCarteraLoop.getFactura().getNumFactura(), listInvoiceConcept);
            } else {
                invoiceConcept = new InvoiceConceptDTO();

                if (numRefinanciacion.contentEquals(numRefinanciacionOrigen)) {
                    invoiceConcept.setName(introCarteraLoop.getFactura().getNumFactura());
                } else {
                    invoiceConcept.setName(numRefinanciacion + "(" + introCarteraLoop.getFactura().getNumFactura() + ")");
                }

                invoiceConcept.setAmount(0d);

                listInvoiceConcept.add(invoiceConcept);
            }
        }
    }

    private Long buscarCodIntroCarteraOriginalDeuda(Long codCliente, String numFactura, Long numFactInterno) throws BusinessException, RuleException {
        IntroCarteraCODTO introCartera = new IntroCarteraCODTO();
        List<IntroCarteraCODTO> listIntroCartera = null;

        introCartera.setCodCliente(codCliente);

        if (numFactInterno != null) {
            introCartera.setFactura(numFactInterno);
            introCartera.setCodOrigenIntro((long) CodigoProcesoPagoEnum.PASO_COBROS.getId());
        } else {
            introCartera.setNumFactura(numFactura); // Uso numFactura ya que podría ser una refinanciación
            introCartera.setCodOrigenIntro((long) CodigoProcesoPagoEnum.REFINANCIACION.getId());
        }

        listIntroCartera = introCarteraCOBusiness.find(introCartera);

        if (listIntroCartera != null && listIntroCartera.size() == 1) {
            return listIntroCartera.get(0).getId();
        } else {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No encontrado codIntroCartera original de la deuda para codCliente " + codCliente + " y numFactura " + numFactura);
        }
    }

    @Override
    protected ErroresRecepcionCSBDTO aplicarDevolucionDecorador(DevolucionDTO dto) throws BusinessException, RuleException {
        ErroresRecepcionCSBDTO error = null;
        InvoiceRequestDTO invoiceRequest = new InvoiceRequestDTO();
        InvoiceDTO invoice = new InvoiceDTO();
        PayerDTO payer = new PayerDTO();
        HttpResponse response = null;
        ObjectMapper mapper = new ObjectMapper();
        FacturaBIDTO factura = null;
        ErrorDTO err = null;
        ClienteCCDTO cliente = null;
        StringBuilder strBuilder = null;
        IntroCarteraCODTO introCartera = null;
        List<InvoiceConceptDTO> listInvoiceConcept = new ArrayList<>();
        InvoiceConceptDTO invoiceConcept;

        try {
            introCartera = new IntroCarteraCODTO();
            introCartera.setCodIntroCartera(Long.parseLong(dto.getRefInterna()));

            introCartera = introCarteraCOBusiness.findById(introCartera);

            if (introCartera.getFactura().getId() != null) {
                factura = facturaBIBusiness.findById(introCartera.getFactura());
            }

            cliente = clienteCCBusiness.findById(new ClienteCCDTO(introCartera.getCodCliente()));

            invoice.setId(dto.getCartera() == null ? this.buscarCodIntroCarteraOriginalDeuda(introCartera.getCodCliente(),
                    introCartera.getFactura().getNumFactura(), introCartera.getFactura().getId()) : dto.getCartera().getId());
            invoice.setNumber(introCartera.getFactura().getNumFactura());
            invoice.setAmount(introCartera.getImpHaber());
            invoice.setCurrency("EUR");
            invoice.setDueDate(factura == null ? introCartera.getFecIntro() : factura.getFecVencimiento());
            invoice.setSepaCode(dto.getMotivo());
            invoice.setIssueId(introCartera.getCodIncidencia());
            invoice.setReturnDate(dto.getFecha());

            // Información extra
            if (factura == null) {
                invoiceConcept = new InvoiceConceptDTO();
                invoiceConcept.setName("Listado de facturas refinanciadas");
                invoiceConcept.setAmount(introCartera.getImpHaber());

                listInvoiceConcept.add(invoiceConcept);

                this.conceptosRefinanciacion(introCartera.getFactura().getNumFactura(), introCartera.getFactura().getNumFactura(),
                        listInvoiceConcept);

                invoice.setConcepts(listInvoiceConcept);
            } else {
                invoice.setConcepts(conceptos(factura));
            }
            // Información extra

            payer.setId(cliente.getId());
            payer.setNIF(cliente.getTxtIndfiscal());
            payer.setName(cliente.getTxtNombre());

            strBuilder = new StringBuilder();

            if (!StringUtils.isBlank(cliente.getTxtApellido())) {
                strBuilder.append(cliente.getTxtApellido());
            }

            if (!StringUtils.isBlank(cliente.getTxtLastApellido())) {
                if (!StringUtils.isBlank(strBuilder.toString())) {
                    strBuilder.append(" ");
                }

                strBuilder.append(cliente.getTxtLastApellido());
            }

            payer.setLastName(strBuilder.toString());

            payer.setEmail(cliente.getTxtEmail());

            if (!StringUtils.isBlank(cliente.getTxtNumtelf1())) {
                try {
                    payer.setPhone(Long.parseLong(cliente.getTxtNumtelf1()));
                } catch (NumberFormatException e) {

                }
            }

            if (!StringUtils.isBlank(cliente.getTxtNumtelf2())) {
                try {
                    payer.setPhone(Long.parseLong(cliente.getTxtNumtelf2()));
                } catch (NumberFormatException e) {

                }
            }

            // Información extra
            payer.setZipCode(cliente.getDirecciones().get(0).getDireccion().getCodPostal());
            payer.setBirthDate(cliente.getFecNacimiento());
            // Información extra

            invoiceRequest.setCustomerId(Long.parseLong(paramGSBusiness.obtenerParametro(FinalParamGSEnum.PAYMEFY).getValor()));
            invoiceRequest.setInvoice(invoice);
            invoiceRequest.setPayer(payer);

            /*
             * Si no tenemos en el dto la información de cartera, es que no se ha podido aplicar la devolución porque ya estaba devuelte, en este caso
             * paymefy quierese que se le notifique también, pero estableciendo como estas STOP_CLAIM
             */
            if (dto.getCartera() == null) {
                invoiceRequest.setStatus(PaymefyConstantes.InvoiceStatus.STOP_CLAIM.name());
            }

            mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Include.NON_NULL);

            try {
                response = HTTPUtils.client.send(METHOD.POST, this.generaCabecerasGosService(), this.urlServicio + "/paymefy/invoice",
                        mapper.writeValueAsString(invoiceRequest), ContentType.APPLICATION_JSON);
            } catch (Exception e) {
                logger.error(e);
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_ERROR_GENERICO));
            }

            if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                err = mapper.readValue(response.getEntity().getContent(), ErrorDTO.class);

                if (err.getError()) {
                    throw new RuleException(err.sumary());
                } else {
                    if (!StringUtils.isBlank(err.sumary())) {
                        error = new ErroresRecepcionCSBDTO();
                        error.setNombre(dto.getNombre());
                        error.setCodigo(dto.getRefInterna());
                        error.setDetalleError(err.sumary());
                    }
                }
            } else {
                logger.error(HTTPUtils.client.readResponse(response).toString());
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_ERROR_GENERICO));
            }
        } catch (JsonParseException e) {
            logger.error(e);
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_ERROR_GENERICO));
        } catch (JsonMappingException e) {
            logger.error(e);
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_ERROR_GENERICO));
        } catch (IllegalStateException e) {
            logger.error(e);
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_ERROR_GENERICO));
        } catch (IOException e) {
            logger.error(e);
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_ERROR_GENERICO));
        }

        return error;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public final void setFacturaBIBusiness(IFacturaBIBusiness facturaBIBusiness) {
        this.facturaBIBusiness = facturaBIBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public void setIntroCarteraCOBusiness(IIntroCarteraCOBusiness introCarteraCOBusiness) {
        this.introCarteraCOBusiness = introCarteraCOBusiness;
    }
}

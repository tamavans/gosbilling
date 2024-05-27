package es.gossan.gosbilling.sepa.business;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import com.stripe.Stripe;
import com.stripe.model.Charge;
import com.stripe.model.Customer;
import com.stripe.model.CustomerCollection;
import com.stripe.model.PaymentIntent;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.MailBusinessException;
import es.gossan.core.mail.business.IMailBusiness;
import es.gossan.core.mail.dto.AttachementDTO;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.cobros.co.business.ICarteraCOBusiness;
import es.gossan.gosbilling.cobros.co.business.ICollectionCOBusiness;
import es.gossan.gosbilling.cobros.co.business.IRemesaCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.CarteraCODTO;
import es.gossan.gosbilling.cobros.co.dto.CodigoProcesoPagoEnum;
import es.gossan.gosbilling.cobros.co.dto.CollectionsCODTO;
import es.gossan.gosbilling.cobros.co.dto.RemesaCODTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class GenDebitoStripeBusiness implements IGenDebitoBusiness {

    private static final String CONFIRM_PARAM = "confirm";
    private static final String OFF_SESSION_PARAM = "off_session";
    private static final String DQUOTE = "\"";
    private static final String FULL_STOP = ".";
    private static final String COMMA = ",";
    private static final String SEMICOLON = ";";
    private static final String GOSSAN = "GOSSAN";
    private static final String STRIPE = "STRIPE";
    private static final String SUCCEEDED_STATUS = "succeeded";
    private static final String EUR_CUR = "eur";
    private static final String EMAIL_PARAM = "email";
    private static final String DESCRIPTION_PARAM = "description";
    private static final String CUSTOMER_PARAM = "customer";
    private static final String CURRENCY_PARAM = "currency";
    private static final String AMOUNT_PARAM = "amount";

    private static final Logger logger = Logger.getLogger(GenDebitoStripeBusiness.class);

    private ICarteraCOBusiness carteraCOBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private IParamGSBusiness paramGSBusiness;
    private ICollectionCOBusiness collectionCOBusiness;
    private IMailBusiness mailBusiness;
    private IRemesaCOBusiness remesaCOBusiness;

    private String directorioBase;
    private boolean simular;
    private String nombreFichero;
    private Long formaPago;
    private boolean remesaExpress;
    private String username;
    private String correoNotificacion;
    private double cargo;

    @Override
    public void init() {
        try {
            ParamGSDTO p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CO_DIR_GENDEBITO);
            if (p != null)
                directorioBase = StringUtils.trim(p.getValor());

            p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CO_STRIPE);
            if (p != null)
                Stripe.apiKey = p.getValor();

            p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CO_STRIPE_CARGO);
            if (p != null)
                try {
                    cargo = Double.parseDouble(p.getValor());
                } catch (Exception ex) {
                    cargo = 1;
                }
            else {
                cargo = 1;
            }

        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }
    }

    @Override
    public void doRemesa() throws BusinessException {
        long time = System.currentTimeMillis();
        SimpleDateFormat formatoFechaLarga = new SimpleDateFormat("yyyyMMddHHmmss");
        SimpleDateFormat formatoFechaEnRemesa = new SimpleDateFormat("yyyyMMdd");
        DecimalFormat df = new DecimalFormat("#0.00");

        List<Path> remesasFiles = new ArrayList<Path>();

        logger.info("GENDEBITO-GB Iniciado");
        logger.info("GENDEBITO-GB params {nombre_fichero: '" + String.valueOf(nombreFichero) + "'}");
        logger.info("GENDEBITO-GB params {forma_pago: '" + String.valueOf(formaPago) + "'}");
        logger.info("GENDEBITO-GB params {simulacion: '" + String.valueOf(simular) + "'}");
        logger.info("GENDEBITO-GB params {remesa_express: '" + String.valueOf(remesaExpress) + "'}");
        logger.info("GENDEBITO-GB params {usuario: '" + String.valueOf(username) + "'}");

        String fileName = "";
        BufferedWriter writer = null;
        try {

            List<CarteraCODTO> listadoCobros = carteraCOBusiness
                    .remesaStripe(new CarteraCODTO().setIndFormapagoObject(formaPago).setIndRemesaExtraObject(remesaExpress ? 1 : null));

            if (listadoCobros != null && !listadoCobros.isEmpty()) {

                fileName = ((simular) ? "SIM_" : "") + "PM" + formatoFechaLarga.format(new Date()) + nombreFichero + ".csv";
                Path path = Paths.get(directorioBase + System.getProperty("file.separator") + fileName);

                writer = new BufferedWriter(new FileWriter(path.toFile()));

                StringBuilder sbuild = null;
                Long codIntro = null;
                Integer codError = null;
                String desError = "";
                ClienteCCDTO cliente = null;
                CollectionsCODTO pago = null;
                RemesaCODTO remesa = null;

                Map<String, Object> params = new HashMap<>();

                if (!simular) {
                    remesa = new RemesaCODTO();
                    remesa.setFicheroRemesa(fileName);
                    remesa.setFecEnRemesa(formatoFechaEnRemesa.format(new Date()));
                    remesa.setUsuario(this.username);
                    remesaCOBusiness.create(remesa);
                } else {
                    remesa = new RemesaCODTO();
                    remesa.setId(-1l);
                }

                // cabecera fichero status
                writer.write(
                        "Estado;Codigo Error;Desc. Error;Referencia;NFactura;Fecha Generacion;Importe;Importe Con Recargo;Codigo Cliente;Nombre Cliente;Stripe ID;Stripe Forma Pago;Id Transaccion;Estado Transaccion;");
                writer.newLine();

                PaymentIntent paymentIntent = null;
                Charge charge = null;
                CustomerCollection clients = null;
                List<Customer> clist = null;
                Customer c = null;
                String descripcion = "";
                for (CarteraCODTO cartera : listadoCobros) {

                    try {
                        cliente = clienteCCBusiness.obtenerClienteMail(new ClienteCCDTO(cartera.getCodCliente()));

                        params.put(EMAIL_PARAM, cliente.getTxtEmail());
                        clients = Customer.list(params);

                        clist = null;
                        if (clients != null && clients.getData().size() == 1) {
                            clist = clients.getData();
                            if (clist != null && !clist.isEmpty()) {
                                c = clist.get(0);

                                if (formaPago != null) {
                                    if (!simular) {

                                        descripcion = "";
                                        if (cartera.getFactura() != null && !StringUtils.isEmpty(cartera.getFactura().getNumFactura())) {
                                            descripcion = "NF " + cartera.getFactura().getNumFactura() + " - ";
                                        }
                                        descripcion += String.valueOf(cartera.getId());

                                        Map<String, Object> paramsCharge = new HashMap<>();
                                        paramsCharge.put(AMOUNT_PARAM, (int) Math.round(cartera.getImpDebe() * cargo * 100));
                                        paramsCharge.put(CURRENCY_PARAM, EUR_CUR);
                                        paramsCharge.put(CUSTOMER_PARAM, c.getId());
                                        paramsCharge.put(DESCRIPTION_PARAM, descripcion);
                                        paramsCharge.put(OFF_SESSION_PARAM, true);
                                        paramsCharge.put(CONFIRM_PARAM, true);
                                        // paramsCharge.put("setup_future_usage", SetupFutureUsage.OFF_SESSION);

                                        paymentIntent = PaymentIntent.create(paramsCharge);
                                        charge = getChargeFromPaymentIntent(paymentIntent);
                                        charge.setId("P " + String.valueOf(cartera.getId()));

                                        if (!SUCCEEDED_STATUS.equalsIgnoreCase(charge.getStatus())) {
                                            codError = Integer.valueOf(charge.getFailureCode());
                                            desError = charge.getFailureMessage();
                                        } else {
                                            // if (tx.getStatus() == Transaction.Status.CLOSED) {
                                            codError = null;
                                            desError = "";
                                            pago = new CollectionsCODTO();
                                            pago.setCodIntroCartera(cartera.getId());
                                            pago.setImporte(cartera.getImpDebe());
                                            pago.setCodRemesa(remesa.getId());
                                            pago.setCodCliente(cartera.getCodCliente());
                                            pago.setCodProceso(CodigoProcesoPagoEnum.STRIPE.getId());

                                            pago.setCodFormaPago(cartera.getIndFormapago());
                                            pago.setTxtFormaPago(cartera.getTxtNumformatopago());
                                            if (cartera.getFactura() != null) {
                                                pago.setNumfactinterno(cartera.getFactura().getId());
                                                pago.setNumFact(cartera.getFactura().getNumFactura());
                                            }
                                            pago.setCodtipdocum(cartera.getTipDocum() != null ? cartera.getTipDocum().intValue() : null);
                                            pago.setFecCargo(new Date());
                                            pago.setFecIntro(new Date());
                                            pago.setRealizaPago(3);
                                            pago.setTxtObservaciones(STRIPE + " " + charge.getId());
                                            pago.setCheckBloqueaoCliente(false);
                                            codIntro = collectionCOBusiness.vfnPagos(pago);
                                            pago = null;
                                        }
                                        // else {
                                        // codError = 1;
                                        // desError = "No se puedo realizar el pago";
                                        // }

                                    }
                                } else {
                                    codError = 2;
                                    desError = "El cliente no tiene ninguna forma de pago con tarjeta";
                                }
                            }
                        } else {
                            codError = 1;
                            desError = "El cliente no existe en Stripe";
                        }

                    } catch (Exception ex) {
                        logger.error(ex.getMessage(), ex);
                        codError = 1;
                        desError = ex.getMessage();
                    }

                    // write status line:
                    sbuild = new StringBuilder();
                    sbuild.append(codError != null ? "Error" : "OK").append(SEMICOLON).append(codError != null ? String.valueOf(codError) : "")
                            .append(SEMICOLON).append(DQUOTE).append(desError).append(DQUOTE).append(SEMICOLON)

                            .append(codIntro != null ? codIntro : -1).append(SEMICOLON)

                            .append(cartera.getFactura().getNumFactura()).append(SEMICOLON)

                            .append(formatoFechaEnRemesa.format(cartera.getFecGeneracion())).append(SEMICOLON)

                            .append(StringUtils.replace(df.format(cartera.getImpDebe()), COMMA, FULL_STOP)).append(SEMICOLON)
                            .append(StringUtils.replace(df.format(cartera.getImpDebe() * cargo), COMMA, FULL_STOP)).append(SEMICOLON)

                            .append(cartera.getCodCliente()).append(SEMICOLON).append(DQUOTE).append(cliente.getName()).append(DQUOTE)
                            .append(SEMICOLON)

                            .append(c != null ? c.getId() : "-").append(SEMICOLON) //
                            .append(chargeIsNotNull(charge) ? charge.getSource().getId() : "-").append(SEMICOLON) //

                            .append(charge != null ? charge.getId() : "").append(SEMICOLON) //
                            .append(charge != null ? charge.getStatus() : "").append(SEMICOLON);
                    c = null;
                    codError = null;
                    desError = "";
                    cartera = null;
                    cliente = null;
                    codIntro = null;
                    charge = null;
                    paymentIntent = null;
                    writer.write(sbuild.toString());
                    writer.newLine();
                }

            }

        } catch (

        Exception ex) {
            logger.info("GENDEBITO-GB Se han producido errores");
            logger.error(ex.getMessage(), ex);

            if (remesasFiles != null && !remesasFiles.isEmpty()) {
                for (Path p : remesasFiles) {
                    try {
                        if (Files.exists(p, LinkOption.NOFOLLOW_LINKS)) {
                            logger.error("Se borra fichero por errore en remesa: [" + p.toString() + "]");
                            Files.delete(p);
                        }
                    } catch (IOException e) {
                        logger.error(e.getMessage(), e);
                    }
                }
            }
            remesasFiles = null;
            throw new BusinessException(ex.getMessage(), ex);
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }
        logger.info("GENDEBITO-GB Finalizado");
        logger.info("GENDEBITO-GB TIEMPO TOTAL (s): " + String.valueOf((double) (System.currentTimeMillis() - time) / 1000));

        if (!StringUtils.isBlank(this.correoNotificacion)) {
            Map<String, String> mapMail = new HashMap<String, String>();
            List<String> mails = new ArrayList<>();
            for (String em : StringUtils.split(StringUtils.replace(correoNotificacion, COMMA, SEMICOLON), SEMICOLON)) {
                mails.add(em);
            }
            mapMail.put("resumen", UtilsMessagesEnum.instance.getMessage("es.gossan.gosbilling.proceso.impresion.email.resumen.success")
                    + "<br/> Fichero: " + fileName);
            mapMail.put("proceso", "GOSBILLING COBROS STRIPE");
            try {
                mailBusiness.sendMail("es/gossan/gosbilling/mail/notificacion_cliente.vm", "Proceso Stripe Finalizado", mails, mapMail,
                        (AttachementDTO[]) null);
            } catch (MailBusinessException e) {
                logger.error(e.getMessage(), e);
            }
        }

    }

    private boolean chargeIsNotNull(Charge charge) {
        return charge != null && charge.getSource() != null && charge.getSource().getId() != null;
    }

    private Charge getChargeFromPaymentIntent(PaymentIntent paymentIntent) {
        Charge charge = null;
        if (paymentIntent != null && paymentIntent.getCharges() != null && paymentIntent.getCharges().getData() != null
                && !paymentIntent.getCharges().getData().isEmpty()) {
            charge = paymentIntent.getCharges().getData().get(0);
        }
        return charge;
    }

    @Override
    public void setSimular(boolean simular) {
        this.simular = simular;
    }

    @Override
    public void setNombreFichero(String fichero) {
        this.nombreFichero = fichero;
    }

    @Override
    public void setFechaCobro(Date fecCobro) {
    }

    @Override
    public void setIdFormaPago(Long idFormaPago) {
        this.formaPago = idFormaPago;
    }

    @Override
    public void setFormaCobro(Long codFormaCobro) {
    }

    @Override
    public void setRemesaExpress(boolean remesaExpress) {
        this.remesaExpress = remesaExpress;
    }

    @Override
    public void setUsername(String username) {
        this.username = username;
    }

    public ICarteraCOBusiness getCarteraCOBusiness() {
        return carteraCOBusiness;
    }

    public IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public ICollectionCOBusiness getCollectionCOBusiness() {
        return collectionCOBusiness;
    }

    public IMailBusiness getMailBusiness() {
        return mailBusiness;
    }

    public IRemesaCOBusiness getRemesaCOBusiness() {
        return remesaCOBusiness;
    }

    public void setCarteraCOBusiness(ICarteraCOBusiness carteraCOBusiness) {
        this.carteraCOBusiness = carteraCOBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setCollectionCOBusiness(ICollectionCOBusiness collectionCOBusiness) {
        this.collectionCOBusiness = collectionCOBusiness;
    }

    public void setMailBusiness(IMailBusiness mailBusiness) {
        this.mailBusiness = mailBusiness;
    }

    public void setRemesaCOBusiness(IRemesaCOBusiness remesaCOBusiness) {
        this.remesaCOBusiness = remesaCOBusiness;
    }

    public void setCorreoNotificacion(String correoNotificacion) {
        this.correoNotificacion = correoNotificacion;
    }

}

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

import com.paymill.context.PaymillContext;
import com.paymill.models.Client;
import com.paymill.models.Payment;
import com.paymill.models.Payment.Type;
import com.paymill.models.PaymillList;
import com.paymill.models.Transaction;
import com.paymill.services.ClientService;
import com.paymill.services.TransactionService;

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

public class GenDebitoPaymillBusiness implements IGenDebitoBusiness {

    private static final Logger logger = Logger.getLogger(GenDebitoPaymillBusiness.class);

    private ICarteraCOBusiness carteraCOBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private IParamGSBusiness paramGSBusiness;
    private ICollectionCOBusiness collectionCOBusiness;
    private IMailBusiness mailBusiness;
    private IRemesaCOBusiness remesaCOBusiness;

    private String tokenId;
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

            p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CO_PAYMILL);
            if (p != null)
                tokenId = p.getValor();

            p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CO_PAYMILL_CARGO);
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
                    .remesaPaymill(new CarteraCODTO().setIndFormapagoObject(formaPago).setIndRemesaExtraObject(remesaExpress ? 1 : null));

            if (listadoCobros != null && !listadoCobros.isEmpty()) {

                fileName = ((simular) ? "SIM_" : "") + "PM" + formatoFechaLarga.format(new Date()) + nombreFichero + ".csv";
                Path path = Paths.get(directorioBase + System.getProperty("file.separator") + fileName);

                writer = new BufferedWriter(new FileWriter(path.toFile()));

                StringBuilder sbuild = null;
                Integer codIntro = null;
                Integer codError = null;
                String desError = "";
                ClienteCCDTO cliente = null;
                CollectionsCODTO pago = null;
                RemesaCODTO remesa = null;

                PaymillContext paymillContext = new PaymillContext(tokenId);
                ClientService clientService = paymillContext.getClientService();
                TransactionService ts = paymillContext.getTransactionService();
                paymillContext = null;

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
                        "Estado;Codigo Error;Desc. Error;Referencia;NFactura;Fecha Generacion;Importe;Importe Con Recargo;Codigo Cliente;Nombre Cliente;Paymill ID;Paymill Forma Pago;Id Transaccion;Estado Transaccion;");
                writer.newLine();

                Payment card = null;
                Client c = null;
                Transaction tx = null;
                PaymillList<Client> clients = null;
                List<Client> clist = null;
                String descripcion = "";
                for (CarteraCODTO cartera : listadoCobros) {

                    try {
                        cliente = clienteCCBusiness.obtenerClienteMail(new ClienteCCDTO(cartera.getCodCliente()));

                        clients = clientService.list(Client.createFilter().byEmail(cliente.getTxtEmail()), Client.createOrder().asc());
                        clist = null;
                        if (clients != null && clients.getDataCount() == 1) {
                            clist = clients.getData();
                            if (clist != null && !clist.isEmpty()) {
                                c = clist.get(0);
                                // recuperamos la forma de pago

                                if (c.getPayments() != null && !c.getPayments().isEmpty()) {
                                    for (Payment p : c.getPayments()) {
                                        if (p.getType() == Type.CREDITCARD) {
                                            card = p;
                                            break;
                                        }
                                    }
                                }

                                if (formaPago != null) {
                                    if (!simular) {

                                        descripcion = "";
                                        if (cartera.getFactura() != null && !StringUtils.isEmpty(cartera.getFactura().getNumFactura())) {
                                            descripcion = "NF " + cartera.getFactura().getNumFactura() + " - ";
                                        }
                                        descripcion += String.valueOf(cartera.getId());
                                        tx = ts.createWithPaymentAndClient(card, c, (int) Math.round(cartera.getImpDebe() * cargo * 100), "EUR",
                                                descripcion);
                                        // tx = new Transaction();
                                        // tx.setId("P " + String.valueOf(cartera.getId()));
                                        // tx.setResponseCode(20000);
                                        // tx.setStatus(Transaction.Status.CLOSED);

                                        if (!tx.isSuccessful()) {
                                            codError = tx.getResponseCode();
                                            desError = tx.getResponseCodeDetail();
                                        } else {
                                            if (tx.getStatus() == Transaction.Status.CLOSED) {
                                                codError = null;
                                                desError = "";
                                                pago = new CollectionsCODTO();
                                                pago.setCodIntroCartera(cartera.getId());
                                                pago.setImporte(cartera.getImpDebe());
                                                pago.setCodRemesa(remesa.getId());
                                                pago.setCodCliente(cartera.getCodCliente());
                                                pago.setCodProceso(CodigoProcesoPagoEnum.PAYMILL.getId());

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
                                                pago.setTxtObservaciones("PAYMILL " + tx.getId());
                                                pago.setUser("GOSSAN");
                                                codIntro = collectionCOBusiness.vfnPagos(pago, false);
                                                pago = null;
                                            } else {
                                                codError = 1;
                                                desError = "No se puedo realizar el pago";
                                            }

                                        }
                                    }
                                } else {
                                    codError = 2;
                                    desError = "El cliente no tiene ninguna forma de pago con tarjeta";
                                }
                            }
                        } else {
                            codError = 1;
                            desError = "El cliente no existe en Paymill";
                        }

                    } catch (Exception ex) {
                        logger.error(ex.getMessage(), ex);
                        codError = 1;
                        desError = ex.getMessage();
                    }

                    // write status line:
                    sbuild = new StringBuilder();
                    // writer.write("Estado;Codigo Error;Desc. Error;Referencia;NFactura;Importe;Codigo Cliente;Nombre Cliente;");
                    sbuild.append(codError != null ? "Error" : "OK").append(";").append(codError != null ? String.valueOf(codError) : "").append(";")
                            .append(desError).append(";")

                            .append(codIntro != null ? codIntro : -1).append(";")

                            .append(cartera.getFactura().getNumFactura()).append(";")

                            .append(formatoFechaEnRemesa.format(cartera.getFecGeneracion())).append(";")

                            .append(StringUtils.replace(df.format(cartera.getImpDebe()), ",", ".")).append(";")
                            .append(StringUtils.replace(df.format(cartera.getImpDebe() * cargo), ",", ".")).append(";")

                            .append(cartera.getCodCliente()).append(";\"").append(cliente.getName()).append("\";")

                            .append(c != null ? c.getId() : "-").append(";").append(card != null ? card.getId() : "-").append(";")

                            .append(tx != null ? tx.getId() : "").append(";").append(tx != null ? tx.getStatus().name() : "").append(";");
                    c = null;
                    card = null;
                    codError = null;
                    desError = "";
                    cartera = null;
                    cliente = null;
                    codIntro = null;
                    tx = null;
                    writer.write(sbuild.toString());
                    writer.newLine();
                }

            }

        } catch (Exception ex) {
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
            for (String em : StringUtils.split(StringUtils.replace(correoNotificacion, ",", ";"), ";")) {
                mails.add(em);
            }
            mapMail.put("resumen", UtilsMessagesEnum.instance.getMessage("es.gossan.gosbilling.proceso.impresion.email.resumen.success")
                    + "<br/> Fichero: " + fileName);
            mapMail.put("proceso", "GOSBILLING COBROS PAYMILL");
            try {
                mailBusiness.sendMail("es/gossan/gosbilling/mail/notificacion_cliente.vm", "Proceso Paymill Finalizado", mails, mapMail,
                        (AttachementDTO[]) null);
            } catch (MailBusinessException e) {
                logger.error(e.getMessage(), e);
            }
        }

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

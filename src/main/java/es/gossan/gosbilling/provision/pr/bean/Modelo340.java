package es.gossan.gosbilling.provision.pr.bean;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;
import org.primefaces.model.file.UploadedFile;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.WrapperDTO;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.primefaces.util.GossanUploadedFile;
import es.gossan.core.primefaces.util.InputStreamSerializableSupplier;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.bean.TipoIdentificacionEnum;
import es.gossan.gosbilling.facturas.bi.bean.TipoDocumentoEnum;
import es.gossan.gosbilling.facturas.bi.business.IFacturaBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IFacturaConceptoBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.FacturaConceptoBIDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.provision.pr.business.ILibro340PRBusiness;
import es.gossan.gosbilling.provision.pr.dto.Libro340PRDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.model.SelectItem;

/**
 * @deprecated La entrada en vigor del Suministro Inmediato de Información del IVA (SII) ha dejado obsoleto el modelo 340. Esto se debe a que los
 *             sujetos obligados a llevar los libros registros del IVA a través de la Sede Electrónica de la AEAT quedan exonerados de la obligación
 *             de presentar los modelos 340, 347 y 390, no quedando en la actualidad ningún colectivo que deba presentar el modelo 340 sin estar
 *             obligado a aplicar el SII.<br>
 *             A principios de 2024 se empezó a informar a los clientes que la funcionalidad está obsoleta y que se eliminará a partir de 2025.<br>
 *             A partir del 2026 se puede borrar la funcionalidad si durante este tiempo ningún cliente la reclama.
 */
@Deprecated
public class Modelo340 extends BasicBean {

    private static final String M340_RECIBIDOS = "/recibidos/";
    private static final String M340_GENERADOS = "/generados/";

    /**
     * serial uid
     */
    private static final long serialVersionUID = 6866689815122935261L;

    private static final Logger logger = Logger.getLogger(Modelo340.class);

    private IParamGSBusiness paramGSBusiness;
    private IFacturaBIBusiness facturaBIBusiness;
    private ILibro340PRBusiness libro340PRBusiness;
    private IFacturaConceptoBIBusiness facturaConceptoBIBusiness;

    private List<SelectItem> tiposSoportes;
    private List<SelectItem> tiposDeclaraciones; // N Normal, C Complementaria, S Sustitutiva
    private List<SelectItem> periodos;

    private Long selectedDcl;
    private List<SelectItem> referencias;
    private Libro340PRDTO declaracionAnterior;
    private Map<Long, Libro340PRDTO> mapDecl = null;

    private int ejercicio;
    private String periodo;
    private String tipoSoporte;
    private String tipoDeclaracion;

    private String codigoAutoLiquidacion;
    private String declaranteNIF;
    private String declaranteNombre;
    private String telefonoContacto;
    private String personaContacto;
    private boolean simulacion = true;

    private String pathFiles;
    private UploadedFile importFile;
    private StreamedContent file;

    private final DecimalFormat df = new DecimalFormat("#0.00");
    private final DecimalFormat formatoImpuesto = new DecimalFormat("000.00");
    private final SimpleDateFormat sdatef = new SimpleDateFormat("yyyyMMdd");

    @Override
    public void init() {
        tipoDeclaracion = "N";
        tipoSoporte = "T";

        tiposDeclaraciones = new ArrayList<>();
        tiposDeclaraciones
                .add(new SelectItem("N", UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_MODELO340_TIPO_DECLARACION_NORMAL)));
        tiposDeclaraciones
                .add(new SelectItem("C", UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_MODELO340_TIPO_DECLARACION_COMPLE)));
        tiposDeclaraciones
                .add(new SelectItem("S", UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_MODELO340_TIPO_DECLARACION_SUSTIT)));

        tiposSoportes = new ArrayList<>();
        tiposSoportes.add(new SelectItem("C", UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_MODELO340_TIPO_SOPORTE_DVD)));
        tiposSoportes
                .add(new SelectItem("T", UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_MODELO340_TIPO_SOPORTE_TELEMATICA)));

        periodos = new ArrayList<>();
        periodos.add(new SelectItem("01", UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_MODELO340_PERIODO_ENE)));
        periodos.add(new SelectItem("02", UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_MODELO340_PERIODO_FEB)));
        periodos.add(new SelectItem("03", UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_MODELO340_PERIODO_MAR)));
        periodos.add(new SelectItem("04", UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_MODELO340_PERIODO_ABR)));
        periodos.add(new SelectItem("05", UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_MODELO340_PERIODO_MAY)));
        periodos.add(new SelectItem("06", UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_MODELO340_PERIODO_JUN)));
        periodos.add(new SelectItem("07", UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_MODELO340_PERIODO_JUL)));
        periodos.add(new SelectItem("08", UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_MODELO340_PERIODO_AGO)));
        periodos.add(new SelectItem("09", UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_MODELO340_PERIODO_SEP)));
        periodos.add(new SelectItem("10", UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_MODELO340_PERIODO_OCT)));
        periodos.add(new SelectItem("11", UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_MODELO340_PERIODO_NOV)));
        periodos.add(new SelectItem("12", UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_MODELO340_PERIODO_DIC)));
        // el api de gregorian calendar nos da el mes 0 a 11 y queremos mostrar el anterior luego no tenmos que hacer nada salvo que sea enero que hay
        // que pasar a dic.
        GregorianCalendar gc = new GregorianCalendar();
        int mes = gc.get(GregorianCalendar.MONTH);
        if (mes == 0)
            mes = 12;
        periodo = new DecimalFormat("00").format(mes);

        gc.add(GregorianCalendar.MONTH, -1);
        ejercicio = gc.get(GregorianCalendar.YEAR);
        gc = null;

        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.M340_NOMBRE_DECLARANTE);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                declaranteNombre = StringUtils.trim(param.getValor());
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.M340_NIF_DECLARANTE);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                declaranteNIF = StringUtils.trim(param.getValor());
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.M340_PERSONA_CONTACTO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                personaContacto = StringUtils.trim(param.getValor());
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.M340_TELEFONO_CONTACTO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                telefonoContacto = StringUtils.trim(param.getValor());
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.M340_CODIGO_AUTO_LIQUIDACION);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                codigoAutoLiquidacion = StringUtils.trim(param.getValor());
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.M340_PATH_FILES);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                pathFiles = StringUtils.trim(param.getValor());
            }

            selectedDcl = null;
            declaracionAnterior = null;
            referencias = null;

        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }
    }

    public void loadOtherDcl() {
        if (referencias == null) {
            try {
                List<Libro340PRDTO> llist = libro340PRBusiness.find(new Libro340PRDTO());
                referencias = UtilsEnum.instance.parser2SelectItem(llist);
                mapDecl = UtilsEnum.instance.list2Map(llist);
                llist = null;
            } catch (BusinessException | RuleException e) {
                logger.error(e.getMessage(), e);
            }
        }
    }

    public void handleFileUpload(FileUploadEvent event) {
        try {
            if (importFile != null)
                importFile.delete();

            importFile = new GossanUploadedFile(event.getFile());
        } catch (Exception e) {
            setFacesMessageManagerException(e, logger);
        }
    }

    public void doAction() {

        file = null;
        StringBuilder writeBuilder = new StringBuilder();
        StringBuilder fileBuilder = null;

        int numRegistros = 0; // numero de registros
        double baseImponilbe = 0d; // impote total de la base imponible
        double cuotaImpuesto = 0d; // importe total de la cuota del impuesto
        double importeTotal = 0d; // importe total de las facturas

        if (importFile != null) {
            String line = null;
            BufferedReader reader = null;

            try {
                reader = new BufferedReader(new InputStreamReader(importFile.getInputStream(), "ISO-8859-1"));
                line = reader.readLine();
                if (!String.valueOf(ejercicio).equals(StringUtils.substring(line, 4, 8)) && !periodo.equals(StringUtils.substring(line, 135, 137))) {
                    throw new RuleException("El ejercicio y/o periodo no coinciden con el indicado en el fichero");
                } else {
                    fileBuilder = new StringBuilder();
                    numRegistros = Integer.parseInt(StringUtils.trim(StringUtils.substring(line, 137, 146)));

                    baseImponilbe = Double.parseDouble(
                            StringUtils.trim(StringUtils.substring(line, 147, 162)) + "." + StringUtils.trim(StringUtils.substring(line, 162, 164)));
                    if ("N".equalsIgnoreCase(StringUtils.substring(line, 146, 147))) {
                        baseImponilbe *= -1;
                    }

                    cuotaImpuesto = Double.parseDouble(
                            StringUtils.trim(StringUtils.substring(line, 165, 180)) + "." + StringUtils.trim(StringUtils.substring(line, 180, 182)));
                    if ("N".equalsIgnoreCase(StringUtils.substring(line, 164, 165))) {
                        cuotaImpuesto *= -1;
                    }

                    importeTotal = Double.parseDouble(
                            StringUtils.trim(StringUtils.substring(line, 183, 198)) + "." + StringUtils.trim(StringUtils.substring(line, 198, 200)));
                    if ("N".equalsIgnoreCase(StringUtils.substring(line, 182, 183))) {
                        importeTotal *= -1;
                    }

                    int size = 0;
                    while ((line = reader.readLine()) != null) {
                        fileBuilder.append("\n").append(line);
                        size = line.length();
                        if (size < 500) {
                            fileBuilder.append(escribeAlfaNum("", 500 - size));
                        }
                    }
                }
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            } finally {
                if (reader != null)
                    try {
                        reader.close();
                    } catch (IOException e) {
                        logger.error(e.getMessage(), e);
                    }
            }

        }

        declaracionAnterior = null;
        if ("S".equalsIgnoreCase(tipoDeclaracion)) {
            if (mapDecl.containsKey(selectedDcl)) {
                declaracionAnterior = mapDecl.get(selectedDcl);
            }
        }
        FacturaBIDTO filtro = new FacturaBIDTO();
        GregorianCalendar gc = new GregorianCalendar();
        gc.set(GregorianCalendar.YEAR, ejercicio);
        int iperiodo = Integer.parseInt(periodo) - 1;
        switch (iperiodo) {
            case 2:
            case 5:
            case 8:
            case 11:
                gc.set(GregorianCalendar.MONTH, iperiodo - 2);
                break;
            default:
                gc.set(GregorianCalendar.MONTH, iperiodo);
                break;
        }
        gc.set(GregorianCalendar.DAY_OF_MONTH, 1);
        gc.set(GregorianCalendar.HOUR_OF_DAY, 0);
        gc.set(GregorianCalendar.MINUTE, 0);
        gc.set(GregorianCalendar.SECOND, 0);
        gc.set(GregorianCalendar.MILLISECOND, 0);
        filtro.setFecEmisionDesde(gc.getTime());
        // ultimo del mes
        gc.set(GregorianCalendar.MONTH, iperiodo);
        gc.add(GregorianCalendar.MONTH, 1);
        gc.add(GregorianCalendar.DAY_OF_YEAR, -1);
        filtro.setFecEmisionHasta(gc.getTime());
        gc = null;

        try {
            List<FacturaBIDTO> facturas = facturaBIBusiness.facturasFormatoM340(filtro);
            List<WrapperDTO<FacturaConceptoBIDTO, List<FacturaConceptoBIDTO>>> impuestos = null;

            if (facturas != null && !facturas.isEmpty()) {
                double sum = 0d;
                int frozenReg = numRegistros;
                for (FacturaBIDTO fact : facturas) {
                    // impuestos = facturaBIBusiness.obtenerImpuestosDeCargo(fact);
                    if (impuestos != null && !impuestos.isEmpty()) {
                        if (impuestos.size() == 1) {
                            numRegistros++;
                            frozenReg++;

                            if (TipoDocumentoEnum.ABONO.getId() == fact.getTipDocum().longValue() && fact.getNumFactref() != null) {
                                baseImponilbe -= fact.getTotNeto();
                                cuotaImpuesto -= fact.getAcumIva();
                                importeTotal -= fact.getTotFactura();
                                FacturaBIDTO ftemp = facturaBIBusiness.findHeader(new FacturaBIDTO(fact.getNumFactref()));
                                if (ftemp != null)
                                    fact.setNumFacturaRetificada(ftemp.getNumFactura());
                            } else {
                                baseImponilbe += fact.getTotNeto();
                                cuotaImpuesto += fact.getAcumIva();
                                importeTotal += fact.getTotFactura();
                            }
                            writeBuilder.append("\n")
                                    .append(escribeLinea(fact, (TipoDocumentoEnum.ABONO.getId() == fact.getTipDocum().longValue()) ? "D" : "",
                                            impuestos.get(0).getDto().getPrcImpuesto(), String.valueOf(frozenReg)));
                        } else {
                            frozenReg++;
                            for (WrapperDTO<FacturaConceptoBIDTO, List<FacturaConceptoBIDTO>> imp : impuestos) {
                                numRegistros++;

                                fact.setAcumIva(imp.getDto().getImpFacturable());
                                sum = 0d;
                                for (FacturaConceptoBIDTO c : imp.getValue()) {
                                    sum += c.getImpFacturable();
                                }
                                fact.setTotNeto(sum);
                                fact.setTotFactura(sum + fact.getAcumIva());

                                writeBuilder.append("\n").append(escribeLinea(fact, "C", imp.getDto().getPrcImpuesto(), String.valueOf(frozenReg)));

                                baseImponilbe += fact.getTotNeto();
                                cuotaImpuesto += fact.getAcumIva();
                                importeTotal += fact.getTotFactura();
                            }
                        }
                    }

                }

                Integer sec = libro340PRBusiness.consultaSecuencia(new Libro340PRDTO(ejercicio, Integer.parseInt(periodo)));
                if (sec == null)
                    sec = 1;
                // fichero
                if (fileBuilder != null)
                    writeBuilder.append(fileBuilder);
                // Cabecera resumen fichero
                writeBuilder.insert(0, escribeCabecera(sec, numRegistros, baseImponilbe, cuotaImpuesto, importeTotal));
                byte[] wr = writeBuilder.toString().getBytes("ISO-8859-1");
                writeBuilder = null;

                if (!simulacion) {
                    persistir(new ByteArrayInputStream(wr), sec);
                    facturaBIBusiness.actualizarFacturasFormatoM340(filtro);
                }

                file = DefaultStreamedContent.builder().name("M340_" + ejercicio + periodo + ".TXT").contentType("text/plain")
                        .stream(new InputStreamSerializableSupplier(wr)).contentEncoding("ISO-8859-1").build();
            } else {
                // no hay facturas en gossan
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage("es.gossan.core.generic.search.sinDatos")));
            }
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (Exception e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }

    }

    public StreamedContent getFile() {
        if (file != null) {
            try {
                file.getStream().reset();
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }
        }
        return file;
    }

    private String escribeCabecera(int secuencia, int numRegistros, double baseImponible, double cuotaImpuesto, double importeTotal) {
        StringBuilder sbuild = new StringBuilder("1340");
        // ejercicio
        sbuild.append(ejercicio);
        // declarante
        sbuild.append(escribeAlfaNum(declaranteNIF, 9)).append(escribeAlfaNum(declaranteNombre, 40));
        // soporte
        sbuild.append(tipoSoporte);
        // persona concatcto
        sbuild.append(escribeAlfaNum(telefonoContacto, 9)).append(escribeAlfaNum(personaContacto, 40));
        // numdeclaración
        sbuild.append("340").append(ejercicio).append(periodo).append(escribeNum(String.valueOf(secuencia), 4));

        switch (tipoDeclaracion) {
            case "C":
                sbuild.append("C 340");
                sbuild.append(String.valueOf(declaracionAnterior.getEjercicio()));
                sbuild.append(escribeNum(String.valueOf(declaracionAnterior.getPeriodo()), 2));
                sbuild.append(escribeNum(String.valueOf(declaracionAnterior.getSecuencial()), 4));
                break;

            case "S":
                sbuild.append(" S340");
                sbuild.append(String.valueOf(declaracionAnterior.getEjercicio()));
                sbuild.append(escribeNum(String.valueOf(declaracionAnterior.getPeriodo()), 2));
                sbuild.append(escribeNum(String.valueOf(declaracionAnterior.getSecuencial()), 4));
                break;
            default:
                sbuild.append(escribeAlfaNum("", 2));
                sbuild.append(escribeNum("", 13));
        }

        // periodo
        sbuild.append(periodo);

        // numero de registros
        sbuild.append(escribeNum(String.valueOf(numRegistros), 9));

        // importes
        sbuild.append(escribeNum(baseImponible, 15)).append(escribeNum(cuotaImpuesto, 15)).append(escribeNum(importeTotal, 15));

        // vacio
        sbuild.append(escribeAlfaNum("", 199));

        // Autoliq
        sbuild.append(escribeAlfaNum(codigoAutoLiquidacion, 16));

        // vacio
        sbuild.append(escribeAlfaNum("", 85));

        return sbuild.toString();
    }

    private String escribeLinea(FacturaBIDTO factura, String tipoOpercion, double impuesto, String numRegistro) {
        StringBuilder sbuild = new StringBuilder("2340");
        // ejercicio
        sbuild.append(ejercicio);
        // declarante
        sbuild.append(escribeAlfaNum(declaranteNIF, 9));

        // nif declarado
        switch (TipoIdentificacionEnum.inverse(factura.getClienteDTO().getTipoIdentificador().getId().longValue())) {
            case NIF:
            case DNI:
            case CIF:
            case NIE:
            case DNI_SIN_VALIDAR:
                sbuild.append(escribeAlfaNum(factura.getClienteDTO().getTxtIndfiscal(), 9));
                break;
            default:
                sbuild.append(escribeAlfaNum("", 9));
        }

        // representante legal
        sbuild.append(escribeAlfaNum("", 9));

        // nombre declarante
        sbuild.append(escribeAlfaNum(factura.getClienteDTO().getNameReverse(), 40));

        // CÓDIGO PAÍS
        sbuild.append(escribeAlfaNum(factura.getLocalidad().getPaisGEDTO().getCodIso(), 2));

        // CLAVE + NÚMERO DE IDENTIFICACIÓN EN EL PAIS DE RESIDENCIA
        switch (TipoIdentificacionEnum.inverse(factura.getClienteDTO().getTipoIdentificador().getId().longValue())) {
            case NIF:
            case DNI:
            case CIF:
            case NIE:
                sbuild.append(escribeNum("1", 1));
                sbuild.append(escribeAlfaNum("", 20));
                break;
            case PASAPORTE:
                sbuild.append(escribeNum("3", 1));
                sbuild.append(escribeAlfaNum(factura.getClienteDTO().getTxtIndfiscal(), 20));
                break;
            default:
                sbuild.append(escribeNum("6", 1));
                sbuild.append(escribeAlfaNum(factura.getClienteDTO().getTxtIndfiscal(), 20));
                break;
        }

        // CLAVE TIPO LIBRO
        sbuild.append("E");

        // CLAVE DE OPERACION
        sbuild.append(escribeAlfaNum(tipoOpercion, 1));

        // FECHA EXPEDICION
        sbuild.append(sdatef.format(factura.getFecEmision()));

        // FECHA OPERACION
        sbuild.append(sdatef.format(factura.getFecEmision()));

        // TIPO IMPOSITIVO
        sbuild.append(StringUtils.replace(StringUtils.replace(formatoImpuesto.format(impuesto), ",", ""), ".", ""));

        // BASE
        sbuild.append(escribeNum(
                (factura.getTotFactura() - factura.getAcumIva()) * (factura.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId() ? -1 : 1)));

        // IMPUESTO
        sbuild.append(escribeNum(factura.getAcumIva() * (factura.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId() ? -1 : 1)));

        // IMPORTE
        sbuild.append(escribeNum(factura.getTotFactura() * (factura.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId() ? -1 : 1)));

        // COSTE
        sbuild.append(escribeNum(factura.getTotFactura() * (factura.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId() ? -1 : 1)));

        // NUMFACTURA
        sbuild.append(escribeAlfaNum(factura.getNumFactura(), 40));

        // NUM REGISTRO
        sbuild.append(escribeAlfaNum(numRegistro, 18));

        // LIBRO FACT EXPEDIDAS

        // NUM FACTURA
        sbuild.append(escribeNum("1", 8));
        // NREGISTRO DESGLOSE
        sbuild.append(escribeNum("1", 2));

        // INTERVALO DE IDENTIFICACIÓN DE LA ACUMULACIÓN
        sbuild.append(escribeAlfaNum("", 80));

        // ID FACTURA RECTIFICADA
        sbuild.append(escribeAlfaNum(factura.getNumFacturaRetificada(), 40));

        // RECARGO
        sbuild.append(escribeNum("", 5));

        // CUOTA RECARGO EQUIV
        sbuild.append(escribeAlfaNum(" ", 1));
        sbuild.append(escribeNum("", 13));

        // SITUACION INMUEBLE
        sbuild.append(escribeNum("", 1));

        // REFERENICA CATASTRAL
        sbuild.append(escribeAlfaNum("", 25));

        // IMPORTE PERCIBIDO EN METÁLICO y resto de campos asta medio de cobro
        sbuild.append(escribeNum("", 55));

        // LIBRE
        sbuild.append(escribeAlfaNum("", 35));

        return sbuild.toString();

    }

    public String escribeAlfaNum(String texto, int size) {
        int length = 0;
        if (texto == null) {
            texto = "";
        } else {
            length = texto.length();
        }
        texto = StringUtils.stripAccents(texto).toUpperCase();
        if (length > size) {
            return texto.substring(0, size);
        } else {
            if (length == size) {
                return texto;
            } else {
                StringBuilder sbuild = new StringBuilder(texto);
                for (int i = length; i < size; i++) {
                    sbuild.append(" ");
                }
                return sbuild.toString();
            }
        }
    }

    public String escribeNum(String num, int size) {
        int length = num.length();
        if (length < size) {
            StringBuilder sbuild = new StringBuilder();
            for (int i = length; i < size; i++)
                sbuild.append("0");
            return sbuild.append(num).toString();
        } else {
            // entendemos que no se produce overflow
            return num;
        }
    }

    private String escribeNum(double num) {
        return escribeNum(num, 11);
    }

    private String escribeNum(double num, int size) {
        StringBuilder sbuild = null;

        if (num < 0) {
            sbuild = new StringBuilder("N");
        } else {
            sbuild = new StringBuilder(" ");
        }
        String[] txtnum = StringUtils.split(StringUtils.replace(df.format(Math.abs(num)), ".", ","), ",");
        return sbuild.append(escribeNum(txtnum[0], size)).append(txtnum[1]).toString();

    }

    private boolean persistir(InputStream generado, int secuencia) throws RuleException, BusinessException {
        FileOutputStream fbackup = null;
        BufferedReader breader = null;
        int dato = 0;
        String nombreCompleto = "";
        String nombreGen = null;
        boolean error = false;

        if (importFile != null) {
            try {
                nombreCompleto = importFile.getFileName();
                File f = new File(pathFiles + M340_RECIBIDOS + nombreCompleto);
                if (f.exists()) {
                    nombreCompleto = new SimpleDateFormat("yyyyMMddhhmmss").format(new Date()) + "_" + importFile.getFileName();
                }
                fbackup = new FileOutputStream(pathFiles + M340_RECIBIDOS + nombreCompleto);
                breader = new BufferedReader(new InputStreamReader(importFile.getInputStream()));

                while ((dato = breader.read()) != -1) {
                    fbackup.write(dato);
                }

            } catch (Exception e) {
                error = true;
                logger.error(e.getMessage(), e);
            } finally {
                if (breader != null) {
                    try {
                        breader.close();
                    } catch (IOException e) {
                        logger.error(e.getMessage(), e);
                    }
                }

                if (fbackup != null) {
                    try {
                        fbackup.close();
                    } catch (IOException e) {
                        logger.error(e.getMessage(), e);
                    }
                }
            }
        }

        if (!error) {
            try {
                nombreGen = new SimpleDateFormat("yyyyMMddhhmmss").format(new Date());
                fbackup = new FileOutputStream(pathFiles + M340_GENERADOS + nombreGen);
                breader = new BufferedReader(new InputStreamReader(generado));

                while ((dato = breader.read()) != -1) {
                    fbackup.write(dato);
                }

            } catch (Exception e) {
                error = true;
                try {
                    Files.deleteIfExists(Paths.get(pathFiles + M340_RECIBIDOS + nombreCompleto));
                } catch (IOException e1) {
                    logger.error(e1.getMessage(), e1);
                }
                nombreCompleto = null;
                logger.error(e.getMessage(), e);
            } finally {
                if (breader != null) {
                    try {
                        breader.close();
                    } catch (IOException e) {
                        logger.error(e.getMessage(), e);
                    }
                }

                if (fbackup != null) {
                    try {
                        fbackup.close();
                    } catch (IOException e) {
                        logger.error(e.getMessage(), e);
                    }
                }
            }

            if (!error) {
                Libro340PRDTO libro = new Libro340PRDTO();
                libro.setEjercicio(ejercicio);
                libro.setPeriodo(Integer.parseInt(periodo));
                libro.setFecha(new Date());
                libro.setFicheroImportado(nombreCompleto);
                libro.setFicheroGenerado(nombreGen);
                libro.setSecuencial(secuencia);

                libro.setUsuario(JSFUtils.instance.getUser().getUsername());
                this.libro340PRBusiness.create(libro);

            }

        }

        return error;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public IFacturaBIBusiness getFacturaBIBusiness() {
        return facturaBIBusiness;
    }

    public void setFacturaBIBusiness(IFacturaBIBusiness facturaBIBusiness) {
        this.facturaBIBusiness = facturaBIBusiness;
    }

    public ILibro340PRBusiness getLibro340PRBusiness() {
        return libro340PRBusiness;
    }

    public void setLibro340PRBusiness(ILibro340PRBusiness libro340prBusiness) {
        libro340PRBusiness = libro340prBusiness;
    }

    public IFacturaConceptoBIBusiness getFacturaConceptoBIBusiness() {
        return facturaConceptoBIBusiness;
    }

    public void setFacturaConceptoBIBusiness(IFacturaConceptoBIBusiness facturaConceptoBIBusiness) {
        this.facturaConceptoBIBusiness = facturaConceptoBIBusiness;
    }

    public List<SelectItem> getTiposSoportes() {
        return tiposSoportes;
    }

    public void setTiposSoportes(List<SelectItem> tiposSoportes) {
        this.tiposSoportes = tiposSoportes;
    }

    public List<SelectItem> getTiposDeclaraciones() {
        return tiposDeclaraciones;
    }

    public void setTiposDeclaraciones(List<SelectItem> tiposDeclaraciones) {
        this.tiposDeclaraciones = tiposDeclaraciones;
    }

    public List<SelectItem> getPeriodos() {
        return periodos;
    }

    public void setPeriodos(List<SelectItem> periodos) {
        this.periodos = periodos;
    }

    public Long getSelectedDcl() {
        return selectedDcl;
    }

    public void setSelectedDcl(Long selectedDcl) {
        this.selectedDcl = selectedDcl;
    }

    public List<SelectItem> getReferencias() {
        return referencias;
    }

    public void setReferencias(List<SelectItem> referencias) {
        this.referencias = referencias;
    }

    public Libro340PRDTO getDeclaracionAnterior() {
        return declaracionAnterior;
    }

    public void setDeclaracionAnterior(Libro340PRDTO declaracionAnterior) {
        this.declaracionAnterior = declaracionAnterior;
    }

    public int getEjercicio() {
        return ejercicio;
    }

    public void setEjercicio(int ejercicio) {
        this.ejercicio = ejercicio;
    }

    public String getPeriodo() {
        return periodo;
    }

    public void setPeriodo(String periodo) {
        this.periodo = periodo;
    }

    public String getTipoSoporte() {
        return tipoSoporte;
    }

    public void setTipoSoporte(String tipoSoporte) {
        this.tipoSoporte = tipoSoporte;
    }

    public String getTipoDeclaracion() {
        return tipoDeclaracion;
    }

    public void setTipoDeclaracion(String tipoDeclaracion) {
        this.tipoDeclaracion = tipoDeclaracion;
    }

    public String getCodigoAutoLiquidacion() {
        return codigoAutoLiquidacion;
    }

    public void setCodigoAutoLiquidacion(String codigoAutoLiquidacion) {
        this.codigoAutoLiquidacion = codigoAutoLiquidacion;
    }

    public String getDeclaranteNIF() {
        return declaranteNIF;
    }

    public void setDeclaranteNIF(String declaranteNIF) {
        this.declaranteNIF = declaranteNIF;
    }

    public String getDeclaranteNombre() {
        return declaranteNombre;
    }

    public void setDeclaranteNombre(String declaranteNombre) {
        this.declaranteNombre = declaranteNombre;
    }

    public String getTelefonoContacto() {
        return telefonoContacto;
    }

    public void setTelefonoContacto(String telefonoContacto) {
        this.telefonoContacto = telefonoContacto;
    }

    public String getPersonaContacto() {
        return personaContacto;
    }

    public void setPersonaContacto(String personaContacto) {
        this.personaContacto = personaContacto;
    }

    public boolean isSimulacion() {
        return simulacion;
    }

    public void setSimulacion(boolean simulacion) {
        this.simulacion = simulacion;
    }

    public UploadedFile getImportFile() {
        return importFile;
    }

    public void setFile(StreamedContent file) {
        this.file = file;
    }

    public DecimalFormat getFormatoImpuesto() {
        return formatoImpuesto;
    }

}

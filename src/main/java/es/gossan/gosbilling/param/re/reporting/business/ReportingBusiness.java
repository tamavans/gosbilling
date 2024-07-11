package es.gossan.gosbilling.param.re.reporting.business;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.model.StreamedContent;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUserDTO;
import es.gossan.core.dto.StreamDTO;
import es.gossan.core.jsf.file.GosStreamedContent;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.user.bean.DomainDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.cajas.co.business.ICajasCOBusiness;
import es.gossan.gosbilling.cajas.co.dto.CajasCODTO;
import es.gossan.gosbilling.co.business.IFormaPagoCOBusiness;
import es.gossan.gosbilling.co.dto.FormaPagoCODTO;
import es.gossan.gosbilling.direccion.ge.business.ILocalidadGEBusiness;
import es.gossan.gosbilling.direccion.ge.business.IProvinciaGEBusiness;
import es.gossan.gosbilling.direccion.ge.dto.LocalidadGEDTO;
import es.gossan.gosbilling.direccion.ge.dto.ProvinciaGEDTO;
import es.gossan.gosbilling.facturas.bi.business.IPeriodosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.PeriodosBIDTO;
import es.gossan.gosbilling.ge.business.ITecnologiaGEBusiness;
import es.gossan.gosbilling.ge.dto.TecnologiaGEDTO;
import es.gossan.gosbilling.integration.external.business.IExternalFunctionsBusiness;
import es.gossan.gosbilling.param.cc.business.ICATClienteBusiness;
import es.gossan.gosbilling.param.cc.business.IGRPImpresionBusiness;
import es.gossan.gosbilling.param.cc.dto.CATClienteDTO;
import es.gossan.gosbilling.param.cc.dto.GRPImpresionDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.param.re.business.IInformesREBusiness;
import es.gossan.gosbilling.param.re.dto.InformesREDTO;
import es.gossan.gosbilling.param.re.reporting.dto.FieldItemDTO;
import es.gossan.gosbilling.param.re.reporting.dto.LogReportDTO;
import es.gossan.gosbilling.param.re.reporting.dto.ReportingDTO;
import es.gossan.gosbilling.param.re.reporting.parser.FieldTypeParser;
import es.gossan.gosbilling.param.re.reporting.parser.IReportingParser;
import es.gossan.gosbilling.param.re.reporting.parser.LockReport;
import es.gossan.gosbilling.param.re.reporting.parser.ReportingException;
import es.gossan.gosbilling.param.re.reporting.parser.ReportingParserFacade;
import es.gossan.gosbilling.param.re.reporting.parser.TipoLogReportingEnum;
import es.gossan.gosbilling.param.re.reporting.parser.TipoReportingEnum;
import es.gossan.gosbilling.tarificacion.ra.business.IPlanTarifRABusiness;
import es.gossan.gosbilling.tarificacion.ra.dto.PlanTarifRADTO;
import jakarta.faces.model.SelectItem;

public class ReportingBusiness implements IReportingBusiness, Serializable {

    public static final String PARAMETRO_DOMINIO = "DOMINIOS";
    private static final long serialVersionUID = -5318110948360688212L;
    private static final Logger logger = Logger.getLogger(ReportingBusiness.class);

    private IParamGSBusiness paramGSBusiness;
    private IPeriodosBIBusiness periodosBIBusiness;
    private ILogReportingBusiness logReportingBusiness;
    private DataSourceTransactionManager dsManager;
    private IInformesREBusiness informesREBusiness;
    private ICATClienteBusiness catClienteBusiness;
    private IFormaPagoCOBusiness formaPagoCOBusiness;
    private IGRPImpresionBusiness grpImpresionBusiness;
    private ICajasCOBusiness cajasCOBusiness;
    private ILocalidadGEBusiness localidadGEBusiness;
    private IProvinciaGEBusiness provinciaGEBusiness;
    private ITecnologiaGEBusiness tecnologiaGEBusiness;
    private IPlanTarifRABusiness planTarifRABusiness;
    private IExternalFunctionsBusiness externalFunctionsBusiness;

    private boolean logInformesDDBB;

    public void init() {
        ParamGSDTO param;
        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ACTIVAR_LOG_INFORMES);
            logInformesDDBB = param != null && !StringUtils.isBlank(param.getValor());
        } catch (BusinessException e) {
            logInformesDDBB = false;
            logger.error(e.getMessage(), e);
        }
    }

    @Override
    public ReportingDTO obtenerParametros(ReportingDTO dto) throws BusinessException {
        InputStream is = null;
        File file = null;
        SimpleDateFormat sdf = new SimpleDateFormat(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CORE_GENERIC_DATE_FORMAT_SHORT));
        boolean valido = false;

        List<PeriodosBIDTO> listPeriodos = null;
        List<SelectItem> periodos = null;

        List<FormaPagoCODTO> listFormaPago = null;
        List<SelectItem> formasPago = null;

        List<GRPImpresionDTO> listGRPImpresion = null;
        List<SelectItem> GRPImpresiones = null;

        List<CATClienteDTO> listCATCliente = null;
        List<SelectItem> CATClientes = null;

        List<CajasCODTO> listCajas = null;
        List<SelectItem> Cajas = null;

        List<LocalidadGEDTO> listLocalidad = null;
        List<SelectItem> Localidades = null;

        List<ProvinciaGEDTO> listProvincia = null;
        List<SelectItem> Provincias = null;

        List<TecnologiaGEDTO> listTecnologia = null;
        List<SelectItem> Tecnologias = null;

        List<PlanTarifRADTO> listPlanTarifario = null;
        List<SelectItem> PlanesTarifarios = null;

        try {
            if (dto != null) {

                if (dto.getIstream() != null) {
                    is = dto.getIstream();
                    valido = true;
                } else {
                    if (!StringUtils.isBlank(dto.getUrlFile())) {
                        file = new File(dto.getUrlFile());
                        if (file.isFile()) {
                            valido = true;
                        }
                    }
                }

                if (valido) {
                    List<FieldItemDTO> list = null;
                    IReportingParser iparser = null;

                    if (is != null) {
                        iparser = ReportingParserFacade.instance.getParser(is);
                    } else {
                        iparser = ReportingParserFacade.instance.getParser(file);
                    }

                    if (iparser != null) {
                        list = iparser.parserData();
                    } else {
                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Error al parsear, el fichero existe?");
                    }

                    if (list != null && !list.isEmpty()) {

                        for (FieldItemDTO fitem : list) {

                            if (fitem.getMode() == FieldTypeParser.COMBO.ordinal()) {

                                if (StringUtils.indexOfIgnoreCase(fitem.getName(), "CODPERIODO") > -1
                                        || StringUtils.indexOfIgnoreCase(fitem.getName(), "COD_PERIODO") > -1) {

                                    if (periodos == null) {
                                        PeriodosBIDTO filtro = new PeriodosBIDTO();
                                        filtro.setIndMostrar(1);
                                        filtro.setFechaLimite(periodosBIBusiness.fechaLimiteMostrarPeriodosCombo());
                                        periodos = new ArrayList<>();

                                        if (!fitem.isRequired()) {
                                            periodos.add(new SelectItem(0, ""));
                                        }

                                        listPeriodos = periodosBIBusiness.find(filtro);

                                        if (listPeriodos != null && !listPeriodos.isEmpty()) {
                                            for (PeriodosBIDTO item : listPeriodos) {
                                                periodos.add(new SelectItem(item.getId(),
                                                        UtilsMessagesEnum.instance.getMessage(
                                                                FinalKeyPropertiesEnum.ES_GOSSAN_CORE_GENERIC_CICLO_PERIODO,
                                                                String.valueOf(item.getCodCiclo()), sdf.format(item.getFecDesde()),
                                                                sdf.format(item.getFecHasta()))));
                                            }
                                        }
                                    }

                                    fitem.setList(periodos);
                                } else if (StringUtils.indexOfIgnoreCase(fitem.getName(), "COD_FORMAPAGO") > -1) {
                                    if (formasPago == null) {
                                        formasPago = new ArrayList<>();

                                        if (!fitem.isRequired()) {
                                            formasPago.add(new SelectItem(0, ""));
                                        }

                                        listFormaPago = formaPagoCOBusiness.find(new FormaPagoCODTO());

                                        if (listFormaPago != null && !listFormaPago.isEmpty()) {
                                            for (FormaPagoCODTO item : listFormaPago) {
                                                formasPago.add(new SelectItem(item.getId(), item.getName()));
                                            }
                                        }
                                    }

                                    fitem.setList(formasPago);
                                } else if (StringUtils.equalsIgnoreCase("COD_GRP_IMPRESION", fitem.getName())) {
                                    if (GRPImpresiones == null) {
                                        GRPImpresiones = new ArrayList<>();

                                        if (!fitem.isRequired()) {
                                            GRPImpresiones.add(new SelectItem(0, ""));
                                        }

                                        listGRPImpresion = grpImpresionBusiness.find(new GRPImpresionDTO());

                                        if (listGRPImpresion != null && !listGRPImpresion.isEmpty()) {
                                            for (GRPImpresionDTO item : listGRPImpresion) {
                                                GRPImpresiones.add(new SelectItem(item.getId(), item.getName()));
                                            }
                                        }
                                    }

                                    fitem.setList(GRPImpresiones);
                                } else if (StringUtils.equalsIgnoreCase("COD_CAT_CLIENTE", fitem.getName())) {
                                    if (CATClientes == null) {
                                        CATClientes = new ArrayList<>();

                                        if (!fitem.isRequired()) {
                                            CATClientes.add(new SelectItem(0, ""));
                                        }

                                        listCATCliente = catClienteBusiness.find(new CATClienteDTO());

                                        if (listCATCliente != null && !listCATCliente.isEmpty()) {
                                            for (CATClienteDTO item : listCATCliente) {
                                                CATClientes.add(new SelectItem(item.getId(), item.getName()));
                                            }
                                        }
                                    }

                                    fitem.setList(CATClientes);
                                } else if (StringUtils.equalsIgnoreCase("COD_CAJA", fitem.getName())) {
                                    if (Cajas == null) {
                                        Cajas = new ArrayList<>();

                                        if (!fitem.isRequired()) {
                                            Cajas.add(new SelectItem(0, ""));
                                        }

                                        listCajas = cajasCOBusiness.find(new CajasCODTO());

                                        if (listCajas != null && !listCajas.isEmpty()) {
                                            for (CajasCODTO item : listCajas) {
                                                Cajas.add(new SelectItem(item.getId(), item.getName()));
                                            }
                                        }
                                    }

                                    fitem.setList(Cajas);
                                } else if (StringUtils.equalsIgnoreCase("COD_LOCALIDAD", fitem.getName())) {
                                    if (Localidades == null) {
                                        Localidades = new ArrayList<>();

                                        if (!fitem.isRequired()) {
                                            Localidades.add(new SelectItem(0, ""));
                                        }

                                        listLocalidad = localidadGEBusiness.find(new LocalidadGEDTO());

                                        if (listLocalidad != null && !listLocalidad.isEmpty()) {
                                            for (LocalidadGEDTO item : listLocalidad) {
                                                Localidades.add(new SelectItem(item.getId(), item.getName()));
                                            }
                                        }
                                    }

                                    fitem.setList(Localidades);
                                } else if (StringUtils.equalsIgnoreCase("COD_PROVINCIA", fitem.getName())) {
                                    if (Provincias == null) {
                                        Provincias = new ArrayList<>();

                                        if (!fitem.isRequired()) {
                                            Provincias.add(new SelectItem(0, ""));
                                        }

                                        listProvincia = provinciaGEBusiness.find(new ProvinciaGEDTO());

                                        if (listProvincia != null && !listProvincia.isEmpty()) {
                                            for (ProvinciaGEDTO item : listProvincia) {
                                                Provincias.add(new SelectItem(item.getId(), item.getName()));
                                            }
                                        }
                                    }

                                    fitem.setList(Provincias);
                                } else if (StringUtils.equalsIgnoreCase("COD_TECNOLOGIA", fitem.getName())) {
                                    if (Tecnologias == null) {
                                        Tecnologias = new ArrayList<>();

                                        if (!fitem.isRequired()) {
                                            Tecnologias.add(new SelectItem(0, ""));
                                        }

                                        listTecnologia = tecnologiaGEBusiness.find(new TecnologiaGEDTO());

                                        if (listTecnologia != null && !listTecnologia.isEmpty()) {
                                            for (TecnologiaGEDTO item : listTecnologia) {
                                                Tecnologias.add(new SelectItem(item.getId(), item.getName()));
                                            }
                                        }
                                    }

                                    fitem.setList(Tecnologias);
                                } else if (StringUtils.equalsIgnoreCase("COD_PLAN_TARIFARIO", fitem.getName())) {
                                    if (PlanesTarifarios == null) {
                                        PlanesTarifarios = new ArrayList<>();

                                        if (!fitem.isRequired()) {
                                            PlanesTarifarios.add(new SelectItem(0, ""));
                                        }

                                        listPlanTarifario = planTarifRABusiness.find(new PlanTarifRADTO());

                                        if (listPlanTarifario != null && !listPlanTarifario.isEmpty()) {
                                            for (PlanTarifRADTO item : listPlanTarifario) {
                                                PlanesTarifarios.add(new SelectItem(item.getCodPlantarif(), item.getName()));
                                            }
                                        }
                                    }

                                    fitem.setList(PlanesTarifarios);
                                }
                            }
                        }
                    }
                    dto.setFieldItem(list);
                } else {
                    throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "ReportingBusiness: obtenerParametros. Flujo de entrada vacio.");
                }
            } else {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "ReportingBusiness: obtenerParametros. Parametros incorrectos.");
            }
        } catch (ReportingException | RuleException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        return dto;
    }

    public String obtenerQuery(ReportingDTO dto) throws BusinessException {
        InputStream is = null;
        File file = null;
        boolean valido = false;
        String query;

        try {
            if (dto != null) {

                if (dto.getIstream() != null) {
                    is = dto.getIstream();
                    valido = true;
                } else {
                    if (!StringUtils.isBlank(dto.getUrlFile())) {
                        file = new File(dto.getUrlFile());
                        if (file.isFile()) {
                            valido = true;
                        }
                    }
                }

                if (valido) {
                    IReportingParser iparser = null;

                    if (is != null) {
                        iparser = ReportingParserFacade.instance.getParser(is);
                    } else {
                        iparser = ReportingParserFacade.instance.getParser(file);
                    }
                    if (iparser != null) {
                        query = iparser.parserQuery();
                    } else {
                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Error al parsear, el fichero existe?");
                    }

                } else {
                    throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "ReportingBusiness: obtenerParametros. Flujo de entrada vacio.");
                }
            } else {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "ReportingBusiness: obtenerParametros. Parametros incorrectos.");
            }
        } catch (ReportingException e) {

            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        return query;
    }

    public InputStream generarInforme(ReportingDTO dto) throws BusinessException {
        InputStream is = null;

        if (isDisableSyncReport(dto.getName())) {
            is = genReportInner(dto);
        } else {
            synchronized (LockReport.class) {
                is = genReportInner(dto);
            }
        }
        return is;
    }

    private boolean isDisableSyncReport(String reportName) {
        if (StringUtils.isNotEmpty(reportName)
                && (StringUtils.startsWithIgnoreCase(reportName, "PARTE_TRABAJO") || StringUtils.startsWithIgnoreCase(reportName, "RECIBO"))) {
            return true;
        }
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DISABLE_SYNC_REPORTS);
            return param != null && StringUtils.isNotBlank(param.getValor())
                    && ("ALL".equals(param.getValor()) || StringUtils.contains(param.getValor(), reportName));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }

        return false;
    }

    private InputStream genReportInner(ReportingDTO dto) throws BusinessException {
        InputStream is = null;
        LogReportDTO log = new LogReportDTO();
        log.setError(1);

        if (dto != null && dto.getIstream() != null && dto.getTipo() != null) {
            try (Connection conn = dsManager.getDataSource().getConnection()) {

                log.setTxtNombre(dto.getName());
                log.setNumIni(String.valueOf(System.currentTimeMillis()));
                log.setTxtUser(JSFUtils.instance.getUser() != null ? JSFUtils.instance.getUser().getUsername() : null);
                log.setTipo(TipoLogReportingEnum.INFORME.getValue());

                anyadirDominio(dto);

                is = ReportingParserFacade.instance.getParser(dto.getIstream()).generar(conn, dto.getTipo(), dto.getFieldItem());

                log.setError(is != null && is.available() > 0 ? 0 : 1);
            } catch (ReportingException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, new Exception(
                        "Message: " + e.getMessage() + "; Informe: " + (!StringUtils.isBlank(dto.getName()) ? dto.getName() : "No especificado"), e));
            } catch (Exception e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            } finally {
                try {
                    log.setNumFin(String.valueOf(System.currentTimeMillis()));
                    if (logInformesDDBB) {
                        logReportingBusiness.addTrace(log);
                    } else {
                        logger.info("##### Informe>>  " + log.getTxtNombre() + " # error: " + log.getError() + " # ini: " + log.getNumIni()
                                + " # fin: " + log.getNumFin());
                    }
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                }
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "ReportingBusiness: generarInforme. Parametros incorrectos.");
        }

        return is;
    }

    void anyadirDominio(ReportingDTO dto) {
        GosUserDTO gu = JSFUtils.instance.getUser();
        if (gu != null && gu.getDominios() != null && !gu.getDominios().isEmpty()) {
            if (dto.getFieldItem() == null) {
                dto.setFieldItem(new ArrayList<>());
            }
            StringBuilder sbuild = new StringBuilder();
            for (DomainDTO d : gu.getDominios()) {
                sbuild.append(d.getId()).append(",");
            }

            FieldItemDTO dom = null;
            for (FieldItemDTO ele : dto.getFieldItem()) {
                if (StringUtils.equalsIgnoreCase(ele.getName(), PARAMETRO_DOMINIO))
                    dom = ele;
            }
            if (dom != null) {
                dom.setValue(sbuild.substring(0, sbuild.length() - 1));
            } else {
                dto.getFieldItem().add(new FieldItemDTO(888, PARAMETRO_DOMINIO, sbuild.substring(0, sbuild.length() - 1)));
            }
        } else {
            FieldItemDTO dom = null;
            for (FieldItemDTO ele : dto.getFieldItem()) {
                if (StringUtils.equalsIgnoreCase(ele.getName(), PARAMETRO_DOMINIO))
                    dom = ele;
            }
            if (dom != null) {
                dom.setValue("-1");
            } else {
                dto.getFieldItem().add(new FieldItemDTO(888, PARAMETRO_DOMINIO, "-1"));
            }
        }
    }

    @Override
    public StreamedContent generarRecibo(Long numFactInterno, String numFactura) throws ReportingException, RuleException, BusinessException {
        if (externalFunctionsBusiness.isActive()) {
            StreamDTO stream = externalFunctionsBusiness.generarRecibo(numFactInterno, numFactura);

            return new GosStreamedContent(new ByteArrayInputStream(stream.getStream()), stream.getName(), stream.getContentType());
        } else {
            return generarReciboInforme(numFactInterno, numFactura);
        }
    }

    /**
     * Genera el recibo mediante informes en Datavision o Jasper
     */
    private StreamedContent generarReciboInforme(Long numFactInterno, String numFactura) throws ReportingException, RuleException, BusinessException {
        InputStream is = null;
        StreamedContent recibo = null;

        ReportingDTO repoDto = new ReportingDTO();
        if (numFactInterno != null) {

            InformesREDTO dto = new InformesREDTO();
            CATClienteDTO catcliente = catClienteBusiness.obtenerCatClientePorNumFactInterno(numFactInterno);

            if (catcliente != null && !StringUtils.isBlank(catcliente.getTxtInforme())) {
                dto.setFichero(StringUtils.trim(catcliente.getTxtInforme()));
            } else {
                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.INFORME_RECIBO);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    dto.setFichero(param.getValor());
                } else {
                    dto.setFichero("RECIBO.xml");
                }
            }
            dto = informesREBusiness.findById(dto);

            repoDto.setFieldItem(ReportingParserFacade.instance.getParser(new ByteArrayInputStream(dto.getInforme().getBytes(StandardCharsets.UTF_8)))
                    .parserData());
            if (repoDto.getFieldItem() != null && !repoDto.getFieldItem().isEmpty()) {
                InformesREDTO infoFiltro = new InformesREDTO();
                InformesREDTO infovalue = null;
                for (FieldItemDTO item : repoDto.getFieldItem()) {
                    if (StringUtils.equalsIgnoreCase(item.getName(), "factinterno")) {
                        item.setValue(String.valueOf(numFactInterno));
                    }

                    if (item.isSubreport()) {
                        logger.info("###> CARGANDO SUBINFORME " + item.getValue());
                        infoFiltro.setFichero(item.getValue());
                        infovalue = informesREBusiness.findById(infoFiltro);
                        if (infovalue == null || infovalue.getInforme() == null) {
                            logger.info("###> NO EXISTE");
                        }
                        item.setIs(new ByteArrayInputStream(infovalue.getInforme().getBytes(StandardCharsets.UTF_8)));
                    }
                }
            }
            repoDto.setName(dto.getFichero());
            repoDto.setIstream(new ByteArrayInputStream(dto.getInforme().getBytes(StandardCharsets.UTF_8)));
            repoDto.setTipo(TipoReportingEnum.PDF);
            is = generarInforme(repoDto);

            if (is != null) {
                String fileName = null;
                if (!StringUtils.isBlank(numFactura)) {
                    fileName = "F_" + UtilsEnum.instance.limpiarTexto(numFactura);
                } else {
                    fileName = "F_" + System.currentTimeMillis();
                }
                fileName += TipoReportingEnum.PDF.getExtension();

                recibo = new GosStreamedContent(is, fileName, TipoReportingEnum.PDF.getContentType());
            } else {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FACTURA_CLIENTES_IMPR_RECIBO));
            }
        }
        return recibo;
    }

    public void setPeriodosBIBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        this.periodosBIBusiness = periodosBIBusiness;
    }

    public DataSourceTransactionManager getDsManager() {
        return dsManager;
    }

    public void setDsManager(DataSourceTransactionManager dsManager) {
        this.dsManager = dsManager;
    }

    public void setLogReportingBusiness(ILogReportingBusiness logReportingBusiness) {
        this.logReportingBusiness = logReportingBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setInformesREBusiness(IInformesREBusiness informesREBusiness) {
        this.informesREBusiness = informesREBusiness;
    }

    public void setCatClienteBusiness(ICATClienteBusiness catClienteBusiness) {
        this.catClienteBusiness = catClienteBusiness;
    }

    public final void setFormaPagoCOBusiness(IFormaPagoCOBusiness formaPagoCOBusiness) {
        this.formaPagoCOBusiness = formaPagoCOBusiness;
    }

    public final void setGrpImpresionBusiness(IGRPImpresionBusiness grpImpresionBusiness) {
        this.grpImpresionBusiness = grpImpresionBusiness;
    }

    public final void setCajasCOBusiness(ICajasCOBusiness cajasCOBusiness) {
        this.cajasCOBusiness = cajasCOBusiness;
    }

    public final void setLocalidadGEBusiness(ILocalidadGEBusiness localidadGEBusiness) {
        this.localidadGEBusiness = localidadGEBusiness;
    }

    public final void setProvinciaGEBusiness(IProvinciaGEBusiness provinciaGEBusiness) {
        this.provinciaGEBusiness = provinciaGEBusiness;
    }

    public final void setTecnologiaGEBusiness(ITecnologiaGEBusiness tecnologiaGEBusiness) {
        this.tecnologiaGEBusiness = tecnologiaGEBusiness;
    }

    public final void setPlanTarifRABusiness(IPlanTarifRABusiness planTarifRABusiness) {
        this.planTarifRABusiness = planTarifRABusiness;
    }

    public void setExternalFunctionsBusiness(IExternalFunctionsBusiness externalFunctionsBusiness) {
        this.externalFunctionsBusiness = externalFunctionsBusiness;
    }

}

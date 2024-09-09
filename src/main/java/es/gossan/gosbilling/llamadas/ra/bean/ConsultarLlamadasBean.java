package es.gossan.gosbilling.llamadas.ra.bean;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.model.StreamedContent;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.excel.IExcelFacade;
import es.gossan.excel.billing.request.RequestConsultaLlamadas;
import es.gossan.excel.exception.ExcelException;
import es.gossan.excel.parser.TipoParser;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IClienteCheckDomainBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.facturas.bi.business.IPeriodosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.PeriodosBIDTO;
import es.gossan.gosbilling.llamadas.ra.business.IAcumuladoRABusiness;
import es.gossan.gosbilling.llamadas.ra.business.IBolsasMinutosRABusiness;
import es.gossan.gosbilling.llamadas.ra.business.ILlamadaRABusiness;
import es.gossan.gosbilling.llamadas.ra.dto.AcumuladoRADTO;
import es.gossan.gosbilling.llamadas.ra.dto.BolsasMinutosRADTO;
import es.gossan.gosbilling.llamadas.ra.dto.LlamadaRADTO;
import es.gossan.gosbilling.llamadas.ra.dto.TipLlamadaRADTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

/**
 * @author jmsanchezmartagon
 * 
 */
public class ConsultarLlamadasBean extends BasicBean {

    private static final int OPERADOR_ATENEA = 35;

    @SuppressWarnings("unused")
    private static final long TIPO_LLAMADA_PROVINCIA = 1;
    @SuppressWarnings("unused")
    private static final long TIPO_LLAMADA_INTERPROVINCIA = 2;
    @SuppressWarnings("unused")
    private static final long TIPO_LLAMADA_INTERNACIONAL = 3;
    @SuppressWarnings("unused")
    private static final long TIPO_LLAMADA_MOVILES = 4;
    @SuppressWarnings("unused")
    private static final long TIPO_LLAMADA_LOCAL_INTERNET = 5;
    @SuppressWarnings("unused")
    private static final long TIPO_LLAMADA_INTERNACIONAL_MOVIL = 6;
    private static final long TIPO_LLAMADA_SMS = 7;
    private static final long TIPO_LLAMADA_DATOS = 8;
    private static final long TIPO_LLAMADA_DATOS_ROAMING = 10;
    @SuppressWarnings("unused")
    private static final long TIPO_LLAMADA_CABLEMOVIL = 10;
    @SuppressWarnings("unused")
    private static final long TIPO_LLAMADA_IONMOBILE = 11;
    @SuppressWarnings("unused")
    private static final long TIPO_LLAMADA_LEMONVIL = 12;
    @SuppressWarnings("unused")
    private static final long TIPO_LLAMADA_MASMOVIL = 13;
    @SuppressWarnings("unused")
    private static final long TIPO_LLAMADA_ESPECIAL_60 = 60;

    /**
     * serial uid
     */
    private static final long serialVersionUID = 7826090334826410615L;

    public static Logger logger = Logger.getLogger(ConsultarLlamadasBean.class);

    // business
    private IBolsasMinutosRABusiness bolsasMinutosRABusiness;
    private IAcumuladoRABusiness acumuladoRABusiness;
    private ILlamadaRABusiness llamadaRABusiness;
    private IPeriodosBIBusiness periodosBIBusiness;
    private IClienteCheckDomainBusiness clienteCheckDomainBusiness;
    private IAbonadosCCBusiness abonadosCCBusiness;
    private IExcelFacade excelFacade;
    private IParamGSBusiness paramGSBusiness;
    private IClienteCCBusiness clienteCCBusiness;

    private StreamedContent file;

    // filtros
    private PeriodosBIDTO filtro;
    private List<SelectItem> periodos;

    // datos
    private List<AcumuladoRADTO> acumulados;
    private List<LlamadaRADTO> llamadas;
    private List<BolsasMinutosRADTO> bolsas;

    // param
    private Long codCliente;
    private Long codAbonado;
    private AbonadosCCDTO abonado = null;
    private ClienteCCDTO cliente = null;

    // si está activo buscaremos en el servicio rest ;
    private boolean legacy = false;

    private boolean mostrarAvisoBolsaCompartida = false;

    public ConsultarLlamadasBean() {
    }

    @Override
    public void init() {
        try {
            filtro = new PeriodosBIDTO();
            periodos = null;

            codCliente = Long.parseLong(JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase()));
            codAbonado = Long.parseLong(JSFUtils.instance.getParameter(AttributeEnum.COD_ABONADO.name().toLowerCase()));

            // lanza una excepción si el usuario está fuera del dominio
            clienteCheckDomainBusiness.comprobarDominio(new ClienteCCDTO(codCliente));

            abonado = abonadosCCBusiness.getMinimalById(new AbonadosCCDTO(codAbonado));
            cliente = clienteCCBusiness.findById(new ClienteCCDTO(codCliente));

            PeriodosBIDTO filtroPeriodo = new PeriodosBIDTO();
            filtroPeriodo.setCodCliente(codCliente);
            filtroPeriodo.setCodAbonado(codAbonado);
            List<PeriodosBIDTO> elist = periodosBIBusiness.obtenerPeriodosEnRAPorClientes(filtroPeriodo);

            SimpleDateFormat sdf = new SimpleDateFormat(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CORE_GENERIC_DATE_FORMAT_SHORT));

            if (elist != null && !elist.isEmpty()) {
                periodos = new ArrayList<>();
                for (PeriodosBIDTO item : elist) {
                    periodos.add(new SelectItem(item.getId(), "[" + sdf.format(item.getFecDesde()) + " - " + sdf.format(item.getFecHasta()) + "]"));
                }
            }

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LEGACY_LLAMADAS);
            legacy = param != null && !StringUtils.isEmpty(param.getValor());
        } catch (BusinessException e) {
            filtro = null;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (NumberFormatException nfe) {
            filtro = null;
        } catch (RuleException e) {
            filtro = null;
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    protected boolean isSMS(LlamadaRADTO pLlamada) {
        if (pLlamada.getCodCarrier() == OPERADOR_ATENEA)
            return pLlamada.getTipoLlamada().getId() == TIPO_LLAMADA_SMS;
        else
            return pLlamada.getTipoLlamada().getId() == TIPO_LLAMADA_SMS
                    || StringUtils.contains(StringUtils.upperCase(pLlamada.getDesDestino()), "SMS");
    }

    protected boolean isLlamadaDatos(LlamadaRADTO pLlamada) {
        if (pLlamada.getCodCarrier() == OPERADOR_ATENEA)
            return pLlamada.getTipoLlamada().getId() == TIPO_LLAMADA_DATOS || pLlamada.getTipoLlamada().getId() == TIPO_LLAMADA_DATOS_ROAMING;
        else
            return pLlamada.getTipoLlamada().getId() == TIPO_LLAMADA_DATOS //
                    || (StringUtils.equals(pLlamada.getDurLlamada(), "000000") //
                            && pLlamada.getDurLlamada2() > 0)
                    || (StringUtils.equals(pLlamada.getDurLlamada(), "000000") //
                            && pLlamada.getDurLlamada2() == 0 //
                            && !StringUtils.contains(StringUtils.upperCase(pLlamada.getDesDestino()), "SMS") //
                            && pLlamada.getTipoLlamada().getId() != TIPO_LLAMADA_SMS);
    }

    public static int horaToSegundo(String hora) {
        hora = hora.replace(":", "");

        return Integer.parseInt(hora.substring(0, 2)) * 3600 + Integer.parseInt(hora.substring(2, 4)) * 60 + Integer.parseInt(hora.substring(4, 6));
    }

    public void buscar(ActionEvent evt) {
        AcumuladoRADTO acumFiltro = new AcumuladoRADTO();
        LlamadaRADTO llamFiltro = new LlamadaRADTO();
        BolsasMinutosRADTO bolFiltro = new BolsasMinutosRADTO();

        bolsas = null;
        acumulados = null;
        llamadas = null;
        if (filtro.getId() == null || filtro.getId().longValue() <= 0) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CONSULTA_LLAMADAS_VALIDAR_PERIODO)));
        } else {
            try {
                acumFiltro.setCodAbonado(codAbonado);
                acumFiltro.setCodCliente(codCliente);
                acumFiltro.setCodPeriodo(filtro.getId());

                llamFiltro.setCodAbonado(codAbonado);
                llamFiltro.setCodCliente(codCliente);
                llamFiltro.setCodPeriodo(filtro.getId());

                bolFiltro.setCodAbonado(codAbonado);
                bolFiltro.setCodCliente(codCliente);
                bolFiltro.setCodPeriodo(filtro.getId());

                acumulados = acumuladoRABusiness.find(acumFiltro);
                if (acumulados != null && !acumulados.isEmpty()) {
                    List<AcumuladoRADTO> laux = new ArrayList<>();
                    AcumuladoRADTO ele = null;
                    for (AcumuladoRADTO item : acumulados) {
                        laux.add(item);

                        // Adapto la información para que la pantalla pinte los datos correctamente
                        if (item.getCodOperador() != OPERADOR_ATENEA) {
                            if (item.getTipoLlamada().getId() != TIPO_LLAMADA_DATOS) {
                                if (item.getTipoLlamada().getId() == TIPO_LLAMADA_SMS) {
                                    if (item.getDurLlamadas2() == null || item.getDurLlamadas2() == 0) {
                                        item.setDurLlamadas2(item.getNumSegundos());
                                    }

                                    if (item.getDurLlamadas2() == 0) {
                                        item.setDurLlamadas2(1l);
                                    }
                                } else if (item.getNumConexiones() != null && item.getNumConexiones().longValue() > 0) { // Líneas que van sin tasar
                                    // Datos
                                    ele = UtilsEnum.instance.clone(item);
                                    ele.setImpLlamada(0d);
                                    ele.getTipoLlamada().setId(TIPO_LLAMADA_DATOS);
                                    laux.add(ele);

                                    // Voz y SMS
                                    item.setDurLlamadas2(item.getNumSegundos());
                                } else {
                                    item.setDurLlamadas2(item.getNumSegundos());
                                }
                            }
                        } else {
                            if (item.getTipoLlamada().getId() == TIPO_LLAMADA_DATOS_ROAMING) {
                                item.getTipoLlamada().setId(TIPO_LLAMADA_DATOS);
                            }
                        }
                    }
                    acumulados = laux;
                }

                llamadas = llamadaRABusiness.find(llamFiltro);
                if (legacy && (llamadas == null || llamadas.isEmpty())) {
                    llamadas = llamadaRABusiness.legacySearch(llamFiltro);
                }

                // Adapto la información para que la pantalla pinte los datos correctamente
                if (llamadas != null) {
                    for (LlamadaRADTO llamada : llamadas) {
                        if (llamada.getCodCarrier() != OPERADOR_ATENEA) {
                            if (isLlamadaDatos(llamada)) {
                                llamada.setTipoLlamada(new TipLlamadaRADTO(TIPO_LLAMADA_DATOS));
                            } else if (isSMS(llamada)) {
                                llamada.setTipoLlamada(new TipLlamadaRADTO(TIPO_LLAMADA_SMS));

                                if (llamada.getDurLlamada2() == null || llamada.getDurLlamada2() == 0) {
                                    llamada.setDurLlamada2(Double.parseDouble(llamada.getDurLlamada()));
                                }

                                if (llamada.getDurLlamada2() == 0) {
                                    llamada.setDurLlamada2(1d);
                                }
                            } else {
                                if (llamada.getDurLlamada2() == null || llamada.getDurLlamada2() == 0) {
                                    llamada.setDurLlamada2((double) horaToSegundo(llamada.getDurLlamada()));
                                }
                            }
                        }
                    }
                }

                bolsas = bolsasMinutosRABusiness.find(bolFiltro);
                if (bolsas != null) {
                    bolFiltro.setCodAbonado(null);
                    bolFiltro.setBolsaDeCliente(Boolean.TRUE);
                    List<BolsasMinutosRADTO> aux = bolsasMinutosRABusiness.find(bolFiltro);
                    if (aux != null && !aux.isEmpty()) {
                        mostrarAvisoBolsaCompartida = true;
                        bolsas.addAll(aux);
                    }
                }
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    public void generarExcel(ActionEvent evt) {
        try {
            if (acumulados != null && !acumulados.isEmpty() || llamadas != null && !llamadas.isEmpty() || bolsas != null && !bolsas.isEmpty()) {

                RequestConsultaLlamadas req = new RequestConsultaLlamadas();
                req.setTipo(TipoParser.CONSULTA_LLAMADAS);
                req.setAcumulados(acumulados);
                req.setBolsas(bolsas);
                req.setLlamadas(llamadas);
                req.setNameFile(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.EXCEL_FILENAME_CONSULTA_LLAMADAS)
                        + String.valueOf(codCliente) + "_" + abonado.getTxtTerminal() + "_" + new SimpleDateFormat("yyyyMMdd").format(new Date()));
                file = excelFacade.exportarExcel(req);

            }
        } catch (ExcelException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public String volver() {
        return StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + codCliente;
    }

    public String redireccionEditarCliente() {
        String view = null;
        if (cliente != null && cliente.getId() != null && cliente.getCodSec() != null) {
            view = StaticRed.EDITAR_CLIENTE + "?faces-redirect=true&amp;id=" + cliente.getId() + "&amp;codSec=" + cliente.getCodSec();
        }
        return view;
    }

    public String redireccionEditarAbonado() {
        String view = null;
        if (abonado != null && abonado.getId() != null) {
            view = StaticRed.EDITAR_ABONADO + "?faces-redirect=true&amp;id=" + abonado.getId();
        }
        return view;
    }

    /**
     * @return the bolsasMinutosRABusiness
     */
    public IBolsasMinutosRABusiness getBolsasMinutosRABusiness() {
        return bolsasMinutosRABusiness;
    }

    /**
     * @param bolsasMinutosRABusiness
     *            the bolsasMinutosRABusiness to set
     */
    public void setBolsasMinutosRABusiness(IBolsasMinutosRABusiness bolsasMinutosRABusiness) {
        this.bolsasMinutosRABusiness = bolsasMinutosRABusiness;
    }

    /**
     * @return the acumuladoRABusiness
     */
    public IAcumuladoRABusiness getAcumuladoRABusiness() {
        return acumuladoRABusiness;
    }

    /**
     * @param acumuladoRABusiness
     *            the acumuladoRABusiness to set
     */
    public void setAcumuladoRABusiness(IAcumuladoRABusiness acumuladoRABusiness) {
        this.acumuladoRABusiness = acumuladoRABusiness;
    }

    /**
     * @return the filtro
     */
    public PeriodosBIDTO getFiltro() {
        return filtro;
    }

    /**
     * @param filtro
     *            the filtro to set
     */
    public void setFiltro(PeriodosBIDTO filtro) {
        this.filtro = filtro;
    }

    /**
     * @return the bolsas
     */
    public List<BolsasMinutosRADTO> getBolsas() {
        return bolsas;
    }

    /**
     * @param bolsas
     *            the bolsas to set
     */
    public void setBolsas(List<BolsasMinutosRADTO> bolsas) {
        this.bolsas = bolsas;
    }

    /**
     * @return the acumulados
     */
    public List<AcumuladoRADTO> getAcumulados() {
        return acumulados;
    }

    /**
     * @param acumulados
     *            the acumulados to set
     */
    public void setAcumulados(List<AcumuladoRADTO> acumulados) {
        this.acumulados = acumulados;
    }

    /**
     * @return the llamados
     */
    public List<LlamadaRADTO> getLlamadas() {
        return llamadas;
    }

    /**
     * @param llamados
     *            the llamados to set
     */
    public void setLlamadas(List<LlamadaRADTO> llamadas) {
        this.llamadas = llamadas;
    }

    /**
     * @return the periodos
     */
    public List<SelectItem> getPeriodos() {
        return periodos;
    }

    /**
     * @param periodos
     *            the periodos to set
     */
    public void setPeriodos(List<SelectItem> periodos) {
        this.periodos = periodos;
    }

    /**
     * @return the llamadaRABusiness
     */
    public ILlamadaRABusiness getLlamadaRABusiness() {
        return llamadaRABusiness;
    }

    /**
     * @param llamadaRABusiness
     *            the llamadaRABusiness to set
     */
    public void setLlamadaRABusiness(ILlamadaRABusiness llamadaRABusiness) {
        this.llamadaRABusiness = llamadaRABusiness;
    }

    /**
     * @return the periodosBIBusiness
     */
    public IPeriodosBIBusiness getPeriodosBIBusiness() {
        return periodosBIBusiness;
    }

    /**
     * @param periodosBIBusiness
     *            the periodosBIBusiness to set
     */
    public void setPeriodosBIBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        this.periodosBIBusiness = periodosBIBusiness;
    }

    public void setClienteCheckDomainBusiness(IClienteCheckDomainBusiness clienteCheckDomainBusiness) {
        this.clienteCheckDomainBusiness = clienteCheckDomainBusiness;
    }

    public boolean isMostrarAvisoBolsaCompartida() {
        return mostrarAvisoBolsaCompartida;
    }

    public void setMostrarAvisoBolsaCompartida(boolean mostrarAvisoBolsaCompartida) {
        this.mostrarAvisoBolsaCompartida = mostrarAvisoBolsaCompartida;
    }

    public IAbonadosCCBusiness getAbonadosCCBusiness() {
        return abonadosCCBusiness;
    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public IExcelFacade getExcelFacade() {
        return excelFacade;
    }

    public void setExcelFacade(IExcelFacade excelFacade) {
        this.excelFacade = excelFacade;
    }

    public StreamedContent getFile() {
        return file;
    }

    public void setFile(StreamedContent file) {
        this.file = file;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public ClienteCCDTO getCliente() {
        return cliente;
    }

    public void setCliente(ClienteCCDTO cliente) {
        this.cliente = cliente;
    }

    public AbonadosCCDTO getAbonado() {
        return abonado;
    }

    public void setAbonado(AbonadosCCDTO abonado) {
        this.abonado = abonado;
    }

}

package es.gossan.gosbilling.llamadas.ra.bean;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.model.SelectItem;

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
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

/**
 * @author jmsanchezmartagon
 * 
 */
public class ConsultarLlamadasBean extends BasicBean {

    private static final int OPERADOR_ATENEA = 35;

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

    // si está activo buscaremos en el servicio rest ;
    private boolean legacy = false;

    private boolean mostrarAvisoBolsaCompartida = false;

    public ConsultarLlamadasBean() {
    }

    @Override
    public void init() {
        List<PeriodosBIDTO> elist = null;
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

        filtro = new PeriodosBIDTO();
        periodos = null;

        try {

            codCliente = Long.parseLong(JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase()));
            codAbonado = Long.parseLong(JSFUtils.instance.getParameter(AttributeEnum.COD_ABONADO.name().toLowerCase()));

            abonado = abonadosCCBusiness.getMinimalById(new AbonadosCCDTO(codAbonado));

            // lanza una excepción si el usuario está fuera del dominio
            clienteCheckDomainBusiness.comprobarDominio(new ClienteCCDTO(codCliente));

            PeriodosBIDTO filtro = new PeriodosBIDTO();
            filtro.setCodCliente(codCliente);
            filtro.setCodAbonado(codAbonado);
            elist = periodosBIBusiness.obtenerPeriodosEnRAPorClientes(filtro);
            // elist = periodosBIBusiness.findAll(null);
            if (elist != null && !elist.isEmpty()) {
                periodos = new ArrayList<SelectItem>();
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

                //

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
                    List<AcumuladoRADTO> laux = new ArrayList<AcumuladoRADTO>();
                    AcumuladoRADTO ele = null;
                    for (AcumuladoRADTO item : acumulados) {
                        laux.add(item);
                        if (item.getCodOperador() != OPERADOR_ATENEA) {
                            if (item.getTipoLlamada() != null && item.getTipoLlamada().getId() != null
                                    && (item.getTipoLlamada().getId() == 10 || item.getTipoLlamada().getId() == 11
                                            || item.getTipoLlamada().getId() == 13)
                                    && item.getNumConexiones() != null && item.getNumConexiones().longValue() > 0) {
                                ele = UtilsEnum.instance.clone(item);
                                ele.setImpLlamada(0d);
                                item.setNumConexiones(null);
                                laux.add(ele);
                            } else {
                                item.setNumConexiones(null);
                            }
                        }
                    }
                    acumulados = laux;
                }
                acumFiltro = null;

                llamadas = llamadaRABusiness.find(llamFiltro);
                if (legacy && (llamadas == null || llamadas.isEmpty())) {
                    llamadas = llamadaRABusiness.legacySearch(llamFiltro);
                }
                llamFiltro = null;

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
                bolFiltro = null;
            } catch (BusinessException e) {
                // Error de sistema
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                // Error de sistema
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

}

package es.gossan.gosbilling.query.ge.bean;

import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.table.ColumnModel;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.facturas.bi.business.ICiclosBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IPeriodosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.CiclosBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.PeriodosBIDTO;
import es.gossan.gosbilling.query.ge.business.IQueryGEBusiness;
import es.gossan.gosbilling.query.ge.business.IQueryProcessGEBusiness;
import es.gossan.gosbilling.query.ge.dto.QueryGEDTO;
import es.gossan.gosbilling.query.ge.dto.QueryInfoDTO;

public class ProcessQueryBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -8808768697585852716L;

    private static final Logger logger = Logger.getLogger(ProcessQueryBean.class);

    private DataSourceTransactionManager dsManager;
    private IQueryGEBusiness queryGEBusiness;
    private ICiclosBIBusiness ciclosBIBusiness;
    private IPeriodosBIBusiness periodosBIBusiness;
    private IQueryProcessGEBusiness queryProcessGEBusiness;
    private QueryThread qth = null;
    private List<ResultadosQuery> datos = null;

    private int max = 0;
    private int actual = 0;
    private boolean pararPool = false;
    private boolean activo = false;

    private List<SelectItem> ciclos;
    private List<SelectItem> periodos = null;
    private List<SelectItem> procesos = null;
    private Long codCiclo;
    private Long codPeriodo = null;
    private Long codProceso;

    private List<PeriodosBIDTO> plist = null;

    public ProcessQueryBean() {
    }

    @Override
    public void init() {
        try {
            qth = null;
            procesos = UtilsEnum.instance.parser2SelectItem(queryProcessGEBusiness.findAll(null));

            ciclos = new ArrayList<>();
            List<CiclosBIDTO> listCiclos = null;
            listCiclos = ciclosBIBusiness.findAll(null);

            if (listCiclos != null && !listCiclos.isEmpty()) {
                for (CiclosBIDTO item : listCiclos) {
                    ciclos.add(new SelectItem(item.getId(), item.getName()));
                }
            }

            if (ciclos.size() == 1) {
                codCiclo = (Long) ciclos.get(0).getValue();
                loadPeriodosAndProcesos();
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

    private void loadPeriodosAndProcesos() throws BusinessException, RuleException {
        periodos = new ArrayList<SelectItem>();
        if (codCiclo != null) {
            PeriodosBIDTO filtro = new PeriodosBIDTO();
            filtro.setCodCiclo(codCiclo);
            filtro.setIndFacturado(0);
            filtro.setIndMostrar(1);
            filtro.setFechaLimite(periodosBIBusiness.fechaLimiteMostrarPeriodosCombo());
            plist = periodosBIBusiness.find(filtro);
            filtro = null;

            if (plist != null && !plist.isEmpty()) {
                codPeriodo = plist.get(0).getId();
                SimpleDateFormat sdf = new SimpleDateFormat(UtilsEnum.instance.DATE_FORMAT);
                for (PeriodosBIDTO p : plist) {
                    periodos.add(new SelectItem(p.getId(),
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CARGOS_EXTRA_CICLOS_PERIODOS,
                                    String.valueOf(p.getCodCiclo()), sdf.format(p.getFecDesde()), sdf.format(p.getFecHasta()))));
                }

                String scodProc = JSFUtils.instance.getParameter("proc");
                if (!StringUtils.isBlank(scodProc)) {
                    try {
                        codProceso = Long.parseLong(scodProc);
                    } catch (Exception ex) {
                        logger.error(ex.getMessage());
                    }
                }
            }
        }
    }

    public void handlePeriodos() {
        try {
            loadPeriodosAndProcesos();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void lanzar(ActionEvent evt) {
        List<QueryGEDTO> list = null;

        if (qth == null) {

            try {
                QueryGEDTO filtro = new QueryGEDTO();
                filtro.setCodProceso(codProceso);
                filtro.setMostrarPV(Boolean.TRUE);
                list = queryGEBusiness.find(filtro);
                max = list.size();
                filtro = null;
                activo = true;

                HashMap<String, Object> map = new HashMap<String, Object>();
                map.put("COD_PERIODO", codPeriodo);
                qth = new QueryThread(dsManager.getDataSource().getConnection(), list, map);
                map = null;

                qth.addListener(new QueryTHAction() {

                    @Override
                    public void stopAction() {
                        qth = null;
                        pararPool = true;
                        activo = false;
                    }

                    @Override
                    public void processResult(QueryGEDTO info, QueryInfoDTO dto, int estado) {
                        ProcessQueryBean.this.proceso(info, dto, estado);
                    }
                });
                pararPool = false;
                this.actual = 0;
                datos = Collections.synchronizedList(new ArrayList<ResultadosQuery>());
                new Thread(qth).start();

            } catch (SQLException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    private void proceso(QueryGEDTO info, QueryInfoDTO datos, int estado) {
        // barra de progreso
        if (max > 0) {
            if (estado > 0) {
                this.actual = estado * 100 / max;
            }
        } else {
            this.actual = 100;
        }

        if (datos != null) {
            ResultadosQuery rsQuery = new ResultadosQuery();
            rsQuery.setTitulo(StringUtils.trim(info.getName()));
            rsQuery.setDescription(StringUtils.trim(info.getDescription()));
            if (datos.getError() == 0) {
                if (datos.getDatos() != null) {
                    List<ColumnModel> columns = new ArrayList<>();

                    for (String key : info.getTxtField().split(",")) {
                        ColumnModel columnModel = new ColumnModel();

                        String[] keySplit = key.split("#");

                        if (keySplit.length == 2) {
                            columnModel.setProperty(keySplit[0].trim().toUpperCase());
                            columnModel.setHeader(keySplit[1].trim());
                        } else {
                            columnModel.setProperty(keySplit[0].trim().toUpperCase());
                            columnModel.setHeader(keySplit[0].trim());
                        }

                        columns.add(columnModel);
                    }

                    rsQuery.setValue(datos.getDatos());
                    rsQuery.setColumn(columns);
                    rsQuery.setTexto(null);
                } else {
                    rsQuery.setTexto(datos.getMsg());
                }
            } else {
                rsQuery.setTexto(datos.getMsg());
            }

            this.datos.add(0, rsQuery);
        }
    }

    public void polling() {
        logger.debug("polling...");
    }

    /**
     * @return the dsManager
     */
    public DataSourceTransactionManager getDsManager() {
        return dsManager;
    }

    /**
     * @param dsManager
     *            the dsManager to set
     */
    public void setDsManager(DataSourceTransactionManager dsManager) {
        this.dsManager = dsManager;
    }

    /**
     * @return the queryGEBusiness
     */
    public IQueryGEBusiness getQueryGEBusiness() {
        return queryGEBusiness;
    }

    /**
     * @param queryGEBusiness
     *            the queryGEBusiness to set
     */
    public void setQueryGEBusiness(IQueryGEBusiness queryGEBusiness) {
        this.queryGEBusiness = queryGEBusiness;
    }

    /**
     * @return the max
     */
    public int getMax() {
        return max;
    }

    /**
     * @param max
     *            the max to set
     */
    public void setMax(int max) {
        this.max = max;
    }

    /**
     * @return the actual
     */
    public int getActual() {
        return actual;
    }

    /**
     * @param actual
     *            the actual to set
     */
    public void setActual(int actual) {
        this.actual = actual;
    }

    /**
     * @return the pararPool
     */
    public boolean isPararPool() {
        return pararPool;
    }

    /**
     * @param pararPool
     *            the pararPool to set
     */
    public void setPararPool(boolean pararPool) {
        this.pararPool = pararPool;
    }

    /**
     * @return the activo
     */
    public boolean isActivo() {
        return activo;
    }

    /**
     * @param activo
     *            the activo to set
     */
    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    /**
     * @return the datos
     */
    public List<ResultadosQuery> getDatos() {
        return datos;
    }

    /**
     * @param datos
     *            the datos to set
     */
    public void setDatos(List<ResultadosQuery> datos) {
        this.datos = datos;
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
     * @return the codPeriodo
     */
    public Long getCodPeriodo() {
        return codPeriodo;
    }

    /**
     * @param codPeriodo
     *            the codPeriodo to set
     */
    public void setCodPeriodo(Long codPeriodo) {
        this.codPeriodo = codPeriodo;
    }

    /**
     * @return the queryProcessGEBusiness
     */
    public final IQueryProcessGEBusiness getQueryProcessGEBusiness() {
        return queryProcessGEBusiness;
    }

    /**
     * @param queryProcessGEBusiness
     *            the queryProcessGEBusiness to set
     */
    public final void setQueryProcessGEBusiness(IQueryProcessGEBusiness queryProcessGEBusiness) {
        this.queryProcessGEBusiness = queryProcessGEBusiness;
    }

    /**
     * @return the procesos
     */
    public final List<SelectItem> getProcesos() {
        return procesos;
    }

    /**
     * @param procesos
     *            the procesos to set
     */
    public final void setProcesos(List<SelectItem> procesos) {
        this.procesos = procesos;
    }

    /**
     * @return the codProceso
     */
    public final Long getCodProceso() {
        return codProceso;
    }

    /**
     * @param codProceso
     *            the codProceso to set
     */
    public final void setCodProceso(Long codProceso) {
        this.codProceso = codProceso;
    }

    public ICiclosBIBusiness getCiclosBIBusiness() {
        return ciclosBIBusiness;
    }

    public void setCiclosBIBusiness(ICiclosBIBusiness ciclosBIBusiness) {
        this.ciclosBIBusiness = ciclosBIBusiness;
    }

    public List<SelectItem> getCiclos() {
        return ciclos;
    }

    public void setCiclos(List<SelectItem> ciclos) {
        this.ciclos = ciclos;
    }

    public Long getCodCiclo() {
        return codCiclo;
    }

    public void setCodCiclo(Long codCiclo) {
        this.codCiclo = codCiclo;
    }
}

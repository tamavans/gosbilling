package es.gossan.gosbilling.systen.bean;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.jsf.converter.DecimalNumberConverter;
import es.gossan.core.jsf.table.ColumnModel;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.facturas.bi.business.IPeriodosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.PeriodosBIDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.query.ge.bean.QueryTHAction;
import es.gossan.gosbilling.query.ge.bean.QueryThread;
import es.gossan.gosbilling.query.ge.bean.ResultadosQuery;
import es.gossan.gosbilling.query.ge.business.IQueryGEBusiness;
import es.gossan.gosbilling.query.ge.dto.QueryGEDTO;
import es.gossan.gosbilling.query.ge.dto.QueryInfoDTO;
import es.gossan.gosbilling.ssh.business.ISSHBusiness;
import es.gossan.gosbilling.systen.dto.DiskDTO;
import es.gossan.gosbilling.systen.dto.DiskStatusEnum;

public class SystemBean extends BasicBean {

    private static final String KEY_USER_NAME = "USER_NAME";
    private static final String KEY_COD_PERIODO = "COD_PERIODO";

    /**
     * serial uid
     */
    private static final long serialVersionUID = 8242732576674083978L;

    private static final Logger logger = Logger.getLogger(SystemBean.class);

    private static final String VIEW_TABLESPACES = "SELECT Total.name \"Tablespace_Name\", nvl(Free_space, 0) Free_space, nvl(total_space-Free_space, 0) Used_space,  total_space FROM (select tablespace_name, sum(bytes/1024/1024) Free_Space from sys.dba_free_space group by tablespace_name ) Free, (select b.name, sum(bytes/1024/1024) TOTAL_SPACE from sys.v_$datafile a, sys.v_$tablespace B where a.ts# = b.ts# group by b.name ) Total WHERE Free.Tablespace_name(+) = Total.name ORDER BY Total.name";

    private DataSourceTransactionManager dsManager;
    // private ILlamadaRABusiness llamadaRABusiness;
    // private ICarrierRABusiness carrierRABusiness;
    private IQueryGEBusiness queryGEBusiness;
    private IPeriodosBIBusiness periodosBIBusiness;
    private ISSHBusiness sshBusiness;
    private IParamGSBusiness paramGSBusiness;

    private Map<Long, String> carriers;
    private List<DiskDTO> discos = null;
    private List<DiskDTO> tablespaces = null;
    private List<ResultadosQuery> resultadosQuery = null;

    private boolean iniciado = false;
    private String outcome = null;
    private boolean mostrarInfoDisco = true;
    private boolean mostrarInfoTableSpaces = true;

    public SystemBean() {

    }

    @Override
    public void init() {
        try {
            discos = new ArrayList<>();
            tablespaces = new ArrayList<>();
            carriers = new HashMap<>();

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.HOME_INFORMACION_SISTEMA_INFO_DISCO_MOSTRAR);
            if (param != null)
                mostrarInfoDisco = Integer.parseInt(param.getValor()) == 1;

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.HOME_INFORMACION_SISTEMA_INFO_TABLE_SPACES_MOSTRAR);
            if (param != null)
                mostrarInfoTableSpaces = Integer.parseInt(param.getValor()) == 1;
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public void lazyLoad() {
        if (mostrarInfoDisco)
            loadDiskData();

        if (mostrarInfoTableSpaces)
            loadTableSpaceData();

        querysInfoSystem();

        iniciado = true;
    }

    private void loadDiskData() {
        ByteArrayOutputStream baos = null;
        BufferedReader breader = null;
        try {
            baos = new ByteArrayOutputStream();
            sshBusiness.createConexionSSH("df -Ph", baos);
            breader = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(baos.toByteArray())));

            String salida = "";
            boolean lineaUno = false;
            String[] contenido = null;
            DiskDTO item = null;
            Double porcentaje = null;
            DecimalNumberConverter dnc = new DecimalNumberConverter();

            while ((salida = breader.readLine()) != null) {

                logger.info(salida);
                if (lineaUno) {
                    // 0 1 2 3 4 5
                    // /dev/xvde1 20G 8.4G 11G 45% /
                    contenido = StringUtils.split(salida, " ");
                    if (contenido != null && contenido.length > 5) {
                        item = new DiskDTO(contenido[5], contenido[1], contenido[2], contenido[3]);
                        try {
                            porcentaje = Double.parseDouble(contenido[4].substring(0, contenido[4].length() - 1));
                            setEstatus(item, porcentaje);
                            item.setPorcentaje(dnc.getAsString(null, null, porcentaje));
                        } catch (Exception e) {
                            logger.error(e.getMessage(), e);
                            item.setSatus(DiskStatusEnum.RIESGO_EXTREMO.valor());
                        }
                        discos.add(item);
                    }

                } else {
                    lineaUno = true;
                }
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        } finally {
            try {
                breader.close();
            } catch (IOException e) {
                logger.error(e.getMessage(), e);
            }
            try {
                baos.close();
            } catch (IOException e) {
                logger.error(e.getMessage(), e);
            }
        }
    }

    private void setEstatus(DiskDTO item, Double porcentaje) {
        if (porcentaje < 70) {
            item.setSatus(DiskStatusEnum.SIN_RIESGO.valor());
        } else {
            if (porcentaje < 80) {
                item.setSatus(DiskStatusEnum.RIESGO.valor());
            } else {
                if (porcentaje < 90) {
                    item.setSatus(DiskStatusEnum.RIESGO_IMPORTANTE.valor());
                } else {
                    item.setSatus(DiskStatusEnum.RIESGO_EXTREMO.valor());
                }
            }
        }
    }

    private void loadTableSpaceData() {
        Connection conn = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            conn = getDsManager().getDataSource().getConnection();
            st = conn.createStatement();
            rs = st.executeQuery(VIEW_TABLESPACES);
            DiskDTO item = null;
            DecimalNumberConverter dn = new DecimalNumberConverter();
            double total = 0d;
            double ocupado = 0d;

            tablespaces = new ArrayList<>();

            double p = 0d;
            while (rs.next()) {

                total = rs.getDouble("total_space");
                ocupado = rs.getDouble("Used_space");
                item = new DiskDTO(rs.getString("Tablespace_Name"), dn.getAsString(null, null, total), dn.getAsString(null, null, ocupado),
                        dn.getAsString(null, null, rs.getDouble("Free_space")));
                p = (double) 100 * ocupado / total;
                setEstatus(item, p);
                item.setPorcentaje(dn.getAsString(null, null, p));
                tablespaces.add(item);
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        } finally {

            try {
                if (rs != null)
                    rs.close();
            } catch (SQLException e) {
                logger.error(e.getMessage(), e);
            }

            try {
                if (st != null)
                    st.close();
            } catch (SQLException e) {
                logger.error(e.getMessage(), e);
            }

            try {
                if (conn != null)
                    conn.close();
            } catch (SQLException e) {
                logger.error(e.getMessage(), e);
            }
        }
    }

    public void querysInfoSystem() {

        resultadosQuery = new ArrayList<>();

        try {
            QueryGEDTO filtro = new QueryGEDTO();
            filtro.setMostrarInfoSystem(Boolean.TRUE);

            List<QueryGEDTO> listQuery = queryGEBusiness.find(filtro);
            List<QueryGEDTO> listQueryNoPeriodo = new ArrayList<>();
            List<QueryGEDTO> listQueryPeriodo = new ArrayList<>();

            if (listQuery != null && !listQuery.isEmpty()) {

                for (QueryGEDTO queryLoop : listQuery) {
                    if (StringUtils.isBlank(queryLoop.getTxtParam()) || !queryLoop.getTxtParam().contains(KEY_COD_PERIODO))
                        listQueryNoPeriodo.add(queryLoop);
                    else
                        listQueryPeriodo.add(queryLoop);
                }

                if (!listQueryPeriodo.isEmpty()) {
                    List<PeriodosBIDTO> periodos = periodosBIBusiness.obtenerPeriodoActual(null);

                    if (periodos != null && !periodos.isEmpty()) {

                        for (PeriodosBIDTO p : periodos) {

                            HashMap<String, Object> map = new HashMap<>();
                            map.put(KEY_COD_PERIODO, p.getId());
                            map.put(KEY_USER_NAME, JSFUtils.instance.getUser().getUsername());

                            QueryThread qth = new QueryThread(dsManager.getDataSource().getConnection(), listQueryPeriodo, map);

                            qth.addListener(new QueryTHAction() {
                                @Override
                                public void stopAction() {
                                }

                                @Override
                                public void processResult(QueryGEDTO info, QueryInfoDTO dto, int estado) {
                                    SystemBean.this.proceso(info, dto, estado, p);
                                }
                            });

                            qth.run();
                        }
                    }
                }

                if (!listQueryNoPeriodo.isEmpty()) {

                    HashMap<String, Object> map = new HashMap<>();
                    map.put(KEY_USER_NAME, JSFUtils.instance.getUser().getUsername());

                    QueryThread qth = new QueryThread(dsManager.getDataSource().getConnection(), listQueryNoPeriodo, map);

                    qth.addListener(new QueryTHAction() {
                        @Override
                        public void stopAction() {
                        }

                        @Override
                        public void processResult(QueryGEDTO info, QueryInfoDTO dto, int estado) {
                            SystemBean.this.proceso(info, dto, estado, null);
                        }
                    });

                    qth.run();
                }
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
        }
    }

    private void proceso(QueryGEDTO info, QueryInfoDTO datos, int estado, PeriodosBIDTO periodo) {

        if (datos != null) {
            ResultadosQuery rsQuery = new ResultadosQuery();

            if (periodo == null)
                rsQuery.setTitulo(StringUtils.trim(info.getName()));
            else
                rsQuery.setTitulo(StringUtils.trim(info.getName()) + " # " + periodo.toString());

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

            this.resultadosQuery.add(0, rsQuery);
        }
    }

    public void irAIncidencia(ActionEvent evt) {
        outcome = null;
        String codIncidencia = evt.getComponent().getAttributes().get("codIncidencia").toString();
        if (codIncidencia != null) {
            outcome = StaticRed.ALTA_INCIDENCIA + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "=" + codIncidencia
                    + StaticRed.AND + AttributeEnum.BACK_HOME.name().toLowerCase() + "=1";
        }
    }

    public void irACliente(ActionEvent evt) {
        outcome = null;
        String codCliente = evt.getComponent().getAttributes().get("codCliente").toString();
        if (codCliente != null) {
            outcome = StaticRed.SERVICIOS_CLIENTE + "?faces-redirect=true&amp;" + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + codCliente;
        }
    }

    public void irAAbonado(ActionEvent evt) {
        outcome = null;
        String codAbonado = evt.getComponent().getAttributes().get("codAbonado").toString();
        if (codAbonado != null) {
            outcome = StaticRed.EDITAR_ABONADO + "?faces-redirect=true&amp;id=" + codAbonado;
        }
    }

    public String redireccionar() {
        return outcome;
    }

    public ISSHBusiness getSshBusiness() {
        return sshBusiness;
    }

    public void setSshBusiness(ISSHBusiness sshBusiness) {
        this.sshBusiness = sshBusiness;
    }

    public Map<Long, String> getCarriers() {
        return carriers;
    }

    public void setCarriers(Map<Long, String> carriers) {
        this.carriers = carriers;
    }

    public List<DiskDTO> getDiscos() {
        return discos;
    }

    public void setDiscos(List<DiskDTO> discos) {
        this.discos = discos;
    }

    public List<DiskDTO> getTablespaces() {
        return tablespaces;
    }

    public void setTablespaces(List<DiskDTO> tablespaces) {
        this.tablespaces = tablespaces;
    }

    public boolean isIniciado() {
        return iniciado;
    }

    public void setIniciado(boolean iniciado) {
        this.iniciado = iniciado;
    }

    public IQueryGEBusiness getQueryGEBusiness() {
        return queryGEBusiness;
    }

    public void setQueryGEBusiness(IQueryGEBusiness queryGEBusiness) {
        this.queryGEBusiness = queryGEBusiness;
    }

    public DataSourceTransactionManager getDsManager() {
        return dsManager;
    }

    public void setDsManager(DataSourceTransactionManager dsManager) {
        this.dsManager = dsManager;
    }

    public List<ResultadosQuery> getResultadosQuery() {
        return resultadosQuery;
    }

    public void setResultadosQuery(List<ResultadosQuery> resultadosQuery) {
        this.resultadosQuery = resultadosQuery;
    }

    public IPeriodosBIBusiness getPeriodosBIBusiness() {
        return periodosBIBusiness;
    }

    public void setPeriodosBIBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        this.periodosBIBusiness = periodosBIBusiness;
    }

    public boolean isMostrarInfoDisco() {
        return mostrarInfoDisco;
    }

    public boolean isMostrarInfoTableSpaces() {
        return mostrarInfoTableSpaces;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }
}

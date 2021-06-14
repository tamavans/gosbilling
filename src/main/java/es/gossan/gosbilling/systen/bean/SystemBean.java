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

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.jsf.converter.DecimalNumberConverter;
import es.gossan.core.jsf.table.ColumnModel;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.facturas.bi.business.IPeriodosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.PeriodosBIDTO;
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

    private Map<Long, String> carriers;
    private List<DiskDTO> discos = null;
    private List<DiskDTO> tablespaces = null;
    private List<ResultadosQuery> datosLlamadas = null;

    private boolean iniciado = false;

    public SystemBean() {
    }

    @Override
    public void init() {
        discos = new ArrayList<>();
        tablespaces = new ArrayList<>();
        carriers = new HashMap<>();
    }

    public void lazyLoad() {
        loadDiskData();
        loadTableSpaceData();
        llamadas();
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

    public void llamadas() {

        datosLlamadas = new ArrayList<>();

        try {
            QueryGEDTO filtro = new QueryGEDTO();
            filtro.setMostrarInfoSystem(Boolean.TRUE);
            List<QueryGEDTO> list = queryGEBusiness.find(filtro);
            if (list != null && !list.isEmpty()) {

                List<PeriodosBIDTO> periodos = periodosBIBusiness.obtenerPeriodoActual(null);
                if (periodos != null && !periodos.isEmpty()) {
                    for (PeriodosBIDTO p : periodos) {
                        HashMap<String, Object> map = new HashMap<String, Object>();
                        map.put("COD_PERIODO", p.getId());
                        QueryThread qth = new QueryThread(dsManager.getDataSource().getConnection(), list, map);
                        map = null;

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
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
        }

    }

    private void proceso(QueryGEDTO info, QueryInfoDTO datos, int estado, PeriodosBIDTO p) {

        if (datos != null) {
            ResultadosQuery rsQuery = new ResultadosQuery();
            rsQuery.setTitulo(StringUtils.trim(info.getName()) + " # " + p.toString());
            rsQuery.setDescription(StringUtils.trim(info.getDescription()));
            if (datos.getError() == 0) {
                if (datos.getDatos() != null) {
                    List<ColumnModel> columns = new ArrayList<ColumnModel>();

                    for (String key : info.getTxtField().split(",")) {
                        columns.add(new ColumnModel(key, key));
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

            this.datosLlamadas.add(0, rsQuery);
        }
    }

    // private void llamadasOld() {
    // try {
    // llamadas = new ArrayList<>();
    // DiskDTO item = null;
    // Map<String, LlamadaRADTO> totales = toMap(llamadaRABusiness.llamadasTotalesMesPorOperador(null));
    // List<LlamadaRADTO> ayer = llamadaRABusiness.llamadasDeAyerPorOperador(null);
    // List<Long> leidos = new ArrayList<>();
    //
    // DecimalNumberConverter formatter = new DecimalNumberConverter();
    // LlamadaRADTO t = null;
    //
    // if (ayer != null && !ayer.isEmpty()) {
    // // carrier dia de ayer
    // for (LlamadaRADTO ll : ayer) {
    // item = new DiskDTO();
    // if (carriers.containsKey(ll.getCodCarrier())) {
    // item.setName(carriers.get(ll.getCodCarrier()));
    // } else {
    // if (99 == ll.getCodCarrier().intValue()) {
    // if (ll.getTipoLlamada().getId().intValue() == 10) {
    // item.setName("CABLEMOVIL");
    // } else {
    // if (ll.getTipoLlamada().getId().intValue() == 11) {
    // item.setName("IONMOBILE");
    // } else {
    // if (ll.getTipoLlamada().getId().intValue() == 13) {
    // item.setName("MASMOVIL");
    // } else {
    // item.setName(getKeyMap(ll));
    // }
    // }
    // }
    // } else {
    // item.setName(String.valueOf(ll.getCodCarrier()));
    // }
    // }
    // item.setLibre(String.valueOf(ll.getId()));
    //
    // t = totales.get(getKeyMap(ll));
    // if (t != null) {
    // item.setOcupado(formatter.getAsString(null, null, t.getId()));
    // item.setTotal(String.valueOf(t.getId()));
    // }
    // llamadas.add(item);
    // leidos.add(ll.getCodCarrier());
    // }
    // }
    //
    // // recorremmos totales del mes por si no hubiera ninguno de ayer
    // for (String key : totales.keySet()) {
    // if (!leidos.contains(key)) {
    // item = new DiskDTO();
    // if (carriers.containsKey(key)) {
    // item.setName(carriers.get(key));
    // } else {
    // item.setName(String.valueOf(key));
    // }
    // item.setLibre("-");
    //
    // t = totales.get(key);
    // if (t != null) {
    // item.setOcupado(formatter.getAsString(null, null, t.getId()));
    // item.setTotal(String.valueOf(t.getId()));
    // }
    // llamadas.add(item);
    // leidos.add(key);
    // }
    // }
    //
    // if (carriers != null) {
    // // recorremos totoles del sistema xsi no hubiera ningúno del mes
    // for (Long key : carriers.keySet()) {
    // if (!leidos.contains(key)) {
    // item = new DiskDTO();
    // item.setName(carriers.get(key));
    // item.setLibre("-");
    //
    // t = totales.get(key);
    // if (t != null) {
    // item.setOcupado(formatter.getAsString(null, null, t.getId()));
    // item.setTotal(String.valueOf(t.getId()));
    // }
    // llamadas.add(item);
    // leidos.add(key);
    // }
    // }
    // }
    //
    // } catch (BusinessException e) {
    // logger.error(e.getMessage(), e);
    // FacesContext.getCurrentInstance().addMessage(null,
    // new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
    // }
    // }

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

    public List<ResultadosQuery> getDatosLlamadas() {
        return datosLlamadas;
    }

    public void setDatosLlamadas(List<ResultadosQuery> datosLlamadas) {
        this.datosLlamadas = datosLlamadas;
    }

    public IPeriodosBIBusiness getPeriodosBIBusiness() {
        return periodosBIBusiness;
    }

    public void setPeriodosBIBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        this.periodosBIBusiness = periodosBIBusiness;
    }
}

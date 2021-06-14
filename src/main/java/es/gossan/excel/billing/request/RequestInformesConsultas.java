package es.gossan.excel.billing.request;

import java.util.List;
import java.util.Map;

import es.gossan.excel.RequestExcel;
import es.gossan.gosbilling.query.ge.dto.QueryGEDTO;

public class RequestInformesConsultas extends RequestExcel {

    private List<Map<String, String>> list = null;
    private QueryGEDTO queryInfo;

    public RequestInformesConsultas() {
    }

    /**
     * @return the list
     */
    public List<Map<String, String>> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<Map<String, String>> list) {
        this.list = list;
    }

    /**
     * @return the queryInfo
     */
    public QueryGEDTO getQueryInfo() {
        return queryInfo;
    }

    /**
     * @param queryInfo
     *            the queryInfo to set
     */
    public void setQueryInfo(QueryGEDTO queryInfo) {
        this.queryInfo = queryInfo;
    }

}

package es.gossan.gosbilling.process.dto;

import java.util.List;

import es.gossan.gosbilling.param.re.reporting.dto.FieldItemDTO;

public class PIConfigDTO {

    private String query;
    private List<FieldItemDTO> control;
    private List<FieldItemDTO> params;

    public PIConfigDTO() {
    }

    /**
     * @return the query
     */
    public String getQuery() {
        return query;
    }

    /**
     * @param query
     *            the query to set
     */
    public void setQuery(String query) {
        this.query = query;
    }

    /**
     * @return the control
     */
    public List<FieldItemDTO> getControl() {
        return control;
    }

    /**
     * @param control
     *            the control to set
     */
    public void setControl(List<FieldItemDTO> control) {
        this.control = control;
    }

    /**
     * @return the params
     */
    public List<FieldItemDTO> getParams() {
        return params;
    }

    /**
     * @param params
     *            the params to set
     */
    public void setParams(List<FieldItemDTO> params) {
        this.params = params;
    }

}

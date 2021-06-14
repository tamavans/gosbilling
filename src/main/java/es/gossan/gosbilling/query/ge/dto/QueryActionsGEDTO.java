package es.gossan.gosbilling.query.ge.dto;

import es.gossan.core.dto.BasicDTO;

public class QueryActionsGEDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -6666594368880291813L;

    private QueryGEDTO query;
    private ActionGEDTO action;

    public QueryActionsGEDTO() {

    }

    public QueryActionsGEDTO(QueryGEDTO query) {
        this.query = query;
    }

    public QueryGEDTO getQuery() {
        return query;
    }

    public void setQuery(QueryGEDTO query) {
        this.query = query;
    }

    public ActionGEDTO getAction() {
        return action;
    }

    public void setAction(ActionGEDTO action) {
        this.action = action;
    }
}
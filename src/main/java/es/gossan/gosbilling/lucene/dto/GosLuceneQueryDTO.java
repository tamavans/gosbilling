package es.gossan.gosbilling.lucene.dto;

import java.io.Serializable;

public class GosLuceneQueryDTO implements Serializable {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -6689898399059382405L;

    private String queryString;

    public GosLuceneQueryDTO() {
    }

    public GosLuceneQueryDTO(String queryString) {
        this.queryString = queryString;
    }

    /**
     * @return the queryString
     */
    public String getQueryString() {
        return queryString;
    }

    /**
     * @param queryString
     *            the queryString to set
     */
    public void setQueryString(String queryString) {
        this.queryString = queryString;
    }

}

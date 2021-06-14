package es.gossan.core.user.bean;

import java.io.Serializable;

public class DomainDTO implements Serializable {

    /**
     * serializable
     */
    private static final long serialVersionUID = 2302474906078254147L;

    private Long id;
    private String name;
    private Integer df;

    public DomainDTO() {
    }

    public DomainDTO(Long id) {
        this.id = id;
    }

    /**
     * @return the id
     */
    public final Long getId() {
        return id;
    }

    /**
     * @param id
     *            the id to set
     */
    public final void setId(Long id) {
        this.id = id;
    }

    /**
     * @return the name
     */
    public final String getName() {
        return name;
    }

    /**
     * @param name
     *            the name to set
     */
    public final void setName(String name) {
        this.name = name;
    }

    /**
     * @return the df
     */
    public final Integer getDf() {
        return df;
    }

    /**
     * @param df
     *            the df to set
     */
    public final void setDf(Integer df) {
        this.df = df;
    }

}

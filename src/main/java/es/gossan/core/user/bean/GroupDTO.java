/**
 * 
 */
package es.gossan.core.user.bean;

import java.io.Serializable;

/**
 * @author jmsanchezmartagon
 * 
 */
public class GroupDTO implements Serializable {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -5776580717317251497L;

    /**
     * identificador
     */
    private Long id;

    /**
     * nombre del grupo
     */
    private String group;

    /**
     * autorización
     */
    private String authority;

    public GroupDTO() {
    }

    /**
     * GroupDTO
     * 
     * @param id
     *            identificador del grupo
     * @param group
     *            nombre
     * @param authority
     *            autorización.
     */
    public GroupDTO(Long id, String group, String authority) {
        this.id = id;
        this.group = group;
        this.authority = authority;
    }

    /**
     * @return the id
     */
    public Long getId() {
        return id;
    }

    /**
     * @param id
     *            the id to set
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * @return the group
     */
    public String getGroup() {
        return group;
    }

    /**
     * @param group
     *            the group to set
     */
    public void setGroup(String group) {
        this.group = group;
    }

    /**
     * @return the authority
     */
    public String getAuthority() {
        return authority;
    }

    /**
     * @param authority
     *            the authority to set
     */
    public void setAuthority(String authority) {
        this.authority = authority;
    }

}

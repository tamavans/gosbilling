/**
 * 
 */
package es.gossan.core.user.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

/**
 * @author jmsanchezmartagon
 * 
 */
public class WrapperUserNode implements Serializable {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -6552527377550440520L;

    /**
     * número de caracteres máximos que muestra el campo sumary.
     */
    private static final int MAX_SUMARY = 20;

    /**
     * terminación
     */
    private static final String TERMINACION = ", ";

    private boolean user;
    private boolean group;
    private boolean authority;
    private List<String> sumary;
    private UserNodeData data;

    public WrapperUserNode() {
    }

    public WrapperUserNode(boolean user, boolean group, boolean authority, UserNodeData data) {
        this.user = user;
        this.group = group;
        this.authority = authority;
        this.data = data;
    }

    public void addSumary(String txt) {
        if (sumary == null) {
            sumary = new ArrayList<String>();
            sumary.add(txt);
        } else {
            if (!sumary.contains(txt)) {
                sumary.add(txt);
            }
        }
    }

    /**
     * @return the user
     */
    public boolean isUser() {
        return user;
    }

    /**
     * @param user
     *            the user to set
     */
    public void setUser(boolean user) {
        this.user = user;
    }

    /**
     * @return the group
     */
    public boolean isGroup() {
        return group;
    }

    /**
     * @param group
     *            the group to set
     */
    public void setGroup(boolean group) {
        this.group = group;
    }

    /**
     * @return the authority
     */
    public boolean isAuthority() {
        return authority;
    }

    /**
     * @param authority
     *            the authority to set
     */
    public void setAuthority(boolean authority) {
        this.authority = authority;
    }

    /**
     * @return the data
     */
    public UserNodeData getData() {
        return data;
    }

    /**
     * @param data
     *            the data to set
     */
    public void setData(UserNodeData data) {
        this.data = data;
    }

    /**
     * @return the sumary
     */
    public String getSumary() {

        StringBuilder sbuild = new StringBuilder();
        String cadena = null;

        if (sumary != null && !sumary.isEmpty()) {
            for (String item : sumary) {
                sbuild.append(item).append(TERMINACION);
                if (sbuild.length() > MAX_SUMARY) {
                    break;
                }
            }

            cadena = sbuild.substring(0, sbuild.length() - TERMINACION.length()).trim();
            if (cadena.length() > MAX_SUMARY) {
                cadena = cadena.substring(0, MAX_SUMARY - 3);
                if (StringUtils.equals(" ", "" + cadena.charAt(cadena.length() - 1))) {
                    cadena = cadena.substring(0, cadena.length() - 2);

                } else {
                    if (StringUtils.equals(",", "" + cadena.charAt(cadena.length() - 1))) {
                        cadena.substring(0, cadena.length() - 2);
                    }
                }
                return cadena + "...";
            } else {
                return cadena;
            }
        }
        return "";

    }

}

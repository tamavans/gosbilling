/**
 * 
 */
package es.gossan.core.user.bean;

import java.io.Serializable;

import org.apache.commons.lang3.StringUtils;

/**
 * 
 * Contiene los datos de una fila para el buscador de la tabla de resultados.
 * 
 * @author jmsanchezmartagon
 * 
 */
public class UserNodeData implements Serializable {

    /**
     * serial uid.
     */
    private static final long serialVersionUID = 937747082985848284L;

    /**
     * nombre del usuario.
     */
    private String name;

    /**
     * nombre del grupo al que pertenece
     */
    private String groupName;

    /**
     * Autorizaciones del usuario.
     */
    private String perm;

    /**
     * Indicador de usuario activo.
     */
    private Boolean enable;
    private Integer enteroEnable;

    /**
     * Punto de acceso a la aplicación
     */
    private String access;

    /**
     * personalName
     */
    private String personalName;

    /**
     * passwd
     */
    private String passwd;

    /**
     * repasswd
     */
    private String repasswd;

    /**
     * oldPasswd
     */
    private String oldPasswd;

    private boolean authAzureActiveDirectory; // Indica si la autenticación del usuario se realiza desde AAD

    private boolean systemUser; // Indica si es usuario de sistemas

    /**
     * Constructor vacio
     */
    public UserNodeData() {
    }

    /**
     * constructor para filtros
     * 
     * @param name
     * @param enable
     * @param accessPoint
     */
    public UserNodeData(String name, Boolean enable, String accessPoint) {
        this.name = name;
        this.enable = enable;
        this.access = accessPoint;
    }

    /**
     * Datos de usuario.
     * 
     * @param username
     *            nombre de usuario
     * @param group
     *            nombre del grupo
     * @param permission
     *            autorizaciones
     * @param enable
     *            activo
     * @param accessPoint
     *            punto de acceso a la aplicación
     */
    public UserNodeData(String name, String group, String permission, Boolean enable, String accessPoint) {
        this.name = name;
        this.groupName = group;
        this.perm = permission;
        this.enable = enable;
        this.access = accessPoint;
    }

    public UserNodeData(String name, String group, String permission, Boolean enable, String accessPoint, String personalName,
            boolean authAzureActiveDirectory) {
        this(name, group, permission, enable, accessPoint);
        this.personalName = personalName;
        this.authAzureActiveDirectory = authAzureActiveDirectory;
    }

    public UserNodeData(String name, String group, String permission, Boolean enable, String accessPoint, String personalName,
            boolean authAzureActiveDirectory, boolean systemUser) {
        this(name, group, permission, enable, accessPoint);
        this.personalName = personalName;
        this.authAzureActiveDirectory = authAzureActiveDirectory;
        this.systemUser = systemUser;
    }

    /**
     * @return the perm
     */
    public String getPerm() {
        return perm;
    }

    /**
     * @param perm
     *            the perm to set
     */
    public void setPerm(String perm) {
        this.perm = perm;
    }

    /**
     * @return the enable
     */
    public Boolean getEnable() {
        return enable;
    }

    /**
     * @param enable
     *            the enable to set
     */
    public void setEnable(Boolean enable) {
        this.enable = enable;
    }

    /**
     * @return the access
     */
    public String getAccess() {
        return access;
    }

    /**
     * @param access
     *            the access to set
     */
    public void setAccess(String access) {
        this.access = access;
    }

    /**
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * @param name
     *            the name to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * @return the groupName
     */
    public String getGroupName() {
        return groupName;
    }

    /**
     * @param groupName
     *            the groupName to set
     */
    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    /**
     * @return the personalName
     */
    public String getPersonalName() {
        return personalName;
    }

    /**
     * @param personalName
     *            the personalName to set
     */
    public void setPersonalName(String personalName) {
        this.personalName = personalName;
    }

    /**
     * @return the passwd
     */
    public String getPasswd() {
        return passwd;
    }

    /**
     * @param passwd
     *            the passwd to set
     */
    public void setPasswd(String passwd) {
        this.passwd = passwd;
    }

    /**
     * @return the repasswd
     */
    public String getRepasswd() {
        return repasswd;
    }

    /**
     * @param repasswd
     *            the repasswd to set
     */
    public void setRepasswd(String repasswd) {
        this.repasswd = repasswd;
    }

    /**
     * @return the oldPasswd
     */
    public String getOldPasswd() {
        return oldPasswd;
    }

    /**
     * @param oldPasswd
     *            the oldPasswd to set
     */
    public void setOldPasswd(String oldPasswd) {
        this.oldPasswd = oldPasswd;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean equals(Object o) {
        if (o == null) {
            return false;
        } else {
            if (o == this) {
                return true;
            } else {

                if (o.hashCode() != this.hashCode()) {
                    return false;
                } else {
                    UserNodeData user = (UserNodeData) o;
                    return StringUtils.endsWith(this.access, user.access)
                            && (this.enable != null && this.enable.equals(user.getEnable()) || this.enable == user.enable)
                            && StringUtils.equals(this.groupName, user.groupName) && StringUtils.equals(this.name, user.name)
                            && StringUtils.equals(this.perm, user.perm) && StringUtils.equals(this.personalName, user.personalName);
                }
            }
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        int hash = 7;
        hash = 31 * hash + (this.access == null ? 0 : this.access.hashCode());
        hash = 31 * hash + (this.enable == null ? 0 : this.enable.hashCode());
        hash = 31 * hash + (this.groupName == null ? 0 : this.groupName.hashCode());
        hash = 31 * hash + (this.name == null ? 0 : this.name.hashCode());
        hash = 31 * hash + (this.perm == null ? 0 : this.perm.hashCode());
        hash = 31 * hash + (this.personalName == null ? 0 : this.personalName.hashCode());

        return hash;
    }

    /**
     * @return the enteroEnable
     */
    public Integer getEnteroEnable() {
        return enteroEnable;
    }

    /**
     * @param enteroEnable
     *            the enteroEnable to set
     */
    public void setEnteroEnable(Integer enteroEnable) {
        this.enteroEnable = enteroEnable;
    }

    public boolean getAuthAzureActiveDirectory() {
        return authAzureActiveDirectory;
    }

    public void setAuthAzureActiveDirectory(boolean authAzureActiveDirectory) {
        this.authAzureActiveDirectory = authAzureActiveDirectory;
    }

    public boolean getSystemUser() {
        return systemUser;
    }

    public void setSystemUser(boolean systemUser) {
        this.systemUser = systemUser;
    }

}

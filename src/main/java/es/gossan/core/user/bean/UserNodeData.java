package es.gossan.core.user.bean;

import java.io.Serializable;

import org.apache.commons.lang3.StringUtils;

public class UserNodeData implements Serializable {

    private static final long serialVersionUID = 937747082985848284L;

    /**
     * Nombre del usuario.
     */
    private String name;

    /**
     * Nombre del grupo al que pertenece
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
    private String personalName;
    private String passwd;
    private String repasswd;
    private String oldPasswd;
    private boolean authAzureActiveDirectory; // Indica si la autenticación del usuario se realiza desde AAD
    private boolean systemUser; // Indica si es usuario de sistemas

    /**
     * Constructor vacio
     */
    public UserNodeData() {
    }

    /**
     * Constructor para filtros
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

    public String getPerm() {
        return perm;
    }

    public void setPerm(String perm) {
        this.perm = perm;
    }

    public Boolean getEnable() {
        return enable;
    }

    public void setEnable(Boolean enable) {
        this.enable = enable;
    }

    public String getAccess() {
        return access;
    }

    public void setAccess(String access) {
        this.access = access;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public String getPersonalName() {
        return personalName;
    }

    public void setPersonalName(String personalName) {
        this.personalName = personalName;
    }

    public String getPasswd() {
        return passwd;
    }

    public void setPasswd(String passwd) {
        this.passwd = passwd;
    }

    public String getRepasswd() {
        return repasswd;
    }

    public void setRepasswd(String repasswd) {
        this.repasswd = repasswd;
    }

    public String getOldPasswd() {
        return oldPasswd;
    }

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

    public Integer getEnteroEnable() {
        return enteroEnable;
    }

    public void setEnteroEnable(Integer enteroEnable) {
        this.enteroEnable = enteroEnable;
    }

    public boolean getAuthAzureActiveDirectory() {
        return authAzureActiveDirectory;
    }

    public void setAuthAzureActiveDirectory(boolean authAzureActiveDirectory) {
        this.authAzureActiveDirectory = authAzureActiveDirectory;
    }

    public boolean isSystemUser() {
        return systemUser;
    }

    public void setSystemUser(boolean systemUser) {
        this.systemUser = systemUser;
    }

}

package es.gossan.gosbilling.process.dto;

import java.util.List;

public class ProcessDTO {

    private String user;
    private String passwd;
    private String server;
    private int port;

    private List<String> datos;
    private List<STRegCargos> cargos;

    public ProcessDTO() {
    }

    /**
     * @return the user
     */
    public String getUser() {
        return user;
    }

    /**
     * @param user
     *            the user to set
     */
    public void setUser(String user) {
        this.user = user;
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
     * @return the server
     */
    public String getServer() {
        return server;
    }

    /**
     * @param server
     *            the server to set
     */
    public void setServer(String server) {
        this.server = server;
    }

    /**
     * @return the port
     */
    public int getPort() {
        return port;
    }

    /**
     * @param port
     *            the port to set
     */
    public void setPort(int port) {
        this.port = port;
    }

    /**
     * @return the datos
     */
    public List<String> getDatos() {
        return datos;
    }

    /**
     * @param datos
     *            the datos to set
     */
    public void setDatos(List<String> datos) {
        this.datos = datos;
    }

    /**
     * @return the cargos
     */
    public List<STRegCargos> getCargos() {
        return cargos;
    }

    /**
     * @param cargos
     *            the cargos to set
     */
    public void setCargos(List<STRegCargos> cargos) {
        this.cargos = cargos;
    }

}

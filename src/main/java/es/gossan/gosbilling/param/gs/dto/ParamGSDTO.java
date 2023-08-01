package es.gossan.gosbilling.param.gs.dto;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.dto.BasicDTO;

public class ParamGSDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 8982296192390976578L;

    private String key;
    private TipoGSEnum tipo;
    private String token;
    private String valor;
    private String descripcion;
    private Integer itipo;

    public ParamGSDTO() {
    }

    /**
     * @return the key
     */
    public String getKey() {
        return key;
    }

    /**
     * @param key
     *            the key to set
     */
    public void setKey(String key) {
        this.key = key;
    }

    /**
     * @return the tipo
     */
    public TipoGSEnum getTipo() {
        return tipo;
    }

    /**
     * @param tipo
     *            the tipo to set
     */
    public void setTipo(int tipo) {
        this.tipo = TipoGSEnum.inverse(tipo);
        this.itipo = tipo;
    }

    /**
     * @return the token
     */
    public String getToken() {
        return token;
    }

    /**
     * @param token
     *            the token to set
     */
    public void setToken(String token) {
        this.token = token;
    }

    /**
     * @return the valor
     */
    public String getValor() {
        return valor;
    }

    /**
     * @return the valorMultiple
     */
    public String[] getValorMultiple() {
        if (StringUtils.isBlank(getValor()))
            return null;
        if (!StringUtils.isBlank(getToken()) && getTipo() != null && getTipo().getValue() == TipoGSEnum.MULTIPLE.getValue()) {
            return getValor().split(getToken());
        } else {
            return new String[] { getValor() };
        }
    }

    /**
     * @param valor
     *            the valor to set
     */
    public void setValor(String valor) {
        this.valor = valor;
    }

    /**
     * @return the descripcion
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * @param descripcion
     *            the descripcion to set
     */
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    /**
     * @return the itipo
     */
    public Integer getItipo() {
        return itipo;
    }

    /**
     * @param itipo
     *            the itipo to set
     */
    public void setItipo(Integer itipo) {
        setTipo(itipo);
    }

}
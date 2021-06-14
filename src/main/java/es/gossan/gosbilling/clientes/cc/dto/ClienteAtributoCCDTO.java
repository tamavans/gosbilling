package es.gossan.gosbilling.clientes.cc.dto;

import java.text.SimpleDateFormat;
import java.util.Date;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.dto.BasicDTO;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.param.cc.dto.AtributosDTO;

public class ClienteAtributoCCDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 6324680070355126599L;

    // COD_CLIENTE
    private ClienteCCDTO cliente;
    // COD_ATRIBUTO
    private AtributosDTO atributo;

    // COD_SEC --> id;
    // TXT_VALOR --> name;
    // FEC_VALOR
    private Date fecValor;
    // FEC_SISTEMA
    private Date fecSistema;
    private String username;
    private SimpleDateFormat sdf = null;

    // solo para mostrar en pantalla de servicios de clientes
    private transient String styleTitle;
    private transient String styleValue;

    public ClienteAtributoCCDTO() {
        cliente = new ClienteCCDTO();
        atributo = new AtributosDTO();
    }

    public ClienteAtributoCCDTO(ClienteCCDTO cliente) {
        this(cliente, new AtributosDTO());
    }

    public ClienteAtributoCCDTO(ClienteCCDTO cliente, AtributosDTO atributo) {
        this.cliente = cliente;
        this.atributo = atributo;
    }

    public ClienteAtributoCCDTO(Long idCliente, Long secCliente, Long idAtributo, Long codSec, String value, Date fecValor) {
        this(idCliente, secCliente, idAtributo, codSec, value, fecValor, new Date());
    }

    public ClienteAtributoCCDTO(Long idCliente, Long secCliente, Long idAtributo, Long codSec, String value, Date fecValor, Date fsys) {
        cliente = new ClienteCCDTO();
        cliente.setId(idCliente);
        cliente.setCodSec(secCliente);
        atributo = new AtributosDTO();
        atributo.setId(idAtributo);
        this.setId(codSec);
        this.setName(value);
        this.fecSistema = fsys;
        this.fecValor = fecValor;

    }

    public ClienteAtributoCCDTO setClienteObject(ClienteCCDTO c) {
        cliente = c;
        return this;
    }

    public ClienteAtributoCCDTO setAtributoObject(AtributosDTO a) {
        atributo = a;
        return this;
    }

    public Date getNameDate() {
        if (StringUtils.isBlank(getName())) {
            return null;
        } else {
            try {
                if (sdf == null)
                    sdf = new SimpleDateFormat(UtilsEnum.instance.DATE_FORMAT);
                return sdf.parse(getName());
            } catch (Exception ex) {
                return null;
            }
        }
    }

    public void setNameDate(Date nameDate) {
        if (nameDate == null) {
            setName("");
        } else {
            if (sdf == null)
                sdf = new SimpleDateFormat(UtilsEnum.instance.DATE_FORMAT);
            this.setName(sdf.format(nameDate));
        }
    }

    public String getValue() {
        return this.getName();
    }

    public void setValue(String value) {
        setName(value);
    }

    /**
     * @return the cliente
     */
    public ClienteCCDTO getCliente() {
        return cliente;
    }

    /**
     * @param cliente
     *            the cliente to set
     */
    public void setCliente(ClienteCCDTO cliente) {
        this.cliente = cliente;
    }

    /**
     * @return the atributo
     */
    public AtributosDTO getAtributo() {
        return atributo;
    }

    /**
     * @param atributo
     *            the atributo to set
     */
    public void setAtributo(AtributosDTO atributo) {
        this.atributo = atributo;
    }

    /**
     * @return the fecValor
     */
    public Date getFecValor() {
        return fecValor;
    }

    /**
     * @param fecValor
     *            the fecValor to set
     */
    public void setFecValor(Date fecValor) {
        this.fecValor = fecValor;
    }

    /**
     * @return the fecSistema
     */
    public Date getFecSistema() {
        return fecSistema;
    }

    /**
     * @param fecSistema
     *            the fecSistema to set
     */
    public void setFecSistema(Date fecSistema) {
        this.fecSistema = fecSistema;
    }

    /**
     * @return the username
     */
    public final String getUsername() {
        return username;
    }

    /**
     * @param username
     *            the username to set
     */
    public final void setUsername(String username) {
        this.username = username;
    }

    public String getStyleTitle() {
        return styleTitle;
    }

    public void setStyleTitle(String styleTitle) {
        this.styleTitle = styleTitle;
    }

    public String getStyleValue() {
        return styleValue;
    }

    public void setStyleValue(String styleValue) {
        this.styleValue = styleValue;
    }

    @Override
    public boolean equals(Object other) {
        if (other == null)
            return false;
        if (other == this)
            return true;
        if (!(other instanceof ClienteAtributoCCDTO))
            return false;
        ClienteAtributoCCDTO atr = (ClienteAtributoCCDTO) other;

        if (((atr.getCliente() == null || atr.getCliente().getId() == null) && (cliente == null || cliente.getId() == null))
                || (atr.getCliente() != null && atr.getCliente().getId() != null && this.cliente != null && this.cliente.getId() != null
                        && atr.getCliente().getId().equals(this.getCliente().getId()))) {
            if (((atr.getAtributo() == null || atr.getAtributo().getId() == null) && (atributo == null || atributo.getId() == null))
                    || (atr.getAtributo() != null && atr.getAtributo().getId() != null && this.atributo != null && this.atributo.getId() != null
                            && atr.getAtributo().getId().equals(this.getAtributo().getId()))) {
                return true;
            }
        }

        return false;
    }
}
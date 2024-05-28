package es.gossan.gosbilling.clientes.cc.dto;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Objects;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.dto.BasicDTO;
import es.gossan.core.utils.Constantes;
import es.gossan.gosbilling.param.cc.dto.AtributosDTO;

public class ClienteAtributoCCDTO extends BasicDTO {

    private static final long serialVersionUID = 6324680070355126599L;

    private ClienteCCDTO cliente;
    private AtributosDTO atributo;
    private Date fecValor;
    private Date fecSistema;
    private String username;
    private SimpleDateFormat sdf = null;

    // solo para mostrar en pantalla de servicios de clientes
    private transient String styleTitle;
    private transient String styleValue;

    private Long codPassToken = null; // Para leer
    private Long codPassTokenSave = null; // Para actualizar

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

    public ClienteAtributoCCDTO(AtributosDTO atributo, String value) {
        this(null, atributo, value);
    }

    public ClienteAtributoCCDTO(ClienteCCDTO cliente, AtributosDTO atributo, String value) {
        this.cliente = cliente;
        this.atributo = atributo;
        setValue(value);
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
        this.setValue(value);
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

    /**
     * @deprecated Reemplazar por {@link ClienteAtributoCCDTO#getValueDate()}
     */
    @Deprecated(since = "2024-04-15", forRemoval = true)
    public Date getNameDate() {
        return getValueDate();
    }

    public Date getValueDate() {
        if (StringUtils.isBlank(getValue())) {
            return null;
        } else {
            try {
                if (sdf == null)
                    sdf = new SimpleDateFormat(Constantes.DateFormat.SHORT);
                return sdf.parse(getValue());
            } catch (Exception ex) {
                return null;
            }
        }
    }

    /**
     * @deprecated Reemplazar por {@link ClienteAtributoCCDTO#setValueDate(Date)}
     */
    @Deprecated(since = "2024-04-15", forRemoval = true)
    public void setNameDate(Date nameDate) {
        setValueDate(nameDate);
    }

    public void setValueDate(Date valueDate) {
        if (valueDate == null) {
            setValue("");
        } else {
            if (sdf == null)
                sdf = new SimpleDateFormat(Constantes.DateFormat.SHORT);
            this.setValue(sdf.format(valueDate));
        }
    }

    public ClienteCCDTO getCliente() {
        return cliente;
    }

    public void setCliente(ClienteCCDTO cliente) {
        this.cliente = cliente;
    }

    public AtributosDTO getAtributo() {
        return atributo;
    }

    public void setAtributo(AtributosDTO atributo) {
        this.atributo = atributo;
    }

    public Date getFecValor() {
        return fecValor;
    }

    public void setFecValor(Date fecValor) {
        this.fecValor = fecValor;
    }

    public Date getFecSistema() {
        return fecSistema;
    }

    public void setFecSistema(Date fecSistema) {
        this.fecSistema = fecSistema;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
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

    public final Long getCodPassToken() {
        return codPassToken;
    }

    public final void setCodPassToken(Long codPassToken) {
        this.codPassToken = codPassToken;
    }

    public final Long getCodPassTokenSave() {
        return codPassTokenSave;
    }

    public final void setCodPassTokenSave(Long codPassTokenSave) {
        this.codPassTokenSave = codPassTokenSave;
    }

    /**
     * @deprecated Reemplazar por {@link ClienteAtributoCCDTO#getValue()}
     */
    @Deprecated(since = "2024-04-15", forRemoval = true)
    public String getName() {
        return super.getName();
    }

    /**
     * @deprecated Reemplazar por {@link ClienteAtributoCCDTO#setValue(String)}
     */
    @Deprecated(since = "2024-04-15", forRemoval = true)
    public void setName(String name) {
        super.setName(name);
    }

    public String getValue() {
        return super.getName();
    }

    public void setValue(String value) {
        super.setName(value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cliente, atributo, getValue(), fecValor);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        ClienteAtributoCCDTO clienteAtributo = (ClienteAtributoCCDTO) o;

        return Objects.equals(cliente, clienteAtributo.getCliente()) //
                && Objects.equals(atributo, clienteAtributo.getAtributo()) //
                && Objects.equals(getValue(), clienteAtributo.getValue()) //
                && Objects.equals(fecValor, clienteAtributo.getFecValor());
    }
}
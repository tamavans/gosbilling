package es.gossan.gosbilling.abonado.cc.dto;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Objects;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.dto.BasicDTO;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.param.cc.dto.AtributosDTO;

public class AbonadoAtributoCCDTO extends BasicDTO {

    private static final long serialVersionUID = 2664630087328319745L;

    private AbonadosCCDTO abonado;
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

    public AbonadoAtributoCCDTO() {
    }

    public AbonadoAtributoCCDTO(AbonadosCCDTO abonado) {
        this.abonado = abonado;
    }

    public AbonadoAtributoCCDTO(AtributosDTO atributo) {
        this(null, atributo);
    }

    public AbonadoAtributoCCDTO(AtributosDTO atributo, String value) {
        this(null, atributo, value);
    }

    public AbonadoAtributoCCDTO(AbonadosCCDTO abonado, AtributosDTO atributo) {
        this.abonado = abonado;
        this.atributo = atributo;
    }

    public AbonadoAtributoCCDTO(AbonadosCCDTO abonado, AtributosDTO atributo, String value) {
        this.abonado = abonado;
        this.atributo = atributo;
        setValue(value);
    }

    public AbonadoAtributoCCDTO(Long idAbonado, Long idAtrib, String value) {
        this(idAbonado, idAtrib, null, value, null);
    }

    public AbonadoAtributoCCDTO(Long idAbonado, Long idAtrib, Long idSec, String value, Date fecValor) {
        this.setAbonado(new AbonadosCCDTO());
        this.getAbonado().setId(idAbonado);
        this.setAtributo(new AtributosDTO(idAtrib, null));
        this.setId(idSec);
        this.setValue(value);
        this.fecValor = fecValor;
    }

    public String getValue() {
        return super.getName();
    }

    public void setValue(String value) {
        super.setName(value);
    }

    /**
     * @deprecated Reemplezar por {@link AbonadoAtributoCCDTO#getValue()}
     */
    @Deprecated(since = "2024-04-15", forRemoval = true)
    @Override
    public String getName() {
        return super.getName();
    }

    /**
     * @deprecated Reemplazar por {@link AbonadoAtributoCCDTO#setValue(String)}
     */
    @Deprecated(since = "2024-04-15", forRemoval = true)
    @Override
    public void setName(String name) {
        super.setName(name);
    }

    /**
     * @deprecated Reemplazar por {@link AbonadoAtributoCCDTO#getValueDate()}
     */
    @Deprecated(since = "2024-04-15", forRemoval = true)
    public Date getNameDate() {
        return getValueDate();
    }

    public Date getValueDate() {
        if (StringUtils.isBlank(super.getName())) {
            return null;
        } else {
            try {
                return getSDF().parse(super.getName());
            } catch (Exception ex) {
                return null;
            }
        }
    }

    /**
     * @deprecated Reemplazar por {@link AbonadoAtributoCCDTO#setValue(String)}
     */
    @Deprecated(since = "2024-04-15", forRemoval = true)
    public void setNameDate(Date nameDate) {
        setValueDate(nameDate);
    }

    public void setValueDate(Date valueDate) {
        if (valueDate == null) {
            super.setName("");
        } else {
            super.setName(getSDF().format(valueDate));
        }
    }

    private SimpleDateFormat getSDF() {
        if (sdf == null)
            sdf = new SimpleDateFormat(UtilsEnum.DATE_FORMAT);
        return sdf;
    }

    public AbonadosCCDTO getAbonado() {
        return abonado;
    }

    public void setAbonado(AbonadosCCDTO abonado) {
        this.abonado = abonado;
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

    @Override
    public int hashCode() {
        return Objects.hash(abonado, atributo, getValue(), fecValor);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        AbonadoAtributoCCDTO clienteAtributo = (AbonadoAtributoCCDTO) o;

        return Objects.equals(abonado, clienteAtributo.getAbonado()) //
                && Objects.equals(atributo, clienteAtributo.getAtributo()) //
                && Objects.equals(getValue(), clienteAtributo.getValue()) //
                && Objects.equals(fecValor, clienteAtributo.getFecValor());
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
}
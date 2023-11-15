package es.gossan.gosbilling.abonado.cc.dto;

import java.text.SimpleDateFormat;
import java.util.Date;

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
     * @deprecated Reemplezar por getValue
     */
    @Deprecated
    @Override
    public String getName() {
        return super.getName();
    }

    /**
     * @deprecated Reemplazar por setValue
     */
    @Deprecated
    @Override
    public void setName(String name) {
        super.setName(name);
    }

    /**
     * @deprecated Reemplazar por getValueDate
     */
    @Deprecated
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
     * @deprecated Reemplazar por setValueDate
     */
    @Deprecated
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
            sdf = new SimpleDateFormat(UtilsEnum.instance.DATE_FORMAT);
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
    public boolean equals(Object other) {
        if (other == null)
            return false;
        if (other == this)
            return true;
        if (!(other instanceof AbonadoAtributoCCDTO))
            return false;
        AbonadoAtributoCCDTO atr = (AbonadoAtributoCCDTO) other;

        if (((atr.getAbonado() == null || atr.getAbonado().getId() == null) && (abonado == null || abonado.getId() == null))
                || (atr.getAbonado() != null && atr.getAbonado().getId() != null && this.abonado != null && this.abonado.getId() != null
                        && atr.getAbonado().getId().equals(this.getAbonado().getId()))) {
            if (((atr.getAtributo() == null || atr.getAtributo().getId() == null) && (atributo == null || atributo.getId() == null))
                    || (atr.getAtributo() != null && atr.getAtributo().getId() != null && this.atributo != null && this.atributo.getId() != null
                            && atr.getAtributo().getId().equals(this.getAtributo().getId()))) {
                return true;
            }
        }

        return false;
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
}
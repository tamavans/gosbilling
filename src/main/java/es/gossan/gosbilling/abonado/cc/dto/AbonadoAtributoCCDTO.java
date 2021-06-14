package es.gossan.gosbilling.abonado.cc.dto;

import java.text.SimpleDateFormat;
import java.util.Date;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.dto.BasicDTO;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.param.cc.dto.AtributosDTO;

public class AbonadoAtributoCCDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 2664630087328319745L;

    private AbonadosCCDTO abonado;
    private AtributosDTO atributo;
    private Date fecValor;
    private Date fecSistema;
    private String username;

    private SimpleDateFormat sdf = null;
    /*
     * COD_SEC --> id;
     * 
     * TXT_VALOR --> name;
     */

    // solo para mostrar en pantalla de servicios de clientes
    private transient String styleTitle;
    private transient String styleValue;

    public AbonadoAtributoCCDTO() {
    }

    public AbonadoAtributoCCDTO(AbonadosCCDTO abonado) {
        this.abonado = abonado;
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
        this.setName(value);
        this.fecValor = fecValor;
    }

    public String getValue() {
        return getName();
    }

    public void setValue(String value) {
        setName(value);
    }

    public Date getNameDate() {
        if (StringUtils.isBlank(getName())) {
            return null;
        } else {
            try {
                return getSDF().parse(getName());
            } catch (Exception ex) {
                return null;
            }
        }
    }

    public void setNameDate(Date nameDate) {
        if (nameDate == null) {
            setName("");
        } else {
            this.setName(getSDF().format(nameDate));
        }
    }

    private SimpleDateFormat getSDF() {
        if (sdf == null)
            sdf = new SimpleDateFormat(UtilsEnum.instance.DATE_FORMAT);
        return sdf;
    }

    /**
     * @return the abonado
     */
    public AbonadosCCDTO getAbonado() {
        return abonado;
    }

    /**
     * @param abonado
     *            the abonado to set
     */
    public void setAbonado(AbonadosCCDTO abonado) {
        this.abonado = abonado;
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
    public final Date getFecSistema() {
        return fecSistema;
    }

    /**
     * @param fecSistema
     *            the fecSistema to set
     */
    public final void setFecSistema(Date fecSistema) {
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
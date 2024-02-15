package es.gossan.gosbilling.param.re.reporting.dto;

import java.io.InputStream;
import java.io.Serializable;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.param.re.reporting.parser.FieldTypeParser;

public class FieldItemDTO implements Serializable {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 8920894749128491130L;

    private String value;
    private String name; // nombre del parametro.
    private String id;
    private String label; // etiqueta que se muestra
    private int mode; // 0= texto, 1 = Entero, 2= Decimal, 3 = Fecha, 4 = bool 5 = combo
    private Class<?> clase;
    private List<SelectItem> list;
    private boolean required;
    private boolean subreport;
    private InputStream is = null;

    public FieldItemDTO() {
        mode = 0;
        required = true;
        subreport = false;
    }

    public FieldItemDTO(int id, String name, String value) {
        super();
        this.name = name;
        this.value = value;
        this.id = String.valueOf(id);
    }

    /**
     * @return the dvalue
     */
    public Date getDvalue() {

        if (!StringUtils.isBlank(value)) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                return sdf.parse(value);
            } catch (ParseException e) {
                return null;
            }
        }
        return null;
    }

    /**
     * @param dvalue
     *            the dvalue to set
     */
    public void setDvalue(Date dvalue) {
        if (dvalue != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            value = sdf.format(dvalue);
        } else {
            value = null;
        }
    }

    public boolean validar() {
        if (required && StringUtils.isBlank(value)) {
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                            FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, label)));
            return false;
        }

        if (!required && StringUtils.isBlank(value)) {
            return true;
        }

        if (mode == FieldTypeParser.ENTERO.ordinal()) {
            try {
                Long.parseLong(value);
            } catch (Exception ex) {
                FacesContext.getCurrentInstance().addMessage(
                        null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                                FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_NUM_OBLIGATORIO, label)));
                return false;
            }
        }

        if (clase != null && !StringUtils.isBlank(value)) {
            try {
                if (clase == Integer.class) {
                    Integer.parseInt(value);
                } else {
                    if (clase == Long.class) {
                        Long.parseLong(value);
                    } else {
                        if (clase == BigDecimal.class) {
                            new BigDecimal(value.replace(",", "."));
                        } else {
                            if (clase == Double.class) {
                                Double.parseDouble(value.replace(",", "."));
                            } else {
                                if (clase == Float.class) {
                                    Float.parseFloat(value.replace(",", "."));
                                }

                            }
                        }
                    }
                }
            } catch (Exception ex) {
                if (clase == Integer.class || clase == Long.class) {
                    FacesContext.getCurrentInstance().addMessage(
                            null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                                    FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_NUM_OBLIGATORIO_ENTERO, label)));
                } else {
                    FacesContext.getCurrentInstance().addMessage(
                            null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                                    FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_NUM_OBLIGATORIO_DECIMAL, label)));
                }
                return false;
            }
        }
        return true;
    }

    /**
     * @return the value
     */
    public String getValue() {
        return value;
    }

    /**
     * @param value
     *            the value to set
     */
    public void setValue(String value) {
        this.value = value;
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
     * @return the mode
     */
    public int getMode() {
        return mode;
    }

    /**
     * @param mode
     *            the mode to set
     */
    public void setMode(int mode) {
        this.mode = mode;
    }

    /**
     * @return the list
     */
    public List<SelectItem> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<SelectItem> list) {
        this.list = list;
    }

    /**
     * @return the required
     */
    public boolean isRequired() {
        return required;
    }

    /**
     * @param required
     *            the required to set
     */
    public void setRequired(boolean required) {
        this.required = required;
    }

    /**
     * @return the id
     */
    public String getId() {
        return id;
    }

    /**
     * @param id
     *            the id to set
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * @return the label
     */
    public String getLabel() {
        return label;
    }

    /**
     * @param label
     *            the label to set
     */
    public void setLabel(String label) {
        this.label = label;
    }

    /**
     * @return the clase
     */
    public Class<?> getClase() {
        return clase;
    }

    /**
     * @param clase
     *            the clase to set
     */
    public void setClase(Class<?> clase) {
        this.clase = clase;
    }

    /**
     * @return the subreport
     */
    public boolean isSubreport() {
        return subreport;
    }

    /**
     * @param subreport
     *            the subreport to set
     */
    public void setSubreport(boolean subreport) {
        this.subreport = subreport;
    }

    /**
     * @return the is
     */
    public InputStream getIs() {
        return is;
    }

    /**
     * @param is
     *            the is to set
     */
    public void setIs(InputStream is) {
        this.is = is;
    }

}

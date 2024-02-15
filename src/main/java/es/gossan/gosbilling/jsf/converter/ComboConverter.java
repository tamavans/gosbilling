package es.gossan.gosbilling.jsf.converter;

import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.dto.BasicDTO;

@FacesConverter("es.gossan.converter.combo")
public class ComboConverter implements Converter {

    private static final Logger logger = Logger.getLogger(ComboConverter.class);

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        BasicDTO dto = null;
        if (!StringUtils.isBlank(value)) {
            String[] fields = value.split("#");
            if (fields.length > 1) {
                dto = new BasicDTO() {
                    private static final long serialVersionUID = 317750368302313249L;
                };
                try {
                    dto.setId(Long.parseLong(fields[0]));
                    dto.setName(fields[1]);
                } catch (Exception ex) {
                    logger.warn(ex.getMessage(), ex);
                    dto = null;
                }
            }
        }
        return dto;
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        BasicDTO dto = null;
        String hash = null;
        if (value != null && value instanceof BasicDTO) {
            dto = (BasicDTO) value;
            if (dto.getId() != null && !StringUtils.isBlank(dto.getName())) {
                hash = dto.getId() + "#" + dto.getName();
            }
        }
        return hash;
    }

}

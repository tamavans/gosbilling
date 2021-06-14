package es.gossan.gosbilling.theme.bean;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.utils.GosSystemEnum;

public class ManagerThemeBean {

    private static final String DEFAULT_THEME = "afterwork";
    private static final Logger logger = Logger.getLogger(ManagerThemeBean.class);
    public String value;

    public void init() {
        value = GosSystemEnum.instance.value(GosSystemEnum.PF_THEME);
        if (StringUtils.isBlank(value)) {
            value = DEFAULT_THEME;
        }
    }

    public void saveTheme() {
        if (StringUtils.isBlank(value)) {
            value = DEFAULT_THEME;
        } else {
            logger.info("Cambio de tema a : " + value);
        }
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

}

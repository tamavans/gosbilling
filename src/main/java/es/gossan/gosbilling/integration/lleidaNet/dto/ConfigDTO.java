package es.gossan.gosbilling.integration.lleidaNet.dto;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ConfigDTO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 7107315836286271362L;

    /**
     * Identificador numérico de la configuración del proceso de firma.
     */
    @JsonProperty("config_id")
    String configId;

    /**
     * Nombre de la configuración
     */
    String name;

    /**
     * Estado de la configuración del proceso de firma.</br>
     * Si el valor es "enabled", la configuración está activa y es funcional. Si el valor es "disabled", no se puede usar la configuración.
     */
    String status;

    public ConfigDTO() {

    }

    public final String getConfigId() {
        return configId;
    }

    public final void setConfigId(String configId) {
        this.configId = configId;
    }

    public final String getName() {
        return name;
    }

    public final void setName(String name) {
        this.name = name;
    }

    public final String getStatus() {
        return status;
    }

    public final void setStatus(String status) {
        this.status = status;
    }

}

package es.gossan.gosbilling.incidencias.sp.dto;

import java.util.List;

import es.gossan.core.dto.BasicDTO;

public class PlantillaSPDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 6261903117825715714L;

    private List<PlantillaIncidenciaSPDTO> incidencias;

    public PlantillaSPDTO() {

    }

    public PlantillaSPDTO(Long id) {
        setId(id);
    }

    public PlantillaSPDTO(String name) {
        super.setName(name);
    }

    /**
     * @return the incidencias
     */
    public final List<PlantillaIncidenciaSPDTO> getIncidencias() {
        return incidencias;
    }

    /**
     * @param incidencias
     *            the incidencias to set
     */
    public final void setIncidencias(List<PlantillaIncidenciaSPDTO> incidencias) {
        this.incidencias = incidencias;
    }
}
package es.gossan.gosbilling.validaciones.cc.abonado;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;

import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoAtributoCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.param.cc.dto.AtributosDTO;
import es.gossan.gosbilling.validaciones.cc.ValidarEntidades;

public class ValidarAbonadoParlem implements ValidarEntidades<AbonadosCCDTO> {

    private final Long ATR_FECHA_PARLEM = 8l;

    @Override
    public void validar(AbonadosCCDTO dto) throws RuleException {
        anadirAtributosFecha(dto);
    }

    /**
     * @param dto
     */
    private void anadirAtributosFecha(AbonadosCCDTO dto) {

        if (dto.getFecInstalacion() != null) {
            if (dto.getAtributos() != null && !dto.getAtributos().isEmpty()) {
                boolean encontrado = false;
                for (AbonadoAtributoCCDTO item : dto.getAtributos()) {
                    if (item.getAtributo() != null && item.getAtributo().getId() != null) {
                        if (item.getAtributo().getId().longValue() == ATR_FECHA_PARLEM) {
                            encontrado = true;
                        }
                    }
                }

                if (!encontrado)
                    crearAtributoFecha(dto);

            } else {
                crearAtributoFecha(dto);
            }
        }
    }

    /**
     * @param dto
     */
    private void crearAtributoFecha(AbonadosCCDTO dto) {
        AbonadoAtributoCCDTO atributos = null;
        if (dto.getAtributos() == null) {
            dto.setAtributos(new ArrayList<AbonadoAtributoCCDTO>());
        }
        atributos = new AbonadoAtributoCCDTO();
        atributos.setAbonado(dto);
        atributos.setFecValor(new Date());
        atributos.setAtributo(new AtributosDTO(ATR_FECHA_PARLEM, null));

        atributos.setName(DateTimeFormatter.ofPattern("dd/MM/uuuu")
                .format((dto.getFecInstalacion().toInstant().atZone(ZoneId.systemDefault()).toLocalDate().minusDays(5))));
        dto.getAtributos().add(atributos);
    }

}

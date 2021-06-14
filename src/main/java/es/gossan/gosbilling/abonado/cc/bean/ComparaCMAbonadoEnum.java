package es.gossan.gosbilling.abonado.cc.bean;

import java.util.Comparator;

import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoConsumoMinimoCCDTO;

public enum ComparaCMAbonadoEnum implements Comparator<AbonadoConsumoMinimoCCDTO> {
    instance;

    @Override
    public int compare(AbonadoConsumoMinimoCCDTO o1, AbonadoConsumoMinimoCCDTO o2) {
        if (o1 == null && o2 != null) {
            return -1;
        }

        if (o1 != null && o2 == null) {
            return 1;
        }

        if (o1 == null && o2 == null) {
            return 0;
        }

        return UtilsEnum.instance.compararFechas(o1.getFecDesde(), o2.getFecDesde());
    }
}
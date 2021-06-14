/**
 * 
 */
package es.gossan.gosbilling.abonado.cc.bean;

import java.util.Comparator;

import es.gossan.gosbilling.abonado.cc.dto.AbonadoServicioCCDTO;

/**
 * @author jmsanchezmartagon
 * 
 */
public enum CompararAbonadoServicio implements Comparator<AbonadoServicioCCDTO> {
    instance;

    @Override
    public int compare(AbonadoServicioCCDTO o1, AbonadoServicioCCDTO o2) {
        if (o1 == o2) {
            return 0;
        }
        if (o1 == null && o2 != null) {
            return -1;
        }

        if (o1 != null && o2 == null) {
            return 1;
        }

        if (o1 == null && o2 == null) {
            return 0;
        }

        return compareTxtConcepto(o1.getTxtConcepto(), o2.getTxtConcepto());
    }

    private int compareTxtConcepto(String conceptoA, String conceptoB) {
        if (conceptoA == conceptoB) {
            return 0;
        }

        if (conceptoA == null && conceptoB != null) {
            return -1;
        }

        if (conceptoA != null && conceptoB == null) {
            return 1;
        }

        if (conceptoA == null && conceptoB == null) {
            return 0;
        }

        return conceptoA.compareTo(conceptoB);
    }
}

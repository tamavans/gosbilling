package es.gossan.gosbilling.tarificacion.ra.test;

import java.io.InputStream;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.tarificacion.ra.business.IPlanTarifRABusiness;
import es.gossan.gosbilling.tarificacion.ra.dto.PlanTarifRADTO;
import es.gossan.gosbilling.tarificacion.ra.dto.TipPlanTarifRADTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestPlanTarifario {

    @Autowired(required = true)
    private IPlanTarifRABusiness planTarifRABusiness;

    @Test
    public void exportarPlanTarifario() {
        try {
            PlanTarifRADTO dto = new PlanTarifRADTO();
            dto.setCodPlantarif("1");
            dto.setTipPlanTarifRADTO(new TipPlanTarifRADTO());
            dto.getTipPlanTarifRADTO().setTipPlanTarif("1");
            InputStream is = planTarifRABusiness.exportarPlanTarifario(dto);
            Assert.assertNotNull(is);
        } catch (Exception ex) {
            ex.printStackTrace();
            Assert.assertTrue(false);
        }
    }
}

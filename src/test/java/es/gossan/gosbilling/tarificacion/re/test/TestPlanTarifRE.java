package es.gossan.gosbilling.tarificacion.re.test;

import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.tarificacion.ra.business.IPlanTarifRABusiness;
import es.gossan.gosbilling.tarificacion.ra.dto.PlanTarifRADTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestPlanTarifRE {

    @Autowired(required = true)
    private IPlanTarifRABusiness planTarifREBusiness;

    @Test
    public void t40FindAll() {
        List<PlanTarifRADTO> list = null;
        try {
            list = planTarifREBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<PlanTarifRADTO> list = null;
        try {
            PlanTarifRADTO dto = new PlanTarifRADTO();
            dto.setName("%a%");
            list = planTarifREBusiness.find(dto);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        PlanTarifRADTO item = null;
        try {
            item = new PlanTarifRADTO("1");

            item = planTarifREBusiness.findById(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getName());
    }
}

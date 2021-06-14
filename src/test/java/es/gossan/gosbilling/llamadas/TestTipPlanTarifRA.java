package es.gossan.gosbilling.llamadas;

import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.tarificacion.ra.business.ITipPlanTarifRABusiness;
import es.gossan.gosbilling.tarificacion.ra.dto.TipPlanTarifRADTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestTipPlanTarifRA {

    @Autowired(required = true)
    private ITipPlanTarifRABusiness tipPlanTarifRABusiness;

    @Test
    public void t40Find() {
        List<TipPlanTarifRADTO> list = null;
        try {
            list = tipPlanTarifRABusiness.findAll(null);
            Assert.assertTrue(list != null);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(e.getMessage(), false);
        }
    }
}

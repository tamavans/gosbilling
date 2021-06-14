package es.gossan.gosbilling.llamadas;

import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.llamadas.ra.business.ILlamadaRABusiness;
import es.gossan.gosbilling.llamadas.ra.dto.LlamadaRADTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestLlamadasRA {

    @Autowired(required = true)
    private ILlamadaRABusiness llamadaRABusiness;

    @Test
    public void t40Find() {
        List<LlamadaRADTO> list = null;
        try {
            LlamadaRADTO dto = new LlamadaRADTO();
            dto.setCodPeriodo(11209l);
            list = llamadaRABusiness.find(dto);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(e.getMessage(), false);
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }
}

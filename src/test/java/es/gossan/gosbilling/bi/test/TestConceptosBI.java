/**
 * 
 */
package es.gossan.gosbilling.bi.test;

import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.facturas.bi.business.IConceptosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.ConceptosBIDTO;

/**
 * test para probar rowmapper de mybatis
 * 
 * @author jmsanchezmartagon
 * 
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestConceptosBI {

    @Autowired(required = true)
    private IConceptosBIBusiness conceptosBIBusiness;

    @Test
    public void t40CombosAll() {
        List<ConceptosBIDTO> list = null;
        try {
            list = conceptosBIBusiness.getComboConceptos();
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());

        for (ConceptosBIDTO item : list) {
            Assert.assertNotNull(item.getId());
            Assert.assertNotNull(item.getName());
        }
    }

}

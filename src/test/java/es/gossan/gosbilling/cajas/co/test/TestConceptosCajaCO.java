package es.gossan.gosbilling.cajas.co.test;

import java.util.List;
import java.util.UUID;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.cajas.co.business.IConceptosCajaCOBusiness;
import es.gossan.gosbilling.cajas.co.dto.ConceptosCajaCODTO;

/**
 * Test de cajas
 * 
 * @author jmsanchezmartagon
 * 
 */

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestConceptosCajaCO {

    @Autowired(required = true)
    private IConceptosCajaCOBusiness conceptosCajaCOBusiness;

    @Test
    public void t00Create() {

        ConceptosCajaCODTO item = null;
        try {
            item = conceptosCajaCOBusiness.create(crearItem());
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(e.getMessage(), false);
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
    }

    @Test
    public void t10Update() {
        ConceptosCajaCODTO item = null;
        try {
            item = conceptosCajaCOBusiness.create(crearItem());
            item.setIndDefecto(10l);
            item.setName("Update " + String.valueOf(System.currentTimeMillis()));
            item = conceptosCajaCOBusiness.modify(item);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false);
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
    }

    @Test
    public void t20Delete() {
        ConceptosCajaCODTO item = null;
        try {
            item = conceptosCajaCOBusiness.create(crearItem());
            conceptosCajaCOBusiness.delete(item);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false);
        }

        Assert.assertNotNull(item);
    }

    @Test
    public void t40Find() {
        List<ConceptosCajaCODTO> list = null;
        try {
            ConceptosCajaCODTO dto = new ConceptosCajaCODTO();
            dto.setName("%a%");
            list = conceptosCajaCOBusiness.find(dto);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(e.getMessage(), false);
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    private ConceptosCajaCODTO crearItem() {
        ConceptosCajaCODTO item = new ConceptosCajaCODTO();
        item.setDescription("Descripción: " + UUID.randomUUID().toString());
        item.setName("Caja " + String.valueOf(System.nanoTime()));
        item.setIndDefecto(null);
        return item;
    }
}

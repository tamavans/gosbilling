package es.gossan.gosbilling.cajas.co.test;

import java.util.List;
import java.util.UUID;

import junit.framework.Assert;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.cajas.co.business.ICajasCOBusiness;
import es.gossan.gosbilling.cajas.co.business.IConceptosCajaCOBusiness;
import es.gossan.gosbilling.cajas.co.business.IOperacionesCajaCOBusiness;
import es.gossan.gosbilling.cajas.co.dto.CabecerasCajaCODTO;
import es.gossan.gosbilling.cajas.co.dto.CajasCODTO;
import es.gossan.gosbilling.cajas.co.dto.ConceptosCajaCODTO;
import es.gossan.gosbilling.cajas.co.dto.OperacionesCajaCODTO;

/**
 * Test de cajas
 * 
 * @author jmsanchezmartagon
 * 
 */

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestOperacionesCajaCO {

    @Autowired(required = true)
    private IOperacionesCajaCOBusiness operacionesCajaCOBusiness;

    @Autowired(required = true)
    private ICajasCOBusiness cajasCOBusiness;

    @Autowired(required = true)
    private IConceptosCajaCOBusiness conceptosCajaCOBusiness;

    private CabecerasCajaCODTO cabecera;
    private ConceptosCajaCODTO concepto;

    @Before
    public void init() {
        try {
            cabecera = new CabecerasCajaCODTO();
            CajasCODTO caja = cajasCOBusiness.create(crearCaja());
            cabecera = caja.getCabecera();
            cabecera.setCaja(caja);

            List<ConceptosCajaCODTO> clist = conceptosCajaCOBusiness.find(new ConceptosCajaCODTO(1l));
            if (clist == null || clist.isEmpty()) {
                concepto = new ConceptosCajaCODTO();
                concepto.setName("Concepto para Operaciones");
                concepto.setDescription("Se crea al no encontrar concepto con id 1");
                conceptosCajaCOBusiness.create(concepto);
            } else {
                concepto = clist.get(0);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            Assert.assertTrue(ex.getMessage(), false);
        }
    }

    @Test
    public void t00Create() {
        OperacionesCajaCODTO item = null;
        try {
            item = operacionesCajaCOBusiness.create(crearItem());
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(e.getMessage(), false);
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
    }

    @Test
    public void t20Delete() {
        OperacionesCajaCODTO item = null;
        try {
            item = operacionesCajaCOBusiness.create(crearItem());
            operacionesCajaCOBusiness.delete(item);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false);
        }

        Assert.assertNotNull(item);
    }

    @Test
    public void t40Find() {
        List<OperacionesCajaCODTO> list = null;
        try {
            OperacionesCajaCODTO dto = new OperacionesCajaCODTO();
            dto.setName("%a%");
            list = operacionesCajaCOBusiness.find(dto);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(e.getMessage(), false);
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    private OperacionesCajaCODTO crearItem() {
        OperacionesCajaCODTO item = new OperacionesCajaCODTO();
        item.setCabecera(cabecera);
        item.setConcepto(concepto);
        item.setCodIntroCartera(null);
        item.setFecOperacion(null);
        item.setImpOperacion(3.5d);
        item.setIndOperacion(1);
        item.setDescription("Descripción: " + UUID.randomUUID().toString());
        return item;
    }

    private CajasCODTO crearCaja() {
        CajasCODTO item = new CajasCODTO();
        item.setDescription("Descripción: " + UUID.randomUUID().toString());
        item.setName("Caja Operacion " + String.valueOf(System.nanoTime()));
        item.setIndDefecto(null);
        return item;
    }
}

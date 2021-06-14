package es.gossan.gosbilling.almacen.cc.test;

import java.util.Date;
import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.almacen.cc.business.IIVArticulosCCBusiness;
import es.gossan.gosbilling.almacen.cc.dto.IVArticulosCCDTO;
import es.gossan.gosbilling.facturas.bi.dto.ConceptosBIDTO;

/**
 * test para probar rowmapper de mybatis
 * 
 * @author jmsanchezmartagon
 * 
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestIVArticulo {

    @Autowired(required = true)
    private IIVArticulosCCBusiness ivArticulosCCBusiness;

    @Test
    public void t00Create() {
        IVArticulosCCDTO item = null;
        try {
            item = ivArticulosCCBusiness.create(createArticulo());
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
    }

    /**
     * @return
     */
    private IVArticulosCCDTO createArticulo() {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        IVArticulosCCDTO item = new IVArticulosCCDTO(0L, "TestPrueba" + (new Date()).toString());
        item.setFecActualizacion(new Date());
        item.setImpCoste(1.2d);
        item.setImpLista(1.3d);
        item.setImpVenta(1.4d);
        item.setNumAtributos(12l);
        item.setNumMargen(1.5d);
        item.setNumUmbralMax(120l);
        item.setNumUmbralMin(12l);
        item.setTxtMarca("MARCA - ");
        item.setTxtModelo("MODELO -");
        item.setConcepto(new ConceptosBIDTO());
        item.getConcepto().setId(4l);
        return item;
    }

    @Test
    public void t10Update() {
        IVArticulosCCDTO item = null;
        try {
            item = ivArticulosCCBusiness.create(createArticulo());
            item.setName("Despues de actualizar" + (new Date()).toString());
            item.setTxtMarca("Marca actualizada");
            item = ivArticulosCCBusiness.modify(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
        Assert.assertNotNull(item.getTxtMarca());
    }

    @Test
    public void t20Delete() {
        IVArticulosCCDTO item = null;
        try {
            item = ivArticulosCCBusiness.create(createArticulo());
            ivArticulosCCBusiness.delete(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
    }

    @Test
    public void t40FindAll() {
        List<IVArticulosCCDTO> list = null;
        try {
            list = ivArticulosCCBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<IVArticulosCCDTO> list = null;
        try {
            IVArticulosCCDTO dto = createArticulo();
            dto.setName("%t%");
            list = ivArticulosCCBusiness.find(dto);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        IVArticulosCCDTO item = null;
        IVArticulosCCDTO searchit = null;
        try {
            item = ivArticulosCCBusiness.create(createArticulo());

            searchit = ivArticulosCCBusiness.findById(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(searchit);
        Assert.assertNotNull(searchit.getId());
        Assert.assertNotNull(searchit.getName());
        Assert.assertNotNull(searchit.getTxtMarca());

        Assert.assertTrue(searchit.getId().equals(item.getId()));
        Assert.assertTrue(searchit.getName().equals(item.getName()));
        Assert.assertTrue(searchit.getTxtMarca().equals(item.getTxtMarca()));

    }

}

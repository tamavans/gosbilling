/**
 * 
 */
package es.gossan.gosbilling.abonado.cc.test;

import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import junit.framework.Assert;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.abonado.cc.business.AbonadoObsCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoObsCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.comercial.mk.dto.AgrupacionesMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import es.gossan.gosbilling.facturas.bi.dto.CiclosBIDTO;
import es.gossan.gosbilling.ge.dto.MotivosOperGEDTO;
import es.gossan.gosbilling.ge.dto.TecnologiaGEDTO;
import es.gossan.gosbilling.permisos.GosPermisosEnum;
import es.gossan.gosbilling.tarificacion.ra.dto.PatDescuLlamMKRADTO;
import es.gossan.gosbilling.tarificacion.ra.dto.PlanTarifRADTO;

/**
 * @author jmsanchezmartagon
 * 
 */

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestAbonadoCC {

    @Autowired(required = true)
    private IAbonadosCCBusiness abonadoCCBusiness;

    @Before
    public void prepared() {
        SecurityContextHolder.getContext().setAuthentication(new Authentication() {

            /**
             * 
             */
            private static final long serialVersionUID = 1L;

            @Override
            public String getName() {
                return "TEST";
            }

            @Override
            public void setAuthenticated(boolean isAuthenticated) throws IllegalArgumentException {
            }

            @Override
            public boolean isAuthenticated() {
                return true;
            }

            @Override
            public Object getPrincipal() {
                return null;
            }

            @Override
            public Object getDetails() {
                return null;
            }

            @Override
            public Object getCredentials() {
                return AuthorityUtils.commaSeparatedStringToAuthorityList(GosPermisosEnum.BAJA_ABONADO.name());
            }

            @Override
            public Collection<? extends GrantedAuthority> getAuthorities() {
                return AuthorityUtils.commaSeparatedStringToAuthorityList(GosPermisosEnum.BAJA_ABONADO.name());
            }
        });
    }

    // @Test
    public void t00Create() {
        AbonadosCCDTO item = null;
        try {
            item = abonadoCCBusiness.create(crearAbonado());
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false);
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getTxtAlias());
    }

    // @Test
    public void t10Update() {
        AbonadosCCDTO item = null;
        try {
            item = abonadoCCBusiness.create(crearAbonado());
            item.setNumMinutoslibres(100l);
            item.setFecHasta(new Date());
            item.setTxtAlias("Actualizado ... ");
            item.setFecInstalacion(new Date());
            item.setDireccion(null);
            item = abonadoCCBusiness.modify(item);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false);
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getTxtAlias());
    }

    // @Test
    public void t20Delete() {
        AbonadosCCDTO item = null;
        try {
            item = abonadoCCBusiness.create(crearAbonado());
            abonadoCCBusiness.delete(item);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false);
        }

        Assert.assertNotNull(item);
    }

    // @Test
    public void t40FindAll() {
        List<AbonadosCCDTO> list = null;
        try {
            list = abonadoCCBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    // @Test
    public void t40Find() {
        List<AbonadosCCDTO> list = null;
        try {
            AbonadosCCDTO filtro = new AbonadosCCDTO();
            filtro.setCliente(new ClienteCCDTO());
            // filtro.getCliente().setId(103l);
            list = abonadoCCBusiness.find(filtro);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    // @Test
    public void t40FindById() {
        AbonadosCCDTO item = null;
        AbonadosCCDTO searchit = null;
        try {
            item = abonadoCCBusiness.create(crearAbonado());

            searchit = abonadoCCBusiness.findById(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(searchit);
        Assert.assertNotNull(searchit.getId());
        Assert.assertNotNull(searchit.getCliente());

        Assert.assertTrue(searchit.getId().equals(item.getId()));
        Assert.assertTrue(searchit.getTxtAlias().equals(item.getTxtAlias()));
    }

    // @Test
    public void bajaAbonado() {
        AbonadosCCDTO dto = new AbonadosCCDTO();
        try {
            // dto.setId(1l);
            // dto.setId(43000164l);
            dto.setId(43000158l);
            dto.setFecBaja(new SimpleDateFormat("dd/MM/yyyy").parse("05/03/2013"));
            dto.setAbonadoObs(new AbonadoObsCCDTO());
            dto.getAbonadoObs().setAbonado(dto);
            dto.getAbonadoObs().setMotivo(new MotivosOperGEDTO());
            dto.getAbonadoObs().getMotivo().setId(1l);
            dto.getAbonadoObs().setCodSec(null); // se calcula sólo
            dto.getAbonadoObs().setFecOperacion(null);
            dto.getAbonadoObs().setTxtOperacion(AbonadoObsCCBusiness.OPERACIONES.BAJA.name());
            dto.getAbonadoObs().setTxtObservacion("Prueba de baja lógica....");
            abonadoCCBusiness.bajaAbonado(dto);
        } catch (Exception ex) {
            ex.printStackTrace();
            Assert.assertTrue(false);
        }
    }

    // @Test
    public void versionesAbonadoBajaLogica() {
        try {
            AbonadosCCDTO abonado = new AbonadosCCDTO();
            abonado.setId(1l);
            abonado.setFecBaja(new SimpleDateFormat("dd/MM/yyyy").parse("01/01/2013"));
            Long value = abonadoCCBusiness.consultaVersionesAbonadoPostFecBaja(abonado);
            Assert.assertNotNull(value);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false);
        }
    }

    // @Test
    public void anularBajaAbonado() {
        AbonadosCCDTO abonado = new AbonadosCCDTO();
        abonado.setId(719l);
        abonado.setCodSec(2l);

        try {
            abonadoCCBusiness.anularBajaAbonado(abonado);
            Assert.assertTrue(true);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false);
        }
    }

    @Test
    public void cambiarCliente() {
        Long COD_CLIENTE_ORIG = 2452l;
        Long COD_CLIENTE_DEST = 2455l;

        AbonadosCCDTO abonado = new AbonadosCCDTO();
        abonado.setId(2452l);
        abonado.setCliente(new ClienteCCDTO());
        abonado.getCliente().setId(COD_CLIENTE_DEST);
        try {
            abonadoCCBusiness.cambiarAbonoCliente(abonado);
            Assert.assertTrue(true);

            // -- volver a dejarlo como estaba
            abonado.getCliente().setId(COD_CLIENTE_ORIG);
            abonadoCCBusiness.cambiarAbonoCliente(abonado);
            Assert.assertTrue(true);
        } catch (Exception ex) {
            ex.printStackTrace();
            Assert.assertTrue(false);
        }

    }

    private AbonadosCCDTO crearAbonado() {
        AbonadosCCDTO ab = new AbonadosCCDTO();
        ab.setCiclo(new CiclosBIDTO(1l));
        ab.setCliente(new ClienteCCDTO());
        ab.setAgrupaciones(new AgrupacionesMKDTO());
        ab.getCliente().setId(103l);
        ab.setCodPrepago(0);
        ab.setDescuentoTarifario(new PatDescuLlamMKRADTO(1l, null));
        ab.setDireccion(new DireccionCCDTO(1020l));
        ab.setFecAlta(new Date());
        ab.setFecDesde(new Date());
        ab.setIndCtafacturable(1);
        ab.setNumMinutoslibres(50l);
        ab.setPaquete(new PaquetesMKDTO(1l));
        ab.setPlanTarifario(new PlanTarifRADTO("1"));
        ab.setTecnologia(new TecnologiaGEDTO(1l));
        ab.setTxtAlias("Abono 10 Mb");
        ab.setTxtObservaciones("obs");
        ab.setTxtTerminal("terminal");

        return ab;
    }
}

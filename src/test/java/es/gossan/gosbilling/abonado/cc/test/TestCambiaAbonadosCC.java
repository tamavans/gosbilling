/**
 * 
 */
package es.gossan.gosbilling.abonado.cc.test;

import java.util.Collection;

import org.junit.Assert;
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

import es.gossan.gosbilling.abonado.cc.business.ICambiarAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.permisos.GosPermisosEnum;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestCambiaAbonadosCC {

    @Autowired(required = true)
    private ICambiarAbonadosCCBusiness cambiarAbonadosCCBusiness;

    @Before
    public void prepared() {
        SecurityContextHolder.getContext().setAuthentication(new Authentication() {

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

    @Test
    public void cambiarCliente() {
        Long COD_CLIENTE_ORIG = 2452l;
        Long COD_CLIENTE_DEST = 2455l;

        AbonadosCCDTO abonado = new AbonadosCCDTO();
        abonado.setId(2452l);
        abonado.setCliente(new ClienteCCDTO());
        abonado.getCliente().setId(COD_CLIENTE_DEST);
        try {
            cambiarAbonadosCCBusiness.cambiarAbonadoCliente(abonado);
            Assert.assertTrue(true);

            // -- volver a dejarlo como estaba
            abonado.getCliente().setId(COD_CLIENTE_ORIG);
            cambiarAbonadosCCBusiness.cambiarAbonadoCliente(abonado);
            Assert.assertTrue(true);
        } catch (Exception ex) {
            ex.printStackTrace();
            Assert.assertTrue(false);
        }
    }
}

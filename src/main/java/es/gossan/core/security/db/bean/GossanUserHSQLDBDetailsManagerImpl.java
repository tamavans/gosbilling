package es.gossan.core.security.db.bean;

import es.gossan.core.user.bean.DomainDTO;

class GossanUserHSQLDBDetailsManagerImpl extends GossanUserBaseDetailsManagerImpl {

    private static final long serialVersionUID = 7806908955138872749L;

    private static final String DEF_DOMAINS = "INSERT INTO DOMAINS (NAME) VALUES ( ?)";

    @Override
    public void crearDominio(final DomainDTO domain) {
        getJdbcTemplate().update(DEF_DOMAINS, domain.getName());
    }
}

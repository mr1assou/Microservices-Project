
package fr.norsys.sinaf.ttv.repository;

import fr.norsys.sinaf.ttv.repository.impl.TtvJoursDaoImpl;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

@Transactional
@RunWith(SpringRunner.class)
@SpringBootTest
@ActiveProfiles("test")
public abstract class ARepositoryTest {
    @Autowired
    protected TtvJoursDaoImpl ttvJoursDaoImpl;

    @Mock
    protected JdbcTemplate jdbcTemplateMock;
    @Autowired
    protected JdbcTemplate jdbcTemplate;


}




package fr.norsys.sinaf.ttv.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.norsys.sinaf.ttv.client.RessourceClient;
import fr.norsys.sinaf.ttv.service.TtvJoursService;
import org.junit.runner.RunWith;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.beans.factory.annotation.Autowired;

@RunWith(SpringJUnit4ClassRunner.class)
@WebMvcTest(TtvJoursController.class)
@AutoConfigureMockMvc(addFilters = false)
public abstract class ATtvJoursTest {

    @Autowired
    protected MockMvc mockMvc;

    @MockBean
    protected TtvJoursService ttvColabService;

    @Autowired
    protected ObjectMapper objectMapper;
    @MockBean
    private RessourceClient ressourceClient;
}


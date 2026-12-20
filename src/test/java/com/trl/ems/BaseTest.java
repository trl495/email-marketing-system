package com.trl.ems;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import com.trl.ems.entity.Campaign;
import com.trl.ems.entity.Subscriber;
import com.trl.ems.repository.CampaignRepository;
import com.trl.ems.repository.EmailLogRepository;
import com.trl.ems.repository.SubscriberRepository;
import com.trl.ems.repository.UserRepository;
import com.trl.ems.service.UserService;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@Transactional
public abstract class BaseTest {

    @Autowired
    protected WebApplicationContext webApplicationContext;

    @Autowired
    protected UserRepository userRepository;

    @Autowired
    protected SubscriberRepository subscriberRepository;

    @Autowired
    protected CampaignRepository campaignRepository;

    @Autowired
    protected EmailLogRepository emailLogRepository;  // 👈 ADD THIS

    @Autowired
    protected UserService userService;

    // 👈 ADD THIS: RabbitTemplate-a mock pannuvom
    // Tests la real queue-ku messages pogaadhu, real emails pogaadhu!
    @MockitoBean
    protected RabbitTemplate rabbitTemplate;

    protected MockMvc mockMvc;
    protected MockHttpSession authSession;

    @BeforeEach
    public void baseSetUp() throws Exception {

        // 1. Ella tables-ayum clean pannunga (EmailLogs including!)
        emailLogRepository.deleteAll();   // 👈 ADD THIS LINE
        campaignRepository.deleteAll();
        subscriberRepository.deleteAll();
        userRepository.deleteAll();

        // 2. Default admin user
        userService.registerUser("testadmin", "testadmin@test.com", "test123");

        // 3. Default subscribers
        subscriberRepository.save(new Subscriber("John Doe", "john@test.com"));
        subscriberRepository.save(new Subscriber("Jane Smith", "jane@test.com"));
        subscriberRepository.save(new Subscriber("Bob Wilson", "bob@test.com"));

        // 4. Default campaign
        Campaign campaign = new Campaign();
        campaign.setName("Test Campaign");
        campaign.setSubject("Test Subject");
        campaign.setContent("Test Content");
        campaign.setScheduledAt(LocalDateTime.now().plusDays(1));
        campaign.setStatus("SCHEDULED");
        campaignRepository.save(campaign);

        // 5. Real login → session
        MockMvc tempMockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        MvcResult loginResult = tempMockMvc.perform(post("/login")
                        .param("username", "testadmin")
                        .param("password", "test123"))
                .andReturn();

        authSession = (MockHttpSession) loginResult.getRequest().getSession();

        // 6. MockMvc with default session
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .defaultRequest(get("/").session(authSession))
                .build();
    }
}
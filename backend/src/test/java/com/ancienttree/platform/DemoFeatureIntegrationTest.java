package com.ancienttree.platform;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "server.servlet.context-path=",
        "spring.datasource.url=jdbc:h2:mem:ancient_tree_demo_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1;INIT=RUNSCRIPT FROM 'classpath:init-data.sql'",
        "spring.datasource.hikari.minimum-idle=1",
        "spring.datasource.hikari.maximum-pool-size=3",
        "mybatis-plus.configuration.log-impl=org.apache.ibatis.logging.nologging.NoLoggingImpl",
        "siliconflow.api-key="
})
@AutoConfigureMockMvc
@Transactional
class DemoFeatureIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void healthEndpointVerifiesDatabaseAndDemoMode() throws Exception {
        mockMvc.perform(get("/system/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("UP"))
                .andExpect(jsonPath("$.data.database").value("UP"))
                .andExpect(jsonPath("$.data.caseCount", greaterThan(0)))
                .andExpect(jsonPath("$.data.aiMode").value("RULE_FALLBACK"));
    }

    @Test
    void globalGraphUsesRelationalCaseDataWithoutNeo4j() throws Exception {
        mockMvc.perform(get("/graph/global"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.nodes.length()", greaterThan(3)))
                .andExpect(jsonPath("$.data.links.length()", greaterThan(2)))
                .andExpect(jsonPath("$.data.nodes[?(@.label == '土壤板结')]").isNotEmpty());
    }

    @Test
    void knowledgeAssistantReturnsGroundedCaseEvidence() throws Exception {
        mockMvc.perform(post("/assistant/ask")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"question":"古树出现枝叶稀疏和土壤板结怎么办？","limit":3}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.answerMode").value("CASE_RAG"))
                .andExpect(jsonPath("$.data.evidenceCount", greaterThan(0)))
                .andExpect(jsonPath("$.data.sourceCases[0].caseCode").value("CASE-2025-001"))
                .andExpect(jsonPath("$.data.recommendedMeasures", hasSize(greaterThan(0))));
    }

    @Test
    void textDiagnosisWorksOfflineAndAcceptsDescriptionAlias() throws Exception {
        mockMvc.perform(post("/ai/diagnosis/text")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"treeSpecies":"侧柏","description":"枝叶稀疏、叶片发黄，根系区土壤板结"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.analysisMode").value("RULE_FALLBACK"))
                .andExpect(jsonPath("$.data.healthScore").isNumber())
                .andExpect(jsonPath("$.data.likelyProblems", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$.data.referenceCases[0].caseCode").value("CASE-2025-001"));
    }

    @Test
    void monitoringTrendShowsClosedLoopImprovement() throws Exception {
        mockMvc.perform(get("/cases/1/monitoring"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.recordCount").value(3))
                .andExpect(jsonPath("$.data.firstHealthScore").value(52))
                .andExpect(jsonPath("$.data.latestHealthScore").value(82))
                .andExpect(jsonPath("$.data.scoreChange").value(30))
                .andExpect(jsonPath("$.data.trend").value("持续改善"));
    }

    @Test
    void adminMonitoringWriteRequiresLoginAndThenSucceeds() throws Exception {
        mockMvc.perform(get("/admin/cases/1/monitoring-records"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401));

        MvcResult loginResult = mockMvc.perform(post("/admin/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"admin","password":"admin123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andReturn();
        JsonNode loginJson = objectMapper.readTree(loginResult.getResponse().getContentAsString());
        String token = loginJson.path("data").path("token").asText();

        mockMvc.perform(post("/admin/cases/1/monitoring-records")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "observedAt":"2026-08-03T09:00:00",
                                  "healthScore":86,
                                  "growthStatus":"恢复稳定",
                                  "riskLevel":"低",
                                  "actionTaken":"继续季度巡查",
                                  "operatorName":"自动化测试"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.caseId").value(1))
                .andExpect(jsonPath("$.data.healthScore").value(86));
    }
}

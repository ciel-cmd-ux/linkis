/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.linkis.configuration.restful.api;

import org.apache.linkis.configuration.Scan;
import org.apache.linkis.configuration.WebApplicationServer;
import org.apache.linkis.configuration.entity.ConfigKey;
import org.apache.linkis.configuration.service.ConfigKeyService;
import org.apache.linkis.server.security.SecurityFilter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for ConfigurationRestfulApi updateBaseKeyValue (PUT) method Testing scenarios:
 * - TC101: Successfully update config key description and default value - TC102: Successfully
 * update config key validation rules - TC301: Admin with CONFIG_UPDATE permission can update -
 * TC302: User without CONFIG_UPDATE permission cannot update - TC401: Validation failure returns
 * structured error information - TC701: Updating key to itself is allowed (exclude own ID from
 * uniqueness check) - TC702: Providing non-existent config key ID returns 404
 */
@ExtendWith(SpringExtension.class)
@AutoConfigureMockMvc
@SpringBootTest(classes = {WebApplicationServer.class, Scan.class})
@DisplayName("ConfigurationRestfulApi - Update Config Key Tests")
class ConfigurationRestfulApiUpdateTest {

  @Autowired private MockMvc mockMvc;

  @MockBean private ConfigKeyService configKeyService;

  private ConfigKey testConfigKey;

  @BeforeEach
  void setUp() {
    // Initialize test config key
    testConfigKey = new ConfigKey();
    testConfigKey.setId(1001L);
    testConfigKey.setKey("hive.config.key1");
    testConfigKey.setName("测试配置1");
    testConfigKey.setDescription("原描述");
    testConfigKey.setEngineType("hive");
    testConfigKey.setDefaultValue("原默认值");
    testConfigKey.setValidateType("None");
    testConfigKey.setBoundaryType(0);
    testConfigKey.setTreeName("资源设置");
  }

  @AfterEach
  void tearDown() {
    reset(configKeyService);
  }

  /**
   * TC101: Successfully update config key description and default value Source: Feature file -
   * Scenario: 成功更新配置Key的描述和默认值 Priority: P0 (@smoke @new-feature)
   */
  @Test
  @DisplayName(
      "TC101: Should update description and default value successfully when input is valid")
  void testUpdateBaseKeyValue_Success_UpdateDescriptionAndDefaultValue() throws Exception {
    // Given: ConfigKey exists in database
    String requestBody = "{\"id\":1001,\"description\":\"新描述\",\"defaultValue\":\"新默认值\"}";

    // Mock service to return updated config key
    ConfigKey updatedKey = new ConfigKey();
    updatedKey.setId(1001L);
    updatedKey.setKey("hive.config.key1");
    updatedKey.setName("测试配置1");
    updatedKey.setDescription("新描述");
    updatedKey.setEngineType("hive");
    updatedKey.setDefaultValue("新默认值");
    updatedKey.setValidateType("None");
    updatedKey.setBoundaryType(0);
    updatedKey.setTreeName("资源设置");

    doNothing().when(configKeyService).updateConfigKey(any(ConfigKey.class));

    // When: Call PUT /configuration/baseKeyValue
    MvcResult result =
        mockMvc
            .perform(
                put("/configuration/baseKeyValue")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status", is(0)))
            .andReturn();

    // Then: Verify service method was called
    verify(configKeyService, times(1)).updateConfigKey(any(ConfigKey.class));
  }

  /**
   * TC102: Successfully update config key validation rules Source: Feature file - Scenario:
   * 成功更新配置Key的校验规则 Priority: P0 (@smoke @new-feature)
   */
  @Test
  @DisplayName("TC102: Should update validation rules successfully when input is valid")
  void testUpdateBaseKeyValue_Success_UpdateValidationRules() throws Exception {
    // Given: ConfigKey exists with validateType="None"
    String requestBody = "{\"id\":1002,\"validateType\":\"Num\",\"validateRange\":\"[1,100]\"}";

    doNothing().when(configKeyService).updateConfigKey(any(ConfigKey.class));

    // When: Call PUT /configuration/baseKeyValue
    mockMvc
        .perform(
            put("/configuration/baseKeyValue")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status", is(0)));

    // Then: Verify service method was called
    verify(configKeyService, times(1)).updateConfigKey(any(ConfigKey.class));
  }

  /**
   * TC301: Admin with CONFIG_UPDATE permission can update config Source: Feature file - Scenario:
   * 有CONFIG_UPDATE权限的管理员可以更新配置 Priority: P0 (@authorization @critical)
   */
  @Test
  @DisplayName("TC301: Should allow admin with CONFIG_UPDATE permission to update config")
  void testUpdateBaseKeyValue_Success_AdminWithPermission() throws Exception {
    // Given: User "admin" has CONFIG_UPDATE permission
    String requestBody = "{\"id\":1001,\"description\":\"管理员更新的描述\"}";

    doNothing().when(configKeyService).updateConfigKey(any(ConfigKey.class));

    // When: Admin calls PUT /configuration/baseKeyValue
    mockMvc
        .perform(
            put("/configuration/baseKeyValue")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody)
                .requestAttr(SecurityFilter.USER_NAME_KEY, "admin"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status", is(0)));

    // Then: Verify update succeeded
    verify(configKeyService, times(1)).updateConfigKey(any(ConfigKey.class));
  }

  /**
   * TC302: User without CONFIG_UPDATE permission cannot update config Source: Feature file -
   * Scenario: 无CONFIG_UPDATE权限的普通用户无法更新配置 Priority: P1 (@authorization @negative)
   */
  @Test
  @DisplayName("TC302: Should reject update when user lacks CONFIG_UPDATE permission")
  void testUpdateBaseKeyValue_Fail_UserWithoutPermission() throws Exception {
    // Given: User "user1" does not have CONFIG_UPDATE permission
    String requestBody = "{\"id\":1001,\"description\":\"尝试修改\"}";

    // Mock service to throw exception for permission denied
    doThrow(new RuntimeException("您没有权限修改配置元数据"))
        .when(configKeyService)
        .updateConfigKey(any(ConfigKey.class));

    // When: User1 calls PUT /configuration/baseKeyValue
    // Then: Should return 403 Forbidden
    mockMvc
        .perform(
            put("/configuration/baseKeyValue")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody)
                .requestAttr(SecurityFilter.USER_NAME_KEY, "user1"))
        .andExpect(status().isForbidden());

    // Verify service method was called
    verify(configKeyService, times(1)).updateConfigKey(any(ConfigKey.class));
  }

  /**
   * TC401: Validation failure returns structured error information Source: Feature file - Scenario:
   * 校验失败时返回结构化错误信息 Priority: P1 (@error-handling)
   */
  @Test
  @DisplayName("TC401: Should return structured error information when validation fails")
  void testUpdateBaseKeyValue_Fail_ValidationErrorWithStructuredInfo() throws Exception {
    // Given: Request body contains invalid key format
    String requestBody =
        "{\"id\":1001,\"key\":\"123invalid\",\"name\":\"测试配置\","
            + "\"description\":\"测试描述\",\"engineType\":\"hive\",\"treeName\":\"资源设置\","
            + "\"boundaryType\":0,\"validateType\":\"None\"}";

    // Mock service to throw validation exception
    doThrow(new RuntimeException("配置Key必须以字母开头，只能包含字母、数字、下划线"))
        .when(configKeyService)
        .updateConfigKey(any(ConfigKey.class));

    // When: Call PUT /configuration/baseKeyValue
    // Then: Should return error response with structured information
    mockMvc
        .perform(
            put("/configuration/baseKeyValue")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status", not(0)))
        .andExpect(jsonPath("$.message", containsString("Key格式错误")));

    // Verify service method was called
    verify(configKeyService, times(1)).updateConfigKey(any(ConfigKey.class));
  }

  /**
   * TC701: Updating key to itself is allowed (exclude own ID from uniqueness check) Source: Feature
   * file - Scenario: 更新Key为自身允许 Priority: P2 (@boundary)
   */
  @Test
  @DisplayName("TC701: Should allow updating config key when key value remains unchanged")
  void testUpdateBaseKeyValue_Success_UpdateKeyToItself() throws Exception {
    // Given: ConfigKey exists with key="hive.existing.key"
    String requestBody =
        "{\"id\":1006,\"key\":\"hive.existing.key\","
            + "\"name\":\"测试配置\",\"description\":\"测试描述\",\"engineType\":\"hive\","
            + "\"treeName\":\"资源设置\",\"boundaryType\":0,\"validateType\":\"None\"}";

    doNothing().when(configKeyService).updateConfigKey(any(ConfigKey.class));

    // When: Call PUT /configuration/baseKeyValue with same key value
    mockMvc
        .perform(
            put("/configuration/baseKeyValue")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status", is(0)));

    // Then: Verify update succeeded (no duplicate key error)
    verify(configKeyService, times(1)).updateConfigKey(any(ConfigKey.class));
  }

  /**
   * TC702: Providing non-existent config key ID returns 404 Source: Feature file - Scenario:
   * 提供不存在的配置Key ID Priority: P2 (@boundary @negative)
   */
  @Test
  @DisplayName("TC702: Should return 404 when config key ID does not exist")
  void testUpdateBaseKeyValue_Fail_ConfigKeyNotFound() throws Exception {
    // Given: Request body contains non-existent ID
    String requestBody =
        "{\"id\":9999,\"key\":\"test.key\","
            + "\"name\":\"测试配置\",\"description\":\"测试描述\",\"engineType\":\"hive\","
            + "\"treeName\":\"资源设置\",\"boundaryType\":0,\"validateType\":\"None\"}";

    // Mock service to throw "not found" exception
    doThrow(new RuntimeException("配置Key不存在"))
        .when(configKeyService)
        .updateConfigKey(any(ConfigKey.class));

    // When: Call PUT /configuration/baseKeyValue
    // Then: Should return 404 Not Found
    mockMvc
        .perform(
            put("/configuration/baseKeyValue")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.message", containsString("配置Key不存在")));

    // Verify service method was called
    verify(configKeyService, times(1)).updateConfigKey(any(ConfigKey.class));
  }

  /** Additional test: Empty request body should return 400 */
  @Test
  @DisplayName("Should return 400 when request body is empty")
  void testUpdateBaseKeyValue_Fail_EmptyRequestBody() throws Exception {
    // Given: Empty request body
    String requestBody = "{}";

    // When: Call PUT /configuration/baseKeyValue
    // Then: Should return 400 Bad Request
    mockMvc
        .perform(
            put("/configuration/baseKeyValue")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
        .andExpect(status().isBadRequest());

    // Verify service method was NOT called
    verify(configKeyService, never()).updateConfigKey(any(ConfigKey.class));
  }

  /** Additional test: Missing required field should return 400 */
  @Test
  @DisplayName("Should return 400 when required field 'id' is missing")
  void testUpdateBaseKeyValue_Fail_MissingRequiredField() throws Exception {
    // Given: Request body without 'id' field
    String requestBody = "{\"description\":\"测试\"}";

    // When: Call PUT /configuration/baseKeyValue
    // Then: Should return 400 Bad Request
    mockMvc
        .perform(
            put("/configuration/baseKeyValue")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
        .andExpect(status().isBadRequest());

    // Verify service method was NOT called
    verify(configKeyService, never()).updateConfigKey(any(ConfigKey.class));
  }

  /** Additional test: Update with internationalization fields */
  @Test
  @DisplayName("Should successfully update English internationalization fields")
  void testUpdateBaseKeyValue_Success_UpdateInternationalizationFields() throws Exception {
    // Given: Request body with enName and enDescription
    String requestBody =
        "{\"id\":1005,\"enName\":\"Updated Name\"," + "\"enDescription\":\"Updated Description\"}";

    doNothing().when(configKeyService).updateConfigKey(any(ConfigKey.class));

    // When: Call PUT /configuration/baseKeyValue
    mockMvc
        .perform(
            put("/configuration/baseKeyValue")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status", is(0)));

    // Then: Verify update succeeded
    verify(configKeyService, times(1)).updateConfigKey(any(ConfigKey.class));
  }
}

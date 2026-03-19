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

package org.apache.linkis.configuration.service.impl;

import org.apache.linkis.configuration.dao.ConfigMapper;
import org.apache.linkis.configuration.dao.LabelMapper;
import org.apache.linkis.configuration.entity.ConfigKey;
import org.apache.linkis.configuration.exception.ConfigKeyUpdateException;
import org.apache.linkis.configuration.validator.ConfigKeyValidator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Unit tests for ConfigKeyServiceImpl */
@ExtendWith(MockitoExtension.class)
class ConfigKeyServiceImplTest {

  @Mock private ConfigMapper configMapper;

  @Mock private LabelMapper labelMapper;

  @Mock private ConfigKeyValidator configKeyValidator;

  @InjectMocks private ConfigKeyServiceImpl configKeyService;

  private ConfigKey testConfigKey;

  @BeforeEach
  void setUp() {
    testConfigKey = new ConfigKey();
    testConfigKey.setId(1L);
    testConfigKey.setKey("test.config.key");
    testConfigKey.setName("测试配置");
    testConfigKey.setDescription("测试配置描述");
    testConfigKey.setEngineType("spark");
    testConfigKey.setDefaultValue("100");
    testConfigKey.setValidateType("NumInterval");
    testConfigKey.setValidateRange("[1,1000]");
    testConfigKey.setBoundaryType(3);
    testConfigKey.setTreeName("资源设置");
  }

  @Test
  void testUpdateConfigKey_ValidConfigKey_ShouldSucceed() throws ConfigKeyUpdateException {
    // Given
    doNothing().when(configKeyValidator).validate(any(ConfigKey.class));
    doNothing().when(configMapper).updateConfigKey(any(ConfigKey.class));

    // When
    configKeyService.updateConfigKey(testConfigKey);

    // Then
    verify(configKeyValidator, times(1)).validate(testConfigKey);
    verify(configMapper, times(1)).updateConfigKey(testConfigKey);
  }

  @Test
  void testUpdateConfigKey_ValidationFailure_ShouldThrowException()
      throws ConfigKeyUpdateException {
    // Given
    ConfigKeyUpdateException expectedException =
        new ConfigKeyUpdateException(ConfigKeyUpdateException.ErrorCodes.CONFIG_008, "配置名称不能为空");
    doThrow(expectedException).when(configKeyValidator).validate(any(ConfigKey.class));

    // When/Then
    ConfigKeyUpdateException actualException =
        assertThrows(
            ConfigKeyUpdateException.class, () -> configKeyService.updateConfigKey(testConfigKey));

    assertEquals(expectedException.getErrCode(), actualException.getErrCode());
    assertEquals(expectedException.getMessage(), actualException.getMessage());
    verify(configMapper, never()).updateConfigKey(any(ConfigKey.class));
  }

  @Test
  void testUpdateConfigKey_DatabaseFailure_ShouldPropagateException()
      throws ConfigKeyUpdateException {
    // Given
    doNothing().when(configKeyValidator).validate(any(ConfigKey.class));
    doThrow(new RuntimeException("Database connection failed"))
        .when(configMapper)
        .updateConfigKey(any(ConfigKey.class));

    // When/Then
    assertThrows(RuntimeException.class, () -> configKeyService.updateConfigKey(testConfigKey));
    verify(configKeyValidator, times(1)).validate(testConfigKey);
    verify(configMapper, times(1)).updateConfigKey(testConfigKey);
  }

  @Test
  void testUpdateConfigKey_NullConfigKey_ShouldThrowException() throws ConfigKeyUpdateException {
    // Given
    ConfigKeyUpdateException expectedException =
        new ConfigKeyUpdateException(ConfigKeyUpdateException.ErrorCodes.CONFIG_007, "配置Key对象不能为空");
    doThrow(expectedException).when(configKeyValidator).validate(isNull());

    // When/Then
    assertThrows(ConfigKeyUpdateException.class, () -> configKeyService.updateConfigKey(null));
    verify(configMapper, never()).updateConfigKey(any(ConfigKey.class));
  }

  @Test
  void testUpdateConfigKey_PartialUpdate_ShouldSucceed() throws ConfigKeyUpdateException {
    // Given - updating only description and name
    ConfigKey partialUpdate = new ConfigKey();
    partialUpdate.setId(1L);
    partialUpdate.setKey("test.config.key");
    partialUpdate.setName("更新的测试配置");
    partialUpdate.setDescription("更新的测试配置描述");

    doNothing().when(configKeyValidator).validate(any(ConfigKey.class));
    doNothing().when(configMapper).updateConfigKey(any(ConfigKey.class));

    // When
    configKeyService.updateConfigKey(partialUpdate);

    // Then
    verify(configKeyValidator, times(1)).validate(partialUpdate);
    verify(configMapper, times(1)).updateConfigKey(partialUpdate);
  }
}

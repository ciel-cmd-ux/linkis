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

package org.apache.linkis.configuration.validator;

import org.apache.linkis.configuration.dao.ConfigMapper;
import org.apache.linkis.configuration.entity.ConfigKey;
import org.apache.linkis.configuration.exception.ConfigKeyUpdateException;
import org.apache.linkis.configuration.validate.Validator;
import org.apache.linkis.configuration.validate.ValidatorManager;

import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/** Unit tests for ConfigKeyValidator */
@ExtendWith(MockitoExtension.class)
class ConfigKeyValidatorTest {

  @Mock private ConfigMapper configMapper;

  @Mock private ValidatorManager validatorManager;

  @Mock private Validator validator;

  @InjectMocks private ConfigKeyValidator configKeyValidator;

  private ConfigKey validConfigKey;
  private ConfigKey existingConfigKey;

  @BeforeEach
  void setUp() {
    // Create a valid config key for testing
    validConfigKey = new ConfigKey();
    validConfigKey.setId(1L);
    validConfigKey.setKey("test.config.key");
    validConfigKey.setName("测试配置");
    validConfigKey.setDescription("测试配置描述");
    validConfigKey.setEngineType("spark");
    validConfigKey.setDefaultValue("100");
    validConfigKey.setValidateType("NumInterval");
    validConfigKey.setValidateRange("[1,1000]");
    validConfigKey.setBoundaryType(3);
    validConfigKey.setTreeName("资源设置");

    // Create existing config key for database mock
    existingConfigKey = new ConfigKey();
    existingConfigKey.setId(1L);
    existingConfigKey.setKey("test.config.key");
    existingConfigKey.setName("测试配置");
    existingConfigKey.setDescription("测试配置描述");
    existingConfigKey.setEngineType("spark");
    existingConfigKey.setDefaultValue("100");
    existingConfigKey.setValidateType("NumInterval");
    existingConfigKey.setValidateRange("[1,1000]");
    existingConfigKey.setBoundaryType(3);
    existingConfigKey.setTreeName("资源设置");

    // Setup validator mock
    when(validatorManager.getOrCreateValidator(anyString())).thenReturn(validator);
  }

  @Test
  void testValidate_ValidConfigKey_ShouldPass() throws ConfigKeyUpdateException {
    // Given
    when(configMapper.selectKeyByKeyID(1L)).thenReturn(existingConfigKey);
    when(configMapper.getConfigBykey("spark", "test.config.key"))
        .thenReturn(Collections.singletonList(existingConfigKey));
    when(validator.validate(anyString(), anyString())).thenReturn(true);

    // When/Then
    assertDoesNotThrow(() -> configKeyValidator.validate(validConfigKey));
  }

  @Test
  void testValidate_NullConfigKey_ShouldThrowException() {
    // Given
    ConfigKey nullConfigKey = null;

    // When/Then
    ConfigKeyUpdateException exception =
        assertThrows(
            ConfigKeyUpdateException.class, () -> configKeyValidator.validate(nullConfigKey));
    assertEquals(20007, exception.getErrCode());
    assertTrue(exception.getMessage().contains("配置Key对象不能为空"));
  }

  @Test
  void testValidate_NullId_ShouldThrowException() {
    // Given
    validConfigKey.setId(null);

    // When/Then
    ConfigKeyUpdateException exception =
        assertThrows(
            ConfigKeyUpdateException.class, () -> configKeyValidator.validate(validConfigKey));
    assertEquals(20007, exception.getErrCode());
    assertTrue(exception.getMessage().contains("配置Key ID不能为空"));
  }

  @Test
  void testValidate_NonExistentId_ShouldThrowException() {
    // Given
    when(configMapper.selectKeyByKeyID(999L)).thenReturn(null);

    // When/Then
    ConfigKeyUpdateException exception =
        assertThrows(
            ConfigKeyUpdateException.class, () -> configKeyValidator.validate(validConfigKey));
    assertEquals(20007, exception.getErrCode());
    assertTrue(exception.getMessage().contains("配置Key ID不存在"));
  }

  @Test
  void testValidate_EmptyName_ShouldThrowException() {
    // Given
    validConfigKey.setName("");
    when(configMapper.selectKeyByKeyID(1L)).thenReturn(existingConfigKey);

    // When/Then
    ConfigKeyUpdateException exception =
        assertThrows(
            ConfigKeyUpdateException.class, () -> configKeyValidator.validate(validConfigKey));
    assertEquals(20008, exception.getErrCode());
    assertTrue(exception.getMessage().contains("配置名称不能为空"));
  }

  @Test
  void testValidate_EmptyDescription_ShouldThrowException() {
    // Given
    validConfigKey.setDescription("  ");
    when(configMapper.selectKeyByKeyID(1L)).thenReturn(existingConfigKey);

    // When/Then
    ConfigKeyUpdateException exception =
        assertThrows(
            ConfigKeyUpdateException.class, () -> configKeyValidator.validate(validConfigKey));
    assertEquals(20009, exception.getErrCode());
    assertTrue(exception.getMessage().contains("配置描述不能为空"));
  }

  @Test
  void testValidate_EmptyEngineType_ShouldThrowException() {
    // Given
    validConfigKey.setEngineType("");
    when(configMapper.selectKeyByKeyID(1L)).thenReturn(existingConfigKey);

    // When/Then
    ConfigKeyUpdateException exception =
        assertThrows(
            ConfigKeyUpdateException.class, () -> configKeyValidator.validate(validConfigKey));
    assertEquals(20010, exception.getErrCode());
    assertTrue(exception.getMessage().contains("引擎类型不能为空"));
  }

  @Test
  void testValidate_EmptyTreeName_ShouldThrowException() {
    // Given
    validConfigKey.setTreeName(null);
    when(configMapper.selectKeyByKeyID(1L)).thenReturn(existingConfigKey);

    // When/Then
    ConfigKeyUpdateException exception =
        assertThrows(
            ConfigKeyUpdateException.class, () -> configKeyValidator.validate(validConfigKey));
    assertEquals(20011, exception.getErrCode());
    assertTrue(exception.getMessage().contains("树节点名称不能为空"));
  }

  @Test
  void testValidate_InvalidKeyFormat_ShouldThrowException() {
    // Given
    validConfigKey.setKey("123.invalid.key"); // Starts with number
    when(configMapper.selectKeyByKeyID(1L)).thenReturn(existingConfigKey);

    // When/Then
    ConfigKeyUpdateException exception =
        assertThrows(
            ConfigKeyUpdateException.class, () -> configKeyValidator.validate(validConfigKey));
    assertEquals(20002, exception.getErrCode());
    assertTrue(exception.getMessage().contains("配置Key必须以字母开头"));
  }

  @Test
  void testValidate_DuplicateKeyInSameEngineType_ShouldThrowException() {
    // Given
    ConfigKey duplicateKey = new ConfigKey();
    duplicateKey.setId(2L); // Different ID
    duplicateKey.setKey("test.config.key");
    duplicateKey.setEngineType("spark");

    when(configMapper.selectKeyByKeyID(1L)).thenReturn(existingConfigKey);
    when(configMapper.getConfigBykey("spark", "test.config.key"))
        .thenReturn(Arrays.asList(existingConfigKey, duplicateKey));

    // When/Then
    ConfigKeyUpdateException exception =
        assertThrows(
            ConfigKeyUpdateException.class, () -> configKeyValidator.validate(validConfigKey));
    assertEquals(20003, exception.getErrCode());
    assertTrue(exception.getMessage().contains("配置Key") && exception.getMessage().contains("已存在"));
  }

  @Test
  void testValidate_InvalidDefaultValue_ShouldThrowException() {
    // Given
    validConfigKey.setDefaultValue("invalid");
    when(configMapper.selectKeyByKeyID(1L)).thenReturn(existingConfigKey);
    when(configMapper.getConfigBykey("spark", "test.config.key"))
        .thenReturn(Collections.singletonList(existingConfigKey));
    when(validator.validate(anyString(), anyString())).thenReturn(false);

    // When/Then
    ConfigKeyUpdateException exception =
        assertThrows(
            ConfigKeyUpdateException.class, () -> configKeyValidator.validate(validConfigKey));
    assertEquals(20004, exception.getErrCode());
    assertTrue(exception.getMessage().contains("默认值校验失败"));
  }

  @Test
  void testValidate_NoneTypeWithRange_ShouldThrowException() {
    // Given
    validConfigKey.setValidateType("None");
    validConfigKey.setValidateRange("[1,100]");
    when(configMapper.selectKeyByKeyID(1L)).thenReturn(existingConfigKey);
    when(configMapper.getConfigBykey("spark", "test.config.key"))
        .thenReturn(Collections.singletonList(existingConfigKey));

    // When/Then
    ConfigKeyUpdateException exception =
        assertThrows(
            ConfigKeyUpdateException.class, () -> configKeyValidator.validate(validConfigKey));
    assertEquals(20015, exception.getErrCode());
    assertTrue(exception.getMessage().contains("校验类型为None时，校验范围必须为空"));
  }

  @Test
  void testValidate_NonNoneTypeWithoutRange_ShouldThrowException() {
    // Given
    validConfigKey.setValidateType("NumInterval");
    validConfigKey.setValidateRange(null);
    when(configMapper.selectKeyByKeyID(1L)).thenReturn(existingConfigKey);
    when(configMapper.getConfigBykey("spark", "test.config.key"))
        .thenReturn(Collections.singletonList(existingConfigKey));

    // When/Then
    ConfigKeyUpdateException exception =
        assertThrows(
            ConfigKeyUpdateException.class, () -> configKeyValidator.validate(validConfigKey));
    assertEquals(20016, exception.getErrCode());
    assertTrue(exception.getMessage().contains("校验类型非None时，校验范围不能为空"));
  }

  @Test
  void testValidate_NonExistentReferencedKey_ShouldThrowException() {
    // Given
    validConfigKey.setDefaultValue("${non.existent.key}/value");
    when(configMapper.selectKeyByKeyID(1L)).thenReturn(existingConfigKey);
    when(configMapper.getConfigBykey("spark", "test.config.key"))
        .thenReturn(Collections.singletonList(existingConfigKey));
    when(configMapper.selectKeyByKeyName("non.existent.key")).thenReturn(Collections.emptyList());

    // When/Then
    ConfigKeyUpdateException exception =
        assertThrows(
            ConfigKeyUpdateException.class, () -> configKeyValidator.validate(validConfigKey));
    assertEquals(20005, exception.getErrCode());
    assertTrue(exception.getMessage().contains("引用的配置Key不存在"));
  }

  @Test
  void testValidate_EnglishNameWithoutChineseName_ShouldThrowException() {
    // Given
    validConfigKey.setEnName("Test Config");
    validConfigKey.setName(null);
    when(configMapper.selectKeyByKeyID(1L)).thenReturn(existingConfigKey);

    // When/Then
    ConfigKeyUpdateException exception =
        assertThrows(
            ConfigKeyUpdateException.class, () -> configKeyValidator.validate(validConfigKey));
    assertEquals(20017, exception.getErrCode());
    assertTrue(exception.getMessage().contains("提供了英文名称时，必须同时提供中文名称"));
  }

  @Test
  void testValidate_EnglishDescriptionWithoutChineseDescription_ShouldThrowException() {
    // Given
    validConfigKey.setEnDescription("Test Description");
    validConfigKey.setDescription(null);
    when(configMapper.selectKeyByKeyID(1L)).thenReturn(existingConfigKey);

    // When/Then
    ConfigKeyUpdateException exception =
        assertThrows(
            ConfigKeyUpdateException.class, () -> configKeyValidator.validate(validConfigKey));
    assertEquals(20018, exception.getErrCode());
    assertTrue(exception.getMessage().contains("提供了英文描述时，必须同时提供中文描述"));
  }

  @Test
  void testValidate_EnglishTreeNameWithoutChineseTreeName_ShouldThrowException() {
    // Given
    validConfigKey.setEnTreeName("Resource Settings");
    validConfigKey.setTreeName(null);
    when(configMapper.selectKeyByKeyID(1L)).thenReturn(existingConfigKey);

    // When/Then
    ConfigKeyUpdateException exception =
        assertThrows(
            ConfigKeyUpdateException.class, () -> configKeyValidator.validate(validConfigKey));
    assertEquals(20019, exception.getErrCode());
    assertTrue(exception.getMessage().contains("提供了英文树名称时，必须同时提供中文树名称"));
  }

  @Test
  void testValidate_ValidReferencedKey_ShouldPass() throws ConfigKeyUpdateException {
    // Given
    validConfigKey.setDefaultValue("${test.referenced.key}/value");
    ConfigKey referencedKey = new ConfigKey();
    referencedKey.setId(100L);
    referencedKey.setKey("test.referenced.key");

    when(configMapper.selectKeyByKeyID(1L)).thenReturn(existingConfigKey);
    when(configMapper.getConfigBykey("spark", "test.config.key"))
        .thenReturn(Collections.singletonList(existingConfigKey));
    when(configMapper.selectKeyByKeyName("test.referenced.key"))
        .thenReturn(Collections.singletonList(referencedKey));
    when(validator.validate(anyString(), anyString())).thenReturn(true);

    // When/Then
    assertDoesNotThrow(() -> configKeyValidator.validate(validConfigKey));
  }

  @Test
  void testValidateBasic_ValidConfigKey_ShouldPass() throws ConfigKeyUpdateException {
    // Given
    when(configMapper.selectKeyByKeyID(1L)).thenReturn(existingConfigKey);

    // When/Then
    assertDoesNotThrow(() -> configKeyValidator.validateBasic(validConfigKey));
  }

  @Test
  void testValidateBusiness_ValidConfigKey_ShouldPass() throws ConfigKeyUpdateException {
    // Given
    when(configMapper.selectKeyByKeyID(1L)).thenReturn(existingConfigKey);
    when(configMapper.getConfigBykey("spark", "test.config.key"))
        .thenReturn(Collections.singletonList(existingConfigKey));
    when(validator.validate(anyString(), anyString())).thenReturn(true);

    // When/Then
    assertDoesNotThrow(() -> configKeyValidator.validateBusiness(validConfigKey));
  }

  @Test
  void testValidateRelation_ValidConfigKey_ShouldPass() throws ConfigKeyUpdateException {
    // Given
    when(configMapper.selectKeyByKeyID(1L)).thenReturn(existingConfigKey);
    when(configMapper.getConfigBykey("spark", "test.config.key"))
        .thenReturn(Collections.singletonList(existingConfigKey));
    when(validator.validate(anyString(), anyString())).thenReturn(true);

    // When/Then
    assertDoesNotThrow(() -> configKeyValidator.validateRelation(validConfigKey));
  }
}

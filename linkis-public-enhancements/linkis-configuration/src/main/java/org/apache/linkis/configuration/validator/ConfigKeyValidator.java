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
import org.apache.linkis.configuration.validate.ValidatorManager;

import org.apache.commons.lang3.StringUtils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Config key validator. Performs three-layer validation: basic validation, business validation, and
 * relation validation.
 */
@Component
public class ConfigKeyValidator {

  private static final Logger logger = LoggerFactory.getLogger(ConfigKeyValidator.class);

  private static final int MAX_KEY_LENGTH = 128;
  private static final int MIN_KEY_LENGTH = 1;
  private static final int MAX_NAME_LENGTH = 255;
  private static final int MAX_DESCRIPTION_LENGTH = 2048;
  private static final int MAX_DEFAULT_VALUE_LENGTH = 4096;
  private static final Pattern KEY_PATTERN = Pattern.compile("^[a-zA-Z][a-zA-Z0-9_]*$");
  private static final Pattern REFERENCE_PATTERN = Pattern.compile("\\$\\{([^}]+)\\}");

  @Autowired private ConfigMapper configMapper;

  @Autowired private ValidatorManager validatorManager;

  /**
   * Perform three-layer validation
   *
   * @param configKey config key to validate
   * @throws ConfigKeyUpdateException if any validation fails
   */
  public void validate(ConfigKey configKey) throws ConfigKeyUpdateException {
    logger.info(
        "Starting validation for config key: {}", configKey != null ? configKey.getKey() : "null");

    // Layer 1: Basic validation
    validateBasic(configKey);

    // Layer 2: Business validation
    validateBusiness(configKey);

    // Layer 3: Relation validation
    validateRelation(configKey);

    logger.info("Validation passed for config key: {}", configKey.getKey());
  }

  /**
   * Layer 1: Basic validation Validates field formats, lengths, types, and non-empty constraints
   *
   * @param configKey config key to validate
   * @throws ConfigKeyUpdateException if basic validation fails
   */
  public void validateBasic(ConfigKey configKey) throws ConfigKeyUpdateException {
    logger.debug(
        "Starting basic validation for config key: {}",
        configKey != null ? configKey.getKey() : "null");

    if (configKey == null) {
      throw new ConfigKeyUpdateException(
          ConfigKeyUpdateException.ErrorCodes.CONFIG_007, "配置Key对象不能为空");
    }

    // Validate id
    if (configKey.getId() == null) {
      throw new ConfigKeyUpdateException(
          ConfigKeyUpdateException.ErrorCodes.CONFIG_007, "配置Key ID不能为空");
    }

    // Verify config key exists in database
    ConfigKey existingKey = configMapper.selectKeyByKeyID(configKey.getId());
    if (existingKey == null) {
      throw new ConfigKeyUpdateException(
          ConfigKeyUpdateException.ErrorCodes.CONFIG_007, "配置Key ID不存在: " + configKey.getId());
    }

    // Validate key length
    if (configKey.getKey() != null) {
      int keyLength = configKey.getKey().length();
      if (keyLength < MIN_KEY_LENGTH || keyLength > MAX_KEY_LENGTH) {
        throw new ConfigKeyUpdateException(
            ConfigKeyUpdateException.ErrorCodes.CONFIG_001,
            String.format(
                "配置Key长度必须在%d-%d字符之间，当前长度: %d", MIN_KEY_LENGTH, MAX_KEY_LENGTH, keyLength));
      }
    }

    // Validate name
    if (StringUtils.isBlank(configKey.getName())) {
      throw new ConfigKeyUpdateException(
          ConfigKeyUpdateException.ErrorCodes.CONFIG_008, "配置名称不能为空");
    }
    if (configKey.getName().length() > MAX_NAME_LENGTH) {
      throw new ConfigKeyUpdateException(
          ConfigKeyUpdateException.ErrorCodes.CONFIG_008,
          String.format("配置名称长度不能超过%d字符，当前长度: %d", MAX_NAME_LENGTH, configKey.getName().length()));
    }

    // Validate description
    if (StringUtils.isBlank(configKey.getDescription())) {
      throw new ConfigKeyUpdateException(
          ConfigKeyUpdateException.ErrorCodes.CONFIG_009, "配置描述不能为空");
    }
    if (configKey.getDescription().length() > MAX_DESCRIPTION_LENGTH) {
      throw new ConfigKeyUpdateException(
          ConfigKeyUpdateException.ErrorCodes.CONFIG_009,
          String.format(
              "配置描述长度不能超过%d字符，当前长度: %d",
              MAX_DESCRIPTION_LENGTH, configKey.getDescription().length()));
    }

    // Validate engineType
    if (StringUtils.isBlank(configKey.getEngineType())) {
      throw new ConfigKeyUpdateException(
          ConfigKeyUpdateException.ErrorCodes.CONFIG_010, "引擎类型不能为空");
    }

    // Validate treeName
    if (StringUtils.isBlank(configKey.getTreeName())) {
      throw new ConfigKeyUpdateException(
          ConfigKeyUpdateException.ErrorCodes.CONFIG_011, "树节点名称不能为空");
    }

    // Validate defaultValue length
    if (configKey.getDefaultValue() != null
        && configKey.getDefaultValue().length() > MAX_DEFAULT_VALUE_LENGTH) {
      throw new ConfigKeyUpdateException(
          ConfigKeyUpdateException.ErrorCodes.CONFIG_012,
          String.format(
              "默认值长度不能超过%d字符，当前长度: %d",
              MAX_DEFAULT_VALUE_LENGTH, configKey.getDefaultValue().length()));
    }

    // Validate boundaryType
    if (configKey.getBoundaryType() == null
        || (configKey.getBoundaryType() < 0 || configKey.getBoundaryType() > 3)) {
      throw new ConfigKeyUpdateException(
          ConfigKeyUpdateException.ErrorCodes.CONFIG_013,
          "边界类型必须为0/1/2/3之一，当前值: " + configKey.getBoundaryType());
    }

    // Validate validateType
    if (StringUtils.isBlank(configKey.getValidateType())) {
      throw new ConfigKeyUpdateException(
          ConfigKeyUpdateException.ErrorCodes.CONFIG_014, "校验类型不能为空");
    }

    logger.debug("Basic validation passed for config key: {}", configKey.getKey());
  }

  /**
   * Layer 2: Business validation Validates key uniqueness, naming rules, default value legitimacy,
   * and validation rule consistency
   *
   * @param configKey config key to validate
   * @throws ConfigKeyUpdateException if business validation fails
   */
  public void validateBusiness(ConfigKey configKey) throws ConfigKeyUpdateException {
    logger.debug("Starting business validation for config key: {}", configKey.getKey());

    // BR-201: Key naming rule - must start with letter and only contain letters, numbers,
    // underscores
    if (configKey.getKey() != null && !KEY_PATTERN.matcher(configKey.getKey()).matches()) {
      throw new ConfigKeyUpdateException(
          ConfigKeyUpdateException.ErrorCodes.CONFIG_002,
          "配置Key必须以字母开头，只能包含字母、数字、下划线: " + configKey.getKey());
    }

    // BR-202: Key uniqueness - must be unique within the same engineType (excluding own ID)
    if (configKey.getKey() != null) {
      List<ConfigKey> existingKeys =
          configMapper.getConfigBykey(configKey.getEngineType(), configKey.getKey());
      for (ConfigKey existingKey : existingKeys) {
        if (!existingKey.getId().equals(configKey.getId())) {
          throw new ConfigKeyUpdateException(
              ConfigKeyUpdateException.ErrorCodes.CONFIG_003,
              String.format(
                  "配置Key '%s' 在引擎类型 '%s' 下已存在 (ID: %d)",
                  configKey.getKey(), configKey.getEngineType(), existingKey.getId()));
        }
      }
    }

    // BR-203: Default value validation - validate according to validateType
    if (StringUtils.isNotBlank(configKey.getDefaultValue())
        && !"None".equalsIgnoreCase(configKey.getValidateType())) {
      try {
        boolean isValid =
            validatorManager
                .getOrCreateValidator(configKey.getValidateType())
                .validate(configKey.getDefaultValue(), configKey.getValidateRange());
        if (!isValid) {
          throw new ConfigKeyUpdateException(
              ConfigKeyUpdateException.ErrorCodes.CONFIG_004,
              String.format(
                  "默认值校验失败 - Key: %s, ValidateType: %s, ValidateRange: %s, DefaultValue: %s",
                  configKey.getKey(),
                  configKey.getValidateType(),
                  configKey.getValidateRange(),
                  configKey.getDefaultValue()));
        }
      } catch (Exception e) {
        logger.warn("Default value validation failed for key: {}", configKey.getKey(), e);
        throw new ConfigKeyUpdateException(
            ConfigKeyUpdateException.ErrorCodes.CONFIG_004,
            String.format("默认值校验异常: %s - %s", configKey.getKey(), e.getMessage()),
            e);
      }
    }

    // BR-204: Validation rule consistency - None type should have empty validateRange
    if ("None".equalsIgnoreCase(configKey.getValidateType())
        && StringUtils.isNotBlank(configKey.getValidateRange())) {
      throw new ConfigKeyUpdateException(
          ConfigKeyUpdateException.ErrorCodes.CONFIG_015, "校验类型为None时，校验范围必须为空");
    }

    // BR-205: Non-None type must have validateRange
    if (!"None".equalsIgnoreCase(configKey.getValidateType())
        && StringUtils.isBlank(configKey.getValidateRange())) {
      throw new ConfigKeyUpdateException(
          ConfigKeyUpdateException.ErrorCodes.CONFIG_016, "校验类型非None时，校验范围不能为空");
    }

    logger.debug("Business validation passed for config key: {}", configKey.getKey());
  }

  /**
   * Layer 3: Relation validation Validates referenced key existence and internationalization field
   * consistency
   *
   * @param configKey config key to validate
   * @throws ConfigKeyUpdateException if relation validation fails
   */
  public void validateRelation(ConfigKey configKey) throws ConfigKeyUpdateException {
    logger.debug("Starting relation validation for config key: {}", configKey.getKey());

    // BR-301: Referenced key existence - parse ${key} pattern and check if referenced keys exist
    if (StringUtils.isNotBlank(configKey.getDefaultValue())) {
      Matcher matcher = REFERENCE_PATTERN.matcher(configKey.getDefaultValue());
      while (matcher.find()) {
        String referencedKey = matcher.group(1);
        // Check if referenced key exists in database
        List<ConfigKey> referencedKeys = configMapper.selectKeyByKeyName(referencedKey);
        if (referencedKeys == null || referencedKeys.isEmpty()) {
          throw new ConfigKeyUpdateException(
              ConfigKeyUpdateException.ErrorCodes.CONFIG_005,
              String.format("引用的配置Key不存在: ${%s}", referencedKey));
        }
        logger.debug("Referenced key {} exists", referencedKey);
      }
    }

    // BR-302: Internationalization field consistency - enName requires name
    if (StringUtils.isNotBlank(configKey.getEnName()) && StringUtils.isBlank(configKey.getName())) {
      throw new ConfigKeyUpdateException(
          ConfigKeyUpdateException.ErrorCodes.CONFIG_017, "提供了英文名称时，必须同时提供中文名称");
    }

    // BR-303: Internationalization field consistency - enDescription requires description
    if (StringUtils.isNotBlank(configKey.getEnDescription())
        && StringUtils.isBlank(configKey.getDescription())) {
      throw new ConfigKeyUpdateException(
          ConfigKeyUpdateException.ErrorCodes.CONFIG_018, "提供了英文描述时，必须同时提供中文描述");
    }

    // BR-304: Internationalization field consistency - enTreeName requires treeName
    if (StringUtils.isNotBlank(configKey.getEnTreeName())
        && StringUtils.isBlank(configKey.getTreeName())) {
      throw new ConfigKeyUpdateException(
          ConfigKeyUpdateException.ErrorCodes.CONFIG_019, "提供了英文树名称时，必须同时提供中文树名称");
    }

    logger.debug("Relation validation passed for config key: {}", configKey.getKey());
  }
}

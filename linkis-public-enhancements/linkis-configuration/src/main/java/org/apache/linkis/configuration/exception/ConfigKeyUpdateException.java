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

package org.apache.linkis.configuration.exception;

import org.apache.linkis.common.exception.ErrorException;

/**
 * Configuration key update exception. Thrown when validation fails during config key metadata
 * update.
 */
public class ConfigKeyUpdateException extends ErrorException {

  private static final long serialVersionUID = 1L;

  /** Error code for config key update validation failure */
  private static final int ERROR_CODE = 20001;

  /**
   * Constructor with error message only
   *
   * @param message error message
   */
  public ConfigKeyUpdateException(String message) {
    super(ERROR_CODE, message);
  }

  /**
   * Constructor with error message and cause
   *
   * @param message error message
   * @param cause the cause
   */
  public ConfigKeyUpdateException(String message, Throwable cause) {
    super(ERROR_CODE, message);
    initCause(cause);
  }

  /**
   * Constructor with error code and message This allows specifying different error codes for
   * different validation failures
   *
   * @param errorCode specific error code
   * @param message error message
   */
  public ConfigKeyUpdateException(int errorCode, String message) {
    super(errorCode, message);
  }

  /**
   * Constructor with error code, message and cause
   *
   * @param errorCode specific error code
   * @param message error message
   * @param cause the cause
   */
  public ConfigKeyUpdateException(int errorCode, String message, Throwable cause) {
    super(errorCode, message);
    initCause(cause);
  }

  /** Error codes for config key update validation */
  public static class ErrorCodes {
    /** CONFIG_001: Key length validation failed */
    public static final int CONFIG_001 = 20001;
    /** CONFIG_002: Key format validation failed */
    public static final int CONFIG_002 = 20002;
    /** CONFIG_003: Key uniqueness validation failed */
    public static final int CONFIG_003 = 20003;
    /** CONFIG_004: Default value validation failed */
    public static final int CONFIG_004 = 20004;
    /** CONFIG_005: Referenced key does not exist */
    public static final int CONFIG_005 = 20005;
    /** CONFIG_006: Permission denied */
    public static final int CONFIG_006 = 20006;
    /** CONFIG_007: Config key ID is null or invalid */
    public static final int CONFIG_007 = 20007;
    /** CONFIG_008: Config name is empty */
    public static final int CONFIG_008 = 20008;
    /** CONFIG_009: Config description is empty */
    public static final int CONFIG_009 = 20009;
    /** CONFIG_010: Engine type is empty */
    public static final int CONFIG_010 = 20010;
    /** CONFIG_011: Tree name is empty */
    public static final int CONFIG_011 = 20011;
    /** CONFIG_012: Default value length exceeded */
    public static final int CONFIG_012 = 20012;
    /** CONFIG_013: Boundary type is invalid */
    public static final int CONFIG_013 = 20013;
    /** CONFIG_014: Validate type is empty */
    public static final int CONFIG_014 = 20014;
    /** CONFIG_015: Validate range should be empty for None type */
    public static final int CONFIG_015 = 20015;
    /** CONFIG_016: Validate range is required for non-None type */
    public static final int CONFIG_016 = 20016;
    /** CONFIG_017: English name without Chinese name */
    public static final int CONFIG_017 = 20017;
    /** CONFIG_018: English description without Chinese description */
    public static final int CONFIG_018 = 20018;
    /** CONFIG_019: English tree name without Chinese tree name */
    public static final int CONFIG_019 = 20019;
  }
}

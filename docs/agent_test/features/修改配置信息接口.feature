# language: zh-CN
功能: 配置元数据管理接口增强
  为现有Linkis配置管理服务增强配置Key元数据更新能力，提供安全、可控、可校验的动态配置管理

  作为系统管理员
  我希望能够通过管理后台更新配置项的元数据信息
  以便灵活调整配置参数而不需要直接操作数据库

  Background:
    Given 系统已启动
    And 用户已登录
    And linkis-configuration模块功能正常
    And 数据库中存在配置Key测试数据

  Rule: 必须保持现有配置查询功能不受影响

    @regression @critical
    Scenario: 增强后配置查询功能正常
      Given 数据库中存在100条配置Key
      When 管理员调用GET /configuration/baseKeyValue接口
      And 查询条件为engineType="hive"
      Then 查询应该成功
      And 应该返回符合条件的配置Key列表
      And 行为应该与增强前完全一致

  Rule: 必须保持现有配置创建功能不受影响

    @regression @critical
    Scenario: 增强后配置创建功能正常
      Given 管理员准备创建新的配置Key
      And 配置Key数据为: key="test.new.key", engineType="hive"
      When 管理员调用POST /configuration/baseKeyValue接口
      Then 创建应该成功
      And 数据库中应该存在新的配置Key
      And 行为应该与增强前完全一致

  Rule: 必须保持现有配置删除功能不受影响

    @regression @critical
    Scenario: 增强后配置删除功能正常
      Given 数据库中存在配置Key id=1001
      When 管理员调用DELETE /configuration/baseKeyValue?id=1001
      Then 删除应该成功
      And 数据库中不应该存在id=1001的配置Key
      And 行为应该与增强前完全一致

  Rule: 支持通过RESTful接口更新配置Key元数据

    @smoke @new-feature
    Scenario: 成功更新配置Key的描述和默认值
      Given 数据库中存在配置Key id=1001
      And 配置Key原描述为"原描述"
      And 配置Key原默认值为"原默认值"
      When 管理员调用PUT /configuration/baseKeyValue接口
      And 请求体包含id=1001, description="新描述", defaultValue="新默认值"
      Then 更新应该成功
      And 返回状态码应该为200
      And 返回的ConfigKey对象description字段应该为"新描述"
      And 返回的ConfigKey对象defaultValue字段应该为"新默认值"
      And 数据库中配置Key的记录应该已更新

    @smoke @new-feature
    Scenario: 成功更新配置Key的校验规则
      Given 数据库中存在配置Key id=1002
      And 配置Key原校验类型为"None"
      When 管理员调用PUT /configuration/baseKeyValue接口
      And 请求体包含id=1002, validateType="Num", validateRange="[1,100]"
      Then 更新应该成功
      And 返回的ConfigKey对象validateType应该为"Num"
      And 返回的ConfigKey对象validateRange应该为"[1,100]"

  Rule: 必须执行完整的三层校验机制

    @new-feature @validation
    Scenario: 第一层基础校验 - Key长度超限被拒绝
      Given 管理员准备更新配置Key
      And 请求体中key字段长度为200字符(超过128限制)
      When 管理员调用PUT /configuration/baseKeyValue接口
      Then 更新应该失败
      And 返回状态码应该为400
      And 错误信息应该包含"Key长度不能超过128字符"
      And 错误信息应该指明失败字段为"key"
      And 数据库中配置Key不应该被更新

    @new-feature @validation
    Scenario: 第一层基础校验 - 必填字段为空被拒绝
      Given 管理员准备更新配置Key
      And 请求体中name字段为空字符串
      When 管理员调用PUT /configuration/baseKeyValue接口
      Then 更新应该失败
      And 返回状态码应该为400
      And 错误信息应该包含"name不能为空"
      And 错误信息应该指明失败字段为"name"

    @new-feature @validation
    Scenario: 第二层业务校验 - Key格式错误被拒绝
      Given 管理员准备更新配置Key
      And 请求体中key字段为"123invalid"(以数字开头)
      When 管理员调用PUT /configuration/baseKeyValue接口
      Then 更新应该失败
      And 返回状态码应该为400
      And 错误信息应该包含"Key必须以字母开头"
      And 错误信息应该提供修复建议

    @new-feature @validation
    Scenario: 第二层业务校验 - Key重复被拒绝
      Given 数据库中已存在key="hive.existing.key"的配置
      And 管理员准备更新id=1001的配置Key
      And 请求体中key字段为"hive.existing.key"(与现有配置重复)
      When 管理员调用PUT /configuration/baseKeyValue接口
      Then 更新应该失败
      And 返回状态码应该为409
      And 错误信息应该包含"配置Key已存在"
      And 数据库中配置Key不应该被更新

    @new-feature @validation
    Scenario: 第二层业务校验 - 默认值不符合校验规则被拒绝
      Given 数据库中存在配置Key id=1003
      And 配置Key校验类型为"Num", 校验范围为"[1,100]"
      When 管理员调用PUT /configuration/baseKeyValue接口
      And 请求体中defaultValue字段为"150"(超出范围)
      Then 更新应该失败
      And 返回状态码应该为400
      And 错误信息应该包含"默认值校验失败"
      And 错误信息应该说明"150不在范围[1,100]内"

    @new-feature @validation
    Scenario: 第三层关联校验 - 引用的Key不存在被拒绝
      Given 管理员准备更新配置Key
      And 请求体中defaultValue字段包含"${undefined.key}"引用
      And 数据库中不存在key="undefined.key"的配置
      When 管理员调用PUT /configuration/baseKeyValue接口
      Then 更新应该失败
      And 返回状态码应该为400
      And 错误信息应该包含"引用的配置Key不存在"
      And 错误信息应该指明"undefined.key"

  Rule: 必须基于权限控制访问

    @authorization @critical
    Scenario: 有CONFIG_UPDATE权限的管理员可以更新配置
      Given 用户"admin"拥有CONFIG_UPDATE权限
      When "admin"用户调用PUT /configuration/baseKeyValue接口
      Then 更新应该成功
      And 返回状态码应该为200

    @authorization @negative
    Scenario: 无CONFIG_UPDATE权限的普通用户无法更新配置
      Given 用户"user1"不拥有CONFIG_UPDATE权限
      When "user1"用户调用PUT /configuration/baseKeyValue接口
      Then 更新应该失败
      And 返回状态码应该为403
      And 错误信息应该包含"您没有权限修改配置元数据"

  Rule: 必须返回详细的错误信息

    @error-handling
    Scenario: 校验失败时返回结构化错误信息
      Given 管理员准备更新配置Key
      And 请求体中key字段格式错误
      When 管理员调用PUT /configuration/baseKeyValue接口
      Then 返回应该包含结构化错误信息
      And 错误信息应该包含errorCode字段
      And 错误信息应该包含errorMessage字段
      And 错误信息应该包含field字段(值为"key")
      And 错误信息应该包含cause字段(失败原因)
      And 错误信息应该包含suggestion字段(修复建议)

  Rule: 更新操作不影响现有的配置值

    @compatibility
    Scenario: 更新配置Key元数据不影响配置值
      Given 数据库中存在配置Key id=1004
      And 数据库中存在3条引用该Key的配置值(ConfigValue)
      When 管理员调用PUT /configuration/baseKeyValue接口
      And 仅更新配置Key的description字段
      Then 更新应该成功
      And 配置Key的description应该已更新
      And 3条配置值应该仍然存在
      And 配置值的config_key_id应该仍然指向id=1004

  Rule: 支持更新国际化字段

    @internationalization
    Scenario: 成功更新英文国际化字段
      Given 数据库中存在配置Key id=1005
      And 配置Key原英文名称为"Original Name"
      When 管理员调用PUT /configuration/baseKeyValue接口
      And 请求体包含enName="Updated Name", enDescription="Updated Description"
      Then 更新应该成功
      And 返回的ConfigKey对象enName应该为"Updated Name"
      And 返回的ConfigKey对象enDescription应该为"Updated Description"

  Rule: 边界测试

    @boundary
    Scenario: 更新Key为自身允许(排除自身ID的唯一性检查)
      Given 数据库中存在配置Key id=1006, key="hive.existing.key"
      When 管理员调用PUT /configuration/baseKeyValue接口
      And 请求体包含id=1006, key="hive.existing.key"(Key不变)
      Then 更新应该成功
      And 返回状态码应该为200

    @boundary @negative
    Scenario: 提供不存在的配置Key ID
      Given 管理员准备更新配置Key
      And 请求体中id字段为9999(不存在)
      When 管理员调用PUT /configuration/baseKeyValue接口
      Then 更新应该失败
      And 返回状态码应该为404
      And 错误信息应该包含"配置Key不存在"

  Rule: 性能要求

    @performance
    Scenario: 单次更新请求响应时间小于500ms
      Given 数据库中存在配置Key id=1007
      When 管理员调用PUT /configuration/baseKeyValue接口
      Then 接口响应时间应该小于500ms

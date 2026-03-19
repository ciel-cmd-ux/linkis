# BDP_DOPS

## /所有目录/SIT/DOPS1.8.0/配置元数据管理接口增强测试

### 需求：000001

- 标签：后端-冒烟测试

  - TC001：增强后配置查询功能正常

    - 步骤：
1、数据库中存在100条配置Key
2、管理员调用GET /configuration/baseKeyValue接口
3、查询条件为engineType="hive"
4、验证返回结果

    - 预期结果：
查询应该成功，返回符合条件的配置Key列表，行为应该与增强前完全一致

  - TC101：成功更新配置Key的描述和默认值

    - 步骤：
1、数据库中存在配置Key id=1001，配置Key原描述为"原描述"，配置Key原默认值为"原默认值"
2、管理员调用PUT /configuration/baseKeyValue接口
3、请求体包含id=1001, description="新描述", defaultValue="新默认值"
4、验证更新结果

    - 预期结果：
更新应该成功，返回状态码应该为200，返回的ConfigKey对象description字段应该为"新描述"，返回的ConfigKey对象defaultValue字段应该为"新默认值"，数据库中配置Key的记录应该已更新

  - TC102：成功更新配置Key的校验规则

    - 步骤：
1、数据库中存在配置Key id=1002，配置Key原校验类型为"None"
2、管理员调用PUT /configuration/baseKeyValue接口
3、请求体包含id=1002, validateType="Num", validateRange="[1,100]"
4、验证更新结果

    - 预期结果：
更新应该成功，返回的ConfigKey对象validateType应该为"Num"，返回的ConfigKey对象validateRange应该为"[1,100]"

  - TC301：有CONFIG_UPDATE权限的管理员可以更新配置

    - 步骤：
1、用户"admin"拥有CONFIG_UPDATE权限，数据库中存在配置Key id=1001
2、以"admin"用户身份调用PUT /configuration/baseKeyValue接口
3、请求体包含合法的更新数据
4、验证更新结果

    - 预期结果：
HTTP状态码应该为200，更新应该成功，返回更新后的ConfigKey对象

- 标签：后端-功能测试

  - TC002：增强后配置创建功能正常

    - 步骤：
1、用户已登录，具有管理员权限
2、管理员准备创建新的配置Key，配置Key数据为key="test.new.key", engineType="hive"
3、调用POST /configuration/baseKeyValue接口
4、验证创建结果

    - 预期结果：
HTTP状态码应该为200，数据库中应该存在新的配置Key，行为应该与增强前完全一致

  - TC003：增强后配置删除功能正常

    - 步骤：
1、数据库中存在配置Key id=1001
2、调用DELETE /configuration/baseKeyValue?id=1001
3、验证删除结果

    - 预期结果：
HTTP状态码应该为200，数据库中应该不存在id=1001的配置Key，行为应该与增强前完全一致

  - TC501：更新配置Key元数据不影响配置值

    - 步骤：
1、数据库中存在配置Key id=1004，数据库中存在3条引用该Key的配置值（ConfigValue）
2、调用PUT /configuration/baseKeyValue接口
3、仅更新配置Key的description字段
4、验证配置值不受影响

    - 预期结果：
HTTP状态码应该为200，配置Key的description应该已更新，3条配置值应该仍然存在，配置值的config_key_id应该仍然指向id=1004

  - TC601：成功更新英文国际化字段

    - 步骤：
1、数据库中存在配置Key id=1005，配置Key原英文名称为"Original Name"
2、调用PUT /configuration/baseKeyValue接口
3、请求体包含enName="Updated Name", enDescription="Updated Description"
4、验证更新结果

    - 预期结果：
HTTP状态码应该为200，返回的ConfigKey对象enName应该为"Updated Name"，返回的ConfigKey对象enDescription应该为"Updated Description"，数据库中配置Key的记录应该已更新

- 标签：后端-边界测试

  - TC701：更新Key为自身允许（排除自身ID的唯一性检查）

    - 步骤：
1、数据库中存在配置Key id=1006, key="hive.existing.key"
2、调用PUT /configuration/baseKeyValue接口
3、请求体包含id=1006, key="hive.existing.key"（Key不变）
4、验证更新结果

    - 预期结果：
HTTP状态码应该为200，更新应该成功（不触发Key重复校验）

  - TC702：提供不存在的配置Key ID

    - 步骤：
1、用户已登录
2、准备ConfigKey对象，id字段为9999（不存在）
3、调用PUT /configuration/baseKeyValue接口
4、验证返回结果

    - 预期结果：
HTTP状态码应该为404，错误信息应该包含"配置Key不存在"

- 标签：接口测试

  - TC201：第一层基础校验 - Key长度超限被拒绝

    - 步骤：
1、ConfigKeyValidator已初始化
2、准备ConfigKey对象，key字段长度为200字符（超过128限制）
3、调用ConfigKeyValidator.validate()方法
4、验证抛出ConfigKeyUpdateException异常

    - 预期结果：
抛出ConfigKeyUpdateException异常，错误码应该为CONFIG_001，错误信息应该包含"Key长度不能超过128字符"，field字段应该为"key"，数据库中配置Key应该没有被更新

  - TC202：第一层基础校验 - 必填字段为空被拒绝

    - 步骤：
1、ConfigKeyValidator已初始化
2、准备ConfigKey对象，name字段为空字符串
3、调用ConfigKeyValidator.validate()方法
4、验证抛出ConfigKeyUpdateException异常

    - 预期结果：
抛出ConfigKeyUpdateException异常，错误码应该为CONFIG_008，错误信息应该包含"name不能为空"，field字段应该为"name"，数据库中配置Key应该没有被更新

  - TC203：第二层业务校验 - Key格式错误被拒绝

    - 步骤：
1、ConfigKeyValidator已初始化
2、准备ConfigKey对象，key字段为"123invalid"（以数字开头）
3、调用ConfigKeyValidator.validate()方法
4、验证抛出ConfigKeyUpdateException异常

    - 预期结果：
抛出ConfigKeyUpdateException异常，错误码应该为CONFIG_002，错误信息应该包含"Key必须以字母开头"，错误信息应该提供修复建议，数据库中配置Key应该没有被更新

  - TC204：第二层业务校验 - Key重复被拒绝

    - 步骤：
1、数据库中已存在key="hive.existing.key"的配置（id=2000），准备更新id=1001的配置Key
2、准备ConfigKey对象，key字段为"hive.existing.key"（与现有配置重复）
3、调用ConfigKeyValidator.validate()方法
4、验证抛出ConfigKeyUpdateException异常

    - 预期结果：
抛出ConfigKeyUpdateException异常，HTTP状态码应该为409，错误码应该为CONFIG_003，错误信息应该包含"配置Key已存在"，数据库中配置Key应该没有被更新

  - TC205：第二层业务校验 - 默认值不符合校验规则被拒绝

    - 步骤：
1、数据库中存在配置Key id=1003，配置Key校验类型为"Num", 校验范围为"[1,100]"
2、准备ConfigKey对象，defaultValue字段为"150"（超出范围）
3、调用ConfigKeyValidator.validate()方法
4、验证抛出ConfigKeyUpdateException异常

    - 预期结果：
HTTP状态码应该为400，错误码应该为CONFIG_004，错误信息应该包含"默认值校验失败"，错误信息应该说明"150不在范围[1,100]内"，数据库中配置Key应该没有被更新

  - TC206：第三层关联校验 - 引用的Key不存在被拒绝

    - 步骤：
1、数据库中不存在key="undefined.key"的配置
2、准备ConfigKey对象，defaultValue字段包含"${undefined.key}"引用
3、调用ConfigKeyValidator.validate()方法
4、验证抛出ConfigKeyUpdateException异常

    - 预期结果：
HTTP状态码应该为400，错误码应该为CONFIG_005，错误信息应该包含"引用的配置Key不存在"，错误信息应该指明"undefined.key"，数据库中配置Key应该没有被更新

  - TC302：无CONFIG_UPDATE权限的普通用户无法更新配置

    - 步骤：
1、用户"user1"不拥有CONFIG_UPDATE权限，数据库中存在配置Key id=1001
2、以"user1"用户身份调用PUT /configuration/baseKeyValue接口
3、验证返回结果

    - 预期结果：
HTTP状态码应该为403，错误信息应该包含"您没有权限修改配置元数据"，数据库中配置Key应该没有被更新

  - TC401：校验失败时返回结构化错误信息

    - 步骤：
1、用户已登录
2、准备包含格式错误key字段的请求体
3、调用PUT /configuration/baseKeyValue接口
4、验证错误响应结构

    - 预期结果：
返回应该包含结构化错误信息，错误信息应该包含errorCode字段，错误信息应该包含errorMessage字段，错误信息应该包含field字段（值为"key"），错误信息应该包含cause字段（失败原因），错误信息应该包含suggestion字段（修复建议）

- 标签：后端-性能测试

  - TC801：单次更新请求响应时间小于500ms

    - 步骤：
1、数据库中存在配置Key id=1007，系统负载正常
2、记录开始时间
3、调用PUT /configuration/baseKeyValue接口
4、记录结束时间
5、计算响应时间

    - 预期结果：
接口响应时间应该小于500ms，更新应该成功

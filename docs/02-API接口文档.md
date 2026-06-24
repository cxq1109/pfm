# PFM 个人财务管理系统 — API 接口文档

## 一、接口规范

### 1.1 基础信息

| 项目 | 说明 |
|------|------|
| 网关地址 | `http://localhost:8080` |
| 内容格式 | `application/json; charset=UTF-8` |
| 认证方式 | JWT Bearer Token（请求头 `Authorization: Bearer <token>`） |
| 跨域 | 由网关统一处理 |

### 1.2 统一响应格式 `Result<T>`

所有接口均返回以下 JSON 结构：

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": { ... }
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| code | Integer | 状态码，200 成功，500 失败 |
| msg | String | 提示信息 |
| data | T (泛型) | 响应数据，可能为 null |

### 1.3 认证说明

- 除 `/user/login`、`/user/register` 及所有 `/health` 路径外，其余接口必须在请求头携带 JWT Token
- 网关 AuthFilter 校验 Token 后自动注入 `X-User-Id` 请求头，业务服务通过 `UserContext.getUserId()` 获取当前用户 ID
- Token 有效期 1 天，登录后由 user-service 签发

### 1.4 错误处理

- 全局异常处理器捕获所有未处理异常，统一返回 `{"code": 500, "msg": "异常信息"}`
- 未认证请求返回 HTTP 401
- 越权操作返回 `{"code": 500, "msg": "无权操作该账户/无权删除该交易记录"}`

---

## 二、接口列表总览

| 序号 | 服务 | 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|------|------|
| 1 | user-service | POST | `/user/register` | 用户注册 | 否 |
| 2 | user-service | POST | `/user/login` | 用户登录 | 否 |
| 3 | user-service | POST | `/user/logout` | 用户登出 | 是 |
| 4 | account-service | POST | `/account/create` | 创建账户 | 是 |
| 5 | account-service | PUT | `/account/updateBalance` | 更新余额 | 是 |
| 6 | account-service | PUT | `/account/refundBalance` | 退款回滚余额 | 是 |
| 7 | account-service | GET | `/account/health` | 健康检查 | 否 |
| 8 | Transaction-service | POST | `/transaction/add` | 新增记账流水 | 是 |
| 9 | Transaction-service | DELETE | `/transaction/delete` | 删除记账流水 | 是 |
| 10 | Transaction-service | GET | `/transaction/monthStats` | 月度收支统计 | 是 |
| 11 | Transaction-service | GET | `/transaction/category/list` | 获取分类列表 | 是 |
| 12 | Transaction-service | POST | `/transaction/category/addCustom` | 添加自定义分类 | 是 |
| 13 | budget-service | POST | `/budget/set` | 设置/更新预算 | 是 |
| 14 | budget-service | PUT | `/budget/updateAndCheck` | 更新预算消费 | 是 |
| 15 | budget-service | PUT | `/budget/refund` | 预算回滚 | 是 |
| 16 | ai-service | GET | `/ai/chat` | AI 财务分析问答 | 是 |
| 17 | budget-service | GET | `/budget/health` | 健康检查 | 否 |

---

## 三、接口详细说明

### 3.1 用户服务（user-service :8060）

#### 3.1.1 用户注册

```
POST /user/register
```

**请求体 (JSON):**

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| username | String | 是 | 用户名，唯一 |
| password | String | 是 | 密码，存储时 BCrypt 加密 |
| nickname | String | 否 | 昵称 |

**请求示例:**
```json
{
  "username": "zhangsan",
  "password": "123456",
  "nickname": "张三"
}
```

**响应示例:**
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": "注册成功"
}
```

**错误情况:**
```json
{
  "code": 500,
  "msg": "用户名已存在",
  "data": null
}
```

---

#### 3.1.2 用户登录

```
POST /user/login
```

**请求参数 (Query String):**

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| username | String | 是 | 用户名 |
| password | String | 是 | 密码 |

**请求示例:**
```
POST /user/login?username=zhangsan&password=123456
```

**响应示例:**
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxIiwiaWF0IjoxNzE5NjAwMDAwLCJleHAiOjE3MTk2ODY0MDB9.xxx"
}
```

> `data` 字段为 JWT Token 字符串，客户端需存储并在后续请求中携带。

**错误情况:**
| msg | 原因 |
|-----|------|
| 用户不存在 | 用户名未注册 |
| 密码错误 | 密码不匹配 |

---

#### 3.1.3 用户登出

```
POST /user/logout
```

**请求头:**
```
Authorization: Bearer <token>
```

**响应示例:**
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": "已退出登录"
}
```

> Token 被加入黑名单，每 10 分钟定时清理已过期的黑名单条目。

---

### 3.2 账户服务（account-service :8010）

#### 3.2.1 创建账户

```
POST /account/create
```

**请求头:**
```
Authorization: Bearer <token>
```

**请求体 (JSON):**

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| accountName | String | 是 | 账户名称 |
| accountType | Integer | 否 | 账户类型（1-借记卡 2-信用卡 3-第三方支付 4-现金），默认 1 |
| balance | BigDecimal | 否 | 初始余额，默认 0.00 |
| currency | String | 否 | 币种，默认 CNY |

> 注意：请求体中不需要传 userId，后端从 Token 中自动提取。

**请求示例:**
```json
{
  "accountName": "我的工商银行卡",
  "accountType": 1,
  "balance": 10000.00,
  "currency": "CNY"
}
```

**响应示例:**
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": null
}
```

---

#### 3.2.2 更新余额

```
PUT /account/updateBalance
```

> 此接口通常由 Transaction-service 通过 RabbitMQ 异步调用，不直接供前端使用。此处列出供参考。

**请求参数 (Query String):**

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| accountId | Long | 是 | 账户 ID |
| amount | BigDecimal | 是 | 变动金额（支出为负，收入为正） |

**校验规则:** 验证 `account.userId == 当前登录用户 ID`，不匹配则抛出 SecurityException。

---

#### 3.2.3 退款回滚余额

```
PUT /account/refundBalance
```

> 同上，供内部 MQ 调用。

**请求参数 (Query String):**

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| accountId | Long | 是 | 账户 ID |
| amount | BigDecimal | 是 | 回滚金额（撤销原变动） |

---

### 3.3 交易服务（Transaction-service :8020）

#### 3.3.1 新增记账流水

```
POST /transaction/add
```

**请求头:**
```
Authorization: Bearer <token>
```

**请求体 (JSON):**

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| accountId | Long | 是 | 账户 ID |
| categoryId | Integer | 是 | 分类 ID（1-餐饮 2-交通 3-购物 4-住房 5-娱乐 6-医疗 7-教育 8-其他，或自定义分类ID） |
| amount | BigDecimal | 是 | 金额（支出为负值，收入为正值） |
| type | Integer | 否 | 类型（1-支出 2-收入），默认 1 |
| description | String | 否 | 备注描述 |
| transactionTime | LocalDateTime | 否 | 交易时间，不传则默认当前时间 |

> 注意：userId 不需要传，后端自动从 UserContext 获取。

**请求示例:**
```json
{
  "accountId": 1,
  "categoryId": 1,
  "amount": -35.50,
  "type": 1,
  "description": "黄焖鸡米饭"
}
```

**响应示例:**
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": "记账流水已生成，后台正在异步同步资产与预算"
}
```

**后端流程:**
1. 落库 t_transaction 表
2. 通过 RabbitMQ 异步通知 account-service 更新余额
3. 通过 RabbitMQ 异步通知 budget-service 更新当月预算消费

---

#### 3.3.2 删除记账流水

```
DELETE /transaction/delete
```

**请求头:**
```
Authorization: Bearer <token>
```

**请求参数 (Query String):**

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | Long | 是 | 交易记录 ID |

**请求示例:**
```
DELETE /transaction/delete?id=123
```

**响应示例:**
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": "账单流水撤销已提交，余额与当月预算额度正在后台回滚"
}
```

**校验规则:** 验证 `transaction.userId == 当前登录用户 ID`，不匹配则抛出 SecurityException。

**后端流程:**
1. 查询交易记录并校验归属
2. 删除 t_transaction 记录
3. 通过 RabbitMQ 异步通知 account-service 退回余额
4. 通过 RabbitMQ 异步通知 budget-service 回滚当月预算消费

---

#### 3.3.3 月度收支统计

```
GET /transaction/monthStats
```

**请求头:**
```
Authorization: Bearer <token>
```

**请求参数 (Query String):**

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| userId | Long | 是 | 用户 ID（后端会强制使用当前登录用户 ID） |
| month | String | 是 | 查询月份，格式 `yyyy-MM`（如 `2026-06`） |
| categoryId | Integer | 否 | 分类 ID，不传则统计全部 |
| pageNo | int | 否 | 分页页码，默认 1 |
| pageSize | int | 否 | 每页条数，默认 10 |

**请求示例:**
```
GET /transaction/monthStats?userId=1&month=2026-06&pageNo=1&pageSize=10
```

**响应示例:**
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "totalIncome": 15000.00,
    "totalExpense": 3520.50,
    "billPage": {
      "records": [
        {
          "id": 123,
          "userId": 1,
          "accountId": 1,
          "categoryId": 1,
          "amount": -35.50,
          "type": 1,
          "description": "黄焖鸡米饭",
          "transactionTime": "2026-06-15T12:30:00",
          "createTime": "2026-06-15T12:30:05"
        }
      ],
      "total": 25,
      "size": 10,
      "current": 1,
      "pages": 3
    }
  }
}
```

**响应字段说明:**

| 字段 | 类型 | 说明 |
|------|------|------|
| totalIncome | BigDecimal | 当月总收入（正数加总） |
| totalExpense | BigDecimal | 当月总支出（负数取绝对值加总） |
| billPage | Page\<Transaction\> | MyBatis-Plus 分页对象 |
| billPage.records | List\<Transaction\> | 账单列表（按交易时间倒序） |
| billPage.total | Long | 总记录数 |
| billPage.size | Integer | 每页条数 |
| billPage.current | Long | 当前页码 |
| billPage.pages | Long | 总页数 |

---

### 3.4 分类管理

#### 3.4.1 获取分类列表

```
GET /transaction/category/list
```

**请求头:**
```
Authorization: Bearer <token>
```

**请求参数 (Query String):**

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| userId | Long | 是 | 用户 ID |

**请求示例:**
```
GET /transaction/category/list?userId=1
```

**响应示例:**
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": [
    {"id": 1, "userId": 0, "name": "餐饮", "icon": "food", "createTime": null},
    {"id": 2, "userId": 0, "name": "交通", "icon": "transport", "createTime": null},
    {"id": 3, "userId": 0, "name": "购物", "icon": "shopping", "createTime": null},
    {"id": 4, "userId": 0, "name": "住房", "icon": "housing", "createTime": null},
    {"id": 5, "userId": 0, "name": "娱乐", "icon": "entertainment", "createTime": null},
    {"id": 6, "userId": 0, "name": "医疗", "icon": "medical", "createTime": null},
    {"id": 7, "userId": 0, "name": "教育", "icon": "education", "createTime": null},
    {"id": 8, "userId": 0, "name": "其他", "icon": "other", "createTime": null},
    {"id": 10, "userId": 1, "name": "猫粮", "icon": "", "createTime": "2026-06-15T12:00:00"}
  ]
}
```

> 返回结果包含：系统预设分类（userId=0，共 8 个）+ 当前用户自定义分类。

**系统预设分类:**

| ID | 名称 | 图标标识 |
|----|------|----------|
| 1 | 餐饮 | food |
| 2 | 交通 | transport |
| 3 | 购物 | shopping |
| 4 | 住房 | housing |
| 5 | 娱乐 | entertainment |
| 6 | 医疗 | medical |
| 7 | 教育 | education |
| 8 | 其他 | other |

---

#### 3.4.2 添加自定义分类

```
POST /transaction/category/addCustom
```

**请求头:**
```
Authorization: Bearer <token>
```

**请求参数 (Query String):**

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| userId | Long | 是 | 用户 ID |
| name | String | 是 | 分类名称 |

**请求示例:**
```
POST /transaction/category/addCustom?userId=1&name=猫粮
```

**响应示例:**
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": "自定义分类添加成功！"
}
```

---

### 3.5 预算服务（budget-service :8030）

#### 3.5.1 设置/更新预算

```
POST /budget/set
```

**请求头:**
```
Authorization: Bearer <token>
```

**请求体 (JSON):**

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| categoryId | Integer | 是 | 分类 ID |
| budgetAmount | BigDecimal | 是 | 月度预算总额 |
| month | String | 是 | 预算月份，格式 `yyyy-MM` |

> userId 不需传，后端自动从 UserContext 获取。

**请求示例:**
```json
{
  "categoryId": 1,
  "budgetAmount": 2000.00,
  "month": "2026-06"
}
```

**响应示例:**
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": "新预算创建成功！"
}
```

**逻辑:** 同一用户 + 同一分类 + 同一月份最多一条记录，重复 POST 则更新预算金额。

---

#### 3.5.2 更新预算消费（内部接口）

```
PUT /budget/updateAndCheck
```

> 此接口由 Transaction-service 通过 RabbitMQ 异步调用，前端不直接使用。

**请求参数 (Query String):**

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| userId | Long | 是 | 用户 ID |
| categoryId | Integer | 是 | 分类 ID |
| amount | BigDecimal | 是 | 消费金额（负数） |

**返回值示例:**
- 收入不计预算：`"收入记账已处理（不计入预算额度）"`
- 未设预算：`"预算内消费安稳（未设置当月该分类预算）"`
- 正常消费：`"预算内消费安稳"`
- 超支预警：`"【预算预警】您本月的该分类消费已超支 350.00 元！"`

---

#### 3.5.3 预算回滚（内部接口）

```
PUT /budget/refund
```

> 此接口由 Transaction-service 通过 RabbitMQ 异步调用，前端不直接使用。

**请求参数 (Query String):**

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| userId | Long | 是 | 用户 ID |
| categoryId | Integer | 是 | 分类 ID |
| amount | BigDecimal | 是 | 回滚金额 |
| month | String | 是 | 预算月份 |

---

### 3.6 AI 服务（ai-service :8040）

#### 3.6.1 AI 财务分析问答

```
GET /ai/chat
```

**请求头:**
```
Authorization: Bearer <token>
```

**请求参数 (Query String):**

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| month | String | 是 | 查询月份，格式 `yyyy-MM` |
| question | String | 是 | 用户提问 |
| categoryId | Integer | 否 | 分类 ID，不传则分析全部 |

**请求示例:**
```
GET /ai/chat?month=2026-06&question=我这个月花得怎么样？&categoryId=1
```

**响应示例:**
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": "哎哟，你这个月在餐饮上花了 3520 块，平均每天干掉 117 块！你是偷偷包养了黄焖鸡老板吗？🐔 建议下周开启泡面模式，给钱包喘口气。不过话说回来，你收入 15000 花 3520，储蓄率 76%，在当代年轻人里已经算清流了——就是别转头就去清空购物车哦！"
}
```

**后端流程:**
1. 通过 OpenFeign 调用 Transaction-service 获取用户当月财务数据
2. 加载 `ai_template.txt` 提示词模板，替换 `{month}`、`{financeData}`、`{userQuestion}`
3. 调用 DeepSeek API（deepseek-v4-pro 模型，temperature 0.8）
4. 返回 AI 生成的分析文本

---

### 3.7 健康检查

各服务均提供健康检查端点，无需认证：

```
GET /account/health   → "账户微服务运行正常！Hello PFM!"
GET /budget/health    → "预算微服务运行正常！"
GET /user/health      → (user-service 未显式定义，由 Spring Boot Actuator 提供)
```

---

## 四、RabbitMQ 消息格式

### 4.1 交易 → 账户（余额更新）

**Exchange:** `pfm.transaction.exchange` (Direct)
**Routing Key:** `account.update`
**Queue:** `pfm.account.update.queue`

```json
{
  "accountId": 1,
  "amount": -35.50,
  "userId": 1
}
```

### 4.2 交易 → 账户（余额退回）

**Exchange:** `pfm.transaction.exchange` (Direct)
**Routing Key:** `account.refund`
**Queue:** `pfm.account.refund.queue`

```json
{
  "accountId": 1,
  "amount": -35.50,
  "userId": 1
}
```

### 4.3 交易 → 预算（更新消费）

**Exchange:** `pfm.transaction.exchange` (Direct)
**Routing Key:** `budget.update`
**Queue:** `pfm.budget.update.queue`

```json
{
  "userId": 1,
  "categoryId": 1,
  "amount": -35.50
}
```

### 4.4 交易 → 预算（回滚消费）

**Exchange:** `pfm.transaction.exchange` (Direct)
**Routing Key:** `budget.refund`
**Queue:** `pfm.budget.refund.queue`

```json
{
  "userId": 1,
  "categoryId": 1,
  "amount": -35.50,
  "month": "2026-06"
}
```

---

## 五、网关路由规则

| 路径前缀 | 目标服务 | 示例 |
|----------|----------|------|
| `/user/**` | user-service:8060 | `/user/login` |
| `/account/**` | account-service:8010 | `/account/create` |
| `/transaction/**` | Transaction-service:8020 | `/transaction/add` |
| `/budget/**` | budget-service:8030 | `/budget/set` |
| `/ai/**` | ai-service:8040 | `/ai/chat` |

所有请求统一经过 `http://localhost:8080` 网关入口。

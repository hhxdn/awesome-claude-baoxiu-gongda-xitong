# 通用报修工单管理系统 - API文档

## 认证

所有API请求需要在Header中包含JWT Token:

```
Authorization: Bearer <token>
```

## 登录API

### POST /auth/login

登录获取Token

**请求体:**
```json
{
  "username": "admin",
  "password": "123456"
}
```

**响应:**
```json
{
  "code": 200,
  "message": "Login successful",
  "data": {
    "userId": 1,
    "username": "admin",
    "realName": "管理员",
    "token": "eyJhbGc...",
    "refreshToken": "eyJhbGc...",
    "expiresIn": 86400000
  }
}
```

## 工单API

### POST /work-orders

创建工单

**请求体:**
```json
{
  "reporterId": 1,
  "areaId": 1,
  "faultCategoryId": 1,
  "description": "空调不制冷",
  "priority": 2
}
```

### GET /work-orders

查询工单列表

**查询参数:**
- status: 工单状态
- areaId: 区域ID
- categoryId: 故障分类ID
- pageNum: 页码
- pageSize: 每页数量

### GET /work-orders/{id}

获取工单详情

### PUT /work-orders/{id}/dispatch

派单

**请求体:**
```json
{
  "assignedUserId": 1,
  "notes": "优先处理"
}
```

### PUT /work-orders/{id}/accept

接单

### PUT /work-orders/{id}/complete

完成维修

### PUT /work-orders/{id}/acceptance

验收

**请求体:**
```json
{
  "acceptanceStatus": "accepted"
}
```

## 统计API

### GET /statistics/dashboard

获取仪表板统计

**响应:**
```json
{
  "code": 200,
  "data": {
    "totalWorkOrders": 100,
    "pendingCount": 10,
    "inProgressCount": 20,
    "completedCount": 70,
    "averageResolutionTime": 24.5,
    "averageSatisfactionRating": 4.5
  }
}
```

## 错误响应

所有错误响应格式:

```json
{
  "code": 400,
  "message": "错误信息",
  "timestamp": 1234567890
}
```

常见错误码:
- 200: 成功
- 400: 请求参数错误
- 401: 未授权
- 403: 禁止访问
- 404: 资源不存在
- 500: 服务器错误

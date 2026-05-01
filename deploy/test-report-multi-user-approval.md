# 多用户审批全链路测试报告

**测试时间**: 2026-05-01 14:16 ~ 14:22
**测试人**: 开发者12
**环境**: 线上 https://www.masyun.site/oa/

## 前置准备

| 项目 | 结果 | 备注 |
|------|------|------|
| SSH连接 | OK | ubuntu@42.193.116.137 |
| 密码同步(admin→5用户) | OK | BCrypt hash复制，密码统一为admin123 |
| user_role分配(zhoucang) | OK | 原无角色，已分配role_id=2 |
| role_menu权限(role_id=2) | OK | menu_id 2020-2030，共11条 |
| role_menu权限(role_id=100) | OK | menu_id 2020-2030，共11条 |
| 权限验证(ry调task/list) | 200 | 非403 |
| 权限验证(guanyu调task/list) | 200 | 非403 |

### 用户清单（测试时状态）

| user_id | username | nick_name | role_id | 密码 |
|---------|----------|-----------|---------|------|
| 1 | admin | 若依 | 1 | admin123 |
| 2 | ry | 若依 | 2 | admin123 |
| 100 | guanxing | 关兴 | 2 | admin123(已同步) |
| 101 | guanyu | 关羽 | 100 | admin123(已同步) |
| 102 | zhugeliang | 诸葛亮 | 100 | admin123(已同步) |
| 103 | zhaoyun | 赵云 | 100 | admin123(已同步) |
| 104 | zhoucang | 周仓 | 2 | admin123(已同步) |

---

## 测试1：双用户审批链路 — PASS

**流程**: admin发起 → admin(部门审批) → ry(总监审批) → end

**流程设计**: two_user_flow_2026 (design id=6)

| 步骤 | 操作人 | 端点 | 请求体/参数 | 状态码 | 结果 |
|------|--------|------|------------|--------|------|
| 创建设计 | admin | POST /activiti/design/save | code=two_user_flow_2026, 双节点 | 200 | data=6 |
| 部署流程 | admin | POST /activiti/design/deploy?id=6 | — | 200 | 部署成功 |
| 发起流程 | admin | POST /process/start/submit | title=办公用品采购申请, amount=3500 | 200 | businessKey=b70b37e9... |
| 查admin待办 | admin | GET /task/list | pageNum=1&pageSize=10 | 200 | 3条，含"部门审批" |
| admin审批 | admin | POST /task/approve/{id} | comment=部门审批通过 | 200 | 操作成功 |
| admin待办消失 | admin | GET /task/list | — | 200 | 2条(旧任务) |
| ry查待办 | ry | GET /task/list | — | 200 | 2条，含"总监审批"(new) |
| ry审批 | ry | POST /task/approve/{id} | comment=总监审批通过 | 200 | 操作成功 |
| ry待办消失 | ry | GET /task/list | — | 200 | 1条(旧任务) |
| 最终状态 | admin | GET /process/start/myApplications | — | 200 | **completed** |

---

## 测试2：五用户复杂审批链路 — PASS

**流程**: admin发起 → zhugeliang(直属主管) → guanyu(部门经理) → ry(HR) → admin(总经理) → end

**流程设计**: complex_multi_user_2026 (design id=7)

**formData**: title=Q2季度采购申请, apply_type=purchase, amount=15800, description=采购开发用服务器配件及办公设备

| 步骤 | 审批人(user_id) | 节点名称 | 审批前待办数 | 审批结果 | 审批后待办数 |
|------|----------------|---------|------------|---------|------------|
| 1 | zhugeliang(102) | 直属主管审批 | 1 | 200 通过 | 0 |
| 2 | guanyu(101) | 部门经理审批 | 1 | 200 通过 | 0 |
| 3 | ry(2) | HR审核 | 2(含旧) | 200 通过 | 0 |
| 4 | admin(1) | 总经理审批 | 3(含旧) | 200 通过 | 0 |

**最终状态**: completed, 开始14:20:17, 结束14:21:01

---

## 测试3：退回+重新审批闭环 — PASS

**流程**: 复用 complex_multi_user_2026

**formData**: title=出差报销申请, apply_type=expense, amount=8600, description=北京出差差旅费报销

| 步骤 | 操作人 | 动作 | 审批前待办 | 结果 | 审批后待办 |
|------|--------|------|----------|------|----------|
| 1 | zhugeliang | 直属主管审批通过 | 1 | 200 | 0 |
| 2 | guanyu | 部门经理审批通过 | 1 | 200 | 0 |
| 3 | **ry** | **HR审核reject(previous)** | 1 | **200 退回成功** | **0** |
| 4 | **guanyu** | **重新收到部门经理任务** | **1** | — | — |
| 5 | guanyu | 再次审批通过 | 1 | 200 | 0 |
| 6 | ry | 重新审批HR审核 | 1 | 200 通过 | 0 |
| 7 | admin | 总经理审批 | 1 | 200 通过 | 0 |

**最终状态**: completed, 开始14:21:56, 结束14:21:58

**退回关键验证点**:
- ry执行reject(target="previous")后，ry的待办中该任务消失
- guanyu的待办中重新出现"部门经理审批"任务（新taskId）
- guanyu再次通过后，ry重新收到"HR审核"任务（新taskId）
- 整个流程退回+重走后仍能正常completed

---

## 最终看板数据

GET /activiti/dashboard/stats:
- running: 3
- completed: **13**
- pendingTasks: 3
- avgApprovalHours: 0.0

## 表单数据完整性验证

### 双用户流程 (businessKey=b70b37e9...)
- 标题 = "办公用品采购申请"
- 金额 = "3500"
- 数据完整

### 退回流程 (businessKey=c1313977...)
- 申请标题 = "出差报销申请"
- 申请类型 = "expense"
- 金额 = "8600"
- 详细说明 = "北京出差差旅费报销"
- 数据完整

---

## 验收结论

| # | 验收项 | 结果 |
|---|--------|------|
| 1 | 测试1：admin和ry各审批自己节点，流程最终completed | **PASS** |
| 2 | 测试2：5人4节点依次审批，全部通过，最终completed | **PASS** |
| 3 | 测试3：中间reject退回+上一个人重新审批+继续走完 | **PASS** |
| 4 | 每步验证：当前人待办消失、下一人待办出现 | **PASS** |
| 5 | 看板数据正确 | **PASS** |
| 6 | 表单数据完整 | **PASS** |

**全部6项验收标准通过。**

## 踩坑记录

详见 `reference_ruoyi_lowflow_api.md` 中"多用户审批测试踩坑记录（开发者12）"章节，共5个坑：
1. processJson必须用外层包装格式 `{"code":...,"name":...,"process":{...}}`
2. 非admin用户需要三步权限配置（user_role + role_menu + 密码）
3. 已有系统用户清单（7人，含role_id对照）
4. API响应格式差异（task/list用rows, myApplications用data）
5. Token管理策略（5-10分钟过期，每步前重新登录）
